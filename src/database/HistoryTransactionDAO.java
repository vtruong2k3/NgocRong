package database;
import data.BlackGokuManager;
import data.JdbcExecutor;
import data.JdbcTransaction;
import item.Item;
import player.Player;
import utils.TimeUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HistoryTransactionDAO {

    public static void insert(Player pl1, Player pl2,
            int goldP1, int goldP2, List<Item> itemP1, List<Item> itemP2,
            List<Item> bag1Before, List<Item> bag2Before,
            List<Item> bag1After,
            List<Item> bag2After,
            long gold1Before, long gold2Before, long gold1After, long gold2After) {
        try (Connection con = BlackGokuManager.getConnection()) {
            JdbcTransaction.execute(con, transactionConnection -> {
                insert(transactionConnection, pl1, pl2, goldP1, goldP2, itemP1, itemP2,
                        bag1Before, bag2Before, bag1After, bag2After,
                        gold1Before, gold2Before, gold1After, gold2After);
                return null;
            });
        } catch (Exception ex) {
        }
    }

    public static void insert(Connection con, Player pl1, Player pl2,
            int goldP1, int goldP2, List<Item> itemP1, List<Item> itemP2,
            List<Item> bag1Before, List<Item> bag2Before,
            List<Item> bag1After,
            List<Item> bag2After,
            long gold1Before, long gold2Before, long gold1After, long gold2After) throws SQLException {
        if (con == null || pl1 == null || pl2 == null || itemP1 == null || itemP2 == null
                || bag1Before == null || bag2Before == null || bag1After == null || bag2After == null) {
            throw new IllegalArgumentException("trade history arguments are required");
        }
        if (con.getAutoCommit()) {
            throw new SQLException("trade history must share the caller's transaction");
        }
        String player1 = pl1.name + " (" + pl1.id + ")";
        String player2 = pl2.name + " (" + pl2.id + ")";
        String itemPlayer1 = describeTradeItems(goldP1, itemP1);
        String itemPlayer2 = describeTradeItems(goldP2, itemP2);
        String beforeTran1 = "";
        String beforeTran2 = "";
        for (Item item : bag1Before) {
            if (item.isNotNullItem()) {
                beforeTran1 += item.template.name + " (x" + item.quantity + "),";
            }
        }
        for (Item item : bag2Before) {
            if (item.isNotNullItem()) {
                beforeTran2 += item.template.name + " (x" + item.quantity + "),";
            }
        }
        String afterTran1 = "";
        String afterTran2 = "";
        for (Item item : bag1After) {
            if (item.isNotNullItem()) {
                afterTran1 += item.template.name + " (x" + item.quantity + "),";
            }
        }
        for (Item item : bag2After) {
            if (item.isNotNullItem()) {
                afterTran2 += item.template.name + " (x" + item.quantity + "),";
            }
        }
        JdbcExecutor.executeUpdate(con,
                "INSERT INTO history_transaction (player_1, player_2, item_player_1, item_player_2, bag_1_before_tran, bag_2_before_tran, bag_1_after_tran, bag_2_after_tran, time_tran) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                player1, player2, itemPlayer1, itemPlayer2, beforeTran1, beforeTran2, afterTran1, afterTran2,
                new Timestamp(System.currentTimeMillis()));
    }

    private static String describeTradeItems(int gold, List<Item> items) {
        StringBuilder description = new StringBuilder("Gold: ").append(gold).append(", ");
        Map<Integer, Long> quantitiesByTemplate = new LinkedHashMap<>();
        Map<Integer, String> namesByTemplate = new LinkedHashMap<>();
        for (Item item : items) {
            if (item == null || !item.isNotNullItem()) {
                continue;
            }
            int templateId = item.template.id;
            namesByTemplate.putIfAbsent(templateId, item.template.name);
            quantitiesByTemplate.merge(templateId, (long) item.quantityGD, Long::sum);
        }
        quantitiesByTemplate.forEach((templateId, quantity) -> description
                .append(namesByTemplate.get(templateId)).append(" (x").append(quantity).append("),"));
        return description.toString();
    }

    public static void deleteHistory() {
        PreparedStatement ps = null;
        try (Connection con = BlackGokuManager.getConnection();) {
            ps = con.prepareStatement("delete from history_transaction where time_tran < '"
                    + TimeUtil.getTimeBeforeCurrent(3 * 24 * 60 * 60 * 1000, "yyyy-MM-dd") + "'");
            ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
        } finally {
            try {
                ps.close();
            } catch (SQLException ex) {
            }
        }
    }

}
