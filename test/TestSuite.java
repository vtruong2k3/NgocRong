import combine.CheTaoTrangBiThienSu;
import combine.CombineService;
import combine.NangCapDeTuVoCucHacThan;
import boss.Boss;
import boss.BossData;
import boss.BossManager.BossManager;
import consts.BossStatus;
import consts.ConstItem;
import consts.ConstMap;
import consts.ConstNpc;
import consts.ConstPlayer;
import consts.ConstTournament;
import dungeon.TreasureUnderSea;
import matches.The23rdMartialArtCongress.WorldMartialArtsTournament;
import matches.tournament.WorldMartialArtsTournamentManager;
import mob.Mob;
import mob.MobPoint;
import mob.DaMaiDropPolicy;
import mob.MobEffectSkill;
import mob.bigboss.RobotBaoVe;
import mob.bigboss.VuaBachTuoc;
import player.Enemy;
import player.Service.FriendAndEnemyService;
import player.Service.InventoryService;
import services.ItemService;
import services.OpenPowerService;
import services.RewardService;
import services.shenron.SummonDragon;
import data.BlackGokuResultSet;
import data.DataGame;
import data.IconProvider;
import data.ImageRequestPolicy;
import data.JdbcExecutor;
import data.JdbcTransaction;
import data.MapAssetCache;
import data.MapAssetCache.AssetEntry;
import data.MapAssetCache.AssetStatus;
import data.MapAssetCache.AssetType;
import data.MapAssetCache.CacheStats;
import database.PlayerDataCodec;
import clan.Clan;
import dungeon.SnakeWay;
import item.ItemTime;
import matches.The23rdMartialArtCongress.SuperRankBuilder;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.util.Arrays;
import java.util.Comparator;
import javax.imageio.ImageIO;
import database.ConsignShopDAO;
import database.HistoryTransactionDAO;
import database.GiftCodeDAO;
import database.PlayerDAO;
import database.SuperRankDAO;
import java.sql.ResultSet;
import managers.ConsignShopManager;
import player.system.ConsignItem;
import services.ConsignShopService;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import npc.NonInteractiveNPC;
import player.Pet;
import server.PlayerUpdateCoordinator;
import task.SubTaskMain;
import task.TaskMain;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import network.InternalTaskMessage;
import network.Message;
import network.MySession;
import network.NetworkMetrics;
import network.Session;
import network.SessionManager;
import npc.MabuEgg;
import npc.MagicTree;
import npc.Npc;
import npc.NpcFactory;
import npc.NpcOpenPolicy;
import npc.OttSettlement;
import npc.list.QuaTrung;
import player.Pet;
import player.NPoint;
import player.Player;
import player.system.Template.HeadAvatar;
import player.system.Template.SkillTemplate;
import services.PetService;
import skill.NClass;
import skill.Skill;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;
import item.Item;
import map.ItemMap;
import map.Zone;
import map.Service.ChangeMapService;
import map.Service.ItemMapService;
import map.Service.MapEntryPolicy;
import map.Service.NpcManager;
import managers.PVPManager;
import matches.PVP;
import matches.PVPService;
import matches.TraThu;
import matches.TYPE_LOSE_PVP;
import matches.TYPE_PVP;
import matches.ThachDau;
import matches.The23rdMartialArtCongress.DeathOrAliveArena;
import matches.The23rdMartialArtCongress.The23rdMartialArtCongress;
import matches.tournament.DeathOrAliveArenaManager;
import matches.tournament.The23rdMartialArtCongressManager;
import player.system.Template.ItemTemplate;
import player.system.Template.ItemOptionTemplate;
import player.Inventory;
import player.system.GiftCode;
import player.system.GiftCodeRewardPlan;
import player.PointUpgradeCost;
import services.SubMenuService;
import services.func.Input;
import services.func.LuckyRound;
import services.func.TradeSettlement;
import services.func.TradeApproval;
import services.func.TradePersistence;
import services.func.UseItem;
import services.func.VndExchange;
import server.AutoSaveService;
import server.Client;
import server.Client.ClientShutdownResult;
import server.Maintenance;
import server.Manager;
import server.ServerAdminControl;
import server.ServerAdminControl.NoticeMode;
import server.ServerAdminControl.ServerStatusSnapshot;
import server.ServerControlFrame;
import server.ServerManager;
import server.ShutdownCoordinator;
import server.ShutdownCoordinator.ShutdownReport;
import server.TaskScheduler;
import services.ChatGlobalService;
import services.func.Trade;
import services.func.TransactionService;
import shop.ShopCostPayment;
import player.system.Template.AchievementQuest;
import player.system.Template.AchievementTemplate;

public final class TestSuite {

    private static int assertions;

    public static void main(String[] args) throws Exception {
        try {
            testShopCostPayment();
            testShopItemCurrencyAcrossStacks();
            testShopItemCurrencyConcurrency();
            testShopCostPaymentConcurrency();
            testJdbcExecutor();
            testJdbcTransaction();
            testGiftCodeRules();
            testGiftCodeTransaction();
            testGiftCodeLastUseConcurrency();
            testTradeSettlement();
            testTradeApproval();
            testTradePersistenceAtomicity();
            testPointUpgradeCosts();
            testVipShopOptionsAndNPointEffects();
            testVipShopFullCoverageAndPremiumCostume();
            testImageRequestPolicy();
            testAchievementRewardBounds();
            testAdminIdentityFlag();
            testLuckyRound();
            testMagicTree();
            testZonePickItem();
            testInputRubyTransfer();
            testPvpAndOttSettlement();
            testNpcOpenPolicyAndDistance();
            testConsignShopPersistenceAndConcurrency();
            testMaintenanceCountdown();
            testAngelEquipmentCrafting();
            testIconProviderAndMapAssets();
            testAdminPetSelectionMenu();
            testAdminTargetPetAndEggHatching();
            testVipPetUpgradeAndCombatProfile();
            testPetProfileAvatars();
            testPetProfilePacket();
            testVipPetSkillLocks();
            testVipPetFarmSkills();
            testDaMaiMapAssetLayout();
            testDaMaiSantaPosition();
            testDaMaiFarmDropPolicy();
            testLargeMobHpDamageDoesNotOverflow();
            testBigBossTargetFilter();
            testSpeedOpenPowerPayment();
            testDiscipleStatFormulas();
            testAutoSaveScheduling();
            testSavePositionResolution();
            testInternalTaskMessage();
            testDaMaiMapEntryPolicy();
            testServerAdminControlPanel();
            testBossPrepareBomAndMobDeathOnce();
            testShenronWishFlowAndRewards();
            testTournamentRealTimeAndRewards();
            testTreasureUnderSeaBossStats();
            testItemBodyToBoxAndEnemyList();
            testPlayerDataCodecCompatibility();
            testSuperRankHistoryCodecAndPersistence();
            testShutdownCoordinatorSequenceAndFailureExit();
            testTradeEndToEndWorkflow();
            testVndExchange();
            testMapAssetCacheAndZoneMapInfo();
            testLuckyRoundRewardTableSelection();
            testPlayerUpdateSingleOwnerAndNoLeak();
            testChibiUpdateTypesAndIsolation();
            testTaskSchedulerAndLifecycle();
            testNetworkSessionLifecycleAndOrdering();
            testSharedStateConcurrencyAndCleanup();
            System.out.println("PASS: " + assertions + " assertions");
            System.exit(0);
        } catch (Throwable t) {
            t.printStackTrace();
            System.exit(1);
        }
    }

    private static void testShopCostPayment() {
        Inventory inventory = new Inventory();
        inventory.gold = 100;
        inventory.gem = 20;
        inventory.ruby = 30;
        inventory.coupon = 40;

        equal(ShopCostPayment.Result.SUCCESS,
                ShopCostPayment.charge(inventory, ShopCostPayment.COST_GOLD, 25), "gold purchase");
        equal(75, inventory.gold, "gold deducted exactly once");
        equal(ShopCostPayment.Result.SUCCESS,
                ShopCostPayment.charge(inventory, ShopCostPayment.COST_GEM, 5), "gem purchase");
        equal(15, inventory.gem, "gem deducted exactly once");
        equal(ShopCostPayment.Result.SUCCESS,
                ShopCostPayment.charge(inventory, ShopCostPayment.COST_RUBY, 7), "ruby purchase");
        equal(23, inventory.ruby, "ruby deducted exactly once");
        equal(ShopCostPayment.Result.SUCCESS,
                ShopCostPayment.charge(inventory, ShopCostPayment.COST_COUPON, 9), "coupon purchase");
        equal(31, inventory.coupon, "coupon deducted exactly once");

        equal(ShopCostPayment.Result.INSUFFICIENT_FUNDS,
                ShopCostPayment.charge(inventory, ShopCostPayment.COST_GEM, 16), "insufficient funds rejected");
        equal(15, inventory.gem, "failed purchase leaves balance unchanged");
        equal(ShopCostPayment.Result.INVALID_PRICE,
                ShopCostPayment.charge(inventory, ShopCostPayment.COST_GOLD, -1), "negative price rejected");
        equal(75, inventory.gold, "negative price cannot increase balance");
        equal(ShopCostPayment.Result.INVALID_PRICE,
                ShopCostPayment.charge(inventory, (byte) 2, 1), "unknown currency rejected");
        equal(ShopCostPayment.Result.INVALID_PRICE,
                ShopCostPayment.charge(null, ShopCostPayment.COST_GOLD, 1), "null inventory rejected");
        equal(ShopCostPayment.Result.INSUFFICIENT_FUNDS,
                ShopCostPayment.charge(inventory, ShopCostPayment.COST_GOLD, Integer.MAX_VALUE), "overspend rejected");
        equal(75, inventory.gold, "overspend leaves balance unchanged");
    }

    private static void testShopItemCurrencyAcrossStacks() {
        Inventory inventory = new Inventory();
        Item smallStack = shopTestItem(457);
        smallStack.quantity = 690;
        Item noTradeStack = shopTestItem(457, 30, 0);
        noTradeStack.quantity = 10_000_000;
        inventory.itemsBag.add(smallStack);
        inventory.itemsBag.add(noTradeStack);

        equal(ShopCostPayment.Result.SUCCESS,
                ShopCostPayment.chargeItem(inventory, 457, 10_000_000),
                "item currency aggregates multiple stacks including no-trade items");
        equal(1, inventory.itemsBag.size(), "fully consumed stack is removed");
        equal(690, inventory.itemsBag.get(0).quantity, "exact amount is deducted across stacks");
        equal(true, inventory.itemsBag.get(0).itemOptions.stream()
                .anyMatch(option -> option.optionTemplate.id == 30),
                "no-trade option remains on the partially consumed currency stack");

        Inventory insufficient = new Inventory();
        Item insufficientFirst = shopTestItem(457);
        insufficientFirst.quantity = 690;
        Item insufficientSecond = shopTestItem(457, 30, 0);
        insufficientSecond.quantity = 9_999_000;
        insufficient.itemsBag.add(insufficientFirst);
        insufficient.itemsBag.add(insufficientSecond);

        equal(ShopCostPayment.Result.INSUFFICIENT_FUNDS,
                ShopCostPayment.chargeItem(insufficient, 457, 10_000_000),
                "insufficient total item currency is rejected");
        equal(690, insufficientFirst.quantity, "insufficient purchase leaves first stack unchanged");
        equal(9_999_000, insufficientSecond.quantity, "insufficient purchase leaves later stacks unchanged");
        equal(ShopCostPayment.Result.INVALID_PRICE,
                ShopCostPayment.chargeItem(null, 457, 1), "null inventory rejected for item currency");
        equal(ShopCostPayment.Result.INVALID_PRICE,
                ShopCostPayment.chargeItem(insufficient, 457, -1), "negative item currency price rejected");
    }

    private static void testShopItemCurrencyConcurrency() throws InterruptedException {
        Inventory inventory = new Inventory();
        Item currency = shopTestItem(457);
        currency.quantity = 10_000;
        inventory.itemsBag.add(currency);
        AtomicInteger successes = new AtomicInteger();
        AtomicInteger insufficient = new AtomicInteger();
        CountDownLatch start = new CountDownLatch(1);
        Runnable purchase = () -> {
            try {
                start.await();
                ShopCostPayment.Result result = ShopCostPayment.chargeItem(inventory, 457, 7_500);
                if (result == ShopCostPayment.Result.SUCCESS) {
                    successes.incrementAndGet();
                } else if (result == ShopCostPayment.Result.INSUFFICIENT_FUNDS) {
                    insufficient.incrementAndGet();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
        Thread first = new Thread(purchase);
        Thread second = new Thread(purchase);
        first.start();
        second.start();
        start.countDown();
        first.join();
        second.join();
        equal(1, successes.get(), "only one competing item currency purchase succeeds");
        equal(1, insufficient.get(), "second competing purchase sees the reduced total");
        equal(2_500, currency.quantity, "concurrent item purchases cannot overspend a stack");
    }

    private static void testShopCostPaymentConcurrency() throws InterruptedException {
        Inventory inventory = new Inventory();
        inventory.gold = 100;
        AtomicInteger successes = new AtomicInteger();
        CountDownLatch start = new CountDownLatch(1);
        Runnable purchase = () -> {
            try {
                start.await();
                if (ShopCostPayment.charge(inventory, ShopCostPayment.COST_GOLD, 80)
                        == ShopCostPayment.Result.SUCCESS) {
                    successes.incrementAndGet();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
        Thread first = new Thread(purchase);
        Thread second = new Thread(purchase);
        first.start();
        second.start();
        start.countDown();
        first.join();
        second.join();
        equal(1, successes.get(), "only one competing purchase succeeds");
        equal(20, inventory.gold, "competing purchase cannot overspend");
    }

    private static void testJdbcExecutor() throws Exception {
        AtomicReference<String> preparedSql = new AtomicReference<>();
        AtomicBoolean statementClosed = new AtomicBoolean();
        AtomicBoolean connectionClosed = new AtomicBoolean();
        AtomicBoolean committed = new AtomicBoolean();
        Map<Integer, Object> parameters = new HashMap<>();
        Connection connection = fakeConnection(preparedSql, statementClosed, connectionClosed, committed,
                parameters, 3, false);

        equal(3, JdbcExecutor.executeUpdate(connection, "update player set gold = ? where id = ?", 250L, 9),
                "connection update returns affected rows");
        equal("update player set gold = ? where id = ?", preparedSql.get(), "update SQL preserved");
        equal(250L, parameters.get(1), "first SQL parameter bound");
        equal(9, parameters.get(2), "second SQL parameter bound");
        check(statementClosed.get(), "prepared statement closed after update");
        check(!connectionClosed.get(), "caller connection remains open");
        check(!committed.get(), "caller transaction is not committed implicitly");

        statementClosed.set(false);
        preparedSql.set(null);
        equal(3, JdbcExecutor.executeUpdate(connection, "insert into player (id, name) values ()", 10, "test"),
                "insert shorthand executes");
        equal("insert into player (id, name) values (?,?)", preparedSql.get(), "insert shorthand expands placeholders");
        check(statementClosed.get(), "insert statement is closed");

        Player player1 = new Player();
        player1.id = 11;
        player1.name = "A";
        Player player2 = new Player();
        player2.id = 22;
        player2.name = "B";
        preparedSql.set(null);
        statementClosed.set(false);
        parameters.clear();
        HistoryTransactionDAO.insert(connection, player1, player2, 10, 20,
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
                100L, 200L, 90L, 180L);
        check(preparedSql.get().startsWith("INSERT INTO history_transaction"),
                "history DAO writes through supplied connection");
        equal("A (11)", parameters.get(1), "history binds first player");
        equal("B (22)", parameters.get(2), "history binds second player");
        equal("Gold: 10, ", parameters.get(3), "history binds first offer");
        equal("Gold: 20, ", parameters.get(4), "history binds second offer");
        check(statementClosed.get(), "history statement closed");
        check(!connectionClosed.get(), "history DAO leaves transaction connection open");

        Item tradedFirst = new Item();
        tradedFirst.template = new ItemTemplate();
        tradedFirst.template.id = 700;
        tradedFirst.template.name = "Trade test item";
        tradedFirst.quantityGD = 2;
        Item tradedSecond = new Item();
        tradedSecond.template = tradedFirst.template;
        tradedSecond.quantityGD = 3;
        preparedSql.set(null);
        statementClosed.set(false);
        parameters.clear();
        HistoryTransactionDAO.insert(connection, player1, player2, 0, 0,
                List.of(tradedFirst, tradedSecond), List.of(), List.of(), List.of(), List.of(), List.of(),
                100L, 200L, 100L, 200L);
        equal(2, tradedFirst.quantityGD, "history formatting leaves first traded item unchanged");
        equal(3, tradedSecond.quantityGD, "history formatting leaves second traded item unchanged");
        equal("Gold: 0, Trade test item (x5),", parameters.get(3), "history aggregates duplicate item descriptions");

        Player rankedPlayer = new Player();
        rankedPlayer.id = 33;
        rankedPlayer.name = "Ranked";
        rankedPlayer.fusion.typeFusion = -1;
        for (int i = 0; i < 6; i++) {
            rankedPlayer.inventory.itemsBody.add(new Item());
        }
        preparedSql.set(null);
        statementClosed.set(false);
        parameters.clear();
        SuperRankDAO.updateData(connection, rankedPlayer);
        check(preparedSql.get().startsWith("UPDATE `super_rank`"),
                "super-rank DAO writes through supplied connection");
        equal(33L, parameters.get(10), "super-rank update binds player ID");
        check(statementClosed.get(), "super-rank statement closed");
        check(!connectionClosed.get(), "super-rank DAO leaves transaction connection open");

        Player tradePlayer = new Player();
        tradePlayer.id = 44;
        tradePlayer.idMark.setLoadedAllDataPlayer(true);
        tradePlayer.inventory.gem = 7;
        tradePlayer.inventory.ruby = 8;
        tradePlayer.inventory.coupon = 9;
        tradePlayer.inventory.event = 10;
        tradePlayer.inventory.itemsBag.add(new Item());
        preparedSql.set(null);
        statementClosed.set(false);
        parameters.clear();
        PlayerDAO.updateTradeInventory(connection, tradePlayer, 250L, List.of(new Item()));
        equal("update player set data_inventory = ?, items_bag = ? where id = ?", preparedSql.get(),
                "trade DAO updates only wallet and bag columns");
        equal("[250,7,8,9,10]", parameters.get(1), "trade DAO serializes final wallet");
        check(String.valueOf(parameters.get(2)).contains("-1,0"), "trade DAO serializes empty bag slot");
        equal(44L, parameters.get(3), "trade DAO binds player ID");
        check(statementClosed.get(), "trade inventory statement closed");
        check(!connectionClosed.get(), "trade inventory DAO leaves transaction connection open");

        boolean autocommitRejected = false;
        try {
            Connection autocommitConnection = fakeTransactionConnection(new AtomicBoolean(true),
                    new AtomicBoolean(), new AtomicInteger(), new AtomicInteger(), false);
            PlayerDAO.updateTradeInventory(autocommitConnection, tradePlayer, 250L, List.of(new Item()));
        } catch (Exception expected) {
            autocommitRejected = expected instanceof SQLException;
        }
        check(autocommitRejected, "trade DAO refuses a connection outside an active transaction");

        AtomicBoolean failedStatementClosed = new AtomicBoolean();
        Connection failingConnection = fakeConnection(new AtomicReference<>(), failedStatementClosed,
                new AtomicBoolean(), new AtomicBoolean(), new HashMap<>(), 0, true);
        boolean failed = false;
        try {
            JdbcExecutor.executeUpdate(failingConnection, "update player set gold = ?", 1);
        } catch (SQLException expected) {
            failed = true;
        }
        check(failed, "SQL execution failure propagates to transaction caller");
        check(failedStatementClosed.get(), "prepared statement closes after SQL failure");
        throwsType(IllegalArgumentException.class,
                () -> {
                    try {
                        JdbcExecutor.executeUpdate(null, "update player set gold = ?", 1);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                }, "missing caller connection rejected");
    }

    private static Connection fakeConnection(AtomicReference<String> preparedSql,
            AtomicBoolean statementClosed, AtomicBoolean connectionClosed, AtomicBoolean committed,
            Map<Integer, Object> parameters, int affectedRows, boolean failUpdate) {
        InvocationHandler connectionHandler = (proxy, method, args) -> {
            return switch (method.getName()) {
                case "prepareStatement" -> {
                    preparedSql.set((String) args[0]);
                    InvocationHandler statementHandler = (statementProxy, statementMethod, statementArgs) -> {
                        return switch (statementMethod.getName()) {
                            case "setObject" -> {
                                parameters.put((Integer) statementArgs[0], statementArgs[1]);
                                yield null;
                            }
                            case "executeUpdate" -> {
                                if (failUpdate) {
                                    throw new SQLException("simulated failure");
                                }
                                yield affectedRows;
                            }
                            case "close" -> {
                                statementClosed.set(true);
                                yield null;
                            }
                            case "toString" -> "FakePreparedStatement";
                            default -> defaultValue(statementMethod.getReturnType());
                        };
                    };
                    yield Proxy.newProxyInstance(PreparedStatement.class.getClassLoader(),
                            new Class<?>[]{PreparedStatement.class}, statementHandler);
                }
                case "close" -> {
                    connectionClosed.set(true);
                    yield null;
                }
                case "commit" -> {
                    committed.set(true);
                    yield null;
                }
                case "toString" -> "FakeConnection";
                default -> defaultValue(method.getReturnType());
            };
        };
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class}, connectionHandler);
    }

    private static void testJdbcTransaction() throws Exception {
        AtomicBoolean autoCommit = new AtomicBoolean(true);
        AtomicBoolean connectionClosed = new AtomicBoolean();
        AtomicInteger commits = new AtomicInteger();
        AtomicInteger rollbacks = new AtomicInteger();
        Connection connection = fakeTransactionConnection(autoCommit, connectionClosed, commits, rollbacks, false);

        equal("committed", JdbcTransaction.execute(connection, txConnection -> "committed"),
                "transaction returns work result");
        equal(1, commits.get(), "successful transaction commits once");
        equal(0, rollbacks.get(), "successful transaction does not roll back");
        check(autoCommit.get(), "successful transaction restores auto-commit");
        check(!connectionClosed.get(), "transaction leaves connection open");

        commits.set(0);
        rollbacks.set(0);
        Exception workFailure = new SQLException("simulated write failure");
        Connection failingConnection = fakeTransactionConnection(autoCommit, connectionClosed, commits, rollbacks, true);
        Exception caught = null;
        try {
            JdbcTransaction.execute(failingConnection, txConnection -> {
                throw workFailure;
            });
        } catch (Exception e) {
            caught = e;
        }
        equal(workFailure, caught, "transaction propagates original failure");
        equal(0, commits.get(), "failed transaction does not commit");
        equal(1, rollbacks.get(), "failed transaction rolls back once");
        check(!autoCommit.get(), "failed rollback leaves connection in manual mode for discard");
        equal(1, caught.getSuppressed().length, "rollback failure is attached to original failure");

        autoCommit.set(false);
        boolean rejectedNested = false;
        try {
            JdbcTransaction.execute(connection, txConnection -> null);
        } catch (SQLException expected) {
            rejectedNested = true;
        }
        check(rejectedNested, "transaction refuses a connection already in a transaction");
        check(!connectionClosed.get(), "transaction never closes caller connection");
    }

    private static void testGiftCodeRules() {
        installDummyTemplates();
        Timestamp created = new Timestamp(1_000L);
        Timestamp expires = new Timestamp(2_000L);
        GiftCode timeCode = new GiftCode();
        timeCode.datecreate = created;
        timeCode.dateexpired = expires;
        check(!timeCode.isAvailableAt(999L), "giftcode is not active before its creation time");
        check(timeCode.isAvailableAt(1_000L), "giftcode is active at its creation time");
        check(timeCode.isAvailableAt(1_999L), "giftcode is active immediately before expiry");
        check(!timeCode.isAvailableAt(2_000L), "giftcode expires at the expiry timestamp");

        String itemReward = "[{\"id\":821,\"quantity\":2,\"options\":[{\"id\":30,\"param\":5}]}]";
        GiftCode valid = Manager.parseGiftCode(1, "TEST", -1, created, expires, itemReward);
        equal(-1, valid.countLeft, "unlimited giftcode sentinel remains unchanged");
        equal(2, valid.detail.get(821).intValue(), "giftcode quantity is parsed");
        Inventory inventory = new Inventory();
        inventory.itemsBag.add(new Item());
        equal(GiftCodeRewardPlan.Failure.NONE,
                GiftCodeRewardPlan.prepare(valid, inventory).failure(),
                "giftcode reward can be prepared without mutating inventory");

        GiftCodeRewardPlan.PrepareResult prepared = GiftCodeRewardPlan.prepare(valid, inventory);
        check(prepared.isSuccess(), "one empty slot accepts the prepared stackable reward");
        check(!inventory.itemsBag.get(0).isNotNullItem(), "preparing a reward leaves live inventory unchanged");
        valid.option.get(821).get(0).param = 77;
        equal(5, prepared.plan().copyItemsBag().get(0).itemOptions.get(0).param,
                "prepared item options are independent copies");

        GiftCode goldReward = Manager.parseGiftCode(2, "GOLD", 1, created, expires,
                "[{\"id\":-1,\"quantity\":5,\"options\":[]}] ");
        Inventory goldInventory = new Inventory();
        goldInventory.gold = 2_000_000_000L;
        GiftCodeRewardPlan.PrepareResult goldPlan = GiftCodeRewardPlan.prepare(goldReward, goldInventory);
        check(goldPlan.isSuccess(), "gold reward is no longer capped at two billion");
        equal(2_000_000_005L, goldPlan.plan().gold, "gold reward adds to the current balance");

        Inventory cappedGold = new Inventory();
        cappedGold.gold = Inventory.LIMIT_GOLD - 1;
        GiftCodeRewardPlan.PrepareResult overflow = GiftCodeRewardPlan.prepare(goldReward, cappedGold);
        equal(GiftCodeRewardPlan.Failure.WALLET_LIMIT, overflow.failure(),
                "wallet overflow rejects the whole giftcode before claim");

        Inventory fullBag = new Inventory();
        for (int i = 0; i < Inventory.MAX_ITEMS_BAG; i++) {
            Item existing = new Item((short) 100);
            existing.quantity = 1;
            fullBag.itemsBag.add(existing);
        }
        GiftCode oneItem = Manager.parseGiftCode(3, "BAG", 1, created, expires,
                "[{\"id\":100,\"quantity\":1,\"options\":[]}] ");
        equal(GiftCodeRewardPlan.Failure.BAG_FULL,
                GiftCodeRewardPlan.prepare(oneItem, fullBag).failure(),
                "full bag rejects the entire giftcode");

        throwsType(IllegalArgumentException.class,
                () -> Manager.parseGiftCode(4, "BAD", 1, created, expires, "not-json"),
                "malformed giftcode JSON is rejected");
        throwsType(IllegalArgumentException.class,
                () -> Manager.parseGiftCode(5, "DUP", 1, created, expires,
                        "[{\"id\":100,\"quantity\":1,\"options\":[]},{\"id\":100,\"quantity\":1,\"options\":[]}]"),
                "duplicate reward item IDs are rejected");
        throwsType(IllegalArgumentException.class,
                () -> Manager.parseGiftCode(6, "OPT", 1, created, expires,
                        "[{\"id\":100,\"quantity\":1,\"options\":[{\"id\":999,\"param\":1}]}]"),
                "unknown item options are rejected");
        throwsType(IllegalArgumentException.class,
                () -> Manager.parseGiftCode(7, "COUNT", 0, expires, created, itemReward),
                "invalid metadata and reversed dates are rejected");
    }

    private static void testGiftCodeTransaction() throws Exception {
        installDummyTemplates();
        Timestamp created = new Timestamp(1_000L);
        Timestamp expires = new Timestamp(2_000L);
        GiftCode giftCode = Manager.parseGiftCode(9, "ATOMIC", 1, created, expires,
                "[{\"id\":100,\"quantity\":1,\"options\":[]}] ");
        Player player = new Player();
        player.id = 44;
        player.idMark.setLoadedAllDataPlayer(true);
        player.inventory.itemsBag.add(new Item());
        GiftCodeRewardPlan plan = GiftCodeRewardPlan.prepare(giftCode, player.inventory).plan();

        AtomicBoolean autoCommit = new AtomicBoolean(true);
        AtomicInteger updates = new AtomicInteger();
        AtomicInteger commits = new AtomicInteger();
        AtomicInteger rollbacks = new AtomicInteger();
        List<String> sql = new ArrayList<>();
        Connection successConnection = fakeGiftCodeConnection(autoCommit, updates, commits, rollbacks,
                sql, "[]", 1, 0);
        GiftCodeDAO.ClaimStatus result = JdbcTransaction.execute(successConnection,
                transaction -> GiftCodeDAO.redeem(transaction, giftCode.id, giftCode.code, player, plan));
        equal(GiftCodeDAO.ClaimStatus.SUCCESS, result, "giftcode reward and claim persist together");
        equal(2, updates.get(), "redemption decrements giftcode and writes player snapshot");
        equal(1, commits.get(), "giftcode claim commits once");
        equal(0, rollbacks.get(), "successful giftcode claim does not roll back");
        check(sql.get(1).contains("select count_left") && sql.get(1).contains("for update"),
                "redemption locks and checks the current database count");
        check(sql.get(3).contains("data_inventory = ?, items_bag = ?, giftcode = ?"),
                "player balances, items and claim history share one update");

        autoCommit.set(true);
        updates.set(0);
        commits.set(0);
        rollbacks.set(0);
        sql.clear();
        Connection failedConnection = fakeGiftCodeConnection(autoCommit, updates, commits, rollbacks,
                sql, "[]", 1, 2);
        boolean failed = false;
        try {
            JdbcTransaction.execute(failedConnection,
                    transaction -> GiftCodeDAO.redeem(transaction, giftCode.id, giftCode.code, player, plan));
        } catch (SQLException expected) {
            failed = true;
        }
        check(failed, "player persistence failure is returned to the transaction");
        equal(1, rollbacks.get(), "player persistence failure rolls back the giftcode count");
        equal(0, commits.get(), "failed claim is never committed");

        autoCommit.set(true);
        updates.set(0);
        commits.set(0);
        rollbacks.set(0);
        Connection duplicateConnection = fakeGiftCodeConnection(autoCommit, updates, commits, rollbacks,
                new ArrayList<>(), "[\"ATOMIC\"]", 1, 0);
        GiftCodeDAO.ClaimStatus duplicate = JdbcTransaction.execute(duplicateConnection,
                transaction -> GiftCodeDAO.redeem(transaction, giftCode.id, giftCode.code, player, plan));
        equal(GiftCodeDAO.ClaimStatus.ALREADY_USED, duplicate,
                "database claim history rejects a stale session repeat");
        equal(0, updates.get(), "duplicate claim does not decrement giftcode count");

        autoCommit.set(true);
        updates.set(0);
        commits.set(0);
        rollbacks.set(0);
        Connection soldOutConnection = fakeGiftCodeConnection(autoCommit, updates, commits, rollbacks,
                new ArrayList<>(), "[]", 0, 0);
        GiftCodeDAO.ClaimStatus soldOut = JdbcTransaction.execute(soldOutConnection,
                transaction -> GiftCodeDAO.redeem(transaction, giftCode.id, giftCode.code, player, plan));
        equal(GiftCodeDAO.ClaimStatus.SOLD_OUT, soldOut, "locked database count rejects a depleted code");
        equal(0, updates.get(), "depleted code does not write player rewards");

        autoCommit.set(true);
        updates.set(0);
        commits.set(0);
        rollbacks.set(0);
        Connection unlimitedConnection = fakeGiftCodeConnection(autoCommit, updates, commits, rollbacks,
                new ArrayList<>(), "[]", -1, 0);
        GiftCodeDAO.ClaimStatus unlimited = JdbcTransaction.execute(unlimitedConnection,
                transaction -> GiftCodeDAO.redeem(transaction, giftCode.id, giftCode.code, player, plan));
        equal(GiftCodeDAO.ClaimStatus.SUCCESS, unlimited, "unlimited giftcode remains redeemable");
        equal(1, updates.get(), "unlimited giftcode writes player reward without changing its count");
    }

    private static void testGiftCodeLastUseConcurrency() throws InterruptedException {
        installDummyTemplates();
        Timestamp created = new Timestamp(1_000L);
        Timestamp expires = new Timestamp(2_000L);
        GiftCode giftCode = Manager.parseGiftCode(12, "LAST", 1, created, expires,
                "[{\"id\":100,\"quantity\":1,\"options\":[]}] ");
        AtomicInteger databaseCount = new AtomicInteger(1);
        AtomicInteger playerWrites = new AtomicInteger();
        AtomicInteger commits = new AtomicInteger();
        AtomicInteger rollbacks = new AtomicInteger();
        ReentrantLock giftCodeRow = new ReentrantLock();
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger successes = new AtomicInteger();
        AtomicInteger soldOut = new AtomicInteger();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Runnable claim = () -> {
            try {
                Player player = new Player();
                player.id = Thread.currentThread().getName().endsWith("1") ? 51 : 52;
                player.idMark.setLoadedAllDataPlayer(true);
                player.inventory.itemsBag.add(new Item());
                GiftCodeRewardPlan plan = GiftCodeRewardPlan.prepare(giftCode, player.inventory).plan();
                Connection connection = fakeConcurrentGiftCodeConnection(databaseCount, playerWrites,
                        commits, rollbacks, giftCodeRow);
                start.await();
                GiftCodeDAO.ClaimStatus status = JdbcTransaction.execute(connection,
                        transaction -> GiftCodeDAO.redeem(transaction, giftCode.id, giftCode.code, player, plan));
                if (status == GiftCodeDAO.ClaimStatus.SUCCESS) {
                    successes.incrementAndGet();
                } else if (status == GiftCodeDAO.ClaimStatus.SOLD_OUT) {
                    soldOut.incrementAndGet();
                }
            } catch (Throwable e) {
                failure.compareAndSet(null, e);
            }
        };
        Thread first = new Thread(claim, "giftcode-claim-1");
        Thread second = new Thread(claim, "giftcode-claim-2");
        first.start();
        second.start();
        start.countDown();
        first.join();
        second.join();

        check(failure.get() == null, "concurrent giftcode claims finish without exceptions");
        equal(1, successes.get(), "only one player receives the final giftcode use");
        equal(1, soldOut.get(), "the competing claim observes the depleted count");
        equal(0, databaseCount.get(), "final-use claim decrements the count exactly once");
        equal(1, playerWrites.get(), "only the winning player receives a persisted reward");
        equal(2, commits.get(), "success and sold-out checks complete their transactions");
        equal(0, rollbacks.get(), "expected sold-out result does not require rollback");
    }

    private static Connection fakeGiftCodeConnection(AtomicBoolean autoCommit, AtomicInteger updates,
            AtomicInteger commits, AtomicInteger rollbacks, List<String> sql, String history,
            int databaseCount, int failAtUpdate) {
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class}, (connectionProxy, method, args) -> switch (method.getName()) {
                    case "getAutoCommit" -> autoCommit.get();
                    case "setAutoCommit" -> {
                        autoCommit.set((Boolean) args[0]);
                        yield null;
                    }
                    case "prepareStatement" -> {
                        String query = (String) args[0];
                        sql.add(query);
                        yield Proxy.newProxyInstance(PreparedStatement.class.getClassLoader(),
                                new Class<?>[]{PreparedStatement.class}, (statementProxy, statementMethod, statementArgs) -> switch (statementMethod.getName()) {
                                    case "setLong", "setInt", "setObject" -> null;
                                    case "executeQuery" -> {
                                        AtomicBoolean returned = new AtomicBoolean();
                                        yield Proxy.newProxyInstance(ResultSet.class.getClassLoader(),
                                                new Class<?>[]{ResultSet.class}, (resultProxy, resultMethod, resultArgs) -> switch (resultMethod.getName()) {
                                                    case "next" -> !returned.getAndSet(true);
                                                    case "getString" -> history;
                                                    case "getInt" -> databaseCount;
                                                    case "close" -> null;
                                                    default -> defaultValue(resultMethod.getReturnType());
                                                });
                                    }
                                    case "executeUpdate" -> {
                                        int updateNumber = updates.incrementAndGet();
                                        if (updateNumber == failAtUpdate) {
                                            throw new SQLException("simulated giftcode write failure " + updateNumber);
                                        }
                                        yield 1;
                                    }
                                    case "close" -> null;
                                    default -> defaultValue(statementMethod.getReturnType());
                                });
                    }
                    case "commit" -> {
                        commits.incrementAndGet();
                        yield null;
                    }
                    case "rollback" -> {
                        rollbacks.incrementAndGet();
                        yield null;
                    }
                    case "close" -> null;
                    default -> defaultValue(method.getReturnType());
                });
    }

    private static Connection fakeConcurrentGiftCodeConnection(AtomicInteger databaseCount,
            AtomicInteger playerWrites, AtomicInteger commits, AtomicInteger rollbacks,
            ReentrantLock giftCodeRow) {
        AtomicBoolean autoCommit = new AtomicBoolean(true);
        AtomicBoolean holdsGiftCodeRow = new AtomicBoolean();
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class}, (connectionProxy, method, args) -> switch (method.getName()) {
                    case "getAutoCommit" -> autoCommit.get();
                    case "setAutoCommit" -> {
                        autoCommit.set((Boolean) args[0]);
                        yield null;
                    }
                    case "prepareStatement" -> {
                        String query = (String) args[0];
                        yield Proxy.newProxyInstance(PreparedStatement.class.getClassLoader(),
                                new Class<?>[]{PreparedStatement.class}, (statementProxy, statementMethod, statementArgs) -> switch (statementMethod.getName()) {
                                    case "setLong", "setInt", "setObject" -> null;
                                    case "executeQuery" -> {
                                        boolean countQuery = query.contains("select count_left");
                                        if (countQuery) {
                                            giftCodeRow.lock();
                                            holdsGiftCodeRow.set(true);
                                        }
                                        AtomicBoolean returned = new AtomicBoolean();
                                        yield Proxy.newProxyInstance(ResultSet.class.getClassLoader(),
                                                new Class<?>[]{ResultSet.class}, (resultProxy, resultMethod, resultArgs) -> switch (resultMethod.getName()) {
                                                    case "next" -> !returned.getAndSet(true);
                                                    case "getString" -> "[]";
                                                    case "getInt" -> databaseCount.get();
                                                    case "close" -> null;
                                                    default -> defaultValue(resultMethod.getReturnType());
                                                });
                                    }
                                    case "executeUpdate" -> {
                                        if (query.startsWith("update giftcode")) {
                                            int before = databaseCount.getAndUpdate(value -> value > 0 ? value - 1 : value);
                                            yield before > 0 ? 1 : 0;
                                        }
                                        if (query.startsWith("update player")) {
                                            playerWrites.incrementAndGet();
                                            yield 1;
                                        }
                                        yield 0;
                                    }
                                    case "close" -> null;
                                    default -> defaultValue(statementMethod.getReturnType());
                                });
                    }
                    case "commit", "rollback" -> {
                        if (method.getName().equals("commit")) {
                            commits.incrementAndGet();
                        } else {
                            rollbacks.incrementAndGet();
                        }
                        if (holdsGiftCodeRow.compareAndSet(true, false)) {
                            giftCodeRow.unlock();
                        }
                        yield null;
                    }
                    case "close" -> null;
                    default -> defaultValue(method.getReturnType());
                });
    }

    private static Connection fakeTransactionConnection(AtomicBoolean autoCommit,
            AtomicBoolean connectionClosed, AtomicInteger commits, AtomicInteger rollbacks,
            boolean failRollback) {
        InvocationHandler handler = (proxy, method, args) -> switch (method.getName()) {
            case "getAutoCommit" -> autoCommit.get();
            case "setAutoCommit" -> {
                autoCommit.set((Boolean) args[0]);
                yield null;
            }
            case "commit" -> {
                commits.incrementAndGet();
                yield null;
            }
            case "rollback" -> {
                rollbacks.incrementAndGet();
                if (failRollback) throw new SQLException("simulated rollback failure");
                yield null;
            }
            case "close" -> {
                connectionClosed.set(true);
                yield null;
            }
            case "toString" -> "FakeTransactionConnection";
            default -> defaultValue(method.getReturnType());
        };
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class}, handler);
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) return false;
        if (type == byte.class) return (byte) 0;
        if (type == short.class) return (short) 0;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0F;
        if (type == double.class) return 0D;
        if (type == char.class) return '\0';
        return null;
    }

    private static void testPointUpgradeCosts() {
        equal(3_060L, PointUpgradeCost.calculate((byte) 0, (short) 3, 0, 0, 0, 0, 0), "HP batch cost");
        equal(2_220L, PointUpgradeCost.calculate((byte) 1, (short) 2, 0, 100, 0, 0, 0), "MP batch cost");
        equal(1_800L, PointUpgradeCost.calculate((byte) 2, (short) 3, 0, 0, 5, 0, 0), "damage batch cost");
        equal(1_800_000L, PointUpgradeCost.calculate((byte) 3, (short) 3, 0, 0, 0, 0, 0), "defense batch cost");
        equal(300_000_000L, PointUpgradeCost.calculate((byte) 4, (short) 2, 0, 0, 0, 0, 0), "crit batch cost");
        for (int current = 0; current <= 10; current++) {
            for (short points = 1; points <= 20; points++) {
                long hpSum = 0;
                long damageSum = 0;
                long defenseSum = 0;
                for (int i = 0; i < points; i++) {
                    hpSum += 1000L + current + i * 20L;
                    damageSum += (current + i) * 100L;
                    defenseSum += (500_000L + (current + i) * 100_000L);
                }
                equal(hpSum, PointUpgradeCost.calculate((byte) 0, points, current, 0, 0, 0, 0), "HP batch matches individual points");
                equal(damageSum, PointUpgradeCost.calculate((byte) 2, points, 0, 0, current, 0, 0), "damage batch matches individual points");
                equal(defenseSum, PointUpgradeCost.calculate((byte) 3, points, 0, 0, 0, current, 0), "defense batch matches individual points");
            }
        }
        for (int current = 0; current <= 5; current++) {
            long expectedCrit = 0;
            long nextCost = 50_000_000L;
            for (int i = 0; i < current; i++) {
                nextCost *= 5;
            }
            for (int i = 0; i < 5; i++) {
                expectedCrit += nextCost;
                nextCost *= 5;
            }
            equal(expectedCrit, PointUpgradeCost.calculate((byte) 4, (short) 5, 0, 0, 0, 0, current), "crit scaling matches current level");
        }
        throwsType(IllegalArgumentException.class,
                () -> PointUpgradeCost.calculate((byte) 0, (short) 0, 0, 0, 0, 0, 0), "zero-point upgrade rejected");
        throwsType(IllegalArgumentException.class,
                () -> PointUpgradeCost.calculate((byte) 5, (short) 1, 0, 0, 0, 0, 0), "unknown stat rejected");
        throwsType(IllegalArgumentException.class,
                () -> PointUpgradeCost.calculate((byte) 2, (short) 1, 0, 0, -1, 0, 0), "negative stat rejected");
        throwsType(ArithmeticException.class,
                () -> PointUpgradeCost.calculate((byte) 4, (short) 1, 0, 0, 0, 0, 30), "crit overflow rejected");
    }

    private static void testVipShopOptionsAndNPointEffects() {
        Player player = new Player();
        player.isPlayer = true;
        player.nPoint.hpg = 10_000;
        player.nPoint.mpg = 5_000;
        player.nPoint.dameg = 1_000;
        while (player.inventory.itemsBody.size() < 10) {
            player.inventory.itemsBody.add(new Item());
        }

        player.inventory.itemsBody.set(5, shopTestItem(9_001,
                50, 40, 77, 30, 103, 30, 95, 5, 5, 25, 16, 15));
        player.inventory.itemsBody.set(6, shopTestItem(9_002,
                50, 10, 77, 15, 103, 15, 95, 3, 94, 5));
        player.inventory.itemsBody.set(7, shopTestItem(9_003,
                50, 8, 77, 10, 103, 10, 16, 10, 101, 15));
        player.inventory.itemsBody.set(8, shopTestItem(9_004,
                50, 15, 77, 15, 103, 15, 95, 4, 5, 15));

        player.nPoint.calPoint();
        equal(1_912, player.nPoint.dame, "VIP equipment damage percentages stack through NPoint");
        equal(18_911, player.nPoint.hpMax, "VIP equipment HP percentages stack through NPoint");
        equal(9_455, player.nPoint.mpMax, "VIP equipment KI percentages stack through NPoint");
        equal((short) 12, player.nPoint.getTileHutHp(false), "lifesteal options aggregate across costume, back item, and pet");
        equal((short) 0, player.nPoint.getTiLeHutMp(), "the balanced VIP profile does not add KI steal");
        equal(40, player.nPoint.tlSDCM, "critical damage options aggregate across equipment slots");
        equal((short) 5, player.nPoint.tlGiap, "defensive VIP option is applied");
        equal(15L, player.nPoint.tlTNSM.get(0).longValue(), "farming potential option is applied");
        equal((byte) 10, player.nPoint.speed, "25 percent movement speed now raises base speed from 8 to 10");

        player.inventory.itemsBody.set(9, shopTestItem(9_005, 16, 200));
        player.nPoint.calPoint();
        equal((byte) 24, player.nPoint.speed, "movement speed is capped at 24");
        player.inventory.itemsBody.set(9, shopTestItem(9_005, 16, -100));
        player.nPoint.calPoint();
        equal((byte) 8, player.nPoint.speed, "negative movement modifiers cannot reduce base speed below 8");
    }

    private static Item shopTestItem(int templateId, int... optionPairs) {
        if (optionPairs.length % 2 != 0) {
            throw new IllegalArgumentException("Expected option id/param pairs");
        }
        Item item = new Item();
        ItemTemplate template = new ItemTemplate();
        template.id = (short) templateId;
        item.template = template;
        for (int i = 0; i < optionPairs.length; i += 2) {
            int optionId = optionPairs[i];
            item.itemOptions.add(new Item.ItemOption(
                    new ItemOptionTemplate(optionId, "test option " + optionId, 0), optionPairs[i + 1]));
        }
        return item;
    }

    private static void testVipShopFullCoverageAndPremiumCostume() {
        Player player = new Player();
        player.isPlayer = true;
        player.nPoint.hpg = 10_000;
        player.nPoint.mpg = 10_000;
        player.nPoint.dameg = 1_000;
        while (player.inventory.itemsBody.size() < 10) {
            player.inventory.itemsBody.add(new Item());
        }

        Item premiumCostume = shopTestItem(1_454,
                50, 100, 77, 100, 103, 100, 95, 60, 96, 60, 5, 100,
                14, 60, 16, 60, 94, 60, 98, 60, 99, 60, 100, 60,
                101, 100, 106, 1, 108, 60, 116, 1, 162, 60);
        for (Item.ItemOption option : premiumCostume.itemOptions) {
            int optionId = option.optionTemplate.id;
            if (optionId == 106 || optionId == 116) {
                equal((short) 1, option.param, "premium costume effect flags remain enabled");
            } else {
                equal(true, option.param >= 60, "every numeric premium costume stat is at least 60");
            }
        }
        player.inventory.itemsBody.set(5, premiumCostume);

        Item trainingArmor = shopTestItem(1_716,
                9, 0, 50, 25, 77, 30, 103, 30, 95, 2, 16, 15, 94, 10, 101, 15);
        trainingArmor.template.type = 32;
        player.inventory.itemsBody.set(6, trainingArmor);
        player.inventory.itemsBody.set(7, shopTestItem(9_007,
                95, 3, 16, 10, 94, 5));
        player.inventory.itemsBody.set(8, shopTestItem(9_008,
                95, 5, 16, 8, 94, 3));
        player.inventory.itemsBody.set(9, shopTestItem(9_009,
                95, 2, 16, 12, 94, 3));

        player.nPoint.calPoint();
        equal(true, player.nPoint.tlTNSM.contains(100),
                "premium costume adds 100 percent potential and strength");
        equal((short) 72, player.nPoint.getTileHutHp(false),
                "premium costume and every equipped VIP category contribute lifesteal");
        equal((short) 60, player.nPoint.getTiLeHutMp(), "premium costume adds KI steal");
        equal((short) 81, player.nPoint.tlGiap, "armor percentage stacks across premium costume, armor, back, pet, and board");
        equal(105, player.nPoint.tlSpeed, "speed percentage stacks across all VIP categories");
        equal((byte) 16, player.nPoint.speed, "stacked VIP movement speed is applied by NPoint");
        equal(true, player.nPoint.wearingTrainArmor, "training armor remains equipped with its duration option");
        equal(40, player.nPoint.tlSubSD, "training armor retains its existing damage reduction");
        equal(0, trainingArmor.itemOptions.get(0).param, "training armor option 9 remains its duration counter");
    }

    private static void testTradeSettlement() {
        TradeSettlement.FinalGold finalGold = TradeSettlement.calculateGold(1_000, 800, 200, 50);
        equal(850L, finalGold.player1(), "trade subtracts sent gold and adds received gold for player one");
        equal(950L, finalGold.player2(), "trade subtracts sent gold and adds received gold for player two");

        TradeSettlement.FinalGold noTransfer = TradeSettlement.calculateGold(0, 0, 0, 0);
        equal(0L, noTransfer.player1(), "zero gold offer preserves player one balance");
        equal(0L, noTransfer.player2(), "zero gold offer preserves player two balance");

        throwsType(IllegalArgumentException.class,
                () -> TradeSettlement.calculateGold(10, 20, 11, 0),
                "trade cannot offer more gold than the sender owns");
        throwsType(IllegalArgumentException.class,
                () -> TradeSettlement.calculateGold(Inventory.LIMIT_GOLD - 5, 10, 0, 10),
                "trade cannot exceed the gold cap");
        throwsType(IllegalArgumentException.class,
                () -> TradeSettlement.calculateGold(-1, 10, 0, 0),
                "trade rejects invalid current balances");

        check(TradeSettlement.matchesBag(List.of(new Item()), List.of(new Item())),
                "unchanged empty inventory slots match snapshots");
        Item liveItem = new Item();
        liveItem.template = new ItemTemplate();
        liveItem.template.id = 42;
        liveItem.quantity = 7;
        liveItem.createTime = 1234;
        ItemOptionTemplate optionTemplate = new ItemOptionTemplate(8, "test option", 0);
        liveItem.itemOptions.add(new Item.ItemOption(optionTemplate, 9));
        Item matchingSnapshot = new Item();
        matchingSnapshot.template = liveItem.template;
        matchingSnapshot.quantity = 7;
        matchingSnapshot.createTime = 1234;
        matchingSnapshot.itemOptions.add(new Item.ItemOption(optionTemplate, 9));
        check(TradeSettlement.matchesBag(List.of(liveItem), List.of(matchingSnapshot)),
                "matching item identity, quantity, options and create time pass snapshot validation");
        matchingSnapshot.itemOptions.get(0).param++;
        check(!TradeSettlement.matchesBag(List.of(liveItem), List.of(matchingSnapshot)),
                "item option drift invalidates the snapshot");
        matchingSnapshot.itemOptions.get(0).param--;
        matchingSnapshot.quantity++;
        check(!TradeSettlement.matchesBag(List.of(liveItem), List.of(matchingSnapshot)),
                "item quantity drift invalidates the snapshot");
        check(!TradeSettlement.matchesBag(List.of(), List.of(new Item())),
                "inventory size drift invalidates the snapshot");
        check(!TradeSettlement.matchesBag(null, List.of()),
                "missing live inventory invalidates the snapshot");
    }

    private static void testTradeApproval() {
        TradeApproval approval = new TradeApproval();
        equal(TradeApproval.Status.NOT_LOCKED, approval.accept(0),
                "acceptance is rejected until both players lock the offer");
        approval.lock(0);
        approval.lock(1);
        equal(TradeApproval.Status.WAITING, approval.accept(0), "first player waits for the other confirmation");
        equal(TradeApproval.Status.WAITING, approval.accept(0), "repeat confirmation by one player does not complete trade");
        equal(1, approval.acceptedCount(), "repeat confirmation counts one distinct player");
        equal(TradeApproval.Status.COMPLETE, approval.accept(1), "second player completes the same locked offer");

        approval.offerChanged();
        equal(0, approval.acceptedCount(), "offer change clears both confirmations");
        equal(TradeApproval.Status.NOT_LOCKED, approval.accept(1), "offer change also clears both locks");
        approval.lock(0);
        approval.lock(1);
        equal(TradeApproval.Status.WAITING, approval.accept(0), "first player reconfirms changed offer");
        equal(TradeApproval.Status.COMPLETE, approval.accept(1), "second player reconfirms changed offer");
        throwsType(IllegalArgumentException.class, () -> approval.lock(2), "unknown trade participant rejected");
    }

    private static void testTradePersistenceAtomicity() throws Exception {
        Player player1 = tradePersistencePlayer(101, "TradeA");
        Player player2 = tradePersistencePlayer(202, "TradeB");
        List<Item> bag1 = List.of(new Item());
        List<Item> bag2 = List.of(new Item());

        AtomicBoolean autoCommit = new AtomicBoolean(true);
        AtomicBoolean connectionClosed = new AtomicBoolean();
        AtomicInteger updateCalls = new AtomicInteger();
        AtomicInteger commits = new AtomicInteger();
        AtomicInteger rollbacks = new AtomicInteger();
        Connection successfulConnection = fakeTradeConnection(autoCommit, connectionClosed,
                updateCalls, commits, rollbacks, -1);
        TradePersistence.persist(successfulConnection, player1, player2,
                10, 20, List.of(), List.of(), bag1, bag2, bag1, bag2,
                100, 200, 110, 190);
        equal(3, updateCalls.get(), "trade persists both inventories and history on one connection");
        equal(1, commits.get(), "trade persistence commits the three writes together");
        equal(0, rollbacks.get(), "successful trade persistence does not roll back");
        check(autoCommit.get(), "trade persistence restores auto-commit after commit");
        check(!connectionClosed.get(), "trade persistence leaves connection ownership to caller");

        for (int failAt : new int[]{2, 3}) {
            autoCommit.set(true);
            connectionClosed.set(false);
            updateCalls.set(0);
            commits.set(0);
            rollbacks.set(0);
            Connection failingConnection = fakeTradeConnection(autoCommit, connectionClosed,
                    updateCalls, commits, rollbacks, failAt);
            boolean failed = false;
            try {
                TradePersistence.persist(failingConnection, player1, player2,
                        10, 20, List.of(), List.of(), bag1, bag2, bag1, bag2,
                        100, 200, 110, 190);
            } catch (SQLException expected) {
                failed = true;
            }
            check(failed, "trade persistence propagates write failure at step " + failAt);
            equal(0, commits.get(), "trade persistence never commits after failure at step " + failAt);
            equal(1, rollbacks.get(), "trade persistence rolls back all prior writes at step " + failAt);
            check(autoCommit.get(), "trade persistence restores auto-commit after rollback step " + failAt);
            check(!connectionClosed.get(), "trade persistence keeps supplied connection open after rollback");
        }
    }

    private static Player tradePersistencePlayer(long id, String name) {
        Player player = new Player();
        player.id = id;
        player.name = name;
        player.idMark.setLoadedAllDataPlayer(true);
        player.inventory.itemsBag.add(new Item());
        return player;
    }

    private static Connection fakeTradeConnection(AtomicBoolean autoCommit,
            AtomicBoolean connectionClosed, AtomicInteger updateCalls, AtomicInteger commits,
            AtomicInteger rollbacks, int failAtUpdate) {
        InvocationHandler handler = (proxy, method, args) -> switch (method.getName()) {
            case "getAutoCommit" -> autoCommit.get();
            case "setAutoCommit" -> {
                autoCommit.set((Boolean) args[0]);
                yield null;
            }
            case "prepareStatement" -> Proxy.newProxyInstance(PreparedStatement.class.getClassLoader(),
                    new Class<?>[]{PreparedStatement.class}, (statementProxy, statementMethod, statementArgs) -> {
                        return switch (statementMethod.getName()) {
                            case "setObject", "close" -> null;
                            case "executeUpdate" -> {
                                int updateNumber = updateCalls.incrementAndGet();
                                if (updateNumber == failAtUpdate) {
                                    throw new SQLException("simulated trade write failure " + updateNumber);
                                }
                                yield 1;
                            }
                            default -> defaultValue(statementMethod.getReturnType());
                        };
                    });
            case "commit" -> {
                commits.incrementAndGet();
                yield null;
            }
            case "rollback" -> {
                rollbacks.incrementAndGet();
                yield null;
            }
            case "close" -> {
                connectionClosed.set(true);
                yield null;
            }
            default -> defaultValue(method.getReturnType());
        };
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class}, handler);
    }

    private static void testVndExchange() throws Exception {
        installDummyTemplates();
        Manager.ITEM_TEMPLATES.get(ConstItem.THOI_VANG).isUpToUp = true;
        Manager.ITEM_TEMPLATES.get(ConstItem.THOI_VANG).name = "Thỏi vàng";

        try (ServerSocket listener = new ServerSocket(0);
             Socket socket = new Socket("127.0.0.1", listener.getLocalPort());
             Socket accepted = listener.accept()) {
            Player player = new Player();
            player.id = 99101;
            player.isPlayer = true;
            player.idMark.setLoadedAllDataPlayer(true);
            MySession session = new MySession(socket);
            session.userId = 8801;
            session.actived = true;
            session.vnd = 50_000;
            player.setSession(session);
            giveEmptyBagSlots(player, 5);

            // Túi đầy: chỉ có ô trống đã bị lấp, không có chồng 457 để gộp.
            List<Item> fullBag = new ArrayList<>();
            Item blockedGoldBars = new Item();
            blockedGoldBars.template = Manager.ITEM_TEMPLATES.get(ConstItem.THOI_VANG);
            blockedGoldBars.quantity = 100;
            blockedGoldBars.itemOptions.add(new Item.ItemOption(30, 1));
            fullBag.add(blockedGoldBars);
            player.inventory.itemsBag = fullBag;
            AtomicInteger supplierCalls = new AtomicInteger();
            equal(VndExchange.Result.BAG_FULL,
                    VndExchange.exchange(player, 10_000, () -> {
                        supplierCalls.incrementAndGet();
                        throw new IllegalStateException("must not touch the database when the bag is full");
                    }),
                    "full bag rejects the exchange");
            equal(0, supplierCalls.get(), "full bag never borrows a connection");
            equal(50_000, session.vnd, "full bag leaves VND untouched");

            player.inventory.itemsBag.clear();
            giveEmptyBagSlots(player, 5);
            for (int invalid : new int[]{-1, 0, 9_999, 10_500, 500_001}) {
                equal(VndExchange.Result.INVALID_AMOUNT,
                        VndExchange.exchange(player, invalid, () -> {
                            supplierCalls.incrementAndGet();
                            throw new IllegalStateException("invalid amount must not reach the database");
                        }),
                        "amount " + invalid + " rejected");
            }
            equal(0, supplierCalls.get(), "invalid amounts never borrow a connection");

            session.actived = false;
            equal(VndExchange.Result.NOT_ACTIVED,
                    VndExchange.exchange(player, 10_000, () -> fakeVndConnection(-1).connection),
                    "inactive account cannot exchange");
            session.actived = true;

            player.beforeDispose = true;
            equal(VndExchange.Result.UNAVAILABLE,
                    VndExchange.exchange(player, 10_000, () -> fakeVndConnection(-1).connection),
                    "player being disposed cannot exchange");
            player.beforeDispose = false;

            equal(VndExchange.Result.UNAVAILABLE,
                    VndExchange.exchange(player, 10_000, () -> {
                        throw new SQLException("pool exhausted");
                    }),
                    "connection failure reports unavailable without kicking");
            equal(50_000, session.vnd, "connection failure leaves VND untouched");
            check(!player.skipDatabaseSaveAfterTradeFailure,
                    "connection failure does not block later saves");

            VndConnection accountShort = fakeVndConnection(-1);
            accountShort.accountRows.set(0);
            equal(VndExchange.Result.NOT_ENOUGH_VND,
                    VndExchange.exchange(player, 10_000, () -> accountShort.connection),
                    "database balance wins over the stale RAM balance");
            equal(0, accountShort.commits.get(), "empty account update never commits");
            equal(1, accountShort.rollbacks.get(), "empty account update rolls back");
            equal(50_000, session.vnd, "rejected exchange leaves VND untouched");
            equal(0, countItem(player.inventory.itemsBag, ConstItem.THOI_VANG),
                    "rejected exchange leaves the bag untouched");
            check(!player.skipDatabaseSaveAfterTradeFailure,
                    "rejected exchange keeps later saves enabled");

            VndConnection bagFailure = fakeVndConnection(2);
            bagFailure.bagRows.set(0);
            equal(VndExchange.Result.DATABASE_ERROR,
                    VndExchange.exchange(player, 10_000, () -> bagFailure.connection),
                    "bag write failure reports a database error");
            equal(1, bagFailure.rollbacks.get(), "bag write failure rolls back the VND debit");
            equal(50_000, session.vnd, "bag write failure leaves VND untouched");
            equal(0, countItem(player.inventory.itemsBag, ConstItem.THOI_VANG),
                    "bag write failure leaves the bag untouched");
            check(player.skipDatabaseSaveAfterTradeFailure,
                    "bag write failure blocks the stale snapshot from being saved");
            player.skipDatabaseSaveAfterTradeFailure = false;

            VndConnection success = fakeVndConnection(-1);
            success.accountRows.set(1);
            success.bagRows.set(1);
            equal(VndExchange.Result.SUCCESS,
                    VndExchange.exchange(player, 10_000, () -> success.connection),
                    "valid exchange succeeds");
            equal(40_000, session.vnd, "successful exchange debits RAM VND");
            equal(20, countItem(player.inventory.itemsBag, ConstItem.THOI_VANG),
                    "successful exchange credits 20 Thỏi vàng");
            equal(1, success.commits.get(), "successful exchange commits once");
            equal(0, success.rollbacks.get(), "successful exchange does not roll back");
            equal(2, success.statements.get(), "successful exchange writes account and player");
            check(success.autoCommit.get(), "exchange restores auto-commit after commit");
            equal("update account set vnd = vnd - ? where id = ? and vnd >= ?",
                    success.accountSql.get(), "account debit is guarded by the balance condition");

            equal(VndExchange.Result.SUCCESS,
                    VndExchange.exchange(player, 20_000, () -> fakeVndConnection(-1).connection),
                    "second exchange still succeeds");
            equal(60, countItem(player.inventory.itemsBag, ConstItem.THOI_VANG),
                    "second exchange merges 40 bars into the existing 20-bar stack");
            equal(1, countItems(player.inventory.itemsBag, ConstItem.THOI_VANG),
                    "merged stack keeps a single slot for the template");
            equal(20_000, session.vnd, "second exchange debits its own amount");

            player.inventory.itemsBag.clear();
            giveEmptyBagSlots(player, 2);
            session.vnd = 15_000;
            VndConnection sharedAccount = fakeVndConnection(-1);
            sharedAccount.useBalance = true;
            sharedAccount.balance.set(15_000);
            AtomicInteger successes = new AtomicInteger();
            AtomicInteger rejected = new AtomicInteger();
            Thread[] threads = new Thread[2];
            for (int i = 0; i < threads.length; i++) {
                threads[i] = new Thread(() -> {
                    VndExchange.Result result = VndExchange.exchange(player, 10_000,
                            () -> sharedAccount.connection);
                    if (result == VndExchange.Result.SUCCESS) {
                        successes.incrementAndGet();
                    } else if (result == VndExchange.Result.NOT_ENOUGH_VND) {
                        rejected.incrementAndGet();
                    }
                });
                threads[i].start();
            }
            for (Thread thread : threads) {
                thread.join();
            }
            equal(1, successes.get(), "only one of two concurrent exchanges succeeds");
            equal(1, rejected.get(), "the second concurrent exchange is rejected for balance");
            equal(5_000, session.vnd, "concurrent exchanges leave the exact remaining balance");
            equal(5_000, sharedAccount.balance.get(), "database balance matches the RAM balance");
            equal(20, countItem(player.inventory.itemsBag, ConstItem.THOI_VANG),
                    "only one exchange credits Thỏi vàng");
        }
    }

    private static final class VndConnection {
        Connection connection;
        final AtomicBoolean autoCommit = new AtomicBoolean(true);
        final AtomicInteger statements = new AtomicInteger();
        final AtomicInteger commits = new AtomicInteger();
        final AtomicInteger rollbacks = new AtomicInteger();
        final AtomicInteger accountRows = new AtomicInteger(1);
        final AtomicInteger bagRows = new AtomicInteger(1);
        final AtomicReference<String> accountSql = new AtomicReference<>("");
        final AtomicInteger debit = new AtomicInteger(0);
        final AtomicInteger balance = new AtomicInteger(Integer.MAX_VALUE);
        volatile boolean useBalance;
    }

    private static VndConnection fakeVndConnection(int failAtStatement) {
        VndConnection state = new VndConnection();
        InvocationHandler handler = (proxy, method, args) -> switch (method.getName()) {
            case "getAutoCommit" -> state.autoCommit.get();
            case "setAutoCommit" -> {
                state.autoCommit.set((Boolean) args[0]);
                yield null;
            }
            case "prepareStatement" -> {
                String sql = (String) args[0];
                InvocationHandler statementHandler = (statementProxy, statementMethod, statementArgs) -> {
                    switch (statementMethod.getName()) {
                        case "setObject" -> {
                            if (sql.startsWith("update account")
                                    && statementArgs[1] instanceof Integer amount) {
                                state.debit.set(amount);
                            }
                            return null;
                        }
                        case "close" -> {
                            return null;
                        }
                        case "executeUpdate" -> {
                            int number = state.statements.incrementAndGet();
                            if (number == failAtStatement) {
                                throw new SQLException("simulated exchange write failure " + number);
                            }
                            if (sql.startsWith("update account")) {
                                state.accountSql.set(sql);
                                if (state.accountRows.get() == 0) {
                                    return 0;
                                }
                                if (!state.useBalance) {
                                    return 1;
                                }
                                synchronized (state) {
                                    if (state.balance.get() < state.debit.get()) {
                                        return 0;
                                    }
                                    state.balance.addAndGet(-state.debit.get());
                                    return 1;
                                }
                            }
                            return state.bagRows.get();
                        }
                        default -> {
                            return defaultValue(statementMethod.getReturnType());
                        }
                    }
                };
                yield Proxy.newProxyInstance(PreparedStatement.class.getClassLoader(),
                        new Class<?>[]{PreparedStatement.class}, statementHandler);
            }
            case "commit" -> {
                state.commits.incrementAndGet();
                yield null;
            }
            case "rollback" -> {
                state.rollbacks.incrementAndGet();
                yield null;
            }
            case "close" -> null;
            default -> defaultValue(method.getReturnType());
        };
        state.connection = (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class}, handler);
        return state;
    }

    private static int countItems(List<Item> bag, int templateId) {
        int slots = 0;
        for (Item item : bag) {
            if (item != null && item.isNotNullItem() && item.template.id == templateId) {
                slots++;
            }
        }
        return slots;
    }

    private static int countItem(List<Item> bag, int templateId) {
        int total = 0;
        for (Item item : bag) {
            if (item != null && item.isNotNullItem() && item.template.id == templateId) {
                total += item.quantity;
            }
        }
        return total;
    }

    private static void testImageRequestPolicy() throws IOException {
        Set<String> names = Set.of("logo", "loading_1");
        check(ImageRequestPolicy.isAllowedRequest("logo", 1, names), "allowlisted image accepted");
        check(!ImageRequestPolicy.isAllowedRequest("../secret", 1, names), "path traversal name rejected");
        check(!ImageRequestPolicy.isAllowedRequest("logo", 0, names), "invalid zoom rejected");
        check(!ImageRequestPolicy.isAllowedRequest("unknown", 1, names), "unknown image rejected");
        check(!ImageRequestPolicy.isAllowedRequest("logo", 1, null), "missing allowlist rejected");

        Path temporary = Files.createTempDirectory("nro-image-policy-");
        try {
            Path root = Files.createDirectory(temporary.resolve("images"));
            Path zoom = Files.createDirectory(root.resolve("x1"));
            Path image = Files.write(zoom.resolve("logo.png"), new byte[]{1, 2, 3});
            equal(image.toRealPath(), ImageRequestPolicy.resolveImage(root, 1, "logo"), "image resolves inside root");
            equal(null, ImageRequestPolicy.resolveImage(root, 2, "logo"), "missing zoom image rejected");
            equal(null, ImageRequestPolicy.resolveImage(root, 1, "../secret"), "traversal path rejected");

            Path outside = Files.write(temporary.resolve("outside.png"), new byte[]{9});
            Path symlink = zoom.resolve("external.png");
            boolean symlinkCheckRan = false;
            try {
                Files.createSymbolicLink(symlink, outside);
                symlinkCheckRan = true;
                equal(null, ImageRequestPolicy.resolveImage(root, 1, "external"), "symlink outside root rejected");
            } catch (UnsupportedOperationException | SecurityException e) {
                // The path traversal cases above remain covered when this OS disallows symlinks.
            } catch (IOException e) {
                // Windows may reject symlink creation without developer mode or elevated privileges.
            }
            if (!symlinkCheckRan) {
                System.out.println("SKIP: symlink traversal check unavailable on this Windows account");
            }
        } finally {
            try (var paths = Files.walk(temporary)) {
                paths.sorted((left, right) -> right.getNameCount() - left.getNameCount())
                        .forEach(path -> {
                            try {
                                Files.deleteIfExists(path);
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        });
            }
        }
    }

    private static void testAchievementRewardBounds() throws InterruptedException {
        Manager.ACHIEVEMENT_TEMPLATE.clear();
        for (int i = 0; i < 4; i++) {
            Manager.ACHIEVEMENT_TEMPLATE.add(new AchievementTemplate("", "", 0, 3));
        }
        Player player = new Player();
        for (int i = 0; i < 4; i++) {
            player.achievement.add(new AchievementQuest(3, false));
        }
        check(player.achievement.canReward(3), "completed achievement can be claimed");
        AtomicInteger rewardClaims = new AtomicInteger();
        CountDownLatch start = new CountDownLatch(1);
        Runnable claim = () -> {
            try {
                start.await();
                synchronized (player.achievement) {
                    if (player.achievement.canReward(3)) {
                        player.achievement.reward(3);
                        rewardClaims.incrementAndGet();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
        Thread first = new Thread(claim);
        Thread second = new Thread(claim);
        first.start();
        second.start();
        start.countDown();
        first.join();
        second.join();
        equal(1, rewardClaims.get(), "concurrent achievement claim succeeds once");
        check(!player.achievement.canReward(3), "claimed achievement cannot be claimed twice");
        check(!player.achievement.canReward(-1), "negative achievement index rejected");
        check(!player.achievement.canReward(4), "index beyond template list rejected");
        Manager.ACHIEVEMENT_TEMPLATE.clear();
        check(!player.achievement.canReward(0), "empty template list rejected safely");
        Manager.ACHIEVEMENT_TEMPLATE.add(null);
        player.achievement.add(new AchievementQuest(3, false));
        check(!player.achievement.canReward(0), "null achievement template rejected safely");
        player.achievement.add(null);
        player.achievement.done(5, 1);
        player.achievement.doneNotAdd(5, 1);
        player.achievement.reward(5);
        equal(null, player.achievement.get(5), "null achievement entry stays unchanged safely");
        Manager.ACHIEVEMENT_TEMPLATE.clear();
        player.achievement.dispose();
    }

    private static void testAdminIdentityFlag() throws IOException {
        try (ServerSocket listener = new ServerSocket(0);
             Socket client = new Socket("127.0.0.1", listener.getLocalPort());
             Socket accepted = listener.accept()) {
            Player player = new Player();
            MySession session = new MySession(client);
            player.setSession(session);
            check(!player.isAdmin(), "non-admin session denied");
            check(!MapEntryPolicy.canEnter(player, -1, ConstMap.MAP_MO_DA_MAI),
                    "regular low-power player remains blocked from Mỏ Đá");
            session.isAdmin = true;
            check(player.isAdmin(), "admin session accepted");
            check(MapEntryPolicy.canEnter(player, -1, ConstMap.MAP_MO_DA_MAI),
                    "authenticated admin bypasses Mỏ Đá power gate");
            Pet adminPet = new Pet(player);
            check(MapEntryPolicy.canEnter(adminPet, -1, ConstMap.MAP_MO_DA_MAI),
                    "admin's pet can follow the admin into Mỏ Đá");
            player.setSession(null);
            check(!player.isAdmin(), "missing session denied");
            check(!MapEntryPolicy.canEnter(player, -1, ConstMap.MAP_MO_DA_MAI),
                    "admin gate override ends when authenticated session is removed");
        }
    }

    private static void installDummyTemplates() {
        Manager.ITEM_TEMPLATES.clear();
        for (int i = 0; i <= 1300; i++) {
            ItemTemplate template = new ItemTemplate();
            template.id = (short) i;
            template.name = "Item " + i;
            template.description = "";
            template.type = (byte) (i == 189 ? 9 : 27);
            template.isUpToUp = (i == 821 || i == 2002);
            Manager.ITEM_TEMPLATES.add(template);
        }
        Manager.ITEM_OPTION_TEMPLATES.clear();
        for (int i = 0; i <= 250; i++) {
            Manager.ITEM_OPTION_TEMPLATES.add(new ItemOptionTemplate(i, "Opt " + i + " +#", 0));
        }
    }

    private static void giveEmptyBagSlots(Player player, int count) {
        for (int i = 0; i < count; i++) {
            player.inventory.itemsBag.add(new Item());
        }
    }

    private static byte[] buildBytes(ByteWriter writer) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (DataOutputStream dos = new DataOutputStream(baos)) {
            writer.write(dos);
        }
        return baos.toByteArray();
    }

    @FunctionalInterface
    private interface ByteWriter {
        void write(DataOutputStream dos) throws IOException;
    }

    private static void testLuckyRound() throws IOException {
        LuckyRound.SpinPlan negPlan = LuckyRound.planSpin(LuckyRound.USING_GOLD, (byte) -1, 0);
        equal(LuckyRound.SpinValidation.INVALID_COUNT, negPlan.status(), "negative spin count rejected");

        LuckyRound.SpinPlan zeroPlan = LuckyRound.planSpin(LuckyRound.USING_GOLD, (byte) 0, 0);
        equal(LuckyRound.SpinValidation.INVALID_COUNT, zeroPlan.status(), "zero spin count rejected");

        LuckyRound.SpinPlan eightPlan = LuckyRound.planSpin(LuckyRound.USING_GOLD, (byte) 8, 0);
        equal(LuckyRound.SpinValidation.INVALID_COUNT, eightPlan.status(), "spin count above 7 rejected");

        LuckyRound.SpinPlan ninePlan = LuckyRound.planSpin(LuckyRound.USING_GOLD, (byte) 9, 0);
        equal(LuckyRound.SpinValidation.INVALID_COUNT, ninePlan.status(), "9-ball int-overflow spin rejected");

        LuckyRound.SpinPlan boxFullPlan = LuckyRound.planSpin(LuckyRound.USING_GOLD, (byte) 6, 95);
        equal(LuckyRound.SpinValidation.BOX_FULL, boxFullPlan.status(), "full lucky box rejected");

        LuckyRound.SpinPlan badTypePlan = LuckyRound.planSpin((byte) 99, (byte) 1, 0);
        equal(LuckyRound.SpinValidation.INVALID_TYPE, badTypePlan.status(), "invalid lucky round type rejected");

        LuckyRound.SpinPlan sevenGoldPlan = LuckyRound.planSpin(LuckyRound.USING_GOLD, (byte) 7, 93);
        equal(LuckyRound.SpinValidation.OK, sevenGoldPlan.status(), "7-ball spin at capacity boundary allowed");
        equal(7L * 250_000_000L, sevenGoldPlan.totalCost(), "7-ball gold cost calculated without overflow");

        LuckyRound.SpinPlan sevenGemPlan = LuckyRound.planSpin(LuckyRound.USING_GEM, (byte) 7, 0);
        equal(LuckyRound.SpinValidation.OK, sevenGemPlan.status(), "7-ball gem spin allowed");
        equal(28L, sevenGemPlan.totalCost(), "7-ball gem cost matches");

        installDummyTemplates();
        try {
            Player player = new Player();
            player.id = 9001;
            player.idMark.setTypeLuckyRound(LuckyRound.USING_GOLD);
            player.inventory.gold = 1_000_000_000L;

            LuckyRound.gI().readOpenBall(player, new Message((byte) -127, buildBytes(dos -> {
                dos.writeByte(0);
                dos.writeByte(9);
            })));
            equal(1_000_000_000L, player.inventory.gold, "readOpenBall rejects 9-ball overflow spin");
            equal(0, player.inventory.itemsBoxCrackBall.size(), "rejected 9-ball spin adds no box items");

            LuckyRound.gI().readOpenBall(player, new Message((byte) -127, buildBytes(dos -> {
                dos.writeByte(0);
                dos.writeByte(-1);
            })));
            equal(1_000_000_000L, player.inventory.gold, "readOpenBall rejects negative count");
            equal(0, player.inventory.itemsBoxCrackBall.size(), "negative count adds no box items");

            LuckyRound.gI().readOpenBall(player, new Message((byte) -127, buildBytes(dos -> {
                dos.writeByte(0);
                dos.writeByte(2);
            })));
            equal(500_000_000L, player.inventory.gold, "valid 2-ball gold spin deducts 500M gold");
            equal(2, player.inventory.itemsBoxCrackBall.size(), "valid 2-ball spin grants 2 box items");

            LuckyRound.gI().readOpenBall(player, new Message((byte) -127, buildBytes(dos -> {
                dos.writeByte(0);
                dos.writeByte(3);
            })));
            equal(500_000_000L, player.inventory.gold, "insufficient gold leaves balance unchanged");
            equal(2, player.inventory.itemsBoxCrackBall.size(), "insufficient gold grants no rewards");

            player.idMark.setTypeLuckyRound(LuckyRound.USING_TICKET);
            giveEmptyBagSlots(player, 2);
            Item ticket = services.ItemService.gI().createNewItem((short) 821, 2);
            player.inventory.itemsBag.set(0, ticket);
            LuckyRound.gI().readOpenBall(player, new Message((byte) -127, buildBytes(dos -> {
                dos.writeByte(0);
                dos.writeByte(2);
            })));
            equal(4, player.inventory.itemsBoxCrackBall.size(), "valid ticket spin grants 2 box items");
            equal(0, ticket.quantity, "valid ticket spin consumes 2 tickets");
        } finally {
            Manager.ITEM_TEMPLATES.clear();
            Manager.ITEM_OPTION_TEMPLATES.clear();
        }
    }

    private static void testMagicTree() throws InterruptedException {
        Player player = new Player();
        player.id = 9002;
        long cost = MagicTree.getUpgradeGoldCost(1);
        check(cost > 0, "magic tree upgrade cost positive for level 1");
        long initialGold = cost * 3;
        player.inventory.gold = initialGold;
        player.inventory.gem = 1000;

        MagicTree tree = new MagicTree(player, (byte) 1, (byte) 0, System.currentTimeMillis(), false, 0L);
        player.magicTree = tree;

        tree.unupgradeMagicTree();
        equal(initialGold, player.inventory.gold, "cancel when not upgrading gives no free refund");

        tree.fastUpgradeMagicTree();
        equal(1000, player.inventory.gem, "fast upgrade when not upgrading charges no gem");
        equal(1, tree.level, "fast upgrade when not upgrading preserves level");

        tree.upgradeMagicTree();
        check(tree.isUpgrade, "upgradeMagicTree marks tree upgrading");
        equal(initialGold - cost, player.inventory.gold, "upgradeMagicTree deducts upgrade gold");

        CountDownLatch start = new CountDownLatch(1);
        Runnable cancelTask = () -> {
            try {
                start.await();
                tree.unupgradeMagicTree();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
        Thread t1 = new Thread(cancelTask);
        Thread t2 = new Thread(cancelTask);
        t1.start();
        t2.start();
        start.countDown();
        t1.join();
        t2.join();

        check(!tree.isUpgrade, "concurrent cancel ends upgrading state");
        equal(initialGold, player.inventory.gold, "concurrent double cancel refunds exactly once");

        tree.upgradeMagicTree();
        equal(initialGold - cost, player.inventory.gold, "second upgrade deducts cost again");
        tree.lastTimeUpgrade = System.currentTimeMillis() - 10_000_000_000L;
        tree.unupgradeMagicTree();
        check(!tree.isUpgrade, "expired upgrade finishes on cancel attempt");
        equal(2, tree.level, "expired upgrade advances level before cancel");
        equal(initialGold - cost, player.inventory.gold, "expired upgrade cannot also refund gold");
    }

    private static void testZonePickItem() throws InterruptedException {
        installDummyTemplates();
        try {
            map.Map map = new map.Map(1000, "TestArena", (byte) 0, (byte) 1, (byte) 1, (byte) 0,
                    (byte) ConstMap.MAP_NORMAL, new int[1][1], new int[0], 1, 10, new ArrayList<>());
            Zone zone = map.zones.get(0);
            ItemMap drop = new ItemMap(zone, 19, 5, 100, 100, -1);
            zone.addItem(drop);

            Player p1 = new Player();
            p1.id = 9101;
            p1.zone = zone;
            p1.location.x = 100;
            p1.location.y = 100;
            giveEmptyBagSlots(p1, 5);

            Player p2 = new Player();
            p2.id = 9102;
            p2.zone = zone;
            p2.location.x = 100;
            p2.location.y = 100;
            giveEmptyBagSlots(p2, 5);

            CountDownLatch start = new CountDownLatch(1);
            Thread t1 = new Thread(() -> {
                try {
                    start.await();
                    zone.pickItem(p1, drop.itemMapId);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            Thread t2 = new Thread(() -> {
                try {
                    start.await();
                    zone.pickItem(p2, drop.itemMapId);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            t1.start();
            t2.start();
            start.countDown();
            t1.join();
            t2.join();

            check(drop.isPickedUp, "picked ground item flagged as picked up");
            check(zone.getItemMapByItemMapId(drop.itemMapId) == null, "picked item removed from zone");

            int totalQuantity = 0;
            for (Item it : p1.inventory.itemsBag) {
                if (it.template != null && it.template.id == 19) {
                    totalQuantity += it.quantity;
                }
            }
            for (Item it : p2.inventory.itemsBag) {
                if (it.template != null && it.template.id == 19) {
                    totalQuantity += it.quantity;
                }
            }
            equal(5, totalQuantity, "concurrent pickItem awards item to only one player");

            ItemMapService.gI().removeItemMapAndSendClient(drop);
            check(drop.isPickedUp, "late expiry cleanup skips already picked item cleanly");

            map.Map homeMap = new map.Map(21, "Lang", (byte) 0, (byte) 1, (byte) 1, (byte) 0,
                    (byte) ConstMap.MAP_NORMAL, new int[1][1], new int[0], 1, 10, new ArrayList<>());
            Zone homeZone = homeMap.zones.get(0);
            ItemMap homeFood = homeZone.getItemMapByTempId(74);
            check(homeFood != null, "home map initializes item 74");
            Player homePicker = new Player();
            homePicker.id = 9103;
            homePicker.zone = homeZone;
            homePicker.location.x = homeFood.x;
            homePicker.location.y = homeFood.y;
            giveEmptyBagSlots(homePicker, 5);
            homeZone.pickItem(homePicker, homeFood.itemMapId);
            check(!homeFood.isPickedUp, "home reusable item 74 remains reusable after pick");
            check(homeZone.getItemMapByItemMapId(homeFood.itemMapId) == homeFood,
                    "home reusable item stays in zone after pick");
        } finally {
            Manager.ITEM_TEMPLATES.clear();
            Manager.ITEM_OPTION_TEMPLATES.clear();
        }
    }

    private static void testInputRubyTransfer() throws IOException {
        check(Input.SELECT_LUCKYNUMBER != Input.TANG_NGOC_HONG,
                "SELECT_LUCKYNUMBER constant separated from TANG_NGOC_HONG");

        Player sender = new Player();
        sender.id = 9201;
        sender.name = "SenderTest";
        sender.inventory.ruby = 100;
        sender.inventory.gem = 50;

        Player receiver = new Player();
        receiver.id = 9202;
        receiver.name = "ReceiverTest";
        receiver.inventory.ruby = 10;
        receiver.inventory.gem = 20;

        equal(Input.RubyGiftResult.SAME_PLAYER, Input.transferRuby(sender, sender, 10),
                "self ruby transfer rejected");
        equal(Input.RubyGiftResult.INVALID_AMOUNT, Input.transferRuby(sender, receiver, 0),
                "zero ruby transfer rejected");
        equal(Input.RubyGiftResult.INVALID_AMOUNT, Input.transferRuby(sender, receiver, -5),
                "negative ruby transfer rejected");
        equal(Input.RubyGiftResult.INSUFFICIENT_RUBY, Input.transferRuby(sender, receiver, 101),
                "insufficient ruby rejected");
        equal(100, sender.inventory.ruby, "failed transfers preserve sender ruby");
        equal(50, sender.inventory.gem, "failed transfers preserve sender gem");

        receiver.inventory.ruby = Integer.MAX_VALUE - 5;
        equal(Input.RubyGiftResult.RECEIVER_LIMIT_REACHED, Input.transferRuby(sender, receiver, 10),
                "receiver ruby overflow rejected");
        equal(100, sender.inventory.ruby, "overflow rejection preserves sender ruby");
        equal(Integer.MAX_VALUE - 5, receiver.inventory.ruby, "overflow rejection preserves receiver ruby");

        receiver.inventory.ruby = 10;
        equal(Input.RubyGiftResult.SUCCESS, Input.transferRuby(sender, receiver, 30),
                "valid ruby transfer succeeds");
        equal(70, sender.inventory.ruby, "sender ruby deducted");
        equal(50, sender.inventory.gem, "sender green gem stays untouched on ruby gift");
        equal(40, receiver.inventory.ruby, "receiver ruby incremented");
        equal(20, receiver.inventory.gem, "receiver green gem stays untouched");

        try (ServerSocket listener = new ServerSocket(0);
             Socket client = new Socket("127.0.0.1", listener.getLocalPort());
             Socket accepted = listener.accept()) {
            MySession receiverSession = new MySession(client);
            receiverSession.userId = 99202;
            receiver.setSession(receiverSession);
            Client.gI().put(receiver);

            sender.idMark.setTypeInput(Input.TANG_NGOC_HONG);
            Input.gI().doInput(sender, new Message((byte) -125, buildBytes(dos -> {
                dos.writeByte(2);
                dos.writeUTF(receiver.name);
                dos.writeUTF("not-a-number");
            })));
            equal(70, sender.inventory.ruby, "doInput catches non-numeric ruby amount safely");

            Input.gI().doInput(sender, new Message((byte) -125, buildBytes(dos -> {
                dos.writeByte(2);
                dos.writeUTF(receiver.name);
                dos.writeUTF("15");
            })));
            equal(55, sender.inventory.ruby, "doInput TANG_NGOC_HONG deducts sender ruby");
            equal(50, sender.inventory.gem, "doInput TANG_NGOC_HONG leaves sender gem unchanged");
            equal(55, receiver.inventory.ruby, "doInput TANG_NGOC_HONG credits receiver ruby");
        } finally {
            Client.gI().removeIndexEntries(receiver);
            receiver.setSession(null);
        }
    }

    private static void testPvpAndOttSettlement() throws InterruptedException {
        Player p1 = new Player();
        p1.id = 9301;
        p1.name = "DuelistA";
        p1.inventory.gold = 500_000_000L;

        Player p2 = new Player();
        p2.id = 9302;
        p2.name = "DuelistB";
        p2.inventory.gold = 500_000_000L;

        ThachDau td = new ThachDau(p1, p2, 100_000_000);
        check(!td.started, "ThachDau constructor does not start match prematurely");
        check(p1.pvp == null && p2.pvp == null, "ThachDau constructor leaves player.pvp unset");
        equal(500_000_000L, p1.inventory.gold, "ThachDau constructor does not deduct gold prematurely");
        equal(500_000_000L, p2.inventory.gold, "ThachDau constructor keeps p2 gold intact");

        check(td.begin(), "ThachDau begin succeeds when both players have enough gold");
        check(td.started, "ThachDau begin starts match");
        check(p1.pvp == td && p2.pvp == td, "ThachDau begin binds both players");
        equal(400_000_000L, p1.inventory.gold, "ThachDau escrows stake from p1");
        equal(400_000_000L, p2.inventory.gold, "ThachDau escrows stake from p2");

        CountDownLatch loseStart = new CountDownLatch(1);
        Runnable loseTask = () -> {
            try {
                loseStart.await();
                td.lose(p1, TYPE_LOSE_PVP.DEAD);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
        Thread lt1 = new Thread(loseTask);
        Thread lt2 = new Thread(loseTask);
        lt1.start();
        lt2.start();
        loseStart.countDown();
        lt1.join();
        lt2.join();

        equal(400_000_000L, p1.inventory.gold, "ThachDau loser pays escrowed stake only once");
        equal(580_000_000L, p2.inventory.gold, "ThachDau winner receives stake plus 80% reward once");
        check(p1.pvp == null && p2.pvp == null, "ThachDau clears pvp references after settlement");
        equal(ConstPlayer.NON_PK, p1.typePk, "ThachDau resets p1 PK mode");
        equal(ConstPlayer.NON_PK, p2.typePk, "ThachDau resets p2 PK mode");

        p1.inventory.gold = 10_000L;
        ThachDau poorMatch = new ThachDau(p1, p2, 1_000_000);
        check(!poorMatch.begin(), "ThachDau rejects match when either player lacks wager gold");
        equal(10_000L, p1.inventory.gold, "rejected ThachDau preserves p1 gold");
        equal(580_000_000L, p2.inventory.gold, "rejected ThachDau preserves p2 gold");
        check(p1.pvp == null && p2.pvp == null, "rejected ThachDau leaves pvp references null");

        p1.inventory.gold = 200_000_000L;
        p2.inventory.gold = 200_000_000L;
        ThachDau aborted = new ThachDau(p1, p2, 50_000_000);
        check(aborted.begin(), "aborted match begins and escrows gold");
        aborted.dispose();
        equal(200_000_000L, p1.inventory.gold, "early dispose refunds p1 escrowed stake");
        equal(200_000_000L, p2.inventory.gold, "early dispose refunds p2 escrowed stake");

        Player ott1 = new Player();
        ott1.id = 9303;
        ott1.inventory.gold = 10_000_000L;
        Player ott2 = new Player();
        ott2.id = 9304;
        ott2.inventory.gold = 10_000_000L;

        equal(OttSettlement.Result.TIE, OttSettlement.settle(ott1, ott2, 0, 0), "OTT tie recognized");
        equal(10_000_000L, ott1.inventory.gold, "OTT tie leaves p1 gold unchanged");
        equal(10_000_000L, ott2.inventory.gold, "OTT tie leaves p2 gold unchanged");

        equal(OttSettlement.Result.PLAYER1_WIN, OttSettlement.settle(ott1, ott2, 0, 2),
                "OTT rock/scissors settles win cleanly");
        equal(14_800_000L, ott1.inventory.gold, "OTT winner gains 4.8M gold");
        equal(5_000_000L, ott2.inventory.gold, "OTT loser pays 5M gold");

        ott2.inventory.gold = 4_999_999L;
        equal(OttSettlement.Result.INSUFFICIENT_GOLD, OttSettlement.settle(ott1, ott2, 1, 0),
                "OTT rejects settlement when a player lacks 5M gold");
        equal(14_800_000L, ott1.inventory.gold, "insufficient OTT rejects free payout");
        equal(4_999_999L, ott2.inventory.gold, "insufficient OTT prevents negative gold");

        // Call-site replay test through NpcFactory CON_MEO OTT_ACCEPT handler
        Manager.NPCS.clear();
        NpcFactory.PLAYERID_OBJECT.clear();
        try {
            map.Map arena = new map.Map(1000, "OttZone", (byte) 0, (byte) 1, (byte) 1, (byte) 0,
                    (byte) ConstMap.MAP_NORMAL, new int[1][1], new int[0], 1, 10, new ArrayList<>());
            Zone sharedZone = arena.zones.get(0);
            ott1.zone = sharedZone;
            ott2.zone = sharedZone;
            ott1.inventory.gold = 10_000_000L;
            ott2.inventory.gold = 10_000_000L;
            ott1.idMark.setOtt(0);
            ott2.idMark.setIndexMenu(ConstNpc.OTT_ACCEPT);
            NpcFactory.PLAYERID_OBJECT.put(ott2.id, ott1);
            NpcFactory.createNpcConMeo();
            Npc conMeo = NpcManager.getNpc(ConstNpc.CON_MEO);
            check(conMeo != null, "CON_MEO npc registered for call-site test");

            CountDownLatch ottStart = new CountDownLatch(1);
            Runnable acceptTask = () -> {
                try {
                    ottStart.await();
                    conMeo.confirmMenu(ott2, 2);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            };
            Thread ot1 = new Thread(acceptTask);
            Thread ot2 = new Thread(acceptTask);
            ot1.start();
            ot2.start();
            ottStart.countDown();
            ot1.join();
            ot2.join();

            equal(14_800_000L, ott1.inventory.gold, "concurrent OTT_ACCEPT settles winner once");
            equal(5_000_000L, ott2.inventory.gold, "concurrent OTT_ACCEPT deducts loser once");
        } finally {
            NpcFactory.PLAYERID_OBJECT.clear();
            Manager.NPCS.clear();
        }
    }

    private static void testNpcOpenPolicyAndDistance() {
        check(NpcOpenPolicy.isTransactionNpc(ConstNpc.SANTA), "SANTA is a transaction NPC");
        check(NpcOpenPolicy.isTransactionNpc(ConstNpc.ONG_GOHAN), "ONG_GOHAN is a transaction NPC");
        check(NpcOpenPolicy.isTransactionNpc(ConstNpc.BA_HAT_MIT), "BA_HAT_MIT is a transaction NPC");
        check(NpcOpenPolicy.isTransactionNpc(ConstNpc.CUA_HANG_KY_GUI), "CUA_HANG_KY_GUI is a transaction NPC");
        check(NpcOpenPolicy.isTransactionNpc(ConstNpc.QUOC_VUONG), "QUOC_VUONG is a transaction NPC");
        check(!NpcOpenPolicy.isTransactionNpc(ConstNpc.TRONG_TAI), "TRONG_TAI is non-transaction NPC");
        check(!NpcOpenPolicy.isTransactionNpc(ConstNpc.CALICK), "CALICK is non-transaction NPC");
        check(!NpcOpenPolicy.isTransactionNpc(ConstNpc.LY_TIEU_NUONG), "LY_TIEU_NUONG keeps remote open policy");

        check(NpcOpenPolicy.allowsDistance(ConstNpc.SANTA, false, 59), "transaction NPC allowed at 59px");
        check(NpcOpenPolicy.allowsDistance(ConstNpc.SANTA, false, 60), "transaction NPC allowed at 60px");
        check(!NpcOpenPolicy.allowsDistance(ConstNpc.SANTA, false, 61), "transaction NPC rejected at 61px");
        check(NpcOpenPolicy.allowsDistance(ConstNpc.TRONG_TAI, false, 500),
                "non-transaction NPC allowed remotely on normal map");
        check(NpcOpenPolicy.allowsDistance(ConstNpc.TRONG_TAI, true, 60),
                "BlackBallWar map allows NPC at 60px");
        check(!NpcOpenPolicy.allowsDistance(ConstNpc.TRONG_TAI, true, 61),
                "BlackBallWar map rejects NPC at 61px");

        installDummyTemplates();
        Manager.NPCS.clear();
        try {
            map.Map normalMap = new map.Map(0, "LangAru", (byte) 0, (byte) 1, (byte) 1, (byte) 0,
                    (byte) ConstMap.MAP_NORMAL, new int[1][1], new int[0], 1, 10, new ArrayList<>());
            Zone zone = normalMap.zones.get(0);

            Npc quocVuong = new Npc(0, 1, 100, 100, ConstNpc.QUOC_VUONG, 0) {
                @Override
                public void openBaseMenu(Player player) {
                }

                @Override
                public void confirmMenu(Player player, int select) {
                }
            };
            Npc trongTai = new Npc(0, 1, 100, 100, ConstNpc.TRONG_TAI, 0) {
                @Override
                public void openBaseMenu(Player player) {
                }

                @Override
                public void confirmMenu(Player player, int select) {
                }
            };
            Npc lyTieuNuong = new Npc(0, 1, 100, 100, ConstNpc.LY_TIEU_NUONG, 0) {
                @Override
                public void openBaseMenu(Player player) {
                }

                @Override
                public void confirmMenu(Player player, int select) {
                }
            };

            Player player = new Player();
            player.id = 9401;
            player.zone = zone;
            player.location.x = 160;
            player.location.y = 100;

            check(quocVuong.canOpenNpc(player), "transaction NPC opens at 60px");
            check(quocVuong.canConfirmNpc(player), "transaction NPC confirm allowed at 60px");
            check(player.idMark.getNpcChose() == quocVuong, "npcChose updated on allowed open");

            player.location.x = 161;
            check(!quocVuong.canOpenNpc(player), "transaction NPC blocked at 61px");
            check(!quocVuong.canConfirmNpc(player), "transaction NPC confirm blocked at 61px");
            check(player.idMark.getNpcChose() == null, "blocked transaction NPC clears npcChose");

            player.location.x = 500;
            check(trongTai.canOpenNpc(player), "non-transaction NPC still opens remotely on normal map");
            check(lyTieuNuong.canOpenNpc(player), "LY_TIEU_NUONG opens remotely");
            check(player.idMark.getNpcChose() == lyTieuNuong, "LY_TIEU_NUONG sets npcChose cleanly");

            player.idMark.setIndexMenu(ConstNpc.MAKE_MATCH_PVP);
            ChangeMapService.gI().exitMap(player);
            check(player.idMark.getNpcChose() == null, "exitMap clears stale npcChose");
            equal(ConstNpc.IGNORE_MENU, player.idMark.getIndexMenu(), "exitMap resets indexMenu");

            map.Map homeMap = new map.Map(21, "Home", (byte) 0, (byte) 1, (byte) 1, (byte) 0,
                    (byte) ConstMap.MAP_NORMAL, new int[1][1], new int[0], 1, 10, new ArrayList<>());
            Zone homeZone = homeMap.zones.get(0);
            Npc dauThan = new Npc(21, 1, 100, 100, ConstNpc.DAU_THAN, 0) {
                @Override
                public void openBaseMenu(Player player) {
                }

                @Override
                public void confirmMenu(Player player, int select) {
                }
            };
            player.zone = homeZone;
            player.location.x = 500;
            check(dauThan.canOpenNpc(player), "DAU_THAN opens on home map 21");
            check(player.idMark.getNpcChose() == dauThan, "DAU_THAN sets npcChose on home map 21");

            map.Map blackBallMap = new map.Map(85, "BlackBall", (byte) 0, (byte) 1, (byte) 1, (byte) 0,
                    (byte) ConstMap.MAP_BLACK_BALL_WAR, new int[1][1], new int[0], 1, 10, new ArrayList<>());
            Npc blackBallNpc = new Npc(85, 1, 100, 100, ConstNpc.TRONG_TAI, 0) {
                @Override
                public void openBaseMenu(Player player) {
                }

                @Override
                public void confirmMenu(Player player, int select) {
                }
            };
            player.zone = blackBallMap.zones.get(0);
            player.location.x = 161;
            check(!blackBallNpc.canOpenNpc(player), "BlackBallWar enforces 60px even on normal NPC");
            check(!blackBallNpc.canConfirmNpc(player), "BlackBallWar confirm enforces 60px");
            player.location.x = 160;
            check(blackBallNpc.canOpenNpc(player), "BlackBallWar allows opening within 60px");
            check(blackBallNpc.canConfirmNpc(player), "BlackBallWar confirm allowed within 60px");
        } finally {
            Manager.NPCS.clear();
            Manager.ITEM_TEMPLATES.clear();
            Manager.ITEM_OPTION_TEMPLATES.clear();
        }
    }

    private static void testConsignShopPersistenceAndConcurrency() throws Exception {
        installDummyTemplates();
        ConsignShopManager.gI().listItem.clear();
        try (ServerSocket listener = new ServerSocket(0);
             Socket client1 = new Socket("127.0.0.1", listener.getLocalPort());
             Socket accepted1 = listener.accept();
             Socket client2 = new Socket("127.0.0.1", listener.getLocalPort());
             Socket accepted2 = listener.accept()) {

            // JSON option encode/decode roundtrip (previously Option.toString garbage)
            Item sampleItem = services.ItemService.gI().createNewItem((short) 457, 10);
            sampleItem.itemOptions.add(new Item.ItemOption(50, 25));
            sampleItem.itemOptions.add(new Item.ItemOption(86, 1));
            String encoded = ConsignShopDAO.encodeOptions(sampleItem.itemOptions);
            List<Item.ItemOption> decoded = ConsignShopDAO.decodeOptions(encoded);
            equal(2, decoded.size(), "decoded consign itemOption size preserved");
            equal(50, decoded.get(0).optionTemplate.id, "first option id preserved in JSON");
            equal(25, decoded.get(0).param, "first option param preserved in JSON");
            equal(86, decoded.get(1).optionTemplate.id, "second option id preserved in JSON");
            equal(0, ConsignShopDAO.decodeOptions("[]").size(), "empty JSON option array handled cleanly");
            equal(0, ConsignShopDAO.decodeOptions(null).size(), "null option JSON handled cleanly");

            // FSM transition guard
            check(ConsignShopDAO.isAllowedTransition(ConsignItem.STATUS_SELLING, ConsignItem.STATUS_SOLD),
                    "SELLING -> SOLD allowed");
            check(ConsignShopDAO.isAllowedTransition(ConsignItem.STATUS_SELLING, ConsignItem.STATUS_CANCELLED),
                    "SELLING -> CANCELLED allowed");
            check(ConsignShopDAO.isAllowedTransition(ConsignItem.STATUS_SOLD, ConsignItem.STATUS_CLAIMED),
                    "SOLD -> CLAIMED allowed");
            check(!ConsignShopDAO.isAllowedTransition(ConsignItem.STATUS_SOLD, ConsignItem.STATUS_CANCELLED),
                    "SOLD -> CANCELLED forbidden");
            check(!ConsignShopDAO.isAllowedTransition(ConsignItem.STATUS_CLAIMED, ConsignItem.STATUS_SELLING),
                    "CLAIMED -> SELLING forbidden");
            check(!ConsignShopDAO.isAllowedTransition(ConsignItem.STATUS_CANCELLED, ConsignItem.STATUS_CLAIMED),
                    "CANCELLED -> CLAIMED forbidden");

            AtomicInteger nextId = new AtomicInteger(10);
            AtomicInteger updateCalls = new AtomicInteger();
            AtomicInteger commits = new AtomicInteger();
            AtomicInteger rollbacks = new AtomicInteger();
            List<String> executedSql = new ArrayList<>();

            ConsignShopService.ConnectionSupplier okSupplier = () -> fakeConsignConnection(
                    nextId, updateCalls, commits, rollbacks, executedSql, -1, false);

            Player seller = new Player();
            seller.id = 9501;
            seller.name = "ConsignSeller";
            seller.idMark.setLoadedAllDataPlayer(true);
            MySession sellerSession = new MySession(client1);
            sellerSession.actived = false;
            seller.setSession(sellerSession);
            seller.inventory.gold = 10_000_000L;
            seller.inventory.gem = 20;
            giveEmptyBagSlots(seller, 5);
            Item sellable = services.ItemService.gI().createNewItem((short) 457, 10);
            sellable.itemOptions.add(new Item.ItemOption(86, 1));
            seller.inventory.itemsBag.set(0, sellable);

            ConsignShopService service = ConsignShopService.gI();

            // Non-activated rejected
            check(!service.tryKiGui(seller, 0, 100_000, (byte) 0, 2, okSupplier),
                    "non-activated account rejected for listing");
            equal(20, seller.inventory.gem, "rejected unactivated listing keeps gem unchanged");
            sellerSession.actived = true;

            // Validation checks before charging gem or inserting DB row
            check(!service.tryKiGui(seller, 0, -50, (byte) 0, 1, okSupplier), "negative price rejected");
            check(!service.tryKiGui(seller, 0, 100_000, (byte) 0, -2, okSupplier), "negative quantity rejected");
            check(!service.tryKiGui(seller, 0, 100_000, (byte) 0, 100, okSupplier), "quantity > 99 rejected");
            check(!service.tryKiGui(seller, 0, 100_000, (byte) 9, 1, okSupplier), "invalid currency rejected");
            check(!service.tryKiGui(seller, 5, 100_000, (byte) 0, 1, okSupplier), "out-of-bounds index == size rejected");
            equal(20, seller.inventory.gem, "invalid KiGui inputs preserve seller gem");
            equal(10, seller.inventory.itemsBag.get(0).quantity, "invalid KiGui inputs preserve item quantity");
            equal(0, commits.get(), "invalid KiGui executes no DB commit");

            // Rollback on DB failure leaves gem and bag untouched
            ConsignShopService.ConnectionSupplier failOnSecondWrite = () -> fakeConsignConnection(
                    nextId, new AtomicInteger(), commits, rollbacks, executedSql, 2, false);
            check(!service.tryKiGui(seller, 0, 100_000, (byte) 0, 4, failOnSecondWrite),
                    "KiGui DB failure returns false");
            equal(20, seller.inventory.gem, "failed KiGui rollback preserves seller gem");
            equal(10, seller.inventory.itemsBag.get(0).quantity, "failed KiGui rollback preserves item quantity");
            check(ConsignShopManager.gI().listItem.isEmpty(), "failed KiGui adds nothing to shop list");
            check(rollbacks.get() >= 1, "failed KiGui rolled back DB transaction");

            // Short protocol ID overflow rejected cleanly
            ConsignShopService.ConnectionSupplier overflowIdSupplier = () -> fakeConsignConnection(
                    new AtomicInteger(Short.MAX_VALUE + 1), new AtomicInteger(), commits, rollbacks, executedSql, -1, false);
            check(!service.tryKiGui(seller, 0, 100_000, (byte) 0, 4, overflowIdSupplier),
                    "consign order id > Short.MAX_VALUE rejected cleanly");
            equal(20, seller.inventory.gem, "ID overflow rejection preserves gem");

            // Valid listing succeeds with DB-assigned ID, -5 gem, -4 quantity
            commits.set(0);
            updateCalls.set(0);
            check(service.tryKiGui(seller, 0, 100_000, (byte) 0, 4, okSupplier), "valid KiGui succeeds");
            equal(15, seller.inventory.gem, "valid KiGui deducts 5 gem");
            equal(6, seller.inventory.itemsBag.get(0).quantity, "valid KiGui deducts 4 listed quantity");
            equal(1, ConsignShopManager.gI().listItem.size(), "listing added to ConsignShopManager");
            ConsignItem listed = ConsignShopManager.gI().listItem.get(0);
            equal(11, listed.id, "DB-generated id assigned cleanly");
            equal(ConsignItem.STATUS_SELLING, listed.status, "new listing has STATUS_SELLING");
            equal("ConsignSeller", listed.playerName, "seller playerName recorded");
            equal(1, commits.get(), "KiGui commits 1 transaction");

            // Buyer with full bag rejected without losing gold or changing listing status
            Player buyerFull = new Player();
            buyerFull.id = 9502;
            buyerFull.name = "BuyerFull";
            buyerFull.idMark.setLoadedAllDataPlayer(true);
            buyerFull.inventory.gold = 500_000L;
            check(!service.tryBuyItem(buyerFull, listed.id, okSupplier), "full-bag buyer rejected");
            equal(500_000L, buyerFull.inventory.gold, "full-bag buyer gold unchanged");
            check(!listed.isBuy, "full-bag rejection keeps listing active");

            // Concurrent race: buyerA vs buyerB buying the same listing
            Player buyerA = new Player();
            buyerA.id = 9503;
            buyerA.name = "BuyerA";
            buyerA.idMark.setLoadedAllDataPlayer(true);
            buyerA.inventory.gold = 500_000L;
            giveEmptyBagSlots(buyerA, 2);

            Player buyerB = new Player();
            buyerB.id = 9504;
            buyerB.name = "BuyerB";
            buyerB.idMark.setLoadedAllDataPlayer(true);
            buyerB.inventory.gold = 500_000L;
            giveEmptyBagSlots(buyerB, 2);

            CountDownLatch buyLatch = new CountDownLatch(1);
            AtomicInteger successfulBuys = new AtomicInteger();
            Thread bt1 = new Thread(() -> {
                try {
                    buyLatch.await();
                    if (service.tryBuyItem(buyerA, listed.id, okSupplier)) {
                        successfulBuys.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            Thread bt2 = new Thread(() -> {
                try {
                    buyLatch.await();
                    if (service.tryBuyItem(buyerB, listed.id, okSupplier)) {
                        successfulBuys.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            bt1.start();
            bt2.start();
            buyLatch.countDown();
            bt1.join();
            bt2.join();

            equal(1, successfulBuys.get(), "concurrent buyers result in exactly one purchase");
            check(listed.isBuy && listed.status == ConsignItem.STATUS_SOLD, "purchased listing moves to STATUS_SOLD");
            equal(900_000L, buyerA.inventory.gold + buyerB.inventory.gold, "exactly one buyer pays 100k gold");

            // Up-top rejected once sold without deducting 5M gold
            check(!service.tryConfirmUpTop(seller, listed.id, okSupplier), "up-top on sold listing rejected");
            equal(10_000_000L, seller.inventory.gold, "rejected up-top keeps seller gold intact");

            // Cancel rejected on already sold listing
            check(!service.tryClaimOrDel(seller, (byte) 1, listed.id, okSupplier), "cancel rejected on sold listing");

            // Concurrent double-claim by seller settles only once with 5% tax (95,000 gold)
            CountDownLatch claimLatch = new CountDownLatch(1);
            AtomicInteger successfulClaims = new AtomicInteger();
            Runnable claimTask = () -> {
                try {
                    claimLatch.await();
                    if (service.tryClaimOrDel(seller, (byte) 2, listed.id, okSupplier)) {
                        successfulClaims.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            };
            Thread ct1 = new Thread(claimTask);
            Thread ct2 = new Thread(claimTask);
            ct1.start();
            ct2.start();
            claimLatch.countDown();
            ct1.join();
            ct2.join();

            equal(1, successfulClaims.get(), "concurrent double claim pays out only once");
            equal(10_095_000L, seller.inventory.gold, "claim pays 100k minus 5% tax (95k)");
            check(ConsignShopManager.gI().listItem.isEmpty(), "claimed listing removed from active RAM list");

            // Second listing: concurrent buy vs cancel race + up-top valid case
            seller.inventory.gem = 20;
            check(service.tryKiGui(seller, 0, 200_000, (byte) 0, 2, okSupplier), "second KiGui succeeds");
            ConsignItem second = ConsignShopManager.gI().listItem.get(0);
            long beforeUpTop = second.lasttime;
            second.lasttime = beforeUpTop - 10_000L;
            check(service.tryConfirmUpTop(seller, second.id, okSupplier), "valid up-top updates lastTime");
            equal(5_095_000L, seller.inventory.gold, "valid up-top deducts 5M gold");
            check(second.lasttime > beforeUpTop - 10_000L, "valid up-top refreshes timestamp");

            Player buyerC = new Player();
            buyerC.id = 9505;
            buyerC.name = "BuyerC";
            buyerC.idMark.setLoadedAllDataPlayer(true);
            buyerC.inventory.gold = 500_000L;
            giveEmptyBagSlots(buyerC, 2);

            CountDownLatch raceLatch = new CountDownLatch(1);
            AtomicInteger winners = new AtomicInteger();
            Thread buyRace = new Thread(() -> {
                try {
                    raceLatch.await();
                    if (service.tryBuyItem(buyerC, second.id, okSupplier)) {
                        winners.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            Thread cancelRace = new Thread(() -> {
                try {
                    raceLatch.await();
                    if (service.tryClaimOrDel(seller, (byte) 1, second.id, okSupplier)) {
                        winners.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            buyRace.start();
            cancelRace.start();
            raceLatch.countDown();
            buyRace.join();
            cancelRace.join();

            equal(1, winners.get(), "concurrent buy vs cancel resolves exclusively for one party");

            // Rollback on DB failure during buyItem leaves item SELLING and buyer gold untouched
            ConsignItem rollbackOrder = new ConsignItem(99, (short) 457, (int) seller.id, seller.name, (byte) 3,
                    150_000, -1, 1, System.currentTimeMillis(), sampleItem.itemOptions, false, ConsignItem.STATUS_SELLING, null);
            ConsignShopManager.gI().addItem(rollbackOrder);
            Player buyerFail = new Player();
            buyerFail.id = 9506;
            buyerFail.name = "BuyerFail";
            buyerFail.idMark.setLoadedAllDataPlayer(true);
            buyerFail.inventory.gold = 300_000L;
            giveEmptyBagSlots(buyerFail, 2);
            int rollbacksBefore = rollbacks.get();
            check(!service.tryBuyItem(buyerFail, rollbackOrder.id, failOnSecondWrite),
                    "buyItem fails when DB player inventory update fails");
            equal(300_000L, buyerFail.inventory.gold, "failed buyItem rollback keeps buyer gold intact");
            check(!rollbackOrder.isBuy && rollbackOrder.status == ConsignItem.STATUS_SELLING,
                    "failed buyItem rollback keeps order SELLING");
            check(rollbacks.get() > rollbacksBefore, "failed buyItem triggers DB rollback");

            check(executedSql.stream().anyMatch(sql -> sql.contains("INSERT INTO `shop_ky_gui`")),
                    "parameterized INSERT used for listing");
            check(executedSql.stream().anyMatch(sql -> sql.contains("WHERE `id` = ? AND `isBuy` = ?")),
                    "optimistic status guard UPDATE used for transitions");
            check(executedSql.stream().noneMatch(sql -> sql.toUpperCase().contains("TRUNCATE")),
                    "no TRUNCATE issued during consign operations");
        } finally {
            ConsignShopManager.gI().listItem.clear();
            Manager.ITEM_TEMPLATES.clear();
            Manager.ITEM_OPTION_TEMPLATES.clear();
        }
    }

    private static Connection fakeConsignConnection(AtomicInteger nextId, AtomicInteger updateCalls,
            AtomicInteger commits, AtomicInteger rollbacks, List<String> executedSql,
            int failAtUpdate, boolean failUpdateRow) {
        AtomicBoolean autoCommit = new AtomicBoolean(true);
        InvocationHandler handler = (proxy, method, args) -> switch (method.getName()) {
            case "getAutoCommit" -> autoCommit.get();
            case "setAutoCommit" -> {
                autoCommit.set((Boolean) args[0]);
                yield null;
            }
            case "prepareStatement" -> {
                String sql = (String) args[0];
                synchronized (executedSql) {
                    executedSql.add(sql);
                }
                int allocatedId = nextId.get();
                InvocationHandler stmtHandler = (stmtProxy, stmtMethod, stmtArgs) -> switch (stmtMethod.getName()) {
                    case "setObject", "setInt", "setLong", "setString", "setNull", "close" -> null;
                    case "executeUpdate" -> {
                        int call = updateCalls.incrementAndGet();
                        if (call == failAtUpdate) {
                            throw new SQLException("simulated consign write failure at step " + call);
                        }
                        if (sql.startsWith("INSERT INTO `shop_ky_gui`")) {
                            nextId.incrementAndGet();
                        }
                        yield failUpdateRow ? 0 : 1;
                    }
                    case "getGeneratedKeys" -> Proxy.newProxyInstance(ResultSet.class.getClassLoader(),
                            new Class<?>[]{ResultSet.class}, (rsProxy, rsMethod, rsArgs) -> switch (rsMethod.getName()) {
                                case "next" -> true;
                                case "getInt" -> allocatedId;
                                case "close" -> null;
                                default -> defaultValue(rsMethod.getReturnType());
                            });
                    case "toString" -> "FakeConsignPreparedStatement";
                    default -> defaultValue(stmtMethod.getReturnType());
                };
                yield Proxy.newProxyInstance(PreparedStatement.class.getClassLoader(),
                        new Class<?>[]{PreparedStatement.class}, stmtHandler);
            }
            case "commit" -> {
                commits.incrementAndGet();
                yield null;
            }
            case "rollback" -> {
                rollbacks.incrementAndGet();
                yield null;
            }
            case "close" -> null;
            case "toString" -> "FakeConsignConnection";
            default -> defaultValue(method.getReturnType());
        };
        return (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class}, handler);
    }

    private static void testMaintenanceCountdown() throws Exception {
        check(!Maintenance.gI().startAfter(0, TimeUnit.SECONDS), "zero duration maintenance rejected");
        check(!Maintenance.gI().startAfter(-30, TimeUnit.SECONDS), "negative duration maintenance rejected");
        check(!Maintenance.gI().startAfter(30, null), "null time unit rejected");
        check(!Maintenance.isRunning, "rejected maintenance keeps Maintenance.isRunning false");
        check(!Maintenance.isScheduled, "rejected maintenance keeps Maintenance.isScheduled false");

        // 2 seconds
        AtomicLong clock2 = new AtomicLong(1_000_000L);
        List<String> msg2 = new ArrayList<>();
        AtomicInteger close2 = new AtomicInteger();
        Maintenance m2 = Maintenance.createForTest(clock2::get, clock2::addAndGet, msg2::add, close2::incrementAndGet);
        check(m2.runCountdownBlocking(2, TimeUnit.SECONDS), "2s countdown completes");
        equal(1, close2.get(), "2s countdown triggers shutdown once");
        equal(2, msg2.size(), "2s countdown emits 2 messages");
        equal("Hệ thống sẽ bảo trì sau 2 giây nữa", msg2.get(0), "2s first notice matches");
        equal("Hệ thống sẽ bảo trì sau 1 giây nữa", msg2.get(1), "2s final notice matches");

        // 30 seconds + verify player continues updating during notice period
        AtomicLong clock30 = new AtomicLong(5_000_000L);
        List<String> msg30 = new ArrayList<>();
        AtomicInteger close30 = new AtomicInteger();
        AtomicBoolean playerUpdatedDuringNotice = new AtomicBoolean(false);
        Player activePlayer = new Player();
        activePlayer.id = 9601;
        activePlayer.name = "NoticeActivePlayer";
        final Maintenance[] holder30 = new Maintenance[1];
        holder30[0] = Maintenance.createForTest(
                clock30::get,
                ms -> {
                    if (!Maintenance.isRunning && holder30[0].isCountingDown() && !holder30[0].isMaintenanceRunning()) {
                        activePlayer.update();
                        playerUpdatedDuringNotice.set(true);
                    }
                    clock30.addAndGet(ms);
                },
                msg30::add,
                close30::incrementAndGet);
        check(holder30[0].runCountdownBlocking(30, TimeUnit.SECONDS), "30s countdown completes");
        equal(1, close30.get(), "30s countdown triggers shutdown once");
        equal(30, msg30.size(), "30s countdown does not hardcode 2s");
        equal("Hệ thống sẽ bảo trì sau 30 giây nữa", msg30.get(0), "30s first notice matches");
        equal("Hệ thống sẽ bảo trì sau 1 giây nữa", msg30.get(29), "30s final notice matches");
        check(playerUpdatedDuringNotice.get(), "players stay active while counting down");
        check(holder30[0].isMaintenanceRunning(), "instance marks running after countdown finishes");

        // 60 seconds
        AtomicLong clock60 = new AtomicLong(10_000_000L);
        List<String> msg60 = new ArrayList<>();
        AtomicInteger close60 = new AtomicInteger();
        Maintenance m60 = Maintenance.createForTest(clock60::get, clock60::addAndGet, msg60::add, close60::incrementAndGet);
        check(m60.runCountdownBlocking(60, TimeUnit.SECONDS), "60s countdown completes");
        equal(1, close60.get(), "60s countdown triggers shutdown once");
        equal(60, msg60.size(), "60s countdown emits 60 notices");
        equal("Hệ thống sẽ bảo trì sau 1 phút nữa hãy thoát game ngay để tránh mất mát vật phẩm.",
                msg60.get(0), "60s first notice matches 1 minute warning");
        equal("Hệ thống sẽ bảo trì sau 59 giây nữa", msg60.get(1), "60s second notice steps to 59s");
        equal("Hệ thống sẽ bảo trì sau 1 giây nữa", msg60.get(59), "60s final notice matches 1s");

        // 120 seconds (2 minutes -> 1 minute -> 59..1)
        AtomicLong clock120 = new AtomicLong(20_000_000L);
        List<String> msg120 = new ArrayList<>();
        AtomicInteger close120 = new AtomicInteger();
        Maintenance m120 = Maintenance.createForTest(clock120::get, clock120::addAndGet, msg120::add, close120::incrementAndGet);
        check(m120.runCountdownBlocking(120, TimeUnit.SECONDS), "120s countdown completes");
        equal(1, close120.get(), "120s countdown triggers shutdown once");
        equal(61, msg120.size(), "120s countdown emits 2m, 1m, and 59..1s notices");
        equal("Hệ thống sẽ bảo trì sau 2 phút nữa", msg120.get(0), "120s first notice announces 2 minutes");
        equal("Hệ thống sẽ bảo trì sau 1 phút nữa hãy thoát game ngay để tránh mất mát vật phẩm.",
                msg120.get(1), "120s transitions cleanly to 1 minute milestone");
        equal("Hệ thống sẽ bảo trì sau 1 giây nữa", msg120.get(60), "120s final notice matches 1s");

        // Deadline calculation recovers after a simulated 95s stall during a 120s countdown
        AtomicLong clockStall = new AtomicLong(30_000_000L);
        List<String> msgStall = new ArrayList<>();
        AtomicInteger closeStall = new AtomicInteger();
        AtomicBoolean stalledOnce = new AtomicBoolean(false);
        Maintenance mStall = Maintenance.createForTest(
                clockStall::get,
                ms -> {
                    if (stalledOnce.compareAndSet(false, true)) {
                        clockStall.addAndGet(95_000L);
                    } else {
                        clockStall.addAndGet(ms);
                    }
                },
                msgStall::add,
                closeStall::incrementAndGet);
        check(mStall.runCountdownBlocking(120, TimeUnit.SECONDS), "stalled countdown finishes cleanly");
        equal(1, closeStall.get(), "stalled countdown triggers shutdown once");
        equal(26, msgStall.size(), "deadline jump skips elapsed 1m..26s milestones cleanly");
        equal("Hệ thống sẽ bảo trì sau 2 phút nữa", msgStall.get(0), "stalled initial notice starts at 2 minutes");
        equal("Hệ thống sẽ bảo trì sau 25 giây nữa", msgStall.get(1), "stalled next notice reflects real remaining 25s");

        // Legacy start(30) delegates in seconds, concurrent duplicate calls and startImmediately shutdown once
        AtomicInteger closeRace = new AtomicInteger();
        CountDownLatch gate = new CountDownLatch(1);
        CountDownLatch enteredWait = new CountDownLatch(1);
        AtomicLong clockRace = new AtomicLong(40_000_000L);
        Maintenance mRace = Maintenance.createForTest(
                clockRace::get,
                ms -> {
                    enteredWait.countDown();
                    Thread.sleep(5_000L);
                    clockRace.addAndGet(ms);
                },
                msg -> {},
                closeRace::incrementAndGet);
        AtomicInteger acceptedCount = new AtomicInteger();
        Thread r1 = new Thread(() -> {
            try {
                gate.await();
                if (mRace.startAfter(30, TimeUnit.SECONDS)) {
                    acceptedCount.incrementAndGet();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        Thread r2 = new Thread(() -> {
            try {
                gate.await();
                if (mRace.startAfter(30, TimeUnit.SECONDS)) {
                    acceptedCount.incrementAndGet();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        r1.start();
        r2.start();
        gate.countDown();
        r1.join();
        r2.join();
        equal(1, acceptedCount.get(), "concurrent startAfter accepts only one schedule");
        check(enteredWait.await(2, TimeUnit.SECONDS), "scheduled worker started countdown");
        mRace.start(60);
        mRace.startNew(120);
        mRace.startImmediately();
        mRace.startImmediately();
        equal(1, closeRace.get(), "startImmediately triggers shutdown once and cancels pending countdown");

        String commandSource = Files.readString(Path.of("src/server/Command.java"));
        String npcFactorySource = Files.readString(Path.of("src/npc/NpcFactory.java"));
        check(commandSource.contains("\"Bảo trì\\n30 giây\""), "admin menu labels maintenance duration clearly");
        check(npcFactorySource.contains("Maintenance.gI().startAfter(30, TimeUnit.SECONDS)"),
                "NpcFactory schedules 30 SECONDS explicitly");
    }

    private static void testAngelEquipmentCrafting() throws Exception {
        installDummyTemplates();
        Manager.ITEM_TEMPLATES.get(1071).gender = 0;
        Manager.ITEM_TEMPLATES.get(1072).gender = 1;
        Manager.ITEM_TEMPLATES.get(1073).gender = 2;
        Manager.ITEM_TEMPLATES.get(1084).gender = 0;
        Manager.ITEM_TEMPLATES.get(1085).gender = 1;
        Manager.ITEM_TEMPLATES.get(1086).gender = 2;

        try {
            Player player = new Player();
            player.id = 9701;
            player.name = "AngelCrafter";
            player.gender = 0;
            player.idMark.setLoadedAllDataPlayer(true);
            giveEmptyBagSlots(player, 6);

            Item formula = services.ItemService.gI().createNewItem((short) 1084, 1); // CT VIP TD
            Item fragment998 = services.ItemService.gI().createNewItem((short) 1070, 998); // Manh gang thieu 1
            Item upgradeStone = services.ItemService.gI().createNewItem((short) 1078, 1); // Da nang cap 5 (+5% -> 95%)
            Item luckStone = services.ItemService.gI().createNewItem((short) 1083, 1); // Da may man 5 (+25% -> 30%)
            player.inventory.itemsBag.set(0, formula);
            player.inventory.itemsBag.set(1, fragment998);
            player.inventory.itemsBag.set(2, upgradeStone);
            player.inventory.itemsBag.set(3, luckStone);
            player.inventory.gold = 50_000_000L;

            Npc whisMock = new Npc(154, 1, 100, 100, ConstNpc.WHIS, 0) {
                @Override
                public void openBaseMenu(Player p) {
                }

                @Override
                public void confirmMenu(Player p, int select) {
                }
            };
            player.idMark.setNpcChose(whisMock);
            player.combineNew.setTypeCombine(CombineService.CHE_TAO_TRANG_BI_THIEN_SU);

            // 1. Preview with 998 fragments -> rejected, keeps gold and items untouched
            CombineService.gI().showInfoCombine(player, new int[]{0, 1, 2, 3});
            equal(ConstNpc.IGNORE_MENU, player.idMark.getIndexMenu(), "998 fragments preview sets IGNORE_MENU");
            equal(50_000_000L, player.inventory.gold, "preview with 998 fragments does not charge gold");
            equal(998, fragment998.quantity, "preview with 998 fragments does not consume fragments");

            // 2. Preview with valid 999 fragments called repeatedly -> ONLY displays menu, never mutates gold/bag
            fragment998.quantity = 999;
            CombineService.gI().showInfoCombine(player, new int[]{0, 1, 2, 3});
            equal(CombineService.CHE_TAO_TRANG_BI_THIEN_SU, player.idMark.getIndexMenu(),
                    "valid preview opens craft confirmation menu");
            CombineService.gI().showInfoCombine(player, new int[]{0, 1, 2, 3});
            equal(50_000_000L, player.inventory.gold, "repeated preview never charges gold");
            equal(1, formula.quantity, "repeated preview preserves formula");
            equal(999, fragment998.quantity, "repeated preview preserves 999 fragments");
            equal(1, upgradeStone.quantity, "repeated preview preserves upgrade stone");
            equal(1, luckStone.quantity, "repeated preview preserves luck stone");

            // Switching / duplicate index rejected safely
            CombineService.gI().showInfoCombine(player, new int[]{0, 0, 1, 2, 99, -1});
            equal(3, player.combineNew.itemsCombine.size(), "duplicate/out-of-bounds indices ignored safely");
            CheTaoTrangBiThienSu.CraftPlan dupPlan = CheTaoTrangBiThienSu.inspectRecipe(player);
            check(!dupPlan.validMaterials(), "incomplete 3-item selection rejected");

            // Restore valid 4-item selection for crafting tests
            CombineService.gI().showInfoCombine(player, new int[]{0, 1, 2, 3});

            // 3. Insufficient gold -> rejected cleanly
            player.inventory.gold = 9_999_999L;
            CombineService.gI().showInfoCombine(player, new int[]{0, 1, 2, 3});
            equal(ConstNpc.IGNORE_MENU, player.idMark.getIndexMenu(), "insufficient gold preview disables confirm menu");
            AtomicBoolean autoCommit = new AtomicBoolean(true);
            AtomicBoolean connClosed = new AtomicBoolean(false);
            AtomicInteger updates = new AtomicInteger();
            AtomicInteger commits = new AtomicInteger();
            AtomicInteger rollbacks = new AtomicInteger();
            CheTaoTrangBiThienSu.ConnectionSupplier okDb = () -> fakeTradeConnection(
                    autoCommit, connClosed, updates, commits, rollbacks, -1);
            equal(CheTaoTrangBiThienSu.CraftResult.REJECTED,
                    CheTaoTrangBiThienSu.craft(player, okDb, (a, b) -> 0),
                    "craft rejected when gold < 10M");
            equal(9_999_999L, player.inventory.gold, "rejected insufficient gold stays untouched");

            // 4. Full bag (0 empty slots) -> rejected cleanly
            player.inventory.gold = 50_000_000L;
            player.inventory.itemsBag.set(4, services.ItemService.gI().createNewItem((short) 19, 1));
            player.inventory.itemsBag.set(5, services.ItemService.gI().createNewItem((short) 19, 1));
            equal(CheTaoTrangBiThienSu.CraftResult.REJECTED,
                    CheTaoTrangBiThienSu.craft(player, okDb, (a, b) -> 0),
                    "craft rejected when bag has 0 empty slots");
            equal(50_000_000L, player.inventory.gold, "full bag rejection leaves gold untouched");
            equal(0, commits.get(), "full bag rejection performs no DB commit");
            player.inventory.itemsBag.set(5, services.ItemService.gI().createItemNull()); // 1 empty slot

            // 5. DB failure -> rolls back cleanly and preserves RAM state
            AtomicInteger failUpdates = new AtomicInteger();
            AtomicInteger failCommits = new AtomicInteger();
            AtomicInteger failRollbacks = new AtomicInteger();
            CheTaoTrangBiThienSu.ConnectionSupplier failingDb = () -> fakeTradeConnection(
                    new AtomicBoolean(true), new AtomicBoolean(), failUpdates, failCommits, failRollbacks, 1);
            equal(CheTaoTrangBiThienSu.CraftResult.DB_ERROR,
                    CheTaoTrangBiThienSu.craft(player, failingDb, (a, b) -> 0),
                    "DB write failure returns DB_ERROR");
            equal(1, failRollbacks.get(), "DB write failure triggers JDBC rollback");
            equal(0, failCommits.get(), "DB write failure never commits");
            equal(50_000_000L, player.inventory.gold, "DB rollback keeps gold untouched");
            equal(999, player.inventory.itemsBag.get(1).quantity, "DB rollback keeps 999 fragments");

            // 6. Combat stat +15% scaling check without scaling option 21 or 30
            Item testGloves = services.ItemService.gI().DoThienSu(1054, 0);
            int baseAttack = testGloves.itemOptions.stream()
                    .filter(op -> op.optionTemplate.id == 0).findFirst().get().param;
            int baseReqPower = testGloves.itemOptions.stream()
                    .filter(op -> op.optionTemplate.id == 21).findFirst().get().param;
            int baseNoTrade = testGloves.itemOptions.stream()
                    .filter(op -> op.optionTemplate.id == 30).findFirst().get().param;
            CheTaoTrangBiThienSu.applyCombatStatBonus(testGloves, 15);
            int scaledAttack = testGloves.itemOptions.stream()
                    .filter(op -> op.optionTemplate.id == 0).findFirst().get().param;
            int afterReqPower = testGloves.itemOptions.stream()
                    .filter(op -> op.optionTemplate.id == 21).findFirst().get().param;
            int afterNoTrade = testGloves.itemOptions.stream()
                    .filter(op -> op.optionTemplate.id == 30).findFirst().get().param;
            equal(baseAttack + baseAttack * 15 / 100, scaledAttack,
                    "glove combat attack (option 0) scales by +15%");
            equal(baseReqPower, afterReqPower, "requirement option 21 must NOT be scaled");
            equal(baseNoTrade, afterNoTrade, "non-tradable flag option 30 must NOT be scaled");

            int[][] angelTypeChecks = {{1048, 47}, {1051, 22}, {1054, 0}, {1057, 23}, {1060, 14}};
            for (int[] pair : angelTypeChecks) {
                Item piece = services.ItemService.gI().DoThienSu(pair[0], 0);
                int beforeStat = piece.itemOptions.stream()
                        .filter(op -> op.optionTemplate.id == pair[1]).findFirst().get().param;
                CheTaoTrangBiThienSu.applyCombatStatBonus(piece, 0);
                int zeroBonusStat = piece.itemOptions.stream()
                        .filter(op -> op.optionTemplate.id == pair[1]).findFirst().get().param;
                equal(beforeStat, zeroBonusStat, "0% bonus preserves stat on item " + pair[0]);
                CheTaoTrangBiThienSu.applyCombatStatBonus(piece, 15);
                int maxBonusStat = piece.itemOptions.stream()
                        .filter(op -> op.optionTemplate.id == pair[1]).findFirst().get().param;
                equal(beforeStat + beforeStat * 15 / 100, maxBonusStat, "15% bonus scales stat on item " + pair[0]);
                equal(30, piece.itemOptions.stream().filter(op -> op.optionTemplate.id == 21).findFirst().get().param,
                        "option 21 stays 30 on item " + pair[0]);
                equal(1, piece.itemOptions.stream().filter(op -> op.optionTemplate.id == 30).findFirst().get().param,
                        "option 30 stays 1 on item " + pair[0]);
            }

            // 7. Successful craft (successRoll = 0 < 95, bonus = 15%, luckRoll = 99 >= 30) + repeat confirm rejected
            commits.set(0);
            updates.set(0);
            int[] seq = {0, 15, 99};
            AtomicInteger seqIdx = new AtomicInteger();
            CheTaoTrangBiThienSu.RandomSource successRng = (min, max) -> {
                int val = seq[Math.min(seqIdx.getAndIncrement(), seq.length - 1)];
                return Math.max(min, Math.min(max, val));
            };
            equal(CheTaoTrangBiThienSu.CraftResult.SUCCESS,
                    CheTaoTrangBiThienSu.craft(player, okDb, successRng),
                    "valid Angel craft succeeds cleanly");
            equal(40_000_000L, player.inventory.gold, "successful craft deducts 10M gold");
            equal(1, commits.get(), "successful craft commits 1 DB transaction");
            check(player.inventory.itemsBag.stream().noneMatch(it -> it != null && it.isNotNullItem() && it.template.id == 1084),
                    "formula consumed from bag");
            check(player.inventory.itemsBag.stream().noneMatch(it -> it != null && it.isNotNullItem() && it.template.id == 1070),
                    "999 fragments consumed from bag");
            check(player.inventory.itemsBag.stream().noneMatch(it -> it != null && it.isNotNullItem() && it.template.id == 1078),
                    "upgrade stone consumed from bag");
            check(player.inventory.itemsBag.stream().noneMatch(it -> it != null && it.isNotNullItem() && it.template.id == 1083),
                    "luck stone consumed from bag");
            check(player.combineNew.itemsCombine.isEmpty(), "itemsCombine cleared after craft");
            Item crafted = player.inventory.itemsBag.stream()
                    .filter(it -> it != null && it.isNotNullItem() && it.template.id == 1054)
                    .findFirst().orElse(null);
            check(crafted != null, "TD Angel gloves (1054) placed into bag");
            equal(30, crafted.itemOptions.stream().filter(o -> o.optionTemplate.id == 21).findFirst().get().param,
                    "crafted item preserves requirement option 21 = 30");

            // Repeat confirmation immediately rejected
            equal(CheTaoTrangBiThienSu.CraftResult.REJECTED,
                    CheTaoTrangBiThienSu.craft(player, okDb, successRng),
                    "duplicate confirmation after craft is rejected");
            equal(40_000_000L, player.inventory.gold, "duplicate confirmation leaves gold untouched");

            // 8. Craft failure consumes fee + materials cleanly without adding Angel item
            player.inventory.itemsBag.set(0, services.ItemService.gI().createNewItem((short) 1071, 1)); // CT thuong TD
            player.inventory.itemsBag.set(1, services.ItemService.gI().createNewItem((short) 1066, 1000)); // 1000 Manh ao
            player.inventory.itemsBag.set(2, services.ItemService.gI().createNewItem((short) 1074, 1)); // Da NC 1 (91%)
            player.inventory.itemsBag.set(3, services.ItemService.gI().createNewItem((short) 1079, 1)); // Da MM 1
            CombineService.gI().showInfoCombine(player, new int[]{0, 1, 2, 3});
            commits.set(0);
            equal(CheTaoTrangBiThienSu.CraftResult.FAILURE_CONSUMED,
                    CheTaoTrangBiThienSu.craft(player, okDb, (min, max) -> 95), // 95 >= 91 -> fail
                    "failed Angel craft roll returns FAILURE_CONSUMED");
            equal(30_000_000L, player.inventory.gold, "failed craft charges 10M gold fee");
            int remainingFragments = player.inventory.itemsBag.stream()
                    .filter(it -> it != null && it.isNotNullItem() && it.template.id == 1066)
                    .mapToInt(it -> it.quantity)
                    .sum();
            equal(1, remainingFragments, "failed craft deducts exactly 999 of 1000 fragments");
            equal(1, commits.get(), "failed craft persists fee and material consumption");
            check(player.inventory.itemsBag.stream().noneMatch(it -> it != null && it.isNotNullItem() && it.template.id == 1048),
                    "failed craft creates no Angel armor (1048)");
        } finally {
            Manager.NPCS.clear();
            Manager.ITEM_TEMPLATES.clear();
            Manager.ITEM_OPTION_TEMPLATES.clear();
        }
    }

    private static byte[] createSolidPng(int width, int height, int argb) throws IOException {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                img.setRGB(x, y, argb);
            }
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        check(ImageIO.write(img, "png", out), "synthetic PNG encoded");
        return out.toByteArray();
    }

    private static void testIconProviderAndMapAssets() throws IOException {
        equal((byte) 15, DataGame.vsData,
                "proportional NRO-scale disciple sprites and offsets bump client data version to force cache refresh");
        Path tempRoot = Files.createTempDirectory("nro-icon-provider-");
        try {
            Path x2Dir = Files.createDirectories(tempRoot.resolve("x2"));
            Path x4Dir = Files.createDirectories(tempRoot.resolve("x4"));

            byte[] ref60x36 = createSolidPng(60, 36, 0xFF33AA55);
            Files.write(x4Dir.resolve("10.png"), ref60x36);

            byte[] ref1x1 = createSolidPng(1, 1, 0xFFFF0000);
            Files.write(x4Dir.resolve("11.png"), ref1x1);

            byte[] exactX2 = new byte[]{9, 8, 7, 6};
            Files.write(x2Dir.resolve("12.png"), exactX2);
            Files.write(x4Dir.resolve("12.png"), ref60x36);

            Files.write(x4Dir.resolve("13.png"), new byte[]{1, 2, 3, 4}); // corrupt PNG
            Files.write(x4Dir.resolve("20.png"), ref60x36);

            IconProvider provider = new IconProvider(tempRoot, 2);

            // 1. x4 returns original bytes unmodified
            check(Arrays.equals(ref60x36, provider.loadIcon(4, 10)), "x4 icon returns exact reference bytes");

            // 2. Existing x2 takes priority over x4 fallback
            check(Arrays.equals(exactX2, provider.loadIcon(2, 12)), "existing x2 asset takes precedence");

            // 3. Fallback scaling 1:2:3:4 from x4
            byte[] scaled1 = provider.loadIcon(1, 10);
            BufferedImage img1 = scaled1 == null ? null : ImageIO.read(new ByteArrayInputStream(scaled1));
            check(img1 != null, "x1 fallback PNG decodes");
            equal(15, img1.getWidth(), "x1 width scaled 1/4 of 60");
            equal(9, img1.getHeight(), "x1 height scaled 1/4 of 36");

            byte[] scaled2 = provider.loadIcon(2, 10);
            BufferedImage img2 = scaled2 == null ? null : ImageIO.read(new ByteArrayInputStream(scaled2));
            check(img2 != null, "x2 fallback PNG decodes");
            equal(30, img2.getWidth(), "x2 width scaled 2/4 of 60");
            equal(18, img2.getHeight(), "x2 height scaled 2/4 of 36");

            byte[] scaled3 = provider.loadIcon(3, 10);
            BufferedImage img3 = scaled3 == null ? null : ImageIO.read(new ByteArrayInputStream(scaled3));
            check(img3 != null, "x3 fallback PNG decodes");
            equal(45, img3.getWidth(), "x3 width scaled 3/4 of 60");
            equal(27, img3.getHeight(), "x3 height scaled 3/4 of 36");

            // Cache size strictly capped at 2 (requests for 10@x1, 10@x2, 10@x3 keep newest 2)
            equal(2, provider.cachedCount(), "scaled cache bounded to maxCacheEntries");
            check(Arrays.equals(scaled2, provider.loadIcon(2, 10)), "cached x2 bytes remain consistent");

            // 4. Tiny 1x1 clamps cleanly to >= 1x1 at x1
            BufferedImage tiny = ImageIO.read(new ByteArrayInputStream(provider.loadIcon(1, 11)));
            equal(1, tiny.getWidth(), "tiny width clamps to minimum 1px");
            equal(1, tiny.getHeight(), "tiny height clamps to minimum 1px");

            // 5. Invalid zoom, negative ID, missing icon, corrupt PNG, missing root safely return null
            equal(null, provider.loadIcon(0, 10), "zoom 0 rejected cleanly");
            equal(null, provider.loadIcon(5, 10), "zoom 5 rejected cleanly");
            equal(null, provider.loadIcon(2, -1), "negative icon ID rejected cleanly");
            equal(null, provider.loadIcon(2, 999999), "missing icon returns null");
            equal(null, provider.loadIcon(2, 13), "corrupt x4 PNG returns null safely");
            equal(null, new IconProvider(tempRoot.resolve("nonexistent")).loadIcon(2, 10), "missing root returns null");

            // 6. Real repo assets: IconProvider.DEFAULT + DataGame.sendIcon + map binary integrity
            byte[] realAvatarX2 = IconProvider.DEFAULT.loadIcon(2, 6); // 60x36 in data/icon/x4
            BufferedImage avatarImg = realAvatarX2 == null ? null : ImageIO.read(new ByteArrayInputStream(realAvatarX2));
            check(avatarImg != null && avatarImg.getWidth() == 30 && avatarImg.getHeight() == 18,
                    "real icon 6 (60x36) scales cleanly to 30x18 for zoomLevel=2");

            byte[] realPartX2 = IconProvider.DEFAULT.loadIcon(2, 545); // 224x304 in data/icon/x4
            BufferedImage partImg = realPartX2 == null ? null : ImageIO.read(new ByteArrayInputStream(realPartX2));
            check(partImg != null && partImg.getWidth() == 112 && partImg.getHeight() == 152,
                    "real icon 545 (224x304) scales cleanly to 112x152 for zoomLevel=2");

            int[][] lanSamParts = new int[31][3];
            int partIndex = 0;
            for (int i = 0; i < 2; i++) {
                lanSamParts[partIndex++] = new int[]{16093 + i, 96, 112};
            }
            for (int i = 0; i < 16; i++) {
                lanSamParts[partIndex++] = new int[]{16095 + i, 104, 88};
            }
            for (int i = 0; i < 13; i++) {
                lanSamParts[partIndex++] = new int[]{16111 + i, 120, 72};
            }

            Set<Integer> headFrameHashes = new java.util.HashSet<>();
            Set<Integer> bodyFrameHashes = new java.util.HashSet<>();
            Set<Integer> legFrameHashes = new java.util.HashSet<>();
            for (int[] part : lanSamParts) {
                byte[] frameBytes = IconProvider.DEFAULT.loadIcon(4, part[0]);
                check(frameBytes != null, "Lân Sấm part icon " + part[0] + " exists at x4");
                BufferedImage reference = ImageIO.read(new ByteArrayInputStream(frameBytes));
                check(reference != null && reference.getColorModel().hasAlpha(),
                        "Lân Sấm part icon " + part[0] + " is a transparent PNG");
                equal(part[1], reference.getWidth(), "Lân Sấm part icon " + part[0] + " x4 width");
                equal(part[2], reference.getHeight(), "Lân Sấm part icon " + part[0] + " x4 height");

                int frameHash = Arrays.hashCode(reference.getRGB(
                        0, 0, reference.getWidth(), reference.getHeight(), null, 0, reference.getWidth()));
                if (part[0] <= 16094) {
                    headFrameHashes.add(frameHash);
                } else if (part[0] <= 16110) {
                    bodyFrameHashes.add(frameHash);
                } else {
                    legFrameHashes.add(frameHash);
                }

                for (int zoom = 1; zoom <= 3; zoom++) {
                    byte[] scaledBytes = IconProvider.DEFAULT.loadIcon(zoom, part[0]);
                    check(scaledBytes != null, "Lân Sấm part icon " + part[0] + " scales to zoom " + zoom);
                    BufferedImage scaled = ImageIO.read(new ByteArrayInputStream(scaledBytes));
                    check(scaled != null, "Lân Sấm part icon " + part[0] + " zoom " + zoom + " decodes");
                    equal(Math.max(1, Math.round(part[1] * zoom / 4f)), scaled.getWidth(),
                            "Lân Sấm part icon " + part[0] + " zoom " + zoom + " width");
                    equal(Math.max(1, Math.round(part[2] * zoom / 4f)), scaled.getHeight(),
                            "Lân Sấm part icon " + part[0] + " zoom " + zoom + " height");
                }
            }
            equal(2, headFrameHashes.size(), "both Lân Sấm head animation frames have distinct art");
            equal(16, bodyFrameHashes.size(), "all 16 Lân Sấm body animation frames have distinct art");
            equal(13, legFrameHashes.size(), "all 13 Lân Sấm leg animation frames have distinct art");

            DisciplePoseTest.verify();

            DataGame.sendIcon(null, 6);
            try (ServerSocket listener = new ServerSocket(0);
                 Socket client = new Socket("127.0.0.1", listener.getLocalPort());
                 Socket accepted = listener.accept()) {
                AtomicReference<Message> captured = new AtomicReference<>();
                MySession session = new MySession(client) {
                    @Override
                    public void sendMessage(Message msg) {
                        captured.set(new Message(msg.command, msg.getData()));
                    }
                };
                session.zoomLevel = 2;
                DataGame.sendVersionGame(session);
                Message versionMessage = captured.get();
                check(versionMessage != null, "DataGame sends the current data version to the client");
                try (DataInputStream dis = versionMessage.reader()) {
                    equal((byte) 4, dis.readByte(), "client version packet carries the version subcommand");
                    equal((byte) 15, dis.readByte(), "client version packet advertises data version 15");
                }

                captured.set(null);
                DataGame.sendIcon(session, 6);
                Message sent = captured.get();
                check(sent != null, "DataGame.sendIcon sends packet at zoomLevel=2");
                equal((byte) -67, sent.command, "DataGame.sendIcon uses command -67");
                try (DataInputStream dis = sent.reader()) {
                    equal(6, dis.readInt(), "packet carries requested icon id 6");
                    int pngLen = dis.readInt();
                    check(pngLen > 8, "packet carries non-empty PNG payload");
                    byte[] payload = new byte[pngLen];
                    dis.readFully(payload);
                    BufferedImage sentImg = ImageIO.read(new ByteArrayInputStream(payload));
                    check(sentImg != null && sentImg.getWidth() == 30 && sentImg.getHeight() == 18,
                            "packet payload decodes as 30x18 PNG");
                }

                captured.set(null);
                DataGame.sendIcon(session, 16093);
                Message lanSamSent = captured.get();
                check(lanSamSent != null, "DataGame.sendIcon sends the Lân Sấm head part");
                try (DataInputStream dis = lanSamSent.reader()) {
                    equal(16093, dis.readInt(), "Lân Sấm packet carries the new head icon ID");
                    int pngLen = dis.readInt();
                    byte[] payload = new byte[pngLen];
                    dis.readFully(payload);
                    BufferedImage sentImg = ImageIO.read(new ByteArrayInputStream(payload));
                    check(sentImg != null && sentImg.getWidth() == 48 && sentImg.getHeight() == 56,
                            "Lân Sấm head packet contains the scaled 48x56 PNG");
                }

                captured.set(null);
                DataGame.sendIcon(session, 16099);
                try (DataInputStream dis = captured.get().reader()) {
                    equal(16099, dis.readInt(), "Lân Sấm packet carries the standing body icon ID");
                    int pngLen = dis.readInt();
                    byte[] payload = new byte[pngLen];
                    dis.readFully(payload);
                    BufferedImage sentImg = ImageIO.read(new ByteArrayInputStream(payload));
                    check(sentImg != null && sentImg.getWidth() == 52 && sentImg.getHeight() == 44,
                            "Lân Sấm body packet contains the compact 52x44 PNG");
                }

                captured.set(null);
                DataGame.sendIcon(session, 16111);
                try (DataInputStream dis = captured.get().reader()) {
                    equal(16111, dis.readInt(), "Lân Sấm packet carries the new leg icon ID");
                    int pngLen = dis.readInt();
                    byte[] payload = new byte[pngLen];
                    dis.readFully(payload);
                    BufferedImage sentImg = ImageIO.read(new ByteArrayInputStream(payload));
                    check(sentImg != null && sentImg.getWidth() == 60 && sentImg.getHeight() == 36,
                            "Lân Sấm leg packet contains the compact 60x36 PNG");
                }

                captured.set(null);
                DataGame.sendIcon(session, 999999);
                equal(null, captured.get(), "missing icon sends no -67 packet instead of corrupt length");
            }

            // Spot-check real map effect & background binary files (maps 0..5)
            for (int mapId = 0; mapId <= 5; mapId++) {
                byte[] eff = Files.readAllBytes(Path.of("data", "map", "eff_map", String.valueOf(mapId)));
                check(eff.length >= 2, "eff_map/" + mapId + " non-empty binary");
                byte[] bg = Files.readAllBytes(Path.of("data", "map", "item_bg_map_data", String.valueOf(mapId)));
                check(bg.length >= 2 && (bg.length - 2) % 6 == 0, "item_bg_map_data/" + mapId + " matches 2 + 6*n format");
            }
        } finally {
            try (var walk = Files.walk(tempRoot)) {
                walk.sorted(Comparator.reverseOrder()).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException ignored) {
                    }
                });
            }
        }
    }

    private static void ensureDummySkillClasses() {
        if (Manager.NCLASS.size() >= 3) {
            return;
        }
        Manager.NCLASS.clear();
        int[] baseSkillIds = {0, 1, 2, 4, 6, 13, 19};
        for (int c = 0; c < 3; c++) {
            NClass nClass = new NClass();
            nClass.classId = c;
            nClass.name = "Class" + c;
            for (int skillId : baseSkillIds) {
                SkillTemplate st = new SkillTemplate();
                st.id = (byte) skillId;
                st.classId = c;
                st.name = "Skill" + skillId;
                st.type = (skillId == Skill.DRAGON || skillId == Skill.KAMEJOKO) ? 1 : 3;
                st.manaUseType = 0;
                Skill s = new Skill();
                s.template = st;
                s.skillId = (short) skillId;
                s.point = 1;
                s.manaUse = 1;
                s.coolDown = 1000;
                st.skillss.add(s);
                nClass.skillTemplatess.add(st);
            }
            Manager.NCLASS.add(nClass);
        }
    }

    private static void testAdminPetSelectionMenu() throws IOException {
        ensureDummySkillClasses();
        Manager.NPCS.clear();
        NpcFactory.createNpcConMeo();
        Npc conMeo = NpcManager.getNpc(ConstNpc.CON_MEO);
        check(conMeo != null, "CON_MEO created for admin pet test");

        try (ServerSocket listener = new ServerSocket(0);
             Socket client = new Socket("127.0.0.1", listener.getLocalPort());
             Socket accepted = listener.accept()) {
            List<Message> outbound = new ArrayList<>();
            MySession session = new MySession(client) {
                @Override
                public void sendMessage(Message msg) {
                    outbound.add(new Message(msg.command, msg.getData()));
                }
            };
            session.isAdmin = false;

            Player player = new Player();
            player.id = 9801;
            player.isPlayer = true;
            player.name = "AdminPetTester";
            player.gender = ConstPlayer.TRAI_DAT;
            player.setSession(session);

            // 1. Non-admin cannot open pet menu or confirm pet grant
            player.idMark.setIndexMenu(ConstNpc.MENU_ADMIN);
            conMeo.confirmMenu(player, 1);
            equal(ConstNpc.MENU_ADMIN, player.idMark.getIndexMenu(), "non-admin cannot switch to MENU_ADMIN_PET");
            check(player.pet == null, "non-admin gets no pet from MENU_ADMIN");

            player.idMark.setIndexMenu(ConstNpc.MENU_ADMIN_PET);
            conMeo.confirmMenu(player, 3);
            check(player.pet == null, "non-admin denied in MENU_ADMIN_PET");
            player.idMark.setIndexMenu(ConstNpc.MENU_ADMIN_PET);
            conMeo.confirmMenu(player, 5);
            check(player.pet == null, "non-admin cannot receive VIP pet from MENU_ADMIN_PET");
            player.idMark.setIndexMenu(ConstNpc.MENU_ADMIN_PET_MORE);
            conMeo.confirmMenu(player, 1);
            check(player.pet == null, "non-admin cannot receive VIP pet from MENU_ADMIN_PET_MORE");

            // 2. Admin's first page is kept to six choices and links to the VIP page.
            session.isAdmin = true;
            outbound.clear();
            player.idMark.setIndexMenu(ConstNpc.MENU_ADMIN);
            conMeo.confirmMenu(player, 1);
            equal(ConstNpc.MENU_ADMIN_PET, player.idMark.getIndexMenu(), "admin opens MENU_ADMIN_PET");
            check(player.pet == null, "opening MENU_ADMIN_PET does not mutate pet");
            Message menuMsg = outbound.stream().filter(m -> m.command == 32).findFirst().orElse(null);
            check(menuMsg != null, "MENU_ADMIN_PET menu packet sent");
            try (DataInputStream dis = menuMsg.reader()) {
                equal((short) ConstNpc.CON_MEO, dis.readShort(), "menu owned by CON_MEO");
                String say = dis.readUTF();
                check(say.contains("Chọn loại đệ tử"), "menu prompt instructs admin to choose pet type");
                equal((byte) 6, dis.readByte(), "first admin pet page has at most 6 options");
                equal("Đệ tử\nthường", dis.readUTF(), "option 0 is normal pet");
                equal("Đệ tử\nMabư", dis.readUTF(), "option 1 is Mabu pet");
                equal("Đệ tử\nBeerus", dis.readUTF(), "option 2 is Beerus pet");
                equal("Đệ tử\nBlack Goku", dis.readUTF(), "option 3 is Black Goku pet");
                equal("Xem thêm\nđệ tử", dis.readUTF(), "option 4 opens advanced pet page");
                equal("Đóng", dis.readUTF(), "option 5 closes menu");
            }

            player.idMark.setIndexMenu(ConstNpc.MENU_ADMIN_PET);
            conMeo.confirmMenu(player, 4);
            equal(ConstNpc.MENU_ADMIN_PET_MORE, player.idMark.getIndexMenu(),
                    "admin opens MENU_ADMIN_PET_MORE");
            Message moreMenuMsg = outbound.stream().filter(m -> m.command == 32).reduce((first, second) -> second).orElse(null);
            check(moreMenuMsg != null, "advanced admin pet menu packet sent");
            try (DataInputStream dis = moreMenuMsg.reader()) {
                equal((short) ConstNpc.CON_MEO, dis.readShort(), "advanced menu owned by CON_MEO");
                check(dis.readUTF().contains("Các đệ tử cấp cao"), "advanced menu title is present");
                equal((byte) 4, dis.readByte(), "advanced admin pet page has at most 6 options");
                equal("Black Goku\nRose", dis.readUTF(), "advanced option 0 is Black Goku Rose");
                equal("Vô Cực\nHắc Thần", dis.readUTF(), "advanced option 1 is VIP pet");
                equal("Quay lại", dis.readUTF(), "advanced option 2 returns to first page");
                equal("Đóng", dis.readUTF(), "advanced option 3 closes menu");
            }

            // 3. Admin selects each pet type, replacing fused previous pet safely and spawning immediately in zone.
            map.Map testMap = new map.Map(0, "LangAru", (byte) 0, (byte) 1, (byte) 1, (byte) 0, (byte) 0,
                    new int[1][1], new int[0], 1, 15, new ArrayList<>());
            Zone testZone = testMap.zones.get(0);
            Manager.MAPS.add(testMap);
            player.zone = testZone;
            player.location.x = 300;
            player.location.y = 432;
            testZone.addPlayer(player);

            byte[] expectedTypes = {0, 1, 2, 3, 4, Pet.TYPE_VIP};
            short[] expectedHeads = {285, 297, 508, 1627, 1624, Pet.VIP_HEAD_PART};
            Pet previous = null;
            for (int select = 0; select < expectedTypes.length; select++) {
                if (previous != null) {
                    player.fusion.typeFusion = ConstPlayer.HOP_THE_PORATA;
                }
                outbound.clear();
                if (select <= 3) {
                    player.idMark.setIndexMenu(ConstNpc.MENU_ADMIN_PET);
                    conMeo.confirmMenu(player, select);
                } else {
                    player.idMark.setIndexMenu(ConstNpc.MENU_ADMIN_PET);
                    conMeo.confirmMenu(player, 4);
                    equal(ConstNpc.MENU_ADMIN_PET_MORE, player.idMark.getIndexMenu(),
                            "advanced page opened before granting pet type " + expectedTypes[select]);
                    player.idMark.setIndexMenu(ConstNpc.MENU_ADMIN_PET_MORE);
                    conMeo.confirmMenu(player, select - 4);
                }
                Pet current = player.pet;
                check(current != null, "pet created for admin option " + select);
                equal(expectedTypes[select], current.typePet, "pet type matches selection " + select);
                equal(-player.id, current.id, "pet id matches -masterId");
                check(!current.isDie() && current.nPoint.hp > 0 && current.nPoint.hpMax > 0,
                        "new pet immediately alive with positive hp/hpMax for selection " + select);
                check(current.zone == testZone && testZone.getHumanoids().contains(current),
                        "new pet synchronously joined master zone on selection " + select);
                check(outbound.stream().anyMatch(m -> m.command == -5),
                        "zone spawn packet -5 sent immediately on selection " + select);
                equal(expectedHeads[select], current.getHead(), "pet head matches typePet " + expectedTypes[select]);
                check(current.getBody() > 0 && current.getLeg() > 0, "pet body and leg valid for type " + expectedTypes[select]);
                if (current.typePet == Pet.TYPE_VIP) {
                    equal("$" + Pet.VIP_NAME, current.name, "admin menu creates named VIP pet");
                    equal(Pet.VIP_BODY_PART, current.getBody(), "admin VIP pet uses custom body part");
                    equal(Pet.VIP_LEG_PART, current.getLeg(), "admin VIP pet uses custom leg part");
                    byte[] vipSkillIds = {Skill.DRAGON, Skill.KAMEJOKO, Skill.THAI_DUONG_HA_SAN,
                        Skill.BIEN_KHI, Skill.KHIEN_NANG_LUONG};
                    for (int i = 0; i < vipSkillIds.length; i++) {
                        equal(vipSkillIds[i], current.playerSkill.skills.get(i).template.id,
                                "admin VIP skill slot " + (i + 1) + " is fixed");
                    }
                    check(current.nPoint.tlHp.contains(100) && current.nPoint.tlMp.contains(100)
                                    && current.nPoint.tlDame.contains(100),
                            "admin VIP pet receives +100% HP, KI, and damage");
                    equal((short) 60, current.nPoint.tlGiap, "admin VIP pet receives +60% armor");
                    equal(60, current.nPoint.critAdd, "admin VIP pet receives +60 critical chance");
                    equal((byte) 10, current.nPoint.speed, "admin VIP pet receives +25% speed");
                    equal((short) 30, current.nPoint.getTileHutHp(false), "admin VIP pet receives 30% HP steal");
                    equal((short) 20, current.nPoint.getTiLeHutMp(), "admin VIP pet receives 20% KI steal");
                }
                if (previous != null) {
                    check(previous.master == null && previous.beforeDispose && previous.nPoint == null,
                            "previous pet disposed cleanly");
                    equal(ConstPlayer.NON_FUSION, player.fusion.typeFusion, "fusion state reset on pet replacement");
                }
                previous = current;
            }

            // 4. Back, Close, and out-of-range indices preserve the current pet.
            Pet keepPet = player.pet;
            player.idMark.setIndexMenu(ConstNpc.MENU_ADMIN_PET);
            conMeo.confirmMenu(player, 4);
            player.idMark.setIndexMenu(ConstNpc.MENU_ADMIN_PET_MORE);
            conMeo.confirmMenu(player, 2);
            equal(ConstNpc.MENU_ADMIN_PET, player.idMark.getIndexMenu(), "advanced page returns to first page");
            check(player.pet == keepPet && !keepPet.beforeDispose && keepPet.nPoint != null,
                    "Back leaves current pet untouched");

            player.idMark.setIndexMenu(ConstNpc.MENU_ADMIN_PET);
            conMeo.confirmMenu(player, 5);
            check(player.pet == keepPet && !keepPet.beforeDispose && keepPet.nPoint != null,
                    "Close option leaves current pet untouched");

            player.idMark.setIndexMenu(ConstNpc.MENU_ADMIN_PET);
            conMeo.confirmMenu(player, 4);
            player.idMark.setIndexMenu(ConstNpc.MENU_ADMIN_PET_MORE);
            conMeo.confirmMenu(player, 3);
            check(player.pet == keepPet && !keepPet.beforeDispose && keepPet.nPoint != null,
                    "advanced Close option leaves current pet untouched");

            player.idMark.setIndexMenu(ConstNpc.MENU_ADMIN_PET);
            conMeo.confirmMenu(player, -1);
            conMeo.confirmMenu(player, 9);
            check(player.pet == keepPet && !keepPet.beforeDispose && keepPet.nPoint != null,
                    "invalid option leaves current pet untouched");
        } finally {
            Manager.MAPS.clear();
            Manager.NPCS.clear();
        }
    }

    private static void testAdminTargetPetAndEggHatching() throws IOException {
        ensureDummySkillClasses();
        installDummyTemplates();
        while (Manager.ITEM_TEMPLATES.size() <= 1800) {
            ItemTemplate template = new ItemTemplate();
            template.id = (short) Manager.ITEM_TEMPLATES.size();
            template.name = "Item " + template.id;
            template.description = "";
            template.type = 27;
            Manager.ITEM_TEMPLATES.add(template);
        }
        Manager.ITEM_TEMPLATES.get(568).name = "Quả Trứng";
        Manager.ITEM_TEMPLATES.get(568).type = 27;
        Manager.ITEM_TEMPLATES.get(568).isUpToUp = true;
        Manager.ITEM_TEMPLATES.get(1774).name = "Đệ Black Goku";
        Manager.ITEM_TEMPLATES.get(1774).type = 29;
        Manager.ITEM_TEMPLATES.get(1774).isUpToUp = true;

        Manager.NPCS.clear();
        NpcFactory.createNpcConMeo();
        Npc conMeo = NpcManager.getNpc(ConstNpc.CON_MEO);
        check(conMeo != null, "CON_MEO available for target pet test");

        Player target = new Player();
        target.id = 99402;
        target.isPlayer = true;
        target.name = "TargetUserA";
        target.gender = ConstPlayer.XAYDA;

        try (ServerSocket listener = new ServerSocket(0);
             Socket adminSock = new Socket("127.0.0.1", listener.getLocalPort());
             Socket adminAccepted = listener.accept();
             Socket targetSock = new Socket("127.0.0.1", listener.getLocalPort());
             Socket targetAccepted = listener.accept()) {

            List<Message> adminOutbound = new ArrayList<>();
            MySession adminSession = new MySession(adminSock) {
                @Override
                public void sendMessage(Message msg) {
                    adminOutbound.add(new Message(msg.command, msg.getData()));
                }
            };
            adminSession.userId = 99401;
            adminSession.isAdmin = false;

            MySession targetSession = new MySession(targetSock) {
                @Override
                public void sendMessage(Message msg) {
                    // ignore client notifications in unit harness
                }
            };
            targetSession.userId = 99402;
            target.setSession(targetSession);
            Client.gI().put(target);

            Player admin = new Player();
            admin.id = 99401;
            admin.isPlayer = true;
            admin.name = "AdminTargetTester";
            admin.gender = ConstPlayer.TRAI_DAT;
            admin.setSession(adminSession);

            // 1. Non-admin cannot open BUFF_PET or grant target pet/egg
            SubMenuService.gI().controller(admin, (int) target.id, SubMenuService.BUFF_PET);
            equal(ConstNpc.IGNORE_MENU == admin.idMark.getIndexMenu() ? ConstNpc.IGNORE_MENU : 0,
                    admin.idMark.getIndexMenu(), "non-admin denied in SubMenuService.BUFF_PET");
            check(target.pet == null, "non-admin cannot grant pet via SubMenuService");

            NpcFactory.PLAYERID_OBJECT.put(admin.id, target);
            admin.idMark.setIndexMenu(ConstNpc.MENU_ADMIN_TARGET_PET);
            conMeo.confirmMenu(admin, 3);
            check(target.pet == null, "non-admin denied in MENU_ADMIN_TARGET_PET");
            NpcFactory.PLAYERID_OBJECT.put(admin.id, target);
            admin.idMark.setIndexMenu(ConstNpc.MENU_ADMIN_TARGET_PET);
            conMeo.confirmMenu(admin, 5);
            check(target.pet == null, "non-admin cannot grant VIP pet to target");
            NpcFactory.PLAYERID_OBJECT.put(admin.id, target);
            admin.idMark.setIndexMenu(ConstNpc.MENU_ADMIN_TARGET_PET_MORE);
            conMeo.confirmMenu(admin, 1);
            check(target.pet == null, "non-admin cannot grant VIP pet from target advanced page");

            // 2. Valid admin searches user via Input.FIND_PLAYER and clicks "Cấp đệ tử" (select=5)
            adminSession.isAdmin = true;
            adminOutbound.clear();
            admin.idMark.setTypeInput(Input.FIND_PLAYER);
            Input.gI().doInput(admin, new Message((byte) -125, buildBytes(dos -> {
                dos.writeByte(1);
                dos.writeUTF(target.name);
            })));
            equal(ConstNpc.MENU_FIND_PLAYER, admin.idMark.getIndexMenu(), "FIND_PLAYER opens MENU_FIND_PLAYER");
            Message findMenuMsg = adminOutbound.stream().filter(m -> m.command == 32).findFirst().orElse(null);
            check(findMenuMsg != null, "FIND_PLAYER sends menu message");
            try (DataInputStream dis = findMenuMsg.reader()) {
                dis.readShort();
                dis.readUTF();
                equal((byte) 6, dis.readByte(), "MENU_FIND_PLAYER includes 6 options with Cấp đệ tử");
                for (int i = 0; i < 5; i++) {
                    dis.readUTF();
                }
                equal("Cấp đệ tử", dis.readUTF(), "option 5 in MENU_FIND_PLAYER is Cấp đệ tử");
            }

            adminOutbound.clear();
            conMeo.confirmMenu(admin, 5);
            equal(ConstNpc.MENU_ADMIN_TARGET_PET, admin.idMark.getIndexMenu(),
                    "MENU_FIND_PLAYER select 5 opens MENU_ADMIN_TARGET_PET");
            Message targetMenuMsg = adminOutbound.stream().filter(m -> m.command == 32).findFirst().orElse(null);
            check(targetMenuMsg != null, "MENU_ADMIN_TARGET_PET message sent");
            try (DataInputStream dis = targetMenuMsg.reader()) {
                dis.readShort();
                check(dis.readUTF().contains(target.name), "target menu shows target player name");
                equal((byte) 6, dis.readByte(), "first target pet page has at most 6 options");
                for (int i = 0; i < 4; i++) {
                    dis.readUTF();
                }
                equal("Xem thêm\nđệ tử", dis.readUTF(), "option 4 opens advanced target page");
                equal("Đóng", dis.readUTF(), "option 5 closes target menu");
            }

            // 3. Direct SubMenuService.BUFF_PET entry opens same MENU_ADMIN_TARGET_PET
            admin.idMark.setIndexMenu(ConstNpc.IGNORE_MENU);
            SubMenuService.gI().controller(admin, (int) target.id, SubMenuService.BUFF_PET);
            equal(ConstNpc.MENU_ADMIN_TARGET_PET, admin.idMark.getIndexMenu(),
                    "SubMenuService.BUFF_PET opens MENU_ADMIN_TARGET_PET");

            // Advanced target page contains Rose, VIP, Egg, Back, and Close.
            adminOutbound.clear();
            conMeo.confirmMenu(admin, 4);
            equal(ConstNpc.MENU_ADMIN_TARGET_PET_MORE, admin.idMark.getIndexMenu(),
                    "target menu opens MENU_ADMIN_TARGET_PET_MORE");
            Message targetMoreMenuMsg = adminOutbound.stream().filter(m -> m.command == 32).findFirst().orElse(null);
            check(targetMoreMenuMsg != null, "advanced target menu packet sent");
            try (DataInputStream dis = targetMoreMenuMsg.reader()) {
                dis.readShort();
                check(dis.readUTF().contains(target.name), "advanced target menu retains target name");
                equal((byte) 5, dis.readByte(), "advanced target page has at most 6 options");
                equal("Black Goku\nRose", dis.readUTF(), "advanced target option 0 is Rose");
                equal("Vô Cực\nHắc Thần", dis.readUTF(), "advanced target option 1 is VIP");
                equal("Phát Trứng\nMabư", dis.readUTF(), "advanced target option 2 is Mabu Egg");
                equal("Quay lại", dis.readUTF(), "advanced target option 3 returns to first page");
                equal("Đóng", dis.readUTF(), "advanced target option 4 closes menu");
            }

            // Grant VIP pet (advanced-page select=1) to target.
            conMeo.confirmMenu(admin, 1);
            check(target.pet != null && target.pet.typePet == Pet.TYPE_VIP,
                    "admin grants VIP pet to target from the advanced page");
            equal("$" + Pet.VIP_NAME, target.pet.name, "target receives VIP display name");
            equal(Pet.VIP_HEAD_PART, target.pet.getHead(), "target VIP pet uses custom head part");
            equal(Pet.VIP_BODY_PART, target.pet.getBody(), "target VIP pet uses custom body part");
            equal(Pet.VIP_LEG_PART, target.pet.getLeg(), "target VIP pet uses custom leg part");
            check(target.pet.nPoint.tlHp.contains(100) && target.pet.nPoint.tlMp.contains(100)
                            && target.pet.nPoint.tlDame.contains(100),
                    "target VIP pet receives +100% HP, KI, and damage");
            equal((short) 60, target.pet.nPoint.tlGiap, "target VIP pet receives +60% armor");
            equal(60, target.pet.nPoint.critAdd, "target VIP pet receives +60 critical chance");
            equal((short) 30, target.pet.nPoint.getTileHutHp(false), "target VIP pet receives 30% HP steal");
            equal((short) 20, target.pet.nPoint.getTiLeHutMp(), "target VIP pet receives 20% KI steal");
            byte[] targetVipSkills = {Skill.DRAGON, Skill.KAMEJOKO, Skill.THAI_DUONG_HA_SAN,
                Skill.BIEN_KHI, Skill.KHIEN_NANG_LUONG};
            for (int i = 0; i < targetVipSkills.length; i++) {
                equal(targetVipSkills[i], target.pet.playerSkill.skills.get(i).template.id,
                        "target VIP skill slot " + (i + 1) + " is fixed");
            }

            NpcFactory.openAdminTargetPetMenu(admin, target);
            conMeo.confirmMenu(admin, 4);
            conMeo.confirmMenu(admin, 3);
            equal(ConstNpc.MENU_ADMIN_TARGET_PET, admin.idMark.getIndexMenu(),
                    "target advanced Back returns to first page");
            check(target.pet.typePet == Pet.TYPE_VIP, "target Back does not replace VIP pet");

            conMeo.confirmMenu(admin, 4);
            conMeo.confirmMenu(admin, 0);
            check(target.pet != null && target.pet.typePet == 4,
                    "advanced target page still grants Black Goku Rose at option 0");

            // Grant Beerus pet (select=2) to target
            SubMenuService.gI().controller(admin, (int) target.id, SubMenuService.BUFF_PET);
            conMeo.confirmMenu(admin, 2);
            check(target.pet != null && target.pet.typePet == 2, "admin grants Beerus pet to target");
            equal(ConstPlayer.XAYDA, target.pet.gender, "granted pet matches target gender");

            // One-shot clear prevents duplicate action when menu already consumed
            NpcFactory.openAdminTargetPetMenu(admin, target);
            conMeo.confirmMenu(admin, 5); // First-page Close
            equal((byte) 2, target.pet.typePet, "Close leaves target pet unchanged");

            NpcFactory.openAdminTargetPetMenu(admin, target);
            conMeo.confirmMenu(admin, 4);
            conMeo.confirmMenu(admin, 4); // Advanced-page Close
            equal((byte) 2, target.pet.typePet, "advanced Close leaves target pet unchanged");

            // 4. Grant Mabu Egg (568) fails gracefully when bag full (0 empty slots), succeeds with 1 empty slot
            NpcFactory.openAdminTargetPetMenu(admin, target);
            conMeo.confirmMenu(admin, 4);
            conMeo.confirmMenu(admin, 2);
            equal(null, UseItem.gI().finditem(target, 568), "full bag rejects egg grant cleanly");

            giveEmptyBagSlots(target, 2);
            NpcFactory.openAdminTargetPetMenu(admin, target);
            conMeo.confirmMenu(admin, 4);
            conMeo.confirmMenu(admin, 2);
            Item eggInBag = UseItem.gI().finditem(target, 568);
            check(eggInBag != null && eggInBag.quantity == 1, "target receives 1 Mabu Egg (568)");

            // Clear target's pet cleanly to test user egg/Black Goku hatching when pet == null
            target.pet.beforeDispose = true;
            target.pet.dispose();
            target.pet = null;
            check(target.pet == null, "target starts with no pet for egg hatch test");

            // 5. User with NO pet uses item 568 -> MabuEgg created, then hatches into Mabu pet (gender Namếc)
            int eggSlot = -1;
            for (int i = 0; i < target.inventory.itemsBag.size(); i++) {
                Item slotItem = target.inventory.itemsBag.get(i);
                if (slotItem != null && slotItem.isNotNullItem() && slotItem.template.id == 568) {
                    eggSlot = i;
                    break;
                }
            }
            check(eggSlot >= 0, "egg slot found in target bag");
            final int usedEggSlot = eggSlot;
            UseItem.gI().doItem(target, new Message((byte) 3, buildBytes(dos -> {
                dos.writeByte(0); // DO_USE_ITEM
                dos.writeByte(1); // bag
                dos.writeByte(usedEggSlot);
            })));
            check(target.mabuEgg != null, "using item 568 creates MabuEgg");
            equal(null, UseItem.gI().finditem(target, 568), "item 568 consumed from bag");

            // Open egg when pet == null
            target.mabuEgg.openEgg(ConstPlayer.NAMEC, 0L);
            check(target.mabuEgg == null, "MabuEgg cleared after hatching");
            check(target.pet != null && target.pet.typePet == 1, "MabuEgg hatches into Mabu pet when pet == null");
            equal(ConstPlayer.NAMEC, target.pet.gender, "hatched Mabu pet uses chosen gender");

            // QuaTrung prompt when pet == null vs pet != null (openMenu safety when mabuEgg == null)
            QuaTrung quaTrung = new QuaTrung(23, 1, 100, 100, ConstNpc.QUA_TRUNG, 0);
            quaTrung.openBaseMenu(target); // should not NPE when target.mabuEgg == null

            // 6. User with NO pet uses item 1774 (Đệ Black Goku) -> receives Black Goku pet (typePet=3)
            Pet oldMabu = target.pet;
            oldMabu.beforeDispose = true;
            oldMabu.dispose();
            target.pet = null;
            target.inventory.itemsBag.set(0, services.ItemService.gI().createNewItem((short) 1774, 1));
            UseItem.gI().doItem(target, new Message((byte) 3, buildBytes(dos -> {
                dos.writeByte(0); // DO_USE_ITEM
                dos.writeByte(1); // bag
                dos.writeByte(0);
            })));
            check(target.pet != null && target.pet.typePet == 3, "item 1774 summons Black Goku pet when pet == null");
            equal(null, UseItem.gI().finditem(target, 1774), "item 1774 consumed on summon");

            // Replacing existing pet with item 1774 also works and disposes old pet
            Pet firstBlack = target.pet;
            target.inventory.itemsBag.set(0, services.ItemService.gI().createNewItem((short) 1774, 1));
            UseItem.gI().doItem(target, new Message((byte) 3, buildBytes(dos -> {
                dos.writeByte(0);
                dos.writeByte(1);
                dos.writeByte(0);
            })));
            check(target.pet != null && target.pet != firstBlack && target.pet.typePet == 3,
                    "item 1774 replaces existing pet safely");
            check(firstBlack.beforeDispose && firstBlack.master == null, "previous pet disposed cleanly on 1774 use");
        } finally {
            Client.gI().removeIndexEntries(target);
            target.setSession(null);
            NpcFactory.PLAYERID_OBJECT.clear();
            Manager.NPCS.clear();
            Manager.ITEM_TEMPLATES.clear();
            Manager.ITEM_OPTION_TEMPLATES.clear();
        }
    }

    private static void testPetProfileAvatars() throws IOException {
        List<HeadAvatar> original = new ArrayList<>(Manager.HEAD_AVATARS);
        try {
            Manager.HEAD_AVATARS.clear();
            Manager.HEAD_AVATARS.add(new HeadAvatar(1624, 14335));
            checkPetProfileAvatars(16124);
            equal(1, Manager.HEAD_AVATARS.size(), "login must not change the DB avatar list");
            Manager.HEAD_AVATARS.add(new HeadAvatar(Pet.VIP_HEAD_PART, 6101));
            checkPetProfileAvatars(6101);
        } finally {
            Manager.HEAD_AVATARS.clear();
            Manager.HEAD_AVATARS.addAll(original);
        }
        for (int zoom = 1; zoom <= 4; zoom++) {
            byte[] icon = IconProvider.DEFAULT.loadIcon(zoom, 16124);
            check(icon != null, "VIP profile portrait exists at zoom " + zoom);
            BufferedImage portrait = ImageIO.read(new ByteArrayInputStream(icon));
            check(portrait != null && portrait.getWidth() == 54 * zoom && portrait.getHeight() == 54 * zoom,
                    "VIP portrait fits the panel header at zoom " + zoom);
        }
    }

    private static void checkPetProfileAvatars(int expectedIcon) throws IOException {
        Message login = new Message(-30);
        DataGame.sendHeadAvatar(login);
        login.writer().writeShort(514); // Trường ngay sau bảng chân dung trong gói đăng nhập.
        try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(login.getData()))) {
            equal(2, in.readUnsignedShort(), "exactly one VIP portrait in the login table");
            equal(1624, in.readShort(), "existing avatar head preserved");
            equal(14335, in.readShort(), "existing avatar image preserved");
            equal(Pet.VIP_HEAD_PART, in.readShort(), "profile head resolves to an avatar");
            equal(expectedIcon, in.readShort(), "prefer a configured VIP portrait over the default");
            equal(514, in.readShort(), "field after the avatar table remains aligned");
            equal(0, in.available(), "no duplicate avatar data");
        } finally {
            login.cleanup();
        }
    }

    private static void testPetProfilePacket() throws IOException {
        ensureDummySkillClasses();
        installDummyTemplates();
        try (ServerSocket listener = new ServerSocket(0);
             Socket socket = new Socket("127.0.0.1", listener.getLocalPort());
             Socket accepted = listener.accept()) {
            List<Message> profiles = new ArrayList<>();
            MySession session = new MySession(socket) {
                @Override
                public void sendMessage(Message msg) {
                    if (msg.command == -107) profiles.add(new Message(msg.command, msg.getData()));
                }
            };
            Player owner = new Player();
            owner.id = 99603;
            owner.isPlayer = true;
            owner.setSession(session);
            session.player = owner;
            session.version = 231;
            check(PetService.gI().createOrReplacePet(owner, Pet.TYPE_VIP, ConstPlayer.TRAI_DAT), "create VIP profile");
            Pet vip = owner.pet;
            int[] ids = {0, 7, 42, 91, 121}; // ID chiêu cấp 1, không phải ID mẫu 0, 1, 6, 13, 19.
            for (int i = 0; i < ids.length; i++) vip.playerSkill.skills.get(i).skillId = (short) ids[i];
            vip.nPoint.tiemNang = 5_000_000_000L;
            vip.status = Pet.PROTECT;
            owner.nPoint.power = 80_000_000_000L;
            owner.playerTask.taskMain = new TaskMain();
            owner.playerTask.taskMain.id = 99;
            checkPetProfilePacket(session, profiles, 0, -1, -1, -1, -1);
            long[] milestones = {150_000_000L, 1_500_000_000L, 20_000_000_000L, 40_000_000_000L};
            int[] visible = {0, -1, -1, -1, -1};
            for (int i = 0; i < milestones.length; i++) {
                vip.nPoint.power = milestones[i] - 1;
                checkPetProfilePacket(session, profiles, visible);
                services.Service.gI().addSMTN(vip, (byte) 2, 1, false);
                equal(milestones[i], vip.nPoint.power, "farm reaches exact pet milestone");
                visible[i + 1] = ids[i + 1];
                checkPetProfilePacket(session, profiles, visible);
                vip.nPoint.power++;
                checkPetProfilePacket(session, profiles, visible);
            }
            Item gear = new Item((short) 500);
            gear.quantity = 1;
            gear.itemOptions.add(new Item.ItemOption(47, 310));
            vip.inventory.itemsBody.set(0, gear);
            checkPetProfilePacket(session, profiles, ids);
            equal(7, vip.playerSkill.skills.size(), "viewing a profile keeps all stored slots");
            equal(Skill.KHIEN_NANG_LUONG, vip.playerSkill.skills.get(4).template.id, "fifth skill stays equipped");
            vip.playerSkill.skills.get(4).skillId = -1;
            checkPetProfilePacket(session, profiles, 0, 7, 42, 91, -1);
            // Đệ cũ đã lưu đủ năm chiêu. Dựng lại theo ID mẫu và cấp, không chạy cấp đệ hay tick AI.
            Pet loaded = new Pet(owner);
            loaded.typePet = Pet.TYPE_VIP;
            loaded.name = vip.name;
            loaded.nPoint.power = 1_499_999_999L;
            for (int id : new int[]{0, 1, 6, 13, 19}) {
                loaded.playerSkill.skills.add(utils.SkillUtil.createSkill(id, 1));
            }
            loaded.playerSkill.skills.add(utils.SkillUtil.createSkillLevel0(-1));
            loaded.playerSkill.skills.add(utils.SkillUtil.createSkillLevel0(-1));
            owner.pet = loaded;
            checkPetProfilePacket(session, profiles, 0, 1, -1, -1, -1);
            loaded.nPoint.power = 40_000_000_000L;
            checkPetProfilePacket(session, profiles, 0, 1, 6, 13, 19);
            check(PetService.gI().createOrReplacePet(owner, (byte) 0, ConstPlayer.TRAI_DAT), "create normal profile");
            List<Skill> skills = owner.pet.playerSkill.skills;
            int first = skills.get(0).skillId;
            checkPetProfilePacket(session, profiles, first, -1, -1, -1);
            skills.subList(2, skills.size()).clear();
            checkPetProfilePacket(session, profiles, first, -1, -1, -1);
            equal(2, skills.size(), "rendering missing slots does not mutate legacy data");
            owner.setSession(null);
        } finally {
            Manager.ITEM_TEMPLATES.clear();
            Manager.ITEM_OPTION_TEMPLATES.clear();
        }
    }

    private static void checkPetProfilePacket(MySession session, List<Message> profiles, int... ids) throws IOException {
        Pet pet = session.player.pet;
        server.Controller.gI().onMessage(session, new Message((byte) -107, new byte[0]));
        equal(1, profiles.size(), "one response to each pet profile request");
        try (DataInputStream in = profiles.remove(0).reader()) {
            equal(2, in.readByte(), "pet profile subcommand");
            equal(pet.getAvatar(), in.readShort(), "profile uses head ID, not icon ID");
            equal(pet.inventory.itemsBody.size(), in.readUnsignedByte(), "equipment count");
            for (Item item : pet.inventory.itemsBody) {
                equal(item.isNotNullItem() ? item.template.id : -1, in.readShort(), "equipped item or empty slot");
                if (!item.isNotNullItem()) continue;
                equal(item.quantity, in.readInt(), "item quantity");
                equal(item.getInfo(), in.readUTF(), "item info");
                equal(item.getContent(), in.readUTF(), "item requirements");
                equal(item.itemOptions.size(), in.readUnsignedByte(), "option count");
                for (Item.ItemOption option : item.itemOptions) {
                    equal(option.optionTemplate.id, in.readUnsignedByte(), "option ID");
                    equal(option.param, in.readUnsignedShort(), "option value");
                }
            }
            equal(pet.nPoint.hp, in.readInt(), "pet HP");
            equal(pet.nPoint.hpMax, in.readInt(), "pet max HP");
            equal(pet.nPoint.mp, in.readInt(), "pet KI");
            equal(pet.nPoint.mpMax, in.readInt(), "pet max KI");
            equal(pet.nPoint.dame, in.readInt(), "pet damage");
            equal(pet.name, in.readUTF(), "pet name");
            check(!in.readUTF().isBlank(), "pet level caption");
            equal(pet.nPoint.power, in.readLong(), "pet power");
            equal(pet.nPoint.tiemNang, in.readLong(), "pet potential");
            equal(pet.status, in.readByte(), "pet status");
            equal(pet.nPoint.stamina, in.readShort(), "pet stamina");
            equal(pet.nPoint.maxStamina, in.readShort(), "pet max stamina");
            equal(pet.nPoint.crit, in.readByte(), "pet critical chance");
            equal(pet.nPoint.def, in.readShort(), "pet defense");
            equal(ids.length, in.readUnsignedByte(), "visible skill count for pet type " + pet.typePet);
            String[] unlock = {"", "150tr", "1tỷ5", "20tỷ", "40tỷ"};
            for (int i = 0; i < ids.length; i++) {
                equal(ids[i], in.readShort(), "pet profile skill ID at slot " + i);
                if (ids[i] == -1) {
                    String hint = i == 4 && pet.nPoint.power >= 40_000_000_000L
                            ? "Chưa có kỹ năng" : "Cần đạt sức mạnh " + unlock[i] + " để mở";
                    equal(hint, in.readUTF(), "locked skill hint at slot " + i);
                }
            }
            equal(0, in.available(), "no hidden slots after the declared skill list");
        }
    }

    private static void testVipPetSkillLocks() throws Exception {
        ensureDummySkillClasses();
        installDummyTemplates();
        try {
            Player owner = new Player();
            owner.isPlayer = true;
            owner.nPoint.power = 80_000_000_000L;
            check(PetService.gI().createOrReplacePet(owner, Pet.TYPE_VIP, 0), "create VIP for skill gates");
            Pet pet = owner.pet;
            pet.playerIntrinsic.intrinsic = new intrinsic.Intrinsic();
            Skill dragon = pet.playerSkill.skills.get(0);
            for (int number = 3; number <= 5; number++) {
                var ai = Pet.class.getDeclaredMethod("useSkill" + number);
                ai.setAccessible(true);
                pet.playerSkill.skillSelect = dragon;
                check(!(boolean) ai.invoke(pet), "AI rejects locked skill " + number);
                check(pet.playerSkill.skillSelect == dragon, "locked cast does not replace the selected punch");
            }
            var select = Pet.class.getDeclaredMethod("selectSkillSlot", int.class);
            select.setAccessible(true);
            long[] milestones = {0, 150_000_000L, 1_500_000_000L, 20_000_000_000L, 40_000_000_000L};
            for (int i = 1; i < milestones.length; i++) {
                pet.nPoint.power = milestones[i] - 1;
                check(!(boolean) select.invoke(pet, i), "AI cannot select slot below milestone " + i);
                pet.nPoint.power++;
                check((boolean) select.invoke(pet, i), "AI unlocks slot at milestone " + i);
                check(pet.playerSkill.skillSelect == pet.playerSkill.skills.get(i), "fixed skill selected at " + i);
            }
            // Đặt thêm cấp 2 vào dữ liệu giả để sách thực sự có thể nâng nếu thiếu chốt sức mạnh.
            Skill kame = pet.playerSkill.skills.get(1);
            Skill next = new Skill(kame);
            next.point = 2;
            next.skillId = 8;
            kame.template.skillss.add(next);
            try {
                Item book = new Item((short) 403);
                book.quantity = 2;
                owner.inventory.itemsBag.add(book);
                var useBook = services.func.UseItem.class.getDeclaredMethod("upSkillPet", Player.class, Item.class);
                useBook.setAccessible(true);
                pet.nPoint.power = 149_999_999L;
                useBook.invoke(services.func.UseItem.gI(), owner, book);
                equal(2, book.quantity, "locked Kamejoko does not consume a book");
                equal(1, pet.playerSkill.skills.get(1).point, "locked Kamejoko cannot be upgraded");
                pet.nPoint.power++;
                useBook.invoke(services.func.UseItem.gI(), owner, book);
                equal(1, book.quantity, "unlocked Kamejoko consumes one book");
                equal(2, pet.playerSkill.skills.get(1).point, "unlocked Kamejoko can be upgraded");
                pet.nPoint.power = 1_500_000L;
                check(!(boolean) select.invoke(pet, 1), "previously upgraded slot is locked after power drops");
                pet.nPoint.power = 150_000_000L;
                check((boolean) select.invoke(pet, 1), "upgraded skill is available again after farming");
                equal(2, pet.playerSkill.skillSelect.point, "reopening does not reset the saved skill level");
                equal(1000, pet.playerSkill.skillSelect.coolDown, "Kamejoko cooldown remains unchanged");
            } finally {
                kame.template.skillss.remove(next);
            }
            Skill shield = pet.playerSkill.skills.get(4);
            pet.nPoint.power = 39_999_999_999L;
            pet.playerSkill.skillSelect = shield;
            int mp = pet.nPoint.mp;
            check(!services.SkillService.gI().useSkill(pet, null, null, -1, null), "stale selected shield cannot bypass power");
            check(!pet.effectSkill.isShielding && pet.nPoint.mp == mp, "locked shield consumes no KI");
            pet.nPoint.power = 40_000_000_000L;
            check(services.SkillService.gI().useSkill(pet, null, null, -1, null), "shield opens at exact power");
            check(pet.effectSkill.isShielding, "unlocked shield works in combat");
            long lastUse = shield.lastTimeUseThisSkill;
            pet.nPoint.power = 1_500_000L;
            check(!services.SkillService.gI().useSkill(pet, null, null, -1, null), "dropping below threshold relocks the slot");
            equal(lastUse, shield.lastTimeUseThisSkill, "power check does not reset cooldown");
        } finally {
            Manager.ITEM_TEMPLATES.clear();
            Manager.ITEM_OPTION_TEMPLATES.clear();
        }
    }

    private static void testVipPetFarmSkills() throws IOException {
        ensureDummySkillClasses();
        map.Map field = new map.Map(1, "PetFarm", (byte) 0, (byte) 1, (byte) 1, (byte) 0, (byte) 0,
                new int[12][32], new int[0], 1, 15, new ArrayList<>());
        Zone zone = field.zones.get(0);
        try (ServerSocket listener = new ServerSocket(0);
             Socket socket = new Socket("127.0.0.1", listener.getLocalPort());
             Socket accepted = listener.accept()) {
            List<Message> attacks = new ArrayList<>();
            MySession session = new MySession(socket) {
                @Override public void sendMessage(Message msg) {
                    if (msg.command == 54) attacks.add(new Message(msg.command, msg.getData()));
                }
            };
            Player owner = new Player();
            owner.id = 99604;
            owner.isPlayer = true;
            owner.nPoint.hp = owner.nPoint.hpMax = 1000;
            owner.lastTimePlayerNotAttack = System.currentTimeMillis();
            owner.playerTask.taskMain = new TaskMain();
            owner.playerTask.taskMain.id = 99;
            check(PetService.gI().createOrReplacePet(owner, Pet.TYPE_VIP, 0), "create pet for combat ticks");
            owner.setSession(session);
            session.player = owner;
            owner.zone = zone;
            zone.addPlayer(owner);
            Pet pet = owner.pet;
            pet.zone = zone;
            zone.addPlayer(pet);
            pet.playerIntrinsic.intrinsic = new intrinsic.Intrinsic();
            pet.status = Pet.ATTACK;
            pet.nPoint.power = 240_000_000L;
            pet.nPoint.mpg = 5_000;
            pet.nPoint.dameg = 50;
            pet.nPoint.calPoint();
            pet.nPoint.setFullHpMp();
            pet.location.x = owner.location.x = 100;
            pet.location.y = owner.location.y = 96;
            Mob mob = new Mob();
            mob.id = 3;
            mob.zone = zone;
            mob.location.x = 260;
            mob.location.y = 96;
            mob.point.setHpFull(1_000_000);
            mob.point.hp = mob.point.maxHp;
            zone.mobs.add(mob);
            List<Skill> skills = pet.playerSkill.skills;
            Skill dragon = skills.get(0), kame = skills.get(1);
            dragon.damage = 100;
            kame.skillId = 7;
            kame.damage = 150;
            kame.manaUse = 30;
            int[] costs = {45, 10, 51};
            int[] cooldowns = {60_000, 300_000, 75_000};
            for (int i = 0; i < costs.length; i++) {
                Skill support = skills.get(i + 2);
                SkillTemplate template = new SkillTemplate();
                template.id = support.template.id;
                template.type = 3;
                template.manaUseType = 1;
                support.template = template;
                support.manaUse = costs[i];
                support.coolDown = cooldowns[i];
            }
            pet.update();
            checkPetAttack(attacks, pet, mob, 7);
            check(mob.point.hp < 1_000_000, "ranged Kamejoko deals damage");
            equal(100, pet.location.x, "fire Kamejoko before moving next to the monster");
            kame.lastTimeUseThisSkill = System.currentTimeMillis();
            pet.update();
            check(attacks.isEmpty() && pet.location.x == 100, "a cooling ranged skill does not teleport the pet");
            for (byte mode : new byte[]{Pet.ATTACK, Pet.PROTECT}) {
                pet.status = mode;
                pet.location.x = mob.location.x - 10;
                dragon.lastTimeUseThisSkill = 0;
                kame.lastTimeUseThisSkill = System.currentTimeMillis();
                pet.update();
                checkPetAttack(attacks, pet, mob, 0);
                pet.location.x = mob.location.x - 10;
                dragon.lastTimeUseThisSkill = 2;
                kame.lastTimeUseThisSkill = 1;
                pet.update();
                checkPetAttack(attacks, pet, mob, 7);
                kame.lastTimeUseThisSkill = 3;
                pet.update();
                checkPetAttack(attacks, pet, mob, 0);
            }
            pet.nPoint.power = 149_999_999L;
            pet.location.x = 100;
            dragon.lastTimeUseThisSkill = kame.lastTimeUseThisSkill = 0;
            pet.update();
            checkPetAttack(attacks, pet, mob, 0);
            pet.nPoint.power = 150_000_000L;
            pet.location.x = 100;
            pet.nPoint.mp = 20;
            dragon.lastTimeUseThisSkill = 0;
            pet.update();
            checkPetAttack(attacks, pet, mob, 0);
            owner.doesNotAttack = true;
            pet.status = Pet.ATTACK;
            pet.location.x = 100;
            pet.nPoint.mp = pet.nPoint.mpMax;
            pet.update();
            check(attacks.isEmpty(), "idle master cannot bypass pet attack restriction via ranged skill");
            owner.doesNotAttack = false;
            pet.nPoint.power = 40_000_000_000L;
            pet.status = Pet.FOLLOW;
            pet.update();
            check(attacks.isEmpty() && !mob.effectSkill.isStun, "follow mode does not initiate combat");
            pet.status = Pet.ATTACK;
            mob.point.hp = 0;
            pet.update();
            for (int slot = 2; slot < 5; slot++) {
                equal(0L, skills.get(slot).lastTimeUseThisSkill, "no support cast on empty map, slot " + slot);
            }
            mob.point.hp = mob.point.maxHp;
            pet.idle = false;
            pet.location.x = 100;
            pet.nPoint.power = 1_500_000_000L;
            pet.nPoint.mp = pet.nPoint.mpMax;
            kame.lastTimeUseThisSkill = 0;
            pet.update();
            checkPetAttack(attacks, pet, mob, 7);
            equal(0L, skills.get(2).lastTimeUseThisSkill, "do not waste stun out of range");
            pet.location.x = mob.location.x - 50;
            pet.update();
            check(mob.effectSkill.isStun, "Thái Dương stuns an in-range monster");
            pet.nPoint.power = 20_000_000_000L;
            pet.update();
            check(pet.effectSkill.isUseSkillMonkey, "Biến hình starts when eligible in combat");
            pet.effectSkill.lastTimeUseSkillMonkey = 0;
            pet.nPoint.power = 40_000_000_000L;
            pet.nPoint.mp = pet.nPoint.mpMax * 40 / 100;
            pet.update();
            check(pet.effectSkill.isMonkey && !pet.effectSkill.isShielding, "Khiên waits for sufficient KI after transformation");
            pet.nPoint.mp = pet.nPoint.mpMax;
            pet.update();
            check(pet.effectSkill.isShielding, "Khiên can follow completed transformation after restoring KI");
            zone.removePlayer(pet);
            zone.removePlayer(owner);
            owner.setSession(null);
        }
    }

    private static void checkPetAttack(List<Message> attacks, Pet pet, Mob mob, int expectedSkill) throws IOException {
        equal(1, attacks.size(), "one pet attack per tick");
        try (DataInputStream in = attacks.remove(0).reader()) {
            equal(pet.id, in.readInt(), "packet 54 comes from disciple");
            equal(expectedSkill, in.readUnsignedByte(), "client sees the intended attack skill");
            equal(mob.id, in.readUnsignedByte(), "client sees the monster target");
            equal(0, in.available(), "no trailing attack data");
        }
    }

    private static void testVipPetUpgradeAndCombatProfile() throws Exception {
        ensureDummySkillClasses();
        installDummyTemplates();
        while (Manager.ITEM_TEMPLATES.size() <= NangCapDeTuVoCucHacThan.DA_MAI_ID) {
            ItemTemplate template = new ItemTemplate();
            template.id = (short) Manager.ITEM_TEMPLATES.size();
            template.name = "Item " + template.id;
            template.description = "";
            template.type = 27;
            Manager.ITEM_TEMPLATES.add(template);
        }
        Manager.ITEM_TEMPLATES.get(NangCapDeTuVoCucHacThan.THOI_VANG_ID).name = "Thỏi vàng";
        Manager.ITEM_TEMPLATES.get(NangCapDeTuVoCucHacThan.THOI_VANG_ID).isUpToUp = true;
        Manager.ITEM_TEMPLATES.get(NangCapDeTuVoCucHacThan.DA_MAI_ID).name = "Đá mài";
        testVipStoneShopPurchase();

        Player player = new Player();
        player.id = 99801;
        player.isPlayer = true;
        check(PetService.gI().createOrReplacePet(player, (byte) 4, ConstPlayer.TRAI_DAT),
                "test creates a Black Goku Rose pet before evolution");
        Pet rose = player.pet;
        rose.nPoint.hpg = 10_000;
        rose.nPoint.mpg = 5_000;
        rose.nPoint.dameg = 1_000;
        rose.nPoint.defg = 100;
        rose.nPoint.critg = 5;
        Item preservedGear = new Item();
        preservedGear.template = Manager.ITEM_TEMPLATES.get(500);
        preservedGear.quantity = 1;
        rose.inventory.itemsBody.set(0, preservedGear);
        rose.nPoint.calPoint();

        Item goldFirstStack = new Item();
        goldFirstStack.template = Manager.ITEM_TEMPLATES.get(NangCapDeTuVoCucHacThan.THOI_VANG_ID);
        goldFirstStack.quantity = 4_000_000;
        Item goldSecondStack = new Item();
        goldSecondStack.template = Manager.ITEM_TEMPLATES.get(NangCapDeTuVoCucHacThan.THOI_VANG_ID);
        goldSecondStack.quantity = 5_000_000;
        Item stone = new Item();
        stone.template = Manager.ITEM_TEMPLATES.get(NangCapDeTuVoCucHacThan.DA_MAI_ID);
        stone.quantity = 4_000;
        Item extraStoneStack = new Item();
        extraStoneStack.template = Manager.ITEM_TEMPLATES.get(NangCapDeTuVoCucHacThan.DA_MAI_ID);
        extraStoneStack.quantity = 5_998;
        player.inventory.itemsBag.add(goldFirstStack);
        player.inventory.itemsBag.add(goldSecondStack);
        player.inventory.itemsBag.add(stone);
        player.inventory.itemsBag.add(extraStoneStack);
        player.combineNew.itemsCombine.add(goldFirstStack);
        player.combineNew.itemsCombine.add(stone);

        rose.typePet = 3;
        equal(NangCapDeTuVoCucHacThan.UpgradeResult.WRONG_PET,
                NangCapDeTuVoCucHacThan.tryUpgrade(player), "only Black Goku Rose can evolve");
        rose.typePet = 4;

        player.fusion.typeFusion = ConstPlayer.HOP_THE_PORATA;
        equal(NangCapDeTuVoCucHacThan.UpgradeResult.PET_FUSED,
                NangCapDeTuVoCucHacThan.tryUpgrade(player), "evolution is blocked while pet is fused");
        player.fusion.typeFusion = ConstPlayer.NON_FUSION;

        player.combineNew.itemsCombine.clear();
        equal(NangCapDeTuVoCucHacThan.UpgradeResult.INVALID_SELECTION,
                NangCapDeTuVoCucHacThan.tryUpgrade(player), "evolution requires both selected ingredients");
        player.combineNew.itemsCombine.add(goldFirstStack);
        player.combineNew.itemsCombine.add(stone);

        goldSecondStack.quantity = 6_000_000;
        stone.quantity = 4_000;
        extraStoneStack.quantity = 5_998;
        equal(NangCapDeTuVoCucHacThan.UpgradeResult.NOT_ENOUGH_DA_MAI,
                NangCapDeTuVoCucHacThan.tryUpgrade(player), "9,998 stones do not meet the evolution cost");
        equal(4_000, stone.quantity, "insufficient stone cost leaves the first stone stack untouched");
        equal(5_998, extraStoneStack.quantity, "insufficient stone cost leaves the second stone stack untouched");
        extraStoneStack.quantity = 5_999;
        goldSecondStack.quantity = 5_000_000;
        equal(NangCapDeTuVoCucHacThan.UpgradeResult.NOT_ENOUGH_THOI_VANG,
                NangCapDeTuVoCucHacThan.tryUpgrade(player), "multiple stacks are counted before charging");
        equal(4_000_000, goldFirstStack.quantity, "insufficient cost leaves the first stack untouched");
        equal(5_000_000, goldSecondStack.quantity, "insufficient cost leaves the second stack untouched");
        equal(4_000, stone.quantity, "insufficient gold leaves the first stone stack untouched");
        equal(5_999, extraStoneStack.quantity, "insufficient gold leaves the second stone stack untouched");

        goldSecondStack.quantity = 6_000_000;
        equal(NangCapDeTuVoCucHacThan.UpgradeResult.SUCCESS,
                NangCapDeTuVoCucHacThan.tryUpgrade(player), "10 million Thỏi vàng and 9,999 stones across stacks evolve the pet");
        check(player.pet == rose, "evolution preserves the same pet instance");
        equal(Pet.TYPE_VIP, rose.typePet, "evolved pet is typePet 5");
        equal("$" + Pet.VIP_NAME, rose.name, "evolved pet receives the VIP display name");
        equal(Pet.VIP_HEAD_PART, rose.getAvatar(), "VIP pet uses the Lân Sấm avatar part");
        equal(Pet.VIP_HEAD_PART, rose.getHead(), "VIP pet uses the Lân Sấm head part");
        equal(Pet.VIP_BODY_PART, rose.getBody(), "VIP pet uses the Lân Sấm body part");
        equal(Pet.VIP_LEG_PART, rose.getLeg(), "VIP pet uses the Lân Sấm leg part");
        rose.isTransform = true;
        equal((short) 553, rose.getHead(), "VIP transformation keeps the existing transformed head");
        equal((short) 1628, rose.getBody(), "VIP transformation keeps the existing transformed body");
        equal((short) 1629, rose.getLeg(), "VIP transformation keeps the existing transformed legs");
        rose.isTransform = false;
        check(rose.inventory.itemsBody.get(0) == preservedGear, "evolution preserves equipped pet gear");
        check(!player.inventory.itemsBag.contains(goldFirstStack)
                        && !player.inventory.itemsBag.contains(goldSecondStack)
                        && !player.inventory.itemsBag.contains(stone)
                        && !player.inventory.itemsBag.contains(extraStoneStack),
                "successful evolution consumes the exact material total across stacks");

        byte[] expectedSkills = {
            Skill.DRAGON,
            Skill.KAMEJOKO,
            Skill.THAI_DUONG_HA_SAN,
            Skill.BIEN_KHI,
            Skill.KHIEN_NANG_LUONG
        };
        for (int i = 0; i < expectedSkills.length; i++) {
            equal(expectedSkills[i], rose.playerSkill.skills.get(i).template.id,
                    "VIP pet skill slot " + (i + 1) + " has the configured template");
        }
        equal(20_000, rose.nPoint.hpMax, "VIP pet receives +100% HP");
        equal(10_000, rose.nPoint.mpMax, "VIP pet receives +100% KI");
        equal(2_000, rose.nPoint.dame, "VIP pet receives +100% damage");
        equal((short) 60, rose.nPoint.tlGiap, "VIP pet receives +60% armor");
        equal(65, rose.nPoint.crit, "VIP pet receives +60 critical chance");
        equal((byte) 10, rose.nPoint.speed, "VIP pet receives +25% movement speed");
        equal((short) 30, rose.nPoint.getTileHutHp(false), "VIP pet receives 30% HP steal");
        equal((short) 20, rose.nPoint.getTiLeHutMp(), "VIP pet receives 20% KI steal");
        player.fusion.typeFusion = ConstPlayer.HOP_THE_PORATA;
        rose.nPoint.calPoint();
        equal(32_000, rose.nPoint.hpMax, "VIP pet keeps Rose's 60% HP bonus while fused");
        equal(16_000, rose.nPoint.mpMax, "VIP pet keeps Rose's 60% KI bonus while fused");
        equal(3_200, rose.nPoint.dame, "VIP pet keeps Rose's 60% damage bonus while fused");
        player.fusion.typeFusion = ConstPlayer.NON_FUSION;
        rose.nPoint.calPoint();

        java.lang.reflect.Method useSkill5 = Pet.class.getDeclaredMethod("useSkill5");
        useSkill5.setAccessible(true);
        rose.playerIntrinsic.intrinsic = new intrinsic.Intrinsic();
        check(!(boolean) useSkill5.invoke(rose), "evolving a low-power Rose cannot unlock the shield early");
        rose.nPoint.power = 40_000_000_000L;
        check((boolean) useSkill5.invoke(rose), "AI can activate shield at 40 billion power");
        check(rose.effectSkill.isShielding, "fifth-slot shield applies the shield effect");
        check(!(boolean) useSkill5.invoke(rose), "AI does not recast the shield while it is active");

        rose.openSkill2();
        rose.openSkill3();
        rose.openSkill4();
        for (int i = 0; i < expectedSkills.length; i++) {
            equal(expectedSkills[i], rose.playerSkill.skills.get(i).template.id,
                    "fixed VIP skills cannot be overwritten by pet skill upgrades");
        }

        player.inventory.itemsBag.add(goldFirstStack);
        goldFirstStack.quantity = NangCapDeTuVoCucHacThan.REQUIRED_THOI_VANG;
        player.inventory.itemsBag.add(stone);
        stone.quantity = NangCapDeTuVoCucHacThan.REQUIRED_DA_MAI;
        player.combineNew.itemsCombine.clear();
        player.combineNew.itemsCombine.add(goldFirstStack);
        player.combineNew.itemsCombine.add(stone);
        equal(NangCapDeTuVoCucHacThan.UpgradeResult.WRONG_PET,
                NangCapDeTuVoCucHacThan.tryUpgrade(player), "repeated confirmation cannot charge after evolution");
        equal(NangCapDeTuVoCucHacThan.REQUIRED_THOI_VANG, goldFirstStack.quantity,
                "repeated confirmation preserves the second payment attempt's Thỏi vàng");

        Player masterWithVipPet = new Player();
        masterWithVipPet.isPlayer = true;
        Pet rewardPet = new Pet(masterWithVipPet);
        rewardPet.typePet = Pet.TYPE_VIP;
        masterWithVipPet.pet = rewardPet;
        services.Service.gI().addSMTN(rewardPet, (byte) 2, 100, false);
        equal(100L, rewardPet.nPoint.power, "pet receives its regular mob reward");
        equal(200L, masterWithVipPet.nPoint.power,
                "VIP pet owner receives 100% additional TN/SM over the existing pet share");
    }

    private static void testDaMaiMapAssetLayout() throws IOException {
        byte[] caveMap = Files.readAllBytes(Path.of("data", "map", "tile_map_data", "160"));
        byte[] farmMap = Files.readAllBytes(Path.of("data", "map", "tile_map_data", "185"));
        equal(185, ConstMap.MAP_MO_DA_MAI, "Da Mai farm uses an unused map id");
        equal(60, farmMap[0] & 0xFF, "Da Mai cave map width matches existing cave asset");
        equal(80, farmMap[1] & 0xFF, "Da Mai cave map height matches existing cave asset");
        equal(4_802, farmMap.length, "Da Mai cave map has a complete 60 by 80 tile payload");
        check(Arrays.equals(caveMap, farmMap),
                "Da Mai uses the known-good cave terrain without modifying the original asset");
    }

    private static void testDaMaiSantaPosition() throws IOException {
        byte[] tiles = Files.readAllBytes(Path.of("data/map/tile_map_data/185"));
        int[][] grid = new int[tiles[1]][tiles[0]];
        for (int y = 0; y < grid.length; y++) {
            for (int x = 0; x < grid[y].length; x++) grid[y][x] = tiles[2 + y * grid[y].length + x];
        }
        int[] tops = null;
        try (DataInputStream data = new DataInputStream(Files.newInputStream(Path.of("data/map/tile_set_info")))) {
            int sets = data.readUnsignedByte();
            for (int set = 1; set <= sets; set++) {
                for (int group = data.readUnsignedByte(); group > 0; group--) {
                    int type = data.readInt();
                    int count = data.readUnsignedByte();
                    if (set == 31 && type == ConstMap.TILE_TOP) {
                        tops = new int[count];
                        for (int i = 0; i < count; i++) tops[i] = data.readByte();
                    } else {
                        data.skipNBytes(count);
                    }
                }
            }
        }
        check(tops != null, "cave tile set defines a walking surface");
        map.Map mine = new map.Map(185, "Mỏ Đá", (byte) 2, (byte) 31, (byte) 18, (byte) 0,
                ConstMap.MAP_NORMAL, grid, tops, 1, 12, new ArrayList<>());
        map.Map island = new map.Map(5, "Đảo Kamê", (byte) 0, (byte) 3, (byte) 2, (byte) 0,
                ConstMap.MAP_NORMAL, new int[20][60], new int[0], 1, 12, new ArrayList<>());
        List<map.Map> previousMaps = new ArrayList<>(Manager.MAPS);
        List<Npc> previousNpcs = new ArrayList<>(Manager.NPCS);
        int oldTemplateCount = Manager.NPC_TEMPLATES.size();
        try (ServerSocket listener = new ServerSocket(0);
             Socket client = new Socket("127.0.0.1", listener.getLocalPort());
             Socket accepted = listener.accept()) {
            Manager.MAPS.clear();
            Manager.MAPS.add(island);
            Manager.MAPS.add(mine);
            while (Manager.NPC_TEMPLATES.size() <= ConstNpc.SANTA) {
                Manager.NPC_TEMPLATES.add(new player.system.Template.NpcTemplate());
            }
            island.initNpc(new byte[]{ConstNpc.SANTA}, new short[]{984}, new short[]{408});
            mine.initNpc(new byte[]{ConstNpc.SANTA}, new short[]{120}, new short[]{192}); // DB trước sửa
            Npc santa = mine.npcs.get(0);
            equal(mine.yPhysicInTop(santa.cx, 0), santa.cy, "Santa stands on the first floor, not in rock");
            equal(300, santa.cx, "mine Santa is clear of the first monster");
            equal(168, santa.cy, "Santa height matches the entrance ledge");
            Npc custom = NpcFactory.createNPC(185, 1, 252, 168, ConstNpc.SANTA);
            equal(252, custom.cx, "custom Santa position preserved");
            Npc other = NpcFactory.createNPC(13, 1, 120, 192, ConstNpc.SANTA);
            equal(192, other.cy, "other Santa maps untouched");
            List<Message> packets = new ArrayList<>();
            MySession session = new MySession(client) {
                @Override public void sendMessage(Message msg) {
                    if (msg.command == -24 || msg.command == 32) packets.add(new Message(msg.command, msg.getData()));
                }
            };
            Player visitor = new Player();
            visitor.id = 99545;
            visitor.name = "MineVisitor";
            visitor.isPlayer = true;
            visitor.setSession(session);
            session.player = visitor;
            visitor.nPoint.power = MapEntryPolicy.MIN_DA_MAI_POWER;
            visitor.zone = island.zones.get(0);
            visitor.zone.addPlayer(visitor);
            visitor.location.x = 984;
            visitor.location.y = 408;
            Npc source = island.npcs.get(0);
            source.openBaseMenu(visitor);
            packets.clear();
            source.confirmMenu(visitor, 7);
            check(visitor.zone.map == mine, "Santa takes the player to the mine");
            equal(348, visitor.location.x, "mine arrival X");
            equal(mine.yPhysicInTop(visitor.location.x, 0), visitor.location.y, "arrival is on the top surface");
            equal(48, utils.Util.getDistance(visitor, santa), "arrival is separate from Santa but within 60");
            check(mine.getNpc(visitor, ConstNpc.SANTA) == santa && santa.canConfirmNpc(visitor), "can use return NPC immediately");
            Message mapPacket = packets.stream().filter(m -> m.command == -24).findFirst().orElseThrow();
            try (DataInputStream in = mapPacket.reader()) {
                equal(185, in.readUnsignedByte(), "wire map ID");
                in.skipNBytes(4);
                equal("Mỏ Đá", in.readUTF(), "wire map name");
                in.readByte();
                equal(348, in.readShort(), "wire arrival X");
                equal(168, in.readShort(), "wire arrival Y");
                in.skipNBytes(3); // Không có waypoint, quái hoặc mục bổ sung trong zone thử.
                equal(1, in.readUnsignedByte(), "one mine NPC on wire");
                in.readByte();
                equal(300, in.readShort(), "wire Santa X");
                equal(168, in.readShort(), "wire Santa Y");
                equal(ConstNpc.SANTA, in.readByte(), "mine return NPC");
            }
            String seed = Files.readString(Path.of("nro.sql"));
            String mineRow = seed.substring(seed.indexOf("(185, 'Mỏ Đá',")).split(";", 2)[0];
            check(mineRow.contains("'[[39,300,168]]'"), "new database has the corrected mine Santa");
            String mobJson = mineRow.substring(mineRow.indexOf("[["), mineRow.indexOf("]]'") + 2);
            JSONArray monsters = (JSONArray) JSONValue.parse(mobJson);
            equal(17, monsters.size(), "keep the existing mine spawns");
            for (Object row : monsters) {
                JSONArray monster = (JSONArray) row;
                int x = ((Number) monster.get(3)).intValue(), y = ((Number) monster.get(4)).intValue();
                check(utils.Util.getDistance(x, y, santa.cx, santa.cy) > 100
                        && utils.Util.getDistance(x, y, visitor.location.x, visitor.location.y) > 100,
                        "mine entrance and NPC outside initial monster range");
            }
            packets.clear();
            santa.openBaseMenu(visitor);
            try (DataInputStream in = packets.get(0).reader()) {
                equal(ConstNpc.SANTA, in.readShort(), "return menu belongs to Santa");
                in.readUTF();
                equal(1, in.readUnsignedByte(), "return menu length");
                equal("Về Santa", in.readUTF(), "return option is reachable");
            }
            visitor.location.x = santa.cx + 61;
            check(!santa.canConfirmNpc(visitor), "no remote interaction at 61");
            visitor.location.x = santa.cx + 60;
            check(santa.canConfirmNpc(visitor), "normal interaction at 60");
            visitor.nPoint.power = 0;
            santa.confirmMenu(visitor, 0);
            check(visitor.zone.map == island && visitor.location.x == 984 && visitor.location.y == 408,
                    "return to the original Santa on map 5 remains available");
            visitor.zone.removePlayer(visitor);
            visitor.setSession(null);
        } finally {
            Manager.NPC_TEMPLATES.subList(oldTemplateCount, Manager.NPC_TEMPLATES.size()).clear();
            Manager.MAPS.clear();
            Manager.MAPS.addAll(previousMaps);
            Manager.NPCS.clear();
            Manager.NPCS.addAll(previousNpcs);
        }
    }

    private static void testDaMaiFarmDropPolicy() {
        int successfulRolls = 0;
        for (int roll = 0; roll < DaMaiDropPolicy.DROP_DENOMINATOR; roll++) {
            if (DaMaiDropPolicy.shouldDrop(DaMaiDropPolicy.MAP_ID, roll)) {
                successfulRolls++;
            }
        }
        equal(1, successfulRolls, "one of 500 uniform rolls drops a single Da Mai");
        check(DaMaiDropPolicy.shouldDrop(DaMaiDropPolicy.MAP_ID, 0), "the winning map roll drops Da Mai");
        check(!DaMaiDropPolicy.shouldDrop(DaMaiDropPolicy.MAP_ID, 1), "other rolls do not drop Da Mai");
        check(!DaMaiDropPolicy.shouldDrop(DaMaiDropPolicy.MAP_ID, 500), "out-of-range rolls do not drop Da Mai");
        check(!DaMaiDropPolicy.shouldDrop(DaMaiDropPolicy.MAP_ID, -1), "negative rolls do not drop Da Mai");
        check(!DaMaiDropPolicy.shouldDrop(DaMaiDropPolicy.MAP_ID - 1, 0), "neighboring map does not drop Da Mai");
        check(!DaMaiDropPolicy.shouldDrop(DaMaiDropPolicy.MAP_ID + 1, 0), "another map does not drop Da Mai");

        Player owner = new Player();
        owner.id = 99802;
        Pet pet = new Pet(owner);
        pet.id = 99803;
        equal(owner.id, DaMaiDropPolicy.getLootOwnerId(owner), "player kill owns the Da Mai drop");
        equal(owner.id, DaMaiDropPolicy.getLootOwnerId(pet), "pet kill binds the Da Mai drop to its owner");
        equal(1439, DaMaiDropPolicy.ITEM_TEMP_ID, "farm drop uses the Da Mai item template");
    }

    private static void testLargeMobHpDamageDoesNotOverflow() {
        Mob mob = new Mob();
        mob.level = 21;
        mob.pDame = 5;
        mob.point.setHpFull(2_000_000_000);
        boolean damageStaysInRange = true;
        for (int i = 0; i < 100; i++) {
            int damage = mob.point.getDameAttack();
            if (damage < 79_999_000 || damage > 120_001_000) {
                damageStaysInRange = false;
                break;
            }
        }
        check(damageStaysInRange, "2-billion-HP mob attack damage does not overflow or become negative");
        equal(1_000_000_000, MobPoint.calculateHpDrain(2_000_000_000, 2_000_000_000, 50),
                "HP drain uses long arithmetic for a 2-billion-HP mob");
        equal(999_999_999, MobPoint.calculateHpDrain(2_000_000_000, 1_000_000_000, 75),
                "HP drain cannot take a mob below 1 HP");
        equal(0, MobPoint.calculateHpDrain(2_000_000_000, 1, 100),
                "HP drain does not produce negative damage when the target is nearly empty");
    }

    private static void testBigBossTargetFilter() throws Exception {
        ensureDummySkillClasses();
        map.Map testMap = new map.Map(0, "BigBossTarget", (byte) 0, (byte) 1, (byte) 1, (byte) 0, (byte) 0,
                new int[1][1], new int[0], 1, 15, new ArrayList<>());
        Zone zone = testMap.zones.get(0);
        try (ServerSocket listener = new ServerSocket(0);
             Socket socket = new Socket("127.0.0.1", listener.getLocalPort());
             Socket accepted = listener.accept()) {
            MySession session = new MySession(socket) {
                @Override public void sendMessage(Message msg) {
                }
            };

            Player alive = bigBossPlayer(zone, session, 9701, 100, 100);
            Player dead = bigBossPlayer(zone, session, 9702, 110, 100);
            dead.nPoint.hp = 0;
            Player invisible = bigBossPlayer(zone, session, 9703, 120, 100);
            invisible.effectSkin.isVoHinh = true;
            Player guarded = bigBossPlayer(zone, session, 9704, 130, 100);
            guarded.satellite = new player.Satellite();
            guarded.satellite.isDefend = true;
            Player cosmeticPet = bigBossPlayer(zone, session, 9705, 140, 100);
            cosmeticPet.isNewPet = true;

            Mob robotTemplate = new Mob();
            robotTemplate.tempId = consts.ConstMob.ROBOT_BAO_VE;
            robotTemplate.point.setHpFull(1_000);
            robotTemplate.point.sethp(1_000);
            RobotBaoVe robot = new RobotBaoVe(robotTemplate);
            robot.zone = zone;
            robot.location.x = 100;
            robot.location.y = 100;
            check(robot.isBigBoss(), "Robot Bảo Vệ is a big boss");

            Player chosen = robot.getPlayerCanAttack();
            check(chosen == alive, "big boss skips dead, invisible, guarded and cosmetic pets");
            check(chosen != null && !chosen.isDie(), "big boss target is alive");

            dead.nPoint.hp = 0;
            alive.zone = null;
            check(robot.getPlayerCanAttack() == null || !robot.getPlayerCanAttack().isDie(),
                    "big boss never selects a dead player when no valid target remains");
            alive.zone = zone;

            Mob normalMob = new Mob();
            normalMob.zone = zone;
            normalMob.tempId = 1;
            normalMob.type = 1;
            normalMob.location.x = 100;
            normalMob.location.y = 100;
            normalMob.point.setHpFull(1_000);
            normalMob.point.sethp(1_000);
            check(!normalMob.isBigBoss(), "regular mob is not a big boss");
            Player normalChosen = normalMob.getPlayerCanAttack();
            check(normalChosen == null || (!normalChosen.isDie() && !normalChosen.isNewPet),
                    "regular mob keeps its original filtering");
        }
    }

    private static Player bigBossPlayer(Zone zone, MySession session, long id, int x, int y) {
        Player player = new Player();
        player.id = id;
        player.name = "BossTarget" + id;
        player.isPlayer = true;
        player.setSession(session);
        player.zone = zone;
        player.location.x = x;
        player.location.y = y;
        player.nPoint.hpg = 1_000;
        player.nPoint.mpg = 1_000;
        player.nPoint.calPoint();
        player.nPoint.hp = player.nPoint.hpMax;
        zone.addPlayer(player);
        return player;
    }

    private static void testSpeedOpenPowerPayment() {
        Player player = new Player();
        player.id = 9801;
        player.isPlayer = true;
        player.nPoint.limitPower = 1;

        player.inventory.gold = OpenPowerService.COST_SPEED_OPEN_LIMIT_POWER - 1;
        player.inventory.gem = 0;
        equal(OpenPowerService.SpeedOpenResult.NOT_ENOUGH_GOLD,
                OpenPowerService.gI().buySpeedOpen(player, player),
                "one gold short cannot buy a limit step");
        equal(1, player.nPoint.limitPower, "rejected purchase leaves the limit untouched");

        player.inventory.gold = OpenPowerService.COST_SPEED_OPEN_LIMIT_POWER;
        equal(OpenPowerService.SpeedOpenResult.SUCCESS,
                OpenPowerService.gI().buySpeedOpen(player, player),
                "exact gold buys one limit step");
        equal(2, player.nPoint.limitPower, "limit increases by one step");
        equal(0L, player.inventory.gold, "gold is the only wallet charged");
        equal(0, player.inventory.gem, "gem is untouched");

        player.nPoint.limitPower = NPoint.MAX_LIMIT;
        player.inventory.gold = OpenPowerService.COST_SPEED_OPEN_LIMIT_POWER;
        equal(OpenPowerService.SpeedOpenResult.UNAVAILABLE,
                OpenPowerService.gI().buySpeedOpen(player, player),
                "max limit cannot be bought again");
        equal(OpenPowerService.COST_SPEED_OPEN_LIMIT_POWER, player.inventory.gold,
                "unavailable purchase leaves gold untouched");

        Player owner = new Player();
        owner.id = 9802;
        owner.isPlayer = true;
        owner.inventory.gold = OpenPowerService.COST_SPEED_OPEN_LIMIT_POWER;
        Pet pet = new Pet(owner);
        pet.nPoint.limitPower = 1;
        owner.pet = pet;
        equal(OpenPowerService.SpeedOpenResult.SUCCESS,
                OpenPowerService.gI().buySpeedOpen(owner, pet),
                "owner can buy a limit step for the pet");
        equal(2, pet.nPoint.limitPower, "pet limit increases");
        equal(0L, owner.inventory.gold, "owner gold pays for the pet step");

        owner.inventory.gold = OpenPowerService.COST_SPEED_OPEN_LIMIT_POWER;
        equal(OpenPowerService.SpeedOpenResult.UNAVAILABLE,
                OpenPowerService.gI().buySpeedOpen(owner, null),
                "missing pet is unavailable");
        equal(OpenPowerService.COST_SPEED_OPEN_LIMIT_POWER, owner.inventory.gold,
                "missing pet leaves gold untouched");
    }

    private static void testDiscipleStatFormulas() {
        ensureDummySkillClasses();
        installDummyTemplates();
        while (Manager.ITEM_TEMPLATES.size() <= NangCapDeTuVoCucHacThan.DA_MAI_ID) {
            ItemTemplate template = new ItemTemplate();
            template.id = (short) Manager.ITEM_TEMPLATES.size();
            template.name = "Item " + template.id;
            template.description = "";
            template.type = 27;
            Manager.ITEM_TEMPLATES.add(template);
        }

        Player master = new Player();
        master.id = 99810;
        master.isPlayer = true;
        master.gender = ConstPlayer.TRAI_DAT;

        check(PetService.gI().createOrReplacePet(master, (byte) 4, ConstPlayer.TRAI_DAT),
                "test creates a Black Goku Rose pet");
        Pet rose = master.pet;
        rose.nPoint.mpg = 5_000;
        rose.nPoint.dameg = 1_000;
        rose.nPoint.hpg = 10_000;
        master.fusion.typeFusion = ConstPlayer.HOP_THE_PORATA;

        master.fusion.typeFusion = ConstPlayer.NON_FUSION;
        rose.nPoint.calPoint();
        int baseMp = rose.nPoint.mpMax;
        int baseDame = rose.nPoint.dame;
        check(baseMp > 0 && baseDame > 0, "Rose has a positive base KI and damage");

        master.fusion.typeFusion = ConstPlayer.HOP_THE_PORATA;
        rose.nPoint.calPoint();
        int fusedMp = rose.nPoint.mpMax;
        int fusedDame = rose.nPoint.dame;
        equal(baseMp + baseMp * 60L / 100L, fusedMp, "fused Rose KI is 1.6x the base");
        equal(baseDame + baseDame * 60L / 100L, fusedDame, "fused Rose damage is 1.6x the base");

        for (int i = 0; i < 4; i++) {
            rose.nPoint.calPoint();
            equal(fusedMp, rose.nPoint.mpMax, "recalculating KI is stable (call " + (i + 2) + ")");
            equal(fusedDame, rose.nPoint.dame, "recalculating damage is stable (call " + (i + 2) + ")");
        }

        master.fusion.typeFusion = ConstPlayer.NON_FUSION;
        rose.nPoint.calPoint();
        equal(baseMp, rose.nPoint.mpMax, "KI returns to base when fusion ends");
        equal(baseDame, rose.nPoint.dame, "damage returns to base when fusion ends");

        byte[] types = {0, 1, 2, 3};
        int[] expectedMpPercent = {0, 5, 30, 40};
        for (int index = 0; index < types.length; index++) {
            Player owner = new Player();
            owner.id = 99820 + index;
            owner.isPlayer = true;
            check(PetService.gI().createOrReplacePet(owner, types[index], ConstPlayer.TRAI_DAT),
                    "create pet type " + types[index]);
            Pet pet = owner.pet;
            pet.nPoint.mpg = 5_000;
            owner.fusion.typeFusion = ConstPlayer.NON_FUSION;
            pet.nPoint.calPoint();
            int petBaseMp = pet.nPoint.mpMax;
            owner.fusion.typeFusion = ConstPlayer.HOP_THE_PORATA;
            pet.nPoint.calPoint();
            equal(petBaseMp + petBaseMp * expectedMpPercent[index] / 100,
                    pet.nPoint.mpMax,
                    "fused KI bonus for pet type " + types[index]);
            pet.nPoint.calPoint();
            equal(petBaseMp + petBaseMp * expectedMpPercent[index] / 100,
                    pet.nPoint.mpMax,
                    "fused KI bonus for pet type " + types[index] + " is stable on recalculation");
        }

        Player vipOwner = new Player();
        vipOwner.id = 99830;
        vipOwner.isPlayer = true;
        check(PetService.gI().createOrReplacePet(vipOwner, Pet.TYPE_VIP, ConstPlayer.TRAI_DAT),
                "create VIP pet");
        Pet vip = vipOwner.pet;
        vip.nPoint.mpg = 5_000;
        vip.nPoint.hpg = 10_000;
        vipOwner.fusion.typeFusion = ConstPlayer.NON_FUSION;
        vip.nPoint.calPoint();
        int vipBaseMp = vip.nPoint.mpMax;
        vipOwner.fusion.typeFusion = ConstPlayer.HOP_THE_PORATA;
        for (int i = 0; i < 3; i++) {
            vip.nPoint.calPoint();
            equal(vipBaseMp + vipBaseMp * 60 / 100, vip.nPoint.mpMax,
                    "VIP KI stays 1.6x after recalculation " + (i + 1));
        }

        Player blackOwner = new Player();
        blackOwner.id = 99840;
        blackOwner.isPlayer = true;
        check(PetService.gI().createOrReplacePet(blackOwner, (byte) 3, ConstPlayer.TRAI_DAT),
                "create Black Goku pet");
        Pet black = blackOwner.pet;
        black.nPoint.dameg = 1_000;
        black.nPoint.mpg = 5_000;
        blackOwner.fusion.typeFusion = ConstPlayer.NON_FUSION;
        black.nPoint.calPoint();
        int blackBaseDame = black.nPoint.dame;
        int blackBaseMp = black.nPoint.mpMax;
        blackOwner.fusion.typeFusion = ConstPlayer.HOP_THE_PORATA;
        black.nPoint.calPoint();
        equal(blackBaseDame + blackBaseDame * 40L / 100L, black.nPoint.dame,
                "fused Black Goku damage is 1.4x, matching HP and KI");
        equal(blackBaseMp + blackBaseMp * 40L / 100L, black.nPoint.mpMax,
                "fused Black Goku KI is 1.4x");

        int[] mabuDame = new int[2];
        int[] blackDame = new int[2];
        for (int i = 0; i < 200; i++) {
            Pet mabu = newPetOfType((byte) 1, 99850 + i);
            Pet blackGoku = newPetOfType((byte) 3, 99950 + i);
            mabuDame[0] = Math.min(mabuDame[0] == 0 ? mabu.nPoint.dameg : mabuDame[0], mabu.nPoint.dameg);
            mabuDame[1] = Math.max(mabuDame[1], mabu.nPoint.dameg);
            blackDame[0] = Math.min(blackDame[0] == 0 ? blackGoku.nPoint.dameg : blackDame[0], blackGoku.nPoint.dameg);
            blackDame[1] = Math.max(blackDame[1], blackGoku.nPoint.dameg);
        }
        check(mabuDame[0] >= 50 && mabuDame[1] <= 120,
                "new Mabư pets use the Mabư base damage range, got " + mabuDame[0] + "-" + mabuDame[1]);
        check(blackDame[0] >= 70 && blackDame[1] <= 140,
                "new Black Goku pets use the Black base damage range, got " + blackDame[0] + "-" + blackDame[1]);

        Pet existing = newPetOfType((byte) 1, 99999);
        existing.nPoint.dameg = 30;
        existing.nPoint.calPoint();
        equal(30, existing.nPoint.dameg, "already-saved pets keep their stored base damage");
    }

    private static Pet newPetOfType(byte typePet, long masterId) {
        Player owner = new Player();
        owner.id = masterId;
        owner.isPlayer = true;
        PetService.gI().createOrReplacePet(owner, typePet, ConstPlayer.TRAI_DAT);
        return owner.pet;
    }

    private static void testAutoSaveScheduling() {
        long[] clock = {0L};
        List<Player> online = new ArrayList<>();
        List<Runnable> queued = new ArrayList<>();
        AtomicInteger saveCalls = new AtomicInteger();
        AtomicBoolean saverResult = new AtomicBoolean(true);
        AutoSaveService service = new AutoSaveService(
                () -> new ArrayList<>(online),
                (player, task) -> {
                    queued.add(task);
                    return true;
                },
                player -> {
                    saveCalls.incrementAndGet();
                    return saverResult.get();
                },
                () -> clock[0],
                300_000L);

        check(service.isEnabled(), "300-second autosave is enabled");
        equal(0L, AutoSaveService.intervalMillisFromConfig(0), "0 disables autosave");
        equal(60_000L, AutoSaveService.intervalMillisFromConfig(5), "values below 60 seconds are raised to 60");
        equal(300_000L, AutoSaveService.intervalMillisFromConfig(300), "300 seconds stays 300");

        Player fresh = autoSavePlayer(1);
        fresh.lastSavedAt = 0;
        online.add(fresh);
        clock[0] = 299_000L;
        equal(0, service.sweep(), "player is not saved one second before the interval");
        clock[0] = 300_000L;
        equal(1, service.sweep(), "player is queued exactly at the interval");
        equal(1, queued.size(), "exactly one task is queued");
        queued.remove(0).run();
        equal(1, saveCalls.get(), "queued task performs the save");
        equal(300_000L, fresh.lastSavedAt, "successful save stamps the current time");
        clock[0] = 599_000L;
        equal(0, service.sweep(), "saved player is not queued again before the next interval");

        saverResult.set(false);
        clock[0] = 600_000L;
        equal(1, service.sweep(), "failed save is queued at the next interval");
        queued.remove(0).run();
        equal(330_000L, fresh.lastSavedAt,
                "failed save retries 30 seconds later instead of waiting the full interval");
        clock[0] = 629_000L;
        equal(0, service.sweep(), "retry waits until 30 seconds have passed");
        clock[0] = 630_000L;
        saverResult.set(true);
        equal(1, service.sweep(), "failed save is retried after 30 seconds");
        queued.remove(0).run();
        equal(630_000L, fresh.lastSavedAt, "successful retry stamps the current time");

        online.clear();
        queued.clear();
        for (int i = 0; i < 12; i++) {
            Player many = autoSavePlayer(100 + i);
            many.lastSavedAt = 0;
            online.add(many);
        }
        clock[0] = 1_000_000L;
        equal(5, service.sweep(), "one sweep queues at most five players");
        equal(5, queued.size(), "sweep does not over-queue");
        queued.clear();
        equal(5, service.sweep(), "second sweep picks up the next five");
        queued.clear();
        equal(2, service.sweep(), "third sweep picks up the remaining two");
        queued.clear();
        equal(0, service.sweep(), "nothing left to queue");

        Player disposing = autoSavePlayer(200);
        disposing.lastSavedAt = 0;
        disposing.beforeDispose = true;
        online.clear();
        online.add(disposing);
        equal(0, service.sweep(), "player being disposed is skipped");

        online.clear();
        Player rejectQueued = autoSavePlayer(201);
        rejectQueued.lastSavedAt = 0;
        online.add(rejectQueued);
        AutoSaveService rejecting = new AutoSaveService(
                () -> new ArrayList<>(online),
                (player, task) -> false,
                player -> {
                    saveCalls.incrementAndGet();
                    return true;
                },
                () -> clock[0],
                300_000L);
        equal(0, rejecting.sweep(), "rejected dispatch is not counted");
        equal(0L, rejectQueued.lastSavedAt, "rejected dispatch restores the previous timestamp");

        boolean previousMaintenance = Maintenance.isRunning;
        Maintenance.isRunning = true;
        try {
            equal(0, service.sweep(), "maintenance suspends autosave");
        } finally {
            Maintenance.isRunning = previousMaintenance;
        }

        AutoSaveService disabled = new AutoSaveService(() -> List.of(fresh),
                (player, task) -> {
                    queued.add(task);
                    return true;
                },
                player -> true, () -> clock[0], 0L);
        check(!disabled.isEnabled(), "zero interval is disabled");
        equal(0, disabled.sweep(), "disabled autosave never queues");
        check(!disabled.requestNow(fresh), "disabled autosave refuses immediate saves");
    }

    private static Player autoSavePlayer(long id) {
        Player player = new Player();
        player.id = id;
        player.name = "AutoSave" + id;
        player.isPlayer = true;
        player.idMark.setLoadedAllDataPlayer(true);
        player.location.x = 100;
        player.location.y = 100;
        return player;
    }

    private static void testSavePositionResolution() {
        Player online = autoSavePlayer(300);
        online.isOffline = false;
        online.beforeDispose = false;
        online.gender = ConstPlayer.NAMEC;
        online.mapIdBeforeLogout = 5;
        int[] onlinePosition = PlayerDAO.resolveSavePosition(online);
        equal(ConstPlayer.NAMEC + 21, onlinePosition[0], "online player is saved at home map");
        equal(300, onlinePosition[1], "online player home X");
        equal(336, onlinePosition[2], "online player home Y");

        Player dead = autoSavePlayer(301);
        dead.isOffline = true;
        dead.beforeDispose = true;
        dead.gender = ConstPlayer.XAYDA;
        dead.mapIdBeforeLogout = 5;
        dead.nPoint.hp = 0;
        int[] deadPosition = PlayerDAO.resolveSavePosition(dead);
        equal(ConstPlayer.XAYDA + 21, deadPosition[0], "dead player is saved at home map");

        map.Map field = new map.Map(45, "SavePosMap", (byte) 0, (byte) 1, (byte) 1, (byte) 0, (byte) 0,
                new int[1][1], new int[0], 1, 15, new ArrayList<>());
        Manager.MAPS.add(field);
        try {
            Player offline = autoSavePlayer(302);
            offline.isOffline = true;
            offline.beforeDispose = true;
            offline.gender = ConstPlayer.TRAI_DAT;
            offline.mapIdBeforeLogout = 45;
            offline.location.x = 700;
            offline.location.y = 400;
            offline.nPoint.hp = 1_000;
            int[] offlinePosition = PlayerDAO.resolveSavePosition(offline);
            equal(45, offlinePosition[0], "offline player keeps the map recorded at logout");
            equal(700, offlinePosition[1], "offline player keeps X");
            equal(400, offlinePosition[2], "offline player keeps Y");

            Player offlinePvp = autoSavePlayer(303);
            offlinePvp.isOffline = true;
            offlinePvp.beforeDispose = true;
            offlinePvp.gender = ConstPlayer.TRAI_DAT;
            offlinePvp.mapIdBeforeLogout = 87;
            offlinePvp.location.x = 700;
            offlinePvp.location.y = 400;
            int[] pvpPosition = PlayerDAO.resolveSavePosition(offlinePvp);
            equal(ConstPlayer.TRAI_DAT + 21, pvpPosition[0],
                    "offline player in Black Ball War is saved at home instead");
        } finally {
            Manager.MAPS.remove(field);
        }
    }

    private static void testInternalTaskMessage() {
        AtomicInteger ran = new AtomicInteger();
        InternalTaskMessage task = new InternalTaskMessage(ran::incrementAndGet);
        check(task instanceof Message, "internal task is a message");
        try {
            java.lang.reflect.Method run = InternalTaskMessage.class.getDeclaredMethod("run");
            run.setAccessible(true);
            run.invoke(task);
            equal(1, ran.get(), "internal task runs its payload");
            InternalTaskMessage failing = new InternalTaskMessage(() -> {
                throw new IllegalStateException("boom");
            });
            run.invoke(failing);
            check(true, "internal task swallows its own failure so the packet loop survives");
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("internal task reflection failed", e);
        }
    }

    private static void testDaMaiMapEntryPolicy() {
        check(!MapEntryPolicy.canEnter(5, DaMaiDropPolicy.MAP_ID, 79_999_999_999L),
                "Mỏ Đá rejects players one power below the requirement");
        check(MapEntryPolicy.canEnter(5, DaMaiDropPolicy.MAP_ID, 80_000_000_000L),
                "Mỏ Đá accepts players at the exact power requirement");
        check(MapEntryPolicy.canEnter(5, 163, 0), "other maps keep their existing entry requirement");
        check(MapEntryPolicy.canEnter(DaMaiDropPolicy.MAP_ID, 5, 0),
                "players can leave Mỏ Đá after dropping below the power requirement");
        check(MapEntryPolicy.canEnter(DaMaiDropPolicy.MAP_ID, DaMaiDropPolicy.MAP_ID, 0),
                "players already inside can change zones after dropping below the requirement");

        Player master = new Player();
        master.nPoint.power = MapEntryPolicy.MIN_DA_MAI_POWER;
        Pet pet = new Pet(master);
        pet.nPoint.power = 0;
        equal(MapEntryPolicy.MIN_DA_MAI_POWER, MapEntryPolicy.getEffectivePower(pet),
                "pet map entry uses its owner's power so it follows the owner");
    }

    private static void testVipStoneShopPurchase() {
        ItemTemplate goldBarTemplate = Manager.ITEM_TEMPLATES.get(NangCapDeTuVoCucHacThan.THOI_VANG_ID);
        short previousGoldBarIcon = goldBarTemplate.iconID;
        goldBarTemplate.iconID = 4028;
        try {
            shop.Shop shopVip = new shop.Shop();
            shopVip.tagName = "SHOP_VIP";
            shopVip.typeShop = 3;
            shop.TabShop materialsTab = new shop.TabShop();
            materialsTab.shop = shopVip;
            materialsTab.id = 58;
            materialsTab.name = "Nguyên liệu";
            shop.ItemShop stoneListing = new shop.ItemShop();
            stoneListing.tabShop = materialsTab;
            stoneListing.temp = Manager.ITEM_TEMPLATES.get(NangCapDeTuVoCucHacThan.DA_MAI_ID);
            stoneListing.typeSell = 1;
            stoneListing.cost = NangCapDeTuVoCucHacThan.SHOP_DA_MAI_THOI_VANG_COST;
            stoneListing.iconSpec = 4028;
            materialsTab.itemShops.add(stoneListing);
            shopVip.tabShops.add(materialsTab);

            Player buyer = new Player();
            buyer.isPlayer = true;
            for (int i = 0; i < 10; i++) {
                buyer.inventory.itemsBag.add(new Item());
            }
            Item firstGoldStack = shopTestItem(NangCapDeTuVoCucHacThan.THOI_VANG_ID);
            firstGoldStack.quantity = 600;
            Item noTradeGoldStack = shopTestItem(NangCapDeTuVoCucHacThan.THOI_VANG_ID, 30, 0);
            noTradeGoldStack.quantity = 400;
            buyer.inventory.itemsBag.add(firstGoldStack);
            buyer.inventory.itemsBag.add(noTradeGoldStack);
            buyer.idMark.setShopOpen(shopVip);

            equal((short) NangCapDeTuVoCucHacThan.THOI_VANG_ID,
                    services.ItemService.gI().getItemIdByIcon((short) stoneListing.iconSpec),
                    "VIP stone shop price icon resolves to Thỏi vàng item 457");
            shop.ShopService.gI().buyItem(buyer, NangCapDeTuVoCucHacThan.DA_MAI_ID);
            equal(0L, buyer.inventory.itemsBag.stream()
                    .filter(item -> item != null && item.isNotNullItem()
                            && item.template.id == NangCapDeTuVoCucHacThan.THOI_VANG_ID)
                    .mapToLong(item -> item.quantity).sum(),
                    "one stone purchase deducts exactly 1,000 Thỏi vàng across stacks");
            equal(1L, buyer.inventory.itemsBag.stream()
                    .filter(item -> item != null && item.isNotNullItem()
                            && item.template.id == NangCapDeTuVoCucHacThan.DA_MAI_ID)
                    .mapToLong(item -> item.quantity).sum(),
                    "successful VIP shop purchase adds one Đá mài");

            Player shortBuyer = new Player();
            shortBuyer.isPlayer = true;
            for (int i = 0; i < 10; i++) {
                shortBuyer.inventory.itemsBag.add(new Item());
            }
            Item shortGoldStack = shopTestItem(NangCapDeTuVoCucHacThan.THOI_VANG_ID);
            shortGoldStack.quantity = 999;
            shortBuyer.inventory.itemsBag.add(shortGoldStack);
            shortBuyer.idMark.setShopOpen(shopVip);
            shop.ShopService.gI().buyItem(shortBuyer, NangCapDeTuVoCucHacThan.DA_MAI_ID);
            equal(999, shortGoldStack.quantity, "failed purchase preserves insufficient Thỏi vàng");
            check(shortBuyer.inventory.itemsBag.stream().noneMatch(item -> item != null && item.isNotNullItem()
                            && item.template.id == NangCapDeTuVoCucHacThan.DA_MAI_ID),
                    "failed VIP shop purchase does not grant Đá mài");
        } finally {
            goldBarTemplate.iconID = previousGoldBarIcon;
        }
    }

    private static void testServerAdminControlPanel() throws Exception {
        byte previousExpRate = Manager.RATE_EXP_SERVER;
        try {
            List<String> popupNotices = new ArrayList<>();
            List<String> marqueeNotices = new ArrayList<>();
            List<String> maintenanceNotices = new ArrayList<>();
            AtomicInteger shutdownCalls = new AtomicInteger();
            AtomicLong fakeClock = new AtomicLong(1_000_000L);
            AtomicInteger expHolder = new AtomicInteger(1);

            Maintenance testMaintenance = Maintenance.createForTest(
                    fakeClock::get,
                    ms -> fakeClock.addAndGet(ms),
                    maintenanceNotices::add,
                    shutdownCalls::incrementAndGet);

            ServerAdminControl control = new ServerAdminControl(
                    () -> 12,
                    () -> 15,
                    expHolder::get,
                    expHolder::set,
                    popupNotices::add,
                    marqueeNotices::add,
                    testMaintenance);

            check(!control.sendServerNotice(null, NoticeMode.POPUP_AND_MARQUEE),
                    "Null notice must be rejected");
            check(!control.sendServerNotice("   ", NoticeMode.POPUP_AND_MARQUEE),
                    "Blank notice must be rejected");
            check(!control.sendServerNotice("a".repeat(ServerAdminControl.MAX_NOTICE_LENGTH + 1), NoticeMode.POPUP_ONLY),
                    "Over-length notice must be rejected");
            check(popupNotices.isEmpty() && marqueeNotices.isEmpty(),
                    "Rejected notices must not broadcast");

            check(control.sendServerNotice("  Bao tri dinh ky  ", NoticeMode.POPUP_AND_MARQUEE),
                    "Valid notice in dual mode must succeed");
            check(control.sendServerNotice("Chi popup", NoticeMode.POPUP_ONLY),
                    "Popup-only notice must succeed");
            check(control.sendServerNotice("Chi chu chay", NoticeMode.MARQUEE_ONLY),
                    "Marquee-only notice must succeed");
            check(control.sendServerNotice("Mac dinh", null),
                    "Null NoticeMode should default to sending notice cleanly");
            equal(3, popupNotices.size(), "Popup channel should receive 3 broadcasts");
            equal(3, marqueeNotices.size(), "Marquee channel should receive 3 broadcasts");
            equal("Bao tri dinh ky", popupNotices.get(0), "Trimmed notice must reach popup");
            equal("Chi chu chay", marqueeNotices.get(1), "Marquee-only text must reach marquee");

            check(!control.updateExpRate(0, true), "EXP rate 0 must be rejected");
            check(!control.updateExpRate(-5, true), "Negative EXP rate must be rejected");
            check(!control.updateExpRate(101, true), "EXP rate > 100 must be rejected");
            equal(1, expHolder.get(), "Rejected EXP update must keep previous value");

            check(control.updateExpRate(10, true), "Valid EXP rate 10 with announce must succeed");
            equal(10, expHolder.get(), "EXP writer should receive 10");
            check(popupNotices.stream().anyMatch(msg -> msg.contains("x10")),
                    "Announced EXP change should broadcast x10 to popup");

            int popupCountBeforeSilent = popupNotices.size();
            check(control.updateExpRate(100, false), "EXP rate 100 without announce must succeed");
            equal(100, expHolder.get(), "EXP writer should receive 100");
            equal(popupCountBeforeSilent, popupNotices.size(),
                    "Silent EXP update must not broadcast announcement");

            Manager.RATE_EXP_SERVER = 2;
            check(ServerAdminControl.DEFAULT.updateExpRate(5, false),
                    "Default admin control should update Manager.RATE_EXP_SERVER");
            equal((byte) 5, Manager.RATE_EXP_SERVER, "Manager.RATE_EXP_SERVER should update live to 5");

            check(!control.scheduleMaintenance(0), "0-second maintenance schedule must fail");
            check(!control.scheduleMaintenance(-1), "Negative maintenance schedule must fail");
            check(!control.scheduleMaintenance(ServerAdminControl.MAX_MAINTENANCE_SECONDS + 1),
                    "Over-max maintenance schedule must fail");

            ServerStatusSnapshot idleSnapshot = control.snapshot();
            equal(12, idleSnapshot.onlinePlayers(), "Snapshot should report online player count");
            equal(15, idleSnapshot.sessions(), "Snapshot should report active session count");
            equal(100, idleSnapshot.expRate(), "Snapshot should report current EXP rate");
            check(!idleSnapshot.countingDown() && !idleSnapshot.running(),
                    "Snapshot should report idle maintenance before scheduling");

            check(control.scheduleMaintenance(30), "30-second maintenance schedule should start");
            check(!control.scheduleMaintenance(15), "Duplicate maintenance schedule while active must fail");

            long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.SECONDS.toNanos(5);
            while (shutdownCalls.get() == 0 && System.nanoTime() < deadline) {
                Thread.sleep(10L);
            }
            equal(1, shutdownCalls.get(), "Scheduled maintenance must invoke shutdown exactly once");
            check(!maintenanceNotices.isEmpty(), "Scheduled maintenance should broadcast countdown message");

            AtomicInteger immediateShutdownCalls = new AtomicInteger();
            Maintenance immediateMaintenance = Maintenance.createForTest(
                    fakeClock::get,
                    ms -> fakeClock.addAndGet(ms),
                    msg -> { },
                    immediateShutdownCalls::incrementAndGet);
            ServerAdminControl immediateControl = new ServerAdminControl(
                    () -> 0,
                    () -> 0,
                    () -> 1,
                    rate -> { },
                    msg -> { },
                    msg -> { },
                    immediateMaintenance);
            immediateControl.maintainImmediately();
            equal(1, immediateShutdownCalls.get(), "Immediate maintenance must invoke shutdown once");

            ServerControlFrame.launchIfDesktopSupported();
            ServerControlFrame.disposeIfOpen();
        } finally {
            ServerControlFrame.disposeIfOpen();
            Manager.RATE_EXP_SERVER = previousExpRate;
        }
    }

    private static void testBossPrepareBomAndMobDeathOnce() throws Exception {
        ensureDummySkillClasses();
        Boss testBoss = null;
        map.Map testMap = new map.Map(0, "BomMap", (byte) 0, (byte) 1, (byte) 1, (byte) 0, (byte) 0,
                new int[1][1], new int[0], 1, 15, new ArrayList<>());
        Zone testZone = testMap.zones.get(0);
        Manager.MAPS.add(testMap);
        try (ServerSocket listener = new ServerSocket(0);
             Socket client = new Socket("127.0.0.1", listener.getLocalPort());
             Socket accepted = listener.accept()) {
            List<Message> outbound = new ArrayList<>();
            MySession session = new MySession(client) {
                @Override
                public void sendMessage(Message msg) {
                    outbound.add(new Message(msg.command, msg.getData()));
                }
            };

            Player observer = new Player();
            observer.id = 9901;
            observer.isPlayer = true;
            observer.name = "ObserverBom";
            observer.setSession(session);
            observer.nPoint.hpg = 500_000;
            observer.nPoint.hpMax = 500_000;
            observer.nPoint.hp = 500_000;
            observer.zone = testZone;
            testZone.addPlayer(observer);

            Mob targetMob = new Mob();
            targetMob.id = 1;
            targetMob.zone = testZone;
            targetMob.point.maxHp = 1000;
            targetMob.point.hp = 1000;
            targetMob.status = 5;
            testZone.mobs.add(targetMob);

            BossData data = new BossData("TestBomBoss", ConstPlayer.XAYDA,
                    new short[]{1, 2, 3, -1, -1, -1}, 1000, new int[]{10_000},
                    new int[]{0}, new int[][]{{Skill.DRAGON, 1, 100}},
                    new String[]{}, new String[]{}, new String[]{}, 0);
            AtomicInteger bossDieCount = new AtomicInteger();
            testBoss = new Boss(-99001, data) {
                @Override
                public void setDie(Player plAtt) {
                    this.nPoint.hp = 0;
                }

                @Override
                public void die(Player plKill) {
                    bossDieCount.incrementAndGet();
                    this.changeStatus(BossStatus.DIE);
                }

                @Override
                public void active() {
                }

                @Override
                public void checkPlayerDie(Player player) {
                }
            };
            testBoss.zone = testZone;
            testBoss.bossStatus = BossStatus.ACTIVE;
            testBoss.nPoint.hpMax = 10_000;
            testBoss.nPoint.hp = 10_000;
            testZone.addPlayer(testBoss);

            long t0 = System.currentTimeMillis();
            testBoss.setBom(null);
            check(testBoss.prepareBom, "setBom enters non-blocking prepareBom state");
            equal((byte) 1, (byte) (testBoss.nPoint.hp == 1 ? 1 : 0), "setBom reduces boss HP to 1");
            check(!testBoss.stepPrepareBom(t0 + 1000L), "prepareBom does not explode before 2500ms");
            check(testBoss.prepareBom && bossDieCount.get() == 0, "boss waits cleanly in update loop");

            check(testBoss.stepPrepareBom(t0 + 2600L), "prepareBom explodes at >= 2500ms");
            check(!testBoss.prepareBom, "prepareBom resets after explosion");
            equal(1, bossDieCount.get(), "boss dies once upon self-destruct");
            check(testBoss.isDie(), "boss marked dead");
            check(observer.nPoint.hp < 500_000, "self-destruct deals AoE damage to players in zone");

            // Leaving map mid-countdown cancels pending explosion cleanly
            testBoss.bossStatus = BossStatus.ACTIVE;
            testBoss.nPoint.hp = 10_000;
            testBoss.setBom(null);
            testBoss.bossStatus = BossStatus.LEAVE_MAP;
            check(!testBoss.stepPrepareBom(System.currentTimeMillis() + 5000L),
                    "leaving map cancels pending prepareBom without dying");
            check(!testBoss.prepareBom, "prepareBom cleared after leaveMap cancel");
            equal(1, bossDieCount.get(), "cancelled prepareBom must not trigger die()");

            // MobEffectSkill removes blind only while blinded, never spamming on repeated ticks
            Mob effectMob = new Mob();
            effectMob.id = 2;
            effectMob.zone = testZone;
            effectMob.point.maxHp = 500;
            effectMob.point.hp = 500;
            outbound.clear();
            MobEffectSkill effectSkill = effectMob.effectSkill;
            effectSkill.update();
            equal(0L, outbound.stream().filter(m -> m.command == -124).count(),
                    "unblinded mob must not emit blind-clear packets");
            effectSkill.setStartBlindDCTT(System.currentTimeMillis(), 60_000);
            effectMob.point.hp = 0; // mob dies while blinded
            effectSkill.update();
            check(!effectSkill.isBlindDCTT, "dead mob clears blind flag");
            long clearPacketsFirst = outbound.stream().filter(m -> m.command == -124).count();
            equal(1L, clearPacketsFirst, "blind clear packet sent once when mob dies");
            effectSkill.update();
            equal(clearPacketsFirst, outbound.stream().filter(m -> m.command == -124).count(),
                    "repeated update on dead mob must not re-send blind clear packet");

            // RobotBaoVe & VuaBachTuoc emit death packet once per death and reset on respawn
            Mob rbTemplate = new Mob();
            rbTemplate.id = 3;
            rbTemplate.zone = testZone;
            rbTemplate.point.maxHp = 1000;
            RobotBaoVe robot = new RobotBaoVe(rbTemplate);
            robot.zone = testZone;
            robot.point.hp = 0;
            outbound.clear();
            robot.update();
            robot.update();
            equal(1L, outbound.stream().filter(m -> m.command == 102).count(),
                    "RobotBaoVe sends death notification once while dead");
            robot.point.hp = 500;
            robot.lastBigBossAttackTime = System.currentTimeMillis();
            robot.update(); // alive resets deathNotified
            robot.point.hp = 0;
            robot.update();
            equal(2L, outbound.stream().filter(m -> m.command == 102).count(),
                    "RobotBaoVe sends death notification again after respawn then death");

            Mob vbtTemplate = new Mob();
            vbtTemplate.id = 4;
            vbtTemplate.zone = testZone;
            vbtTemplate.point.maxHp = 1000;
            VuaBachTuoc vbt = new VuaBachTuoc(vbtTemplate);
            vbt.zone = testZone;
            vbt.point.hp = 0;
            outbound.clear();
            vbt.update();
            vbt.update();
            equal(1L, outbound.stream().filter(m -> m.command == 102).count(),
                    "VuaBachTuoc sends death notification once while dead");
            vbt.point.hp = 500;
            vbt.lastBigBossAttackTime = System.currentTimeMillis();
            vbt.update();
            vbt.point.hp = 0;
            vbt.update();
            equal(2L, outbound.stream().filter(m -> m.command == 102).count(),
                    "VuaBachTuoc resets flag on respawn and notifies next death once");
        } finally {
            if (testBoss != null) {
                BossManager.gI().removeBoss(testBoss);
            }
            Manager.MAPS.remove(testMap);
        }
    }

    private static void testShenronWishFlowAndRewards() throws IOException {
        ensureDummySkillClasses();
        Manager.ITEM_TEMPLATES.clear();
        Manager.ITEM_OPTION_TEMPLATES.clear();
        for (int i = 0; i <= 80; i++) {
            ItemOptionTemplate opt = new ItemOptionTemplate();
            opt.id = i;
            opt.name = "Opt#" + i;
            opt.type = 0;
            Manager.ITEM_OPTION_TEMPLATES.add(opt);
        }
        ItemTemplate pantsTemplate = new ItemTemplate();
        pantsTemplate.id = 100;
        pantsTemplate.name = "Quan Test";
        pantsTemplate.type = 1;
        pantsTemplate.gender = 0;
        Manager.ITEM_TEMPLATES.add(pantsTemplate);

        map.Map testMap = new map.Map(0, "LangAruWish", (byte) 0, (byte) 1, (byte) 1, (byte) 0, (byte) 0,
                new int[1][1], new int[0], 1, 15, new ArrayList<>());
        Zone testZone = testMap.zones.get(0);
        Manager.MAPS.add(testMap);

        try (ServerSocket listener = new ServerSocket(0);
             Socket client = new Socket("127.0.0.1", listener.getLocalPort());
             Socket accepted = listener.accept()) {
            List<Message> outbound = new ArrayList<>();
            MySession session = new MySession(client) {
                @Override
                public void sendMessage(Message msg) {
                    outbound.add(new Message(msg.command, msg.getData()));
                }
            };

            Player summoner = new Player();
            summoner.id = 9911;
            summoner.isPlayer = true;
            summoner.name = "WishMaker";
            summoner.gender = ConstPlayer.TRAI_DAT;
            summoner.setSession(session);
            summoner.zone = testZone;
            testZone.addPlayer(summoner);
            while (summoner.inventory.itemsBody.size() < 8) {
                summoner.inventory.itemsBody.add(ItemService.gI().createItemNull());
            }

            Player intruder = new Player();
            intruder.id = 9912;
            intruder.isPlayer = true;
            intruder.name = "Intruder";
            intruder.setSession(session);

            // 1. Page cycle 1 -> 2 -> 3 -> 1
            SummonDragon sd = SummonDragon.createForTest();
            sd.prepareActiveWishForTest(summoner, (byte) 1, ConstNpc.SHENRON_1_1);
            sd.handleWishMenuSelection(summoner, ConstNpc.SHENRON_1_1,
                    SummonDragon.SHENRON_1_STAR_WISHES_1.length - 1);
            equal(ConstNpc.SHENRON_1_2, summoner.idMark.getIndexMenu(), "Page 1 advances to page 2");
            sd.handleWishMenuSelection(summoner, ConstNpc.SHENRON_1_2,
                    SummonDragon.SHENRON_1_STAR_WISHES_2.length - 1);
            equal(ConstNpc.SHENRON_1_3, summoner.idMark.getIndexMenu(), "Page 2 advances to page 3");
            sd.handleWishMenuSelection(summoner, ConstNpc.SHENRON_1_3,
                    SummonDragon.SHENRON_1_STAR_WISHES_3.length - 1);
            equal(ConstNpc.SHENRON_1_1, summoner.idMark.getIndexMenu(), "Page 3 loops back to page 1");

            Pet vip = new Pet(summoner);
            vip.typePet = Pet.TYPE_VIP;
            vip.nPoint.power = 1_500_000L;
            vip.playerSkill.skills = PetService.createVipPetSkills();
            summoner.pet = vip;
            sd.showConfirmShenron(summoner, ConstNpc.SHENRON_1_1, (byte) 3);
            sd.confirmWish(summoner);
            check(sd.isShenronAppear(), "locked VIP slots must not waste a dragon wish");
            services.shenron.Shenron_Event event = new services.shenron.Shenron_Event();
            event.setPlayer(summoner);
            event.setZone(testZone);
            summoner.idMark.setShenronType(0);
            event.select = 0;
            event.confirmWish();
            check(!event.shenronLeave, "event dragon keeps the wish when VIP skills are fixed");
            summoner.pet = null;

            // 2. +10B gold adds safely without overwriting existing gold, and clamps at 200B
            summoner.inventory.gold = 5_000_000_000L;
            sd.showConfirmShenron(summoner, ConstNpc.SHENRON_1_1, (byte) 0);
            sd.confirmWish(intruder); // wrong confirmer must be ignored
            equal(5_000_000_000L, summoner.inventory.gold, "Intruder confirmWish must not mutate summoner gold");
            check(sd.isShenronAppear(), "Intruder confirmWish keeps Shenron active");
            sd.confirmWish(summoner);
            equal(15_000_000_000L, summoner.inventory.gold, "Page 1 gold wish adds +10B to existing gold");
            check(!sd.isShenronAppear(), "Completed wish closes Shenron");

            summoner.inventory.gold = Inventory.LIMIT_GOLD - 2_000_000_000L;
            sd.prepareActiveWishForTest(summoner, (byte) 1, ConstNpc.SHENRON_1_1);
            sd.showConfirmShenron(summoner, ConstNpc.SHENRON_1_1, (byte) 0);
            sd.confirmWish(summoner);
            equal(Inventory.LIMIT_GOLD, summoner.inventory.gold, "+10B wish clamps cleanly at 200B LIMIT_GOLD");

            // 3. 2-star & 3-star gold wishes add 200M / 20M instead of jumping to LIMIT_GOLD
            summoner.inventory.gold = 1_900_000_000L;
            sd.prepareActiveWishForTest(summoner, (byte) 2, ConstNpc.SHENRON_2);
            sd.showConfirmShenron(summoner, ConstNpc.SHENRON_2, (byte) 2);
            sd.confirmWish(summoner);
            equal(2_100_000_000L, summoner.inventory.gold,
                    "2-star gold wish adds +200M cleanly without jumping to LIMIT_GOLD");

            summoner.inventory.gold = 1_990_000_000L;
            sd.prepareActiveWishForTest(summoner, (byte) 3, ConstNpc.SHENRON_3);
            sd.showConfirmShenron(summoner, ConstNpc.SHENRON_3, (byte) 2);
            sd.confirmWish(summoner);
            equal(2_010_000_000L, summoner.inventory.gold,
                    "3-star gold wish adds +20M cleanly without jumping to LIMIT_GOLD");

            // 4. Page 3 upgrades player pant + pet pant, rejects when pet missing
            sd.prepareActiveWishForTest(summoner, (byte) 1, ConstNpc.SHENRON_1_3);
            sd.showConfirmShenron(summoner, ConstNpc.SHENRON_1_3, (byte) 1); // pet missing
            sd.confirmWish(summoner);
            check(sd.isShenronAppear(), "Missing pet rejects wish and keeps Shenron open");

            Item playerPants = new Item();
            playerPants.template = pantsTemplate;
            playerPants.quantity = 1;
            playerPants.itemOptions.add(new Item.ItemOption(22, 100)); // +100 HP -> 110
            playerPants.itemOptions.add(new Item.ItemOption(72, 2));   // level 2 -> 3
            summoner.inventory.itemsBody.set(1, playerPants);
            sd.showConfirmShenron(summoner, ConstNpc.SHENRON_1_3, (byte) 0);
            sd.confirmWish(summoner);
            equal(110, playerPants.itemOptions.get(0).param, "Page 3 pant wish boosts upgradable stat by 10%");
            equal(3, playerPants.itemOptions.get(1).param, "Page 3 pant wish increments upgrade level option 72");
            check(!sd.isShenronAppear(), "Successful page 3 pant wish finishes Shenron");

            Pet pet = new Pet(summoner);
            pet.id = -summoner.id;
            while (pet.inventory.itemsBody.size() < 8) {
                pet.inventory.itemsBody.add(ItemService.gI().createItemNull());
            }
            Item petPants = new Item();
            petPants.template = pantsTemplate;
            petPants.quantity = 1;
            petPants.itemOptions.add(new Item.ItemOption(23, 200)); // +200 KI -> 220
            pet.inventory.itemsBody.set(1, petPants);
            summoner.pet = pet;
            sd.prepareActiveWishForTest(summoner, (byte) 1, ConstNpc.SHENRON_1_3);
            sd.showConfirmShenron(summoner, ConstNpc.SHENRON_1_3, (byte) 1);
            sd.confirmWish(summoner);
            equal(220, petPants.itemOptions.get(0).param, "Page 3 pet pant wish boosts pet pant stat by 10%");
            equal(1, petPants.itemOptions.stream().filter(o -> o.optionTemplate.id == 72 && o.param == 1).count(),
                    "Pet pant receives level 1 option 72");
        } finally {
            Manager.MAPS.remove(testMap);
            Manager.ITEM_TEMPLATES.clear();
            Manager.ITEM_OPTION_TEMPLATES.clear();
        }
    }

    private static void testTournamentRealTimeAndRewards() throws IOException {
        equal(180, WorldMartialArtsTournament.computeRemainingSeconds(0L), "Elapsed 0ms -> 180s left");
        equal(90, WorldMartialArtsTournament.computeRemainingSeconds(90_000L), "Elapsed 90000ms -> 90s left");
        equal(1, WorldMartialArtsTournament.computeRemainingSeconds(179_001L), "Elapsed 179001ms -> 1s ceiling");
        equal(0, WorldMartialArtsTournament.computeRemainingSeconds(180_000L), "Elapsed 180000ms -> 0s left");
        equal(0, WorldMartialArtsTournament.computeRemainingSeconds(240_000L), "Overdue elapsed -> clamped 0s");

        try (ServerSocket listener = new ServerSocket(0);
             Socket client = new Socket("127.0.0.1", listener.getLocalPort());
             Socket accepted = listener.accept()) {
            List<Message> outbound = new ArrayList<>();
            MySession session = new MySession(client) {
                @Override
                public void sendMessage(Message msg) {
                    outbound.add(new Message(msg.command, msg.getData()));
                }
            };

            // Verify all 5 tournament ranks award configured gem/gold once, never twice
            for (int rank = 0; rank < ConstTournament.tournamentNames.length; rank++) {
                Player winner = new Player();
                winner.id = 9920 + rank;
                winner.isPlayer = true;
                winner.name = "Winner" + rank;
                winner.setSession(session);
                Player loser = new Player();
                loser.id = 9930 + rank;
                loser.isPlayer = true;
                loser.name = "Loser" + rank;
                loser.setSession(session);

                int gem = ConstTournament.tournamentGems[rank];
                int gold = ConstTournament.tournamentGolds[rank];
                WorldMartialArtsTournament match = WorldMartialArtsTournament.createForTest(
                        winner, loser, null, gem, gold);
                match.plWin = winner;
                match.plLose = loser;
                match.typeEnd = 2;

                match.finish();
                match.finish(); // duplicate finish call must be ignored
                equal(gold, winner.inventory.gold, "Rank " + rank + " grants configured gold reward once");
                equal(gem, winner.inventory.gem, "Rank " + rank + " grants configured gem reward once");
                WorldMartialArtsTournamentManager.gI().listWait.remove(Long.valueOf(winner.id));
            }
        }
    }

    private static void testTreasureUnderSeaBossStats() {
        check(!TreasureUnderSea.isValidLevel(0), "Level 0 rejected");
        check(!TreasureUnderSea.isValidLevel(-1), "Negative level rejected");
        check(!TreasureUnderSea.isValidLevel(111), "Level 111 rejected");
        check(TreasureUnderSea.isValidLevel(1) && TreasureUnderSea.isValidLevel(110), "Levels 1..110 accepted");

        throwsType(IllegalArgumentException.class, () -> TreasureUnderSea.calculateBossMaxHealth(0),
                "Out-of-range level throws on boss HP");
        throwsType(IllegalArgumentException.class, () -> TreasureUnderSea.calculateBossDamage(111),
                "Out-of-range level throws on boss damage");

        equal(200_000_000, TreasureUnderSea.calculateBossMaxHealth(1), "Level 1 boss HP = 200M");
        equal(200_000, TreasureUnderSea.calculateBossDamage(1), "Level 1 boss damage = 200K");

        equal(2_000_000_000, TreasureUnderSea.calculateBossMaxHealth(10), "Level 10 boss HP = 2B");
        equal(2_000_000, TreasureUnderSea.calculateBossDamage(10), "Level 10 boss damage = 2M");

        equal(2_000_000_000, TreasureUnderSea.calculateBossMaxHealth(11), "Level 11 boss HP capped at 2B");
        equal(2_200_000, TreasureUnderSea.calculateBossDamage(11), "Level 11 boss damage scales smoothly");

        equal(2_000_000_000, TreasureUnderSea.calculateBossMaxHealth(110), "Level 110 boss HP capped at 2B (no overflow)");
        equal(22_000_000, TreasureUnderSea.calculateBossDamage(110), "Level 110 boss damage = 22M");
        equal(25_833_500, TreasureUnderSea.calculateMobStat(110, 4697L, 50),
                "Level 110 mob HP computes exact product without overflow");
        equal(2_000_000_000, TreasureUnderSea.calculateMobStat(110, 3107L * 50L, 150),
                "High multiplier level 110 mob stat caps cleanly at 2B without negative wrap");
    }

    private static void testItemBodyToBoxAndEnemyList() throws IOException {
        ensureDummySkillClasses();
        Manager.ITEM_TEMPLATES.clear();
        ItemTemplate gear = new ItemTemplate();
        gear.id = 200;
        gear.name = "Ao Test";
        gear.type = 0;
        gear.part = 1;
        Manager.ITEM_TEMPLATES.add(gear);

        try (ServerSocket listener = new ServerSocket(0);
             Socket client = new Socket("127.0.0.1", listener.getLocalPort());
             Socket accepted = listener.accept()) {
            List<Message> outbound = new ArrayList<>();
            MySession session = new MySession(client) {
                @Override
                public void sendMessage(Message msg) {
                    outbound.add(new Message(msg.command, msg.getData()));
                }
            };

            Player player = new Player();
            player.id = 9940;
            player.isPlayer = true;
            player.name = "BodyBoxTester";
            player.setSession(session);
            for (int i = 0; i < 8; i++) {
                player.inventory.itemsBody.add(ItemService.gI().createItemNull());
            }
            for (int i = 0; i < 3; i++) {
                Item filled = new Item();
                filled.template = gear;
                filled.quantity = 1;
                player.inventory.itemsBox.add(filled);
            }

            Item armor = new Item();
            armor.template = gear;
            armor.quantity = 1;
            Item accessory = new Item();
            accessory.template = gear;
            accessory.quantity = 1;
            player.inventory.itemsBody.set(0, armor);
            player.inventory.itemsBody.set(7, accessory);

            // 1. Out-of-bounds, empty slot, and full box leave items untouched
            InventoryService.gI().itemBodyToBox(player, -1);
            InventoryService.gI().itemBodyToBox(player, 8);
            InventoryService.gI().itemBodyToBox(player, 2); // null slot
            equal(2L, player.inventory.itemsBody.stream().filter(Item::isNotNullItem).count(),
                    "Invalid index or empty slot leaves body items unchanged");

            outbound.clear();
            InventoryService.gI().itemBodyToBox(player, 0); // box is full (3/3)
            equal(armor, player.inventory.itemsBody.get(0), "Full box refuses transfer and keeps body item");
            equal(3L, player.inventory.itemsBox.stream().filter(Item::isNotNullItem).count(),
                    "Full box count stays 3");

            // 2. Open box slots move first (0) and last (7) slots cleanly conserving total count
            player.inventory.itemsBox.add(ItemService.gI().createItemNull());
            player.inventory.itemsBox.add(ItemService.gI().createItemNull());
            InventoryService.gI().itemBodyToBox(player, 0);
            InventoryService.gI().itemBodyToBox(player, 7);
            check(!player.inventory.itemsBody.get(0).isNotNullItem(), "Slot 0 cleared after transfer");
            check(!player.inventory.itemsBody.get(7).isNotNullItem(), "Last slot 7 cleared after transfer");
            equal(armor, player.inventory.itemsBox.get(3), "First transferred item placed into box slot 3");
            equal(accessory, player.inventory.itemsBox.get(4), "Last transferred item placed into box slot 4");
            equal(5L, player.inventory.itemsBox.stream().filter(Item::isNotNullItem).count(),
                    "Total items conserved across body and box");

            // 3. FriendAndEnemyService.addEnemy deduplicates by enemy.id and ignores self
            Player enemyA = new Player();
            enemyA.id = 9941;
            enemyA.name = "EnemyA";
            enemyA.setSession(session);
            Player enemyB = new Player();
            enemyB.id = 9942;
            enemyB.name = "EnemyB";
            enemyB.setSession(session);
            for (int i = 0; i < 8; i++) {
                enemyA.inventory.itemsBody.add(ItemService.gI().createItemNull());
                enemyB.inventory.itemsBody.add(ItemService.gI().createItemNull());
            }

            FriendAndEnemyService.gI().addEnemy(player, player); // self ignored
            FriendAndEnemyService.gI().addEnemy(player, enemyA);
            FriendAndEnemyService.gI().addEnemy(player, enemyB);
            FriendAndEnemyService.gI().addEnemy(player, enemyA); // duplicate ignored
            equal(2, player.enemies.size(), "Enemy list keeps distinct [A, B] without duplicating A");
            equal(9941, player.enemies.get(0).id, "First enemy ID matches A");
            equal(9942, player.enemies.get(1).id, "Second enemy ID matches B");
        } finally {
            Manager.ITEM_TEMPLATES.clear();
        }
    }

    private static void testPlayerDataCodecCompatibility() {
        List<String> diagnostics = new ArrayList<>();
        long now = 1_700_000_000_000L;

        // 1. masterDoesNotAttack reads TEXT '1'/'0', 'true'/'false', Boolean, and legacy fallback cleanly
        equal(true, PlayerDataCodec.readMasterDoesNotAttack(
                singleRowResultSet(Map.of("masterDoesNotAttack", "1")), 101, diagnostics),
                "TEXT '1' masterDoesNotAttack must read true");
        equal(false, PlayerDataCodec.readMasterDoesNotAttack(
                singleRowResultSet(Map.of("masterDoesNotAttack", "0")), 101, diagnostics),
                "TEXT '0' masterDoesNotAttack must read false");
        equal(true, PlayerDataCodec.readMasterDoesNotAttack(
                singleRowResultSet(Map.of("masterDoesNotAttack", "true")), 101, diagnostics),
                "TEXT 'true' masterDoesNotAttack must read true");
        equal(true, PlayerDataCodec.readMasterDoesNotAttack(
                singleRowResultSet(Map.of("masterDoesAttack", Boolean.TRUE)), 101, diagnostics),
                "Fallback legacy column still supported only when canonical is null");
        check(diagnostics.isEmpty(), "Valid masterDoesNotAttack produces no diagnostics");

        // 2. data_item_time Bua Santa normalized at index 13; never reads/sums legacy index 25
        Player player = new Player();
        player.id = 102;
        player.itemTime.isUseBuaSanta = true;
        player.itemTime.lastTimeBuaSanta = now - (ItemTime.TIME_BUA_SANTA - 420_000L);
        String encodedTime = PlayerDataCodec.encodeItemTime(player.itemTime, now);
        JSONArray parsedTime = (JSONArray) JSONValue.parse(encodedTime);
        equal(PlayerDataCodec.ITEM_TIME_LENGTH, parsedTime.size(), "Encoded item_time has 27 slots");
        equal(420_000L, ((Number) parsedTime.get(PlayerDataCodec.INDEX_BUA_SANTA)).longValue(),
                "Bua Santa encoded at canonical index 13");
        equal(0L, ((Number) parsedTime.get(PlayerDataCodec.INDEX_LEGACY_BUA_SANTA)).longValue(),
                "Legacy index 25 written as 0");
        equal(PlayerDataCodec.ITEM_TIME_LENGTH,
                ((JSONArray) JSONValue.parse(PlayerDataCodec.defaultItemTimeJson())).size(),
                "New-player default item_time also has 27 slots");

        // Conflicting indices (idx13=120_000, idx25=900_000) keeps idx13 without adding
        parsedTime.set(PlayerDataCodec.INDEX_BUA_SANTA, 120_000);
        parsedTime.set(PlayerDataCodec.INDEX_LEGACY_BUA_SANTA, 900_000);
        ItemTime decoded = new ItemTime(player);
        PlayerDataCodec.decodeItemTime(parsedTime.toJSONString(), decoded, now, 102, diagnostics);
        check(decoded.isUseBuaSanta, "Active Bua Santa at index 13 sets flag true");
        equal(now - (ItemTime.TIME_BUA_SANTA - 120_000L), decoded.lastTimeBuaSanta,
                "Conflicting index 13 vs 25 keeps only index 13 (no sum)");

        // Legacy-only idx25=900_000 with idx13=0 stays false under canonical index 13
        parsedTime.set(PlayerDataCodec.INDEX_BUA_SANTA, 0);
        PlayerDataCodec.decodeItemTime(parsedTime.toJSONString(), decoded, now, 102, diagnostics);
        check(!decoded.isUseBuaSanta, "Expired/zero idx13 ignores stale idx25 value");

        // Expired Santa on encode serializes as 0 (not negative), and short array [5000] decodes safely
        decoded.isUseBuaSanta = true;
        decoded.lastTimeBuaSanta = now - ItemTime.TIME_BUA_SANTA - 5_000L;
        JSONArray reEncoded = (JSONArray) JSONValue.parse(PlayerDataCodec.encodeItemTime(decoded, now));
        equal(0L, ((Number) reEncoded.get(PlayerDataCodec.INDEX_BUA_SANTA)).longValue(),
                "Expired buff encodes as 0 instead of negative");
        PlayerDataCodec.decodeItemTime("[5000]", decoded, now, 102, diagnostics);
        check(decoded.isUseBoHuyet && !decoded.isUseBuaSanta, "Short item_time decodes without IndexOutOfBounds");

        // Roundtrip read -> write -> read preserves remaining duration
        String rtJson = PlayerDataCodec.encodeItemTime(player.itemTime, now);
        ItemTime rt1 = new ItemTime(player);
        PlayerDataCodec.decodeItemTime(rtJson, rt1, now, 102, diagnostics);
        String rtJson2 = PlayerDataCodec.encodeItemTime(rt1, now);
        ItemTime rt2 = new ItemTime(player);
        PlayerDataCodec.decodeItemTime(rtJson2, rt2, now, 102, diagnostics);
        equal(rt1.isUseBuaSanta, rt2.isUseBuaSanta, "Double roundtrip preserves Bua Santa active state");
        equal(rt1.lastTimeBuaSanta, rt2.lastTimeBuaSanta, "Double roundtrip preserves Bua Santa timestamp");

        // 3. data_item_event handles 0-, 6-, 16-element arrays, partial corruption, and 2-cycle roundtrip
        diagnostics.clear();
        player.itemEvent.remainingTVGSCount = 3;
        player.itemEvent.lastTVGSTime = 1_111L;
        player.itemEvent.remainingHHCount = 4;
        player.itemEvent.lastHHTime = 2_222L;
        player.itemEvent.remainingBNCount = 5;
        player.itemEvent.lastBNTime = 3_333L;
        player.itemEvent.remainingBanhQuyCount = 6;
        player.itemEvent.lastItemBanhQuy = 4_444L;
        player.itemEvent.remainingKeoNguoiTuyetCount = 7;
        player.itemEvent.lastItemKeoNguoiTuyet = 5_555L;
        player.itemEvent.remainingCaTuyetCount = 8;
        player.itemEvent.lastItemCaTuyet = 6_666L;
        player.itemEvent.remainingChuongDongCount = 9;
        player.itemEvent.lastItemChuongDong = 7_777L;
        player.itemEvent.remainingKeoDuongCount = 10;
        player.itemEvent.lastItemKeoDuong = 8_888L;

        String eventJson16 = PlayerDataCodec.encodeItemEvent(player.itemEvent);
        equal(PlayerDataCodec.ITEM_EVENT_LENGTH, ((JSONArray) JSONValue.parse(eventJson16)).size(),
                "encodeItemEvent writes all 16 elements");
        Player restored = new Player();
        PlayerDataCodec.decodeItemEvent(eventJson16, restored.itemEvent, 103, diagnostics);
        equal(eventJson16, PlayerDataCodec.encodeItemEvent(restored.itemEvent),
                "Two-pass itemEvent read-write-read roundtrip is lossless");

        Player shortEventPlayer = new Player();
        PlayerDataCodec.decodeItemEvent("[7,100,8,200,9,\"bad\",11]", shortEventPlayer.itemEvent, 103, diagnostics);
        equal(7, shortEventPlayer.itemEvent.remainingTVGSCount, "Valid elements before corrupt index preserved");
        equal(8, shortEventPlayer.itemEvent.remainingHHCount, "Valid HH preserved");
        equal(9, shortEventPlayer.itemEvent.remainingBNCount, "Valid BN preserved");
        equal(0L, shortEventPlayer.itemEvent.lastBNTime, "Corrupt element falls back to 0");
        equal(11, shortEventPlayer.itemEvent.remainingBanhQuyCount, "Valid element after corrupt slot preserved");
        check(diagnostics.stream().anyMatch(d -> d.contains("P1-01/DATA_ITEM_EVENT_ELEM:player=103")),
                "Corrupt itemEvent slot emits diagnostic code with player ID");

        // 4. conduongrandoc reads ThuongDe[2] and ThanMeo[3] across all 4 boolean combinations + expiry
        Clan activeClan = new Clan();
        activeClan.ConDuongRanDoc = new SnakeWay(1);
        activeClan.lastTimeOpenConDuongRanDoc = 555_000L;
        boolean[][] combos = {{false, false}, {true, false}, {false, true}, {true, true}};
        for (boolean[] combo : combos) {
            Player cdrdPlayer = new Player();
            cdrdPlayer.id = 104;
            cdrdPlayer.clan = activeClan;
            cdrdPlayer.joinCDRD = true;
            cdrdPlayer.lastTimeJoinCDRD = 555_000L;
            cdrdPlayer.talkToThuongDe = combo[0];
            cdrdPlayer.talkToThanMeo = combo[1];
            String cdrdJson = PlayerDataCodec.encodeConDuongRanDoc(cdrdPlayer);
            Player cdrdRead = new Player();
            cdrdRead.id = 104;
            cdrdRead.clan = activeClan;
            PlayerDataCodec.decodeConDuongRanDoc(cdrdJson, cdrdRead, diagnostics);
            check(cdrdRead.joinCDRD && cdrdRead.talkToThuongDe == combo[0] && cdrdRead.talkToThanMeo == combo[1],
                    "CDRD flags match (" + combo[0] + "," + combo[1] + ")");
        }
        Player expiredCdrd = new Player();
        expiredCdrd.id = 105;
        expiredCdrd.clan = activeClan;
        PlayerDataCodec.decodeConDuongRanDoc("[true,111000,true,true]", expiredCdrd, diagnostics);
        check(!expiredCdrd.joinCDRD && !expiredCdrd.talkToThuongDe && !expiredCdrd.talkToThanMeo,
                "Mismatched CDRD timestamp clears stale flags");
        Player soloCdrd = new Player();
        soloCdrd.id = 106;
        soloCdrd.clan = null;
        PlayerDataCodec.decodeConDuongRanDoc("[true,555000,true,true]", soloCdrd, diagnostics);
        check(!soloCdrd.talkToThuongDe && !soloCdrd.talkToThanMeo,
                "Null clan decodes CDRD safely without throwing");
    }

    @SuppressWarnings("unchecked")
    private static void testSuperRankHistoryCodecAndPersistence() throws Exception {
        // 1. Mixed new JSONObject, legacy String-encoded JSONObject, and corrupt element
        JSONArray mixed = new JSONArray();
        JSONObject obj1 = new JSONObject();
        obj1.put("event", "Thắng Đối Thủ 1");
        obj1.put("timestamp", 1_700_000_100L);
        mixed.add(obj1);
        JSONObject legacyObj = new JSONObject();
        legacyObj.put("event", "Thua Đối Thủ 2");
        legacyObj.put("timestamp", 1_700_000_200L);
        mixed.add(legacyObj.toJSONString()); // legacy double-string format
        mixed.add("not-valid-json");
        JSONObject badTs = new JSONObject();
        badTs.put("event", "InvalidTs");
        badTs.put("timestamp", "nan");
        mixed.add(badTs);

        List<SuperRankDAO.HistoryEntry> parsed = SuperRankDAO.parseHistoryEntries(mixed.toJSONString());
        equal(2, parsed.size(), "Corrupt history element skipped while keeping both valid new+legacy items");
        equal("Thắng Đối Thủ 1", parsed.get(0).event(), "Entry 0 event preserved");
        equal(1_700_000_100L, parsed.get(0).timestamp(), "Entry 0 timestamp preserved");
        equal("Thua Đối Thủ 2", parsed.get(1).event(), "Legacy string entry 1 parsed seamlessly");
        equal(1_700_000_200L, parsed.get(1).timestamp(), "Legacy entry 1 timestamp preserved");
        equal(0, SuperRankDAO.parseHistoryEntries("not-an-array").size(), "Corrupt top-level returns empty list");

        // 2. Shared reader works identically in readData (UI) and loadFromResultSet (login), idempotent on reload
        JSONObject infoJson = new JSONObject();
        infoJson.put("head", 10L);
        infoJson.put("body", 20L);
        infoJson.put("leg", 30L);
        infoJson.put("hp", 50000L);
        infoJson.put("dame", 2500L);
        infoJson.put("def", 100L);
        Map<String, Object> row = new HashMap<>();
        row.put("player_id", 777);
        row.put("name", "SuperRankTester");
        row.put("rank", 5);
        row.put("last_pk_time", System.currentTimeMillis());
        row.put("last_reward_time", 0L);
        row.put("ticket", 3);
        row.put("win", 12);
        row.put("lose", 4);
        row.put("info", infoJson.toJSONString());
        row.put("history", mixed.toJSONString());
        BlackGokuResultSet fakeRs = singleRowResultSet(row);

        SuperRankBuilder uiBuilder = SuperRankDAO.readData(fakeRs);
        check(uiBuilder.getInfo().contains("12:4"), "UI info shows win:lose");
        check(uiBuilder.getInfo().contains("Thắng Đối Thủ 1") && uiBuilder.getInfo().contains("Thua Đối Thủ 2"),
                "UI info contains both valid history entries");

        Player loaded = new Player();
        loaded.id = 777;
        loaded.name = "SuperRankTester";
        for (int i = 0; i < 8; i++) {
            loaded.inventory.itemsBody.add(ItemService.gI().createItemNull());
        }
        SuperRankDAO.loadFromResultSet(loaded, fakeRs);
        SuperRankDAO.loadFromResultSet(loaded, fakeRs); // reload must not duplicate
        equal(2, loaded.superRank.history.size(), "Login loader keeps 2 history entries without duplication");
        equal(2, loaded.superRank.lastTime.size(), "Login loader keeps 2 timestamps");
        equal("Thua Đối Thủ 2", loaded.superRank.history.get(1), "Order preserved in login loader");
        equal(1_700_000_200L, loaded.superRank.lastTime.get(1).longValue(), "Timestamp matches in login loader");

        // 3. updateData writes direct JSONObject elements (not nested Strings) matching each timestamp
        List<Object[]> capturedArgs = new ArrayList<>();
        Connection fakeCon = (Connection) Proxy.newProxyInstance(
                TestSuite.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, methodArgs) -> {
                    String name = method.getName();
                    if ("prepareStatement".equals(name)) {
                        List<Object> params = new ArrayList<>();
                        return Proxy.newProxyInstance(
                                TestSuite.class.getClassLoader(),
                                new Class<?>[]{PreparedStatement.class},
                                (p, m, a) -> {
                                    String pm = m.getName();
                                    if ("setObject".equals(pm) && a != null && a.length == 2) {
                                        int idx = (Integer) a[0] - 1;
                                        while (params.size() <= idx) {
                                            params.add(null);
                                        }
                                        params.set(idx, a[1]);
                                    } else if ("executeUpdate".equals(pm)) {
                                        capturedArgs.add(params.toArray());
                                        return 1;
                                    }
                                    return defaultValue(m.getReturnType());
                                });
                    }
                    return defaultValue(method.getReturnType());
                });

        SuperRankDAO.updateData(fakeCon, loaded);
        equal(1, capturedArgs.size(), "updateData executes parameterized UPDATE once");
        String writtenHistoryJson = String.valueOf(capturedArgs.get(0)[8]);
        JSONArray writtenArray = (JSONArray) JSONValue.parse(writtenHistoryJson);
        equal(2, writtenArray.size(), "Written history array contains 2 items");
        check(writtenArray.get(0) instanceof JSONObject && writtenArray.get(1) instanceof JSONObject,
                "Serialized history elements must be direct JSONObjects, not wrapped Strings");

        // 4. P0-06 compatibility: skipDatabaseSaveAfterTradeFailure guards updatePlayer
        loaded.idMark.setLoadedAllDataPlayer(true);
        loaded.skipDatabaseSaveAfterTradeFailure = true;
        SuperRankDAO.updatePlayer(loaded); // returns early without throwing/connecting to DB
    }

    private static void testShutdownCoordinatorSequenceAndFailureExit() throws Exception {
        // 1. Clean shutdown runs steps in strict order and blocks duplicate calls
        List<String> steps = new ArrayList<>();
        AtomicInteger exitCode = new AtomicInteger(-1);
        ShutdownCoordinator cleanCoordinator = new ShutdownCoordinator(
                () -> steps.add("stop"),
                () -> steps.add("cancel-trades"),
                () -> {
                    steps.add("players");
                    return new ClientShutdownResult(3, 3, List.of());
                },
                () -> {
                    steps.add("clans");
                    return List.of();
                },
                () -> {
                    steps.add("consign");
                    return true;
                },
                () -> steps.add("close-pool"),
                exitCode::set);

        ShutdownReport okReport = cleanCoordinator.execute();
        equal(List.of("stop", "cancel-trades", "players", "clans", "consign", "close-pool"), steps,
                "Shutdown executes persistence and cleanup in exact required order");
        check(okReport.allSucceeded(), "Clean shutdown succeeds");
        equal(0, okReport.recommendedExitCode(), "Clean shutdown recommends exit 0");
        equal(0, exitCode.get(), "Exit callback receives 0");

        ShutdownReport dupReport = cleanCoordinator.execute();
        check(dupReport.duplicateCall() && !dupReport.allSucceeded(), "Second close call is ignored safely");
        equal(6, steps.size(), "Duplicate shutdown call does not re-run steps");

        // 2. Partial DB failure in player, clan, or consign exits non-zero and preserves retry IDs
        AtomicInteger failExit = new AtomicInteger(-1);
        ShutdownCoordinator partialFail = new ShutdownCoordinator(
                () -> {},
                () -> {},
                () -> new ClientShutdownResult(4, 2, List.of(501L, 502L)),
                () -> List.of(77),
                () -> false,
                () -> steps.add("cleanup-still-runs"),
                failExit::set);
        ShutdownReport errReport = partialFail.execute();
        check(!errReport.allSucceeded(), "Failure in players/clans/consign must not report success");
        equal(1, errReport.recommendedExitCode(), "Failure recommends exit code 1");
        equal(1, failExit.get(), "Exit action receives non-zero code on failure");
        equal(List.of(501L, 502L), errReport.failedPlayerIds(), "Failed player IDs retained for retry");
        equal(List.of(77), errReport.failedClanIds(), "Failed clan IDs retained for retry");
        check(errReport.formatSummary().contains("501") && errReport.formatSummary().contains("77"),
                "Summary reports failed IDs explicitly");
        check(steps.contains("cleanup-still-runs"), "Network/pool cleanup runs even when persistence fails");

        // 3. Client.closeWithReport handles null-session players and failing saves accurately
        try (ServerSocket listener = new ServerSocket(0);
             Socket client = new Socket("127.0.0.1", listener.getLocalPort());
             Socket accepted = listener.accept()) {
            MySession s1 = new MySession(client) {
                @Override
                public void sendMessage(Message msg) {
                }
            };
            Player p1 = new Player();
            p1.id = 9951;
            p1.name = "OnlineP1";
            p1.setSession(s1);
            Player p2 = new Player();
            p2.id = 9952;
            p2.name = "DetachedP2"; // session null
            p2.setSession(null);

            Client.gI().put(p1);
            Client.gI().put(p2);
            ClientShutdownResult clientRes = Client.gI().closeWithReport(pl -> pl.id != 9952L);
            equal(2, clientRes.attempted(), "Client closes both attached and detached players");
            equal(1, clientRes.saved(), "Successful save count is 1");
            equal(List.of(9952L), clientRes.failedPlayerIds(), "Detached failing player ID 9952 reported");

            // 4. Maintenance countdown stays non-running during notice then executes coordinator once
            boolean prevRunning = Maintenance.isRunning;
            try {
                Maintenance.isRunning = false;
                AtomicLong clock = new AtomicLong(5_000_000L);
                List<String> notices = new ArrayList<>();
                AtomicInteger coordinatorExit = new AtomicInteger(-1);
                ShutdownCoordinator integratedShutdown = new ShutdownCoordinator(
                        () -> Maintenance.isRunning = true,
                        () -> TransactionService.gI().cancelAllTrades(),
                        () -> new ClientShutdownResult(1, 1, List.of()),
                        List::of,
                        () -> true,
                        () -> {},
                        coordinatorExit::set);
                Maintenance maint = Maintenance.createForTest(
                        clock::get,
                        ms -> clock.addAndGet(ms),
                        notices::add,
                        integratedShutdown::execute);
                boolean duringNoticeOk = maint.runCountdownBlocking(2, TimeUnit.SECONDS);
                check(duringNoticeOk, "Countdown executes to completion");
                check(Maintenance.isRunning, "Coordinator flips Maintenance.isRunning at shutdown time");
                equal(0, coordinatorExit.get(), "Integrated P2-03 + P1-10 exits cleanly with code 0");
                equal(2, notices.size(), "Countdown sends expected 2s and 1s warnings before shutdown");
            } finally {
                Maintenance.isRunning = prevRunning;
                Client.gI().removeIndexEntries(p1);
                Client.gI().removeIndexEntries(p2);
            }
        }
    }

    private static void testTradeEndToEndWorkflow() throws Exception {
        ensureDummySkillClasses();
        Manager.ITEM_TEMPLATES.clear();
        Manager.ITEM_OPTION_TEMPLATES.clear();
        for (int i = 0; i <= 80; i++) {
            ItemOptionTemplate opt = new ItemOptionTemplate();
            opt.id = i;
            opt.name = "Opt#" + i;
            Manager.ITEM_OPTION_TEMPLATES.add(opt);
        }

        ItemTemplate singleArmor = new ItemTemplate();
        singleArmor.id = 300;
        singleArmor.name = "Ao Don";
        singleArmor.type = 0;
        singleArmor.isUpToUp = false;
        singleArmor.part = 1;
        Manager.ITEM_TEMPLATES.add(singleArmor);

        ItemTemplate stackGemItem = new ItemTemplate();
        stackGemItem.id = 301;
        stackGemItem.name = "Da Xep Chong";
        stackGemItem.type = 27;
        stackGemItem.isUpToUp = true;
        Manager.ITEM_TEMPLATES.add(stackGemItem);

        map.Map mapA = new map.Map(0, "TradeMapA", (byte) 0, (byte) 1, (byte) 1, (byte) 0, (byte) 0,
                new int[1][1], new int[0], 1, 15, new ArrayList<>());
        map.Map mapB = new map.Map(1, "TradeMapB", (byte) 0, (byte) 1, (byte) 1, (byte) 0, (byte) 0,
                new int[1][1], new int[0], 1, 15, new ArrayList<>());
        Zone zoneA = mapA.zones.get(0);
        Zone zoneB = mapB.zones.get(0);
        Manager.MAPS.add(mapA);
        Manager.MAPS.add(mapB);

        boolean prevMaint = Maintenance.isRunning;
        Maintenance.isRunning = false;
        try (ServerSocket listener = new ServerSocket(0);
             Socket c1 = new Socket("127.0.0.1", listener.getLocalPort());
             Socket a1 = listener.accept();
             Socket c2 = new Socket("127.0.0.1", listener.getLocalPort());
             Socket a2 = listener.accept()) {
            List<Message> outbound1 = new ArrayList<>();
            MySession s1 = new MySession(c1) {
                @Override
                public void sendMessage(Message msg) {
                    outbound1.add(new Message(msg.command, msg.getData()));
                }
            };
            s1.actived = true;
            s1.version = 231;
            MySession s2 = new MySession(c2) {
                @Override
                public void sendMessage(Message msg) {
                }
            };
            s2.actived = true;
            s2.version = 231;

            Player p1 = new Player();
            p1.id = 9961;
            p1.isPlayer = true;
            p1.name = "TradeP1";
            p1.setSession(s1);
            s1.player = p1;
            p1.idMark.setLoadedAllDataPlayer(true);
            p1.zone = zoneA;
            p1.nPoint.hpg = 1_000;
            p1.nPoint.hpMax = 1_000;
            p1.nPoint.hp = 1_000;
            p1.inventory.gold = 10_000L;
            for (int i = 0; i < 4; i++) {
                p1.inventory.itemsBag.add(ItemService.gI().createItemNull());
            }

            Player p2 = new Player();
            p2.id = 9962;
            p2.isPlayer = true;
            p2.name = "TradeP2";
            p2.setSession(s2);
            s2.player = p2;
            p2.idMark.setLoadedAllDataPlayer(true);
            p2.zone = zoneA;
            p2.nPoint.hpg = 1_000;
            p2.nPoint.hpMax = 1_000;
            p2.nPoint.hp = 1_000;
            p2.inventory.gold = 2_000L;
            for (int i = 0; i < 4; i++) {
                p2.inventory.itemsBag.add(ItemService.gI().createItemNull());
            }

            Item itemSingle = new Item();
            itemSingle.template = singleArmor;
            itemSingle.quantity = 1;
            itemSingle.itemOptions.add(new Item.ItemOption(0, 50));
            p1.inventory.itemsBag.set(0, itemSingle);

            Item itemStack = new Item();
            itemStack.template = stackGemItem;
            itemStack.quantity = 5;
            p2.inventory.itemsBag.set(0, itemStack);

            // 1. Legacy quantity=0 works only on single non-stackable item; rejected on stack qty=5; lock/accept flow commits DB
            AtomicInteger commitCalls = new AtomicInteger();
            AtomicInteger rollbackCalls = new AtomicInteger();
            Trade trade = new Trade(p1, p2, () -> fakeTradeConnection(
                    new AtomicBoolean(true), new AtomicBoolean(false), new AtomicInteger(), commitCalls, rollbackCalls, -1));
            trade.openTabTrade();

            trade.addItemTrade(p1, (byte) 0, 0); // single item quantity=0 -> coerces to 1
            trade.addItemTrade(p1, (byte) -1, 1_500);
            trade.addItemTrade(p2, (byte) 0, 0); // stack qty=5 with quantity=0 must be rejected!
            trade.lockTran(p2);
            trade.acceptTrade(p2); // not both locked yet
            equal(0, commitCalls.get(), "Cannot finalize before both lock");

            trade.lockTran(p1);
            trade.addItemTrade(p2, (byte) 0, 3); // edit offer clears locks/accepts
            equal((byte) 0, trade.accept, "Accept counter resets on offer edit");
            trade.acceptTrade(p1); // unlocked after edit
            equal(0, commitCalls.get(), "Offer change invalidates prior lock");

            trade.lockTran(p1);
            trade.lockTran(p2);
            trade.acceptTrade(p1);
            trade.acceptTrade(p1); // duplicate accept from P1 cannot complete without P2
            equal(0, commitCalls.get(), "Single party confirming twice cannot finalize");

            trade.acceptTrade(p2);
            equal(1, commitCalls.get(), "Trade commits once after both lock and accept same offer version");
            equal((byte) 2, trade.accept, "Both approvals recorded on completion");
            equal(8_500L, p1.inventory.gold, "P1 gold deducted cleanly");
            equal(3_500L, p2.inventory.gold, "P2 gold credited cleanly");
            equal(301, p1.inventory.itemsBag.get(0).template.id, "P1 receives stack item from P2");
            equal(3, p1.inventory.itemsBag.get(0).quantity, "P1 receives offered stack quantity 3");
            equal(2, p2.inventory.itemsBag.get(0).quantity, "P2 retains remaining 2 stack units");
            equal(300, p2.inventory.itemsBag.get(1).template.id, "P2 receives P1 single item");

            // 2. Zone change cancels active trade cleanly
            Trade crossZoneTrade = new Trade(p1, p2, () -> fakeTradeConnection(
                    new AtomicBoolean(true), new AtomicBoolean(false), new AtomicInteger(), new AtomicInteger(), new AtomicInteger(), -1));
            crossZoneTrade.openTabTrade();
            p1.zone = zoneB;
            crossZoneTrade.update();
            check(!TransactionService.gI().check(p1) && !TransactionService.gI().check(p2),
                    "Moving to another zone cancels trade and clears both PLAYER_TRADE references");

            // 3. Stale RAM gold between open and confirm triggers FAIL_STALE_INVENTORY without DB commit
            p1.zone = zoneA;
            AtomicInteger staleCommits = new AtomicInteger();
            Trade staleTrade = new Trade(p1, p2, () -> fakeTradeConnection(
                    new AtomicBoolean(true), new AtomicBoolean(false), new AtomicInteger(), staleCommits, new AtomicInteger(), -1));
            staleTrade.openTabTrade();
            staleTrade.addItemTrade(p1, (byte) -1, 100);
            staleTrade.lockTran(p1);
            staleTrade.lockTran(p2);
            p1.inventory.gold -= 100; // mutated mid-trade
            staleTrade.acceptTrade(p1);
            staleTrade.acceptTrade(p2);
            equal(0, staleCommits.get(), "Stale inventory blocks DB write");

            // 4. Dead participant cancels active trade safely without DB commit
            Trade deadTrade = new Trade(p1, p2, () -> fakeTradeConnection(
                    new AtomicBoolean(true), new AtomicBoolean(false), new AtomicInteger(), staleCommits, new AtomicInteger(), -1));
            deadTrade.openTabTrade();
            p2.nPoint.hp = 0;
            deadTrade.lockTran(p1);
            check(!TransactionService.gI().check(p1) && !TransactionService.gI().check(p2),
                    "Dead player triggers immediate trade cancellation");
            p2.nPoint.hp = 1_000;

            // 5. DB failure rolls back, sends reload warning, kicks sessions, and skips overwriting DB with stale RAM
            AtomicInteger rollbackCommits = new AtomicInteger();
            AtomicInteger rollbacks = new AtomicInteger();
            outbound1.clear();
            Trade dbFailTrade = new Trade(p1, p2, () -> fakeTradeConnection(
                    new AtomicBoolean(true), new AtomicBoolean(false), new AtomicInteger(), rollbackCommits, rollbacks, 3));
            dbFailTrade.openTabTrade();
            dbFailTrade.addItemTrade(p1, (byte) -1, 500);
            dbFailTrade.lockTran(p1);
            dbFailTrade.lockTran(p2);
            dbFailTrade.acceptTrade(p1);
            dbFailTrade.acceptTrade(p2);
            equal(0, rollbackCommits.get(), "Failed trade persistence must not commit");
            equal(1, rollbacks.get(), "Failed trade persistence triggers DB rollback");
            check(p1.skipDatabaseSaveAfterTradeFailure && p2.skipDatabaseSaveAfterTradeFailure,
                    "Both players flagged to skip overwriting DB on failed trade disconnect");
            check(p1.beforeDispose && p2.beforeDispose, "Failed DB trade disconnects both participants cleanly");
            check(!TransactionService.gI().check(p1) && !TransactionService.gI().check(p2),
                    "Completed/failed DB trade removes both players from active trade map");
        } finally {
            Maintenance.isRunning = prevMaint;
            TransactionService.gI().cancelAllTrades();
            Manager.MAPS.remove(mapA);
            Manager.MAPS.remove(mapB);
            Manager.ITEM_TEMPLATES.clear();
            Manager.ITEM_OPTION_TEMPLATES.clear();
        }
    }

    private static BlackGokuResultSet singleRowResultSet(Map<String, Object> row) {
        return (BlackGokuResultSet) Proxy.newProxyInstance(
                TestSuite.class.getClassLoader(),
                new Class<?>[]{BlackGokuResultSet.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("first".equals(name) || "next".equals(name) || "gotoFirst".equals(name) || "gotoLast".equals(name)) {
                        return true;
                    }
                    if ("getRows".equals(name)) {
                        return 1;
                    }
                    if (args != null && args.length == 1 && args[0] instanceof String col) {
                        Object val = row.get(col);
                        if (val == null) {
                            for (Map.Entry<String, Object> entry : row.entrySet()) {
                                if (entry.getKey().equalsIgnoreCase(col)) {
                                    val = entry.getValue();
                                    break;
                                }
                            }
                        }
                        if ("getObject".equals(name)) {
                            return val;
                        }
                        if ("getString".equals(name)) {
                            return val == null ? null : String.valueOf(val);
                        }
                        if ("getInt".equals(name)) {
                            return val instanceof Number n ? n.intValue() : 0;
                        }
                        if ("getLong".equals(name)) {
                            return val instanceof Number n ? n.longValue() : 0L;
                        }
                        if ("getBoolean".equals(name)) {
                            if (val instanceof Boolean b) {
                                return b;
                            }
                            if (val instanceof Number n) {
                                return n.intValue() != 0;
                            }
                            return "1".equals(val) || "true".equalsIgnoreCase(String.valueOf(val));
                        }
                    }
                    return defaultValue(method.getReturnType());
                });
    }

    private static void testMapAssetCacheAndZoneMapInfo() throws Exception {
        // 1. Real data/map assets match Zone.mapInfo bytes identically and reuse cache on repeat calls
        MapAssetCache.DEFAULT.reload();
        AssetEntry bg0 = MapAssetCache.DEFAULT.getOrLoad(AssetType.ITEM_BG, 0);
        AssetEntry eff0 = MapAssetCache.DEFAULT.getOrLoad(AssetType.EFF_MAP, 0);
        check(bg0.status() == AssetStatus.LOADED && bg0.byteLength() > 0, "Real map 0 background loads");
        check(eff0.status() == AssetStatus.LOADED && eff0.byteLength() > 0, "Real map 0 effect loads");
        byte[] directBg0 = Files.readAllBytes(Path.of("data", "map", "item_bg_map_data", "0"));
        byte[] directEff0 = Files.readAllBytes(Path.of("data", "map", "eff_map", "0"));
        check(Arrays.equals(directBg0, bg0.bytesCopy()), "Cached bg0 matches disk byte-for-byte");
        check(Arrays.equals(directEff0, eff0.bytesCopy()), "Cached eff0 matches disk byte-for-byte");

        // Returned defensive copies cannot mutate cached state
        byte[] copyBg = bg0.bytesCopy();
        copyBg[0] ^= (byte) 0xFF;
        check(Arrays.equals(directBg0, MapAssetCache.DEFAULT.getOrLoad(AssetType.ITEM_BG, 0).bytesCopy()),
                "Mutating defensive copy does not corrupt cached asset");

        // Repeated loads on map 0 and map 150 (missing eff) serve from cache without extra disk reads
        long readsBefore = MapAssetCache.DEFAULT.stats().diskReads();
        for (int i = 0; i < 9; i++) {
            check(MapAssetCache.DEFAULT.getOrLoad(AssetType.ITEM_BG, 0).hasContent(), "Cache hit bg 0");
            check(MapAssetCache.DEFAULT.getOrLoad(AssetType.EFF_MAP, 0).hasContent(), "Cache hit eff 0");
        }
        equal(readsBefore, MapAssetCache.DEFAULT.stats().diskReads(),
                "Repeated map switches must not perform extra disk reads");

        AssetEntry missingEff = MapAssetCache.DEFAULT.getOrLoad(AssetType.EFF_MAP, 150);
        equal(AssetStatus.MISSING, missingEff.status(), "Absent eff_map 150 reported explicitly as MISSING");
        long readsAfterMiss = MapAssetCache.DEFAULT.stats().diskReads();
        equal(AssetStatus.MISSING, MapAssetCache.DEFAULT.getOrLoad(AssetType.EFF_MAP, 150).status(),
                "Negative lookup for MISSING effect stays cached");
        equal(readsAfterMiss, MapAssetCache.DEFAULT.stats().diskReads(), "Cached MISSING avoids re-stat");

        // Verify Zone.mapInfo sends valid packet (-24) using cached assets for map 0 and map 150
        map.Map map0 = new map.Map(0, "LangAruCache", (byte) 0, (byte) 1, (byte) 1, (byte) 0, (byte) 0,
                new int[1][1], new int[0], 1, 15, new ArrayList<>());
        map.Map map150 = new map.Map(150, "NoEffCache", (byte) 0, (byte) 1, (byte) 1, (byte) 0, (byte) 0,
                new int[1][1], new int[0], 1, 15, new ArrayList<>());
        try (ServerSocket listener = new ServerSocket(0);
             Socket client = new Socket("127.0.0.1", listener.getLocalPort());
             Socket accepted = listener.accept()) {
            List<byte[]> outbound = new ArrayList<>();
            List<Byte> outboundCommands = new ArrayList<>();
            MySession session = new MySession(client) {
                @Override
                public void sendMessage(Message msg) {
                    outboundCommands.add(msg.command);
                    outbound.add(msg.getData());
                }
            };
            Player p = new Player();
            p.id = 9971;
            p.isPlayer = true;
            p.name = "MapCacheTester";
            p.setSession(session);
            p.nPoint.hpg = 1000;
            p.nPoint.hpMax = 1000;
            p.nPoint.hp = 1000;
            p.zone = map0.zones.get(0);
            map0.zones.get(0).addPlayer(p);

            long diskReadsBeforeZone = MapAssetCache.DEFAULT.stats().diskReads();
            map0.zones.get(0).mapInfo(p);
            map0.zones.get(0).mapInfo(p);
            equal(diskReadsBeforeZone, MapAssetCache.DEFAULT.stats().diskReads(),
                    "Zone.mapInfo repeated calls incur zero extra disk reads");
            equal(2, outbound.size(), "Zone.mapInfo emits 2 map packets");
            equal(-24L, outboundCommands.get(0).longValue(), "Zone.mapInfo command matches -24");
            check(Arrays.equals(outbound.get(0), outbound.get(1)),
                    "Serialized Zone.mapInfo bytes stay identical across repeated transitions");

            outbound.clear();
            p.zone = map150.zones.get(0);
            map150.zones.get(0).addPlayer(p);
            map150.zones.get(0).mapInfo(p);
            equal(1, outbound.size(), "Zone.mapInfo handles missing eff_map cleanly");
        }

        // 2. Temporary directory test for LOADED / EMPTY / ERROR, versioned reload, and bounded LRU eviction
        Path tmpRoot = Files.createTempDirectory("nro-map-cache-test");
        try {
            Path bgDir = Files.createDirectories(tmpRoot.resolve("item_bg_map_data"));
            Path effDir = Files.createDirectories(tmpRoot.resolve("eff_map"));
            Files.write(bgDir.resolve("1"), new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10});
            Files.write(bgDir.resolve("2"), new byte[]{11, 12, 13, 14, 15, 16, 17, 18, 19, 20});
            Files.write(bgDir.resolve("3"), new byte[]{21, 22, 23, 24, 25, 26, 27, 28, 29, 30});
            Files.write(effDir.resolve("1"), new byte[0]); // 0-byte empty file
            Files.createDirectory(effDir.resolve("2")); // directory triggers ERROR status

            MapAssetCache bounded = new MapAssetCache(tmpRoot, 10, 20L);
            equal(AssetStatus.LOADED, bounded.getOrLoad(AssetType.ITEM_BG, 1).status(), "Loaded map 1");
            equal(AssetStatus.EMPTY, bounded.getOrLoad(AssetType.EFF_MAP, 1).status(), "0-byte file reports EMPTY");
            equal(AssetStatus.ERROR, bounded.getOrLoad(AssetType.EFF_MAP, 2).status(), "Unreadable dir reports ERROR");
            equal(AssetStatus.MISSING, bounded.getOrLoad(AssetType.EFF_MAP, 99).status(), "Absent file reports MISSING");

            bounded.getOrLoad(AssetType.ITEM_BG, 2);
            bounded.getOrLoad(AssetType.ITEM_BG, 3);
            CacheStats stats = bounded.stats();
            check(stats.totalBytes() <= 20L, "Cache respects 20-byte memory budget");
            equal(1L, stats.errorCount(), "Error counter increments once for directory read failure");

            long verBefore = bounded.getVersion();
            Files.write(bgDir.resolve("3"), new byte[]{99, 98, 97});
            long verAfter = bounded.reload();
            check(verAfter > verBefore, "reload increments cache version");
            AssetEntry updated = bounded.getOrLoad(AssetType.ITEM_BG, 3);
            equal(verAfter, updated.version(), "Reloaded entry carries bumped version");
            check(Arrays.equals(new byte[]{99, 98, 97}, updated.bytesCopy()), "Reload picks up new bytes on disk");
        } finally {
            try (var walk = Files.walk(tmpRoot)) {
                walk.sorted(Comparator.reverseOrder()).forEach(path -> {
                    try {
                        Files.deleteIfExists(path);
                    } catch (IOException ignored) {
                    }
                });
            }
        }
    }

    private static void testLuckyRoundRewardTableSelection() {
        Manager.ITEM_TEMPLATES.clear();
        Manager.ITEM_OPTION_TEMPLATES.clear();
        for (int i = 0; i <= 160; i++) {
            ItemOptionTemplate opt = new ItemOptionTemplate();
            opt.id = i;
            opt.name = "Opt#" + i;
            Manager.ITEM_OPTION_TEMPLATES.add(opt);
        }
        for (int i = 0; i <= 1215; i++) {
            ItemTemplate tmpl = new ItemTemplate();
            tmpl.id = (short) i;
            tmpl.name = "Item#" + i;
            tmpl.type = 0;
            Manager.ITEM_TEMPLATES.add(tmpl);
        }

        try {
            check(!LuckyRound.planSpin(LuckyRound.USING_GOLD, (byte) 1, 0).vip(), "Gold spin is non-VIP");
            check(LuckyRound.planSpin(LuckyRound.USING_GEM, (byte) 1, 0).vip(), "Gem spin is VIP");
            check(LuckyRound.planSpin(LuckyRound.USING_TICKET, (byte) 1, 0).vip(), "Ticket spin is VIP");

            Set<Short> vipOnlyIds = Set.of((short) 1208, (short) 1209, (short) 1210, (short) 884, (short) 860, (short) 955, (short) 956);
            Set<Short> normalFashionIds = Set.of(
                    (short) 467, (short) 468, (short) 469, (short) 470, (short) 471,
                    (short) 741, (short) 745, (short) 800, (short) 801, (short) 803, (short) 804,
                    (short) 999, (short) 1000, (short) 1001);
            Set<Short> normalOnlyIds = new java.util.HashSet<>(normalFashionIds);
            normalOnlyIds.addAll(List.of((short) 18, (short) 19, (short) 20));
            for (short id = 220; id <= 224; id++) normalOnlyIds.add(id);
            for (short id = 828; id <= 842; id++) normalOnlyIds.add(id);

            Player player = new Player();
            equal(0, RewardService.gI().getListItemLuckyRound(player, 0, true, new java.util.Random(42L)).size(),
                    "0 spin returns empty reward list");

            List<Item> normalRewards = RewardService.gI().getListItemLuckyRound(player, 500, false, new java.util.Random(12345L));
            List<Item> vipRewards = RewardService.gI().getListItemLuckyRound(player, 500, true, new java.util.Random(12345L));
            equal(500, normalRewards.size(), "Normal spin returns exact requested count 500");
            equal(500, vipRewards.size(), "VIP spin returns exact requested count 500");

            int normalHitCount = 0;
            int normalGoldFallback = 0;
            for (Item it : normalRewards) {
                check(!vipOnlyIds.contains(it.template.id),
                        "Non-VIP spin must NEVER drop VIP item id=" + it.template.id);
                if (normalOnlyIds.contains(it.template.id)) {
                    normalHitCount++;
                    if (normalFashionIds.contains(it.template.id)) {
                        check(it.itemOptions.stream().anyMatch(o -> o.optionTemplate.id == 30),
                                "Normal fashion reward carries option 30");
                        check(it.itemOptions.stream().anyMatch(o -> o.optionTemplate.id == 93),
                                "Normal fashion reward carries option 93");
                    }
                } else if (it.template.id == 189) {
                    normalGoldFallback++;
                }
            }
            check(normalHitCount > 0 && normalGoldFallback > 0,
                    "Normal spin returns both normal-table items and default gold 189");

            int vipHitCount = 0;
            int vipGoldFallback = 0;
            for (Item it : vipRewards) {
                check(!normalOnlyIds.contains(it.template.id),
                        "VIP spin must NEVER drop normal-only item id=" + it.template.id);
                if (vipOnlyIds.contains(it.template.id)) {
                    vipHitCount++;
                    if (it.template.id != 956 && it.template.id != 955) {
                        check(it.itemOptions.stream().anyMatch(o -> o.optionTemplate.id == 154),
                                "VIP armor reward carries bind option 154");
                    }
                } else if (it.template.id == 189) {
                    vipGoldFallback++;
                }
            }
            check(vipHitCount > 0 && vipGoldFallback > 0,
                    "VIP spin returns both VIP-table items and default gold 189 fallback");
        } finally {
            Manager.ITEM_TEMPLATES.clear();
            Manager.ITEM_OPTION_TEMPLATES.clear();
        }
    }

    private static void testPlayerUpdateSingleOwnerAndNoLeak() throws InterruptedException {
        PlayerUpdateCoordinator coordinator = new PlayerUpdateCoordinator();
        coordinator.setManagerLoopActive(true);
        PlayerUpdateCoordinator.DEFAULT.setManagerLoopActive(true);
        Manager.ITEM_TEMPLATES.clear();
        try {
            for (int i = 0; i <= 100; i++) {
                ItemTemplate tmpl = new ItemTemplate();
                tmpl.id = (short) i;
                tmpl.name = "Item#" + i;
                Manager.ITEM_TEMPLATES.add(tmpl);
            }

        map.Map map0 = new map.Map(0, "LangAruTick", (byte) 0, (byte) 1, (byte) 1, (byte) 0, (byte) 0,
                new int[1][1], new int[0], 1, 15, new ArrayList<>());
        map.Map mapHome = new map.Map(21, "NhaGohanTick", (byte) 0, (byte) 1, (byte) 1, (byte) ConstMap.MAP_OFFLINE, (byte) 0,
                new int[1][1], new int[0], 1, 15, new ArrayList<>());
        map.Map map45 = new map.Map(45, "ThanDienTick", (byte) 0, (byte) 1, (byte) 1, (byte) 0, (byte) 0,
                new int[1][1], new int[0], 1, 15, new ArrayList<>());
        List<map.Map> maps = List.of(map0, mapHome, map45);

        final int[] petUpdateCount = {0};
        final int[] npcUpdateCount = {0};
        final int[] zoneNullPlayerUpdates = {0};

        class InstrumentedPlayer extends Player {
            int realUpdates;
            @Override
            public void update() {
                super.update();
                realUpdates++;
            }
        }
        InstrumentedPlayer normalPlayer = new InstrumentedPlayer();
        normalPlayer.id = 9981L;
        normalPlayer.name = "TickNormal";
        normalPlayer.isPlayer = true;
        normalPlayer.nPoint.hpg = 1000;
        normalPlayer.nPoint.hpMax = 1000;
        normalPlayer.nPoint.hp = 1000;
        normalPlayer.nPoint.mpg = 1000;
        normalPlayer.nPoint.mpMax = 1000;
        normalPlayer.nPoint.mp = 1000;
        normalPlayer.playerTask.taskMain = new TaskMain();
        normalPlayer.playerTask.taskMain.index = 0;
        normalPlayer.playerTask.taskMain.subTasks = List.of(new SubTaskMain());
        for (int a = 0; a <= consts.ConstAchievement.HOAT_DONG_CHAM_CHI; a++) {
            normalPlayer.achievement.add(new player.system.Template.AchievementQuest(0L, false));
        }

        Pet pet = new Pet(normalPlayer) {
            @Override
            public void update() {
                petUpdateCount[0]++;
            }
        };
        pet.id = -9981L;
        pet.isPet = true;
        normalPlayer.pet = pet;

        Player homePlayer = new Player() {
            @Override
            public void update() {
                super.update();
            }
        };
        homePlayer.id = 9982L;
        homePlayer.name = "TickHome";
        homePlayer.isPlayer = true;
        homePlayer.playerTask.taskMain = new TaskMain();
        homePlayer.playerTask.taskMain.id = 99;
        homePlayer.playerTask.taskMain.index = 0;
        homePlayer.playerTask.taskMain.subTasks = List.of(new SubTaskMain());

        Player noZonePlayer = new Player() {
            @Override
            public void update() {
                zoneNullPlayerUpdates[0]++;
            }
        };
        noZonePlayer.id = 9983L;
        noZonePlayer.name = "TickNoZone";
        noZonePlayer.isPlayer = true;

        NonInteractiveNPC npc = new NonInteractiveNPC() {
            @Override
            public void update() {
                npcUpdateCount[0]++;
            }
        };
        npc.id = -5001L;

        // Add to zones + verify Pet/NPC placement mirrors production runtime
        normalPlayer.zone = map0.zones.get(0);
        map0.zones.get(0).addPlayer(normalPlayer);
        pet.zone = map0.zones.get(0);
        map0.zones.get(0).addPlayer(pet); // Even when pet is in notBosses, Zone.udPlayer must skip it because master updates pet
        homePlayer.zone = mapHome.zones.get(0);
        mapHome.zones.get(0).addPlayer(homePlayer);
        npc.zone = map45.zones.get(0);
        map45.zones.get(0).addPlayer(npc);

        // Calling start() and legacy run()/Map.run() must NOT create extra background loops or double updates
        int threadsBefore = Thread.activeCount();
        normalPlayer.start();
        homePlayer.start();
        noZonePlayer.start();
        normalPlayer.run(); // Must exit immediately without spawning loop
        map0.run();         // Must exit immediately when Manager loop owns world ticks
        check(Thread.activeCount() <= threadsBefore + 1, "Player.start() must not spawn per-player executor threads");

            List<Player> onlineSnapshot = List.of(normalPlayer, homePlayer, noZonePlayer);
            for (int tick = 0; tick < 60; tick++) {
                PlayerUpdateCoordinator.TickReport report = coordinator.runWorldTick(maps, onlineSnapshot, null);
                equal(3, report.zonesVisited(), "World tick visits all 3 zones");
                equal(0, report.overlapsBlocked(), "Zero overlapping updates on tick " + tick);
            }

            equal(60L, normalPlayer.realUpdates, "Stable player in Zone updated exactly 60 times in 60 ticks");
            equal(60L, coordinator.getPlayerUpdateCount(9981L), "Coordinator counter matches 60 updates for map player");
            equal(60L, petUpdateCount[0], "Owned Pet updated exactly 60 times (via master only, not duplicated by Zone)");
            equal(60_000L, normalPlayer.achievement.get(consts.ConstAchievement.HOAT_DONG_CHAM_CHI).completed,
                    "HOAT_DONG_CHAM_CHI increments strictly 60s instead of 120s over 60 ticks");
            equal(60L, coordinator.getPlayerUpdateCount(9982L), "Home player updated exactly 60 times in 60 ticks");
            equal(60L, zoneNullPlayerUpdates[0], "Online player with zone==null updated cleanly once per tick via fallback");
            equal(60L, coordinator.getPlayerUpdateCount(9983L), "Coordinator counter tracks zone==null player across 60 ticks");
            equal(60L, npcUpdateCount[0], "NonInteractiveNPC updated exactly 60 times across 60 ticks");

            // Simulate intra-tick forward map transition (Map 0 -> Map 45 mid-loop): Zone 45 must block duplicate update
            final int[] moverUpdates = {0};
            Player mover = new Player() {
                @Override
                public void update() {
                    moverUpdates[0]++;
                    if (this.zone == map0.zones.get(0)) {
                        map0.zones.get(0).removePlayer(this);
                        this.zone = map45.zones.get(0);
                        map45.zones.get(0).addPlayer(this);
                    }
                }
            };
            mover.id = 9984L;
            mover.name = "ForwardMover";
            mover.isPlayer = true;
            mover.zone = map0.zones.get(0);
            map0.zones.get(0).addPlayer(mover);
            mover.start();

            PlayerUpdateCoordinator.TickReport moveReport = coordinator.runWorldTick(
                    maps, List.of(normalPlayer, homePlayer, noZonePlayer, mover), null);
            equal(1, moverUpdates[0], "Player moving forward Map 0 -> Map 45 updates strictly once in same tick");
            equal(1, moveReport.duplicatesBlocked(), "Duplicate visit in destination Map 45 blocked in same tick");

            // Simulate backward map transition (Map 45 -> Map 0 after Map 0 already visited) OR transient zone==null
            map45.zones.get(0).removePlayer(mover);
            mover.zone = null; // Mid-transfer between exitMap and goToMap
            coordinator.runWorldTick(maps, List.of(normalPlayer, homePlayer, noZonePlayer, mover), null);
            equal(2, moverUpdates[0], "Player transiently without zone caught once by fallback without skipping tick");
            equal(2L, coordinator.getPlayerUpdateCount(9984L), "Mover total count stays 2 across forward + fallback ticks");

            PlayerUpdateCoordinator.MetricsSnapshot metrics = coordinator.snapshotMetrics();
            equal(62L, metrics.totalTicks(), "Total recorded ticks equals 62");
            check(metrics.maxLoopDurationMs() >= 0L, "Loop duration metric recorded");
            check(PlayerUpdateCoordinator.DEFAULT.snapshotMetrics().blockedLegacyPlayerRunCount() >= 1L,
                    "Legacy Player.run() blocked when managed/Manager loop active");
            check(PlayerUpdateCoordinator.DEFAULT.snapshotMetrics().blockedParallelMapRunCount() >= 1L,
                    "Parallel Map.run() blocked when Manager loop active");

            // Logout/dispose must unregister IDs and allow GC collection without retaining Player
            map0.zones.get(0).removePlayer(normalPlayer);
            WeakReference<Player> moverRef = new WeakReference<>(mover);
            long moverId = mover.id;
            mover.dispose();
            coordinator.unregisterPlayer(moverId);
            normalPlayer.dispose();
            coordinator.unregisterPlayer(9981L);
            homePlayer.dispose();
            coordinator.unregisterPlayer(9982L);
            coordinator.unregisterPlayer(9983L);
            equal(0, coordinator.snapshotMetrics().trackedPlayerCount(),
                    "All per-ID tracking entries cleaned up after logout/dispose");
            mover = null;
            for (int gc = 0; gc < 10 && moverRef.get() != null; gc++) {
                System.gc();
                Thread.sleep(20);
            }
            check(moverRef.get() == null, "Logged-out Player instance is eligible for GC (no thread/executor leak)");
        } finally {
            Manager.ITEM_TEMPLATES.clear();
            PlayerUpdateCoordinator.DEFAULT.setManagerLoopActive(false);
        }
    }

    private static void testChibiUpdateTypesAndIsolation() {
        Manager.ITEM_TEMPLATES.clear();
        try {
            for (int i = 0; i <= 400; i++) {
                ItemTemplate tmpl = new ItemTemplate();
                tmpl.id = (short) i;
                tmpl.name = "Item#" + i;
                Manager.ITEM_TEMPLATES.add(tmpl);
            }
            map.Map map0 = new map.Map(0, "LangAruChibi", (byte) 0, (byte) 1, (byte) 1, (byte) 0, (byte) 0,
                    new int[1][1], new int[0], 1, 15, new ArrayList<>());
            map.Map mapBlackBall = new map.Map(85, "SaoDenChibi", (byte) 0, (byte) 1, (byte) 1, (byte) ConstMap.MAP_BLACK_BALL_WAR, (byte) 0,
                    new int[1][1], new int[0], 1, 15, new ArrayList<>());

        Player player = new Player();
        player.id = 9991L;
        player.name = "ChibiTester";
        player.isPlayer = true;
        player.zone = map0.zones.get(0);
        map0.zones.get(0).addPlayer(player);
        player.nPoint.hpg = 1000;
        player.nPoint.mpg = 1000;
        player.nPoint.calPoint();
        player.nPoint.setHp(500L);
        player.nPoint.setMp(500L);
        player.playerTask.taskMain = new TaskMain();
        player.playerTask.taskMain.index = 0;
        player.playerTask.taskMain.subTasks = List.of(new SubTaskMain());
        for (int a = 0; a <= consts.ConstAchievement.HOAT_DONG_CHAM_CHI; a++) {
            player.achievement.add(new player.system.Template.AchievementQuest(0L, false));
        }

        int baseHpMax = player.nPoint.hpMax;
        int baseMpMax = player.nPoint.mpMax;

        // 1. Type 1 (MP regen): heals 10% mpMax per >=1000ms tick, never exceeds mpMax, and does NOT interrupt Player.update tasks!
        player.effectSkill.isChibi = true;
        player.typeChibi = 1;
        player.effectSkill.timeChibi = 600_000;
        player.effectSkill.lastTimeChibi = System.currentTimeMillis();
        player.lastTimeUpdateChibi = 1_000L;
        player.nPoint.mp = baseMpMax - (baseMpMax / 10 + 5);

        player.updateChibi(1_500L, false, false);
        equal((long) (baseMpMax - (baseMpMax / 10 + 5)), (long) player.nPoint.mp, "Chibi MP regen respects 1000ms cadence");

        player.updateChibi(2_000L, false, false);
        equal((long) (baseMpMax - 5), (long) player.nPoint.mp, "Chibi Type 1 heals mpMax / 10 after 1000ms");

        player.updateChibi(3_000L, false, false);
        equal((long) baseMpMax, (long) player.nPoint.mp, "Chibi Type 1 clamps strictly at mpMax without overflow");

        // Verify downstream Player.update() runs normally while Chibi is active!
        player.update();
        player.update();
        equal(2_000L, player.achievement.get(consts.ConstAchievement.HOAT_DONG_CHAM_CHI).completed,
                "Player.update downstream tasks (HOAT_DONG_CHAM_CHI) MUST keep running while Chibi is active");

        // Dead player: Chibi healing must not heal a dead player, yet Player.update still does not break
        player.nPoint.hp = 0;
        player.nPoint.mp = 100;
        player.updateChibi(4_500L, false, false);
        equal(100L, (long) player.nPoint.mp, "Dead player does not receive Chibi MP recovery");

        // Zone change to BlackBallWar or zone==null: zone==null skips Chibi update, BlackBallWar blocks new activation
        player.nPoint.hp = 500;
        player.zone = null;
        player.updateChibi(6_000L, false, false);
        equal(100L, (long) player.nPoint.mp, "Transient zone==null does not recover MP or throw NPE");

        player.zone = mapBlackBall.zones.get(0);
        player.effectSkill.isChibi = false;
        player.typeChibi = -1;
        player.lastTimeChibi = 0L;
        player.updateChibi(10_000_000L, true, false);
        check(!player.effectSkill.isChibi, "BlackBallWar map blocks Chibi random activation");

        // 2. Type 2 (Potential +95%): check calSucManhTiemNang
        player.zone = map0.zones.get(0);
        player.nPoint.power = 1_000L;
        player.nPoint.tlTNSM.clear();
        long baseTn = player.nPoint.calSucManhTiemNang(1_000L);
        equal(1_000L, baseTn, "Base potential without Chibi");
        player.effectSkill.isChibi = true;
        player.typeChibi = 2;
        long chibiTn = player.nPoint.calSucManhTiemNang(1_000L);
        equal(1_950L, chibiTn, "Chibi Type 2 adds 95% bonus potential");

        // 3. Type 3 (x2 hpMax + HP regen) and clean expiration restoring hpMax and clamping hp <= hpMax
        player.typeChibi = 3;
        player.nPoint.calPoint();
        equal((long) (baseHpMax * 2), (long) player.nPoint.hpMax, "Chibi Type 3 doubles hpMax");
        player.nPoint.hp = baseHpMax;
        player.lastTimeUpdateChibi = 10_000L;
        player.updateChibi(11_000L, false, false);
        int expectedHeal = baseHpMax + (player.nPoint.hpMax / 10);
        equal((long) expectedHeal, (long) player.nPoint.hp, "Chibi Type 3 heals 10% of doubled hpMax per 1s");

        // Heal to near full boosted HP then expire Chibi via EffectSkill.update()
        player.nPoint.hp = player.nPoint.hpMax;
        player.effectSkill.lastTimeChibi = System.currentTimeMillis() - 700_000L;
        player.effectSkill.timeChibi = 600_000;
        player.effectSkill.update();
        check(!player.effectSkill.isChibi && player.typeChibi == -1, "Expired Chibi clears active flag and type");
        equal((long) baseHpMax, (long) player.nPoint.hpMax, "Expired Chibi Type 3 restores base hpMax");
        check(player.nPoint.hp <= player.nPoint.hpMax, "Expired Chibi Type 3 clamps HP within restored hpMax");
        equal((long) baseHpMax, (long) player.nPoint.hp, "Expired full-HP Chibi Type 3 sets HP to restored baseHpMax");
        } finally {
            for (dungeon.BlackBallWar bbw : services.dungeon.BlackBallWarService.gI().blackBallWars) {
                bbw.stop();
            }
            services.dungeon.BlackBallWarService.gI().blackBallWars.clear();
            Manager.ITEM_TEMPLATES.clear();
        }
    }

    private static void testTaskSchedulerAndLifecycle() throws Exception {
        // 1. 100 open/close cycles, one-shot timeouts, and bounded fileLog queue on isolated scheduler
        TaskScheduler local = new TaskScheduler(2, 2, 2);
        Path probeLog = Path.of("log", "qa_p104_probe_log.txt");
        try {
            CountDownLatch warmup = new CountDownLatch(1);
            local.scheduleOnce(warmup::countDown, 0L);
            check(warmup.await(2, TimeUnit.SECONDS), "Warmup task completes");
            int baseThreads = Thread.activeCount();

            AtomicInteger oneShotRuns = new AtomicInteger(0);
            for (int cycle = 0; cycle < 100; cycle++) {
                AtomicBoolean open = new AtomicBoolean(true);
                TaskScheduler.LoopHandle handle = local.scheduleLoop(open::get, () -> { }, 20L);
                open.set(false);
                handle.cancel();
                local.scheduleOnce(oneShotRuns::incrementAndGet, 1L);
            }
            long deadline = System.currentTimeMillis() + 3000L;
            while (oneShotRuns.get() < 100 && System.currentTimeMillis() < deadline) {
                Thread.sleep(15L);
            }
            equal(100L, oneShotRuns.get(), "All 100 scheduled one-shot tasks complete");
            equal(0L, local.stats().activeLoops(), "Zero leaked loop handles across 100 open/close cycles");
            check(Thread.activeCount() <= baseThreads + 4,
                    "Thread count remains bounded across 100 cycles: base=" + baseThreads + ", now=" + Thread.activeCount());

            // 2. Effect renewal test: stale expiration at 120ms must NOT cancel renewed effect at +240ms
            AtomicInteger staleRemovals = new AtomicInteger(0);
            AtomicInteger renewedRemovals = new AtomicInteger(0);
            CountDownLatch renewedLatch = new CountDownLatch(1);
            local.scheduleKeyedOnce("effect:1:99", staleRemovals::incrementAndGet, 100L);
            Thread.sleep(30L);
            local.scheduleKeyedOnce("effect:1:99", () -> {
                renewedRemovals.incrementAndGet();
                renewedLatch.countDown();
            }, 220L);
            Thread.sleep(120L); // Well past original 100ms, before renewed 220ms
            equal(0L, staleRemovals.get(), "Stale effect expiration suppressed after renewal");
            equal(0L, renewedRemovals.get(), "Renewed effect stays active before its new deadline");
            check(renewedLatch.await(2, TimeUnit.SECONDS), "Renewed effect runs at updated time");
            equal(0L, staleRemovals.get(), "Stale timer never runs");
            equal(1L, renewedRemovals.get(), "Renewed expiration runs strictly once");
            equal(0L, local.stats().activeKeyedTasks(), "Keyed effect map cleaned after execution");

            // 3. Error isolation: exception in one loop does not stop another healthy loop
            AtomicBoolean runFaulty = new AtomicBoolean(true);
            AtomicInteger faultyCount = new AtomicInteger(0);
            TaskScheduler.LoopHandle faultyHandle = local.scheduleLoop(runFaulty::get, () -> {
                if (faultyCount.incrementAndGet() == 1) {
                    throw new RuntimeException("simulated loop tick error");
                }
            }, 15L);
            CountDownLatch healthyDone = new CountDownLatch(1);
            AtomicInteger healthyCount = new AtomicInteger(0);
            AtomicBoolean runHealthy = new AtomicBoolean(true);
            TaskScheduler.LoopHandle healthyHandle = local.scheduleLoop(runHealthy::get, () -> {
                if (healthyCount.incrementAndGet() >= 3) {
                    runHealthy.set(false);
                    healthyDone.countDown();
                }
            }, 15L);
            check(healthyDone.await(2, TimeUnit.SECONDS), "Healthy periodic task completes despite error in sibling task");
            runFaulty.set(false);
            faultyHandle.cancel();
            healthyHandle.cancel();
            check(local.stats().taskErrors() >= 1L, "TaskScheduler logs & counts uncaught task exception");

            // 4. Bounded file-log queue enforces max capacity when worker is backed up
            CountDownLatch gateStarted = new CountDownLatch(1);
            CountDownLatch releaseGate = new CountDownLatch(1);
            local.submitFileLog(() -> {
                gateStarted.countDown();
                try {
                    releaseGate.await(2, TimeUnit.SECONDS);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            });
            check(gateStarted.await(2, TimeUnit.SECONDS), "Log worker picked up blocking probe task");
            int accepted = 0;
            for (int i = 0; i < 8; i++) {
                if (local.submitFileLog(() -> { })) {
                    accepted++;
                }
            }
            releaseGate.countDown();
            check(accepted <= 2, "Bounded file-log queue caps queued tasks to capacity=2: accepted=" + accepted);
            check(local.stats().droppedFileLogs() >= 6L, "Overflow file logs dropped & counted without spawning threads");

            // 5. Real runtime integrations: TraThu cancel before 3s, 6 dungeons start/dispose, Service keyed effect, Logger.fileLog
            int defaultLoopsBefore = TaskScheduler.DEFAULT.stats().activeLoops();

            dungeon.BlackBallWar bbw = new dungeon.BlackBallWar(new Zone(
                    new map.Map(85, "BBWTick", (byte) 0, (byte) 1, (byte) 1, (byte) ConstMap.MAP_BLACK_BALL_WAR, (byte) 0,
                            new int[1][1], new int[0], 0, 15, new ArrayList<>()), 0, 15));
            dungeon.MajinBuu14H mb14 = new dungeon.MajinBuu14H(99);
            check(TaskScheduler.DEFAULT.stats().activeLoops() >= defaultLoopsBefore + 2,
                    "BlackBallWar and MajinBuu14H register periodic loops on TaskScheduler.DEFAULT");
            bbw.stop();
            mb14.stop();
            equal((long) defaultLoopsBefore, (long) TaskScheduler.DEFAULT.stats().activeLoops(),
                    "Stopping BlackBallWar and MajinBuu14H cancels their scheduled handles cleanly");

            Clan dummyClan = new Clan();
            dummyClan.id = 9901;
            dummyClan.name = "P104Clan";

            dungeon.DestronGas gas = new dungeon.DestronGas(99);
            gas.clan = dummyClan;
            gas.isOpened = true;
            gas.init();

            dungeon.SnakeWay snake = new dungeon.SnakeWay(99);
            snake.clan = dummyClan;
            snake.isOpened = true;
            snake.init();

            dungeon.TreasureUnderSea bdkb = new dungeon.TreasureUnderSea(99);
            bdkb.clan = dummyClan;
            bdkb.isOpened = true;
            bdkb.init();

            dungeon.RedRibbonHQ dt = new dungeon.RedRibbonHQ(99);
            dt.setClan(dummyClan);
            dt.isOpened = true;
            dt.init();

            equal((long) (defaultLoopsBefore + 4), (long) TaskScheduler.DEFAULT.stats().activeLoops(),
                    "4 opened clan dungeons attach 4 shared LoopHandles instead of spawning 4 ExecutorServices");
            gas.dispose();
            gas.dispose(); // Double dispose must be safe without NPE when clan == null
            snake.dispose();
            snake.dispose();
            bdkb.dispose();
            bdkb.dispose();
            dt.dispose();
            dt.dispose();
            equal((long) defaultLoopsBefore, (long) TaskScheduler.DEFAULT.stats().activeLoops(),
                    "Disposing all 4 dungeons cancels all handles without leaving orphans");

            Player p1 = new Player();
            p1.id = 9961L;
            p1.name = "TraThu1";
            Player p2 = new Player();
            p2.id = 9962L;
            p2.name = "TraThu2";
            p2.zone = bbw.getZone();
            p1.zone = bbw.getZone();
            TraThu trathu = new TraThu(p1, p2);
            trathu.dispose();
            check(!trathu.started, "Cancelled TraThu before 3s never enters started PK state");

            services.Service.gI().NguyenTanTai_LogicEffect(p1, 505, 1, 1, 1, 1, 5000);
            services.Service.gI().NguyenTanTai_LogicEffect(p1, 505, 1, 1, 1, 1, 5000);
            equal(1L, (long) TaskScheduler.DEFAULT.stats().activeKeyedTasks(),
                    "Renewing NguyenTanTai_LogicEffect replaces single keyed timer instead of stacking leaks");
            check(TaskScheduler.DEFAULT.cancelKey("char-effect:" + p1.id + ":505"), "Effect timer can be cancelled cleanly");

            CountDownLatch utilTimeoutLatch = new CountDownLatch(1);
            utils.Util.setTimeout(utilTimeoutLatch::countDown, 10);
            check(utilTimeoutLatch.await(2, TimeUnit.SECONDS), "Util.setTimeout runs cleanly via TaskScheduler");

            utils.Logger.fileLog("qa_p104_probe", "lifecycle check");
            long logDeadline = System.currentTimeMillis() + 2000L;
            while (!Files.exists(probeLog) && System.currentTimeMillis() < logDeadline) {
                Thread.sleep(15L);
            }
            check(Files.exists(probeLog), "Logger.fileLog writes asynchronously through bounded log worker");
        } finally {
            local.shutdown();
            Files.deleteIfExists(probeLog);
            if (Files.isDirectory(Path.of("log"))) {
                try (var stream = Files.list(Path.of("log"))) {
                    if (stream.findAny().isEmpty()) {
                        Files.deleteIfExists(Path.of("log"));
                    }
                }
            }
        }
    }

    private static void testNetworkSessionLifecycleAndOrdering() throws Exception {
        interfaces.IMessageSendCollect rawCodec = new interfaces.IMessageSendCollect() {
            @Override
            public Message readMessage(interfaces.ISession session, DataInputStream dis) throws Exception {
                byte cmd = dis.readByte();
                int len = dis.readInt();
                byte[] data = dis.readNBytes(len);
                if (data.length < len) {
                    throw new java.io.EOFException("truncated packet");
                }
                return new Message(cmd, data);
            }

            @Override
            public void doSendMessage(interfaces.ISession session, DataOutputStream dos, Message msg) throws Exception {
                byte[] data = msg.getData();
                dos.writeByte(msg.command);
                dos.writeInt(data.length);
                dos.write(data);
                dos.flush();
            }

            @Override
            public byte readKey(interfaces.ISession session, byte b) {
                return b;
            }

            @Override
            public byte writeKey(interfaces.ISession session, byte b) {
                return b;
            }
        };

        // 1. Pre-handshake disconnect: only Collector & QueueHandler start, Sender stays NEW; concurrent disconnect cleans up once
        NetworkMetrics preMetrics = new NetworkMetrics();
        try (ServerSocket server = new ServerSocket(0);
             Socket clientSock = new Socket("127.0.0.1", server.getLocalPort());
             Socket accepted = server.accept()) {
            Session preSession = new Session(accepted, preMetrics);
            preSession.setSendCollect(rawCodec);
            SessionManager.gI().putSession(preSession);
            check(SessionManager.gI().getSessions().contains(preSession), "Connected session registered in SessionManager");

            preSession.startCollect().startQueueHandler();
            check(preSession.isCollectorStarted(), "Collector started pre-handshake");
            check(preSession.isQueueHandlerStarted(), "QueueHandler started pre-handshake");
            check(!preSession.isSenderStarted(), "Sender NOT started before handshake");

            NetworkMetrics.Snapshot beforeDisc = preMetrics.snapshot();
            equal(3L, beforeDisc.threadsCreated(), "Created 3 thread objects");
            equal(1L, beforeDisc.collectorsStarted(), "Started 1 collector");
            equal(1L, beforeDisc.queueHandlersStarted(), "Started 1 queue handler");
            equal(0L, beforeDisc.sendersStarted(), "Zero senders started pre-handshake");

            // Concurrent disconnect twice must execute disconnect/dispose cleanly once
            CountDownLatch startBoth = new CountDownLatch(1);
            CountDownLatch doneBoth = new CountDownLatch(2);
            Runnable discTask = () -> {
                try {
                    startBoth.await();
                    preSession.disconnect();
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneBoth.countDown();
                }
            };
            new Thread(discTask).start();
            new Thread(discTask).start();
            startBoth.countDown();
            check(doneBoth.await(2, TimeUnit.SECONDS), "Concurrent pre-handshake disconnects finish");
            check(preSession.awaitWorkersTerminated(2000), "Collector & QueueHandler terminate swiftly after disconnect");

            NetworkMetrics.Snapshot afterDisc = preMetrics.snapshot();
            equal(1L, afterDisc.disconnectsExecuted(), "disconnect() executed strictly once");
            equal(1L, afterDisc.disposesExecuted(), "dispose() executed strictly once");
            check(!SessionManager.gI().getSessions().contains(preSession), "Session removed cleanly from SessionManager");
        }

        // 2. Post-handshake FIFO inbound + outbound ordering + fast reconnect
        NetworkMetrics fifoMetrics = new NetworkMetrics();
        try (ServerSocket server = new ServerSocket(0);
             Socket clientSock = new Socket("127.0.0.1", server.getLocalPort());
             Socket accepted = server.accept()) {
            Session session = new Session(accepted, fifoMetrics);
            List<Integer> inboundSeq = java.util.Collections.synchronizedList(new ArrayList<>());
            CountDownLatch inbound50 = new CountDownLatch(50);

            session.setSendCollect(rawCodec);
            session.setKeyHandler(new interfaces.IKeySessionHandler() {
                @Override
                public void sendKey(interfaces.ISession s) {
                    s.setSentKey(true);
                    ((Session) s).startSend();
                }

                @Override
                public void setKey(interfaces.ISession s, Message message) {
                }
            });
            session.setMessageHandler((s, msg) -> {
                try {
                    int seq = msg.reader().readInt();
                    inboundSeq.add(seq);
                    inbound50.countDown();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            SessionManager.gI().putSession(session);
            session.startCollect().startQueueHandler();

            // Send GET_SESSION_ID handshake from client
            DataOutputStream clientOut = new DataOutputStream(clientSock.getOutputStream());
            clientOut.writeByte(consts.Cmd_message.GET_SESSION_ID);
            clientOut.writeInt(0);
            clientOut.flush();

            long hsDeadline = System.currentTimeMillis() + 2000L;
            while (!session.isSenderStarted() && System.currentTimeMillis() < hsDeadline) {
                Thread.sleep(10L);
            }
            check(session.isSenderStarted(), "Sender started after GET_SESSION_ID handshake");
            equal(1L, fifoMetrics.snapshot().handshakesCompleted(), "Handshake metric recorded");

            // Stream 50 inbound packets (cmd 1) and verify exact FIFO processing order
            for (int i = 0; i < 50; i++) {
                clientOut.writeByte(1);
                clientOut.writeInt(4);
                clientOut.writeInt(i);
            }
            clientOut.flush();
            check(inbound50.await(3, TimeUnit.SECONDS), "All 50 inbound FIFO packets processed");
            equal(50L, inboundSeq.size(), "Inbound list holds all 50 sequence numbers");
            for (int i = 0; i < 50; i++) {
                equal((long) i, inboundSeq.get(i).longValue(), "Inbound order preserved at index " + i);
            }

            // Enqueue 50 outbound packets via session.sendMessage and read from client socket in exact FIFO order
            for (int i = 0; i < 50; i++) {
                Message outMsg = new Message((byte) 2);
                outMsg.writer().writeInt(i);
                session.sendMessage(outMsg);
            }
            DataInputStream clientIn = new DataInputStream(clientSock.getInputStream());
            for (int i = 0; i < 50; i++) {
                byte cmd = clientIn.readByte();
                int len = clientIn.readInt();
                byte[] payload = clientIn.readNBytes(len);
                equal(2L, cmd, "Outbound command matches at index " + i);
                int received = new DataInputStream(new ByteArrayInputStream(payload)).readInt();
                equal((long) i, received, "Outbound FIFO order preserved at index " + i);
            }

            NetworkMetrics.Snapshot fifoSnap = fifoMetrics.snapshot();
            equal(50L, fifoSnap.inboundProcessed(), "Recorded 50 inbound processed messages");
            equal(50L, fifoSnap.outboundSent(), "Recorded 50 outbound sent messages");
            check(fifoSnap.maxInboundQueueDepth() >= 1L, "Recorded max inbound queue depth");
            check(fifoSnap.maxOutboundQueueDepth() >= 1L, "Recorded max outbound queue depth");

            long closeStart = System.currentTimeMillis();
            session.disconnect();
            check(session.awaitWorkersTerminated(1000), "Workers shut down immediately without 33ms/5s polling hang");
            check(System.currentTimeMillis() - closeStart < 1000L, "Disconnect + wake completes under 1s");
            equal(0L, fifoMetrics.snapshot().inboundQueueDepth(), "Inbound queue depth zero after close");
            equal(0L, fifoMetrics.snapshot().outboundQueueDepth(), "Outbound queue depth zero after close");
        }

        // 3. Slow-reading client: bounded outbound queue enforces cap, drops overflow cleanly, and disconnects slow client
        NetworkMetrics slowMetrics = new NetworkMetrics();
        try (ServerSocket server = new ServerSocket(0);
             Socket clientSock = new Socket("127.0.0.1", server.getLocalPort());
             Socket accepted = server.accept()) {
            Session slowSession = new Session(accepted, slowMetrics);
            CountDownLatch writerEntered = new CountDownLatch(1);
            CountDownLatch releaseWriter = new CountDownLatch(1);
            slowSession.configureOutboundQueue(6, 3);
            slowSession.setSendCollect(new interfaces.IMessageSendCollect() {
                @Override
                public Message readMessage(interfaces.ISession session, DataInputStream dis) throws Exception {
                    return rawCodec.readMessage(session, dis);
                }

                @Override
                public void doSendMessage(interfaces.ISession session, DataOutputStream dos, Message msg) throws Exception {
                    writerEntered.countDown();
                    releaseWriter.await(2, TimeUnit.SECONDS);
                }

                @Override
                public byte readKey(interfaces.ISession session, byte b) {
                    return b;
                }

                @Override
                public byte writeKey(interfaces.ISession session, byte b) {
                    return b;
                }
            });
            SessionManager.gI().putSession(slowSession);
            slowSession.startSend();

            Message first = new Message((byte) 10);
            first.writer().writeInt(1);
            slowSession.sendMessage(first);
            check(writerEntered.await(2, TimeUnit.SECONDS), "Slow-writer worker started draining first outbound packet");

            int maxObservedQueue = 0;
            for (int i = 0; i < 20; i++) {
                Message spam = new Message((byte) 10);
                spam.writer().writeInt(i + 2);
                slowSession.sendMessage(spam);
                maxObservedQueue = Math.max(maxObservedQueue, slowSession.getOutboundQueueSize());
            }
            check(maxObservedQueue <= 6, "Outbound queue strictly bounded at capacity=6: max=" + maxObservedQueue);
            check(!slowSession.isConnected(), "Slow reader disconnected once consecutive overflow threshold exceeded");
            equal(1L, slowMetrics.snapshot().slowClientDisconnects(), "Slow-client disconnect metric incremented");
            check(slowMetrics.snapshot().outboundDropped() >= 3L, "Overflow outbound packets dropped & cleaned");
            releaseWriter.countDown();
            check(slowSession.awaitWorkersTerminated(2000), "Slow session threads exit cleanly");
            check(!SessionManager.gI().getSessions().contains(slowSession), "Slow session removed from SessionManager");
        }

        // 4. SessionManager thread-safety, reject disconnected Put, and findByID out of monotonic order
        SessionManager isolatedMgr = new SessionManager();
        try (ServerSocket server = new ServerSocket(0);
             Socket c1 = new Socket("127.0.0.1", server.getLocalPort());
             Socket a1 = server.accept();
             Socket c2 = new Socket("127.0.0.1", server.getLocalPort());
             Socket a2 = server.accept()) {
            Session s1 = new Session(a1, new NetworkMetrics());
            Session s2 = new Session("127.0.0.1", server.getLocalPort(), new NetworkMetrics()); // id = 31072002 (higher)
            try (Socket ignored = server.accept()) {
                check(isolatedMgr.putSession(s2), "Session with higher ID 31072002 accepted");
                check(isolatedMgr.putSession(s1), "Session with lower ID accepted after higher ID");
                check(isolatedMgr.findByID(s1.getID()) == s1, "findByID succeeds even when IDs are not monotonically ordered");
                check(isolatedMgr.findByID(s2.getID()) == s2, "findByID finds higher ID");

                s1.disconnect();
                check(!isolatedMgr.putSession(s1), "Disconnected session rejected by SessionManager.putSession (no orphans)");
                s2.disconnect();
                isolatedMgr.removeSession(s1);
                isolatedMgr.removeSession(s2);
                equal(0L, isolatedMgr.getNumSession(), "Isolated SessionManager clean after closing all sessions");
            }
        }
    }

    private static void testSharedStateConcurrencyAndCleanup() throws Exception {
        ensureDummySkillClasses();

        // 1a. ServerManager per-IP atomic cap, zero-removal on disconnect, and rejected session guard
        java.util.concurrent.ConcurrentHashMap<Object, Object> ipMap = new java.util.concurrent.ConcurrentHashMap<>();
        int maxPerIp = 5;
        CountDownLatch ipReady = new CountDownLatch(8);
        CountDownLatch ipGo = new CountDownLatch(1);
        AtomicInteger ipAcquired = new AtomicInteger();
        List<Thread> ipWorkers = new ArrayList<>();
        for (int t = 0; t < 8; t++) {
            Thread w = new Thread(() -> {
                ipReady.countDown();
                try {
                    ipGo.await(2, TimeUnit.SECONDS);
                    for (int k = 0; k < 4; k++) {
                        if (ServerManager.tryAcquireIpSlot(ipMap, "10.10.0.1", maxPerIp)) {
                            ipAcquired.incrementAndGet();
                        }
                    }
                } catch (InterruptedException ignored) {
                }
            });
            w.start();
            ipWorkers.add(w);
        }
        ipReady.await(2, TimeUnit.SECONDS);
        ipGo.countDown();
        for (Thread w : ipWorkers) {
            w.join(2000);
        }
        equal(5L, ipAcquired.get(), "Atomic IP limit allows exact maxPerIp connections");
        equal(5, ipMap.get("10.10.0.1"), "CLIENTS count matches admitted connections");

        for (int i = 0; i < 5; i++) {
            ServerManager.releaseIpSlot(ipMap, "10.10.0.1");
        }
        check(!ipMap.containsKey("10.10.0.1"), "CLIENTS removes IP key instead of keeping stale 0");

        try (ServerSocket listener = new ServerSocket(0);
             Socket sc1 = new Socket("127.0.0.1", listener.getLocalPort());
             Socket sa1 = listener.accept();
             Socket sc2 = new Socket("127.0.0.1", listener.getLocalPort());
             Socket sa2 = listener.accept()) {
            MySession rejectedSess = new MySession(sc1) {
                @Override
                public String getIP() {
                    return "10.10.0.99";
                }
            };
            MySession acceptedSess = new MySession(sc2) {
                @Override
                public String getIP() {
                    return "10.10.0.99";
                }
            };
            try {
                ServerManager.CLIENTS.put("10.10.0.99", 2);
                ServerManager.recordDisconnect(rejectedSess);
                ServerManager.recordDisconnect(rejectedSess);
                equal(2, ServerManager.CLIENTS.get("10.10.0.99"), "Unregistered/rejected session disconnect never decrements IP count");

                check(ServerManager.tryAcquireIpSlot(ServerManager.CLIENTS, "10.10.0.99", 5), "Accepted IP slot acquired");
                acceptedSess.markIpSlotRegistered();
                equal(3, ServerManager.CLIENTS.get("10.10.0.99"), "IP count incremented to 3");
                ServerManager.recordDisconnect(acceptedSess);
                ServerManager.recordDisconnect(acceptedSess);
                equal(2, ServerManager.CLIENTS.get("10.10.0.99"), "Duplicate disconnect decrements accepted session IP slot at most once");
            } finally {
                ServerManager.CLIENTS.remove("10.10.0.99");
                rejectedSess.disconnect();
                acceptedSess.disconnect();
            }

            // 1b. Client synchronized multi-index, rename update, and logout cleanup
            Client isolatedClient = Client.createIsolatedForTest();
            MySession cSess1 = new MySession(sc1);
            cSess1.userId = 51001;
            MySession cSess2 = new MySession(sc2);
            cSess2.userId = 51002;
            Player cp1 = tradePersistencePlayer(81001L, "AlphaOne");
            cp1.setSession(cSess1);
            Player cp2 = tradePersistencePlayer(81002L, "BetaTwo");
            cp2.setSession(cSess2);
            isolatedClient.put(cp1);
            isolatedClient.put(cp2);
            equal(cp1, isolatedClient.getPlayer("AlphaOne"), "Client finds player by initial name");
            equal(cp1, isolatedClient.getPlayerByUser(51001), "Client finds player by userId");

            String oldName = cp1.name;
            cp1.name = "AlphaRenamed";
            isolatedClient.refreshPlayerName(cp1, oldName, cp1.name);
            equal(null, isolatedClient.getPlayer("AlphaOne"), "Old player name removed from Client index after rename");
            equal(cp1, isolatedClient.getPlayer("AlphaRenamed"), "New player name indexed immediately");

            CountDownLatch cGo = new CountDownLatch(1);
            AtomicReference<Throwable> clientRaceErr = new AtomicReference<>();
            List<Thread> cThreads = new ArrayList<>();
            for (int t = 0; t < 4; t++) {
                final int idx = t;
                Thread th = new Thread(() -> {
                    try {
                        cGo.await(2, TimeUnit.SECONDS);
                        for (int k = 0; k < 50; k++) {
                            if (idx % 2 == 0) {
                                isolatedClient.put(cp2);
                            } else {
                                isolatedClient.getPlayersSnapshot();
                                isolatedClient.getPlayer(81002L);
                                isolatedClient.getPlayer("BetaTwo");
                            }
                        }
                    } catch (Throwable err) {
                        clientRaceErr.compareAndSet(null, err);
                    }
                });
                th.start();
                cThreads.add(th);
            }
            cGo.countDown();
            for (Thread th : cThreads) {
                th.join(2000);
            }
            check(clientRaceErr.get() == null, "Concurrent Client put & snapshot queries throw no exceptions");

            cp1.beforeDispose = true;
            cp1.idMark.setLoadedAllDataPlayer(false);
            NpcFactory.putMenuObject(cp1, "logoutMenuCtx");
            isolatedClient.removePlayer(cp1);
            equal(null, isolatedClient.getPlayer(81001L), "Client removes player by id on remove");
            equal(null, isolatedClient.getPlayer("AlphaRenamed"), "Client removes player by renamed name on remove");
            equal(null, isolatedClient.getPlayerByUser(51001), "Client removes player by userId on remove");
            equal(1, isolatedClient.getPlayers().size(), "Client list holds remaining player cleanly");
            equal(null, NpcFactory.getMenuObject(cp1), "Client remove clears leftover NpcFactory menu context");
            cp2.beforeDispose = true;
            cp2.idMark.setLoadedAllDataPlayer(false);
            isolatedClient.removePlayer(cp2);
            cSess1.disconnect();
            cSess2.disconnect();
        }

        // 2. Zone & BossManager concurrent add/remove/snapshot iteration without CME or duplicates
        map.Map concurrentMap = new map.Map(0, "ConcurrentZoneMap", (byte) 0, (byte) 1, (byte) 1, (byte) 0, (byte) 0,
                new int[1][1], new int[0], 1, 20, new ArrayList<>());
        Zone sharedZone = concurrentMap.zones.get(0);
        BossManager isolatedBossMgr = new BossManager();
        BossData bData = new BossData("SyncBoss", ConstPlayer.XAYDA,
                new short[]{1, 2, 3, -1, -1, -1}, 1000, new int[]{10_000},
                new int[]{0}, new int[][]{{Skill.DRAGON, 1, 100}},
                new String[]{}, new String[]{}, new String[]{}, 0);
        Boss transientBoss = new Boss(-99051, bData) {
            @Override
            public void update() {
            }

            @Override
            public void active() {
            }

            @Override
            public void checkPlayerDie(Player player) {
            }
        };
        transientBoss.zone = sharedZone;
        sharedZone.addPlayer(transientBoss);
        sharedZone.addPlayer(transientBoss);
        equal(1, sharedZone.getBosses().size(), "Zone deduplicates repeated addPlayer calls on same boss");
        isolatedBossMgr.addBoss(transientBoss);
        isolatedBossMgr.addBoss(transientBoss);
        equal(1, isolatedBossMgr.getBossCount(), "BossManager deduplicates repeated addBoss calls");

        AtomicReference<Throwable> zbErr = new AtomicReference<>();
        CountDownLatch zbGo = new CountDownLatch(1);
        List<Thread> zbThreads = new ArrayList<>();
        for (int t = 0; t < 6; t++) {
            final int id = t;
            Thread th = new Thread(() -> {
                try {
                    zbGo.await(2, TimeUnit.SECONDS);
                    Player probe = tradePersistencePlayer(82000L + id, "ZPlayer" + id);
                    Boss localBoss = new Boss(-99100 - id, bData) {
                        @Override
                        public void update() {
                        }

                        @Override
                        public void active() {
                        }

                        @Override
                        public void checkPlayerDie(Player player) {
                        }
                    };
                    for (int iter = 0; iter < 120; iter++) {
                        sharedZone.addPlayer(probe);
                        isolatedBossMgr.addBoss(localBoss);
                        for (Player ignoredPl : sharedZone.getPlayers()) {
                            // Defensive snapshot iteration
                        }
                        for (Boss ignoredBoss : isolatedBossMgr.getBossesSnapshot()) {
                            // Defensive snapshot iteration
                        }
                        isolatedBossMgr.getBossById((int) localBoss.id);
                        sharedZone.getRandomPlayerInMap();
                        sharedZone.removePlayer(probe);
                        isolatedBossMgr.removeBoss(localBoss);
                    }
                } catch (Throwable err) {
                    zbErr.compareAndSet(null, err);
                }
            });
            th.start();
            zbThreads.add(th);
        }
        zbGo.countDown();
        for (Thread th : zbThreads) {
            th.join(4000);
        }
        check(zbErr.get() == null, "Concurrent Zone & BossManager operations throw zero exceptions: " + zbErr.get());
        sharedZone.removePlayer(transientBoss);
        isolatedBossMgr.removeBoss(transientBoss);

        // 3. PVPManager, TransactionService single Trade tick, and 3 tournament managers
        Player tp1 = tradePersistencePlayer(83001L, "FightOne");
        Player tp2 = tradePersistencePlayer(83002L, "FightTwo");
        Player tp3 = tradePersistencePlayer(83003L, "FightThree");
        tp1.zone = sharedZone;
        tp2.zone = sharedZone;
        tp3.zone = sharedZone;

        PVPManager pvpMgr = PVPManager.createIsolatedForTest();
        PVP nullP1Match = new PVP(TYPE_PVP.THACH_DAU, null, tp2) {
            @Override
            public void finish() {}
            @Override
            public void update() {}
            @Override
            public void reward(Player plWin) {}
            @Override
            public void sendResult(Player plLose, TYPE_LOSE_PVP typeLose) {}
        };
        check(!pvpMgr.tryAddPVP(nullP1Match), "PVPManager rejects match with null participant");
        equal(null, pvpMgr.getPVP(tp1), "PVPManager.getPVP handles missing/null entries without NPE");

        AtomicInteger pvpAdmitted = new AtomicInteger();
        CountDownLatch pvpGo = new CountDownLatch(1);
        List<Thread> pvpThreads = new ArrayList<>();
        for (int t = 0; t < 4; t++) {
            final Player opponent = (t % 2 == 0) ? tp2 : tp3;
            Thread th = new Thread(() -> {
                try {
                    pvpGo.await(2, TimeUnit.SECONDS);
                    PVP match = new PVP(TYPE_PVP.THACH_DAU, tp1, opponent) {
                        @Override
                        protected void changeToTypePK() {}
                        @Override
                        public void finish() {}
                        @Override
                        public void update() {}
                        @Override
                        public void reward(Player plWin) {}
                        @Override
                        public void sendResult(Player plLose, TYPE_LOSE_PVP typeLose) {}
                    };
                    if (pvpMgr.tryAddPVP(match)) {
                        pvpAdmitted.incrementAndGet();
                    }
                } catch (InterruptedException ignored) {
                }
            });
            th.start();
            pvpThreads.add(th);
        }
        pvpGo.countDown();
        for (Thread th : pvpThreads) {
            th.join(2000);
        }
        equal(1L, pvpAdmitted.get(), "PVPManager allows at most 1 active PVP for overlapping player");
        PVP activePvp = pvpMgr.getPVP(tp1);
        check(activePvp != null, "PVPManager retrieves active match by participant");
        activePvp.start();
        activePvp.lose(tp1, TYPE_LOSE_PVP.DEAD);
        pvpMgr.tickOnce();
        equal(0, pvpMgr.getActiveCount(), "PVPManager.tickOnce prunes finished match");

        AtomicInteger tradeTicks = new AtomicInteger();
        Trade countedTrade = TransactionService.tryStartTrade(tp1, tp2, (a, b) -> new Trade(a, b, () -> null) {
            @Override
            public void update() {
                tradeTicks.incrementAndGet();
            }
        });
        check(countedTrade != null, "TransactionService.tryStartTrade creates trade atomically");
        check(TransactionService.tryStartTrade(tp1, tp3, (a, b) -> new Trade(a, b, () -> null)) == null,
                "TransactionService.tryStartTrade rejects busy participant");
        TransactionService.gI().tickActiveTradesOnce();
        equal(1L, tradeTicks.get(), "TransactionService updates two-player Trade once per tick instead of twice");
        countedTrade.dispose();
        check(!TransactionService.gI().check(tp1) && !TransactionService.gI().check(tp2),
                "Trade.dispose removes both players from PLAYER_TRADE");

        The23rdMartialArtCongressManager dhvtMgr = The23rdMartialArtCongressManager.gI();
        The23rdMartialArtCongress nullPlayerCongress = new The23rdMartialArtCongress() {
            @Override
            public void update() {
            }
        };
        dhvtMgr.add(nullPlayerCongress);
        check(!dhvtMgr.plCheck(tp1), "The23rdMartialArtCongressManager.plCheck skips match with null player safely");
        dhvtMgr.remove(nullPlayerCongress);

        DeathOrAliveArena arena = new DeathOrAliveArena() {
            @Override
            public void update() {
            }
        };
        arena.setZone(sharedZone);
        DeathOrAliveArenaManager arenaMgr = DeathOrAliveArenaManager.gI();
        arenaMgr.add(arena);
        arenaMgr.add(arena);
        equal(arena, arenaMgr.getVDST(sharedZone), "DeathOrAliveArenaManager finds arena by zone");
        arenaMgr.remove(arena);

        WorldMartialArtsTournamentManager wmatMgr = WorldMartialArtsTournamentManager.createIsolatedForTest();
        CountDownLatch regGo = new CountDownLatch(1);
        AtomicInteger regCount = new AtomicInteger();
        List<Thread> regThreads = new ArrayList<>();
        for (int t = 0; t < 8; t++) {
            Thread th = new Thread(() -> {
                try {
                    regGo.await(2, TimeUnit.SECONDS);
                    if (wmatMgr.tryRegisterPlayer(77001L)) {
                        regCount.incrementAndGet();
                    }
                } catch (InterruptedException ignored) {
                }
            });
            th.start();
            regThreads.add(th);
        }
        regGo.countDown();
        for (Thread th : regThreads) {
            th.join(2000);
        }
        equal(1L, regCount.get(), "WMAT tryRegisterPlayer atomically deduplicates concurrent registration");
        equal(1, wmatMgr.getRegisteredCount(), "WMAT listReg holds single entry");
        wmatMgr.updateChatText();
        equal(3, wmatMgr.getChatTextSnapshot().size(), "WMAT chatText snapshot stays consistent");
        check(wmatMgr.unregisterPlayer(77001L), "WMAT unregisterPlayer removes registered player");
        check(!wmatMgr.isPlayerRegistered(77001L), "WMAT player absent after unregister");

        // 4. NpcFactory menu TTL/session/cancel/exitMap, SummonDragon pl_dragonStar cleanup, ChatGlobalService bound
        try (ServerSocket listener = new ServerSocket(0);
             Socket sc1 = new Socket("127.0.0.1", listener.getLocalPort());
             Socket sa1 = listener.accept();
             Socket sc2 = new Socket("127.0.0.1", listener.getLocalPort());
             Socket sa2 = listener.accept()) {
            MySession sA = new MySession(sc1);
            MySession sB = new MySession(sc2);
            tp1.setSession(sA);

            NpcFactory.putMenuObject(tp1, "ttlPayload", 30L);
            equal("ttlPayload", NpcFactory.getMenuObject(tp1), "Fresh NpcFactory menu context readable");
            Thread.sleep(60);
            equal(null, NpcFactory.getMenuObject(tp1), "Expired NpcFactory menu context auto-cleaned");
            check(!NpcFactory.PLAYERID_OBJECT.containsKey(tp1.id), "Expired entry removed from PLAYERID_OBJECT");

            NpcFactory.putMenuObject(tp1, "sessionScoped", 60_000L);
            tp1.setSession(sB);
            equal(null, NpcFactory.getMenuObject(tp1), "Session mismatch clears stale NpcFactory menu context");

            tp1.setSession(sA);
            NpcFactory.putMenuObject(tp1, "exitPayload");
            tp1.zone = sharedZone;
            sharedZone.addPlayer(tp1);
            ChangeMapService.gI().exitMap(tp1);
            check(!NpcFactory.PLAYERID_OBJECT.containsKey(tp1.id), "ChangeMapService.exitMap clears NpcFactory context");

            NpcFactory.putMenuObject(tp1, "ignorePayload");
            tp1.idMark.setIndexMenu(ConstNpc.IGNORE_MENU);
            Npc conMeoNpc = NpcManager.getNpc(ConstNpc.CON_MEO);
            if (conMeoNpc != null) {
                conMeoNpc.confirmMenu(tp1, 0);
                check(!NpcFactory.PLAYERID_OBJECT.containsKey(tp1.id), "IGNORE_MENU clears NpcFactory context");
            } else {
                NpcFactory.clearMenuObject(tp1.id);
            }

            SummonDragon isolatedDragon = SummonDragon.createForTest();
            isolatedDragon.openMenuSummonShenron(tp1, (byte) 2);
            equal(1, isolatedDragon.getTrackedSelectionsCount(), "SummonDragon tracks player star selection");
            equal(Byte.valueOf((byte) 2), isolatedDragon.getPlayerSelectionForTest(tp1.id), "SummonDragon resolves star by player id");
            isolatedDragon.shenronLeave(tp1, SummonDragon.TIME_UP);
            equal(0, isolatedDragon.getTrackedSelectionsCount(), "SummonDragon.shenronLeave removes pl_dragonStar entry");
            isolatedDragon.openMenuSummonShenron(tp1, (byte) 3);
            isolatedDragon.clearPlayerSelection(tp1.id);
            equal(0, isolatedDragon.getTrackedSelectionsCount(), "clearPlayerSelection cleans pl_dragonStar after disconnect");

            while (tp1.inventory.itemsBody.size() < 12) {
                tp1.inventory.itemsBody.add(new Item());
            }
            ChatGlobalService isolatedChat = ChatGlobalService.createIsolatedForTest();
            CountDownLatch chatGo = new CountDownLatch(1);
            AtomicInteger chatAccepted = new AtomicInteger();
            List<Thread> chatThreads = new ArrayList<>();
            for (int t = 0; t < 5; t++) {
                final int kind = t;
                Thread th = new Thread(() -> {
                    try {
                        chatGo.await(2, TimeUnit.SECONDS);
                        for (int k = 0; k < 50; k++) {
                            boolean ok = switch (kind % 3) {
                                case 0 -> isolatedChat.ThongBaoRoiDo(tp1, "Drop #" + kind + "-" + k);
                                case 1 -> isolatedChat.ThongBaoDapDo(tp1, "Upgrade #" + kind + "-" + k);
                                default -> isolatedChat.chatVip(tp1, "VIP #" + kind + "-" + k);
                            };
                            if (ok) {
                                chatAccepted.incrementAndGet();
                            }
                        }
                    } catch (InterruptedException ignored) {
                    }
                });
                th.start();
                chatThreads.add(th);
            }
            chatGo.countDown();
            for (Thread th : chatThreads) {
                th.join(2000);
            }
            equal((long) ChatGlobalService.getMaxWaitCapacity(), chatAccepted.get(),
                    "All ChatGlobalService queue channels strictly enforce COUNT_WAIT capacity");
            equal(ChatGlobalService.getMaxWaitCapacity(), isolatedChat.getWaitingCount(),
                    "Waiting chat queue bounded at COUNT_WAIT");
            check(isolatedChat.tickOnce() == 1, "ChatGlobalService.tickOnce drains queued item cleanly");
            equal(ChatGlobalService.getMaxWaitCapacity() - 1, isolatedChat.getWaitingCount(),
                    "Waiting queue count decrements after tickOnce");
            sA.disconnect();
            sB.disconnect();
        } finally {
            NpcFactory.clearMenuObject(tp1.id);
            Input.clearMenuObject(tp1.id);
        }
    }

    private static void check(boolean condition, String message) {
        assertions++;
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void equal(Object expected, Object actual, String message) {
        assertions++;
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + ": expected=" + expected + ", actual=" + actual);
        }
    }

    private static void equal(long expected, long actual, String message) {
        assertions++;
        if (expected != actual) {
            throw new AssertionError(message + ": expected=" + expected + ", actual=" + actual);
        }
    }

    private static void throwsType(Class<? extends Throwable> expected, Runnable action, String message) {
        assertions++;
        try {
            action.run();
        } catch (Throwable actual) {
            if (expected.isInstance(actual)) {
                return;
            }
            throw new AssertionError(message + ": wrong exception " + actual, actual);
        }
        throw new AssertionError(message + ": expected " + expected.getSimpleName());
    }
}
