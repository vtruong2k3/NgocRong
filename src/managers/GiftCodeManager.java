package managers;
import player.system.GiftCode;
import player.Player;
import map.Service.NpcService;
import java.util.ArrayList;

public class GiftCodeManager {

    public String name;
    public final ArrayList<GiftCode> listGiftCode = new ArrayList<>();

    private static GiftCodeManager instance;

    public static GiftCodeManager gI() {
        if (instance == null) {
            instance = new GiftCodeManager();
        }
        return instance;
    }

    public GiftCode findGiftCode(String code) {
        if (code == null) {
            return null;
        }
        synchronized (listGiftCode) {
            for (GiftCode giftCode : listGiftCode) {
                if (giftCode.code.equals(code)) {
                    return giftCode;
                }
            }
        }
        return null;
    }

    public void addGiftCode(GiftCode giftCode) {
        synchronized (listGiftCode) {
            for (GiftCode existing : listGiftCode) {
                if (existing.id == giftCode.id || existing.code.equals(giftCode.code)) {
                    throw new IllegalArgumentException("duplicate giftcode ID or code");
                }
            }
            listGiftCode.add(giftCode);
        }
    }

    public void checkInfomationGiftCode(Player p) {
        StringBuilder sb = new StringBuilder();
        synchronized (listGiftCode) {
            for (GiftCode giftCode : listGiftCode) {
                sb.append("Code: ").append(giftCode.code).append(", Số lượng còn lại: ")
                        .append(giftCode.countLeft == -1 ? "Không giới hạn" : giftCode.countLeft).append("\b")
                        .append("Ngày tạo: ").append(giftCode.datecreate)
                        .append(", Ngày hết hạn: ").append(giftCode.dateexpired).append("\n");
            }
        }
        NpcService.gI().createTutorial(p, 5073,
                sb.length() == 0 ? "Hiện chưa có giftcode nào." : sb.substring(0, sb.length() - 1));
    }

}
