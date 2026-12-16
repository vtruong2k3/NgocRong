package matches.tournament;
import java.util.ArrayList;
import java.util.List;
import lombok.NonNull;
import map.Zone;
import matches.The23rdMartialArtCongress.DeathOrAliveArena;
import server.Maintenance;
import utils.Functions;
import utils.Logger;
import utils.Util;

public class DeathOrAliveArenaManager implements Runnable {

    private static DeathOrAliveArenaManager instance;
    private volatile long lastUpdate;
    private static final Object listLock = new Object();
    private static final List<DeathOrAliveArena> list = new ArrayList<>();

    public static DeathOrAliveArenaManager gI() {
        if (instance == null) {
            instance = new DeathOrAliveArenaManager();
        }
        return instance;
    }

    @Override
    public void run() {
        while (!Maintenance.isRunning) {
            try {
                long start = System.currentTimeMillis();
                update();
                Functions.sleep(Math.max(1000 - (System.currentTimeMillis() - start), 10));
            } catch (Exception ex) {
                Logger.logException(DeathOrAliveArenaManager.class, ex, "Lỗi vòng lặp Võ Đài Sinh Tử");
            }
        }
    }

    public void update() {
        if (Util.canDoWithTime(lastUpdate, 1000)) {
            lastUpdate = System.currentTimeMillis();
            List<DeathOrAliveArena> snapshot = getArenasSnapshot();
            for (int i = snapshot.size() - 1; i >= 0; i--) {
                DeathOrAliveArena vdst = snapshot.get(i);
                if (vdst != null) {
                    try {
                        vdst.update();
                    } catch (Exception e) {
                        Logger.logException(DeathOrAliveArenaManager.class, e, "Lỗi cập nhật Võ Đài Sinh Tử");
                    }
                }
            }
        }
    }

    public List<DeathOrAliveArena> getArenasSnapshot() {
        synchronized (listLock) {
            return new ArrayList<>(list);
        }
    }

    public void add(DeathOrAliveArena vdst) {
        if (vdst == null) {
            return;
        }
        synchronized (listLock) {
            if (!list.contains(vdst)) {
                list.add(vdst);
            }
        }
    }

    public void remove(DeathOrAliveArena vdst) {
        if (vdst == null) {
            return;
        }
        synchronized (listLock) {
            list.remove(vdst);
        }
    }

    public DeathOrAliveArena getVDST(@NonNull Zone zone) {
        synchronized (listLock) {
            for (DeathOrAliveArena vdst : list) {
                if (vdst != null && zone.equals(vdst.getZone())) {
                    return vdst;
                }
            }
            return null;
        }
    }
}
