package npc;

import player.Player;

/**
 * Resolves rock-paper-scissors (Oan Tu Ti) wagers atomically with balance and input checks.
 */
public final class OttSettlement {

    public static final long WAGER_GOLD = 5_000_000L;
    public static final long WIN_REWARD_GOLD = 4_800_000L;

    public enum Result {
        INVALID,
        INSUFFICIENT_GOLD,
        TIE,
        PLAYER1_WIN,
        PLAYER2_WIN
    }

    private OttSettlement() {
    }

    /**
     * Validates selections and settles a 5M gold wager between two distinct players under sorted inventory locks.
     */
    public static Result settle(Player p1, Player p2, int select1, int select2) {
        if (p1 == null || p2 == null || p1.equals(p2) || p1.id == p2.id
                || p1.inventory == null || p2.inventory == null) {
            return Result.INVALID;
        }
        if (select1 < 0 || select1 > 2 || select2 < 0 || select2 > 2) {
            return Result.INVALID;
        }
        Player first = p1.id < p2.id
                || (p1.id == p2.id && System.identityHashCode(p1.inventory) <= System.identityHashCode(p2.inventory))
                ? p1 : p2;
        Player second = (first == p1) ? p2 : p1;
        synchronized (first.inventory) {
            synchronized (second.inventory) {
                if (p1.inventory.gold < WAGER_GOLD || p2.inventory.gold < WAGER_GOLD) {
                    return Result.INSUFFICIENT_GOLD;
                }
                if (select1 == select2) {
                    return Result.TIE;
                }
                boolean p1Wins = (select1 == 0 && select2 == 2)
                        || (select1 == 1 && select2 == 0)
                        || (select1 == 2 && select2 == 1);
                if (p1Wins) {
                    p1.inventory.addGold(WIN_REWARD_GOLD);
                    p2.inventory.gold -= WAGER_GOLD;
                    return Result.PLAYER1_WIN;
                }
                p1.inventory.gold -= WAGER_GOLD;
                p2.inventory.addGold(WIN_REWARD_GOLD);
                return Result.PLAYER2_WIN;
            }
        }
    }
}
