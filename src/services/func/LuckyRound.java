package services.func;
import item.Item;
import java.io.IOException;
import java.util.ArrayList;
import player.Player;
import network.Message;
import services.RewardService;
import services.Service;
import java.util.List;
import player.Service.InventoryService;
import services.ItemService;

public class LuckyRound {

    private static final int MAX_ITEM_IN_BOX = 100;
    public static final int MAX_BALL_PER_SPIN = 7;

    public static final byte USING_GEM = 7;
    public static final byte USING_GOLD = 0;
    public static final byte USING_TICKET = 1;

    private static final int PRICE_GEM = 4;
    private static final long PRICE_GOLD = 250_000_000L;
    private static final int PRICE_TICKET = 1;
    private static final int TICKET = 821;

    public enum SpinValidation {
        OK,
        INVALID_COUNT,
        INVALID_TYPE,
        BOX_FULL
    }

    public record SpinPlan(SpinValidation status, byte type, int count, long totalCost, boolean vip) {
    }

    /** Validates spin parameters and computes total cost in wide 64-bit arithmetic. */
    public static SpinPlan planSpin(byte type, byte count, int currentBoxSize) {
        if (count <= 0 || count > MAX_BALL_PER_SPIN) {
            return new SpinPlan(SpinValidation.INVALID_COUNT, type, count, 0L, false);
        }
        if (currentBoxSize < 0 || currentBoxSize + count > MAX_ITEM_IN_BOX) {
            return new SpinPlan(SpinValidation.BOX_FULL, type, count, 0L, false);
        }
        return switch (type) {
            case USING_GEM -> new SpinPlan(SpinValidation.OK, type, count, Math.multiplyExact((long) count, PRICE_GEM), true);
            case USING_GOLD -> new SpinPlan(SpinValidation.OK, type, count, Math.multiplyExact((long) count, PRICE_GOLD), false);
            case USING_TICKET -> new SpinPlan(SpinValidation.OK, type, count, Math.multiplyExact((long) count, PRICE_TICKET), true);
            default -> new SpinPlan(SpinValidation.INVALID_TYPE, type, count, 0L, false);
        };
    }

    private static LuckyRound instance;

    public static LuckyRound gI() {
        if (instance == null) {
            instance = new LuckyRound();
        }
        return instance;
    }

    public void openCrackBallUI(Player pl, byte type) {
        pl.idMark.setTypeLuckyRound(type);
        Message msg = null;
        try {
            msg = new Message(-127);
            msg.writer().writeByte(0);
            msg.writer().writeByte(7);
            for (int i = 0; i < 7; i++) {
                msg.writer().writeShort(419 + i);
            }
            msg.writer().writeByte(type); //type price
            msg.writer().writeInt(type == USING_GEM ? PRICE_GEM : (int) PRICE_GOLD); //price
            msg.writer().writeShort(-1); //id ticket
            pl.sendMessage(msg);
        } catch (IOException e) {
        } finally {
            if (msg != null) {
                msg.cleanup();
            }
        }
    }

    public void openCrackBallVipUI(Player pl, byte type) {
        pl.idMark.setTypeLuckyRound(type);
        Message msg = null;
        try {
            msg = new Message(-127);
            msg.writer().writeByte(0);
            msg.writer().writeByte(7);
            for (int i = 0; i < 7; i++) {
                msg.writer().writeShort(419);
            }
            msg.writer().writeByte(type); //type price
            msg.writer().writeInt(type == USING_GEM ? PRICE_GEM : (int) PRICE_GOLD); //price
            msg.writer().writeShort(-1); //id ticket
            pl.sendMessage(msg);
        } catch (IOException e) {
        } finally {
            if (msg != null) {
                msg.cleanup();
            }
        }
    }

    public void readOpenBall(Player player, Message msg) {
        if (player == null || player.idMark == null || player.inventory == null || msg == null) {
            return;
        }
        try {
            msg.reader().readByte(); //type
            byte count = msg.reader().readByte();
            executeSpin(player, player.idMark.getTypeLuckyRound(), count);
        } catch (Exception e) {
            switch (player.idMark.getTypeLuckyRound()) {
                case USING_GEM -> openCrackBallVipUI(player, player.idMark.getTypeLuckyRound());
                default -> openCrackBallUI(player, player.idMark.getTypeLuckyRound());
            }
        }
    }

    private void executeSpin(Player player, byte type, byte count) {
        SpinPlan initialPlan = planSpin(type, count, player.inventory.itemsBoxCrackBall.size());
        if (initialPlan.status() == SpinValidation.INVALID_COUNT || initialPlan.status() == SpinValidation.INVALID_TYPE) {
            Service.gI().sendThongBao(player, "Số lượt quay không hợp lệ");
            return;
        }
        if (initialPlan.status() == SpinValidation.BOX_FULL) {
            Service.gI().sendThongBao(player, "Rương phụ đã đầy");
            return;
        }
        List<Item> rewards = RewardService.gI().getListItemLuckyRound(player, initialPlan.count(), initialPlan.vip());
        if (rewards == null || rewards.size() != initialPlan.count()) {
            Service.gI().sendThongBao(player, "Không thể tạo phần thưởng");
            return;
        }
        boolean deductedTicket = false;
        synchronized (player.inventory) {
            SpinPlan lockedPlan = planSpin(type, count, player.inventory.itemsBoxCrackBall.size());
            if (lockedPlan.status() != SpinValidation.OK) {
                Service.gI().sendThongBao(player, "Rương phụ đã đầy");
                return;
            }
            switch (type) {
                case USING_GEM -> {
                    if (player.inventory.gem < lockedPlan.totalCost()) {
                        Service.gI().sendThongBao(player, "Bạn không đủ ngọc để mở");
                        return;
                    }
                    player.inventory.gem -= (int) lockedPlan.totalCost();
                }
                case USING_GOLD -> {
                    if (player.inventory.gold < lockedPlan.totalCost()) {
                        Service.gI().sendThongBao(player, "Bạn không đủ vàng để mở");
                        return;
                    }
                    player.inventory.gold -= lockedPlan.totalCost();
                }
                case USING_TICKET -> {
                    Item ticket = InventoryService.gI().findItemBag(player, TICKET);
                    if (ticket == null || ticket.quantity < lockedPlan.totalCost()) {
                        Service.gI().sendThongBao(player, "Bạn không đủ " + ItemService.gI().createNewItem((short) TICKET).template.name + " để quay");
                        sendReward(player, new ArrayList<>());
                        return;
                    }
                    InventoryService.gI().subQuantityItemsBag(player, ticket, (int) lockedPlan.totalCost());
                    deductedTicket = true;
                }
                default -> {
                    return;
                }
            }
            addItemToBox(player, rewards);
        }
        if (deductedTicket) {
            InventoryService.gI().sendItemBags(player);
        }
        sendReward(player, rewards);
        Service.gI().sendMoney(player);
    }

    private void sendReward(Player player, List<Item> items) {
        Message msg = null;
        try {
            msg = new Message(-127);
            msg.writer().writeByte(1);
            msg.writer().writeByte(items.size());
            for (Item item : items) {
                msg.writer().writeShort(item.template.iconID);
            }
            player.sendMessage(msg);
        } catch (IOException e) {
        } finally {
            if (msg != null) {
                msg.cleanup();
            }
        }
    }

    private void addItemToBox(Player player, List<Item> items) {
        player.inventory.itemsBoxCrackBall.addAll(items);
    }
}
