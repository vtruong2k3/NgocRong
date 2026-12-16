package server;

import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import map.Zone;
import player.Player;
import utils.Logger;

/**
 * Coordinates single-owner player update ticks and collects execution/overlap metrics (P1-03).
 */
public final class PlayerUpdateCoordinator {

    public enum UpdateSource {
        ZONE,
        CLIENT_FALLBACK,
        NON_INTERACTIVE_NPC,
        PLAYER_THREAD
    }

    public record TickReport(
            long tickId,
            long durationNanos,
            int zonesVisited,
            int playerUpdates,
            int npcUpdates,
            int duplicatesBlocked,
            int overlapsBlocked) {
    }

    public record MetricsSnapshot(
            long totalTicks,
            long lastLoopDurationMs,
            long maxLoopDurationMs,
            long totalPlayerUpdates,
            long duplicateBlockedCount,
            long overlapBlockedCount,
            long blockedLegacyPlayerRunCount,
            long blockedParallelMapRunCount,
            int trackedPlayerCount,
            boolean managerLoopActive) {
    }

    public static final PlayerUpdateCoordinator DEFAULT = new PlayerUpdateCoordinator();

    private final AtomicLong tickSequence = new AtomicLong(0L);
    private final AtomicBoolean managerLoopActive = new AtomicBoolean(false);
    private final AtomicLong totalTicks = new AtomicLong(0L);
    private final AtomicLong lastLoopDurationNanos = new AtomicLong(0L);
    private final AtomicLong maxLoopDurationNanos = new AtomicLong(0L);
    private final AtomicLong totalPlayerUpdates = new AtomicLong(0L);
    private final AtomicLong duplicateBlockedCount = new AtomicLong(0L);
    private final AtomicLong overlapBlockedCount = new AtomicLong(0L);
    private final AtomicLong blockedLegacyPlayerRunCount = new AtomicLong(0L);
    private final AtomicLong blockedParallelMapRunCount = new AtomicLong(0L);
    private final ConcurrentHashMap<Long, AtomicLong> updatesByPlayerId = new ConcurrentHashMap<>();
    private final Map<UpdateSource, AtomicLong> sourceCounts = new EnumMap<>(UpdateSource.class);

    public PlayerUpdateCoordinator() {
        for (UpdateSource source : UpdateSource.values()) {
            sourceCounts.put(source, new AtomicLong(0L));
        }
    }

    public long nextTickId() {
        return tickSequence.incrementAndGet();
    }

    public void setManagerLoopActive(boolean active) {
        managerLoopActive.set(active);
    }

    public boolean isManagerLoopActive() {
        return managerLoopActive.get();
    }

    public void registerPlayer(long playerId) {
        if (playerId > 0) {
            updatesByPlayerId.computeIfAbsent(playerId, id -> new AtomicLong(0L));
        }
    }

    public void unregisterPlayer(long playerId) {
        updatesByPlayerId.remove(playerId);
    }

    public void recordBlockedLegacyPlayerRun() {
        blockedLegacyPlayerRunCount.incrementAndGet();
    }

    public void recordBlockedParallelMapRun() {
        blockedParallelMapRunCount.incrementAndGet();
    }

    /**
     * Runs one full world update pass across all zones, followed by a fallback pass for online
     * players transiently without a zone or missed due to map movement during iteration.
     */
    public TickReport runWorldTick(
            List<map.Map> maps,
            Collection<Player> onlinePlayers,
            Consumer<Exception> zoneErrorHandler) {
        long startNanos = System.nanoTime();
        long tickId = nextTickId();
        int zonesVisited = 0;
        int playerUpdates = 0;
        int npcUpdates = 0;
        long dupBefore = duplicateBlockedCount.get();
        long overlapBefore = overlapBlockedCount.get();

        if (maps != null) {
            for (map.Map map : maps) {
                if (map == null || map.zones == null) {
                    continue;
                }
                for (Zone zone : map.zones) {
                    if (zone == null) {
                        continue;
                    }
                    zonesVisited++;
                    try {
                        Zone.ZoneTickResult zoneResult = zone.updateTick(this, tickId);
                        playerUpdates += zoneResult.playerUpdates();
                        npcUpdates += zoneResult.npcUpdates();
                    } catch (Exception e) {
                        if (zoneErrorHandler != null) {
                            zoneErrorHandler.accept(e);
                        } else {
                            Logger.log(Logger.RED, "Lỗi khi cập nhật zone: " + e.getMessage());
                        }
                    }
                }
            }
        }

        if (onlinePlayers != null) {
            for (Player player : onlinePlayers) {
                if (player == null || player.beforeDispose) {
                    continue;
                }
                if (player.getLastManagedUpdateTick() < tickId) {
                    if (updatePlayerInTick(player, tickId, UpdateSource.CLIENT_FALLBACK)) {
                        playerUpdates++;
                    }
                }
            }
        }

        long durationNanos = Math.max(0L, System.nanoTime() - startNanos);
        lastLoopDurationNanos.set(durationNanos);
        maxLoopDurationNanos.accumulateAndGet(durationNanos, Math::max);
        totalTicks.incrementAndGet();

        return new TickReport(
                tickId,
                durationNanos,
                zonesVisited,
                playerUpdates,
                npcUpdates,
                (int) Math.max(0L, duplicateBlockedCount.get() - dupBefore),
                (int) Math.max(0L, overlapBlockedCount.get() - overlapBefore));
    }

    /**
     * Runs a player's update once for the supplied tickId, blocking intra-tick duplicates and
     * concurrent overlapping updates for the same player instance.
     */
    public boolean updatePlayerInTick(Player player, long tickId, UpdateSource source) {
        if (player == null || player.beforeDispose) {
            return false;
        }
        if (!player.beginManagedUpdate()) {
            overlapBlockedCount.incrementAndGet();
            return false;
        }
        try {
            if (!player.claimManagedUpdateTick(tickId)) {
                duplicateBlockedCount.incrementAndGet();
                return false;
            }
            player.update();
            if (source != UpdateSource.NON_INTERACTIVE_NPC) {
                totalPlayerUpdates.incrementAndGet();
                if (player.id > 0) {
                    updatesByPlayerId.computeIfAbsent(player.id, id -> new AtomicLong(0L)).incrementAndGet();
                }
            }
            AtomicLong sourceCounter = sourceCounts.get(source);
            if (sourceCounter != null) {
                sourceCounter.incrementAndGet();
            }
            return true;
        } finally {
            player.endManagedUpdate();
        }
    }

    /** Executes an uncoordinated direct update guarded against concurrent overlap (legacy fallback). */
    public boolean updatePlayerDirect(Player player, UpdateSource source) {
        return updatePlayerInTick(player, nextTickId(), source);
    }

    public long getPlayerUpdateCount(long playerId) {
        AtomicLong counter = updatesByPlayerId.get(playerId);
        return counter != null ? counter.get() : 0L;
    }

    public long getSourceUpdateCount(UpdateSource source) {
        AtomicLong counter = sourceCounts.get(source);
        return counter != null ? counter.get() : 0L;
    }

    public MetricsSnapshot snapshotMetrics() {
        return new MetricsSnapshot(
                totalTicks.get(),
                lastLoopDurationNanos.get() / 1_000_000L,
                maxLoopDurationNanos.get() / 1_000_000L,
                totalPlayerUpdates.get(),
                duplicateBlockedCount.get(),
                overlapBlockedCount.get(),
                blockedLegacyPlayerRunCount.get(),
                blockedParallelMapRunCount.get(),
                updatesByPlayerId.size(),
                managerLoopActive.get());
    }
}
