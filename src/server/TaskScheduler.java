package server;

import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BooleanSupplier;
import utils.Logger;

/**
 * Centralized lifecycle coordinator for one-shot delays, keyed effect expirations, bounded file
 * logging, and short non-blocking periodic dungeon/zone ticks (P1-04).
 */
public final class TaskScheduler {

    public static final int DEFAULT_LOG_QUEUE_CAPACITY = 1024;
    public static final int DEFAULT_WORKER_QUEUE_CAPACITY = 2048;

    public static final TaskScheduler DEFAULT = new TaskScheduler(DEFAULT_LOG_QUEUE_CAPACITY);

    public static final class LoopHandle {
        private final AtomicBoolean cancelled = new AtomicBoolean(false);
        private final Set<LoopHandle> registry;
        private volatile ScheduledFuture<?> future;

        private LoopHandle(Set<LoopHandle> registry) {
            this.registry = registry;
        }

        private void attach(ScheduledFuture<?> future) {
            this.future = future;
            if (cancelled.get() && future != null) {
                future.cancel(false);
            }
        }

        public void cancel() {
            if (cancelled.compareAndSet(false, true)) {
                registry.remove(this);
                ScheduledFuture<?> current = this.future;
                if (current != null) {
                    current.cancel(false);
                }
            }
        }

        public boolean isCancelled() {
            return cancelled.get();
        }
    }

    private static final class KeyedEntry {
        private final long generation;
        private final AtomicBoolean cancelled = new AtomicBoolean(false);
        private volatile ScheduledFuture<?> future;

        private KeyedEntry(long generation) {
            this.generation = generation;
        }

        private void attach(ScheduledFuture<?> future) {
            this.future = future;
            if (cancelled.get() && future != null) {
                future.cancel(false);
            }
        }

        private void cancel() {
            if (cancelled.compareAndSet(false, true)) {
                ScheduledFuture<?> current = this.future;
                if (current != null) {
                    current.cancel(false);
                }
            }
        }
    }

    public record Stats(
            int activeLoops,
            int activeKeyedTasks,
            int pendingFileLogs,
            long droppedFileLogs,
            long completedOneShotTasks,
            long taskErrors,
            boolean shuttingDown) {
    }

    private final ScheduledExecutorService scheduler;
    private final ThreadPoolExecutor oneShotWorker;
    private final ThreadPoolExecutor fileLogWorker;
    private final Set<LoopHandle> activeLoops = ConcurrentHashMap.newKeySet();
    private final ConcurrentHashMap<Object, KeyedEntry> keyedTasks = new ConcurrentHashMap<>();
    private final AtomicLong generationSeq = new AtomicLong(0L);
    private final AtomicLong droppedFileLogs = new AtomicLong(0L);
    private final AtomicLong completedOneShotTasks = new AtomicLong(0L);
    private final AtomicLong taskErrors = new AtomicLong(0L);
    private volatile boolean shuttingDown;

    public TaskScheduler(int logQueueCapacity) {
        this(clampThreads(Runtime.getRuntime().availableProcessors(), 2, 8),
                clampThreads(Runtime.getRuntime().availableProcessors(), 2, 8),
                logQueueCapacity);
    }

    public TaskScheduler(int schedulerThreads, int workerThreads, int logQueueCapacity) {
        int schedPool = Math.max(1, schedulerThreads);
        int workPool = Math.max(1, workerThreads);
        int logCap = Math.max(1, logQueueCapacity);

        this.scheduler = Executors.newScheduledThreadPool(schedPool, daemonFactory("nro-scheduler-"));
        this.oneShotWorker = new ThreadPoolExecutor(
                workPool,
                workPool,
                30L,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(DEFAULT_WORKER_QUEUE_CAPACITY),
                daemonFactory("nro-worker-"),
                new ThreadPoolExecutor.CallerRunsPolicy());
        this.oneShotWorker.allowCoreThreadTimeOut(true);

        this.fileLogWorker = new ThreadPoolExecutor(
                1,
                1,
                0L,
                TimeUnit.MILLISECONDS,
                new ArrayBlockingQueue<>(logCap),
                daemonFactory("nro-file-log-"),
                (r, exec) -> droppedFileLogs.incrementAndGet());
    }

    private static int clampThreads(int count, int min, int max) {
        return Math.max(min, Math.min(max, count));
    }

    private static ThreadFactory daemonFactory(String prefix) {
        AtomicInteger idx = new AtomicInteger(1);
        return runnable -> {
            Thread thread = new Thread(runnable, prefix + idx.getAndIncrement());
            thread.setDaemon(true);
            return thread;
        };
    }

    private void runGuarded(Runnable task) {
        if (task == null) {
            return;
        }
        try {
            task.run();
        } catch (Throwable t) {
            taskErrors.incrementAndGet();
            Logger.error("TaskScheduler uncaught task error: " + t.getClass().getSimpleName() + " - " + t.getMessage() + "\n");
        }
    }

