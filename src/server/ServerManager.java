package server;

/*
 * @Author Coder: Nguyễn Tấn Tài
 * @Description: Ngọc Rồng Kiwi - Máy Chủ Chuẩn Teamobi 2025
 * @Group Zalo: https://zalo.me/g/toiyeuvietnam2025
 */
import services.shenron.Shenron_Manager;
import managers.ConsignShopManager;
import database.HistoryTransactionDAO;
import database.PlayerDAO;
import boss.BossManager.BossManager;
import boss.BossManager.OtherBossManager;
import boss.BossManager.TreasureUnderSeaManager;
import boss.BossManager.SnakeWayManager;
import boss.BossManager.RedRibbonHQManager;
import boss.BossManager.GasDestroyManager;
import boss.BossManager.YardartManager;
import boss.BossManager.SkillSummonedManager;
import interfaces.ISession;
import network.Network;
import network.MyKeyHandler;
import network.MySession;
import services.dungeon.NgocRongNamecService;
import utils.Logger;
import utils.TimeUtil;

import java.util.*;
import matches.tournament.The23rdMartialArtCongressManager;
import matches.tournament.DeathOrAliveArenaManager;
import matches.tournament.WorldMartialArtsTournamentManager;
import network.MessageSendCollect;
import managers.SuperRankManager;
import interfaces.ISessionAcceptHandler;
import boss.BossManager.BrolyManager;
import boss.BossManager.FinalBossManager;
import java.util.concurrent.ConcurrentHashMap;
import player.Service.ClanService;

public class ServerManager {

    public static String timeStart;

    public static final Map<Object, Object> CLIENTS = new ConcurrentHashMap<>();
    public static String NAME_SERVER = "Ngọc Rồng Black Goku"; // Tên Máy Chủ
    public static String DOMAIN = "https://nroblackgoku.click/"; // Domain Truy Cập
    public static String NAME = "NRO Black Goku"; // Name Khi Vào Giao Diện Game
    public static String IP = "NgocRongOnline"; // IPs - Không Cần Sửa
    public static int PORT = 14445; // Port
    public static int EVENT_SEVER = 0;

    private static ServerManager instance;
    private final ShutdownCoordinator shutdownCoordinator = ShutdownCoordinator.createDefault();

    public static boolean isRunning;

    public void init() {
        Manager.gI();
        HistoryTransactionDAO.deleteHistory();
    }

    public static ServerManager gI() {
        if (instance == null) {
            instance = new ServerManager();
            instance.init();
        }
        return instance;
    }

    public static void main(String[] args) {
        timeStart = TimeUtil.getTimeNow("dd/MM/yyyy HH:mm:ss");
        ServerManager.gI().run();
    }

   public void run() {
    isRunning = true;
    activeServerSocket();
    new Thread(NgocRongNamecService.gI(), "Update NRNM").start();
    new Thread(SuperRankManager.gI(), "Update Super Rank").start();
    new Thread(The23rdMartialArtCongressManager.gI(), "Update DHVT23").start();
    new Thread(DeathOrAliveArenaManager.gI(), "Update Võ Đài Sinh Tử").start();
    new Thread(WorldMartialArtsTournamentManager.gI(), "Update WMAT").start();
    new Thread(Shenron_Manager.gI(), "Update Shenron").start();
    BossManager.gI().loadBoss();
    Manager.MAPS.forEach(map.Map::initBoss);
    AutoSaveService.ACTIVE = new AutoSaveService(
            Client.gI()::getPlayersSnapshot,
            (player, task) -> player.getSession() != null
                    && player.getSession().getQueueHandler() != null
                    && player.getSession().getQueueHandler().addMessage(new network.InternalTaskMessage(task)),
            PlayerDAO::tryAutoSave,
            System::currentTimeMillis,
            AutoSaveService.intervalMillisFromConfig(Manager.AUTOSAVE_SECONDS));
    AutoSaveService.ACTIVE.start();
    List<Runnable> PhoBan = new ArrayList<>();
    PhoBan.add(BossManager.gI());
    PhoBan.add(YardartManager.gI());
    PhoBan.add(FinalBossManager.gI());
    PhoBan.add(SkillSummonedManager.gI());
    PhoBan.add(BrolyManager.gI());
    PhoBan.add(OtherBossManager.gI());
    PhoBan.add(RedRibbonHQManager.gI());
    PhoBan.add(TreasureUnderSeaManager.gI());
    PhoBan.add(SnakeWayManager.gI());
    PhoBan.add(GasDestroyManager.gI());
    PhoBan.forEach(PhoBantarget -> new Thread(PhoBantarget, "Update PB").start());
    ServerControlFrame.launchIfDesktopSupported();
    }

