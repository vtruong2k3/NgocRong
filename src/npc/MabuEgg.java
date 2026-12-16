package npc;
import map.Service.ChangeMapService;
import services.PetService;
import player.Player;
import utils.Util;
import network.Message;
import services.Service;
import utils.Logger;

public class MabuEgg {

//    private static final long DEFAULT_TIME_DONE = 7776000000L;
    private static final long DEFAULT_TIME_DONE = 864000000L;

    private Player player;
    public long lastTimeCreate;
    public long timeDone;

    private final short id = 50;

    public MabuEgg(Player player, long lastTimeCreate, long timeDone) {
        this.player = player;
        this.lastTimeCreate = lastTimeCreate;
        this.timeDone = timeDone;
    }

    public static void createMabuEgg(Player player) {
        player.mabuEgg = new MabuEgg(player, System.currentTimeMillis(), DEFAULT_TIME_DONE);
    }

    public void sendMabuEgg() {
        Message msg;
        try {

            msg = new Message(-122);
            msg.writer().writeShort(this.id);
            msg.writer().writeByte(1);
            msg.writer().writeShort(4664);
            msg.writer().writeByte(0);
            msg.writer().writeInt(this.getSecondDone());
            this.player.sendMessage(msg);
            msg.cleanup();
        } catch (Exception e) {
            Logger.logException(MabuEgg.class, e);
        }
    }

    public int getSecondDone() {
        int seconds = (int) ((lastTimeCreate + timeDone - System.currentTimeMillis()) / 1000);
        return seconds > 0 ? seconds : 0;
    }

    public void openEgg(int gender) {
        openEgg(gender, 4000L);
    }

    /** Hatches the Mabu egg into a Mabu pet even when the player has no pet yet. */
    public void openEgg(int gender, long animationDelayMs) {
        Player owner = this.player;
        if (owner == null) {
            return;
        }
        destroyEgg();
        if (animationDelayMs > 0) {
            try {
                Thread.sleep(animationDelayMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        PetService.gI().createOrReplacePet(owner, (byte) 1, gender);
        if (owner.zone != null) {
            ChangeMapService.gI().changeMapInYard(owner, owner.gender * 7, -1, Util.nextInt(300, 500));
        }
    }

    public void destroyEgg() {
        if (this.player == null) {
            return;
        }
        try {
            Message msg = new Message(-117);
            msg.writer().writeByte(101);
            player.sendMessage(msg);
            msg.cleanup();
        } catch (Exception e) {
        }
        this.player.mabuEgg = null;
    }

    public void subTimeDone(int d, int h, int m, int s) {
        this.timeDone -= ((d * 24 * 60 * 60 * 1000) + (h * 60 * 60 * 1000) + (m * 60 * 1000) + (s * 1000));
        this.sendMabuEgg();
    }

    public void dispose() {
        this.player = null;
    }
}
