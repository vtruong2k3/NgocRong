package matches;
import consts.ConstAchievement;
import matches.PVP;
import matches.TYPE_LOSE_PVP;
import matches.TYPE_PVP;
import services.AchievementService;
import player.Player;
import server.AutoSaveService;
import server.Client;
import services.Service;
import utils.Util;

public class ThachDau extends PVP {

    private final int goldThachDau;
    private final long goldReward;
    private boolean stakeHeld;

    public ThachDau(Player p1, Player p2, int goldThachDau) {
        super(TYPE_PVP.THACH_DAU, p1, p2);
        this.goldThachDau = goldThachDau;
        this.goldReward = (long) goldThachDau * 80L / 100L;
    }

    @Override
    protected boolean prepareMatch() {
        if (this.goldThachDau <= 0 || this.p1 == null || this.p2 == null
                || this.p1.inventory == null || this.p2.inventory == null) {
            return false;
        }
        Player first = this.p1.id < this.p2.id
                || (this.p1.id == this.p2.id && System.identityHashCode(this.p1.inventory) <= System.identityHashCode(this.p2.inventory))
                ? this.p1 : this.p2;
        Player second = (first == this.p1) ? this.p2 : this.p1;
        synchronized (first.inventory) {
            synchronized (second.inventory) {
                if (this.p1.inventory.gold < this.goldThachDau || this.p2.inventory.gold < this.goldThachDau) {
                    return false;
                }
                this.p1.inventory.gold -= this.goldThachDau;
                this.p2.inventory.gold -= this.goldThachDau;
                this.stakeHeld = true;
            }
        }
        if (this.p1.idMark != null) {
            this.p1.idMark.setGoldThachDau(0);
        }
        if (this.p2.idMark != null) {
            this.p2.idMark.setGoldThachDau(0);
        }
        if (this.p1.getSession() != null) {
            Service.gI().sendMoney(this.p1);
        }
        if (this.p2.getSession() != null) {
            Service.gI().sendMoney(this.p2);
        }
        return true;
    }

    @Override
    public void finish() {

    }

    private static void saveStakeParties(Player p1, Player p2) {
        AutoSaveService saver = AutoSaveService.ACTIVE;
        if (saver == null) {
            return;
        }
        saver.requestNow(p1);
        saver.requestNow(p2);
    }

    @Override
    public synchronized void dispose() {
        if (this.stakeHeld) {
            this.stakeHeld = false;
            if (this.p1 != null && this.p1.inventory != null) {
                synchronized (this.p1.inventory) {
                    this.p1.inventory.addGold(this.goldThachDau);
                }
                if (this.p1.getSession() != null) {
                    Service.gI().sendMoney(this.p1);
                }
            }
            if (this.p2 != null && this.p2.inventory != null) {
                synchronized (this.p2.inventory) {
                    this.p2.inventory.addGold(this.goldThachDau);
                }
                if (this.p2.getSession() != null) {
                    Service.gI().sendMoney(this.p2);
                }
            }
            saveStakeParties(this.p1, this.p2);
        }
        super.dispose();
    }

    @Override
    public void update() {
    }

    @Override
    public synchronized void reward(Player plWin) {
        if (!this.stakeHeld || plWin == null || plWin.inventory == null) {
            return;
        }
        this.stakeHeld = false;
        synchronized (plWin.inventory) {
            plWin.inventory.addGold((long) this.goldThachDau + this.goldReward);
        }
        if (plWin.getSession() != null) {
            Service.gI().sendMoney(plWin);
        }
        saveStakeParties(p1, p2);
    }

    @Override
    public void sendResult(Player plLose, TYPE_LOSE_PVP typeLose) {
        Player winner = p1.equals(plLose) ? p2 : p1;
        Player loser = p1.equals(plLose) ? p1 : p2;
        if (typeLose == TYPE_LOSE_PVP.RUNS_AWAY) {
            Player plL = Client.gI().getPlayer(plLose.id);
            if (plL == null) {
                Service.gI().sendThongBao(winner, "Đối thủ rời game, bạn thắng được " + Util.numberToMoney(this.goldReward) + " vàng");
            } else {
                Service.gI().sendThongBao(winner, "Đối thủ sợ quá bỏ chạy, bạn thắng được " + Util.numberToMoney(this.goldReward) + " vàng");
            }
            Service.gI().sendThongBao(loser, "Bạn bị xử thua vì đã bỏ chạy");
        } else if (typeLose == TYPE_LOSE_PVP.DEAD) {
            Service.gI().sendThongBao(winner, "Đối thủ đã kiệt sức, bạn thắng được " + Util.numberToMoney(this.goldReward) + " vàng");
            Service.gI().sendThongBao(loser, "Bạn đã thua vì đã kiệt sức");
        }
        if (loser != null && loser.getSession() != null) {
            Service.gI().sendMoney(loser);
        }
        if (!p1.equals(plLose)) {
            AchievementService.gI().checkDoneTask(p1, ConstAchievement.TRAM_TRAN_TRAM_THANG);
        }
    }

}
