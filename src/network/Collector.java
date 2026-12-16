package network;

import java.net.Socket;

import lombok.Setter;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;
import interfaces.IMessageSendCollect;
import interfaces.ISession;
import interfaces.ISessionAcceptHandler;
import consts.Cmd_message;
import consts.SocketType;

public final class Collector implements Runnable {

    private volatile ISession session;
    private volatile DataInputStream dis;
    private final NetworkMetrics metrics;
    private final AtomicBoolean closed = new AtomicBoolean(false);
    @Setter
    private IMessageSendCollect collect;

    public Collector(ISession session, Socket socket) {
        this(session, socket, NetworkMetrics.DEFAULT);
    }

    public Collector(ISession session, Socket socket, NetworkMetrics metrics) {
        this.session = session;
        this.metrics = metrics != null ? metrics : NetworkMetrics.DEFAULT;
        this.setSocket(socket);
    }

    public Collector setSocket(Socket socket) {
        try {
            dis = new DataInputStream(socket.getInputStream());
        } catch (IOException ignored) {
        }
        return this;
    }

    @Override
    public void run() {
        ISession activeSession = this.session;
        try {
            while (!closed.get() && (activeSession = this.session) != null && activeSession.isConnected()) {
                IMessageSendCollect reader = this.collect;
                DataInputStream input = this.dis;
                if (reader == null || input == null) {
                    break;
                }
                final Message msg = reader.readMessage(activeSession, input);
                if (msg == null) {
                    break;
                }
                if (msg.command == Cmd_message.GET_SESSION_ID) {
                    if (activeSession.getSocketType() == SocketType.SERVER) {
                        activeSession.sendKey();
                        metrics.recordHandshakeCompleted();
                    } else {
                        activeSession.setKey(msg);
                    }
                    msg.cleanup();
                } else {
                    QueueHandler queueHandler = activeSession.getQueueHandler();
                    if (queueHandler != null) {
                        queueHandler.addMessage(msg);
                    } else {
                        msg.cleanup();
                    }
                }
            }
        } catch (Exception ignored) {
        } finally {
            metrics.recordCollectorStopped();
            ISession sessionToClose = activeSession != null ? activeSession : this.session;
            if (sessionToClose != null) {
                try {
                    ISessionAcceptHandler handler = Network.gI().getAcceptHandler();
                    if (handler != null) {
                        handler.sessionDisconnect(sessionToClose);
                    }
                } catch (Exception ignored) {
                }
                sessionToClose.disconnect();
            }
        }
    }

    public void close() {
        if (closed.compareAndSet(false, true)) {
            DataInputStream input = this.dis;
            if (input != null) {
                try {
                    input.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    public void dispose() {
        close();
        session = null;
        dis = null;
        collect = null;
    }
}
