package managers;
import matches.PVP;
import player.Player;
import server.ServerManager;
import utils.Functions;
import utils.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class PVPManager implements Runnable {

    private static PVPManager i;

    public static PVPManager gI() {
        if (i == null) {
            i = new PVPManager();
        }
        return i;
    }

    private final Object pvpLock = new Object();
    private final ArrayList<PVP> pvps;

    public PVPManager() {
        this(true);
    }

    private PVPManager(boolean startLoop) {
        this.pvps = new ArrayList<>();
        if (startLoop) {
            Executors.newSingleThreadExecutor().submit(this, "Update pvp");
        }
    }

    public static PVPManager createIsolatedForTest() {
        return new PVPManager(false);
    }

    public void removePVP(PVP pvp) {
        if (pvp == null) {
            return;
        }
        synchronized (this.pvpLock) {
            this.pvps.remove(pvp);
        }
    }

    public void addPVP(PVP pvp) {
        tryAddPVP(pvp);
    }

    public boolean tryAddPVP(PVP pvp) {
        if (pvp == null || pvp.p1 == null || pvp.p2 == null || pvp.p1.equals(pvp.p2)) {
            return false;
        }
        synchronized (this.pvpLock) {
            for (PVP existing : this.pvps) {
                if (existing == null || existing.isFinished()) {
                    continue;
                }
                if (existing.isInPVP(pvp.p1) || existing.isInPVP(pvp.p2)) {
                    return false;
                }
            }
            this.pvps.add(pvp);
            return true;
        }
    }

    public PVP getPVP(Player player) {
        if (player == null) {
            return null;
        }
        synchronized (this.pvpLock) {
            for (PVP pvp : this.pvps) {
                if (pvp != null && !pvp.isFinished() && pvp.isInPVP(player)) {
                    return pvp;
                }
            }
            return null;
        }
    }

    public List<PVP> getPvpsSnapshot() {
        synchronized (this.pvpLock) {
            return new ArrayList<>(this.pvps);
        }
    }

    public int getActiveCount() {
        synchronized (this.pvpLock) {
            return this.pvps.size();
        }
    }

    public void tickOnce() {
        List<PVP> snapshot = getPvpsSnapshot();
        for (PVP pvp : snapshot) {
            if (pvp == null) {
                continue;
            }
            try {
                pvp.update();
            } catch (Exception e) {
                Logger.logException(PVPManager.class, e, "Lỗi cập nhật trận PVP");
            }
            if (pvp.isFinished()) {
                removePVP(pvp);
            }
        }
    }

    @Override
    public void run() {
        this.update();
    }

    private void update() {
        while (ServerManager.isRunning) {
            try {
                long st = System.currentTimeMillis();
                tickOnce();
                Functions.sleep(Math.max(1000 - (System.currentTimeMillis() - st), 10));
            } catch (Exception e) {
                Logger.logException(PVPManager.class, e, "Lỗi vòng lặp PVPManager");
            }
        }
    }

}
