package server;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.BiPredicate;
import java.util.function.LongSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import player.Player;
import utils.Logger;

/**
 * Xếp lịch lưu người chơi đang online, chia đều theo từng giây (P1-11).
 * Tác vụ chạy trên luồng gói tin của chính người chơi để túi và rương không đổi giữa chừng.
 */
public final class AutoSaveService {

    public static final long MIN_INTERVAL_SECONDS = 60L;

    static final int MAX_PER_SWEEP = 5;
    static final long RETRY_MS = 30_000L;

    /** Bộ điều phối đang chạy, để lưu ngay khi cần và dừng khi tắt máy. */
    public static volatile AutoSaveService ACTIVE;

    private final Supplier<List<Player>> online;
    private final BiPredicate<Player, Runnable> dispatcher;
    private final Predicate<Player> saver;
    private final LongSupplier clock;
    private final long intervalMs;
    private ScheduledExecutorService timer;

    public AutoSaveService(Supplier<List<Player>> online, BiPredicate<Player, Runnable> dispatcher,
            Predicate<Player> saver, LongSupplier clock, long intervalMs) {
        this.online = online;
        this.dispatcher = dispatcher;
        this.saver = saver;
        this.clock = clock;
        this.intervalMs = intervalMs;
    }

    /** Đọc `server.autosave.seconds`: 0 là tắt, giá trị dương nhỏ hơn 60 được nâng lên 60. */
    public static long intervalMillisFromConfig(long seconds) {
        if (seconds <= 0) {
            return 0L;
        }
        return Math.max(MIN_INTERVAL_SECONDS, seconds) * 1000L;
    }

    public synchronized void start() {
        if (intervalMs <= 0 || timer != null) {
            return;
        }
        timer = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "nro-autosave");
            thread.setDaemon(true);
            return thread;
        });
        timer.scheduleWithFixedDelay(() -> {
            try {
                sweep();
            } catch (Throwable t) {
                Logger.error("Autosave sweep lỗi: " + t + "\n");
            }
        }, 1, 1, TimeUnit.SECONDS);
    }

    public synchronized void stop() {
        if (timer != null) {
            timer.shutdownNow();
            timer = null;
        }
        if (ACTIVE == this) {
            ACTIVE = null;
        }
    }

    public boolean isEnabled() {
        return intervalMs > 0;
    }

    /** Xếp lưu cho tối đa {@link #MAX_PER_SWEEP} người đến hạn; trả về số người đã xếp. */
    public int sweep() {
        if (intervalMs <= 0 || Maintenance.isRunning || online == null) {
            return 0;
        }
        long now = clock.getAsLong();
        int dispatched = 0;
        for (Player player : online.get()) {
            if (dispatched >= MAX_PER_SWEEP) {
                break;
            }
            if (player != null && !player.beforeDispose && now - player.lastSavedAt >= intervalMs
                    && requestNow(player)) {
                dispatched++;
            }
        }
        return dispatched;
    }

    /**
     * Xếp lưu ngay một người. Đánh dấu trước để không xếp trùng; lưu lỗi thì thử lại sau
     * {@link #RETRY_MS} thay vì chờ hết chu kỳ.
     */
    public boolean requestNow(Player player) {
        if (player == null || intervalMs <= 0 || dispatcher == null || saver == null) {
            return false;
        }
        long previous = player.lastSavedAt;
        player.lastSavedAt = clock.getAsLong() - intervalMs + RETRY_MS;
        boolean queued = dispatcher.test(player, () -> {
            if (saver.test(player)) {
                player.lastSavedAt = clock.getAsLong();
            }
        });
        if (!queued) {
            player.lastSavedAt = previous;
        }
        return queued;
    }
}
