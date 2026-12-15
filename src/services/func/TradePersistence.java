package services.func;

import data.JdbcTransaction;
import database.HistoryTransactionDAO;
import database.PlayerDAO;
import item.Item;
import player.Player;
import java.sql.Connection;
import java.util.List;

/** Writes both sides of one trade and its history as one database transaction. */
public final class TradePersistence {

    private TradePersistence() {
    }

    public static void persist(Connection connection, Player player1, Player player2,
            int goldOffer1, int goldOffer2, List<Item> itemsOffer1, List<Item> itemsOffer2,
            List<Item> bag1Before, List<Item> bag2Before,
            List<Item> bag1After, List<Item> bag2After,
            long gold1Before, long gold2Before, long gold1After, long gold2After) throws Exception {
        JdbcTransaction.execute(connection, transactionConnection -> {
            PlayerDAO.updateTradeInventory(transactionConnection, player1, gold1After, bag1After);
            PlayerDAO.updateTradeInventory(transactionConnection, player2, gold2After, bag2After);
            HistoryTransactionDAO.insert(transactionConnection, player1, player2,
                    goldOffer1, goldOffer2, itemsOffer1, itemsOffer2,
                    bag1Before, bag2Before, bag1After, bag2After,
                    gold1Before, gold2Before, gold1After, gold2After);
            return null;
        });
    }
}
