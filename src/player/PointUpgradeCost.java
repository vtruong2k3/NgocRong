package player;

/** Calculates the potential required to raise a single character stat. */
public final class PointUpgradeCost {

    private PointUpgradeCost() {
    }

    public static long calculate(byte type, short point, int hp, int mp, int damage, int defense, int crit) {
        if (point <= 0 || point > 1000) {
            throw new IllegalArgumentException("point must be between 1 and 1000");
        }
        if (hp < 0 || mp < 0 || damage < 0 || defense < 0 || crit < 0) {
            throw new IllegalArgumentException("current stats cannot be negative");
        }
        return switch (type) {
            case 0 -> hpMpCost(hp, point);
            case 1 -> hpMpCost(mp, point);
            case 2 -> Math.multiplyExact(
                    Math.multiplyExact((long) point, 2L * damage + point - 1L) / 2L, 100L);
            case 3 -> Math.multiplyExact(
                    Math.multiplyExact((long) point, 2L * defense + point + 9L) / 2L, 100_000L);
            case 4 -> critCost(crit, point);
            default -> throw new IllegalArgumentException("unknown stat type: " + type);
        };
    }

    private static long hpMpCost(int current, short point) {
        long increase = point * 20L;
        long firstAndLast = Math.addExact(Math.multiplyExact(2L, (long) current + 1000L), increase - 20L);
        return Math.multiplyExact((long) point, firstAndLast) / 2L;
    }

    private static long critCost(int current, short point) {
        long total = 0L;
        for (int i = 0; i < point; i++) {
            long cost = 50_000_000L;
            for (long level = 0; level < (long) current + i; level++) {
                cost = Math.multiplyExact(cost, 5L);
            }
            total = Math.addExact(total, cost);
        }
        return total;
    }
}
