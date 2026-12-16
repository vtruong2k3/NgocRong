package server;
import data.BlackGokuManager;
import database.PlayerDAO;
import lombok.Getter;
import map.ItemMap;
import player.Player;
import network.SessionManager;
import interfaces.ISession;
import network.MySession;
import services.Service;
import map.Service.ChangeMapService;
import services.shenron.SummonDragon;
import services.func.TransactionService;
import services.dungeon.NgocRongNamecService;
import utils.Functions;
import utils.Logger;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import services.shenron.SummonDragonNamek;
import utils.Util;

public class Client implements Runnable {

    private static Client instance;

    private final Map<Long, Player> players_id = new HashMap<>();
    private final Map<Integer, Player> players_userId = new HashMap<>();
    private final Map<String, Player> players_name = new HashMap<>();
    @Getter
    private final List<Player> players = new ArrayList<>();

    private Client() {
        Executors.newSingleThreadExecutor().submit(this, "Update Client");
    }

    public static Client gI() {
        if (instance == null) {
            instance = new Client();
        }
        return instance;
    }

    public void put(Player player) {
        if (!players_id.containsKey(player.id)) {
            this.players_id.put(player.id, player);
        }
        if (!players_name.containsValue(player)) {
            this.players_name.put(player.name, player);
        }
        if (player.getSession() != null && !players_userId.containsValue(player)) {
            this.players_userId.put(player.getSession().userId, player);
        }
        synchronized (this.players) {
            if (!players.contains(player)) {
                this.players.add(player);
            }
        }
    }

    public List<Player> getPlayersSnapshot() {
        synchronized (this.players) {
            return new ArrayList<>(this.players);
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
        this.players_id.remove(player.id);
        this.players_name.remove(player.name);
        if (player.getSession() != null) {
            this.players_userId.remove(player.getSession().userId);
        }
        synchronized (this.players) {
            this.players.remove(player);
        }
        player.stopManagedUpdates();
        PlayerUpdateCoordinator.DEFAULT.unregisterPlayer(player.id);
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
        return this.players_id.get(playerId);
    }

    public Player getPlayerByUser(int userId) {
        return this.players_userId.get(userId);
    }

    public Player getPlayer(String name) {
        return this.players_name.get(name);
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
        Logger.log(Logger.YELLOW, "BEGIN KICK OUT SESSION " + players.size() + "\n");
        int attempted = 0;
        int saved = 0;
        List<Long> failedPlayerIds = new ArrayList<>();
        while (true) {
            Player pl;
            synchronized (this.players) {
                if (players.isEmpty()) {
                    break;
                }
                pl = players.remove(0);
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
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            if (player != null && player.id == playerId) {
                return player;
            }
        }
        return null;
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
