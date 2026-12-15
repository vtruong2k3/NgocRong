package database;

import item.Item.ItemOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.JSONValue;
import player.system.ConsignItem;

/**
 * Durable parameterized persistence and state-transition helpers for {@code shop_ky_gui}.
 */
public final class ConsignShopDAO {

    private ConsignShopDAO() {
    }

    /** Ensures legacy installations have AUTO_INCREMENT on {@code id} and nullable {@code buyer_id}. */
    public static void ensureSchema(Connection con) throws SQLException {
        if (con == null) {
            throw new IllegalArgumentException("connection is required");
        }
        boolean hasBuyerId = false;
        boolean hasAutoIncrement = false;
        String columnQuery = "SELECT COLUMN_NAME, EXTRA FROM INFORMATION_SCHEMA.COLUMNS "
                + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_ky_gui'";
        try (PreparedStatement ps = con.prepareStatement(columnQuery);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String col = rs.getString("COLUMN_NAME");
                if ("buyer_id".equalsIgnoreCase(col)) {
                    hasBuyerId = true;
                }
                if ("id".equalsIgnoreCase(col)) {
                    String extra = rs.getString("EXTRA");
                    hasAutoIncrement = extra != null && extra.toLowerCase().contains("auto_increment");
                }
            }
        }
        if (!hasBuyerId) {
            try (Statement st = con.createStatement()) {
                st.execute("ALTER TABLE `shop_ky_gui` ADD COLUMN `buyer_id` int(11) DEFAULT NULL");
            }
        }
        if (!hasAutoIncrement) {
            try (Statement st = con.createStatement()) {
                st.execute("ALTER TABLE `shop_ky_gui` MODIFY `id` int(11) NOT NULL AUTO_INCREMENT");
            }
        }
    }

    /** Encodes item options into JSON objects {@code [{"id":..,"param":..}]} matching loader format. */
    @SuppressWarnings("unchecked")
    public static String encodeOptions(List<ItemOption> options) {
        JSONArray array = new JSONArray();
        if (options != null) {
            for (ItemOption op : options) {
                if (op != null && op.optionTemplate != null) {
                    JSONObject obj = new JSONObject();
                    obj.put("id", op.optionTemplate.id);
                    obj.put("param", op.param);
                    array.add(obj);
                }
            }
        }
        return array.toJSONString();
    }

    /** Decodes {@code itemOption} JSON arrays defensively into {@link ItemOption} instances. */
    public static List<ItemOption> decodeOptions(String json) {
        List<ItemOption> options = new ArrayList<>();
        if (json == null || json.isBlank()) {
            return options;
        }
        Object parsed = JSONValue.parse(json);
        if (!(parsed instanceof JSONArray array)) {
            return options;
        }
        for (Object entry : array) {
            if (!(entry instanceof JSONObject obj)) {
                continue;
            }
            Object rawId = obj.get("id");
            Object rawParam = obj.get("param");
            if (rawId == null || rawParam == null) {
                continue;
            }
            int idOption = Integer.parseInt(rawId.toString());
            int param = Integer.parseInt(rawParam.toString());
            options.add(new ItemOption(idOption, param));
        }
        return options;
    }

    /** Checks allowed finite-state transitions for a consign listing. */
    public static boolean isAllowedTransition(int fromStatus, int toStatus) {
        return switch (fromStatus) {
            case ConsignItem.STATUS_SELLING ->
                toStatus == ConsignItem.STATUS_SOLD || toStatus == ConsignItem.STATUS_CANCELLED;
            case ConsignItem.STATUS_SOLD ->
                toStatus == ConsignItem.STATUS_CLAIMED;
            default -> false;
        };
    }

    /** Inserts a new active listing inside a transaction and returns the DB-assigned short-compatible ID. */
    public static int insertListing(Connection con, ConsignItem item) throws SQLException {
        if (con == null || item == null) {
            throw new IllegalArgumentException("connection and item are required");
        }
        if (con.getAutoCommit()) {
            throw new SQLException("consign listing insert must share the caller's transaction");
        }
        String sql = "INSERT INTO `shop_ky_gui` "
                + "(`player_id`, `player_name`, `tab`, `item_id`, `gold`, `gem`, `quantity`, `itemOption`, `lastTime`, `isBuy`, `buyer_id`) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NULL)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.player_sell);
            ps.setString(2, item.playerName != null ? item.playerName : "");
            ps.setInt(3, item.tab);
            ps.setInt(4, item.itemId);
            ps.setInt(5, item.goldSell);
            ps.setInt(6, item.gemSell);
            ps.setInt(7, item.quantity);
            ps.setString(8, encodeOptions(item.options));
            ps.setLong(9, item.lasttime);
            ps.setInt(10, ConsignItem.STATUS_SELLING);
            int affected = ps.executeUpdate();
            if (affected != 1) {
                throw new SQLException("unexpected insert row count: " + affected);
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("missing generated id for shop_ky_gui insert");
                }
                int generatedId = keys.getInt(1);
                if (generatedId <= 0 || generatedId > Short.MAX_VALUE) {
                    throw new SQLException("generated consign order id out of short protocol range: " + generatedId);
                }
                return generatedId;
            }
        }
    }

    /** Atomically advances an order from {@code expectedStatus} to {@code nextStatus} if the DB row matches. */
    public static boolean transitionStatus(Connection con, int orderId, int expectedStatus, int nextStatus,
            Integer requiredSellerId, Integer buyerId) throws SQLException {
        if (con == null) {
            throw new IllegalArgumentException("connection is required");
        }
        if (con.getAutoCommit()) {
            throw new SQLException("consign status update must share the caller's transaction");
        }
        if (!isAllowedTransition(expectedStatus, nextStatus)) {
            throw new IllegalStateException("illegal consign status transition: " + expectedStatus + " -> " + nextStatus);
        }
        StringBuilder sql = new StringBuilder("UPDATE `shop_ky_gui` SET `isBuy` = ?");
        if (buyerId != null) {
            sql.append(", `buyer_id` = ?");
        }
        sql.append(" WHERE `id` = ? AND `isBuy` = ?");
        if (requiredSellerId != null) {
            sql.append(" AND `player_id` = ?");
        }
        try (PreparedStatement ps = con.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setInt(idx++, nextStatus);
            if (buyerId != null) {
                ps.setInt(idx++, buyerId);
            }
            ps.setInt(idx++, orderId);
            ps.setInt(idx++, expectedStatus);
            if (requiredSellerId != null) {
                ps.setInt(idx++, requiredSellerId);
            }
            return ps.executeUpdate() == 1;
        }
    }

    /** Updates {@code lastTime} for a seller's active listing during an up-top transaction. */
    public static boolean updateLastTime(Connection con, int orderId, int sellerId, long newLastTime) throws SQLException {
        if (con == null) {
            throw new IllegalArgumentException("connection is required");
        }
        if (con.getAutoCommit()) {
            throw new SQLException("consign lastTime update must share the caller's transaction");
        }
        String sql = "UPDATE `shop_ky_gui` SET `lastTime` = ? WHERE `id` = ? AND `player_id` = ? AND `isBuy` = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, newLastTime);
            ps.setInt(2, orderId);
            ps.setInt(3, sellerId);
            ps.setInt(4, ConsignItem.STATUS_SELLING);
            return ps.executeUpdate() == 1;
        }
    }

    /** Non-destructively upserts an active listing without truncating historical rows. */
    public static void upsertActiveOrder(Connection con, ConsignItem item) throws SQLException {
        if (con == null || item == null) {
            return;
        }
        if (con.getAutoCommit()) {
            throw new SQLException("consign upsert must share the caller's transaction");
        }
        if (item.id <= 0) {
            int id = insertListing(con, item);
            item.id = id;
            return;
        }
        String sql = "INSERT INTO `shop_ky_gui` "
                + "(`id`, `player_id`, `player_name`, `tab`, `item_id`, `gold`, `gem`, `quantity`, `itemOption`, `lastTime`, `isBuy`, `buyer_id`) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "`player_name` = VALUES(`player_name`), `lastTime` = VALUES(`lastTime`), "
                + "`isBuy` = VALUES(`isBuy`), `buyer_id` = VALUES(`buyer_id`)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, item.id);
            ps.setInt(2, item.player_sell);
            ps.setString(3, item.playerName != null ? item.playerName : "");
            ps.setInt(4, item.tab);
            ps.setInt(5, item.itemId);
            ps.setInt(6, item.goldSell);
            ps.setInt(7, item.gemSell);
            ps.setInt(8, item.quantity);
            ps.setString(9, encodeOptions(item.options));
            ps.setLong(10, item.lasttime);
            ps.setInt(11, item.status);
            if (item.buyerId != null) {
                ps.setInt(12, item.buyerId);
            } else {
                ps.setNull(12, java.sql.Types.INTEGER);
            }
            ps.executeUpdate();
        }
    }
}
