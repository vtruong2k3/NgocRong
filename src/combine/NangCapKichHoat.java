package combine;

import combine.CombineService;
import consts.ConstNpc;
import item.Item;
import player.Player;
import server.Manager;
import services.ItemService;
import services.RewardService;
import services.Service;
import player.Service.InventoryService;
import utils.Util;

/**
 *
 * @author Admin
 */
public class NangCapKichHoat {

    private static final int GOLD_REQUIRED = 500_000_000;

    public static boolean isDoThanLinh(Item item) {
        if (item != null && item.isNotNullItem() && item.template.id >= 555 && item.template.id <= 567) {
            return true;
        }
        return false;
    }

    public static void showInfoCombine(Player player) {
        if (player == null || player.combineNew == null || player.combineNew.itemsCombine == null) {
            return;
        }
        if (player.combineNew != null && player.combineNew.itemsCombine != null && player.combineNew.itemsCombine.size() == 1) {
            Item trangbiThanLinh = null;
            for (Item item : player.combineNew.itemsCombine) {
                if (isDoThanLinh(item)) {
                    trangbiThanLinh= item;
                }
            }
            player.combineNew.goldCombine = GOLD_REQUIRED;
            int goldCombie = player.combineNew.goldCombine;
            if (trangbiThanLinh != null) {
                String npcSay = "Sau khi cường hoá, sẽ được nâng cấp trang bị Thần linh thành trang bị Kích hoạt";
                CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.MENU_START_COMBINE, npcSay,
                        "Cường hoá\n" + Util.numberToMoney(goldCombie) + " vàng", "Từ chối");
            } else {
                Service.gI().sendThongBaoOK(player, "Cần 1 trang bị thần linh");
            }
        } else {
            Service.gI().sendThongBaoOK(player, "Cần 1 trang bị Thần linh");
        }
    }

    public static void startCombine(Player player) {
        if (player == null || player.combineNew == null || player.combineNew.itemsCombine == null
                || player.combineNew.itemsCombine.size() != 1) {
            return;
        }
        Item trangbiThanLinh = player.combineNew.itemsCombine.get(0);
        if (!isDoThanLinh(trangbiThanLinh)) {
            Service.gI().sendThongBao(player, "Cần 1 trang bị Thần linh");
            return;
        }
        if (!player.inventory.itemsBag.contains(trangbiThanLinh) || trangbiThanLinh.quantity < 1) {
            Service.gI().sendThongBao(player, "Không tìm thấy trang bị trong hành trang");
            return;
        }
        if (InventoryService.gI().getCountEmptyBag(player) < 1) {
            Service.gI().sendThongBao(player, "Cần ít nhất 1 ô trống trong hành trang");
            return;
        }
        int gold = GOLD_REQUIRED;
        if (player.inventory.gold < gold) {
            Service.gI().sendThongBao(player, "Bạn không đủ vàng, còn thiếu " + Util.numberToMoney(gold - player.inventory.gold) + " vàng nữa");
            Service.gI().sendMoney(player);
            return;
        }
        int gender = trangbiThanLinh.template.gender;
        int playerGender = player.gender;
        int[] maleOptions = {129, 141, 127, 139, 128, 140};
        int[] femaleOptions = {132, 144, 131, 143, 130, 142};
        int[] otherOptions = {135, 138, 133, 136, 134, 137};
        int[] selectedOptions;
        if (gender == 3) {
            gender = playerGender;
        }
        if (gender < 0 || gender > 2 || trangbiThanLinh.template.type < 0 || trangbiThanLinh.template.type > 4) {
            Service.gI().sendThongBao(player, "Trang bị không hợp lệ");
            return;
        }
        if (gender == 0) {
            selectedOptions = maleOptions;
        } else if (gender == 1) {
            selectedOptions = femaleOptions;
        } else {
            selectedOptions = otherOptions;
        }
        Item newItem;
        if (trangbiThanLinh.template.type == 4) {
            newItem = ItemService.gI().createNewItem((short) 12);
        } else {
            newItem = ItemService.gI().createNewItem(Manager.trangBiKichHoat[gender][trangbiThanLinh.template.type]);
        }
        if (newItem == null) {
            return;
        }
        RewardService.gI().initChiSoItem(newItem);
        if (Util.isTrue(15, 100)) {
            newItem.itemOptions.add(new Item.ItemOption(selectedOptions[0], 0));
            newItem.itemOptions.add(new Item.ItemOption(selectedOptions[1], 0));
        } else if (Util.isTrue(75, 100)) {
            newItem.itemOptions.add(new Item.ItemOption(selectedOptions[2], 0));
            newItem.itemOptions.add(new Item.ItemOption(selectedOptions[3], 0));
        } else {
            newItem.itemOptions.add(new Item.ItemOption(selectedOptions[4], 0));
            newItem.itemOptions.add(new Item.ItemOption(selectedOptions[5], 0));
        }
        if (!InventoryService.gI().addItemBag(player, newItem)) {
            return;
        }
        player.inventory.gold -= gold;
        InventoryService.gI().subQuantityItemsBag(player, trangbiThanLinh, 1);
        player.combineNew.itemsCombine.clear();
        CombineService.gI().sendEffectSuccessCombine(player);
        InventoryService.gI().sendItemBags(player);
        Service.gI().sendMoney(player);
        CombineService.gI().reOpenItemCombine(player);
    }
}
