package server;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import services.Service;
import utils.Logger;

public class Maintenance extends Thread {

    @FunctionalInterface
    public interface Sleeper {
        void sleep(long millis) throws InterruptedException;
    }

    public static volatile boolean isRunning = false;
    public static volatile boolean isScheduled = false;

    private static Maintenance i;

    private final boolean syncGlobalFlags;
    private final LongSupplier clockMillis;
    private final Sleeper sleeper;
    private final Consumer<String> broadcaster;
    private final Runnable shutdownAction;
    private final Object stateLock = new Object();
    private final AtomicBoolean shutdownTriggered = new AtomicBoolean(false);

    private volatile boolean scheduled;
    private volatile boolean running;
    private volatile long pendingDurationMillis;
    private volatile Thread workerThread;
    private int time;

    private Maintenance() {
        this(true,
                System::currentTimeMillis,
                Thread::sleep,
                msg -> Service.gI().sendThongBaoAllPlayer(msg),
                () -> ServerManager.gI().close());
    }

    private Maintenance(boolean syncGlobalFlags, LongSupplier clockMillis, Sleeper sleeper,
            Consumer<String> broadcaster, Runnable shutdownAction) {
        this.syncGlobalFlags = syncGlobalFlags;
        this.clockMillis = clockMillis != null ? clockMillis : System::currentTimeMillis;
        this.sleeper = sleeper != null ? sleeper : Thread::sleep;
        this.broadcaster = broadcaster != null ? broadcaster : msg -> {};
        this.shutdownAction = shutdownAction != null ? shutdownAction : () -> {};
    }

    public static Maintenance gI() {
        if (i == null) {
            i = new Maintenance();
        }
        return i;
    }

    /** Creates an isolated maintenance coordinator for deterministic tests without mutating global flags. */
    public static Maintenance createForTest(LongSupplier clockMillis, Sleeper sleeper,
            Consumer<String> broadcaster, Runnable shutdownAction) {
        return new Maintenance(false, clockMillis, sleeper, broadcaster, shutdownAction);
    }

    public boolean isCountingDown() {
        return this.scheduled && !this.running;
    }

    public boolean isMaintenanceRunning() {
        return this.running;
    }

    public int getRemainingSeconds() {
        return Math.max(0, this.time);
    }

    /** Schedules maintenance after {@code duration} {@code unit}; keeps players active until countdown ends. */
    public boolean startAfter(long duration, TimeUnit unit) {
        if (!reserveCountdown(duration, unit)) {
            return false;
        }
        long durationMillis = this.pendingDurationMillis;
        Thread worker = new Thread(() -> executeCountdown(durationMillis), "Thread Bao Tri");
        worker.setDaemon(true);
        this.workerThread = worker;
        worker.start();
        return true;
    }

    /** Runs a reserved countdown synchronously on the caller thread (useful for deterministic clock tests). */
    public boolean runCountdownBlocking(long duration, TimeUnit unit) {
        if (!reserveCountdown(duration, unit)) {
            return false;
        }
        executeCountdown(this.pendingDurationMillis);
        return true;
    }

    private boolean reserveCountdown(long duration, TimeUnit unit) {
        if (duration <= 0 || unit == null) {
            return false;
        }
        long durationMillis = unit.toMillis(duration);
        if (durationMillis <= 0L) {
            return false;
        }
        synchronized (this.stateLock) {
            if (this.scheduled || this.running || this.shutdownTriggered.get()) {
                return false;
            }
            this.scheduled = true;
            this.pendingDurationMillis = durationMillis;
            this.time = (int) Math.min(Integer.MAX_VALUE, (durationMillis + 999L) / 1000L);
            if (this.syncGlobalFlags) {
                isScheduled = true;
            }
            return true;
        }
    }

    /** Compatibility entry point interpreted strictly in seconds. */
    public void start(int seconds) {
        startAfter(seconds, TimeUnit.SECONDS);
    }

    /** Compatibility entry point interpreted strictly in seconds. */
    public void startNew(int seconds) {
        startAfter(seconds, TimeUnit.SECONDS);
    }

    public void startImmediately() {
        synchronized (this.stateLock) {
            this.scheduled = true;
            if (this.syncGlobalFlags) {
                isScheduled = true;
            }
        }
        finishMaintenanceOnce();
    }

    @Override
    public void run() {
        long durationMillis = this.pendingDurationMillis;
        if (durationMillis <= 0L && this.time > 0) {
            durationMillis = this.time * 1000L;
        }
        if (durationMillis <= 0L) {
            return;
        }
        executeCountdown(durationMillis);
    }

    private void executeCountdown(long durationMillis) {
        long deadlineMillis = this.clockMillis.getAsLong() + durationMillis;
        long lastAnnouncedSeconds = Long.MAX_VALUE;
        while (!this.shutdownTriggered.get()) {
            long now = this.clockMillis.getAsLong();
            long remainingMillis = deadlineMillis - now;
            if (remainingMillis <= 0L) {
                break;
            }
            long remainingSeconds = (remainingMillis + 999L) / 1000L;
            this.time = (int) Math.min(Integer.MAX_VALUE, remainingSeconds);
            long stepSeconds;
            if (remainingSeconds > 60L) {
                long mod = remainingSeconds % 60L;
                stepSeconds = (mod == 0L) ? 60L : mod;
            } else {
                stepSeconds = 1L;
            }
            if (remainingSeconds < lastAnnouncedSeconds) {
                lastAnnouncedSeconds = remainingSeconds;
                String announcement = formatAnnouncement(remainingSeconds);
                this.broadcaster.accept(announcement);
                if (remainingSeconds > 60L) {
                    Logger.log(Logger.YELLOW, announcement + "\n");
                }
            }
            long targetRemainingSeconds = Math.max(0L, remainingSeconds - stepSeconds);
            long nextWakeMillis = deadlineMillis - targetRemainingSeconds * 1000L;
            while (!this.shutdownTriggered.get()) {
                long sleepMillis = nextWakeMillis - this.clockMillis.getAsLong();
                if (sleepMillis <= 0L) {
                    break;
                }
                try {
                    this.sleeper.sleep(sleepMillis);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        finishMaintenanceOnce();
    }

    public static String formatAnnouncement(long remainingSeconds) {
        if (remainingSeconds == 60L) {
            return "Hệ thống sẽ bảo trì sau 1 phút nữa hãy thoát game ngay để tránh mất mát vật phẩm.";
        }
        if (remainingSeconds < 60L) {
            return "Hệ thống sẽ bảo trì sau " + remainingSeconds + " giây nữa";
        }
        long hour = remainingSeconds / 3600L;
        long min = (remainingSeconds % 3600L) / 60L;
        long sec = remainingSeconds % 60L;
        String hourStr = (hour > 0L) ? hour + " giờ " : "";
        String minStr = (min > 0L) ? min + " phút " : "";
        String secStr = (sec > 0L) ? sec + " giây " : "";
        return "Hệ thống sẽ bảo trì sau " + hourStr + minStr + secStr + "nữa";
    }

    private void finishMaintenanceOnce() {
        if (!this.shutdownTriggered.compareAndSet(false, true)) {
            return;
        }
        synchronized (this.stateLock) {
            this.running = true;
            this.scheduled = true;
            this.time = 0;
            if (this.syncGlobalFlags) {
                isRunning = true;
                isScheduled = true;
            }
        }
        Thread worker = this.workerThread;
        if (worker != null && worker != Thread.currentThread()) {
            worker.interrupt();
        }
        Logger.log(Logger.YELLOW, "BEGIN MAINTENANCE\n");
        this.shutdownAction.run();
    }
}
