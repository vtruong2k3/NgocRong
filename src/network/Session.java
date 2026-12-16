package network;

import java.net.InetSocketAddress;
import java.io.IOException;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import interfaces.IKeySessionHandler;
import interfaces.IMessageHandler;
import interfaces.IMessageSendCollect;

import interfaces.ISession;
import consts.SocketType;

public class Session implements ISession {

    private static ISession instance;
    private static final AtomicInteger ID_INIT = new AtomicInteger(0);
    private SocketType socketType = SocketType.SERVER;
    private byte[] KEYS;
    private volatile boolean sentKey;
    public int id;
    private volatile Socket socket;
    private volatile boolean connected;
    private final NetworkMetrics metrics;
    private volatile Sender sender;
    private volatile Collector collector;
    private volatile QueueHandler queueHandler;
    private final Thread tSender;
    private final Thread tCollector;
    private final Thread tQueueHandler;
    private final AtomicBoolean senderStarted = new AtomicBoolean(false);
    private final AtomicBoolean collectorStarted = new AtomicBoolean(false);
    private final AtomicBoolean queueStarted = new AtomicBoolean(false);
    private final AtomicBoolean disconnected = new AtomicBoolean(false);
    private final AtomicBoolean disposed = new AtomicBoolean(false);
    private volatile IKeySessionHandler keyHandler;
    private volatile String ip;

    public static ISession gI() throws Exception {
        if (instance == null) {
            throw new Exception("Instance has not been initialized!");
        }
        return instance;
    }

    public Session(String host, int port) throws IOException {
        this(host, port, NetworkMetrics.DEFAULT);
    }

    public Session(String host, int port, NetworkMetrics metrics) throws IOException {
        this.id = 31072002;
        this.metrics = metrics != null ? metrics : NetworkMetrics.DEFAULT;
        this.ip = host;
        this.socket = new Socket(host, port);
        this.socket.setSendBufferSize(0x100000);
        this.socket.setReceiveBufferSize(0x100000);
        this.socketType = SocketType.CLIENT;
        this.connected = true;
        this.sender = new Sender(this, this.socket, Sender.DEFAULT_CAPACITY, Sender.DEFAULT_SLOW_DROP_THRESHOLD, this.metrics);
        this.collector = new Collector(this, this.socket, this.metrics);
        this.queueHandler = new QueueHandler(this, QueueHandler.DEFAULT_CAPACITY, this.metrics);
        this.tSender = new Thread(this.sender, "Sender - IP : " + this.ip);
        this.tCollector = new Thread(this.collector, "Collector - IP : " + this.ip);
        this.tQueueHandler = new Thread(this.queueHandler, "QueueHandler - IP : " + this.ip);
        this.metrics.recordThreadsCreated(3);
    }

    public Session(Socket socket) {
        this(socket, NetworkMetrics.DEFAULT);
    }

    public Session(Socket socket, NetworkMetrics metrics) {
        this.KEYS = "NguyenDucVuEntertainment".getBytes();
        this.id = ID_INIT.getAndIncrement();
        this.metrics = metrics != null ? metrics : NetworkMetrics.DEFAULT;
        this.socket = socket;
        try {
            this.socket.setSendBufferSize(0x100000);
            this.socket.setReceiveBufferSize(0x100000);
        } catch (SocketException ignored) {
        }
        this.socketType = SocketType.SERVER;
        this.connected = true;
        this.ip = socket.getRemoteSocketAddress() != null
                ? ((InetSocketAddress) socket.getRemoteSocketAddress()).getAddress().toString().replace("/", "")
                : "unknown";
        this.sender = new Sender(this, this.socket, Sender.DEFAULT_CAPACITY, Sender.DEFAULT_SLOW_DROP_THRESHOLD, this.metrics);
        this.collector = new Collector(this, this.socket, this.metrics);
        this.queueHandler = new QueueHandler(this, QueueHandler.DEFAULT_CAPACITY, this.metrics);
        this.tSender = new Thread(this.sender, "Sender - IP : " + this.ip);
        this.tCollector = new Thread(this.collector, "Collector - IP : " + this.ip);
        this.tQueueHandler = new Thread(this.queueHandler, "QueueHandler - IP : " + this.ip);
        this.metrics.recordThreadsCreated(3);
    }

    public void configureOutboundQueue(int capacity, int slowDropThreshold) {
        Sender s = this.sender;
        if (s != null) {
            s.configureQueue(capacity, slowDropThreshold);
        }
    }

    @Override
    public void sendMessage(Message msg) {
        if (msg == null) {
            return;
        }
        Sender s = this.sender;
        if (this.isConnected() && !disconnected.get() && s != null) {
            s.sendMessage(msg);
        } else {
            msg.cleanup();
        }
    }

    @Override
    public ISession setSendCollect(IMessageSendCollect collect) {
        Sender s = this.sender;
        Collector c = this.collector;
        if (s != null) {
            s.setSend(collect);
        }
        if (c != null) {
            c.setCollect(collect);
        }
        return this;
    }

