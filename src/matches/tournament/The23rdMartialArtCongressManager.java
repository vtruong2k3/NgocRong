package matches.tournament;
import java.util.ArrayList;

import matches.The23rdMartialArtCongress.The23rdMartialArtCongress;
import utils.Functions;
import utils.Util;
import java.util.List;
import lombok.NonNull;
import map.Zone;
import player.Player;
import server.Maintenance;
import utils.Logger;

public class The23rdMartialArtCongressManager implements Runnable {

    private static The23rdMartialArtCongressManager instance;
    private volatile long lastUpdate;
    private static final Object listLock = new Object();
    private static final List<The23rdMartialArtCongress> list = new ArrayList<>();

    public static The23rdMartialArtCongressManager gI() {
        if (instance == null) {
            instance = new The23rdMartialArtCongressManager();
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
            } catch (Exception e) {
                Logger.logException(The23rdMartialArtCongressManager.class, e, "Lỗi vòng lặp DHVT 23");
            }
        }
    }

    public void update() {
        if (Util.canDoWithTime(lastUpdate, 1000)) {
            lastUpdate = System.currentTimeMillis();
            List<The23rdMartialArtCongress> snapshot = getMatchesSnapshot();
            for (int i = snapshot.size() - 1; i >= 0; i--) {
                The23rdMartialArtCongress mc = snapshot.get(i);
                if (mc != null) {
                    try {
                        mc.update();
                    } catch (Exception e) {
                        Logger.logException(The23rdMartialArtCongressManager.class, e, "Lỗi cập nhật trận DHVT 23");
                    }
                }
            }
        }
    }

    public List<The23rdMartialArtCongress> getMatchesSnapshot() {
        synchronized (listLock) {
            return new ArrayList<>(list);
        }
    }

    public void add(The23rdMartialArtCongress mc) {
        if (mc == null) {
            return;
        }
        synchronized (listLock) {
            if (!list.contains(mc)) {
                list.add(mc);
            }
        }
    }

    public void remove(The23rdMartialArtCongress mc) {
        if (mc == null) {
            return;
        }
        synchronized (listLock) {
            list.remove(mc);
        }
    }

    public The23rdMartialArtCongress getMC(@NonNull Zone zone) {
        synchronized (listLock) {
            for (The23rdMartialArtCongress mc : list) {
                if (mc != null && zone.equals(mc.getZone())) {
                    return mc;
                }
            }
            return null;
        }
    }

    public boolean plCheck(Player player) {
        if (player == null) {
            return false;
        }
        synchronized (listLock) {
            for (The23rdMartialArtCongress mc : list) {
                if (mc != null && mc.getPlayer() != null && mc.getPlayer().id == player.id) {
                    return true;
                }
            }
            return false;
        }
    }
}
