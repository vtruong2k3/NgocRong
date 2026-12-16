package database;

import data.BlackGokuResultSet;
import item.ItemTime;
import java.util.List;
import org.json.simple.JSONArray;
import org.json.simple.JSONValue;
import player.ItemEvent;
import player.Player;
import utils.Logger;

/**
 * Shared encoder/decoder for player JSON/column payloads fixed under P1-01.
 */
public final class PlayerDataCodec {

    public static final String MASTER_DOES_NOT_ATTACK_COLUMN = "masterDoesNotAttack";
    public static final String MASTER_DOES_NOT_ATTACK_LEGACY_COLUMN = "masterDoesAttack";

    public static final int ITEM_TIME_LENGTH = 27;
    public static final int INDEX_BUA_SANTA = 13;
    public static final int INDEX_LEGACY_BUA_SANTA = 25;

    public static final int ITEM_EVENT_LENGTH = 16;
    public static final int CDRD_LENGTH = 4;

    private PlayerDataCodec() {
    }

    /** Produces the canonical 27-slot zeroed JSON array for new players' {@code data_item_time}. */
    @SuppressWarnings("unchecked")
    public static String defaultItemTimeJson() {
        JSONArray arr = new JSONArray();
        for (int i = 0; i < ITEM_TIME_LENGTH; i++) {
            arr.add(0);
        }
        return arr.toJSONString();
    }

    /** Produces the canonical 16-slot zeroed JSON array for {@code data_item_event}. */
    @SuppressWarnings("unchecked")
    public static String defaultItemEventJson() {
        JSONArray arr = new JSONArray();
        for (int i = 0; i < ITEM_EVENT_LENGTH; i++) {
            arr.add(0);
        }
        return arr.toJSONString();
    }

    /** Serializes active item buff durations into the unified 27-slot {@code data_item_time} schema. */
    @SuppressWarnings("unchecked")
    public static String encodeItemTime(ItemTime itemTime, long nowMillis) {
        if (itemTime == null) {
            return defaultItemTimeJson();
        }
        JSONArray arr = new JSONArray();
        arr.add(remainingDurationMs(itemTime.isUseBoHuyet, ItemTime.TIME_ITEM, itemTime.lastTimeBoHuyet, nowMillis));
        arr.add(remainingDurationMs(itemTime.isUseBoHuyet2, ItemTime.TIME_ITEM, itemTime.lastTimeBoHuyet2, nowMillis));
        arr.add(remainingDurationMs(itemTime.isUseBoKhi, ItemTime.TIME_ITEM, itemTime.lastTimeBoKhi, nowMillis));
        arr.add(remainingDurationMs(itemTime.isUseBoKhi2, ItemTime.TIME_ITEM, itemTime.lastTimeBoKhi2, nowMillis));
        arr.add(remainingDurationMs(itemTime.isUseGiapXen, ItemTime.TIME_ITEM, itemTime.lastTimeGiapXen, nowMillis));
        arr.add(remainingDurationMs(itemTime.isUseGiapXen2, ItemTime.TIME_ITEM, itemTime.lastTimeGiapXen2, nowMillis));
        arr.add(remainingDurationMs(itemTime.isUseCuongNo, ItemTime.TIME_ITEM, itemTime.lastTimeCuongNo, nowMillis));
        arr.add(remainingDurationMs(itemTime.isUseCuongNo2, ItemTime.TIME_ITEM, itemTime.lastTimeCuongNo2, nowMillis));
        arr.add(remainingDurationMs(itemTime.isUseAnDanh, ItemTime.TIME_ITEM, itemTime.lastTimeAnDanh, nowMillis));
        arr.add(remainingDurationMs(itemTime.isUseAnDanh2, ItemTime.TIME_ITEM, itemTime.lastTimeAnDanh2, nowMillis));
        arr.add(remainingDurationMs(itemTime.isOpenPower, ItemTime.TIME_OPEN_POWER, itemTime.lastTimeOpenPower, nowMillis));
        arr.add(remainingDurationMs(itemTime.isUseMayDo, ItemTime.TIME_MAY_DO, itemTime.lastTimeUseMayDo, nowMillis));
        arr.add(remainingDurationMs(itemTime.isUseKhoBauX2, ItemTime.TIME_MAY_DO2, itemTime.lastTimeUseKhoBauX2, nowMillis));
        arr.add(remainingDurationMs(itemTime.isUseBuaSanta, ItemTime.TIME_BUA_SANTA, itemTime.lastTimeBuaSanta, nowMillis)); // index 13
        arr.add(remainingDurationMs(itemTime.isEatMeal, ItemTime.TIME_EAT_MEAL, itemTime.lastTimeEatMeal, nowMillis));
        arr.add(itemTime.iconMeal);
        arr.add(itemTime.isUseTDLT ? remainingDurationMs(true, itemTime.timeTDLT, itemTime.lastTimeUseTDLT, nowMillis) / 60_000L : 0L);
        arr.add(remainingDurationMs(itemTime.isUseCMS, ItemTime.TIME_CMS, itemTime.lastTimeUseCMS, nowMillis));
        arr.add(remainingDurationMs(itemTime.isUseGTPT, ItemTime.TIME_ITEM, itemTime.lastTimeUseGTPT, nowMillis));
        arr.add(remainingDurationMs(itemTime.isUseDK, ItemTime.TIME_DK, itemTime.lastTimeUseDK, nowMillis));
        arr.add(itemTime.isUseRX ? remainingDurationMs(true, itemTime.timeRX, itemTime.lastTimeUseRX, nowMillis) / 60_000L : 0L);
        arr.add(remainingDurationMs(itemTime.isEatMeal2, ItemTime.TIME_EAT_MEAL, itemTime.lastTimeEatMeal2, nowMillis));
        arr.add(itemTime.iconMeal2);
        arr.add(0);
        arr.add(remainingDurationMs(itemTime.isUseNCD, ItemTime.TIME_NCD, itemTime.lastTimeUseNCD, nowMillis));
        arr.add(0); // reserved legacy index 25
        arr.add(0); // reserved index 26
        return arr.toJSONString();
    }

