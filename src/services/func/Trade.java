package services.func;

/*
 * @Author Coder: Nguyễn Tấn Tài
 * @Description: Ngọc Rồng Kiwi - Máy Chủ Chuẩn Teamobi 2025
 * @Group Zalo: https://zalo.me/g/toiyeuvietnam2025
 */
import data.BlackGokuManager;
import item.Item;
import player.Inventory;
import player.Player;
import network.Message;
import server.Client;
import services.ItemService;
import player.Service.PlayerService;
import services.Service;
import player.Service.InventoryService;
import utils.Logger;
import utils.Util;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import map.Zone;
import server.Maintenance;
import server.ServerManager;

public class Trade {

    @FunctionalInterface
    public interface TradeConnectionSupplier {
        Connection get() throws Exception;
    }

    public static final int TIME_TRADE = 180000;
    public static final int QUANLITY_MAX = 2_000_000_000;

    private final String tradeId = UUID.randomUUID().toString();
    private final Zone tradeZone;
    private final TradeConnectionSupplier connectionSupplier;

    private Player player1;
    private Player player2;

    private long gold1Before;
    private long gold2Before;
    private List<Item> bag1Before;
    private List<Item> bag2Before;

    private List<Item> itemsBag1;
    private List<Item> itemsBag2;

    private List<Item> itemsTrade1;
    private List<Item> itemsTrade2;
    private int goldTrade1;
    private int goldTrade2;

    public volatile byte accept;

    private final TradeApproval approval = new TradeApproval();
    private boolean finalizing;
    private boolean completed;
    private boolean disposed;

    private long lastTimeStart;
    private boolean start;

    public Trade(Player pl1, Player pl2) {
        this(pl1, pl2, BlackGokuManager::getConnection);
    }

    /** Creates a trade session with an explicit connection provider for deterministic transactional testing. */
    public Trade(Player pl1, Player pl2, TradeConnectionSupplier connectionSupplier) {
        if (pl1 == null || pl2 == null || pl1 == pl2 || pl1.inventory == null || pl2.inventory == null) {
            throw new IllegalArgumentException("two different players with inventories are required");
        }
        this.connectionSupplier = connectionSupplier != null ? connectionSupplier : BlackGokuManager::getConnection;
        this.tradeZone = pl1.zone;
        this.player1 = pl1;
        this.player2 = pl2;
        this.gold1Before = pl1.inventory.gold;
        this.gold2Before = pl2.inventory.gold;
        this.bag1Before = InventoryService.gI().copyItemsBag(player1);
        this.bag2Before = InventoryService.gI().copyItemsBag(player2);
        this.itemsBag1 = InventoryService.gI().copyItemsBag(player1);
        this.itemsBag2 = InventoryService.gI().copyItemsBag(player2);
        this.itemsTrade1 = new ArrayList<>();
        this.itemsTrade2 = new ArrayList<>();
        TransactionService.PLAYER_TRADE.put(pl1, this);
        TransactionService.PLAYER_TRADE.put(pl2, this);
    }

    public String getTradeId() {
        return tradeId;
    }

    private boolean areParticipantsReadyInSameZone() {
        if (Maintenance.isRunning || player1 == null || player2 == null) {
            return false;
        }
        if (player1.isDie() || player2.isDie()
                || player1.getSession() == null || player2.getSession() == null) {
            return false;
        }
        return tradeZone != null && tradeZone.equals(player1.zone) && tradeZone.equals(player2.zone);
    }

    public void openTabTrade() {
        if (!areParticipantsReadyInSameZone()) {
            cancelTrade();
            return;
        }
        player1.idMark.setAcpTrade(true);
        player2.idMark.setAcpTrade(true);
        this.lastTimeStart = System.currentTimeMillis();
        this.start = true;
        Message msg = null;
        try {
            msg = new Message(-86);
            msg.writer().writeByte(1);
            msg.writer().writeInt((int) player1.id);
            player2.sendMessage(msg);
            msg.cleanup();
            msg = new Message(-86);
            msg.writer().writeByte(1);
            msg.writer().writeInt((int) player2.id);
            player1.sendMessage(msg);
        } catch (Exception ignored) {
        } finally {
            if (msg != null) {
                msg.cleanup();
            }
        }
    }

