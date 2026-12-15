package player.system;

import item.Item.ItemOption;
import java.util.ArrayList;
import java.util.List;

public class ConsignItem {

    public static final int STATUS_SELLING = 0;
    public static final int STATUS_SOLD = 1;
    public static final int STATUS_CLAIMED = 2;
    public static final int STATUS_CANCELLED = 3;

    public int id;
    public short itemId;
    public int player_sell;
    public String playerName;
    public byte tab;
    public int goldSell;
    public int gemSell;
    public int quantity;
    public long lasttime;
    public List<ItemOption> options = new ArrayList<>();
    public boolean isBuy;
    public int status;
    public Integer buyerId;

    public ConsignItem(int i, short id, int plId, byte t, int gold, int gem, int q, long isTime, List<ItemOption> op, boolean b) {
        this(i, id, plId, "", t, gold, gem, q, isTime, op, b, b ? STATUS_SOLD : STATUS_SELLING, null);
    }

    public ConsignItem(int id, short itemId, int playerId, String playerName, byte tab,
            int goldSell, int gemSell, int quantity, long lasttime,
            List<ItemOption> options, boolean isBuy, int status, Integer buyerId) {
        this.id = id;
        this.itemId = itemId;
        this.player_sell = playerId;
        this.playerName = playerName != null ? playerName : "";
        this.tab = tab;
        this.goldSell = goldSell;
        this.gemSell = gemSell;
        this.quantity = quantity;
        this.lasttime = lasttime;
        this.options = copyOptions(options);
        this.isBuy = isBuy;
        this.status = status;
        this.buyerId = buyerId;
    }

    public static List<ItemOption> copyOptions(List<ItemOption> source) {
        List<ItemOption> copy = new ArrayList<>();
        if (source == null) {
            return copy;
        }
        for (ItemOption op : source) {
            if (op != null) {
                copy.add(new ItemOption(op));
            }
        }
        return copy;
    }
}
