package mob;

import consts.ConstMap;
import player.Pet;
import player.Player;

/** Drop rules for the free-to-play Da Mai mining map. */
public final class DaMaiDropPolicy {

    public static final int MAP_ID = ConstMap.MAP_MO_DA_MAI;
    public static final int ITEM_TEMP_ID = 1439;
    public static final int DROP_DENOMINATOR = 500;

    private DaMaiDropPolicy() {
    }

    public static boolean shouldDrop(int mapId, int roll) {
        return mapId == MAP_ID && roll == 0;
    }

    public static long getLootOwnerId(Player killer) {
        if (killer instanceof Pet pet && pet.master != null) {
            return pet.master.id;
        }
        return killer.id;
    }
}
