package player.system;
import item.Item.ItemOption;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import player.Player;

public class GiftCode {

    public String code;
    public int countLeft;
    public int id;
    public HashMap<Integer, Integer> detail = new HashMap<>();
    public HashMap<Integer, ArrayList<ItemOption>> option = new HashMap<>();
    public Timestamp datecreate;
    public Timestamp dateexpired;

    public boolean isUsedGiftCode(Player player) {
        return player.giftCode.isUsedGiftCode(code);
    }

    public boolean timeCode() {
        return !isAvailableAt(System.currentTimeMillis());
    }

    public boolean isAvailableAt(long nowMillis) {
        return datecreate != null && dateexpired != null
                && datecreate.getTime() <= nowMillis && nowMillis < dateexpired.getTime();
    }
}
