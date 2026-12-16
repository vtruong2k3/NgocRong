package combine;

import consts.ConstFont;
import consts.ConstNpc;
import data.BlackGokuManager;
import data.JdbcTransaction;
import database.PlayerDAO;
import item.Item;
import item.Item.ItemOption;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import npc.Npc;
import player.Player;
import player.Service.InventoryService;
import services.ItemService;
import services.Service;
import utils.Logger;
import utils.Util;

/** Preview and atomic confirmation flow for Angel (Thien Su) equipment crafting at Whis. */
public class CheTaoTrangBiThienSu {

    @FunctionalInterface
    public interface ConnectionSupplier {
        Connection get() throws Exception;
    }

    @FunctionalInterface
    public interface RandomSource {
        int nextInt(int minInclusive, int maxInclusive);
    }

    public record AngelCraftRecipe(
            int requiredSlotCount,
            int requiredFormulaCount,
            int requiredFragmentCount,
            int requiredUpgradeStoneCount,
            int requiredLuckStoneCount,
            long goldCost,
            long goldFeeOnFailure,
            boolean consumesMaterialsOnFailure,
            int baseSuccessRatePercent,
            int baseLuckRatePercent,
            int statBonusMinPercent,
            int statBonusMaxPercent,
            Set<Integer> combatStatOptionIds) {
    }

    public record CraftPlan(
            boolean validMaterials,
            String errorMessage,
            int formulaSlot,
            int fragmentSlot,
            int upgradeStoneSlot,
            int luckStoneSlot,
            short targetItemId,
            int outputGender,
            int fragmentHave,
            int successRate,
            int luckRate,
            int emptyBagSlots) {
    }

    public enum CraftResult {
        SUCCESS,
        FAILURE_CONSUMED,
        REJECTED,
        DB_ERROR
    }

    public static final Set<Integer> COMBAT_STAT_OPTION_IDS = Set.of(0, 14, 22, 23, 47);

    public static final AngelCraftRecipe DEFAULT_RECIPE = new AngelCraftRecipe(
            4,
            1,
            999,
            1,
            1,
            10_000_000L,
            10_000_000L,
            true,
            90,
            5,
            0,
            15,
            COMBAT_STAT_OPTION_IDS
    );

    private static final short[][] ANGEL_ITEM_IDS = {
        {1048, 1051, 1054, 1057, 1060},
        {1049, 1052, 1055, 1058, 1061},
        {1050, 1053, 1056, 1059, 1062}
    };

    private static final List<Integer> BONUS_OPTION_POOL = Arrays.asList(50, 77, 103, 94, 5);

    /** Displays Angel crafting requirements, rates, and fee without mutating player inventory or gold. */
    public static void showInfoCombine(Player player) {
        if (player == null || player.combineNew == null || player.inventory == null || player.idMark == null) {
            return;
        }
        CraftPlan plan = inspectRecipe(player);
        Npc whisNpc = resolveWhisNpc(player);
        if (!plan.validMaterials()) {
            player.combineNew.clearParamCombine();
            if (whisNpc != null) {
                whisNpc.createOtherMenu(player, ConstNpc.IGNORE_MENU, plan.errorMessage(), "Đóng");
            } else {
                Service.gI().sendThongBao(player, plan.errorMessage());
            }
            return;
        }

        Item targetPreview = ItemService.gI().createNewItem(plan.targetItemId());
        String targetName = targetPreview != null && targetPreview.template != null
                ? targetPreview.template.name : "Trang bị Thiên Sứ";

        long goldCost = DEFAULT_RECIPE.goldCost();
        boolean enoughGold = player.inventory.gold >= goldCost;
        boolean enoughBag = plan.emptyBagSlots() >= 1;

        player.combineNew.goldCombine = (int) goldCost;
        player.combineNew.ratioCombine = plan.successRate();

        StringBuilder text = new StringBuilder();
        text.append(ConstFont.BOLD_BLUE).append("Chế tạo ").append(targetName).append("\n");
        text.append(ConstFont.BOLD_BLUE).append("Nguyên liệu: 1 Công thức, ")
                .append(DEFAULT_RECIPE.requiredFragmentCount()).append("/").append(plan.fragmentHave())
                .append(" Mảnh, 1 Đá nâng cấp, 1 Đá may mắn\n");
        text.append(ConstFont.BOLD_GREEN).append("Tỉ lệ thành công: ").append(plan.successRate()).append("%\n");
        text.append(ConstFont.BOLD_GREEN).append("Tỉ lệ dòng may mắn: ").append(plan.luckRate()).append("%\n");
        text.append(ConstFont.BOLD_BLUE).append("Cộng thêm chỉ số: ")
                .append(DEFAULT_RECIPE.statBonusMinPercent()).append("% - ")
                .append(DEFAULT_RECIPE.statBonusMaxPercent()).append("%\n");
        text.append(enoughGold ? ConstFont.BOLD_BLUE : ConstFont.BOLD_RED)
                .append("Phí chế tạo: ").append(Util.numberToMoney(goldCost)).append(" vàng");
        if (!enoughBag) {
            text.append("\n").append(ConstFont.BOLD_RED).append("Hành trang cần ít nhất 1 ô trống");
        }

        if (whisNpc == null) {
            Service.gI().sendThongBao(player, text.toString());
            return;
        }
        if (!enoughBag) {
            whisNpc.createOtherMenu(player, ConstNpc.IGNORE_MENU, text.toString(), "Đóng");
            return;
        }
        if (!enoughGold) {
            whisNpc.createOtherMenu(player, ConstNpc.IGNORE_MENU, text.toString(),
                    "Còn thiếu\n" + Util.numberToMoney(goldCost - player.inventory.gold) + " vàng");
            return;
        }
        whisNpc.createOtherMenu(player, CombineService.CHE_TAO_TRANG_BI_THIEN_SU, text.toString(),
                "Chế tạo\n" + Util.numberToMoney(goldCost) + " vàng", "Từ chối");
    }

