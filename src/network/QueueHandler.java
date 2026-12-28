package network;

import lombok.NonNull;
import lombok.Setter;

import interfaces.IMessageHandler;
import interfaces.ISession;

public class QueueHandler implements Runnable {

    public static final int DEFAULT_CAPACITY = 500;

    private volatile ISession session;
    private volatile BoundedPacketQueue queue;
    private final NetworkMetrics metrics;
    @Setter
    private IMessageHandler messageHandler;

    public QueueHandler(@NonNull ISession session) {
        this(session, DEFAULT_CAPACITY, NetworkMetrics.DEFAULT);
    }

    public QueueHandler(@NonNull ISession session, int capacity, NetworkMetrics metrics) {
        this.session = session;
        this.metrics = metrics != null ? metrics : NetworkMetrics.DEFAULT;
        this.queue = new BoundedPacketQueue(capacity, true, this.metrics);
    }

    @Override
    public void run() {
        try {
            while (true) {
                ISession currentSession = this.session;
                BoundedPacketQueue activeQueue = this.queue;
                if (currentSession == null || activeQueue == null || activeQueue.isClosed() || !currentSession.isConnected()) {
                    break;
                }
                Message message = activeQueue.takeNext();
                if (message == null) {
                    break;
                }
                try {
                    IMessageHandler handler = this.messageHandler;
                    if (message instanceof InternalTaskMessage internal) {
                        if (currentSession.isConnected()) {
                            internal.run();
                        }
                    } else if (handler != null && currentSession.isConnected()) {
                        handler.onMessage(currentSession, message);
                    }
                } finally {
                    message.cleanup();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception ignored) {
        } finally {
            metrics.recordQueueHandlerStopped();
        }
    }

    public boolean addMessage(Message msg) {
        if (msg == null) {
            return false;
        }
        ISession currentSession = this.session;
        BoundedPacketQueue activeQueue = this.queue;
        if (currentSession == null || activeQueue == null || !currentSession.isConnected()) {
            msg.cleanup();
            return false;
        }
        return activeQueue.enqueue(msg);
    }

    public int getQueueSize() {
        BoundedPacketQueue activeQueue = this.queue;
        return activeQueue != null ? activeQueue.size() : 0;
    }

    public void close() {
        BoundedPacketQueue activeQueue = this.queue;
        if (activeQueue != null) {
            activeQueue.close();
        }
    }

    public void dispose() {
        close();
        this.session = null;
        this.messageHandler = null;
    }
}