    public synchronized void addItemTrade(Player pl, byte index, int quantity) {
        if (this.finalizing || this.completed || this.disposed
                || (pl != this.player1 && pl != this.player2)) {
            return;
        }
        if (!areParticipantsReadyInSameZone()) {
            cancelTrade();
            return;
        }
        if (pl.getSession() != null && pl.getSession().actived) {
            if (index == -1) {
                long playerGold = pl == player1 ? gold1Before : gold2Before;
                if (quantity < 0 || quantity > QUANLITY_MAX || quantity > playerGold) {
                    Service.gI().sendThongBao(pl, "Số vàng giao dịch không hợp lệ");
                    return;
                }
                if (pl == player1 && goldTrade1 != quantity || pl == player2 && goldTrade2 != quantity) {
                    if (pl == player1) goldTrade1 = quantity;
                    else goldTrade2 = quantity;
                    markOfferChanged();
                }
            } else {
                List<Item> playerBag = pl == player1 ? itemsBag1 : itemsBag2;
                if (index < 0 || index >= playerBag.size()) {
                    Service.gI().sendThongBao(pl, "Vị trí vật phẩm giao dịch không hợp lệ");
                    return;
                }
                Item item = playerBag.get(index);
                if (item == null || !item.isNotNullItem()) {
                    Service.gI().sendThongBao(pl, "Vật phẩm không còn trong túi");
                    return;
                }
                if (item.template.id == 570) {
                    Service.gI().sendThongBao(pl, "Không thể giao dịch Rương Gỗ");
                    return;
                }
                if (quantity == 0) {
                    // Legacy client convention sends quantity=0 for non-stackable / single-quantity items only.
                    if (!item.template.isUpToUp || item.quantity == 1) {
                        quantity = 1;
                    } else {
                        Service.gI().sendThongBao(pl, "Số lượng vật phẩm giao dịch không hợp lệ");
                        return;
                    }
                }
                if (quantity > item.quantity || quantity < 1 || quantity > QUANLITY_MAX) return;
                if (isItemCannotTran(item)) {
                    removeItemTrade(pl, index);
                    return;
                } else {
                    try {
                        Player receiver = pl == player1 ? player2 : player1;
                        if (receiver.getSession() == null) return;
                        boolean legacyReceiver = receiver.getSession().version < 222;
                        long offerCount = legacyReceiver ? ((long) quantity + 98) / 99 : 1;
                        List<Item> offeredItems = pl == player1 ? itemsTrade1 : itemsTrade2;
                        if (offeredItems.size() + offerCount > 255) {
                            Service.gI().sendThongBao(pl, "Số lượng vật phẩm trong giao dịch vượt giới hạn");
                            return;
                        }
                        if (legacyReceiver && quantity > 99) {
                            int n = quantity / 99;
                            int left = quantity % 99;
                            for (int i = 0; i < n; i++) {
                                stageOfferedItem(playerBag, offeredItems, item, 99);
                            }
                            if (left > 0) {
                                stageOfferedItem(playerBag, offeredItems, item, left);
                            }
                        } else {
                            stageOfferedItem(playerBag, offeredItems, item, quantity);
                        }
                        markOfferChanged();
                    } catch (RuntimeException invalidOffer) {
                        Logger.logException(Trade.class, invalidOffer, "Invalid item offer; cancelling trade");
                        cancelTrade();
                    }
                }
            }
        } else {
            Service.gI().sendThongBaoFromAdmin(pl,
                    "|5|VUI LÒNG KÍCH HOẠT TÀI KHOẢN TẠI\n|7|Liên Hệ Admin\n|5 ĐỂ MỞ KÍCH HOẠT GIAO DỊCH");
            removeItemTrade(pl, index);
        }
    }

    private void stageOfferedItem(List<Item> playerBag, List<Item> offeredItems, Item sourceItem, int chunkQuantity) {
        Item itemTrade = ItemService.gI().copyItem(sourceItem);
        itemTrade.quantity = chunkQuantity;
        itemTrade.quantityGD = chunkQuantity;
        InventoryService.gI().subQuantityItem(playerBag, sourceItem, chunkQuantity);
        offeredItems.add(itemTrade);
    }

    private void markOfferChanged() {
        approval.offerChanged();
        accept = 0;
    }

    private void removeItemTrade(Player pl, byte index) {
        Message msg = null;
        try {
            msg = new Message(-86);
            msg.writer().writeByte(2);
            msg.writer().write(index);
            pl.sendMessage(msg);
            Service.gI().sendThongBao(pl, "Không thể giao dịch vật phẩm này");
        } catch (Exception e) {
        } finally {
            if (msg != null) {
                msg.cleanup();
            }
        }
    }

    private void removeItemTrade2(Player pl, byte index) {
        Message msg = null;
        try {
            msg = new Message(-86);
            msg.writer().writeByte(2);
            msg.writer().write(index);
            pl.sendMessage(msg);
        } catch (Exception e) {
        } finally {
            if (msg != null) {
                msg.cleanup();
            }
        }
    }