    /** Executes confirmed Angel equipment crafting using live DB connection and system RNG. */
    public static void CheTaoTS(Player player) {
        craft(player, BlackGokuManager::getConnection, Util::nextInt);
    }

    /** Validates bag state, rolls outcome once, persists gold+bag atomically, and updates RAM after commit. */
    public static CraftResult craft(Player player, ConnectionSupplier connectionSupplier, RandomSource random) {
        if (player == null || player.combineNew == null || player.inventory == null
                || player.inventory.itemsBag == null || player.idMark == null
                || !player.idMark.isLoadedAllDataPlayer() || connectionSupplier == null || random == null) {
            return CraftResult.REJECTED;
        }

        boolean success = false;
        String createdItemName = "";

        synchronized (player.inventory) {
            CraftPlan plan = inspectRecipe(player);
            if (!plan.validMaterials()) {
                Service.gI().sendThongBao(player, plan.errorMessage());
                return CraftResult.REJECTED;
            }
            if (plan.emptyBagSlots() < 1) {
                Service.gI().sendThongBao(player, "Bạn phải có ít nhất 1 ô trống hành trang");
                return CraftResult.REJECTED;
            }
            long goldCost = DEFAULT_RECIPE.goldCost();
            if (player.inventory.gold < goldCost) {
                Service.gI().sendThongBao(player, "Bạn không đủ vàng, còn thiếu "
                        + Util.numberToMoney(goldCost - player.inventory.gold) + " vàng nữa");
                return CraftResult.REJECTED;
            }

            int roll = random.nextInt(0, 99);
            success = roll < plan.successRate();
            long fee = success ? DEFAULT_RECIPE.goldCost() : DEFAULT_RECIPE.goldFeeOnFailure();
            if (player.inventory.gold < fee) {
                Service.gI().sendThongBao(player, "Không đủ vàng để thực hiện");
                return CraftResult.REJECTED;
            }

            long goldAfter = player.inventory.gold - fee;
            List<Item> bagAfter = copyBag(player.inventory.itemsBag);
            if (success || DEFAULT_RECIPE.consumesMaterialsOnFailure()) {
                InventoryService.gI().subQuantityItem(bagAfter, bagAfter.get(plan.formulaSlot()), DEFAULT_RECIPE.requiredFormulaCount());
                InventoryService.gI().subQuantityItem(bagAfter, bagAfter.get(plan.fragmentSlot()), DEFAULT_RECIPE.requiredFragmentCount());
                InventoryService.gI().subQuantityItem(bagAfter, bagAfter.get(plan.upgradeStoneSlot()), DEFAULT_RECIPE.requiredUpgradeStoneCount());
                InventoryService.gI().subQuantityItem(bagAfter, bagAfter.get(plan.luckStoneSlot()), DEFAULT_RECIPE.requiredLuckStoneCount());
            }

            if (success) {
                Item itemTS = buildAngelItem(plan.targetItemId(), plan.outputGender(), plan.luckRate(), random);
                if (itemTS == null || itemTS.template == null) {
                    Service.gI().sendThongBao(player, "Không thể tạo trang bị Thiên Sứ");
                    return CraftResult.REJECTED;
                }
                createdItemName = itemTS.template.name;
                if (!InventoryService.gI().addItemList(bagAfter, itemTS)) {
                    Service.gI().sendThongBao(player, "Bạn phải có ít nhất 1 ô trống hành trang");
                    return CraftResult.REJECTED;
                }
            }

            try (Connection con = connectionSupplier.get()) {
                JdbcTransaction.execute(con, tx -> {
                    PlayerDAO.updateTradeInventory(tx, player, goldAfter, bagAfter);
                    return null;
                });
            } catch (Exception e) {
                Logger.logException(CheTaoTrangBiThienSu.class, e, "Failed to persist Angel craft for player " + player.id);
                Service.gI().sendThongBao(player, "Không thể chế tạo lúc này, vui lòng thử lại");
                return CraftResult.DB_ERROR;
            }

            player.inventory.gold = goldAfter;
            player.inventory.itemsBag = bagAfter;
            player.combineNew.clearItemCombine();
            player.combineNew.clearParamCombine();
            player.idMark.setIndexMenu(ConstNpc.IGNORE_MENU);
        }

        if (success) {
            CombineService.gI().sendEffectSuccessCombine(player);
            Service.gI().sendThongBao(player, "Bạn đã nhận được " + createdItemName);
        } else {
            CombineService.gI().sendEffectFailCombine(player);
            Service.gI().sendThongBao(player, "Chế tạo trang bị Thiên Sứ thất bại");
        }
        InventoryService.gI().sendItemBags(player);
        Service.gI().sendMoney(player);
        CombineService.gI().reOpenItemCombine(player);
        return success ? CraftResult.SUCCESS : CraftResult.FAILURE_CONSUMED;
    }

