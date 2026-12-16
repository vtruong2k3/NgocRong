package server;
import data.BlackGokuManager;
import database.PlayerDAO;
import map.ItemMap;
import npc.NpcFactory;
import player.Player;
import network.SessionManager;
import interfaces.ISession;
import network.MySession;
import services.Service;
import map.Service.ChangeMapService;
import services.shenron.SummonDragon;
import services.func.Input;
import services.func.TransactionService;
import services.dungeon.NgocRongNamecService;
import utils.Functions;
import utils.Logger;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import services.shenron.SummonDragonNamek;
import utils.Util;

public class Client implements Runnable {

    private static Client instance;

    private final Object indexLock = new Object();
    private final Map<Long, Player> players_id = new HashMap<>();
    private final Map<Integer, Player> players_userId = new HashMap<>();
    private final Map<String, Player> players_name = new HashMap<>();
    private final List<Player> players = new ArrayList<>();

    private Client() {
        this(true);
    }

    private Client(boolean startUpdater) {
        if (startUpdater) {
            Executors.newSingleThreadExecutor().submit(this, "Update Client");
        }
    }

    /** Creates an unstarted isolated Client registry for unit/concurrency tests. */
    public static Client createIsolatedForTest() {
        return new Client(false);
    }

    public static Client gI() {
        if (instance == null) {
            instance = new Client();
        }
        return instance;
    }

    public void put(Player player) {
        if (player == null) {
            return;
        }
        synchronized (this.indexLock) {
            Player existingById = this.players_id.put(player.id, player);
            if (existingById != null && existingById != player) {
                this.players.remove(existingById);
                if (existingById.name != null) {
                    this.players_name.remove(existingById.name, existingById);
                }
            }
            if (player.name != null) {
                this.players_name.entrySet().removeIf(e -> e.getValue() == player && !player.name.equals(e.getKey()));
                this.players_name.put(player.name, player);
            }
            MySession session = player.getSession();
            if (session != null) {
                this.players_userId.entrySet().removeIf(e -> e.getValue() == player && e.getKey() != session.userId);
                this.players_userId.put(session.userId, player);
            }
            if (!this.players.contains(player)) {
                this.players.add(player);
            }
        }
    }

    public void refreshPlayerName(Player player, String oldName, String newName) {
        if (player == null) {
            return;
        }
        synchronized (this.indexLock) {
            if (oldName != null && !oldName.equals(newName)) {
                this.players_name.remove(oldName, player);
            }
            if (newName != null) {
                this.players_name.put(newName, player);
            }
        }
    }

    public void removeIndexEntries(Player player) {
        if (player == null) {
            return;
        }
        synchronized (this.indexLock) {
            this.players_id.remove(player.id, player);
            Player mappedById = this.players_id.get(player.id);
            if (mappedById == null || mappedById == player) {
                this.players_id.remove(player.id);
            }
            if (player.name != null) {
                this.players_name.remove(player.name, player);
            }
            this.players_name.values().removeIf(p -> p == player || p.id == player.id);
            MySession session = player.getSession();
            if (session != null) {
                this.players_userId.remove(session.userId, player);
            }
            this.players_userId.values().removeIf(p -> p == player || p.id == player.id);
            this.players.removeIf(p -> p == player || p.id == player.id);
        }
    }

    public List<Player> getPlayers() {
        return Collections.unmodifiableList(getPlayersSnapshot());
    }

    public List<Player> getPlayersSnapshot() {
        synchronized (this.indexLock) {
            return new ArrayList<>(this.players);
        }
    }

    public void removePlayer(Player player) {
        if (player != null) {
            removeAndReport(player);
        }
    }

    private void remove(MySession session) {
        removeAndReport(session);
    }

    private boolean removeAndReport(MySession session) {
        boolean saved = true;
        if (session.player != null) {
            saved = this.removeAndReport(session.player);
            session.player.dispose();
        }
        if (session.joinedGame) {
            session.joinedGame = false;
            try {
                BlackGokuManager.executeUpdate("update account set last_time_logout = ? where id = ?", new Timestamp(System.currentTimeMillis()), session.userId);
            } catch (Exception e) {
                Logger.logException(Client.class, e);
            }
        }
        ServerManager.recordDisconnect(session);
        return saved;
    }

    private void remove(Player player) {
        removeAndReport(player);
    }

