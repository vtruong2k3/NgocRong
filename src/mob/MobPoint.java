package mob;
import utils.Util;

public class MobPoint {

    public final Mob mob;
    public int hp;
    public int maxHp;
    public int dame;

    public MobPoint(Mob mob) {
        this.mob = mob;
    }

    public int getHpFull() {
        return maxHp;
    }

    public void setHpFull(int hp) {
        maxHp = hp;
    }

    public int gethp() {
        return hp;
    }

    public void sethp(int hp) {
        if (this.hp < 0) {
            this.hp = 0;
        } else {
            this.hp = hp;
        }
    }

    public int getDameAttack() {
        return this.dame != 0 ? this.dame + Util.nextInt(-(this.dame / 100), (this.dame / 100))
                : getDameAttackFromHp();
    }

    private int getDameAttackFromHp() {
        long hpDamage = (long) this.getHpFull()
                * Util.nextInt(mob.pDame - 1, mob.pDame + 1) / 100L;
        long levelDamage = Util.nextInt(-(mob.level * 10), mob.level * 10);
        long damage = hpDamage + levelDamage;
        return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, damage));
    }

    public static int calculateHpDrain(int maxHp, int currentHp, int percent) {
        if (maxHp <= 0 || currentHp <= 1 || percent <= 0) {
            return 0;
        }
        long drain = (long) maxHp * percent / 100L;
        return (int) Math.min(drain, (long) currentHp - 1L);
    }
}
