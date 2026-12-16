package boss.BossManager;

public class GasDestroyManager extends BossManager {

    private static GasDestroyManager instance;

    public static GasDestroyManager gI() {
        if (instance == null) {
            instance = new GasDestroyManager();
        }
        return instance;
    }

    @Override
    public void run() {
        runManagedBossLoop();
    }
}
