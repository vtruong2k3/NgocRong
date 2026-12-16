package map.Service;

import consts.ConstMap;
import player.Pet;
import player.Player;

public final class MapEntryPolicy {

    public static final long MIN_DA_MAI_POWER = 80_000_000_000L;

    private MapEntryPolicy() {
    }

    public static boolean canEnter(int currentMapId, int destinationMapId, long power) {
        return canEnter(currentMapId, destinationMapId, power, false);
    }

    public static boolean canEnter(Player player, int currentMapId, int destinationMapId) {
        if (player == null) {
            return false;
        }
        boolean admin = player.isAdmin();
        if (player instanceof Pet pet && pet.master != null && pet.master.isAdmin()) {
            admin = true;
        }
        return canEnter(currentMapId, destinationMapId, getEffectivePower(player), admin);
    }

    private static boolean canEnter(int currentMapId, int destinationMapId, long power, boolean admin) {
        if (destinationMapId != ConstMap.MAP_MO_DA_MAI
                || currentMapId == ConstMap.MAP_MO_DA_MAI || admin) {
            return true;
        }
        return power >= MIN_DA_MAI_POWER;
    }

    public static long getEffectivePower(Player player) {
        if (player instanceof Pet pet && pet.master != null) {
            return pet.master.nPoint.power;
        }
        return player.nPoint.power;
    }
}