    private boolean removeAndReport(Player player) {
        if (player == null) {
            return true;
        }
        this.removeIndexEntries(player);
        player.stopManagedUpdates();
        PlayerUpdateCoordinator.DEFAULT.unregisterPlayer(player.id);
        NpcFactory.clearMenuObject(player.id);
        Input.clearMenuObject(player.id);
        SummonDragon.clearSelectionOnDisconnect(player.id);
        if (!player.beforeDispose) {
            player.beforeDispose = true;
            if (player.zone != null && player.zone.map != null) {
                player.mapIdBeforeLogout = player.zone.map.mapId;
            }
            if (player.idNRNM != -1 && player.zone != null) {
                ItemMap itemMap = new ItemMap(player.zone, player.idNRNM, 1, player.location.x, player.location.y, -1);
                Service.gI().dropItemMap(player.zone, itemMap);
                NgocRongNamecService.gI().pNrNamec[player.idNRNM - 353] = "";
                NgocRongNamecService.gI().idpNrNamec[player.idNRNM - 353] = -1;
                player.idNRNM = -1;
            }
            if (player.zone != null) {
                ChangeMapService.gI().exitMap(player);
            }
            TransactionService.gI().cancelTrade(player);
            if (player.clan != null) {
                player.clan.removeMemberOnline(null, player);
            }
           if (SummonDragon.gI().playerSummonShenron != null
                    && SummonDragon.gI().playerSummonShenron.id == player.id) {
                SummonDragon.gI().isPlayerDisconnect = true;
            }
            if (SummonDragonNamek.gI().playerSummonShenron != null
                    && SummonDragonNamek.gI().playerSummonShenron.id == player.id) {
                SummonDragonNamek.gI().isPlayerDisconnect = true;
            }
            if (player.shenronEvent != null) {
                player.shenronEvent.isPlayerDisconnect = true;
            }
            if (player.mobMe != null) {
                player.mobMe.mobMeDie();
            }
            if (player.pet != null) {
                if (player.pet.mobMe != null) {
                    player.pet.mobMe.mobMeDie();
                }
                if (player.pet.zone != null) {
                    ChangeMapService.gI().exitMap(player.pet);
                }
            }
        }
        return PlayerDAO.tryUpdatePlayer(player);
    }

    public boolean kickSession(MySession session) {
        if (session != null) {
            boolean saved = this.removeAndReport(session);
            session.disconnect();
            return saved;
        }
        return true;
    }

    public Player getPlayer(long playerId) {
        synchronized (this.indexLock) {
            return this.players_id.get(playerId);
        }
    }

    public Player getPlayerByUser(int userId) {
        synchronized (this.indexLock) {
            return this.players_userId.get(userId);
        }
    }

    public Player getPlayer(String name) {
        if (name == null) {
            return null;
        }
        synchronized (this.indexLock) {
            return this.players_name.get(name);
        }
    }

    public record ClientShutdownResult(int attempted, int saved, List<Long> failedPlayerIds) {
    }

    public void close() {
        closeWithReport(pl -> {
            if (pl.getSession() != null) {
                return this.kickSession(pl.getSession());
            }
            boolean ok = this.removeAndReport(pl);
            pl.dispose();
            return ok;
        });
    }

    /** Disconnects and saves every tracked player snapshot, returning reconciliation counts and failed IDs. */
    public ClientShutdownResult closeWithReport() {
        return closeWithReport(pl -> {
            if (pl.getSession() != null) {
                return this.kickSession(pl.getSession());
            }
            boolean ok = this.removeAndReport(pl);
            pl.dispose();
            return ok;
        });
    }

    /** Testable shutdown hook allowing deterministic failure injection per player. */
    public ClientShutdownResult closeWithReport(java.util.function.Predicate<Player> saver) {
        Logger.log(Logger.YELLOW, "BEGIN KICK OUT SESSION " + getPlayersSnapshot().size() + "\n");
        int attempted = 0;
        int saved = 0;
        List<Long> failedPlayerIds = new ArrayList<>();
        while (true) {
            Player pl;
            synchronized (this.indexLock) {
                if (this.players.isEmpty()) {
                    break;
                }
                pl = this.players.remove(0);
                removeIndexEntries(pl);
            }
            if (pl == null) {
                continue;
            }
            attempted++;
            boolean ok = false;
            try {
                ok = saver.test(pl);
            } catch (Exception e) {
                Logger.logException(Client.class, e, "Unexpected failure saving player id=" + pl.id);
            }
            if (ok) {
                saved++;
            } else {
                failedPlayerIds.add(pl.id);
            }
        }
        if (failedPlayerIds.isEmpty()) {
            Logger.success("SUCCESSFUL\n");
        } else {
            Logger.error("FAILED SAVING PLAYERS: " + failedPlayerIds + "\n");
        }
        return new ClientShutdownResult(attempted, saved, failedPlayerIds);
    }

    private void update() {
        List<ISession> snapshot = SessionManager.gI().getSessionsSnapshot();
        for (int i = snapshot.size() - 1; i >= 0; i--) {
            ISession s = snapshot.get(i);
            if (!(s instanceof MySession session)) {
                if (s == null) {
                    SessionManager.gI().removeSession(null);
                }
                continue;
            }
            if (session.timeWait > 0) {
                session.timeWait--;
                if (session.timeWait == 0) {
                    kickSession(session);
                }
            }
        }
    }
    public Player getPlayerByID(int playerId) {
        synchronized (this.indexLock) {
            Player byId = this.players_id.get((long) playerId);
            if (byId != null) {
                return byId;
            }
            for (int i = 0; i < this.players.size(); i++) {
                Player player = this.players.get(i);
                if (player != null && player.id == playerId) {
                    return player;
                }
            }
            return null;
        }
    }
    @Override
    public void run() {
        while (ServerManager.isRunning) {
            long st = System.currentTimeMillis();
            try {
                update();
            } catch (Exception e) {
                e.printStackTrace();
            }
            Functions.sleep(Math.max(1000 - (System.currentTimeMillis() - st), 10));
        }
    }
}
