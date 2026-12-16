package matches.The23rdMartialArtCongress;

/*
 * @Author Coder: Nguyễn Tấn Tài
 * @Description: Ngọc Rồng Kiwi - Máy Chủ Chuẩn Teamobi 2025
 * @Group Zalo: https://zalo.me/g/toiyeuvietnam2025
 */
import matches.tournament.WorldMartialArtsTournamentManager;
import utils.Functions;
import consts.ConstPlayer;
import consts.ConstTournament;
import map.Zone;
import matches.DHVT;
import player.Player;
import server.Maintenance;
import player.Service.PlayerService;
import services.Service;
import services.TaskService;
import map.Service.ChangeMapService;
import utils.Util;

public final class WorldMartialArtsTournament implements Runnable {

    public Player player_1;
    public Player player_2;
    public Zone zone;
    public Player npc;
    public int timeUp;
    public int timeDown;
    public volatile boolean competing;
    public Player plWin;
    public Player plLose;
    public int typeEnd;
    private final int gemReward;
    private final int goldReward;
    private final boolean skipFinishDelays;
    private long competitionStartedAt;

    public WorldMartialArtsTournament(Player player_1, Player player_2, Zone zone, int gemReward, int goldReward) {
        this.player_1 = player_1;
        this.player_2 = player_2;
        this.zone = zone;
        this.gemReward = Math.max(0, gemReward);
        this.goldReward = Math.max(0, goldReward);
        this.skipFinishDelays = false;
        this.timeUp = 0;
        this.timeDown = 0;
        this.competing = true;
        this.init();
    }

    private WorldMartialArtsTournament(Player player_1, Player player_2, Zone zone, int gemReward, int goldReward,
            boolean skipFinishDelays) {
        this.player_1 = player_1;
        this.player_2 = player_2;
        this.zone = zone;
        this.gemReward = Math.max(0, gemReward);
        this.goldReward = Math.max(0, goldReward);
        this.skipFinishDelays = skipFinishDelays;
        this.timeUp = 0;
        this.timeDown = 180;
        this.competing = true;
    }

    /** Creates an isolated match without changing maps or starting a background thread for unit tests. */
    public static WorldMartialArtsTournament createForTest(Player player1, Player player2, Zone zone,
            int gemReward, int goldReward) {
        return new WorldMartialArtsTournament(player1, player2, zone, gemReward, goldReward, true);
    }

    /** Computes remaining round countdown in seconds from real elapsed competition millis (180..0). */
    public static int computeRemainingSeconds(long elapsedMillis) {
        long remainingMillis = Math.max(0L, 180_000L - Math.max(0L, elapsedMillis));
        return (int) ((remainingMillis + 999L) / 1000L);
    }

    private void init() {
        player_1.totalDamageTaken = 0;
        player_2.totalDamageTaken = 0;
        ChangeMapService.gI().changeMap(player_1, zone, 328, 262);
        ChangeMapService.gI().changeMap(player_2, zone, 443, 262);
        npc = zone.getNpc();
        Service.gI().setPos(npc, npc.location.x, 312);
        new Thread(this).start();
    }

    @Override
    public void run() {
        while (!Maintenance.isRunning && competing) {
            try {
                long startTime = System.currentTimeMillis();
                update();
                Functions.sleep(Math.max(150 - (System.currentTimeMillis() - startTime), 10));
            } catch (Exception e) {
                e.printStackTrace();
                dispose();
                break;
            }
        }
    }

