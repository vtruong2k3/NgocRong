package dungeon;
import utils.Functions;
import boss.Boss;
import boss.TreasureUnderSea.TrungUyXanhLo;
import clan.Clan;
import map.TrapMap;
import map.Zone;
import mob.Mob;
import player.Player;
import services.ItemTimeService;
import map.Service.MapService;
import services.Service;
import map.Service.ChangeMapService;
import utils.Util;

import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import server.Maintenance;
import server.TaskScheduler;
import map.Service.ItemMapService;
import utils.TimeUtil;

@Data
public class TreasureUnderSea implements Runnable {

    public static final long POWER_CAN_GO_TO_DBKB = 2000000000;
    public static final int AVAILABLE = 50;
    public static final int TIME_BAN_DO_KHO_BAU = 1800000;

    public int id;
    public byte level;
    public final List<Zone> zones;

    public Clan clan;
    public boolean isOpened;
    private long lastTimeOpen;
    private boolean kickoutbdkb;
    private long timeKickOutBDKB;
    private Boss boss;
    private long lastTimeSendNotify;
    private boolean allCharactersDead;
    private transient TaskScheduler.LoopHandle updateTask;

    public void addZone(Zone zone) {
        this.zones.add(zone);
    }

    public TreasureUnderSea(int id) {
        this.id = id;
        this.zones = new ArrayList<>();
    }

    private synchronized void startUpdateLoop() {
        stopUpdateLoop();
        this.updateTask = TaskScheduler.DEFAULT.scheduleLoop(() -> !Maintenance.isRunning && this.isOpened, this::update, 150L);
    }

    private synchronized void stopUpdateLoop() {
        if (this.updateTask != null) {
            this.updateTask.cancel();
            this.updateTask = null;
        }
    }

    @Override
    public void run() {
        if (!Maintenance.isRunning && isOpened) {
            update();
        }
    }

    public void update() {
        if (isOpened) {
            if (Util.canDoWithTime(lastTimeOpen, TIME_BAN_DO_KHO_BAU) || (kickoutbdkb && Util.canDoWithTime(timeKickOutBDKB, 60000))) {
                finish();
                dispose();
            }

            allCharactersDead = true;
            for (Zone zone : zones) {

                if (zone.map.mapId == 135) {
                    for (Player pl : zone.getNotBosses()) {
                        if (pl != null) {
                            TrapMap trap = zone.isInTrap(pl);
                            if (trap != null) {
                                trap.doPlayer(pl);
                            }
                        }
                    }
                }

                for (Mob mob : zone.mobs) {
                    if (!mob.isDie()) {
                        allCharactersDead = false;
                        break;
                    }
                }

                if (allCharactersDead) {
                    for (Player cBoss : zone.getBosses()) {
                        if (!cBoss.isDie()) {
                            allCharactersDead = false;
                            break;
                        }
                    }
                }
            }

            if (!kickoutbdkb && (allCharactersDead || Util.canDoWithTime(lastTimeOpen, TIME_BAN_DO_KHO_BAU - 60000))) {
                kickoutbdkb = true;
                timeKickOutBDKB = System.currentTimeMillis();
            }

            if (kickoutbdkb && Util.canDoWithTime(lastTimeSendNotify, 10000)) {
                for (Zone zone : zones) {
                    List<Player> players = zone.getPlayers();
                    for (Player pl : players) {
                        Service.gI().sendThongBao(pl, "Cái hang này sắp sập rồi, chúng ta phải rời khỏi đây ngay " + TimeUtil.getTimeLeft(timeKickOutBDKB, 60) + " nữa");
                    }
                    lastTimeSendNotify = System.currentTimeMillis();
                }
            }

        }
    }

    public static final int MIN_LEVEL = 1;
    public static final int MAX_LEVEL = 110;
    public static final long MAX_BOSS_DAMAGE = 200_000_000L;
    public static final long MAX_BOSS_HEALTH = 2_000_000_000L;

    public static boolean isValidLevel(int level) {
        return level >= MIN_LEVEL && level <= MAX_LEVEL;
    }

    public static int calculateBossDamage(int level) {
        if (!isValidLevel(level)) {
            throw new IllegalArgumentException("TreasureUnderSea level out of range: " + level);
        }
        return (int) Math.min(200_000L * level, MAX_BOSS_DAMAGE);
    }

    public static int calculateBossMaxHealth(int level) {
        if (!isValidLevel(level)) {
            throw new IllegalArgumentException("TreasureUnderSea level out of range: " + level);
        }
        return (int) Math.min(200_000_000L * level, MAX_BOSS_HEALTH);
    }

    public static int calculateMobStat(int level, long factor, int tempId) {
        if (!isValidLevel(level) || factor < 0 || tempId < 0) {
            throw new IllegalArgumentException("Invalid mob stat arguments");
        }
        return (int) Math.min((long) level * factor * tempId, MAX_BOSS_HEALTH);
    }