    public void activeServerSocket() {
        try {
            Network.gI().init().setAcceptHandler(new ISessionAcceptHandler() {
                @Override
                public void sessionInit(ISession is) {
                    if (!isRunning || Maintenance.isRunning || !registerIpConnection(is)) {
                        is.disconnect();
                        return;
                    }
                    is.setMessageHandler(Controller.gI())
                            .setSendCollect(new MessageSendCollect())
                            .setKeyHandler(new MyKeyHandler())
                            .startCollect().startQueueHandler();
                }

                @Override
                public void sessionDisconnect(ISession session) {
                    Client.gI().kickSession((MySession) session);
                    disconnect((MySession) session);
                }
            }).setTypeSessionClone(MySession.class)
              .setDoSomeThingWhenClose(() -> {
                  Logger.error("SERVER CLOSE\n");
                  close();
              })
              .start(PORT);
        } catch (Exception e) {
            Logger.error("Lỗi khi khởi động máy chủ: " + e.getMessage());
        }
    }
    private boolean registerIpConnection(ISession session) {
        if (session == null) {
            return false;
        }
        if (tryAcquireIpSlot(CLIENTS, session.getIP(), Manager.MAX_PER_IP)) {
            if (session instanceof MySession mySession) {
                mySession.markIpSlotRegistered();
            }
            return true;
        }
        return false;
    }

    private boolean canConnectWithIp(String ipAddress) {
        return tryAcquireIpSlot(CLIENTS, ipAddress, Manager.MAX_PER_IP);
    }

    public static boolean tryAcquireIpSlot(Map<Object, Object> clients, String ipAddress, int maxPerIp) {
        if (clients == null || ipAddress == null || ipAddress.isEmpty() || maxPerIp <= 0) {
            return false;
        }
        final boolean[] acquired = {false};
        clients.compute(ipAddress, (key, existing) -> {
            int current = parseClientCount(existing);
            if (current >= maxPerIp) {
                return existing != null ? current : null;
            }
            acquired[0] = true;
            return current + 1;
        });
        return acquired[0];
    }

    public static int releaseIpSlot(Map<Object, Object> clients, String ipAddress) {
        if (clients == null || ipAddress == null || ipAddress.isEmpty()) {
            return 0;
        }
        final int[] remaining = {0};
        clients.computeIfPresent(ipAddress, (key, existing) -> {
            int next = parseClientCount(existing) - 1;
            if (next <= 0) {
                remaining[0] = 0;
                return null;
            }
            remaining[0] = next;
            return next;
        });
        return remaining[0];
    }

    private static int parseClientCount(Object value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Number num) {
            return Math.max(0, num.intValue());
        }
        try {
            return Math.max(0, Integer.parseInt(String.valueOf(value)));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public void disconnect(MySession session) {
        recordDisconnect(session);
    }

    /** Updates per-IP connection count without triggering full ServerManager bootstrap when called from shutdown/tests. */
    public static void recordDisconnect(MySession session) {
        if (session == null || !session.consumeIpSlotRegistered()) {
            return;
        }
        releaseIpSlot(CLIENTS, session.getIP());
    }
    public void close() {
        shutdownCoordinator.execute();
    }
}