    private boolean isItemCannotTran(Item item) {
        if (item == null || item.template == null || item.itemOptions == null) return true;
        for (Item.ItemOption io : item.itemOptions) {
            if (io == null || io.optionTemplate == null) return true;
            if (io.optionTemplate.id == 30) {
                return true;
            }
        }
        switch (item.template.id) {
            case 454:
            case 921:
                return true;
        }
        switch (item.template.type) {
            case 27: //
            if (item.template.id == 590) {
            return true;
            } else {
            return false;
            }
            case 5: //cải trang
            case 6: //đậu thần
            case 7: //sách skill
            case 8: //vật phẩm nhiệm vụ
            case 11: //flag bag
            case 13: //bùa
            case 22: //vệ tinh
            case 23: //ván bay
            case 24: //ván bay vip
            case 28: //cờ
            case 31: //bánh trung thu, bánh tết
            case 32: //giáp tập luyện
                return true;
            default:
                return false;
        }
    }

    public synchronized void cancelTrade() {
        if (this.finalizing || this.completed || this.disposed) return;
        this.completed = true;
        try {
            String notifiText = "Giao dịch bị hủy bỏ";
            Service.gI().sendThongBao(player1, notifiText);
            Service.gI().sendThongBao(player2, notifiText);
            closeTab();
        } finally {
            dispose();
        }
    }

    private void closeTab() {
        Message msg = null;
        try {
            msg = new Message(-86);
            msg.writer().writeByte(7);
            player1.sendMessage(msg);
            player2.sendMessage(msg);
        } catch (Exception e) {
        } finally {
            if (msg != null) {
                msg.cleanup();
            }
        }
    }

    public synchronized void dispose() {
        if (this.disposed || this.finalizing) return;
        this.disposed = true;
        this.completed = true;
        if (player1 != null) {
            if (player1.idMark != null) {
                player1.idMark.setPlayerTradeId(-1);
            }
            TransactionService.PLAYER_TRADE.remove(player1, this);
        }
        if (player2 != null) {
            if (player2.idMark != null) {
                player2.idMark.setPlayerTradeId(-1);
            }
            TransactionService.PLAYER_TRADE.remove(player2, this);
        }
        this.bag1Before = null;
        this.bag2Before = null;
        this.player1 = null;
        this.player2 = null;
        this.itemsBag1 = null;
        this.itemsBag2 = null;
        this.itemsTrade1 = null;
        this.itemsTrade2 = null;
    }

    public synchronized void lockTran(Player pl) {
        if (this.finalizing || this.completed || this.disposed
                || (pl != player1 && pl != player2)) return;
        if (!areParticipantsReadyInSameZone()) {
            cancelTrade();
            return;
        }
        Message msg = null;
        try {
            msg = new Message(-86);
            msg.writer().writeByte(6);
            if (pl.equals(player1)) {
                msg.writer().writeInt(goldTrade1);
                msg.writer().writeByte(itemsTrade1.size());
                for (Item item : itemsTrade1) {
                    msg.writer().writeShort(item.template.id);
                    if (player2.getSession().version < 222) {
                        msg.writer().writeByte(item.quantity > Byte.MAX_VALUE ? Byte.MAX_VALUE : item.quantity);
                    } else {
                        msg.writer().writeInt(item.quantity);
                    }
                    msg.writer().writeByte(item.itemOptions.size());
                    for (Item.ItemOption io : item.itemOptions) {
                        msg.writer().writeByte(io.optionTemplate.id);
                        msg.writer().writeShort(io.param);
                    }
                }
                player2.sendMessage(msg);
            } else {
                msg.writer().writeInt(goldTrade2);
                msg.writer().writeByte(itemsTrade2.size());
                for (Item item : itemsTrade2) {
                    msg.writer().writeShort(item.template.id);
                    if (player1.getSession().version < 222) {
                        msg.writer().writeByte(item.quantity > Byte.MAX_VALUE ? Byte.MAX_VALUE : item.quantity);
                    } else {
                        msg.writer().writeInt(item.quantity);
                    }
                    msg.writer().writeByte(item.itemOptions.size());
                    for (Item.ItemOption io : item.itemOptions) {
                        msg.writer().writeByte(io.optionTemplate.id);
                        msg.writer().writeShort(io.param);
                    }
                }
                player1.sendMessage(msg);
            }
            approval.lock(pl == player1 ? 0 : 1);
        } catch (Exception e) {
            Logger.logException(Trade.class, e);
        } finally {
            if (msg != null) {
                msg.cleanup();
            }
        }
    }

