package services.func;

import item.Item;
import java.util.List;
import player.Inventory;

/** Pure validation helpers for the final state of a two-player trade. */
public final class TradeSettlement {

    public record FinalGold(long player1, long player2) {
    }

    private TradeSettlement() {
    }

    public static FinalGold calculateGold(long player1Balance, long player2Balance,
            int player1Offer, int player2Offer) {
        if (player1Balance < 0 || player2Balance < 0
                || player1Balance > Inventory.LIMIT_GOLD || player2Balance > Inventory.LIMIT_GOLD
                || player1Offer < 0 || player2Offer < 0
                || player1Offer > player1Balance || player2Offer > player2Balance) {
            throw new IllegalArgumentException("invalid trade gold offer");
        }
        long player1After = Math.addExact(Math.subtractExact(player1Balance, player1Offer), player2Offer);
        long player2After = Math.addExact(Math.subtractExact(player2Balance, player2Offer), player1Offer);
        if (player1After > Inventory.LIMIT_GOLD || player2After > Inventory.LIMIT_GOLD) {
            throw new IllegalArgumentException("trade would exceed the gold limit");
        }
        return new FinalGold(player1After, player2After);
    }

    public static boolean matchesBag(List<Item> current, List<Item> snapshot) {
        if (current == null || snapshot == null || current.size() != snapshot.size()) {
            return false;
        }
        for (int i = 0; i < current.size(); i++) {
            Item left = current.get(i);
            Item right = snapshot.get(i);
            if (left == null || right == null) {
                if (left != right) return false;
                continue;
            }
            boolean leftHasItem = left.isNotNullItem();
            boolean rightHasItem = right.isNotNullItem();
            if (leftHasItem != rightHasItem) return false;
            if (!leftHasItem) continue;
            if (left.template.id != right.template.id || left.quantity != right.quantity
                    || left.createTime != right.createTime || !sameOptions(left.itemOptions, right.itemOptions)) {
                return false;
            }
        }
        return true;
    }

    private static boolean sameOptions(List<Item.ItemOption> left, List<Item.ItemOption> right) {
        if (left == null || right == null || left.size() != right.size()) {
            return false;
        }
        for (int i = 0; i < left.size(); i++) {
            Item.ItemOption leftOption = left.get(i);
            Item.ItemOption rightOption = right.get(i);
            if (leftOption == null || rightOption == null) {
                if (leftOption != rightOption) return false;
            } else if (leftOption.optionTemplate == null || rightOption.optionTemplate == null
                    || leftOption.optionTemplate.id != rightOption.optionTemplate.id
                    || leftOption.param != rightOption.param) {
                return false;
            }
        }
        return true;
    }
}
