package services;

import consts.ConstNpc;
import data.BlackGokuManager;
import data.JdbcTransaction;
import database.ConsignShopDAO;
import database.PlayerDAO;
import item.Item;
import item.Item.ItemOption;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import managers.ConsignShopManager;
import map.Service.NpcService;
import network.Message;
import player.Inventory;
import player.Player;
import player.Service.InventoryService;
import player.system.ConsignItem;
import utils.Logger;

public class ConsignShopService {

    @FunctionalInterface
    public interface ConnectionSupplier {
        Connection get() throws Exception;
    }

    private static final int FEE_LISTING_GEM = 5;
    private static final long FEE_UP_TOP_GOLD = 5_000_000L;
    private static final int MAX_LISTING_QUANTITY = 99;
    private static final int ITEMS_PER_PAGE = 20;

    private static ConsignShopService instance;

    public static ConsignShopService gI() {
        if (instance == null) {
            instance = new ConsignShopService();
        }
        return instance;
    }

    private List<ConsignItem> getItemKyGui(byte tab, int... max) {
        List<ConsignItem> its = new ArrayList<>();
        List<ConsignItem> listSort = new ArrayList<>();
        List<ConsignItem> listSort2 = new ArrayList<>();
        for (ConsignItem it : ConsignShopManager.gI().snapshotItems()) {
            if (it != null && it.tab == tab && !it.isBuy && it.status == ConsignItem.STATUS_SELLING) {
                its.add(it);
            }
        }
        its.stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing((ConsignItem i) -> i.lasttime, Comparator.reverseOrder()))
                .forEach(listSort::add);
        if (max.length == 2) {
            int start = Math.max(0, max[0]);
            int end = Math.min(listSort.size(), Math.max(start, max[1]));
            for (int i = start; i < end; i++) {
                if (listSort.get(i) != null) {
                    listSort2.add(listSort.get(i));
                }
            }
            return listSort2;
        }
        if (max.length == 1 && listSort.size() > max[0]) {
            for (int i = 0; i < max[0]; i++) {
                if (listSort.get(i) != null) {
                    listSort2.add(listSort.get(i));
                }
            }
            return listSort2;
        }
        return listSort;
    }

    private List<ConsignItem> getItemKyGui() {
        List<ConsignItem> listSort = new ArrayList<>();
        for (ConsignItem it : ConsignShopManager.gI().snapshotItems()) {
            if (it != null && !it.isBuy && it.status == ConsignItem.STATUS_SELLING) {
                listSort.add(it);
            }
        }
        listSort.sort(Comparator.comparing((ConsignItem i) -> i.lasttime, Comparator.reverseOrder()));
        return listSort;
    }

    public void buyItem(Player pl, int id) {
        tryBuyItem(pl, id, BlackGokuManager::getConnection);
    }

    /** Atomically purchases an active listing inside one DB transaction, locking order before inventory. */
    public boolean tryBuyItem(Player pl, int id, ConnectionSupplier connectionSupplier) {
        if (pl == null || pl.inventory == null || pl.inventory.itemsBag == null
                || pl.idMark == null || !pl.idMark.isLoadedAllDataPlayer() || connectionSupplier == null) {
            return false;
        }
        ConsignItem it = ConsignShopManager.gI().getById(id);
        if (it == null) {
            Service.gI().sendThongBao(pl, "Vật phẩm không tồn tại hoặc đã được bán");
            return false;
        }

        String boughtItemName;
        synchronized (it) {
            synchronized (pl.inventory) {
                if (!ConsignShopManager.gI().contains(it) || it.isBuy || it.status != ConsignItem.STATUS_SELLING) {
                    Service.gI().sendThongBao(pl, "Vật phẩm không tồn tại hoặc đã được bán");
                    return false;
                }
                if (it.player_sell == pl.id) {
                    Service.gI().sendThongBao(pl, "Không thể mua vật phẩm bản thân đăng bán");
                    openShopKyGui(pl);
                    return false;
                }
                if (it.quantity <= 0 || (it.goldSell > 0 && it.gemSell > 0) || (it.goldSell <= 0 && it.gemSell <= 0)) {
                    Service.gI().sendThongBao(pl, "Đơn ký gửi không hợp lệ");
                    return false;
                }

                long goldAfter = pl.inventory.gold;
                int gemAfter = pl.inventory.gem;
                if (it.goldSell > 0) {
                    if (pl.inventory.gold < it.goldSell) {
                        Service.gI().sendThongBao(pl, "Bạn Không Đủ Vàng Để Mua Vật Phẩm");
                        return false;
                    }
                    goldAfter = pl.inventory.gold - it.goldSell;
                } else {
                    if (pl.inventory.gem < it.gemSell) {
                        Service.gI().sendThongBao(pl, "Bạn không đủ ngọc để mua vật phẩm này!");
                        return false;
                    }
                    gemAfter = pl.inventory.gem - it.gemSell;
                }

                Item purchasedItem = ItemService.gI().createNewItem(it.itemId, it.quantity);
                if (purchasedItem == null || purchasedItem.template == null) {
                    Service.gI().sendThongBao(pl, "Vật phẩm không hợp lệ");
                    return false;
                }
                purchasedItem.itemOptions.clear();
                purchasedItem.itemOptions.addAll(ConsignItem.copyOptions(it.options));
                boughtItemName = purchasedItem.template.name;

                List<Item> bagAfter = copyBag(pl.inventory.itemsBag);
                if (!InventoryService.gI().addItemList(bagAfter, purchasedItem)) {
                    Service.gI().sendThongBao(pl, "Hành trang không đủ ô trống");
                    return false;
                }

                final long committedGold = goldAfter;
                final int committedGem = gemAfter;
                try (Connection con = connectionSupplier.get()) {
                    JdbcTransaction.execute(con, tx -> {
                        if (!ConsignShopDAO.transitionStatus(tx, it.id,
                                ConsignItem.STATUS_SELLING, ConsignItem.STATUS_SOLD, null, (int) pl.id)) {
                            throw new SQLException("consign item already sold or cancelled: " + it.id);
                        }
                        PlayerDAO.updateConsignInventory(tx, pl, committedGold, committedGem, bagAfter);
                        return null;
                    });
                } catch (Exception e) {
                    Logger.logException(ConsignShopService.class, e, "Failed to buy consign item " + id);
                    Service.gI().sendThongBao(pl, "Không thể mua vật phẩm lúc này, vui lòng thử lại");
                    return false;
                }

                it.status = ConsignItem.STATUS_SOLD;
                it.isBuy = true;
                it.buyerId = (int) pl.id;
                pl.inventory.gold = committedGold;
                pl.inventory.gem = committedGem;
                pl.inventory.itemsBag = bagAfter;
            }
        }

        Service.gI().sendMoney(pl);
        InventoryService.gI().sendItemBags(pl);
        Service.gI().sendThongBao(pl, "Bạn đã nhận được " + boughtItemName);
        openShopKyGui(pl);
        return true;
    }

    public ConsignItem getItemBuy(int id) {
        ConsignItem it = ConsignShopManager.gI().getById(id);
        if (it != null && !it.isBuy && it.status == ConsignItem.STATUS_SELLING) {
            return it;
        }
        return null;
    }

    public ConsignItem getItemBuy(Player pl, int id) {
        if (pl == null) {
            return null;
        }
        ConsignItem it = ConsignShopManager.gI().getBySellerAndId(pl.id, id);
        if (it != null && (it.status == ConsignItem.STATUS_SELLING || it.status == ConsignItem.STATUS_SOLD)) {
            return it;
        }
        return null;
    }

    public ConsignItem getItemBuy(Player pl, ConsignItem itk) {
        if (pl == null || itk == null) {
            return null;
        }
        for (ConsignItem it : ConsignShopManager.gI().snapshotItems()) {
            if (it != null && it.player_sell == pl.id && it == itk) {
                return it;
            }
        }
        return null;
    }

    public void openShopKyGui(Player pl, byte index, int page) {
        if (pl == null || pl.getSession() == null || index < 0 || index >= 4 || page < 0) {
            return;
        }
        List<ConsignItem> items = getItemKyGui(index);
        if ((long) page * ITEMS_PER_PAGE > items.size()) {
            return;
        }
        int start = page * ITEMS_PER_PAGE;
        int end = Math.min(items.size(), start + ITEMS_PER_PAGE);
        List<ConsignItem> itemsSend = getItemKyGui(index, start, end);
        Message msg = null;
        try {
            msg = new Message(-100);
            msg.writer().writeByte(index);
            int cTab = (int) Math.ceil((double) items.size() / ITEMS_PER_PAGE);
            byte tab = (byte) (cTab > 0 ? cTab : 1);
            msg.writer().writeByte(tab); // max page
            msg.writer().writeByte(page);
            msg.writer().writeByte(itemsSend.size());
            for (ConsignItem itk : itemsSend) {
                writeShopItemPacket(msg, pl, itk, false, itk.player_sell == pl.id ? 1 : 0, 1);
            }
            pl.sendMessage(msg);
        } catch (Exception e) {
            Logger.logException(ConsignShopService.class, e);
        } finally {
            if (msg != null) {
                msg.cleanup();
            }
        }
    }

    public void upItemToTop(Player pl, int id) {
        if (pl == null || pl.idMark == null) {
            return;
        }
        ConsignItem it = getItemBuy(id);
        if (it == null || it.isBuy || it.status != ConsignItem.STATUS_SELLING) {
            Service.gI().sendThongBao(pl, "Vật phẩm không tồn tại hoặc đã được bán");
            return;
        }
        if (it.player_sell != pl.id) {
            Service.gI().sendThongBao(pl, "Vật phẩm không thuộc quyền sở hữu");
            openShopKyGui(pl);
            return;
        }
        Item templateItem = ItemService.gI().createNewItem(it.itemId);
        String name = templateItem != null && templateItem.template != null ? templateItem.template.name : "";
        pl.idMark.setIdItemUpTop(id);
        NpcService.gI().createMenuConMeo(pl, ConstNpc.UP_TOP_ITEM, -1,
                "Bạn có muốn đưa vật phẩm '" + name + "' của bản thân lên trang đầu?\nYêu cầu 5tr vàng.", "Đồng ý", "Từ Chối");
    }

    public boolean confirmUpTop(Player pl, int id) {
        return tryConfirmUpTop(pl, id, BlackGokuManager::getConnection);
    }

    /** Atomically deducts 5M gold and updates listing {@code lastTime} in DB and RAM. */
    public boolean tryConfirmUpTop(Player pl, int id, ConnectionSupplier connectionSupplier) {
        if (pl == null || pl.inventory == null || pl.idMark == null
                || !pl.idMark.isLoadedAllDataPlayer() || connectionSupplier == null) {
            return false;
        }
        ConsignItem it = ConsignShopManager.gI().getBySellerAndId(pl.id, id);
        if (it == null) {
            Service.gI().sendThongBao(pl, "Vật phẩm không tồn tại hoặc đã được bán");
            return false;
        }

        synchronized (it) {
            synchronized (pl.inventory) {
                if (!ConsignShopManager.gI().contains(it) || it.player_sell != pl.id
                        || it.isBuy || it.status != ConsignItem.STATUS_SELLING) {
                    Service.gI().sendThongBao(pl, "Vật phẩm không tồn tại hoặc đã được bán");
                    return false;
                }
                if (pl.inventory.gold < FEE_UP_TOP_GOLD) {
                    Service.gI().sendThongBao(pl, "Bạn không có đủ vàng!");
                    return false;
                }

                long goldAfter = pl.inventory.gold - FEE_UP_TOP_GOLD;
                long newLastTime = System.currentTimeMillis();
                try (Connection con = connectionSupplier.get()) {
                    JdbcTransaction.execute(con, tx -> {
                        if (!ConsignShopDAO.updateLastTime(tx, it.id, (int) pl.id, newLastTime)) {
                            throw new SQLException("consign item cannot up top: " + it.id);
                        }
                        PlayerDAO.updateConsignInventory(tx, pl, goldAfter, pl.inventory.gem, pl.inventory.itemsBag);
                        return null;
                    });
                } catch (Exception e) {
                    Logger.logException(ConsignShopService.class, e, "Failed to up-top consign item " + id);
                    Service.gI().sendThongBao(pl, "Không thể thực hiện lúc này, vui lòng thử lại");
                    return false;
                }

                pl.inventory.gold = goldAfter;
                it.lasttime = newLastTime;
                pl.idMark.setIdItemUpTop(-1);
            }
        }

        Service.gI().sendMoney(pl);
        Service.gI().sendThongBao(pl, "Up top thành công!");
        openShopKyGui(pl);
        return true;
    }

    public void claimOrDel(Player pl, byte action, int id) {
        tryClaimOrDel(pl, action, id, BlackGokuManager::getConnection);
    }

    /** Atomically cancels an unsold listing (action 1) or claims proceeds minus 5% tax (action 2). */
    public boolean tryClaimOrDel(Player pl, byte action, int id, ConnectionSupplier connectionSupplier) {
        if (pl == null || pl.inventory == null || pl.inventory.itemsBag == null
                || pl.idMark == null || !pl.idMark.isLoadedAllDataPlayer() || connectionSupplier == null) {
            return false;
        }
        if (action != 1 && action != 2) {
            return false;
        }
        ConsignItem it = ConsignShopManager.gI().getById(id);
        if (it == null) {
            Service.gI().sendThongBao(pl, action == 1
                    ? "Vật phẩm không tồn tại hoặc đã được bán"
                    : "Vật phẩm không tồn tại hoặc chưa được bán");
            return false;
        }

        synchronized (it) {
            synchronized (pl.inventory) {
                if (!ConsignShopManager.gI().contains(it)) {
                    Service.gI().sendThongBao(pl, "Vật phẩm không tồn tại");
                    return false;
                }
                if (it.player_sell != pl.id) {
                    Service.gI().sendThongBao(pl, "Vật phẩm không thuộc quyền sở hữu");
                    openShopKyGui(pl);
                    return false;
                }

                if (action == 1) {
                    if (it.isBuy || it.status != ConsignItem.STATUS_SELLING || it.quantity <= 0) {
                        Service.gI().sendThongBao(pl, "Vật phẩm không tồn tại hoặc đã được bán");
                        return false;
                    }
                    Item returnedItem = ItemService.gI().createNewItem(it.itemId, it.quantity);
                    if (returnedItem == null || returnedItem.template == null) {
                        Service.gI().sendThongBao(pl, "Vật phẩm không hợp lệ");
                        return false;
                    }
                    returnedItem.itemOptions.clear();
                    returnedItem.itemOptions.addAll(ConsignItem.copyOptions(it.options));
                    List<Item> bagAfter = copyBag(pl.inventory.itemsBag);
                    if (!InventoryService.gI().addItemList(bagAfter, returnedItem)) {
                        Service.gI().sendThongBao(pl, "Hành trang không đủ ô trống");
                        return false;
                    }

                    try (Connection con = connectionSupplier.get()) {
                        JdbcTransaction.execute(con, tx -> {
                            if (!ConsignShopDAO.transitionStatus(tx, it.id,
                                    ConsignItem.STATUS_SELLING, ConsignItem.STATUS_CANCELLED, (int) pl.id, null)) {
                                throw new SQLException("consign item cancel failed: " + it.id);
                            }
                            PlayerDAO.updateConsignInventory(tx, pl, pl.inventory.gold, pl.inventory.gem, bagAfter);
                            return null;
                        });
                    } catch (Exception e) {
                        Logger.logException(ConsignShopService.class, e, "Failed to cancel consign item " + id);
                        Service.gI().sendThongBao(pl, "Không thể hủy bán lúc này, vui lòng thử lại");
                        return false;
                    }

                    it.status = ConsignItem.STATUS_CANCELLED;
                    ConsignShopManager.gI().removeItem(it);
                    pl.inventory.itemsBag = bagAfter;
                } else {
                    if (!it.isBuy || it.status != ConsignItem.STATUS_SOLD) {
                        Service.gI().sendThongBao(pl, "Vật phẩm không tồn tại hoặc chưa được bán");
                        return false;
                    }
                    if ((it.goldSell > 0 && it.gemSell > 0) || (it.goldSell <= 0 && it.gemSell <= 0)) {
                        Service.gI().sendThongBao(pl, "Đơn ký gửi không hợp lệ");
                        return false;
                    }

                    long goldAfter = pl.inventory.gold;
                    int gemAfter = pl.inventory.gem;
                    if (it.goldSell > 0) {
                        long payoutGold = it.goldSell - (long) it.goldSell * 5L / 100L;
                        if (payoutGold < 0 || pl.inventory.gold > Inventory.LIMIT_GOLD - payoutGold) {
                            Service.gI().sendThongBao(pl, "Vàng sẽ vượt giới hạn, hãy cất bớt trước khi lĩnh");
                            return false;
                        }
                        goldAfter = pl.inventory.gold + payoutGold;
                    } else {
                        int payoutGem = it.gemSell - it.gemSell * 5 / 100;
                        if (payoutGem < 0 || (long) pl.inventory.gem + payoutGem > Integer.MAX_VALUE) {
                            Service.gI().sendThongBao(pl, "Ngọc đã đạt giới hạn");
                            return false;
                        }
                        gemAfter = pl.inventory.gem + payoutGem;
                    }

                    final long committedGold = goldAfter;
                    final int committedGem = gemAfter;
                    try (Connection con = connectionSupplier.get()) {
                        JdbcTransaction.execute(con, tx -> {
                            if (!ConsignShopDAO.transitionStatus(tx, it.id,
                                    ConsignItem.STATUS_SOLD, ConsignItem.STATUS_CLAIMED, (int) pl.id, null)) {
                                throw new SQLException("consign item claim failed: " + it.id);
                            }
                            PlayerDAO.updateConsignInventory(tx, pl, committedGold, committedGem, pl.inventory.itemsBag);
                            return null;
                        });
                    } catch (Exception e) {
                        Logger.logException(ConsignShopService.class, e, "Failed to claim consign item " + id);
                        Service.gI().sendThongBao(pl, "Không thể lĩnh tiền lúc này, vui lòng thử lại");
                        return false;
                    }

                    it.status = ConsignItem.STATUS_CLAIMED;
                    ConsignShopManager.gI().removeItem(it);
                    pl.inventory.gold = committedGold;
                    pl.inventory.gem = committedGem;
                }
            }
        }

        if (action == 1) {
            InventoryService.gI().sendItemBags(pl);
            Service.gI().sendMoney(pl);
            Service.gI().sendThongBao(pl, "Hủy bán vật phẩm thành công");
        } else {
            Service.gI().sendMoney(pl);
            Service.gI().sendThongBao(pl, "Bạn đã bán vật phẩm thành công");
        }
        openShopKyGui(pl);
        return true;
    }

    public List<ConsignItem> getItemCanKiGui(Player pl) {
        List<ConsignItem> its = new ArrayList<>();
        if (pl == null) {
            return its;
        }
        for (ConsignItem it : ConsignShopManager.gI().snapshotItems()) {
            if (it != null && it.player_sell == pl.id
                    && (it.status == ConsignItem.STATUS_SELLING || it.status == ConsignItem.STATUS_SOLD)) {
                its.add(it);
            }
        }
        if (pl.inventory != null && pl.inventory.itemsBag != null) {
            synchronized (pl.inventory) {
                for (int i = 0; i < pl.inventory.itemsBag.size(); i++) {
                    Item it = pl.inventory.itemsBag.get(i);
                    if (it != null && it.template != null && it.isDoKyGui()) {
                        its.add(new ConsignItem(i, it.template.id, (int) pl.id, pl.name, (byte) 4,
                                -1, -1, it.quantity, -1L, it.itemOptions, false, ConsignItem.STATUS_SELLING, null));
                    }
                }
            }
        }
        return its;
    }

    public int getMaxId() {
        List<Integer> ids = new ArrayList<>();
        for (ConsignItem it : ConsignShopManager.gI().snapshotItems()) {
            if (it != null) {
                ids.add(it.id);
            }
        }
        return ids.isEmpty() ? 0 : Collections.max(ids);
    }

    public byte getTabKiGui(Item it) {
        if (it.template.type >= 0 && it.template.type <= 2) {
            return 0;
        } else if (it.template.type >= 3 && it.template.type <= 4) {
            return 1;
        } else if (it.template.type == 29) {
            return 2;
        } else {
            return 3;
        }
    }

    public void KiGui(Player pl, int id, int money, byte moneyType, int quantity) {
        tryKiGui(pl, id, money, moneyType, quantity, BlackGokuManager::getConnection);
    }

    /** Validates membership, item slot, price, quantity (1..99), and lists item atomically. */
    public boolean tryKiGui(Player pl, int id, int money, byte moneyType, int quantity,
            ConnectionSupplier connectionSupplier) {
        if (pl == null || pl.inventory == null || pl.inventory.itemsBag == null
                || pl.idMark == null || !pl.idMark.isLoadedAllDataPlayer() || connectionSupplier == null) {
            return false;
        }
        if (pl.getSession() == null || !pl.getSession().actived) {
            Service.gI().sendThongBao(pl, "Bạn chưa kích hoạt thành viên!!!");
            return false;
        }
        if (money <= 0 || quantity <= 0 || (moneyType != 0 && moneyType != 1)) {
            Service.gI().sendThongBao(pl, "Có lỗi xảy ra");
            openShopKyGui(pl);
            return false;
        }
        if (quantity > MAX_LISTING_QUANTITY) {
            Service.gI().sendThongBao(pl, "Ký gửi tối đa x99");
            openShopKyGui(pl);
            return false;
        }

        synchronized (pl.inventory) {
            if (id < 0 || id >= pl.inventory.itemsBag.size()) {
                Service.gI().sendThongBao(pl, "Không thể thực hiện");
                return false;
            }
            Item sourceItem = pl.inventory.itemsBag.get(id);
            if (sourceItem == null || !sourceItem.isNotNullItem() || !sourceItem.isDoKyGui()) {
                Service.gI().sendThongBao(pl, "Vật phẩm không thể ký");
                openShopKyGui(pl);
                return false;
            }
            if (quantity > sourceItem.quantity) {
                Service.gI().sendThongBao(pl, "Có lỗi xảy ra");
                openShopKyGui(pl);
                return false;
            }
            if (pl.inventory.gem < FEE_LISTING_GEM) {
                Service.gI().sendThongBao(pl, "Bạn cần có ít nhất 5 ngọc xanh để làm phí đăng bán");
                return false;
            }

            List<Item> bagAfter = copyBag(pl.inventory.itemsBag);
            InventoryService.gI().subQuantityItem(bagAfter, bagAfter.get(id), quantity);

            int goldSell = moneyType == 0 ? money : -1;
            int gemSell = moneyType == 1 ? money : -1;
            ConsignItem listing = new ConsignItem(
                    0, sourceItem.template.id, (int) pl.id, pl.name, getTabKiGui(sourceItem),
                    goldSell, gemSell, quantity, System.currentTimeMillis(),
                    sourceItem.itemOptions, false, ConsignItem.STATUS_SELLING, null);

            int gemAfter = pl.inventory.gem - FEE_LISTING_GEM;
            int generatedId;
            try (Connection con = connectionSupplier.get()) {
                generatedId = JdbcTransaction.execute(con, tx -> {
                    int assignedId = ConsignShopDAO.insertListing(tx, listing);
                    PlayerDAO.updateConsignInventory(tx, pl, pl.inventory.gold, gemAfter, bagAfter);
                    return assignedId;
                });
            } catch (Exception e) {
                Logger.logException(ConsignShopService.class, e, "Failed to create consign listing for player " + pl.id);
                Service.gI().sendThongBao(pl, "Không thể đăng bán lúc này, vui lòng thử lại");
                return false;
            }

            listing.id = generatedId;
            pl.inventory.gem = gemAfter;
            pl.inventory.itemsBag = bagAfter;
            ConsignShopManager.gI().addItem(listing);
        }

        InventoryService.gI().sendItemBags(pl);
        openShopKyGui(pl);
        Service.gI().sendMoney(pl);
        Service.gI().sendThongBao(pl, "Đăng bán thành công");
        return true;
    }

    public void openShopKyGui(Player pl) {
        if (pl == null || pl.getSession() == null) {
            return;
        }
        Message msg = null;
        try {
            msg = new Message(-44);
            msg.writer().writeByte(2);
            msg.writer().writeByte(5);
            for (byte i = 0; i < 5; i++) {
                if (i == 4) {
                    List<ConsignItem> canSell = getItemCanKiGui(pl);
                    msg.writer().writeUTF(ConsignShopManager.gI().tabName[i]);
                    msg.writer().writeByte(0);
                    msg.writer().writeByte(canSell.size());
                    for (ConsignItem itk : canSell) {
                        if (itk == null) {
                            continue;
                        }
                        int buyType = getItemBuy(pl, itk) == null ? 0 : (itk.isBuy ? 2 : 1);
                        writeShopItemPacket(msg, pl, itk, true, 1, 2, buyType);
                    }
                } else {
                    List<ConsignItem> items = getItemKyGui(i);
                    List<ConsignItem> itemsSend = getItemKyGui(i, ITEMS_PER_PAGE);
                    msg.writer().writeUTF(ConsignShopManager.gI().tabName[i]);
                    int cTab = (int) Math.ceil((double) items.size() / ITEMS_PER_PAGE);
                    byte tab = (byte) (cTab > 0 ? cTab : 1);
                    msg.writer().writeByte(tab); // max page
                    msg.writer().writeByte(itemsSend.size());
                    for (ConsignItem itk : itemsSend) {
                        writeShopItemPacket(msg, pl, itk, false, itk.player_sell == pl.id ? 1 : 0, 2, 0);
                    }
                }
            }
            pl.sendMessage(msg);
        } catch (Exception e) {
            Logger.logException(ConsignShopService.class, e);
        } finally {
            if (msg != null) {
                msg.cleanup();
            }
        }
    }

    private void writeShopItemPacket(Message msg, Player pl, ConsignItem itk, boolean includeBuyType,
            int isMe, int trailingZeroBytes, int... buyTypeOverride) throws Exception {
        Item it = ItemService.gI().createNewItem(itk.itemId);
        it.itemOptions.clear();
        if (itk.options.isEmpty()) {
            it.itemOptions.add(new ItemOption(73, 0));
        } else {
            it.itemOptions.addAll(ConsignItem.copyOptions(itk.options));
        }
        msg.writer().writeShort(it.template.id);
        msg.writer().writeShort(itk.id);
        msg.writer().writeInt(itk.goldSell);
        msg.writer().writeInt(itk.gemSell);
        msg.writer().writeByte(includeBuyType && buyTypeOverride.length > 0 ? buyTypeOverride[0] : 0);
        if (pl.getSession().version >= 222) {
            msg.writer().writeInt(itk.quantity);
        } else {
            msg.writer().writeByte(itk.quantity);
        }
        msg.writer().writeByte(isMe);
        msg.writer().writeByte(it.itemOptions.size());
        for (int a = 0; a < it.itemOptions.size(); a++) {
            msg.writer().writeByte(it.itemOptions.get(a).optionTemplate.id);
            msg.writer().writeShort(it.itemOptions.get(a).param);
        }
        for (int z = 0; z < trailingZeroBytes; z++) {
            msg.writer().writeByte(0);
        }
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
