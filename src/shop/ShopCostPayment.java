package shop;

import item.Item;
import player.Inventory;

/** Validates and atomically deducts a shop price from one inventory. */
public final class ShopCostPayment {

    public static final byte COST_GOLD = 0;
    public static final byte COST_GEM = 1;
    public static final byte COST_RUBY = 3;
    public static final byte COST_COUPON = 4;

    public enum Result {
        SUCCESS,
        INSUFFICIENT_FUNDS,
        INVALID_PRICE
    }

    private ShopCostPayment() {
    }

    public static Result charge(Inventory inventory, byte currency, int amount) {
        if (inventory == null || amount < 0) {
            return Result.INVALID_PRICE;
        }
        synchronized (inventory) {
            long balance = switch (currency) {
                case COST_GOLD -> inventory.gold;
                case COST_GEM -> inventory.gem;
                case COST_RUBY -> inventory.ruby;
                case COST_COUPON -> inventory.coupon;
                default -> Long.MIN_VALUE;
            };
            if (balance == Long.MIN_VALUE || balance < 0) {
                return Result.INVALID_PRICE;
            }
            if (balance < amount) {
                return Result.INSUFFICIENT_FUNDS;
            }
            switch (currency) {
                case COST_GOLD -> inventory.gold -= amount;
                case COST_GEM -> inventory.gem -= amount;
                case COST_RUBY -> inventory.ruby -= amount;
                case COST_COUPON -> inventory.coupon -= amount;
                default -> throw new IllegalStateException("validated currency changed");
            }
            return Result.SUCCESS;
        }
    }

    /**
     * Atomically consumes a template-based currency from all matching bag stacks.
     * Item options, including the no-trade option, do not prevent server-side use.
     */
    public static Result chargeItem(Inventory inventory, int itemTemplateId, int amount) {
        if (inventory == null || inventory.itemsBag == null || itemTemplateId < 0 || amount < 0) {
            return Result.INVALID_PRICE;
        }
        synchronized (inventory) {
            long available = 0;
            for (Item item : inventory.itemsBag) {
                if (matchesCurrencyItem(item, itemTemplateId)) {
                    available += item.quantity;
                }
            }
            if (available < amount) {
                return Result.INSUFFICIENT_FUNDS;
            }

            int remaining = amount;
            for (int index = 0; index < inventory.itemsBag.size() && remaining > 0;) {
                Item item = inventory.itemsBag.get(index);
                if (!matchesCurrencyItem(item, itemTemplateId)) {
                    index++;
                    continue;
                }
                int consumed = Math.min(item.quantity, remaining);
                item.quantity -= consumed;
                remaining -= consumed;
                if (item.quantity <= 0) {
                    inventory.itemsBag.remove(index);
                } else {
                    index++;
                }
            }
            return remaining == 0 ? Result.SUCCESS : Result.INSUFFICIENT_FUNDS;
        }
    }

    private static boolean matchesCurrencyItem(Item item, int itemTemplateId) {
        return item != null && item.isNotNullItem() && item.template.id == itemTemplateId && item.quantity > 0;
    }

    public static long balance(Inventory inventory, byte currency) {
        if (inventory == null) {
            return -1L;
        }
        return switch (currency) {
            case COST_GOLD -> inventory.gold;
            case COST_GEM -> inventory.gem;
            case COST_RUBY -> inventory.ruby;
            case COST_COUPON -> inventory.coupon;
            default -> -1L;
        };
    }
}