    /** Evaluates current combine selection against live bag slots without modifying any player state. */
    public static CraftPlan inspectRecipe(Player player) {
        if (player == null || player.combineNew == null || player.combineNew.itemsCombine == null
                || player.inventory == null || player.inventory.itemsBag == null) {
            return invalidPlan("Thiếu thông tin chế tạo");
        }
        List<Item> combineItems = player.combineNew.itemsCombine;
        if (combineItems.size() != DEFAULT_RECIPE.requiredSlotCount()) {
            return invalidPlan("Cần chọn đủ 4 vật phẩm: 1 Công thức, 999 Mảnh Thiên Sứ, 1 Đá nâng cấp và 1 Đá may mắn");
        }

        Map<Item, Integer> bagSlotByRef = new IdentityHashMap<>();
        for (int i = 0; i < player.inventory.itemsBag.size(); i++) {
            Item bagItem = player.inventory.itemsBag.get(i);
            if (bagItem != null && bagItem.isNotNullItem()) {
                bagSlotByRef.put(bagItem, i);
            }
        }

        int formulaSlot = -1;
        int fragmentSlot = -1;
        int upgradeStoneSlot = -1;
        int luckStoneSlot = -1;
        Item formula = null;
        Item fragment = null;
        Item upgradeStone = null;
        Item luckStone = null;

        for (Item item : combineItems) {
            if (item == null || !item.isNotNullItem()) {
                return invalidPlan("Vật phẩm chế tạo không hợp lệ");
            }
            Integer bagSlot = bagSlotByRef.remove(item);
            if (bagSlot == null) {
                return invalidPlan("Vật phẩm không còn trong hành trang hoặc bị chọn trùng");
            }
            if (item.isCongThucVip()) {
                if (formula != null) {
                    return invalidPlan("Chỉ dùng 1 Công thức");
                }
                formula = item;
                formulaSlot = bagSlot;
            } else if (item.isManhTS()) {
                if (fragment != null) {
                    return invalidPlan("Chỉ dùng 1 ô Mảnh Thiên Sứ");
                }
                fragment = item;
                fragmentSlot = bagSlot;
            } else if (item.isDaNangCap1()) {
                if (upgradeStone != null) {
                    return invalidPlan("Chỉ dùng 1 Đá nâng cấp");
                }
                upgradeStone = item;
                upgradeStoneSlot = bagSlot;
            } else if (item.isDaMayMan()) {
                if (luckStone != null) {
                    return invalidPlan("Chỉ dùng 1 Đá may mắn");
                }
                luckStone = item;
                luckStoneSlot = bagSlot;
            } else {
                return invalidPlan("Nguyên liệu không đúng công thức chế tạo Thiên Sứ");
            }
        }

        if (formula == null || formula.quantity < DEFAULT_RECIPE.requiredFormulaCount()) {
            return invalidPlan("Thiếu Công thức hoặc Công thức VIP");
        }
        if (fragment == null) {
            return invalidPlan("Thiếu Mảnh Thiên Sứ");
        }
        if (fragment.quantity < DEFAULT_RECIPE.requiredFragmentCount()) {
            return invalidPlan("Cần đủ " + DEFAULT_RECIPE.requiredFragmentCount() + " Mảnh Thiên Sứ (hiện có "
                    + fragment.quantity + ")");
        }
        if (upgradeStone == null || upgradeStone.quantity < DEFAULT_RECIPE.requiredUpgradeStoneCount()) {
            return invalidPlan("Thiếu Đá nâng cấp");
        }
        if (luckStone == null || luckStone.quantity < DEFAULT_RECIPE.requiredLuckStoneCount()) {
            return invalidPlan("Thiếu Đá may mắn");
        }

        byte manhType = fragment.typeIdManh();
        if (manhType < 0 || manhType >= ANGEL_ITEM_IDS[0].length) {
            return invalidPlan("Mảnh Thiên Sứ không hợp lệ");
        }

        int formulaGender = formula.template != null ? formula.template.gender : -1;
        int outputGender = (formulaGender >= 0 && formulaGender <= 2)
                ? formulaGender
                : Math.max(0, Math.min(2, player.gender));
        short targetItemId = ANGEL_ITEM_IDS[outputGender][manhType];

        int upgradeBonus = upgradeStone.template != null ? Math.max(0, upgradeStone.template.id - 1073) : 0;
        int luckBonus = luckStone.template != null ? Math.max(0, luckStone.template.id - 1078) * 5 : 0;
        int successRate = Math.min(100, DEFAULT_RECIPE.baseSuccessRatePercent() + upgradeBonus);
        int luckRate = Math.min(100, DEFAULT_RECIPE.baseLuckRatePercent() + luckBonus);
        int emptyBag = InventoryService.gI().getCountEmptyBag(player);

        return new CraftPlan(
                true,
                "",
                formulaSlot,
                fragmentSlot,
                upgradeStoneSlot,
                luckStoneSlot,
                targetItemId,
                outputGender,
                fragment.quantity,
                successRate,
                luckRate,
                emptyBag);
    }

