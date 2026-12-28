package database;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.sql.Connection;
import java.sql.SQLException;

import data.BlackGokuManager;
import data.JdbcExecutor;
import data.JdbcTransaction;
import matches.The23rdMartialArtCongress.SuperRank;
import matches.The23rdMartialArtCongress.SuperRankBuilder;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import player.Player;
import org.json.simple.parser.JSONParser;
import utils.Logger;
import utils.TimeUtil;
import utils.Util;
import data.BlackGokuResultSet;

public class SuperRankDAO {

    public static List<SuperRankBuilder> getPlayerListInRankRange(int rank, int limit) {

        List<SuperRankBuilder> list = new ArrayList<>();
        try {
            BlackGokuResultSet rs = BlackGokuManager.executeQuery("SELECT * FROM super_rank WHERE rank <= ? AND rank > 0 ORDER BY rank DESC LIMIT ?", Math.max(rank, 10), limit);
            while (rs.next()) {
                list.add(readData(rs));
            }
        } catch (Exception e) {
        }
        try {
            int rand = random(rank);
            if (rand != -1) {
                BlackGokuResultSet rs = BlackGokuManager.executeQuery("SELECT * FROM super_rank WHERE rank = ? LIMIT 1", rand);
                if (rs.first()) {
                    list.add(readData(rs));
                }
            }
        } catch (Exception e) {
        }
        Collections.reverse(list);
        return list;
    }


    public static List<SuperRankBuilder> getPlayerListInRank(int rank, int limit) {
        List<SuperRankBuilder> list = new ArrayList<>();
        try {
            BlackGokuResultSet rs = BlackGokuManager.executeQuery("SELECT * FROM super_rank WHERE rank > 0 ORDER BY rank ASC LIMIT ?", limit);
            while (rs.next()) {
                list.add(readData(rs));
            }
        } catch (Exception e) {
        }
        try {
            if (rank > 100) {
                BlackGokuResultSet rs = BlackGokuManager.executeQuery("SELECT * FROM super_rank WHERE rank > ? AND rank < ? ORDER BY rank ASC LIMIT 4", rank - 3, rank + 2);
                while (rs.next()) {
                    list.add(readData(rs));
                }
            }
        } catch (Exception e) {
        }
        return list;
    }


    public static int random(int rank) {
        if (rank > 10000) {
            return Util.nextInt(6666, 10000);
        } else if (rank > 6666) {
            return Util.nextInt(3333, 6666);
        } else if (rank > 3333) {
            return Util.nextInt(1000, 3333);
        } else if (rank > 1000) {
            return Util.nextInt(666, 1000);
        } else if (rank > 666) {
            return Util.nextInt(333, 666);
        } else if (rank > 333) {
            return Util.nextInt(100, 333);
        }
        return -1;
    }

    public record HistoryEntry(String event, long timestamp) {
    }

    /** Parses super-rank history from either JSON objects or legacy string-encoded objects, preserving valid order. */
    public static List<HistoryEntry> parseHistoryEntries(String historyJson) {
        List<HistoryEntry> entries = new ArrayList<>();
        if (historyJson == null || historyJson.trim().isEmpty()) {
            return entries;
        }
        try {
            Object parsed = new JSONParser().parse(historyJson);
            if (!(parsed instanceof JSONArray historyList)) {
                return entries;
            }
            for (Object item : historyList) {
                JSONObject obj = toHistoryObject(item);
                if (obj == null) {
                    continue;
                }
                Object eventRaw = obj.get("event");
                Object tsRaw = obj.get("timestamp");
                if (!(eventRaw instanceof String eventText) || eventText.isEmpty() || !(tsRaw instanceof Number tsNum)) {
                    continue;
                }
                entries.add(new HistoryEntry(eventText, tsNum.longValue()));
            }
        } catch (Exception e) {
            Logger.logException(SuperRankDAO.class, e);
        }
        return entries;
    }

