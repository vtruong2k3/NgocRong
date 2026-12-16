package network;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Tracks network thread creation vs post-handshake activation, queue depth/wait times,
 * backpressure drops, and single-execution disconnect/dispose lifecycle counts (P1-05).
 */
public final class NetworkMetrics {

    public static final NetworkMetrics DEFAULT = new NetworkMetrics();

    public record Snapshot(
            long threadsCreated,
            long collectorsStarted,
            long queueHandlersStarted,
            long sendersStarted,
            long collectorsActive,
            long queueHandlersActive,
            long sendersActive,
            long handshakesCompleted,
            long inboundQueueDepth,
            long maxInboundQueueDepth,
            long inboundProcessed,
            long inboundDropped,
            long lastInboundWaitMs,
            long maxInboundWaitMs,
            long outboundQueueDepth,
            long maxOutboundQueueDepth,
            long outboundSent,
            long outboundDropped,
            long lastOutboundWaitMs,
            long maxOutboundWaitMs,
            long disconnectsExecuted,
            long disposesExecuted,
            long slowClientDisconnects,
            long sessionsPut,
            long sessionsRemoved) {
    }

    private final AtomicLong threadsCreated = new AtomicLong(0L);
    private final AtomicLong collectorsStarted = new AtomicLong(0L);
    private final AtomicLong queueHandlersStarted = new AtomicLong(0L);
    private final AtomicLong sendersStarted = new AtomicLong(0L);
    private final AtomicLong collectorsActive = new AtomicLong(0L);
    private final AtomicLong queueHandlersActive = new AtomicLong(0L);
    private final AtomicLong sendersActive = new AtomicLong(0L);
    private final AtomicLong handshakesCompleted = new AtomicLong(0L);

    private final AtomicLong inboundQueueDepth = new AtomicLong(0L);
    private final AtomicLong maxInboundQueueDepth = new AtomicLong(0L);
    private final AtomicLong inboundProcessed = new AtomicLong(0L);
    private final AtomicLong inboundDropped = new AtomicLong(0L);
    private final AtomicLong lastInboundWaitNanos = new AtomicLong(0L);
    private final AtomicLong maxInboundWaitNanos = new AtomicLong(0L);

    private final AtomicLong outboundQueueDepth = new AtomicLong(0L);
    private final AtomicLong maxOutboundQueueDepth = new AtomicLong(0L);
    private final AtomicLong outboundSent = new AtomicLong(0L);
    private final AtomicLong outboundDropped = new AtomicLong(0L);
    private final AtomicLong lastOutboundWaitNanos = new AtomicLong(0L);
    private final AtomicLong maxOutboundWaitNanos = new AtomicLong(0L);

    private final AtomicLong disconnectsExecuted = new AtomicLong(0L);
    private final AtomicLong disposesExecuted = new AtomicLong(0L);
    private final AtomicLong slowClientDisconnects = new AtomicLong(0L);
    private final AtomicLong sessionsPut = new AtomicLong(0L);
    private final AtomicLong sessionsRemoved = new AtomicLong(0L);

    public void recordThreadsCreated(int count) {
        threadsCreated.addAndGet(Math.max(0, count));
    }

    public void recordCollectorStarted() {
        collectorsStarted.incrementAndGet();
        collectorsActive.incrementAndGet();
    }

    public void recordCollectorStopped() {
        collectorsActive.updateAndGet(v -> v > 0 ? v - 1 : 0);
    }

    public void recordQueueHandlerStarted() {
        queueHandlersStarted.incrementAndGet();
        queueHandlersActive.incrementAndGet();
    }

    public void recordQueueHandlerStopped() {
        queueHandlersActive.updateAndGet(v -> v > 0 ? v - 1 : 0);
    }

    public void recordSenderStarted() {
        sendersStarted.incrementAndGet();
        sendersActive.incrementAndGet();
    }

    public void recordSenderStopped() {
        sendersActive.updateAndGet(v -> v > 0 ? v - 1 : 0);
    }

    public void recordHandshakeCompleted() {
        handshakesCompleted.incrementAndGet();
    }

    public void recordEnqueue(boolean inbound) {
        if (inbound) {
            long depth = inboundQueueDepth.incrementAndGet();
            maxInboundQueueDepth.accumulateAndGet(depth, Math::max);
        } else {
            long depth = outboundQueueDepth.incrementAndGet();
            maxOutboundQueueDepth.accumulateAndGet(depth, Math::max);
        }
    }

    public void recordDequeue(boolean inbound, long waitNanos) {
        long clampedWait = Math.max(0L, waitNanos);
        if (inbound) {
            inboundQueueDepth.updateAndGet(v -> v > 0 ? v - 1 : 0);
            inboundProcessed.incrementAndGet();
            lastInboundWaitNanos.set(clampedWait);
            maxInboundWaitNanos.accumulateAndGet(clampedWait, Math::max);
        } else {
            outboundQueueDepth.updateAndGet(v -> v > 0 ? v - 1 : 0);
            outboundSent.incrementAndGet();
            lastOutboundWaitNanos.set(clampedWait);
            maxOutboundWaitNanos.accumulateAndGet(clampedWait, Math::max);
        }
    }

    public void recordDrop(boolean inbound) {
        if (inbound) {
            inboundDropped.incrementAndGet();
        } else {
            outboundDropped.incrementAndGet();
        }
    }

    public void recordDrained(boolean inbound, int count) {
        if (count <= 0) {
            return;
        }
        if (inbound) {
            inboundQueueDepth.updateAndGet(v -> Math.max(0L, v - count));
        } else {
            outboundQueueDepth.updateAndGet(v -> Math.max(0L, v - count));
        }
    }

    public void recordDisconnect() {
        disconnectsExecuted.incrementAndGet();
    }

    public void recordDispose() {
        disposesExecuted.incrementAndGet();
    }

    public void recordSlowClientDisconnect() {
        slowClientDisconnects.incrementAndGet();
    }

    public void recordSessionPut() {
        sessionsPut.incrementAndGet();
    }

    public void recordSessionRemoved() {
        sessionsRemoved.incrementAndGet();
    }

    public Snapshot snapshot() {
        return new Snapshot(
                threadsCreated.get(),
                collectorsStarted.get(),
                queueHandlersStarted.get(),
                sendersStarted.get(),
                collectorsActive.get(),
                queueHandlersActive.get(),
                sendersActive.get(),
                handshakesCompleted.get(),
                inboundQueueDepth.get(),
                maxInboundQueueDepth.get(),
                inboundProcessed.get(),
                inboundDropped.get(),
                lastInboundWaitNanos.get() / 1_000_000L,
                maxInboundWaitNanos.get() / 1_000_000L,
                outboundQueueDepth.get(),
                maxOutboundQueueDepth.get(),
                outboundSent.get(),
                outboundDropped.get(),
                lastOutboundWaitNanos.get() / 1_000_000L,
                maxOutboundWaitNanos.get() / 1_000_000L,
                disconnectsExecuted.get(),
                disposesExecuted.get(),
                slowClientDisconnects.get(),
                sessionsPut.get(),
                sessionsRemoved.get());
    }
}