    /** Creates an Angel item, scales only combat stats by 0..15%, and leaves requirement option 21 untouched. */
    public static Item buildAngelItem(short itemId, int outputGender, int luckRate, RandomSource random) {
        Item itemTS = ItemService.gI().DoThienSu(itemId, outputGender);
        if (itemTS == null || itemTS.template == null) {
            return null;
        }
        int statBonusPercent = random.nextInt(DEFAULT_RECIPE.statBonusMinPercent(), DEFAULT_RECIPE.statBonusMaxPercent());
        applyCombatStatBonus(itemTS, statBonusPercent);

        int luckRoll = random.nextInt(0, 99);
        if (luckRoll < luckRate) {
            int bonusCount = random.nextInt(1, 3);
            itemTS.itemOptions.add(new ItemOption(15, bonusCount));
            List<Integer> bonusPool = new ArrayList<>(BONUS_OPTION_POOL);
            for (int i = 0; i < bonusCount && !bonusPool.isEmpty(); i++) {
                int pickIndex = random.nextInt(0, bonusPool.size() - 1);
                int optId = bonusPool.remove(pickIndex);
                itemTS.itemOptions.add(new ItemOption(optId, random.nextInt(1, 3)));
            }
        }
        return itemTS;
    }

    /** Applies percentage boost strictly to combat stats while preserving requirement option 21 and flags. */
    public static void applyCombatStatBonus(Item itemTS, int bonusPercent) {
        if (bonusPercent <= 0 || itemTS == null || itemTS.itemOptions == null) {
            return;
        }
        for (ItemOption op : itemTS.itemOptions) {
            if (op != null && op.optionTemplate != null
                    && DEFAULT_RECIPE.combatStatOptionIds().contains(op.optionTemplate.id)) {
                op.param += (int) ((long) op.param * bonusPercent / 100L);
            }
        }
    }

    private static Npc resolveWhisNpc(Player player) {
        if (player != null && player.idMark != null && player.idMark.getNpcChose() != null
                && player.idMark.getNpcChose().tempId == ConstNpc.WHIS) {
            return player.idMark.getNpcChose();
        }
        return CombineService.gI().whis;
    }

    private static CraftPlan invalidPlan(String message) {
        return new CraftPlan(false, message, -1, -1, -1, -1, (short) -1, 0, 0, 0, 0, 0);
    }

    private static List<Item> copyBag(List<Item> source) {
        List<Item> copy = new ArrayList<>(source.size());
        for (Item item : source) {
            if (item == null || !item.isNotNullItem()) {
                copy.add(ItemService.gI().createItemNull());
            } else {
                copy.add(ItemService.gI().copyItem(item));
            }
        }
        return copy;
    }
}
