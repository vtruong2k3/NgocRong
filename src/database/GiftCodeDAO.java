package database;

import data.JdbcExecutor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.json.simple.JSONArray;
import org.json.simple.JSONValue;
import player.Player;
import player.system.GiftCodeRewardPlan;

/** Persists one giftcode claim and its complete reward in a caller-owned transaction. */
public final class GiftCodeDAO {

    public enum ClaimStatus {
        SUCCESS,
        ALREADY_USED,
        SOLD_OUT,
        PLAYER_MISSING
    }

    private GiftCodeDAO() {
    }

    public static ClaimStatus redeem(Connection connection, int giftCodeId, String code,
            Player player, GiftCodeRewardPlan plan) throws Exception {
        if (connection == null || connection.getAutoCommit() || giftCodeId <= 0
                || code == null || code.isBlank() || player == null || plan == null) {
            throw new IllegalArgumentException("invalid giftcode redemption");
        }

        List<String> claims = lockAndReadClaims(connection, player.id);
        if (claims == null) {
            return ClaimStatus.PLAYER_MISSING;
        }
        if (claims.contains(code)) {
            return ClaimStatus.ALREADY_USED;
        }

        Integer countLeft = lockAndReadCount(connection, giftCodeId, code);
        if (countLeft == null || countLeft == 0) {
            return ClaimStatus.SOLD_OUT;
        }
        if (countLeft < -1) {
            throw new SQLException("giftcode has an invalid remaining-use count");
        }
        if (countLeft > 0) {
            int updated = JdbcExecutor.executeUpdate(connection,
                    "update giftcode set count_left = count_left - 1 where id = ? and code = ? and count_left = ?",
                    giftCodeId, code, countLeft);
            if (updated != 1) {
                throw new SQLException("giftcode redemption did not decrement exactly one row");
            }
        }

        claims.add(code);
        PlayerDAO.updateGiftCodeClaim(connection, player, plan, claims);
        return ClaimStatus.SUCCESS;
    }

    private static Integer lockAndReadCount(Connection connection, int giftCodeId, String code) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(
                "select count_left from giftcode where id = ? and code = ? for update")) {
            statement.setInt(1, giftCodeId);
            statement.setString(2, code);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getInt("count_left") : null;
            }
        }
    }

    private static List<String> lockAndReadClaims(Connection connection, long playerId) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(
                "select giftcode from player where id = ? for update")) {
            statement.setLong(1, playerId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                String serialized = result.getString("giftcode");
                if (serialized == null || serialized.isBlank()) {
                    return new ArrayList<>();
                }
                Object parsed = JSONValue.parse(serialized);
                if (!(parsed instanceof JSONArray claims)) {
                    throw new SQLException("stored player giftcode history is invalid");
                }
                List<String> resultClaims = new ArrayList<>(claims.size() + 1);
                for (Object claim : claims) {
                    if (!(claim instanceof String claimCode) || claimCode.isBlank()) {
                        throw new SQLException("stored player giftcode history contains invalid data");
                    }
                    resultClaims.add(claimCode);
                }
                return resultClaims;
            }
        }
    }
}
