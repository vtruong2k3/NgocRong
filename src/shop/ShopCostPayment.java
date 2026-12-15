package shop;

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