    public void acceptTrade(Player pl) {
        boolean shouldFinalize;
        synchronized (this) {
            if (this.finalizing || this.completed || this.disposed
                    || (pl != player1 && pl != player2)) return;
            if (!areParticipantsReadyInSameZone()) {
                cancelTrade();
                return;
            }
            TradeApproval.Status approvalStatus = approval.accept(pl == player1 ? 0 : 1);
            if (approvalStatus == TradeApproval.Status.NOT_LOCKED) {
                Service.gI().sendThongBao(pl, "Cả hai người cần khóa cùng một đề nghị trước khi xác nhận");
                return;
            }
            this.accept = approval.acceptedCount();
            shouldFinalize = approvalStatus == TradeApproval.Status.COMPLETE;
            if (shouldFinalize) this.finalizing = true;
        }
        if (shouldFinalize) {
            try {
                Player firstLock = player1.id <= player2.id ? player1 : player2;
                Player secondLock = firstLock == player1 ? player2 : player1;
                synchronized (firstLock) {
                    synchronized (secondLock) {
                        firstLock.saveLock.lock();
                        try {
                            secondLock.saveLock.lock();
                            try {
                                this.startTrade();
                            } finally {
                                secondLock.saveLock.unlock();
                            }
                        } finally {
                            firstLock.saveLock.unlock();
                        }
                    }
                }
            } finally {
                synchronized (this) {
                    this.finalizing = false;
                    this.completed = true;
                    closeTab();
                    dispose();
                }
            }
        }
    }

    private void startTrade() {
        byte tradeStatus = SUCCESS;
        TradeSettlement.FinalGold finalGold = null;
        if (!areParticipantsReadyInSameZone()) {
            tradeStatus = FAIL_STALE_INVENTORY;
        } else if (player1.inventory.gold != gold1Before || player2.inventory.gold != gold2Before
                || !TradeSettlement.matchesBag(player1.inventory.itemsBag, bag1Before)
                || !TradeSettlement.matchesBag(player2.inventory.itemsBag, bag2Before)) {
            tradeStatus = FAIL_STALE_INVENTORY;
        } else {
            try {
                finalGold = TradeSettlement.calculateGold(player1.inventory.gold, player2.inventory.gold,
                        goldTrade1, goldTrade2);
            } catch (IllegalArgumentException invalidOffer) {
                long player1After = player1.inventory.gold - goldTrade1 + goldTrade2;
                long player2After = player2.inventory.gold - goldTrade2 + goldTrade1;
                if (player1After > Inventory.LIMIT_GOLD) tradeStatus = FAIL_MAX_GOLD_PLAYER1;
                else if (player2After > Inventory.LIMIT_GOLD) tradeStatus = FAIL_MAX_GOLD_PLAYER2;
                else tradeStatus = FAIL_INSUFFICIENT_GOLD;
            }
        }
        if (tradeStatus == SUCCESS) {
            try {
                for (Item item : itemsTrade1) {
                    if (!InventoryService.gI().addItemList(itemsBag2, item)) {
                        tradeStatus = FAIL_NOT_ENOUGH_BAG_P1;
                        break;
                    }
                }
                if (tradeStatus == SUCCESS) {
                    for (Item item : itemsTrade2) {
                        if (!InventoryService.gI().addItemList(itemsBag1, item)) {
                            tradeStatus = FAIL_NOT_ENOUGH_BAG_P2;
                            break;
                        }
                    }
                }
            } catch (RuntimeException invalidStagedItem) {
                Logger.logException(Trade.class, invalidStagedItem, "Invalid item in staged trade");
                tradeStatus = FAIL_STALE_INVENTORY;
            }
        }
        if (tradeStatus == SUCCESS) {
            try (Connection connection = connectionSupplier.get()) {
                final TradeSettlement.FinalGold committedGold = finalGold;
                TradePersistence.persist(connection, player1, player2,
                        goldTrade1, goldTrade2, itemsTrade1, itemsTrade2,
                        bag1Before, bag2Before, itemsBag1, itemsBag2,
                        gold1Before, gold2Before, committedGold.player1(), committedGold.player2());
                player1.inventory.gold = committedGold.player1();
                player2.inventory.gold = committedGold.player2();
                player1.inventory.itemsBag = itemsBag1;
                player2.inventory.itemsBag = itemsBag2;
            } catch (Exception databaseFailure) {
                Logger.logException(Trade.class, databaseFailure,
                        "Trade transaction failed (" + tradeId + "); forcing players to reload");
                player1.skipDatabaseSaveAfterTradeFailure = true;
                player2.skipDatabaseSaveAfterTradeFailure = true;
                tradeStatus = FAIL_DATABASE;
            }
        }
        if (tradeStatus == FAIL_DATABASE) {
            try {
                sendNotifyTrade(tradeStatus);
            } finally {
                Client.gI().kickSession(player1.getSession());
                Client.gI().kickSession(player2.getSession());
            }
            return;
        }
        sendNotifyTrade(tradeStatus);
        if (tradeStatus == SUCCESS) {
            InventoryService.gI().sendItemBags(player1);
            InventoryService.gI().sendItemBags(player2);
            PlayerService.gI().sendInfoHpMpMoney(player1);
            PlayerService.gI().sendInfoHpMpMoney(player2);
        }
    }

