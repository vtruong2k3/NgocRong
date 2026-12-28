package services;
import player.NPoint;
import player.Pet;
import player.Player;
import shop.ShopCostPayment;

public class OpenPowerService {

    /** Giá mở nhanh một bậc giới hạn sức mạnh, tính bằng vàng (P2-18). */
    public static final int COST_SPEED_OPEN_LIMIT_POWER = 500000000;

    public enum SpeedOpenResult {
        SUCCESS,
        UNAVAILABLE,
        NOT_ENOUGH_GOLD
    }

    private static OpenPowerService i;

    private OpenPowerService() {

    }

    public static OpenPowerService gI() {
        if (i == null) {
            i = new OpenPowerService();
        }
        return i;
    }

    public boolean openPowerBasic(Player player) {
        byte curLimit = player.nPoint.limitPower;
        if (curLimit < NPoint.MAX_LIMIT) {
            if (!player.itemTime.isOpenPower && player.nPoint.canOpenPower()) {
                player.itemTime.isOpenPower = true;
                player.itemTime.lastTimeOpenPower = System.currentTimeMillis();
                ItemTimeService.gI().sendAllItemTime(player);
                return true;
            } else {
                Service.gI().sendThongBao(player, "Sức mạnh của bạn không đủ để thực hiện");
                return false;
            }
        } else {
            Service.gI().sendThongBao(player, "Sức mạnh của bạn đã đạt tới mức tối đa");
            return false;
        }
    }

    public boolean openPowerSpeed(Player player) {
        if (player.nPoint.limitPower < NPoint.MAX_LIMIT) {
            player.nPoint.limitPower++;
            if (!player.isPet) {
                Service.gI().sendThongBao(player, "Giới hạn sức mạnh của bạn đã được tăng lên 1 bậc");
            } else {
                Service.gI().sendThongBao(((Pet) player).master, "Giới hạn sức mạnh của đệ tử đã được tăng lên 1 bậc");
            }
            return true;
        } else {
            if (!player.isPet) {
                Service.gI().sendThongBao(player, "Sức mạnh của bạn đã đạt tới mức tối đa");
            } else {
                Service.gI().sendThongBao(((Pet) player).master, "Sức mạnh của đệ tử đã đạt tới mức tối đa");
            }
            return false;
        }
    }

    /**
     * Trừ vàng của {@code payer} rồi mở một bậc giới hạn cho {@code target}.
     * Kiểm tra giới hạn và trừ tiền trước, chỉ mở khi đã trả đủ.
     */
    public SpeedOpenResult buySpeedOpen(Player payer, Player target) {
        if (payer == null || payer.inventory == null || target == null || target.nPoint == null
                || target.nPoint.limitPower >= NPoint.MAX_LIMIT) {
            return SpeedOpenResult.UNAVAILABLE;
        }
        if (ShopCostPayment.charge(payer.inventory, ShopCostPayment.COST_GOLD,
                COST_SPEED_OPEN_LIMIT_POWER) != ShopCostPayment.Result.SUCCESS) {
            return SpeedOpenResult.NOT_ENOUGH_GOLD;
        }
        openPowerSpeed(target);
        return SpeedOpenResult.SUCCESS;
    }

}