    @Override
    public ISession setMessageHandler(IMessageHandler handler) {
        QueueHandler q = this.queueHandler;
        if (q != null) {
            q.setMessageHandler(handler);
        }
        return this;
    }

    @Override
    public ISession setKeyHandler(IKeySessionHandler handler) {
        this.keyHandler = handler;
        return this;
    }

    @Override
    public ISession startSend() {
        if (this.connected && !disconnected.get() && senderStarted.compareAndSet(false, true)) {
            metrics.recordSenderStarted();
            this.tSender.start();
        }
        return this;
    }

    @Override
    public ISession startCollect() {
        if (this.connected && !disconnected.get() && collectorStarted.compareAndSet(false, true)) {
            metrics.recordCollectorStarted();
            this.tCollector.start();
        }
        return this;
    }

    @Override
    public ISession startQueueHandler() {
        if (this.connected && !disconnected.get() && queueStarted.compareAndSet(false, true)) {
            metrics.recordQueueHandlerStarted();
            this.tQueueHandler.start();
        }
        return this;
    }

    @Override
    public ISession start() {
        startSend();
        startCollect();
        startQueueHandler();
        return this;
    }

    public boolean isSenderStarted() {
        return senderStarted.get();
    }

    public boolean isCollectorStarted() {
        return collectorStarted.get();
    }

    public boolean isQueueHandlerStarted() {
        return queueStarted.get();
    }

    public int getInboundQueueSize() {
        QueueHandler q = this.queueHandler;
        return q != null ? q.getQueueSize() : 0;
    }

    public int getOutboundQueueSize() {
        Sender s = this.sender;
        return s != null ? s.getQueueSize() : 0;
    }

    public boolean isDisposed() {
        return disposed.get();
    }

    public boolean awaitWorkersTerminated(long timeoutMs) throws InterruptedException {
        long deadline = System.currentTimeMillis() + Math.max(0L, timeoutMs);
        Thread[] threads = {this.tSender, this.tCollector, this.tQueueHandler};
        boolean[] started = {senderStarted.get(), collectorStarted.get(), queueStarted.get()};
        for (int i = 0; i < threads.length; i++) {
            if (started[i] && threads[i] != null) {
                long remaining = deadline - System.currentTimeMillis();
                if (remaining > 0) {
                    threads[i].join(remaining);
                }
                if (threads[i].isAlive()) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    public String getIP() {
        return this.ip;
    }

    @Override
    public long getID() {
        return this.id;
    }

    @Override
    public void disconnect() {
        if (!disconnected.compareAndSet(false, true)) {
            return;
        }
        this.connected = false;
        this.sentKey = false;
        metrics.recordDisconnect();
        Sender s = this.sender;
        if (s != null) {
            s.close();
        }
        Collector c = this.collector;
        if (c != null) {
            c.close();
        }
        QueueHandler q = this.queueHandler;
        if (q != null) {
            q.close();
        }
        Socket sock = this.socket;
        if (sock != null) {
            try {
                sock.close();
            } catch (IOException ignored) {
            }
        }
        this.dispose();
    }

    @Override
    public void dispose() {
        if (!disposed.compareAndSet(false, true)) {
            return;
        }
        this.connected = false;
        this.disconnected.set(true);
        metrics.recordDispose();
        Sender s = this.sender;
        if (s != null) {
            s.dispose();
        }
        Collector c = this.collector;
        if (c != null) {
            c.dispose();
        }
        QueueHandler q = this.queueHandler;
        if (q != null) {
            q.dispose();
        }
        Socket sock = this.socket;
        if (sock != null && !sock.isClosed()) {
            try {
                sock.close();
            } catch (IOException ignored) {
            }
        }
        this.socket = null;
        this.sender = null;
        this.collector = null;
        this.queueHandler = null;
        this.keyHandler = null;
        this.ip = null;
        SessionManager.gI().removeSession(this);
    }

    @Override
    public void sendKey() throws Exception {
        IKeySessionHandler handler = this.keyHandler;
        if (handler == null) {
            throw new Exception("Key handler has not been initialized!");
        }
        handler.sendKey(this);
    }

    @Override
    public void setKey(Message message) throws Exception {
        IKeySessionHandler handler = this.keyHandler;
        if (handler == null) {
            throw new Exception("Key handler has not been initialized!");
        }
        handler.setKey(this, message);
    }

    @Override
    public void setKey(byte[] key) {
        this.KEYS = key;
    }

    @Override
    public boolean sentKey() {
        return this.sentKey;
    }

    @Override
    public void setSentKey(boolean sent) {
        this.sentKey = sent;
    }

    @Override
    public void doSendMessage(Message msg) throws Exception {
        Sender s = this.sender;
        if (s != null && this.connected && !disconnected.get()) {
            s.doSendMessage(msg);
        }
    }

    @Override
    public boolean isConnected() {
        return this.connected && !disconnected.get();
    }

    @Override
    public byte[] getKey() {
        return this.KEYS;
    }

    @Override
    public SocketType getSocketType() {
        return this.socketType;
    }

    @Override
    public QueueHandler getQueueHandler() {
        return this.queueHandler;
    }

}
