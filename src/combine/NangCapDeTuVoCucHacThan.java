package combine;

import consts.ConstNpc;
import item.Item;
import java.util.ArrayList;
import java.util.List;
import map.Service.ChangeMapService;
import player.Pet;
import player.Player;
import player.Service.InventoryService;
import services.PetService;
import services.Service;
import skill.Skill;
import utils.Util;

public final class NangCapDeTuVoCucHacThan {

    public static final int THOI_VANG_ID = 457;
    public static final int DA_MAI_ID = 1439;
    public static final int REQUIRED_THOI_VANG = 10_000_000;
    public static final int REQUIRED_DA_MAI = 9_999;
    public static final int SHOP_DA_MAI_THOI_VANG_COST = 1_000;

    public enum UpgradeResult {
        SUCCESS,
        INVALID_INPUT,
        WRONG_PET,
        PET_FUSED,
        INVALID_SELECTION,
        NOT_ENOUGH_THOI_VANG,
        NOT_ENOUGH_DA_MAI,
        SKILL_DATA_UNAVAILABLE
    }

    private NangCapDeTuVoCucHacThan() {
    }

    public static void showInfoCombine(Player player) {
        if (player == null || player.combineNew == null || player.inventory == null) {
            return;
        }

        String message = "|2|Thức tỉnh đệ tử Vô Cực Hắc Thần\n"
                + "|2|Cần 10.000.000 Thỏi vàng [457] và 9.999 Đá mài [1439]\n"
                + "|2|Tỉ lệ thành công: 100%\n"
                + "|7|Đệ tử Black Goku Rose sẽ tiến hóa; trang bị được giữ nguyên.\n";

        if (player.pet == null || player.pet.typePet != 4) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                    message + "|7|Cần có đệ tử Black Goku Rose.", "Đóng");
            return;
        }
        if (player.fusion != null && player.fusion.typeFusion != 0) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                    message + "|7|Hãy thoát hợp thể trước.", "Đóng");
            return;
        }
        if (!hasValidSelection(player)) {
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                    message + "|7|Hãy chọn Thỏi vàng và Đá mài trong hành trang.", "Đóng");
            return;
        }

        long goldBars = countItemQuantity(player, THOI_VANG_ID);
        long stones = countItemQuantity(player, DA_MAI_ID);
        if (goldBars < REQUIRED_THOI_VANG || stones < REQUIRED_DA_MAI) {
            String missing = goldBars < REQUIRED_THOI_VANG
                    ? "|7|Còn thiếu " + Util.numberToMoney(REQUIRED_THOI_VANG - goldBars) + " Thỏi vàng.\n"
                    : "|7|Cần thêm " + Util.numberToMoney(REQUIRED_DA_MAI - stones) + " Đá mài.\n";
            CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.IGNORE_MENU,
                    message + missing, "Đóng");
            return;
        }

        CombineService.gI().baHatMit.createOtherMenu(player, ConstNpc.MENU_START_COMBINE,
                message, "Thức tỉnh\nVô Cực Hắc Thần", "Từ chối");
    }

    public static void upgrade(Player player) {
        UpgradeResult result = tryUpgrade(player);
        if (result == UpgradeResult.SUCCESS) {
            CombineService.gI().sendEffectSuccessCombine(player);
            InventoryService.gI().sendItemBags(player);
            Service.gI().showInfoPet(player);
            Service.gI().sendThongBao(player, "Đệ tử đã tiến hóa thành " + Pet.VIP_NAME);
            CombineService.gI().reOpenItemCombine(player);
            return;
        }

        CombineService.gI().sendEffectFailCombine(player);
        Service.gI().sendThongBao(player, getErrorMessage(result));
    }

    public static UpgradeResult tryUpgrade(Player player) {
        if (player == null || player.inventory == null || player.inventory.itemsBag == null
                || player.combineNew == null || player.pet == null || player.fusion == null) {
            return UpgradeResult.INVALID_INPUT;
        }

        synchronized (player.inventory) {
            Pet pet = player.pet;
            if (pet.typePet != 4) {
                return UpgradeResult.WRONG_PET;
            }
            if (player.fusion != null && player.fusion.typeFusion != 0) {
                return UpgradeResult.PET_FUSED;
            }
            if (!hasValidSelection(player)) {
                return UpgradeResult.INVALID_SELECTION;
            }
            if (countItemQuantity(player, THOI_VANG_ID) < REQUIRED_THOI_VANG) {
                return UpgradeResult.NOT_ENOUGH_THOI_VANG;
            }
            if (countItemQuantity(player, DA_MAI_ID) < REQUIRED_DA_MAI) {
                return UpgradeResult.NOT_ENOUGH_DA_MAI;
            }

            List<Skill> vipSkills = PetService.createVipPetSkills();
            if (vipSkills == null) {
                return UpgradeResult.SKILL_DATA_UNAVAILABLE;
            }
            if (pet.master != player || pet.playerSkill == null || pet.nPoint == null) {
                vipSkills.forEach(Skill::dispose);
                return UpgradeResult.SKILL_DATA_UNAVAILABLE;
            }

            if (!consumeItemQuantity(player, THOI_VANG_ID, REQUIRED_THOI_VANG)
                    || !consumeItemQuantity(player, DA_MAI_ID, REQUIRED_DA_MAI)) {
                vipSkills.forEach(Skill::dispose);
                return UpgradeResult.INVALID_INPUT;
            }

            if (pet.zone != null) {
                ChangeMapService.gI().exitMap(pet);
            }
            if (!PetService.configureVipPet(pet, vipSkills)) {
                return UpgradeResult.SKILL_DATA_UNAVAILABLE;
            }
            if (player.zone != null) {
                pet.joinMapMaster();
            }
            return UpgradeResult.SUCCESS;
        }
    }

    private static boolean hasValidSelection(Player player) {
        if (player.combineNew.itemsCombine == null || player.combineNew.itemsCombine.size() != 2) {
            return false;
        }
        boolean selectedGoldBars = false;
        boolean selectedStone = false;
        for (Item item : player.combineNew.itemsCombine) {
            if (item == null || !player.inventory.itemsBag.contains(item) || !item.isNotNullItem()) {
                return false;
            }
            if (item.template.id == THOI_VANG_ID) {
                selectedGoldBars = true;
            } else if (item.template.id == DA_MAI_ID) {
                selectedStone = true;
            }
        }
        return selectedGoldBars && selectedStone;
    }

    private static long countItemQuantity(Player player, int itemId) {
        long total = 0;
        for (Item item : player.inventory.itemsBag) {
            if (item != null && item.isNotNullItem() && item.template.id == itemId && item.quantity > 0) {
                if (Long.MAX_VALUE - total < item.quantity) {
                    return Long.MAX_VALUE;
                }
                total += item.quantity;
            }
        }
        return total;
    }

    private static boolean consumeItemQuantity(Player player, int itemId, int quantity) {
        int remaining = quantity;
        List<Item> bagSnapshot = new ArrayList<>(player.inventory.itemsBag);
        for (Item item : bagSnapshot) {
            if (remaining <= 0) {
                break;
            }
            if (item == null || !item.isNotNullItem() || item.template.id != itemId || item.quantity <= 0) {
                continue;
            }
            int consumed = Math.min(remaining, item.quantity);
            InventoryService.gI().subQuantityItemsBag(player, item, consumed);
            remaining -= consumed;
        }
        return remaining == 0;
    }

    private static String getErrorMessage(UpgradeResult result) {
        return switch (result) {
            case WRONG_PET -> "Cần có đệ tử Black Goku Rose để tiến hóa";
            case PET_FUSED -> "Hãy thoát hợp thể trước khi tiến hóa đệ tử";
            case INVALID_SELECTION -> "Hãy chọn Thỏi vàng và Đá mài trong hành trang";
            case NOT_ENOUGH_THOI_VANG -> "Không đủ 10.000.000 Thỏi vàng [457]";
            case NOT_ENOUGH_DA_MAI -> "Không đủ 9.999 Đá mài [1439]";
            case SKILL_DATA_UNAVAILABLE -> "Dữ liệu kỹ năng đệ tử VIP chưa sẵn sàng";
            case INVALID_INPUT, SUCCESS -> "Không thể tiến hóa đệ tử lúc này";
        };
    }
}