    private void update() {
        if (timeUp < 23) {
            switch (timeUp) {
                case 6 -> {
                    Service.gI().chat(npc, "Trận đấu giữa " + player_1.name + " và " + player_2.name + " sắp diễn ra");
                    Service.gI().setPos0(player_1, 328, 312);
                    Service.gI().setPos0(player_2, 443, 312);
                    player_1.nPoint.setFullHpMp();
                    PlayerService.gI().sendInfoHpMp(player_1);
                    player_2.nPoint.setFullHpMp();
                    PlayerService.gI().sendInfoHpMp(player_2);
                }
                case 9 ->
                    Service.gI().chat(npc, "Xin quý vị khán giả cho 1 tràng pháo tay cổ vũ cho 2 đấu thủ nào");
                case 11 ->
                    Service.gI().chat(npc, "Mọi người hãy ổn định chỗ ngồi, trận đấu sẽ bắt đầu sau 3 giây nữa");
                case 13 ->
                    Service.gI().chat(npc, "3");
                case 15 ->
                    Service.gI().chat(npc, "2");
                case 17 ->
                    Service.gI().chat(npc, "1");
                case 19 ->
                    Service.gI().chat(npc, "Trận đấu bắt đầu");
                case 22 -> {
                    try {
                        Service.gI().setPos(npc, npc.location.x, 10000);
                        Service.gI().setPos0(player_1, 328, 312);
                        Service.gI().setPos0(player_2, 443, 312);
                        PlayerService.gI().changeAndSendTypePK(player_1, ConstPlayer.PK_PVP);
                        PlayerService.gI().changeAndSendTypePK(player_2, ConstPlayer.PK_PVP);
                        Service.gI().sendPVP(player_1, player_2);
                        Service.gI().sendPVP(player_2, player_1);
                        new DHVT(player_1, player_2);
                        competitionStartedAt = System.currentTimeMillis();
                        timeDown = 180;
                    } catch (Exception e) {
                        leaveMap();
                    }
                }
            }
            timeUp++;
            if (competing) {
                leaveMap();
            }
            return;
        }

        if (competitionStartedAt == 0) {
            return;
        }
        long elapsedMillis = System.currentTimeMillis() - competitionStartedAt;
        timeDown = computeRemainingSeconds(elapsedMillis);
        fallOut();
        if (!competing) {
            return;
        }
        die();
        if (!competing) {
            return;
        }
        leaveMap();
        if (competing && elapsedMillis >= 180_000L) {
            timeOut();
        }
    }

    private void timeOut() {
        if (player_1 != null && player_2 != null && player_1.zone != null && player_2.zone != null) {
            if (player_1.totalDamageTaken < player_2.totalDamageTaken) {
                plWin = player_1;
                plLose = player_2;
            } else {
                plWin = player_2;
                plLose = player_1;
            }
        } else if (player_1 != null && player_1.zone == null) {
            plWin = player_2;
            plLose = player_1;
        } else if (player_2 != null && player_2.zone == null) {
            plWin = player_1;
            plLose = player_2;
        }
        typeEnd = 0;
        finish();
    }

    private void die() {
        try {
            if (player_2.isDie()) {
                plWin = player_1;
                plLose = player_2;
                typeEnd = 2;
                finish();
            } else if (player_1.isDie()) {
                plWin = player_2;
                plLose = player_1;
                typeEnd = 2;
                finish();
            }
        } catch (Exception e) {
        }
    }

    private void leaveMap() {
        try {
            if (player_2 == null || player_2.zone == null || !player_2.zone.equals(zone) || player_2.zone.map.mapId != 51) {
                plWin = player_1;
                plLose = player_2;
                typeEnd = 3;
                finish();
            } else if (player_1 == null || player_1.zone == null || !player_1.zone.equals(zone) || player_1.zone.map.mapId != 51) {
                plWin = player_2;
                plLose = player_1;
                typeEnd = 3;
                finish();
            }
        } catch (Exception e) {
        }
    }

    private boolean fallOutCheck(Player pl) {
        return pl.location.x < 158 || pl.location.x > 610 || pl.location.y > 320;
    }

    private void fallOut() {
        if (player_1 != null && player_2 != null && player_1.zone != null && player_2.zone != null) {
            if (fallOutCheck(player_1)) {
                plWin = player_2;
                plLose = player_1;
                typeEnd = 1;
                finish();
            } else if (fallOutCheck(player_2)) {
                plWin = player_1;
                plLose = player_2;
                typeEnd = 1;
                finish();
            }
        }
    }