    /** Schedules a one-shot task on the shared scheduler after delayMs milliseconds. */
    public ScheduledFuture<?> scheduleOnce(Runnable task, long delayMs) {
        if (shuttingDown || task == null) {
            return null;
        }
        try {
            return scheduler.schedule(() -> {
                runGuarded(task);
                completedOneShotTasks.incrementAndGet();
            }, Math.max(0L, delayMs), TimeUnit.MILLISECONDS);
        } catch (RejectedExecutionException e) {
            return null;
        }
    }

    /**
     * Schedules a single-key delayed task; re-scheduling the same key cancels any older pending
     * execution so stale timers cannot undo renewed effects.
     */
    public long scheduleKeyedOnce(Object key, Runnable task, long delayMs) {
        if (shuttingDown || key == null || task == null) {
            return -1L;
        }
        long gen = generationSeq.incrementAndGet();
        KeyedEntry next = new KeyedEntry(gen);
        keyedTasks.compute(key, (k, existing) -> {
            if (existing != null) {
                existing.cancel();
            }
            return next;
        });
        try {
            ScheduledFuture<?> future = scheduler.schedule(() -> {
                try {
                    if (next.cancelled.get() || keyedTasks.get(key) != next) {
                        return;
                    }
                    runGuarded(task);
                    completedOneShotTasks.incrementAndGet();
                } finally {
                    keyedTasks.remove(key, next);
                }
            }, Math.max(0L, delayMs), TimeUnit.MILLISECONDS);
            next.attach(future);
            if (shuttingDown) {
                cancelKey(key);
            }
            return gen;
        } catch (RejectedExecutionException e) {
            keyedTasks.remove(key, next);
            return -1L;
        }
    }

    public boolean cancelKey(Object key) {
        if (key == null) {
            return false;
        }
        KeyedEntry existing = keyedTasks.remove(key);
        if (existing != null) {
            existing.cancel();
            return true;
        }
        return false;
    }

    /**
     * Schedules short periodic step invocations without locking a pool thread in a blocking loop;
     * stops automatically once continueRunning returns false or cancel() is called.
     */
    public LoopHandle scheduleLoop(BooleanSupplier continueRunning, Runnable step, long periodMs) {
        if (shuttingDown || step == null || continueRunning == null) {
            return null;
        }
        long delay = Math.max(10L, periodMs);
        LoopHandle handle = new LoopHandle(activeLoops);
        activeLoops.add(handle);
        Runnable tickTask = () -> {
            if (handle.isCancelled() || shuttingDown || !continueRunning.getAsBoolean()) {
                handle.cancel();
                return;
            }
            runGuarded(step);
            if (handle.isCancelled() || shuttingDown || !continueRunning.getAsBoolean()) {
                handle.cancel();
            }
        };
        try {
            ScheduledFuture<?> future = scheduler.scheduleWithFixedDelay(tickTask, delay, delay, TimeUnit.MILLISECONDS);
            handle.attach(future);
            if (shuttingDown) {
                handle.cancel();
            }
            return handle;
        } catch (RejectedExecutionException e) {
            handle.cancel();
            return null;
        }
    }

    public void submitOneShot(Runnable task) {
        if (shuttingDown || task == null) {
            return;
        }
        try {
            oneShotWorker.execute(() -> {
                runGuarded(task);
                completedOneShotTasks.incrementAndGet();
            });
        } catch (RejectedExecutionException e) {
            // Shutdown in progress
        }
    }

    /** Enqueues a file-log write onto a single-threaded bounded queue to prevent thread exhaustion. */
    public boolean submitFileLog(Runnable writeTask) {
        if (shuttingDown || writeTask == null) {
            droppedFileLogs.incrementAndGet();
            return false;
        }
        try {
            long droppedBefore = droppedFileLogs.get();
            fileLogWorker.execute(() -> runGuarded(writeTask));
            return droppedFileLogs.get() == droppedBefore;
        } catch (RejectedExecutionException e) {
            droppedFileLogs.incrementAndGet();
            return false;
        }
    }

    public Stats stats() {
        return new Stats(
                activeLoops.size(),
                keyedTasks.size(),
                fileLogWorker.getQueue().size(),
                droppedFileLogs.get(),
                completedOneShotTasks.get(),
                taskErrors.get(),
                shuttingDown);
    }

    public void shutdown() {
        shuttingDown = true;
        for (LoopHandle handle : activeLoops) {
            handle.cancel();
        }
        activeLoops.clear();
        for (Object key : keyedTasks.keySet()) {
            cancelKey(key);
        }
        scheduler.shutdownNow();
        oneShotWorker.shutdownNow();
        fileLogWorker.shutdownNow();
        try {
            scheduler.awaitTermination(500L, TimeUnit.MILLISECONDS);
            oneShotWorker.awaitTermination(500L, TimeUnit.MILLISECONDS);
            fileLogWorker.awaitTermination(500L, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
