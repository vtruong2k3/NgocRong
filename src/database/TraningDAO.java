package database;
import data.BlackGokuManager;
import org.json.simple.JSONArray;
import player.Player;

public class TraningDAO {

    public static void updatePlayer(Player player) {
        if (player == null || !player.idMark.isLoadedAllDataPlayer()) {
            return;
        }
        // Cùng hàng player với lần lưu đầy đủ: chờ khóa ghi để không đè dữ liệu cũ (P1-11)
        player.saveLock.lock();
        try {
            JSONArray dataArray = new JSONArray();
            dataArray.add(player.levelLuyenTap);
            dataArray.add(player.dangKyTapTuDong);
            dataArray.add(player.mapIdDangTapTuDong);
            dataArray.add(player.tnsmLuyenTap);
            if (player.isOffline) {
                dataArray.add(player.lastTimeOffline);
            } else {
                dataArray.add(System.currentTimeMillis());
            }
            dataArray.add(player.traning.getTop());
            dataArray.add(player.traning.getTime());
            dataArray.add(player.traning.getLastTime());
            dataArray.add(player.traning.getLastTop());
            dataArray.add(player.traning.getLastRewardTime());

            String dataLuyenTap = dataArray.toJSONString();
            dataArray.clear();

            String query = "UPDATE player SET data_luyentap = ? WHERE id = ?";
            BlackGokuManager.executeUpdate(query, dataLuyenTap, player.id);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            player.saveLock.unlock();
        }
    }

}
