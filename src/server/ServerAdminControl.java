package server;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import network.SessionManager;
import services.Service;

/**
 * Validated server administration actions shared by the desktop control panel and tests.
 */
public final class ServerAdminControl {

    public static final int MIN_EXP_RATE = 1;
    public static final int MAX_EXP_RATE = 100;
    public static final int MAX_NOTICE_LENGTH = 500;
    public static final long MAX_MAINTENANCE_SECONDS = 86_400L;

    public static final ServerAdminControl DEFAULT = new ServerAdminControl(
            () -> Client.gI().getPlayers().size(),
            () -> SessionManager.gI().getNumSession(),
            () -> Manager.RATE_EXP_SERVER,
            rate -> Manager.RATE_EXP_SERVER = (byte) rate,
            text -> Service.gI().sendThongBaoAllPlayer(text),
            text -> ServerNotify.gI().notify(text),
            Maintenance.gI());

    public enum NoticeMode {
        POPUP_AND_MARQUEE,
        POPUP_ONLY,
        MARQUEE_ONLY
    }

    public record ServerStatusSnapshot(
            int onlinePlayers,
            int sessions,
            int expRate,
            boolean countingDown,
            int remainingSeconds,
            boolean running) {
    }

    private final IntSupplier onlinePlayersSupplier;
    private final IntSupplier sessionCountSupplier;
    private final IntSupplier expRateSupplier;
    private final IntConsumer expRateWriter;
    private final Consumer<String> popupBroadcaster;
    private final Consumer<String> marqueeBroadcaster;
    private final Maintenance maintenance;

    public ServerAdminControl(
            IntSupplier onlinePlayersSupplier,
            IntSupplier sessionCountSupplier,
            IntSupplier expRateSupplier,
            IntConsumer expRateWriter,
            Consumer<String> popupBroadcaster,
            Consumer<String> marqueeBroadcaster,
            Maintenance maintenance) {
        this.onlinePlayersSupplier = onlinePlayersSupplier != null ? onlinePlayersSupplier : () -> 0;
        this.sessionCountSupplier = sessionCountSupplier != null ? sessionCountSupplier : () -> 0;
        this.expRateSupplier = expRateSupplier != null ? expRateSupplier : () -> MIN_EXP_RATE;
        this.expRateWriter = expRateWriter != null ? expRateWriter : rate -> {};
        this.popupBroadcaster = popupBroadcaster != null ? popupBroadcaster : msg -> {};
        this.marqueeBroadcaster = marqueeBroadcaster != null ? marqueeBroadcaster : msg -> {};
        this.maintenance = maintenance != null ? maintenance : Maintenance.gI();
    }

    /** Sends a trimmed global announcement (1..500 chars) to online players using the chosen channel(s). */
    public boolean sendServerNotice(String message, NoticeMode mode) {
        if (message == null) {
            return false;
        }
        String normalized = message.trim();
        if (normalized.isEmpty() || normalized.length() > MAX_NOTICE_LENGTH) {
            return false;
        }
        NoticeMode effectiveMode = mode != null ? mode : NoticeMode.POPUP_AND_MARQUEE;
        if (effectiveMode == NoticeMode.POPUP_AND_MARQUEE || effectiveMode == NoticeMode.POPUP_ONLY) {
            popupBroadcaster.accept(normalized);
        }
        if (effectiveMode == NoticeMode.POPUP_AND_MARQUEE || effectiveMode == NoticeMode.MARQUEE_ONLY) {
            marqueeBroadcaster.accept(normalized);
        }
        return true;
    }

    /** Updates the live server EXP multiplier (1..100) and optionally broadcasts the change to all players. */
    public boolean updateExpRate(int rate, boolean announce) {
        if (rate < MIN_EXP_RATE || rate > MAX_EXP_RATE) {
            return false;
        }
        expRateWriter.accept(rate);
        if (announce) {
            sendServerNotice("Máy chủ đã điều chỉnh tỉ lệ EXP toàn server thành x" + rate, NoticeMode.POPUP_AND_MARQUEE);
        }
        return true;
    }

    /** Schedules maintenance countdown in seconds (1..86400); returns false if invalid or already scheduled. */
    public boolean scheduleMaintenance(long seconds) {
        if (seconds <= 0L || seconds > MAX_MAINTENANCE_SECONDS) {
            return false;
        }
        return maintenance.startAfter(seconds, TimeUnit.SECONDS);
    }

    /** Triggers immediate graceful shutdown through the shared Maintenance coordinator. */
    public void maintainImmediately() {
        maintenance.startImmediately();
    }

    /** Captures a point-in-time server status view for the UI status bar and tests. */
    public ServerStatusSnapshot snapshot() {
        return new ServerStatusSnapshot(
                Math.max(0, onlinePlayersSupplier.getAsInt()),
                Math.max(0, sessionCountSupplier.getAsInt()),
                expRateSupplier.getAsInt(),
                maintenance.isCountingDown(),
                maintenance.getRemainingSeconds(),
                maintenance.isMaintenanceRunning());
    }
}