    public synchronized void finish() {
        if (!competing) {
            return;
        }
        competing = false;
        try {
            thongBao();
            if (plWin != null) {       
                if (WorldMartialArtsTournamentManager.gI().listWait.isEmpty() && WorldMartialArtsTournamentManager.gI().listTournaments.size() == 1) {
                    WorldMartialArtsTournamentManager.gI().reward(plWin);
                } else {
                    WorldMartialArtsTournamentManager.gI().listWait.add(plWin.id);
                }
            }
            // Các thông báo và xử lý cho người thắng
            if (plWin != null && plWin.zone != null) {
                plWin.thongBaoChangeMap = true;
                plWin.textThongBaoChangeMap = ConstTournament.TEXT_THANG_VONG_NAY;
                PlayerService.gI().changeAndSendTypePK(plWin, ConstPlayer.NON_PK);
                Service.gI().sendPlayerVS(plWin, plLose, (byte) 0);
            }

            // Các xử lý cho người thua
            if (plLose != null && plLose.zone != null) {
                plLose.thongBaoThua = true;
                plLose.textThongBaoThua = ConstTournament.TEXT_CHIA_BUON;
                PlayerService.gI().changeAndSendTypePK(plLose, ConstPlayer.NON_PK);
                Service.gI().sendPlayerVS(plLose, plWin, (byte) 0);
            }

            // Xử lý thưởng cho người thắng
            if (!skipFinishDelays) {
                Functions.sleep(250);
            }
            if (plWin != null) {
                if (goldReward > 0) {
                    long previousGold = plWin.inventory.gold;
                    plWin.inventory.addGold(goldReward);
                    long awardedGold = plWin.inventory.gold - previousGold;
                    if (awardedGold > 0) {
                        Service.gI().sendThongBao(plWin, "Bạn vừa nhận thưởng " + awardedGold + " vàng");
                    } else {
                        Service.gI().sendThongBao(plWin, "Vàng đã đạt giới hạn tối đa, không thể cộng thêm");
                    }
                } else if (gemReward > 0) {
                    int previousGem = plWin.inventory.gem;
                    plWin.inventory.gem = (int) Math.min(Integer.MAX_VALUE,
                            (long) plWin.inventory.gem + gemReward);
                    int awardedGem = plWin.inventory.gem - previousGem;
                    if (awardedGem > 0) {
                        Service.gI().sendThongBao(plWin, "Bạn vừa nhận thưởng " + awardedGem + " ngọc");
                    } else {
                        Service.gI().sendThongBao(plWin, "Ngọc đã đạt giới hạn tối đa, không thể cộng thêm");
                    }
                }
                Service.gI().sendMoney(plWin);
                // Quà rơi thêm của trận đấu, tách biệt với thưởng tiền/ngọc và thưởng vô địch.
                if (plWin.zone != null) {
                    Service.gI().dropAndPickItem(plWin, 190, Util.nextInt(10000, 1000000));
                }
            }

            // Di chuyển người thắng và thua
            if (npc != null && npc.location != null) {
                Service.gI().setPos(npc, npc.location.x, 312);
                npcChat();
            }
            if (!skipFinishDelays) {
                Functions.sleep(4750);
            }

            if (plWin != null && plWin.zone != null) {
                plWin.nPoint.setFullHpMp();
                PlayerService.gI().sendInfoHpMp(plWin);
                Zone pl2z = ChangeMapService.gI().getMapCanJoin(plWin, 52);
                ChangeMapService.gI().changeMap(plWin, pl2z, Util.nextInt(200, 500), 336);
            }
            if (plLose != null && plLose.zone != null && plLose.zone.map.mapId != plLose.gender + 21 && plLose.thongBaoThua) {
                Zone pl1z = ChangeMapService.gI().getMapCanJoin(plLose, plLose.gender + 21);
                ChangeMapService.gI().changeMap(plLose, pl1z, Util.nextInt(200, 500), 1);
                if (plLose.isDie()) {
                    Service.gI().hsChar(plLose, plLose.nPoint.hpMax, plLose.nPoint.mpMax);
                }
            }
            Service.gI().setPos(npc, npc.location.x, 112);
        } catch (Exception e) {
        }
        this.dispose();
    }

    private void thongBao() {
        switch (typeEnd) {
            case 0 -> {

            }
            case 1 -> {
            }
            case 2 -> {
                Service.gI().sendThongBao(plWin, ConstTournament.TEXT_DOI_THU_KIET_SUC);
            }
            case 3 -> {
                Service.gI().sendThongBao(plWin, ConstTournament.TEXT_DOI_THU_BO_CUOC_ROI_MAP);
                Service.gI().sendThongBao(plLose, ConstTournament.TEXT_XU_THUA_BO_CHAY);
            }
        }
    }

    private void npcChat() {
        switch (typeEnd) {
            case 0 -> {
                Service.gI().chat(npc, ConstTournament.TEXT_NPC_CHAT_HET_GIO.replaceAll("%1", plWin.name));
            }
            case 1 -> {
                Service.gI().chat(npc, ConstTournament.TEXT_NPC_CHAT_ROI_DAI.replaceAll("%1", plWin.name));
            }
            case 2 -> {
                Service.gI().chat(npc, ConstTournament.TEXT_NPC_CHAT_DOI_THU_KIET_SUC.replaceAll("%1", plWin.name));
            }
            case 3 -> {
                Service.gI().chat(npc, ConstTournament.TEXT_NPC_CHAT_DOI_THU_BO_CUOC_ROI_MAP.replaceAll("%1", plWin.name));
            }
        }
    }

    public void dispose() {
        competing = false;
        player_1 = null;
        player_2 = null;
        plWin = null;
        plLose = null;
        npc = null;
        zone = null;
        WorldMartialArtsTournamentManager.gI().removeWMAT(this);
    }
}
