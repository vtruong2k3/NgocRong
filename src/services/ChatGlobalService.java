package services;
import player.Player;
import network.Message;
import utils.Logger;
import utils.TimeUtil;
import utils.Util;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.Executors;
import server.Maintenance;

public class ChatGlobalService implements Runnable {

    private static final int COUNT_CHAT = 100;
    private static final int COUNT_WAIT = 100;
    private static ChatGlobalService i;

    private final Object queueLock = new Object();
    private final List<ChatGlobal> listChatting;
    private final List<ChatGlobal> waitingChat;
    private final boolean dispatchNetwork;

    private ChatGlobalService() {
        this(true, true);
    }

    private ChatGlobalService(boolean startLoop, boolean dispatchNetwork) {
        this.listChatting = new ArrayList<>();
        this.waitingChat = new LinkedList<>();
        this.dispatchNetwork = dispatchNetwork;
        if (startLoop) {
            this.start();
        }
    }

    public static ChatGlobalService createIsolatedForTest() {
        return new ChatGlobalService(false, false);
    }

    private void start() {
        Executors.newSingleThreadExecutor().submit(this, "**Chat global");
    }

    public static ChatGlobalService gI() {
        if (i == null) {
            i = new ChatGlobalService();
        }
        return i;
    }

    public static int getMaxWaitCapacity() {
        return COUNT_WAIT;
    }

    public int getWaitingCount() {
        synchronized (this.queueLock) {
            return this.waitingChat.size();
        }
    }

    public int getChattingCount() {
        synchronized (this.queueLock) {
            return this.listChatting.size();
        }
    }

    private boolean enqueueWaitingChat(Player player, String text) {
        if (player == null || text == null) {
            return false;
        }
        String bounded = text.length() > 100 ? text.substring(0, 100) : text;
        ChatGlobal chat = new ChatGlobal(player, bounded);
        synchronized (this.queueLock) {
            if (this.waitingChat.size() >= COUNT_WAIT) {
                chat.dispose();
                return false;
            }
            this.waitingChat.add(chat);
            return true;
        }
    }

    public boolean ThongBaoRoiDo(Player player, String text) {
        return enqueueWaitingChat(player, text);
    }

    public boolean ThongBaoDapDo(Player player, String text) {
        return enqueueWaitingChat(player, text);
    }

    public boolean chatVip(Player player, String text) {
        return enqueueWaitingChat(player, text);
    }

    public void chat(Player player, String text) {
        if (player == null || text == null) {
            return;
        }
        synchronized (this.queueLock) {
            if (this.waitingChat.size() >= COUNT_WAIT) {
                Service.gI().sendThongBao(player, "Kênh thế giới hiện đang quá tải, không thể chat lúc này");
                return;
            }
            for (ChatGlobal existing : this.listChatting) {
                if (text.equals(existing.text)) {
                    return;
                }
            }
        }
        if (player.inventory.gem >= 5) {
            if (player.isAdmin() || Util.canDoWithTime(player.idMark.getLastTimeChatGlobal(), 30000)) {
                if (player.isAdmin() || player.nPoint.power > 1500000) {
                    if (!enqueueWaitingChat(player, text)) {
                        Service.gI().sendThongBao(player, "Kênh thế giới hiện đang quá tải, không thể chat lúc này");
                        return;
                    }
                    player.inventory.subGem(1);
                    Service.gI().sendMoney(player);
                    player.idMark.setLastTimeChatGlobal(System.currentTimeMillis());
                } else {
                    Service.gI().sendThongBao(player, "Sức mạnh phải ít nhất 1tr5 sức mạnh mới có thể chat thế giới");
                }
            } else {
                Service.gI().sendThongBao(player, "Không thể chat thế giới lúc này, vui lòng đợi "
                        + TimeUtil.getTimeLeft(player.idMark.getLastTimeChatGlobal(), 5));
            }
        } else {
            Service.gI().sendThongBao(player, "Không đủ ngọc chat thế giới");
        }
    }

    public int tickOnce() {
        ChatGlobal toSend = null;
        synchronized (this.queueLock) {
            while (!this.listChatting.isEmpty()) {
                ChatGlobal head = this.listChatting.get(0);
                if (Util.canDoWithTime(head.timeSendToPlayer, 1000)) {
                    this.listChatting.remove(0).dispose();
                } else {
                    break;
                }
            }

            if (!this.waitingChat.isEmpty() && this.listChatting.size() < COUNT_CHAT) {
                toSend = this.waitingChat.remove(0);
                toSend.timeSendToPlayer = System.currentTimeMillis();
                this.listChatting.add(toSend);
            }
        }
        if (toSend != null) {
            if (this.dispatchNetwork) {
                chatGlobal(toSend);
            }
            return 1;
        }
        return 0;
    }

    @Override
    public void run() {
        while (!Maintenance.isRunning) {
            try {
                tickOnce();
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (Exception e) {
                Logger.logException(ChatGlobalService.class, e);
            }
        }
    }

    private void chatGlobal(ChatGlobal chat) {
        Message msg;
        try {
            msg = new Message(92);
            msg.writer().writeUTF(chat.playerName);
            msg.writer().writeUTF("|5|" + chat.text);
            msg.writer().writeInt((int) chat.playerId);
            msg.writer().writeShort(chat.head);
            msg.writer().writeShort(-1);
            msg.writer().writeShort(chat.body);
            msg.writer().writeShort(chat.bag); //bag
            msg.writer().writeShort(chat.leg);
            msg.writer().writeByte(0);
            Service.gI().sendMessAllPlayer(msg);
            msg.cleanup();
        } catch (Exception e) {
        }
    }

    private class ChatGlobal {

        public String playerName;
        public int playerId;
        public short head;
        public short body;
        public short leg;
        public short bag;
        public String text;
        public long timeSendToPlayer;

        public ChatGlobal(Player player, String text) {
            if (!player.isAdmin()) {
                this.playerName = player.name;
            } else if (player.name.equals("Ngọc Rồng Black Goku")) {
                this.playerName = player.name + " - Founder";
            } else {
                this.playerName = player.name + " - Quản Trị Viên";
            }
            this.playerId = (int) player.id;
            this.head = player.getHead();
            this.body = player.getBody();
            this.leg = player.getLeg();
            this.bag = player.getFlagBag();
            this.text = text;
        }

        private void dispose() {
            this.playerName = null;
            this.text = null;
        }
    }
}
