package network;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import interfaces.ISession;

public class SessionManager {

    private static SessionManager instance;
    private final CopyOnWriteArrayList<ISession> sessions;
    private final ConcurrentHashMap<Long, ISession> sessionsById;

    public static SessionManager gI() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public SessionManager() {
        this.sessions = new CopyOnWriteArrayList<>();
        this.sessionsById = new ConcurrentHashMap<>();
    }

    public boolean putSession(ISession session) {
        if (session == null || !session.isConnected()) {
            return false;
        }
        if (this.sessions.addIfAbsent(session)) {
            this.sessionsById.put(session.getID(), session);
            NetworkMetrics.DEFAULT.recordSessionPut();
            return true;
        }
        return false;
    }

    public boolean removeSession(ISession session) {
        if (session == null) {
            boolean removedNull = this.sessions.removeIf(s -> s == null);
            return removedNull;
        }
        boolean removed = this.sessions.remove(session);
        this.sessionsById.remove(session.getID(), session);
        if (removed) {
            NetworkMetrics.DEFAULT.recordSessionRemoved();
        }
        return removed;
    }

    public List<ISession> getSessions() {
        return this.sessions;
    }

    public List<ISession> getSessionsSnapshot() {
        return new ArrayList<>(this.sessions);
    }

    public ISession findByID(long id) throws Exception {
        ISession found = this.sessionsById.get(id);
        if (found != null) {
            return found;
        }
        for (ISession session : this.sessions) {
            if (session != null && session.getID() == id) {
                return session;
            }
        }
        throw new Exception("Session " + id + " does not exist");
    }

    public int getNumSession() {
        return this.sessions.size();
    }
}
