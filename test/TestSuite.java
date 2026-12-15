import consts.ConstMap;
import consts.ConstNpc;
import consts.ConstPlayer;
import data.ImageRequestPolicy;
import data.JdbcExecutor;
import data.JdbcTransaction;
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
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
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
import network.Message;
import network.MySession;
import npc.MagicTree;
import npc.Npc;
import npc.NpcFactory;
import npc.NpcOpenPolicy;
import npc.OttSettlement;
import player.Player;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;
import item.Item;
import map.ItemMap;
import map.Zone;
import map.Service.ChangeMapService;
import map.Service.ItemMapService;
import map.Service.NpcManager;
import matches.PVPService;
import matches.TYPE_LOSE_PVP;
import matches.ThachDau;
import player.system.Template.ItemTemplate;
import player.system.Template.ItemOptionTemplate;
import player.Inventory;
import player.system.GiftCode;
import player.system.GiftCodeRewardPlan;
import player.PointUpgradeCost;
import services.func.Input;
import services.func.LuckyRound;
import services.func.TradeSettlement;
import services.func.TradeApproval;
import services.func.TradePersistence;
import server.Client;
import server.Manager;
import shop.ShopCostPayment;
import player.system.Template.AchievementQuest;
import player.system.Template.AchievementTemplate;

public final class TestSuite {

    private static int assertions;

    public static void main(String[] args) throws Exception {
        try {
            testShopCostPayment();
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
            session.isAdmin = true;
            check(player.isAdmin(), "admin session accepted");
            player.setSession(null);
            check(!player.isAdmin(), "missing session denied");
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
            Client.gI().getPlayers().remove(receiver);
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
