package matches.tournament;

/*
 * @Author Coder: Nguyễn Tấn Tài
 * @Description: Ngọc Rồng Kiwi - Máy Chủ Chuẩn Teamobi 2025
 * @Group Zalo: https://zalo.me/g/toiyeuvietnam2025
 */
import matches.The23rdMartialArtCongress.WorldMartialArtsTournamentService;
import matches.The23rdMartialArtCongress.WorldMartialArtsTournament;
import utils.Functions;
import consts.ConstTournament;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.NonNull;
import utils.Logger;
import map.Map;
import map.Zone;
import player.Player;
import server.Client;
import server.Maintenance;
import map.Service.MapService;
import services.Service;
import services.TaskService;
import utils.TimeUtil;
import utils.Util;

public class WorldMartialArtsTournamentManager implements Runnable {

    private final Object stateLock = new Object();

    public List<Long> listReg = Collections.synchronizedList(new ArrayList<>());
    public List<Long> listWait = Collections.synchronizedList(new ArrayList<>());
    public List<String> listChamp = Collections.synchronizedList(new ArrayList<>());

    public String cupName;
    public String[] time;
    public int gem;
    public int gold;
    public int round;

    public long lastUpdateTime;
    public boolean canReg;
    public int nextTime;

    public int lastMins;

    public long lastWaitTime;
    public int waitTime;
    public long lastTime;

    public List<String> chatText;

    public List<WorldMartialArtsTournament> listTournaments;

    private static WorldMartialArtsTournamentManager instance;

    public static WorldMartialArtsTournamentManager gI() {
        if (instance == null) {
            instance = new WorldMartialArtsTournamentManager();
        }
        return instance;
    }

    public static WorldMartialArtsTournamentManager createIsolatedForTest() {
        return new WorldMartialArtsTournamentManager();
    }

    public WorldMartialArtsTournamentManager() {
        listTournaments = Collections.synchronizedList(new ArrayList<>());
        chatText = Collections.synchronizedList(new ArrayList<>());
        lastTime = System.currentTimeMillis();
    }

    public boolean isPlayerRegistered(long playerId) {
        synchronized (this.stateLock) {
            return this.listReg.contains(playerId);
        }
    }

    public int getRegisteredCount() {
        synchronized (this.stateLock) {
            return this.listReg.size();
        }
    }

    public boolean tryRegisterPlayer(long playerId) {
        synchronized (this.stateLock) {
            if (this.listReg.contains(playerId) || this.listWait.contains(playerId)) {
                return false;
            }
            this.listReg.add(playerId);
            return true;
        }
    }

    public boolean unregisterPlayer(long playerId) {
        synchronized (this.stateLock) {
            return this.listReg.remove(Long.valueOf(playerId));
        }
    }

    public boolean isChampion(String name) {
        if (name == null) {
            return false;
        }
        synchronized (this.stateLock) {
            return this.listChamp.contains(name);
        }
    }

    public void addWaitPlayerIfAbsent(long playerId) {
        synchronized (this.stateLock) {
            if (!this.listWait.contains(playerId)) {
                this.listWait.add(playerId);
            }
        }
    }

    public List<String> getChatTextSnapshot() {
        synchronized (this.stateLock) {
            return new ArrayList<>(this.chatText);
        }
    }

    public void finishOrQueueWinner(Player plWin) {
        if (plWin == null) {
            return;
        }
        boolean soleChampion;
        synchronized (this.stateLock) {
            soleChampion = this.listWait.isEmpty() && this.listTournaments.size() == 1;
            if (soleChampion) {
                if (plWin.name != null && !this.listChamp.contains(plWin.name)) {
                    this.listChamp.add(plWin.name);
                }
                this.listReg.clear();
                this.listWait.clear();
            } else if (!this.listWait.contains(plWin.id)) {
                this.listWait.add(plWin.id);
            }
        }
        if (soleChampion) {
            sendChampionRewardDrops(plWin);
        }
    }

    @Override
    public void run() {
        while (!Maintenance.isRunning) {
            try {
                long start = System.currentTimeMillis();
                if (Util.isAfterMidnight(lastTime)) {
                    synchronized (this.stateLock) {
                        listChamp.clear();
                    }
                    lastTime = System.currentTimeMillis();
                }
                if (Util.canDoWithTime(lastUpdateTime, 1000)) {
                    lastUpdateTime = System.currentTimeMillis();
                    int tour = WorldMartialArtsTournamentService.getTournament();
                    canReg = TimeUtil.getCurrMin() < ConstTournament.MINS_MAX_CAN_REG && tour != -1;
                    if (tour != -1) {
                        gem = ConstTournament.tournamentGems[tour];
                        gold = ConstTournament.tournamentGolds[tour];
                        cupName = ConstTournament.tournamentNames[tour];
                        update();
                    }
                    nextTime = WorldMartialArtsTournamentService.getNextTournamentTime();
                }
                updateChatText();
                Functions.sleep(Math.max(1000 - (System.currentTimeMillis() - start), 10));
            } catch (Exception e) {
                Logger.logException(WorldMartialArtsTournamentManager.class, e, "Lỗi vòng lặp giải đấu WMAT");
            }
        }
    }

