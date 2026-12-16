package network;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Bounded FIFO packet queue shared by QueueHandler (inbound) and Sender (outbound) with instant
 * sentinel wake-up on close, wait-time instrumentation, and overflow protection (P1-05).
 */
final class BoundedPacketQueue {

    private record EnqueuedPacket(Message message, long enqueuedNanos) {
        boolean isSentinel() {
            return message == null;
        }
    }

    private static final EnqueuedPacket WAKE_SENTINEL = new EnqueuedPacket(null, 0L);

    private final int capacity;
    private final boolean inbound;
    private final NetworkMetrics metrics;
    private final BlockingQueue<EnqueuedPacket> queue;
    private final Object lock = new Object();
    private final AtomicBoolean closed = new AtomicBoolean(false);
    private final AtomicInteger localDepth = new AtomicInteger(0);
    private final AtomicInteger consecutiveDrops = new AtomicInteger(0);

    BoundedPacketQueue(int capacity, boolean inbound, NetworkMetrics metrics) {
        this.capacity = Math.max(1, capacity);
        this.inbound = inbound;
        this.metrics = metrics != null ? metrics : NetworkMetrics.DEFAULT;
        this.queue = new LinkedBlockingQueue<>(this.capacity);
    }

    boolean enqueue(Message msg) {
        if (msg == null) {
            return false;
        }
        synchronized (lock) {
            if (closed.get()) {
                msg.cleanup();
                return false;
            }
            if (!queue.offer(new EnqueuedPacket(msg, System.nanoTime()))) {
                msg.cleanup();
                consecutiveDrops.incrementAndGet();
                metrics.recordDrop(inbound);
                return false;
            }
            consecutiveDrops.set(0);
            localDepth.incrementAndGet();
            metrics.recordEnqueue(inbound);
            return true;
        }
    }

    Message takeNext() throws InterruptedException {
        if (closed.get()) {
            return null;
        }
        EnqueuedPacket packet = queue.take();
        if (packet.isSentinel()) {
            return null;
        }
        synchronized (lock) {
            localDepth.updateAndGet(v -> v > 0 ? v - 1 : 0);
            if (closed.get()) {
                if (packet.message() != null) {
                    packet.message().cleanup();
                }
                metrics.recordDrained(inbound, 1);
                return null;
            }
            metrics.recordDequeue(inbound, System.nanoTime() - packet.enqueuedNanos());
            return packet.message();
        }
    }

    void close() {
        synchronized (lock) {
            if (closed.compareAndSet(false, true)) {
                drainAndCleanupQueued();
                while (!queue.offer(WAKE_SENTINEL)) {
                    EnqueuedPacket head = queue.poll();
                    if (head != null && head.message() != null) {
                        head.message().cleanup();
                        localDepth.updateAndGet(v -> v > 0 ? v - 1 : 0);
                        metrics.recordDrained(inbound, 1);
                    }
                }
            }
        }
    }

    private void drainAndCleanupQueued() {
        List<EnqueuedPacket> drained = new ArrayList<>();
        queue.drainTo(drained);
        int messageCount = 0;
        for (EnqueuedPacket packet : drained) {
            if (packet != null && packet.message() != null) {
                packet.message().cleanup();
                messageCount++;
            }
        }
        if (messageCount > 0) {
            final int removed = messageCount;
            localDepth.updateAndGet(v -> Math.max(0, v - removed));
            metrics.recordDrained(inbound, removed);
        }
    }

    int size() {
        return localDepth.get();
    }

    int capacity() {
        return capacity;
    }

    int consecutiveDrops() {
        return consecutiveDrops.get();
    }

    boolean isClosed() {
        return closed.get();
    }
}
