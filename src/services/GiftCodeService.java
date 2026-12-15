package services;

import data.BlackGokuManager;
import data.JdbcTransaction;
import database.GiftCodeDAO;
import item.Item;
import java.sql.Connection;
import java.util.List;
import managers.GiftCodeManager;
import map.Service.NpcService;
import player.Player;
import player.Service.InventoryService;
import player.system.GiftCode;
import player.system.GiftCodeRewardPlan;
import utils.Logger;

public class GiftCodeService {

    private static GiftCodeService instance;

    public static GiftCodeService gI() {
        if (instance == null) {
            instance = new GiftCodeService();
        }
        return instance;
    }

    public void giftCode(Player player, String code) {
        if (player == null || code == null || code.isBlank()) {
            return;
        }
        GiftCode giftCode = GiftCodeManager.gI().findGiftCode(code);
        if (giftCode == null) {
            Service.gI().sendThongBao(player, "Code không chính xác!");
            return;
        }

        synchronized (player) {
            synchronized (giftCode) {
                if (!giftCode.isAvailableAt(System.currentTimeMillis())) {
                    Service.gI().sendThongBao(player, "Code chưa đến hạn hoặc đã hết hạn");
                    return;
                }
                if (player.giftCode == null || player.giftCode.rewards == null
                        || player.giftCode.isUsedGiftCode(code)) {
                    Service.gI().sendThongBao(player, "Bạn đã sử dụng code này rồi");
                    return;
                }
                if (player.idMark == null || !player.idMark.isLoadedAllDataPlayer()) {
                    Service.gI().sendThongBao(player, "Không thể nhận code lúc này, vui lòng thử lại");
                    return;
                }

                GiftCodeRewardPlan.PrepareResult prepared = GiftCodeRewardPlan.prepare(giftCode, player.inventory);
                if (!prepared.isSuccess()) {
                    sendPrepareFailure(player, prepared.failure());
                    return;
                }
                GiftCodeRewardPlan plan = prepared.plan();

                GiftCodeDAO.ClaimStatus status;
                Connection connection = null;
                try {
                    connection = BlackGokuManager.getConnection();
                    status = JdbcTransaction.execute(connection,
                            transaction -> GiftCodeDAO.redeem(transaction, giftCode.id, code, player, plan));
                } catch (Exception e) {
                    Logger.logException(GiftCodeService.class, e, "Giftcode redemption failed for player " + player.id);
                    Service.gI().sendThongBao(player, "Chưa nhận được quà do lỗi lưu dữ liệu, vui lòng thử lại");
                    return;
                } finally {
                    if (connection != null) {
                        try {
                            connection.close();
                        } catch (Exception closeError) {
                            Logger.logException(GiftCodeService.class, closeError,
                                    "Failed to release database connection after giftcode redemption");
                        }
                    }
                }

                if (status != GiftCodeDAO.ClaimStatus.SUCCESS) {
                    sendClaimFailure(player, status);
                    return;
                }

                applyCommittedPlan(player, plan);
                player.giftCode.add(code);
                if (giftCode.countLeft > 0) {
                    giftCode.countLeft--;
                }
            }
        }

        InventoryService.gI().sendItemBags(player);
        Service.gI().sendMoney(player);
        NpcService.gI().createTutorial(player, 1139, buildRewardMessage(giftCode));
    }

    private static void applyCommittedPlan(Player player, GiftCodeRewardPlan plan) {
        player.inventory.gold = plan.gold;
        player.inventory.gem = plan.gem;
        player.inventory.ruby = plan.ruby;
        List<Item> updatedBag = plan.copyItemsBag();
        for (int i = 0; i < updatedBag.size(); i++) {
            Item current = player.inventory.itemsBag.get(i);
            Item updated = updatedBag.get(i);
            if (current != null && current.isNotNullItem() && updated.isNotNullItem()
                    && current.template.id == updated.template.id) {
                current.quantity = updated.quantity;
                current.itemOptions = updated.itemOptions;
                current.info = current.getInfo();
                current.content = current.getContent();
            } else if ((current == null || !current.isNotNullItem()) && updated.isNotNullItem()) {
                player.inventory.itemsBag.set(i, updated);
            }
        }
    }

    private static String buildRewardMessage(GiftCode giftCode) {
        StringBuilder message = new StringBuilder("|0|Bạn vừa nhận được:\b");
        for (var reward : giftCode.detail.entrySet()) {
            int itemId = reward.getKey();
            int quantity = reward.getValue();
            switch (itemId) {
                case -1 -> message.append("|2|").append(quantity).append(" vàng\b");
                case -2 -> message.append("|3|").append(quantity).append(" ngọc\b");
                case -3 -> message.append("|4|").append(quantity).append(" ngọc khóa\b");
                default -> {
                    Item item = services.ItemService.gI().createNewItem((short) itemId);
                    if (item != null && item.template != null) {
                        message.append("|1|x").append(quantity).append(' ').append(item.template.name).append("\b");
                    }
                }
            }
        }
        return message.toString();
    }

    private static void sendPrepareFailure(Player player, GiftCodeRewardPlan.Failure failure) {
        switch (failure) {
            case BAG_FULL -> Service.gI().sendThongBao(player, "Hành trang không đủ chỗ để nhận toàn bộ quà");
            case WALLET_LIMIT -> Service.gI().sendThongBao(player, "Số dư hiện tại vượt giới hạn nhận quà");
            default -> Service.gI().sendThongBao(player, "Giftcode có phần thưởng không hợp lệ, chưa trừ lượt");
        }
    }

    private static void sendClaimFailure(Player player, GiftCodeDAO.ClaimStatus status) {
        switch (status) {
            case ALREADY_USED -> Service.gI().sendThongBao(player, "Bạn đã sử dụng code này rồi");
            case SOLD_OUT -> Service.gI().sendThongBao(player, "Giftcode đã hết lượt");
            case PLAYER_MISSING -> Service.gI().sendThongBao(player, "Không thể xác nhận nhân vật, vui lòng đăng nhập lại");
            default -> Service.gI().sendThongBao(player, "Chưa nhận được quà, vui lòng thử lại");
        }
    }
}