    public void updateChatText() {
        List<String> champsSnapshot;
        synchronized (this.stateLock) {
            champsSnapshot = new ArrayList<>(this.listChamp);
        }
        List<String> updated = new ArrayList<>();
        updated.add("Đại hội võ thuật thế giới là một giải đấu uy tín bậc nhất");

        if (champsSnapshot.isEmpty()) {
            updated.add("Với những đấu thủ huyền thoại như Sôn Gô Ku, Thiên Xin Hăng ... đã từng đạt chức vô địch");
        } else {
            updated.add("Với những nhà vô địch giải trước là " + String.join(",", champsSnapshot) + " ...");
        }

        if (canReg) {
            updated.add("Bạn hãy nhanh chân đăng ký ngay bây giờ, giải đấu sẽ bắt đầu vào lúc " + TimeUtil.getCurrHour() + "h30");
        } else if (TimeUtil.getCurrMin() < ConstTournament.MINS_START) {
            updated.add("Giải đấu tiếp theo sẽ diễn ra vào lúc " + WorldMartialArtsTournamentService.getNextTournamentTime() + "h");
        } else {
            updated.add("Đang trong thời gian thi đấu, xin chờ đến " + WorldMartialArtsTournamentService.getNextTournamentTime() + "h để đăng ký");
        }

        synchronized (this.stateLock) {
            chatText.clear();
            chatText.addAll(updated);
        }
    }

    public void update() {
        if (TimeUtil.getCurrMin() > ConstTournament.MINS_END) {
            round = 0;
            List<WorldMartialArtsTournament> snapshot;
            synchronized (this.stateLock) {
                snapshot = new ArrayList<>(listTournaments);
            }
            for (int i = snapshot.size() - 1; i >= 0; i--) {
                WorldMartialArtsTournament wmat = snapshot.get(i);
                if (wmat != null) {
                    wmat.finish();
                }
            }
        } else if (TimeUtil.getCurrMin() >= ConstTournament.MINS_START) {
            Player soleWinner = null;
            boolean shouldPromptWait = false;
            List<Long> matchIds = null;
            List<Player> disqualifiedPlayers = null;
            Player byePlayer = null;
            synchronized (this.stateLock) {
                if (listWait.size() == 1 && listReg.isEmpty() && listTournaments.isEmpty()) {
                    soleWinner = getPlayerById(listWait.get(0));
                    if (soleWinner != null) {
                        if (soleWinner.name != null && !listChamp.contains(soleWinner.name)) {
                            listChamp.add(soleWinner.name);
                        }
                        listReg.clear();
                        listWait.clear();
                    }
                } else {
                    if (round > 0) {
                        if (listWait.size() > 1 && listTournaments.isEmpty() && waitTime - (System.currentTimeMillis() - lastWaitTime) > 30000) {
                            lastWaitTime = System.currentTimeMillis();
                            waitTime = 30000;
                            shouldPromptWait = true;
                        }
                        if (listWait.size() > 1 && listReg.isEmpty() && listTournaments.isEmpty() && Util.canDoWithTime(lastWaitTime, waitTime)) {
                            for (Long id : listWait) {
                                if (!listReg.contains(id)) {
                                    listReg.add(id);
                                }
                            }
                            listWait.clear();
                        }
                        if (lastMins != TimeUtil.getCurrMin()) {
                            lastMins = TimeUtil.getCurrMin();
                            shouldPromptWait = true;
                        }
                    }
                    if (!listReg.isEmpty() && listTournaments.isEmpty()) {
                        round++;
                        disqualifiedPlayers = new ArrayList<>();
                        for (int i = listReg.size() - 1; i >= 0; i--) {
                            Player pl = getPlayerById(listReg.get(i));
                            if (pl != null && pl.zone != null) {
                                if (pl.zone.map.mapId != 52) {
                                    disqualifiedPlayers.add(pl);
                                    listReg.remove(i);
                                }
                            } else {
                                listReg.remove(i);
                            }
                        }

                        if (listReg.size() % 2 != 0) {
                            Player plHup = getPlayerById(listReg.remove(listReg.size() - 1));
                            if (plHup != null) {
                                if (!listWait.contains(plHup.id)) {
                                    listWait.add(plHup.id);
                                }
                                byePlayer = plHup;
                            }
                        }

                        matchIds = new ArrayList<>(listReg);
                        listReg.clear();
                        lastWaitTime = System.currentTimeMillis();
                        waitTime = 240000;
                    }
                }
            }
            if (soleWinner != null) {
                sendChampionRewardDrops(soleWinner);
                return;
            }
            if (shouldPromptWait) {
                sendWaitNotify();
            }
            if (disqualifiedPlayers != null) {
                for (Player pl : disqualifiedPlayers) {
                    Service.gI().sendThongBao(pl, ConstTournament.TEXT_TRUAT_QUYEN);
                }
            }
            if (byePlayer != null) {
                Service.gI().sendThongBao(byePlayer, ConstTournament.TEXT_DOI_THU_BO_CUOC);
            }
            if (matchIds != null && matchIds.size() >= 2) {
                for (int i = 0; i < matchIds.size() - 1; i += 2) {
                    Player p1 = getPlayerById(matchIds.get(i));
                    Player p2 = getPlayerById(matchIds.get(i + 1));
                    Zone z = getZoneTournament();
                    if (p1 != null && p2 != null && z != null) {
                        WorldMartialArtsTournament wmat = new WorldMartialArtsTournament(p1, p2, z, gem, gold);
                        addWMAT(wmat);
                    }
                }
            }
        } else {
            round = 0;
            if (lastMins != TimeUtil.getCurrMin()) {
                lastMins = TimeUtil.getCurrMin();
                List<Long> regSnapshot;
                synchronized (this.stateLock) {
                    regSnapshot = new ArrayList<>(listReg);
                }
                for (int i = regSnapshot.size() - 1; i >= 0; i--) {
                    try {
                        Player pl = getPlayerById(regSnapshot.get(i));
                        if (pl != null && pl.zone != null) {
                            Service.gI().sendThongBao(pl, "Trận đấu của bạn sẽ diễn ra trong vòng " + (ConstTournament.MINS_START - TimeUtil.getCurrMin()) + " phút nữa");
                        }
                    } catch (Exception e) {
                    }
                }
            }
        }
    }

