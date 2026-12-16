package network;

import java.net.Socket;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;

import lombok.NonNull;
import interfaces.IMessageSendCollect;
import interfaces.ISession;

public final class Sender implements Runnable {

    public static final int DEFAULT_CAPACITY = 2048;
    public static final int DEFAULT_SLOW_DROP_THRESHOLD = 32;

    private volatile ISession session;
    private volatile BoundedPacketQueue queue;
    private final NetworkMetrics metrics;
    private volatile int slowDropThreshold;
    private volatile DataOutputStream dos;
    private volatile IMessageSendCollect sendCollect;
    private final AtomicBoolean closed = new AtomicBoolean(false);

    public Sender(@NonNull ISession session, @NonNull Socket socket) {
        this(session, socket, DEFAULT_CAPACITY, DEFAULT_SLOW_DROP_THRESHOLD, NetworkMetrics.DEFAULT);
    }

    public Sender(@NonNull ISession session, @NonNull Socket socket, int capacity, int slowDropThreshold, NetworkMetrics metrics) {
        this.session = session;
        this.metrics = metrics != null ? metrics : NetworkMetrics.DEFAULT;
        this.slowDropThreshold = Math.max(0, slowDropThreshold);
        this.queue = new BoundedPacketQueue(capacity, false, this.metrics);
        this.setSocket(socket);
    }

    public void configureQueue(int capacity, int slowDropThreshold) {
        BoundedPacketQueue oldQueue = this.queue;
        this.slowDropThreshold = Math.max(0, slowDropThreshold);
        this.queue = new BoundedPacketQueue(capacity, false, this.metrics);
        if (oldQueue != null) {
            oldQueue.close();
        }
    }

    public Sender setSocket(@NonNull Socket socket) {
        try {
            this.dos = new DataOutputStream(socket.getOutputStream());
        } catch (IOException ignored) {
        }
        return this;
    }

    @Override
    public void run() {
        try {
            while (!closed.get()) {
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
                    doSendMessage(message);
                } finally {
                    message.cleanup();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception ignored) {
        } finally {
            metrics.recordSenderStopped();
        }
    }

    public synchronized void doSendMessage(Message message) throws Exception {
        ISession currentSession = this.session;
        IMessageSendCollect senderImpl = this.sendCollect;
        DataOutputStream out = this.dos;
        if (closed.get() || message == null || currentSession == null || !currentSession.isConnected()
                || senderImpl == null || out == null) {
            return;
        }
        senderImpl.doSendMessage(currentSession, out, message);
    }

    public boolean sendMessage(Message msg) {
        if (msg == null) {
            return false;
        }
        ISession currentSession = this.session;
        BoundedPacketQueue activeQueue = this.queue;
        if (closed.get() || currentSession == null || activeQueue == null || !currentSession.isConnected()) {
            msg.cleanup();
            return false;
        }
        boolean enqueued = activeQueue.enqueue(msg);
        if (!enqueued && slowDropThreshold > 0 && activeQueue.consecutiveDrops() >= slowDropThreshold) {
            metrics.recordSlowClientDisconnect();
            currentSession.disconnect();
        }
        return enqueued;
    }

    public int getQueueSize() {
        BoundedPacketQueue activeQueue = this.queue;
        return activeQueue != null ? activeQueue.size() : 0;
    }

    public void setSend(IMessageSendCollect sendCollect) {
        this.sendCollect = sendCollect;
    }

    public void close() {
        if (closed.compareAndSet(false, true)) {
            BoundedPacketQueue activeQueue = this.queue;
            if (activeQueue != null) {
                activeQueue.close();
            }
            DataOutputStream out = this.dos;
            if (out != null) {
                try {
                    out.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    public void dispose() {
        close();
        this.session = null;
        this.sendCollect = null;
        this.dos = null;
    }
}
