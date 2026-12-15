package managers;

import data.BlackGokuManager;
import data.JdbcTransaction;
import database.ConsignShopDAO;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import player.system.ConsignItem;
import utils.Logger;

public class ConsignShopManager {

    private static ConsignShopManager instance;

    public static ConsignShopManager gI() {
        if (instance == null) {
            instance = new ConsignShopManager();
        }
        return instance;
    }

    public String[] tabName = {"Trang bị", "Phụ kiện", "Hỗ trợ", "Linh tinh", ""};

    public final List<ConsignItem> listItem = new ArrayList<>();

    public List<ConsignItem> snapshotItems() {
        synchronized (this.listItem) {
            return new ArrayList<>(this.listItem);
        }
    }

    public ConsignItem getById(int id) {
        synchronized (this.listItem) {
            for (ConsignItem it : this.listItem) {
                if (it != null && it.id == id) {
                    return it;
                }
            }
            return null;
        }
    }

    public ConsignItem getBySellerAndId(long sellerId, int id) {
        synchronized (this.listItem) {
            for (ConsignItem it : this.listItem) {
                if (it != null && it.id == id && it.player_sell == sellerId) {
                    return it;
                }
            }
            return null;
        }
    }

    public void addItem(ConsignItem item) {
        if (item == null) {
            return;
        }
        synchronized (this.listItem) {
            this.listItem.add(item);
        }
    }

    public boolean removeItem(ConsignItem item) {
        if (item == null) {
            return false;
        }
        synchronized (this.listItem) {
            return this.listItem.remove(item);
        }
    }

    public boolean contains(ConsignItem item) {
        if (item == null) {
            return false;
        }
        synchronized (this.listItem) {
            return this.listItem.contains(item);
        }
    }

    public void save() {
        List<ConsignItem> snapshot = snapshotItems();
        try (Connection con = BlackGokuManager.getConnection()) {
            JdbcTransaction.execute(con, tx -> {
                for (ConsignItem it : snapshot) {
                    if (it != null) {
                        ConsignShopDAO.upsertActiveOrder(tx, it);
                    }
                }
                return null;
            });
        } catch (Exception e) {
            Logger.logException(ConsignShopManager.class, e, "Failed to sync consign shop on shutdown");
        }
    }
}