    private static final byte SUCCESS = 0;
    private static final byte FAIL_MAX_GOLD_PLAYER1 = 1;
    private static final byte FAIL_MAX_GOLD_PLAYER2 = 2;
    private static final byte FAIL_NOT_ENOUGH_BAG_P1 = 3;
    private static final byte FAIL_NOT_ENOUGH_BAG_P2 = 4;
    private static final byte FAIL_ACTVIE = 5;
    private static final byte FAIL_INSUFFICIENT_GOLD = 6;
    private static final byte FAIL_STALE_INVENTORY = 7;
    private static final byte FAIL_DATABASE = 8;

    private void sendNotifyTrade(byte status) {
        player1.idMark.setLastTimeTrade(System.currentTimeMillis());
        player2.idMark.setLastTimeTrade(System.currentTimeMillis());
        switch (status) {
            case SUCCESS:
                Service.gI().sendThongBao(player1, "Giao dịch thành công");
                Service.gI().sendThongBao(player2, "Giao dịch thành công");
                break;
            case FAIL_MAX_GOLD_PLAYER1:
                Service.gI().sendThongBao(player1, "Giao dịch thất bại do số lượng vàng sau giao dịch vượt tối đa");
                Service.gI().sendThongBao(player2, "Giao dịch thất bại do số lượng vàng " + player1.name + " sau giao dịch vượt tối đa");
                break;
            case FAIL_MAX_GOLD_PLAYER2:
                Service.gI().sendThongBao(player2, "Giao dịch thất bại do số lượng vàng sau giao dịch vượt tối đa");
                Service.gI().sendThongBao(player1, "Giao dịch thất bại do số lượng vàng " + player2.name + " sau giao dịch vượt tối đa");
                break;
            case FAIL_NOT_ENOUGH_BAG_P1:
                Service.gI().sendThongBao(player1, "Giao dịch thất bại vì " + player1.name + " không đủ chỗ chứa");
                Service.gI().sendThongBao(player2, "Giao dịch thất bại vì " + player1.name + " không đủ chỗ chứa");
                break;
            case FAIL_NOT_ENOUGH_BAG_P2:
                Service.gI().sendThongBao(player1, "Giao dịch thất bại vì " + player2.name + " không đủ chỗ chứa");
                Service.gI().sendThongBao(player2, "Giao dịch thất bại vì " + player2.name + " không đủ chỗ chứa");
                break;
            case FAIL_ACTVIE:
                Service.gI().sendThongBao(player1,
                        "Truy Cập: " + ServerManager.DOMAIN + "\n Để Mở Thành Viên");
                Service.gI().sendThongBao(player2,
                        "Truy Cập: " + ServerManager.DOMAIN + "\n Để Mở Thành Viên");
                break;
            case FAIL_INSUFFICIENT_GOLD:
                Service.gI().sendThongBao(player1, "Giao dịch thất bại vì số vàng hiện tại không đủ");
                Service.gI().sendThongBao(player2, "Giao dịch thất bại vì đối phương không đủ vàng");
                break;
            case FAIL_STALE_INVENTORY:
                Service.gI().sendThongBao(player1, "Túi đồ hoặc số vàng đã thay đổi; hãy tạo giao dịch mới");
                Service.gI().sendThongBao(player2, "Túi đồ hoặc số vàng đã thay đổi; hãy tạo giao dịch mới");
                break;
            case FAIL_DATABASE:
                Service.gI().sendThongBao(player1, "Không lưu được giao dịch; vui lòng đăng nhập lại");
                Service.gI().sendThongBao(player2, "Không lưu được giao dịch; vui lòng đăng nhập lại");
                break;
        }
    }

    public void update() {
        if (!areParticipantsReadyInSameZone() || (this.start && Util.canDoWithTime(lastTimeStart, TIME_TRADE))) {
            this.cancelTrade();
        }
    }
}
