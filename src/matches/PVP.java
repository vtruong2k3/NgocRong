package matches;
import consts.ConstPlayer;
import interfaces.IPVP;
import managers.PVPManager;
import player.Player;
import player.Service.PlayerService;

public abstract class PVP implements IPVP {

    public TYPE_PVP typePVP;

    public Player p1;
    public Player p2;

    public long lastTimeStart;
    public boolean started;
    private boolean finished;

    public PVP(TYPE_PVP type, Player p1, Player p2) {
        this.typePVP = type;
        this.p1 = p1;
        this.p2 = p2;
        this.lastTimeStart = System.currentTimeMillis();
    }

    protected boolean prepareMatch() {
        return true;
    }

    public synchronized boolean isFinished() {
        return this.finished;
    }

    public synchronized boolean begin() {
        if (this.started || this.finished || this.p1 == null || this.p2 == null || this.p1.equals(this.p2)) {
            return false;
        }
        if (this.p1.pvp != null || this.p2.pvp != null) {
            return false;
        }
        if (!this.prepareMatch()) {
            return false;
        }
        if (!PVPManager.gI().tryAddPVP(this)) {
            return false;
        }
        this.p1.pvp = this;
        this.p2.pvp = this;
        this.lastTimeStart = System.currentTimeMillis();
        this.start();
        return true;
    }

    @Override
    public void start() {
        this.started = true;
        this.changeToTypePK();
    }

    protected void changeToTypePK() {
        if (this.p1 != null && this.p2 != null) {
            PlayerService.gI().changeAndSendTypePK(this.p1, ConstPlayer.PK_PVP);
            PlayerService.gI().changeAndSendTypePK(this.p2, ConstPlayer.PK_PVP);
        }
    }

    private void changeToTypeNonPK() {
        if (this.p1 != null && this.p2 != null) {
            PlayerService.gI().changeAndSendTypePK(this.p1, ConstPlayer.NON_PK);
            PlayerService.gI().changeAndSendTypePK(this.p2, ConstPlayer.NON_PK);
        }
    }

    @Override
    public boolean isInPVP(Player pl) {
        return pl != null && ((this.p1 != null && this.p1.equals(pl)) || (this.p2 != null && this.p2.equals(pl)));
    }

    @Override
    public synchronized void lose(Player plLose, TYPE_LOSE_PVP typeLose) {
        if (!started || finished || plLose == null || !isInPVP(plLose)) {
            return;
        }
        this.finished = true;
        Player winner = plLose.equals(this.p1) ? this.p2 : this.p1;
        this.finish();
        if (winner != null) {
            this.reward(winner);
        }
        this.sendResult(plLose, typeLose);
        this.dispose();
    }

    @Override
    public synchronized void dispose() {
        this.finished = true;
        this.changeToTypeNonPK();
        if (this.p1 != null) {
            if (this.p1.pvp == this) {
                this.p1.pvp = null;
            }
            this.p1 = null;
        }
        if (this.p2 != null) {
            if (this.p2.pvp == this) {
                this.p2.pvp = null;
            }
            this.p2 = null;
        }
        PVPManager.gI().removePVP(this);
    }
}
