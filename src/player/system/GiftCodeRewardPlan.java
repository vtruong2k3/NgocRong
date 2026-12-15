package player.system;

import item.Item;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import player.Inventory;
import player.Service.InventoryService;
import server.Manager;
import services.ItemService;

/** Validates and prepares a complete giftcode reward without mutating the player's inventory. */
public final class GiftCodeRewardPlan {

    public static final int LIMIT_GEM = 200_000_000;
    public static final int LIMIT_RUBY = 200_000_000;

    public enum Failure {
        NONE,
        INVALID_REWARD,
        BAG_FULL,
        WALLET_LIMIT
    }

    public record PrepareResult(GiftCodeRewardPlan plan, Failure failure) {

        public boolean isSuccess() {
            return plan != null && failure == Failure.NONE;
        }
    }

    public final long gold;
    public final int gem;
    public final int ruby;
    private final List<Item> itemsBag;

    private GiftCodeRewardPlan(long gold, int gem, int ruby, List<Item> itemsBag) {
        this.gold = gold;
        this.gem = gem;
        this.ruby = ruby;
        this.itemsBag = itemsBag;
    }

    public static PrepareResult prepare(GiftCode giftCode, Inventory inventory) {
        if (giftCode == null || inventory == null || giftCode.detail == null || giftCode.detail.isEmpty()
                || giftCode.option == null || inventory.itemsBag == null
                || inventory.gold < 0 || inventory.gold > Inventory.LIMIT_GOLD
                || inventory.gem < 0 || inventory.gem > LIMIT_GEM
                || inventory.ruby < 0 || inventory.ruby > LIMIT_RUBY) {
            return failure(Failure.INVALID_REWARD);
        }

        List<Item> bag = copyBag(inventory.itemsBag);
        if (bag == null || bag.size() > Inventory.MAX_ITEMS_BAG) {
            return failure(Failure.INVALID_REWARD);
        }

        long gold = inventory.gold;
        int gem = inventory.gem;
        int ruby = inventory.ruby;
        for (Map.Entry<Integer, Integer> reward : giftCode.detail.entrySet()) {
            Integer itemId = reward.getKey();
            Integer quantity = reward.getValue();
            if (itemId == null || quantity == null || quantity <= 0) {
                return failure(Failure.INVALID_REWARD);
            }

            if (itemId < 0) {
                if (giftCode.option.get(itemId) != null && !giftCode.option.get(itemId).isEmpty()) {
                    return failure(Failure.INVALID_REWARD);
                }
                switch (itemId) {
                    case -1 -> {
                        long nextGold = gold + (long) quantity;
                        if (nextGold > Inventory.LIMIT_GOLD) {
                            return failure(Failure.WALLET_LIMIT);
                        }
                        gold = nextGold;
                    }
                    case -2 -> {
                        long nextGem = (long) gem + quantity;
                        if (nextGem > LIMIT_GEM) {
                            return failure(Failure.WALLET_LIMIT);
                        }
                        gem = (int) nextGem;
                    }
                    case -3 -> {
                        long nextRuby = (long) ruby + quantity;
                        if (nextRuby > LIMIT_RUBY) {
                            return failure(Failure.WALLET_LIMIT);
                        }
                        ruby = (int) nextRuby;
                    }
                    default -> {
                        return failure(Failure.INVALID_REWARD);
                    }
                }
                continue;
            }

            Item templateItem = createGiftItem(itemId, quantity, giftCode.option.get(itemId));
            if (templateItem == null) {
                return failure(Failure.INVALID_REWARD);
            }
            switch (templateItem.template.type) {
                case 9 -> {
                    long nextGold = gold + (long) quantity;
                    if (nextGold > Inventory.LIMIT_GOLD) {
                        return failure(Failure.WALLET_LIMIT);
                    }
                    gold = nextGold;
                }
                case 10 -> {
                    long nextGem = (long) gem + quantity;
                    if (nextGem > LIMIT_GEM) {
                        return failure(Failure.WALLET_LIMIT);
                    }
                    gem = (int) nextGem;
                }
                case 34 -> {
                    long nextRuby = (long) ruby + quantity;
                    if (nextRuby > LIMIT_RUBY) {
                        return failure(Failure.WALLET_LIMIT);
                    }
                    ruby = (int) nextRuby;
                }
                default -> {
                    if (!InventoryService.gI().addItemList(bag, templateItem)) {
                        return failure(Failure.BAG_FULL);
                    }
                }
            }
        }
        return new PrepareResult(new GiftCodeRewardPlan(gold, gem, ruby, bag), Failure.NONE);
    }

    public List<Item> copyItemsBag() {
        List<Item> copy = copyBag(itemsBag);
        return copy == null ? List.of() : copy;
    }

    private static Item createGiftItem(int itemId, int quantity, List<Item.ItemOption> options) {
        if (itemId < 0 || itemId > Short.MAX_VALUE || itemId >= Manager.ITEM_TEMPLATES.size()) {
            return null;
        }
        var template = Manager.ITEM_TEMPLATES.get(itemId);
        if (template == null || template.id != itemId || !isSupportedItem(itemId, template.type)) {
            return null;
        }
        Item item = ItemService.gI().createNewItem((short) itemId, quantity);
        if (item == null || item.template == null || item.template.id != itemId
                || item.itemOptions == null) {
            return null;
        }
        item.itemOptions.clear();
        if (options != null) {
            for (Item.ItemOption option : options) {
                if (option == null || option.optionTemplate == null || option.param < 0) {
                    return null;
                }
                item.itemOptions.add(new Item.ItemOption(option.optionTemplate, option.param));
            }
        }
        return item;
    }

    private static boolean isUnsupportedItem(int itemId) {
        return itemId == 74 || itemId == 453 || itemId == 517 || itemId == 518
                || itemId >= 353 && itemId <= 362
                || itemId >= 372 && itemId <= 378;
    }

    public static boolean isSupportedItem(int itemId, byte type) {
        return !isUnsupportedItem(itemId) && type != 13;
    }

    private static List<Item> copyBag(List<Item> source) {
        List<Item> copy = new ArrayList<>(source.size());
        for (Item item : source) {
            if (item == null) {
                return null;
            }
            if (!item.isNotNullItem()) {
                copy.add(ItemService.gI().createItemNull());
                continue;
            }
            if (item.quantity <= 0 || item.itemOptions == null) {
                return null;
            }
            Item cloned = ItemService.gI().copyItem(item);
            for (Item.ItemOption option : cloned.itemOptions) {
                if (option == null || option.optionTemplate == null) {
                    return null;
                }
            }
            copy.add(cloned);
        }
        return copy;
    }

    private static PrepareResult failure(Failure failure) {
        return new PrepareResult(null, failure);
    }
}
