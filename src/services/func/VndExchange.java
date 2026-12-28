package services.func;

import consts.ConstItem;
import data.JdbcExecutor;
import data.JdbcTransaction;
import database.PlayerDAO;
import item.Item;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import network.MySession;
import player.Player;
import player.Service.InventoryService;
import services.ItemService;
import utils.Logger;

/**
 * Đổi VND lấy Thỏi vàng: trừ account.vnd và ghi túi trong cùng một giao dịch DB (P0-20).
 * RAM chỉ đổi sau khi commit; nếu không rõ DB đã commit hay chưa thì chặn lần lưu kế tiếp
 * và buộc người chơi đăng nhập lại để đọc trạng thái thật.
 */
public final class VndExchange {

    public static final int MIN_VND = 10_000;
    public static final int MAX_VND = 500_000;
    public static final int STEP_VND = 1_000;
    public static final int BARS_PER_STEP = 2;

    public enum Result {
        SUCCESS, INVALID_AMOUNT, NOT_ACTIVED, NOT_ENOUGH_VND, BAG_FULL, UNAVAILABLE, DATABASE_ERROR
    }

    @FunctionalInterface
    public interface ConnectionSupplier {
        Connection get() throws Exception;
    }

    private static final class NotEnoughVnd extends Exception {
    }

    private VndExchange() {
    }

    public static Result exchange(Player player, int vnd, ConnectionSupplier connections) {
        if (player == null || player.inventory == null || player.getSession() == null || connections == null) {
            return Result.UNAVAILABLE;
        }
        if (vnd < MIN_VND || vnd > MAX_VND || vnd % STEP_VND != 0) {
            return Result.INVALID_AMOUNT;
        }
        MySession session = player.getSession();
        if (!session.actived) {
            return Result.NOT_ACTIVED;
        }
        player.saveLock.lock();
        try {
            if (player.beforeDispose || player.skipDatabaseSaveAfterTradeFailure
                    || player.idMark == null || !player.idMark.isLoadedAllDataPlayer()) {
                return Result.UNAVAILABLE;
            }
            synchronized (player.inventory) {
                List<Item> bagAfter = copyBag(player.inventory.itemsBag);
                Item bars = ItemService.gI().createNewItem((short) ConstItem.THOI_VANG,
                        vnd / STEP_VND * BARS_PER_STEP);
                if (!InventoryService.gI().addItemList(bagAfter, bars)) {
                    return Result.BAG_FULL;
                }
                Connection con;
                try {
                    con = connections.get();
                } catch (Exception e) {
                    Logger.logException(VndExchange.class, e, "Không mở được kết nối đổi VND");
                    return Result.UNAVAILABLE;
                }
                try (con) {
                    JdbcTransaction.execute(con, tx -> {
                        int rows = JdbcExecutor.executeUpdate(tx,
                                "update account set vnd = vnd - ? where id = ? and vnd >= ?",
                                vnd, session.userId, vnd);
                        if (rows != 1) {
                            throw new NotEnoughVnd();
                        }
                        PlayerDAO.updateTradeInventory(tx, player, player.inventory.gold, bagAfter);
                        return null;
                    });
                } catch (NotEnoughVnd e) {
                    return Result.NOT_ENOUGH_VND;
                } catch (Exception e) {
                    Logger.logException(VndExchange.class, e, "Đổi VND lỗi, player=" + player.id);
                    player.skipDatabaseSaveAfterTradeFailure = true;
                    return Result.DATABASE_ERROR;
                }
                player.inventory.itemsBag = bagAfter;
                session.vnd -= vnd;
                return Result.SUCCESS;
            }
        } finally {
            player.saveLock.unlock();
        }
    }

    private static List<Item> copyBag(List<Item> source) {
        List<Item> copy = new ArrayList<>(source.size());
        for (Item item : source) {
            copy.add(item == null || !item.isNotNullItem()
                    ? ItemService.gI().createItemNull()
                    : ItemService.gI().copyItem(item));
        }
        return copy;
    }
}