    public void openBanDoKhoBau(Player plOpen, Clan clan, byte level) {
        if (!isValidLevel(level)) {
            Service.gI().sendThongBao(plOpen, "Cấp độ hang kho báu phải từ 1 đến 110");
            return;
        }
        try {
            this.level = level;
            this.lastTimeOpen = System.currentTimeMillis();
            this.clan = clan;
            this.clan.lastTimeOpenBanDoKhoBau = this.lastTimeOpen;
            this.clan.playerOpenBanDoKhoBau = plOpen;
            this.clan.BanDoKhoBau = this;
            this.kickoutbdkb = false;
            this.isOpened = true;
            this.allCharactersDead = false;
            this.init();
            ChangeMapService.gI().goToDBKB(plOpen);
            sendTextBanDoKhoBau();
        } catch (Exception e) {
            plOpen.clan.lastTimeOpenBanDoKhoBau = 0;
            this.dispose();
        }
    }

    public void init() {
        //Hồi sinh quái
        for (Zone zone : this.zones) {
            for (TrapMap trap : zone.trapMaps) {
                trap.dame = this.level * 100000;
            }

            if (zone.map.mapId == 135 || zone.map.mapId == 136 || zone.map.mapId == 137) {
                List<Mob> mobs = zone.mobs;
                for (int i = 0; i < mobs.size(); i++) {
                    Mob mob = mobs.get(i);
                    if (((i == 5 || i == 10) && zone.map.mapId == 135) || (i == 5 && zone.map.mapId == 136) || (i == 5 && zone.map.mapId == 137)) {
                        mob.lvMob = 1;
                        mob.point.dame = calculateMobStat(level, 6000L, mob.tempId);
                        mob.point.maxHp = calculateMobStat(level, 4697L, mob.tempId);
                        mob.hoiSinh();
                        mob.hoiSinhMobPhoBan();
                    } else {
                        mob.lvMob = 0;
                        mob.point.dame = calculateMobStat(level, 200L, mob.tempId);
                        mob.point.maxHp = calculateMobStat(level, 4697L, mob.tempId);
                        mob.hoiSinh();
                        mob.hoiSinhMobPhoBan();
                    }
                }
            } else {
                for (Mob mob : zone.mobs) {
                    mob.point.dame = calculateMobStat(level, 31L * 50L, mob.tempId);
                    mob.point.maxHp = calculateMobStat(level, 3107L * 50L, mob.tempId);
                    mob.hoiSinh();
                    mob.hoiSinhMobPhoBan();
                }
            }

            if (zone.map.mapId == 137) {
                try {
                    int cappedBossDamage = calculateBossDamage(level);
                    int cappedBossMaxHealth = calculateBossMaxHealth(level);
                    boss = new TrungUyXanhLo(
                            zone,
                            level,
                            cappedBossDamage,
                            cappedBossMaxHealth
                    );
                } catch (Exception exception) {
                }
            }
        }
        startUpdateLoop();
    }

    //kết thúc bản đồ kho báu
    public void finish() {
        for (Zone zone : zones) {
            for (int i = zone.getPlayers().size() - 1; i >= 0; i--) {
                if (i < zone.getPlayers().size()) {
                    Player pl = zone.getPlayers().get(i);
                    kickOutOfBDKB(pl);
                }
            }

        }
    }

    private void kickOutOfBDKB(Player player) {
        if (MapService.gI().isMapBanDoKhoBau(player.zone.map.mapId)) {
            ChangeMapService.gI().changeMapBySpaceShip(player, 5, -1, 1038);
        }
    }

    public Zone getMapById(int mapId) {
        for (Zone zone : this.zones) {
            if (zone.map.mapId == mapId) {
                return zone;
            }
        }
        return null;
    }

    private void sendTextBanDoKhoBau() {
        for (Player pl : this.clan.membersInGame) {
            ItemTimeService.gI().sendTextBanDoKhoBau(pl);
        }
    }

    private void removeTextBanDoKhoBau() {
        for (Player pl : this.clan.membersInGame) {
            ItemTimeService.gI().removeTextBanDoKhoBau(pl);
        }
    }

    public void dispose() {
        stopUpdateLoop();
        if (boss != null) {
            this.boss.leaveMap();
        }
        for (Zone zone : zones) {
            for (int i = zone.items.size() - 1; i >= 0; i--) {
                if (i < zone.items.size()) {
                    ItemMapService.gI().removeItemMap(zone.items.get(i));
                }
            }
        }
        if (this.clan != null) {
            this.removeTextBanDoKhoBau();
            this.clan.BanDoKhoBau = null;
            this.clan = null;
        }
        this.allCharactersDead = false;
        this.boss = null;
        this.isOpened = false;
        this.kickoutbdkb = false;
    }
}
