package matches;
import java.util.concurrent.ScheduledFuture;
import matches.PVP;
import matches.TYPE_LOSE_PVP;
import matches.TYPE_PVP;
import player.Enemy;
import player.Player;
import server.TaskScheduler;
import services.Service;
import map.Service.ChangeMapService;
import utils.Util;

public class TraThu extends PVP {

    private ScheduledFuture<?> pendingStartTask;

    public TraThu(Player p1, Player p2) {
        super(TYPE_PVP.TRA_THU, p1, p2);
        this.begin();
    }

    @Override
    public void start() {
        if (p1 == null || p2 == null || p2.zone == null) {
            return;
        }
        if (p1.zone == null || !p1.zone.equals(p2.zone)) {
            p1.changeMapVIP = true;
            ChangeMapService.gI().changeMap(p1,
                    p2.zone,
                    p2.location.x + Util.nextInt(-5, 5), p2.location.y);
        }
        Service.gI().sendThongBao(p2, "Có người đang đến tìm bạn để trả thù");
        Service.gI().chat(p1, "Mày tới số rồi con ạ!");
        synchronized (this) {
            cancelPendingStart();
            pendingStartTask = TaskScheduler.DEFAULT.scheduleOnce(() -> {
                synchronized (TraThu.this) {
                    pendingStartTask = null;
                    if (!isFinished() && p1 != null && p2 != null && !p1.beforeDispose && !p2.beforeDispose) {
                        super.start();
                    }
                }
            }, 3000L);
        }
    }

    private synchronized void cancelPendingStart() {
        if (pendingStartTask != null) {
            pendingStartTask.cancel(false);
            pendingStartTask = null;
        }
    }

    @Override
    public void finish() {
        cancelPendingStart();
    }

    @Override
    public synchronized void dispose() {
        cancelPendingStart();
        super.dispose();
    }

    @Override
    public void update() {

    }

    @Override
    public void reward(Player plWin) {

    }

    @Override
    public void sendResult(Player plLose, TYPE_LOSE_PVP typeLose) {
        if (typeLose == TYPE_LOSE_PVP.RUNS_AWAY) {
            Service.gI().sendThongBao(p1.equals(plLose) ? p1 : p2, "Bạn bị xử thua vì đã bỏ chạy");
        }
        if (typeLose == TYPE_LOSE_PVP.DEAD) {
            if (p2.equals(plLose)) {
                for (Enemy pl : p1.enemies) {
                    if (pl.id == p2.id) {
                        p1.enemies.remove(pl);
                        break;
                    }
                }
            }
        }
    }

}