    /**
     * Decodes {@code data_item_time}, normalizing Bùa Santa at index {@value #INDEX_BUA_SANTA} without adding legacy index 25.
     */
    public static void decodeItemTime(String json, ItemTime target, long nowMillis, int playerId, List<String> diagnostics) {
        if (target == null) {
            return;
        }
        JSONArray arr = parseArrayOrReport(json, "P1-01/DATA_ITEM_TIME_PARSE_ERROR", playerId, diagnostics);

        int timeBoHuyet = readNonNegativeInt(arr, 0, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeBoHuyet2 = readNonNegativeInt(arr, 1, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeBoKhi = readNonNegativeInt(arr, 2, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeBoKhi2 = readNonNegativeInt(arr, 3, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeGiapXen = readNonNegativeInt(arr, 4, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeGiapXen2 = readNonNegativeInt(arr, 5, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeCuongNo = readNonNegativeInt(arr, 6, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeCuongNo2 = readNonNegativeInt(arr, 7, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeAnDanh = readNonNegativeInt(arr, 8, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeAnDanh2 = readNonNegativeInt(arr, 9, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeOpenPower = readNonNegativeInt(arr, 10, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeMayDo = readNonNegativeInt(arr, 11, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeKhoBauX2 = readNonNegativeInt(arr, 12, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeBuaSanta = readNonNegativeInt(arr, INDEX_BUA_SANTA, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeMeal = readNonNegativeInt(arr, 14, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int iconMeal = readIntAt(arr, 15, 0, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeUseTDLT = readNonNegativeInt(arr, 16, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeUseCMS = readNonNegativeInt(arr, 17, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeUseGTPT = readNonNegativeInt(arr, 18, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeUseDK = readNonNegativeInt(arr, 19, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeUseRX = readNonNegativeInt(arr, 20, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeMeal2 = readNonNegativeInt(arr, 21, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int iconMeal2 = readIntAt(arr, 22, 0, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);
        int timeUseNCD = readNonNegativeInt(arr, 24, "P1-01/DATA_ITEM_TIME_ELEM", playerId, diagnostics);

        target.lastTimeBoHuyet = nowMillis - (ItemTime.TIME_ITEM - timeBoHuyet);
        target.lastTimeBoKhi = nowMillis - (ItemTime.TIME_ITEM - timeBoKhi);
        target.lastTimeGiapXen = nowMillis - (ItemTime.TIME_ITEM - timeGiapXen);
        target.lastTimeCuongNo = nowMillis - (ItemTime.TIME_ITEM - timeCuongNo);
        target.lastTimeAnDanh = nowMillis - (ItemTime.TIME_ITEM - timeAnDanh);
        target.lastTimeBoHuyet2 = nowMillis - (ItemTime.TIME_ITEM - timeBoHuyet2);
        target.lastTimeBoKhi2 = nowMillis - (ItemTime.TIME_ITEM - timeBoKhi2);
        target.lastTimeGiapXen2 = nowMillis - (ItemTime.TIME_ITEM - timeGiapXen2);
        target.lastTimeCuongNo2 = nowMillis - (ItemTime.TIME_ITEM - timeCuongNo2);
        target.lastTimeAnDanh2 = nowMillis - (ItemTime.TIME_ITEM - timeAnDanh2);
        target.lastTimeOpenPower = nowMillis - (ItemTime.TIME_OPEN_POWER - timeOpenPower);
        target.lastTimeUseMayDo = nowMillis - (ItemTime.TIME_MAY_DO - timeMayDo);
        target.lastTimeUseKhoBauX2 = nowMillis - (ItemTime.TIME_MAY_DO2 - timeKhoBauX2);
        target.lastTimeBuaSanta = nowMillis - (ItemTime.TIME_BUA_SANTA - timeBuaSanta);
        target.lastTimeEatMeal = nowMillis - (ItemTime.TIME_EAT_MEAL - timeMeal);
        target.timeTDLT = timeUseTDLT * 60 * 1000;
        target.lastTimeUseTDLT = nowMillis;
        target.lastTimeUseCMS = nowMillis - (ItemTime.TIME_CMS - timeUseCMS);
        target.lastTimeUseGTPT = nowMillis - (ItemTime.TIME_ITEM - timeUseGTPT);
        target.lastTimeUseDK = nowMillis - (ItemTime.TIME_DK - timeUseDK);
        target.timeRX = timeUseRX * 60 * 1000;
        target.lastTimeUseRX = nowMillis;
        target.lastTimeEatMeal2 = nowMillis - (ItemTime.TIME_EAT_MEAL - timeMeal2);
        target.lastTimeUseNCD = nowMillis - (ItemTime.TIME_NCD - timeUseNCD);

        target.iconMeal = iconMeal;
        target.isEatMeal = timeMeal > 0;
        target.isUseBoHuyet = timeBoHuyet > 0;
        target.isUseBoKhi = timeBoKhi > 0;
        target.isUseGiapXen = timeGiapXen > 0;
        target.isUseCuongNo = timeCuongNo > 0;
        target.isUseAnDanh = timeAnDanh > 0;
        target.isUseBoHuyet2 = timeBoHuyet2 > 0;
        target.isUseBoKhi2 = timeBoKhi2 > 0;
        target.isUseGiapXen2 = timeGiapXen2 > 0;
        target.isUseCuongNo2 = timeCuongNo2 > 0;
        target.isUseAnDanh2 = timeAnDanh2 > 0;
        target.isOpenPower = timeOpenPower > 0;
        target.isUseMayDo = timeMayDo > 0;
        target.isUseKhoBauX2 = timeKhoBauX2 > 0;
        target.isUseBuaSanta = timeBuaSanta > 0;
        target.isUseTDLT = timeUseTDLT > 0;
        target.isUseCMS = timeUseCMS > 0;
        target.isUseGTPT = timeUseGTPT > 0;
        target.isUseDK = timeUseDK > 0;
        target.isUseRX = timeUseRX > 0;
        target.iconMeal2 = iconMeal2;
        target.isEatMeal2 = timeMeal2 > 0;
        target.isUseNCD = timeUseNCD > 0;
    }

    /** Serializes all 8 (count, timestamp) event item pairs (16 elements total). */
    @SuppressWarnings("unchecked")
    public static String encodeItemEvent(ItemEvent event) {
        if (event == null) {
            return defaultItemEventJson();
        }
        JSONArray arr = new JSONArray();
        arr.add(event.remainingTVGSCount);
        arr.add(event.lastTVGSTime);
        arr.add(event.remainingHHCount);
        arr.add(event.lastHHTime);
        arr.add(event.remainingBNCount);
        arr.add(event.lastBNTime);
        arr.add(event.remainingBanhQuyCount);
        arr.add(event.lastItemBanhQuy);
        arr.add(event.remainingKeoNguoiTuyetCount);
        arr.add(event.lastItemKeoNguoiTuyet);
        arr.add(event.remainingCaTuyetCount);
        arr.add(event.lastItemCaTuyet);
        arr.add(event.remainingChuongDongCount);
        arr.add(event.lastItemChuongDong);
        arr.add(event.remainingKeoDuongCount);
        arr.add(event.lastItemKeoDuong);
        return arr.toJSONString();
    }

    /**
     * Decodes {@code data_item_event} per element across 0-, 6-, or 16-element payloads without wiping valid entries on partial/short data.
     */
    public static void decodeItemEvent(String json, ItemEvent target, int playerId, List<String> diagnostics) {
        if (target == null) {
            return;
        }
        JSONArray arr = parseArrayOrReport(json, "P1-01/DATA_ITEM_EVENT_PARSE_ERROR", playerId, diagnostics);
        target.remainingTVGSCount = readIntAt(arr, 0, 0, "P1-01/DATA_ITEM_EVENT_ELEM", playerId, diagnostics);
        target.lastTVGSTime = readLongAt(arr, 1, 0L, "P1-01/DATA_ITEM_EVENT_ELEM", playerId, diagnostics);
        target.remainingHHCount = readIntAt(arr, 2, 0, "P1-01/DATA_ITEM_EVENT_ELEM", playerId, diagnostics);
        target.lastHHTime = readLongAt(arr, 3, 0L, "P1-01/DATA_ITEM_EVENT_ELEM", playerId, diagnostics);
        target.remainingBNCount = readIntAt(arr, 4, 0, "P1-01/DATA_ITEM_EVENT_ELEM", playerId, diagnostics);
        target.lastBNTime = readLongAt(arr, 5, 0L, "P1-01/DATA_ITEM_EVENT_ELEM", playerId, diagnostics);
        target.remainingBanhQuyCount = readIntAt(arr, 6, 0, "P1-01/DATA_ITEM_EVENT_ELEM", playerId, diagnostics);
        target.lastItemBanhQuy = readLongAt(arr, 7, 0L, "P1-01/DATA_ITEM_EVENT_ELEM", playerId, diagnostics);
        target.remainingKeoNguoiTuyetCount = readIntAt(arr, 8, 0, "P1-01/DATA_ITEM_EVENT_ELEM", playerId, diagnostics);
        target.lastItemKeoNguoiTuyet = readLongAt(arr, 9, 0L, "P1-01/DATA_ITEM_EVENT_ELEM", playerId, diagnostics);
        target.remainingCaTuyetCount = readIntAt(arr, 10, 0, "P1-01/DATA_ITEM_EVENT_ELEM", playerId, diagnostics);
        target.lastItemCaTuyet = readLongAt(arr, 11, 0L, "P1-01/DATA_ITEM_EVENT_ELEM", playerId, diagnostics);
        target.remainingChuongDongCount = readIntAt(arr, 12, 0, "P1-01/DATA_ITEM_EVENT_ELEM", playerId, diagnostics);
        target.lastItemChuongDong = readLongAt(arr, 13, 0L, "P1-01/DATA_ITEM_EVENT_ELEM", playerId, diagnostics);
        target.remainingKeoDuongCount = readIntAt(arr, 14, 0, "P1-01/DATA_ITEM_EVENT_ELEM", playerId, diagnostics);
        target.lastItemKeoDuong = readLongAt(arr, 15, 0L, "P1-01/DATA_ITEM_EVENT_ELEM", playerId, diagnostics);
    }

    /** Serializes the 4 Con Đường Rắn Độc fields in canonical order. */
    @SuppressWarnings("unchecked")
    public static String encodeConDuongRanDoc(Player player) {
        JSONArray arr = new JSONArray();
        if (player == null) {
            arr.add(false);
            arr.add(0L);
            arr.add(false);
            arr.add(false);
            return arr.toJSONString();
        }
        arr.add(player.joinCDRD);
        arr.add(player.lastTimeJoinCDRD);
        arr.add(player.talkToThuongDe);
        arr.add(player.talkToThanMeo);
        return arr.toJSONString();
    }

    /**
     * Decodes {@code conduongrandoc}: Thượng Đế at index 2 and Thần Mèo at index 3, resetting stale dungeon state if clan/timestamp mismatches.
     */
    public static void decodeConDuongRanDoc(String json, Player player, List<String> diagnostics) {
        if (player == null) {
            return;
        }
        int playerId = (int) player.id;
        JSONArray arr = parseArrayOrReport(json, "P1-01/CONDUONGRANDOC_PARSE_ERROR", playerId, diagnostics);
        boolean joinCdrd = readBooleanAt(arr, 0, false, "P1-01/CONDUONGRANDOC_ELEM", playerId, diagnostics);
        long lastTimeJoin = readLongAt(arr, 1, 0L, "P1-01/CONDUONGRANDOC_ELEM", playerId, diagnostics);
        boolean thuongDe = readBooleanAt(arr, 2, false, "P1-01/CONDUONGRANDOC_ELEM", playerId, diagnostics);
        boolean thanMeo = readBooleanAt(arr, 3, false, "P1-01/CONDUONGRANDOC_ELEM", playerId, diagnostics);

        boolean activeClanRun = player.clan != null
                && player.clan.ConDuongRanDoc != null
                && lastTimeJoin == player.clan.lastTimeOpenConDuongRanDoc;
        player.lastTimeJoinCDRD = lastTimeJoin;
        if (activeClanRun) {
            player.joinCDRD = joinCdrd;
            player.talkToThuongDe = thuongDe;
            player.talkToThanMeo = thanMeo;
        } else {
            player.joinCDRD = false;
            player.talkToThuongDe = false;
            player.talkToThanMeo = false;
        }
    }

    /** Reads {@code masterDoesNotAttack} safely across DB TEXT ('0'/'1'), BOOLEAN, and integer result types. */
    public static boolean readMasterDoesNotAttack(BlackGokuResultSet rs, int playerId, List<String> diagnostics) {
        if (rs == null) {
            return false;
        }
        Object raw = null;
        try {
            raw = rs.getObject(MASTER_DOES_NOT_ATTACK_COLUMN);
        } catch (Exception ignored) {
        }
        if (raw == null) {
            try {
                raw = rs.getObject(MASTER_DOES_NOT_ATTACK_LEGACY_COLUMN);
            } catch (Exception ignored) {
            }
        }
        if (raw == null) {
            return false;
        }
        return parseFlexibleBoolean(raw, "P1-01/MASTER_DOES_NOT_ATTACK_INVALID", playerId, diagnostics);
    }

    static boolean parseFlexibleBoolean(Object raw, String errCode, int playerId, List<String> diagnostics) {
        if (raw instanceof Boolean b) {
            return b;
        }
        if (raw instanceof Number n) {
            return n.intValue() != 0;
        }
        String text = String.valueOf(raw).trim();
        if ("1".equals(text) || "true".equalsIgnoreCase(text)) {
            return true;
        }
        if ("0".equals(text) || "false".equalsIgnoreCase(text) || text.isEmpty()) {
            return false;
        }
        reportDiagnostic(errCode + ":player=" + playerId + ":val=" + text, diagnostics);
        return false;
    }

    private static long remainingDurationMs(boolean active, long duration, long lastTime, long nowMillis) {
        if (!active || duration <= 0L) {
            return 0L;
        }
        long elapsed = Math.max(0L, nowMillis - lastTime);
        return Math.max(0L, duration - elapsed);
    }

    private static JSONArray parseArrayOrReport(String json, String errCode, int playerId, List<String> diagnostics) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        Object parsed = JSONValue.parse(json);
        if (parsed instanceof JSONArray arr) {
            return arr;
        }
        reportDiagnostic(errCode + ":player=" + playerId, diagnostics);
        return null;
    }

    private static int readNonNegativeInt(JSONArray arr, int idx, String errCode, int playerId, List<String> diagnostics) {
        return Math.max(0, readIntAt(arr, idx, 0, errCode, playerId, diagnostics));
    }

    private static int readIntAt(JSONArray arr, int idx, int fallback, String errCode, int playerId, List<String> diagnostics) {
        if (arr == null || idx < 0 || idx >= arr.size()) {
            return fallback;
        }
        Object raw = arr.get(idx);
        if (raw instanceof Number n) {
            long val = n.longValue();
            if (val >= Integer.MIN_VALUE && val <= Integer.MAX_VALUE) {
                return (int) val;
            }
            return val > Integer.MAX_VALUE ? Integer.MAX_VALUE : Integer.MIN_VALUE;
        }
        try {
            return Integer.parseInt(String.valueOf(raw).trim());
        } catch (Exception e) {
            reportDiagnostic(errCode + ":player=" + playerId + ":idx=" + idx, diagnostics);
            return fallback;
        }
    }

    private static long readLongAt(JSONArray arr, int idx, long fallback, String errCode, int playerId, List<String> diagnostics) {
        if (arr == null || idx < 0 || idx >= arr.size()) {
            return fallback;
        }
        Object raw = arr.get(idx);
        if (raw instanceof Number n) {
            return n.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(raw).trim());
        } catch (Exception e) {
            reportDiagnostic(errCode + ":player=" + playerId + ":idx=" + idx, diagnostics);
            return fallback;
        }
    }

    private static boolean readBooleanAt(JSONArray arr, int idx, boolean fallback, String errCode, int playerId, List<String> diagnostics) {
        if (arr == null || idx < 0 || idx >= arr.size()) {
            return fallback;
        }
        Object raw = arr.get(idx);
        return parseFlexibleBoolean(raw, errCode + ":idx=" + idx, playerId, diagnostics);
    }

    private static void reportDiagnostic(String code, List<String> diagnostics) {
        if (diagnostics != null) {
            diagnostics.add(code);
        } else {
            Logger.warningln(code);
        }
    }
}