    private static JSONObject toHistoryObject(Object item) {
        if (item instanceof JSONObject obj) {
            return obj;
        }
        if (item instanceof String jsonStr) {
            try {
                Object parsed = new JSONParser().parse(jsonStr);
                if (parsed instanceof JSONObject obj) {
                    return obj;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    /** Serializes super-rank history entries directly as JSONObjects with matching timestamps. */
    @SuppressWarnings("unchecked")
    public static JSONArray serializeHistory(List<String> events, List<Long> timestamps, long fallbackTimestamp) {
        JSONArray historyList = new JSONArray();
        if (events == null) {
            return historyList;
        }
        for (int i = 0; i < events.size(); i++) {
            String event = events.get(i);
            if (event == null || event.isEmpty()) {
                continue;
            }
            long timestamp = (timestamps != null && i < timestamps.size() && timestamps.get(i) != null)
                    ? timestamps.get(i)
                    : fallbackTimestamp;
            JSONObject history = new JSONObject();
            history.put("event", event);
            history.put("timestamp", timestamp);
            historyList.add(history);
        }
        return historyList;
    }

    public static SuperRankBuilder readData(BlackGokuResultSet rs) throws Exception {

        SuperRankBuilder superRankbuilder = new SuperRankBuilder();

        if (rs != null) {
            superRankbuilder.setId(rs.getInt("player_id"));
            superRankbuilder.setName(rs.getString("name"));
            superRankbuilder.setRank(rs.getInt("rank"));
            superRankbuilder.setLastPKTime(rs.getLong("last_pk_time"));
            superRankbuilder.setLastTimeReward(rs.getLong("last_reward_time"));
            superRankbuilder.setTicket(rs.getInt("ticket"));

            StringBuilder text = new StringBuilder();
            JSONParser parser = new JSONParser();
            JSONObject info;

            try {
                info = (JSONObject) parser.parse(rs.getString("info"));
                if (info != null) {
                    superRankbuilder.setHead(((Number) info.get("head")).intValue());
                    superRankbuilder.setBody(((Number) info.get("body")).intValue());
                    superRankbuilder.setLeg(((Number) info.get("leg")).intValue());
                    text.append("HP: ").append(Util.formatNumber(((Number) info.get("hp")).intValue())).append("\n");
                    text.append("Sức đánh: ").append(Util.formatNumber(((Number) info.get("dame")).intValue())).append("\n");
                    text.append("Giáp: ").append(Util.formatNumber(((Number) info.get("def")).intValue())).append("\n");
                }
            } catch (Exception e) {
            }

            List<HistoryEntry> entries = parseHistoryEntries(rs.getString("history"));
            text.append(rs.getInt("win")).append(":").append(rs.getInt("lose"));
            for (HistoryEntry entry : entries) {
                text.append("\n").append(entry.event()).append(" ")
                        .append(TimeUtil.getTimeLeft(entry.timestamp()));
            }

            superRankbuilder.setInfo(text.toString());
        }

        return superRankbuilder;
    }


    public static void updatePlayer(Player player) {
        if (player == null || !player.idMark.isLoadedAllDataPlayer() || player.skipDatabaseSaveAfterTradeFailure) {
            return;
        }
        // Ghi data_inventory nên phải chờ lần lưu khác của cùng nhân vật (P0-20, P1-11)
        player.saveLock.lock();
        try (Connection con = BlackGokuManager.getConnection()) {
            updatePlayer(con, player);
        } catch (Exception e) {
            Logger.logException(SuperRankDAO.class, e);
        } finally {
            player.saveLock.unlock();
        }
    }

    /** Atomically updates {@code super_rank} and {@code player.data_inventory} on a caller-owned connection. */
    @SuppressWarnings("unchecked")
    public static void updatePlayer(Connection con, Player player) throws Exception {
        if (con == null || player == null || !player.idMark.isLoadedAllDataPlayer()
                || player.skipDatabaseSaveAfterTradeFailure) {
            return;
        }
        JSONArray dataArray = new JSONArray();
        dataArray.add(player.inventory.gold);
        dataArray.add(player.inventory.gem);
        dataArray.add(player.inventory.ruby);
        dataArray.add(player.inventory.coupon);
        dataArray.add(player.inventory.event);
        String inventory = dataArray.toJSONString();
        JdbcTransaction.execute(con, txCon -> {
            updateData(txCon, player);
            JdbcExecutor.executeUpdate(txCon, "UPDATE player SET data_inventory = ? WHERE id = ?", inventory, player.id);
            return null;
        });
    }

    public static void loadData(Player player) {
        try {
            BlackGokuResultSet rs = BlackGokuManager.executeQuery("SELECT * FROM super_rank WHERE player_id = ?", player.id);
            loadFromResultSet(player, rs);
        } catch (Exception e) {
            Logger.logException(SuperRankDAO.class, e);
        }
    }

    /** Populates {@code player.superRank} from the given result set using the shared history decoder. */
    public static void loadFromResultSet(Player player, BlackGokuResultSet rs) throws Exception {
        if (player == null || player.superRank == null || rs == null) {
            return;
        }
        player.superRank.history.clear();
        player.superRank.lastTime.clear();
        if (rs.first()) {
            player.superRank.rank = rs.getInt("rank");
            player.superRank.lastPKTime = rs.getLong("last_pk_time");
            player.superRank.lastRewardTime = rs.getLong("last_reward_time");
            player.superRank.ticket = rs.getInt("ticket");
            player.superRank.win = rs.getInt("win");
            player.superRank.lose = rs.getInt("lose");

            for (HistoryEntry entry : parseHistoryEntries(rs.getString("history"))) {
                player.superRank.history.add(entry.event());
                player.superRank.lastTime.add(entry.timestamp());
            }
        }

        if (Util.isAfterMidnight(player.superRank.lastPKTime)) {
            if (player.superRank.ticket < 3) {
                player.superRank.ticket++;
            }
            player.superRank.lastPKTime = System.currentTimeMillis();
        }
    }

    public static int getRank(int playerId) {
        try {
            BlackGokuResultSet rs = BlackGokuManager.executeQuery("SELECT rank FROM super_rank WHERE player_id = " + playerId);
            if (rs.first()) {
                return rs.getInt("rank");
            }
        } catch (Exception e) {
        }
        return getCurrentHighestRank() + 1;
    }

    public static int getCurrentHighestRank() {
        try {
            BlackGokuResultSet rs = BlackGokuManager.executeQuery("SELECT rank FROM super_rank ORDER BY rank DESC LIMIT 1");
            if (rs.first()) {
                return rs.getInt("rank");
            }
        } catch (Exception e) {
            Logger.logException(SuperRankDAO.class, e);
        }
        return 0;
    }

    @SuppressWarnings("unchecked")
    private static JSONObject serializeInfo(Player player) {
        JSONObject info = new JSONObject();
        info.put("head", player.getHead());
        info.put("body", player.getBody());
        info.put("leg", player.getLeg());
        info.put("hp", player.nPoint.hpMax);
        info.put("dame", player.nPoint.dame);
        info.put("def", player.nPoint.def);
        return info;
    }

    public static void insertData(Player player) {
        JSONArray historyList = serializeHistory(
                player.superRank.history, player.superRank.lastTime, player.superRank.lastPKTime);
        JSONObject info = serializeInfo(player);
        try {
            BlackGokuManager.executeUpdate("INSERT INTO `super_rank` (`player_id`, `rank`, `name`, `info`, `last_pk_time`, `last_reward_time`, `ticket`, `win`, `lose`, `history`)" +
                            " VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    player.id,
                    player.superRank.rank,
                    player.name,
                    info.toJSONString(),
                    player.superRank.lastPKTime,
                    player.superRank.lastRewardTime,
                    player.superRank.ticket,
                    player.superRank.win,
                    player.superRank.lose,
                    historyList.toJSONString());
            Logger.successln(player.name + ": Data inserted successfully....");
        } catch (Exception e) {
            Logger.logException(SuperRankDAO.class, e);
        }
    }

    public static void updateData(Player player) {
        if (player == null) {
            return;
        }
        try (Connection con = BlackGokuManager.getConnection()) {
            updateData(con, player);
            Logger.successln(player.name + ": Data update successfully....");
        } catch (Exception e) {
            Logger.logException(SuperRank.class, e);
        }
    }

    public static void updateData(Connection con, Player player) throws SQLException {
        if (con == null || player == null || player.superRank == null) {
            throw new IllegalArgumentException("connection and player super-rank data are required");
        }
        JSONArray historyList = serializeHistory(
                player.superRank.history, player.superRank.lastTime, player.superRank.lastPKTime);
        JSONObject info = serializeInfo(player);
        JdbcExecutor.executeUpdate(con,
                "UPDATE `super_rank` SET `rank` = ?, `name` = ?, `info` = ?,"
                + "last_pk_time = ?, last_reward_time = ?, `ticket` = ?, `win` = ?, `lose` = ?, `history` = ? WHERE `player_id` = ?",
                player.superRank.rank,
                player.name,
                info.toJSONString(),
                player.superRank.lastPKTime,
                player.superRank.lastRewardTime,
                player.superRank.ticket,
                player.superRank.win,
                player.superRank.lose,
                historyList.toJSONString(),
                player.id);
    }
}