    public void sendWaitNotify() {
        List<Long> waitSnapshot;
        synchronized (this.stateLock) {
            if (listWait.isEmpty()) {
                return;
            }
            waitSnapshot = new ArrayList<>(listWait);
        }
        for (int i = waitSnapshot.size() - 1; i >= 0; i--) {
            try {
                Player pl = getPlayerById(waitSnapshot.get(i));
                if (pl != null && pl.zone != null) {
                    Service.gI().sendThongBao(pl, "Trận đấu của bạn sẽ diễn ra trong vòng " + TimeUtil.getTimeLeft(lastWaitTime, waitTime / 1000) + " nữa");
                }
            } catch (Exception e) {
            }
        }
    }

    public void reward(Player pl) {
        if (pl == null) {
            return;
        }
        synchronized (this.stateLock) {
            if (pl.name != null && !listChamp.contains(pl.name)) {
                listChamp.add(pl.name);
            }
            listReg.clear();
            listWait.clear();
        }
        sendChampionRewardDrops(pl);
    }

    private void sendChampionRewardDrops(Player pl) {
        Service.gI().dropAndPickItem(pl, 77, 50);
        Service.gI().sendThongBao(pl, ConstTournament.TEXT_VO_DICH);
        for (int i = 220; i < 225; i++) {
            Service.gI().dropAndPickItemDNC(pl, i);
        }
        String msg = ConstTournament.TEXT_KHOE_VO_DICH.replaceAll("%1", pl.name).replaceAll("%2", ConstTournament.tournamentNames[WorldMartialArtsTournamentService.getTournament()]);
        Service.gI().sendThongBaoToAnotherNotMe(pl, msg);
    }

    public void addWMAT(WorldMartialArtsTournament wmat) {
        if (wmat == null) {
            return;
        }
        synchronized (this.stateLock) {
            if (!listTournaments.contains(wmat)) {
                listTournaments.add(wmat);
            }
        }
    }

    public void removeWMAT(WorldMartialArtsTournament wmat) {
        if (wmat == null) {
            return;
        }
        synchronized (this.stateLock) {
            listTournaments.remove(wmat);
        }
    }

    public boolean checkPlayer(long id) {
        synchronized (this.stateLock) {
            return listWait.contains(id);
        }
    }

    public Zone getZoneTournament() {
        Map map = MapService.gI().getMapById(51);
        Zone zone = null;
        try {
            if (map != null) {
                int zoneId = 0;
                while (zoneId < map.zones.size()) {
                    Zone zonez = map.zones.get(zoneId);
                    if (getWMAT(zonez) == null) {
                        zone = zonez;
                        break;
                    }
                    zoneId++;
                }
            }
        } catch (Exception e) {
        }
        return zone;
    }

    public WorldMartialArtsTournament getWMAT(@NonNull Zone zone) {
        synchronized (this.stateLock) {
            for (WorldMartialArtsTournament wmat : listTournaments) {
                if (wmat != null && zone.equals(wmat.zone)) {
                    return wmat;
                }
            }
            return null;
        }
    }

    public Player getPlayerById(long id) {
        try {
            return Client.gI().getPlayer(id);
        } catch (Exception e) {
        }
        return null;
    }
}
