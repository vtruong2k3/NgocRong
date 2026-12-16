package services.func;
import data.BlackGokuManager;
import database.PlayerDAO;
import player.Player;
import network.Message;
import server.Client;
import server.Maintenance;
import services.Service;
import utils.Functions;
import utils.Logger;
import utils.TimeUtil;
import utils.Util;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.function.BiFunction;
import server.ServerManager;

public class TransactionService implements Runnable {

    private static final int TIME_DELAY_TRADE = 10000;

    static final Map<Player, Trade> PLAYER_TRADE = new ConcurrentHashMap<>();

    private static final byte SEND_INVITE_TRADE = 0;
    private static final byte ACCEPT_TRADE = 1;
    private static final byte ADD_ITEM_TRADE = 2;
    private static final byte CANCEL_TRADE = 3;
    private static final byte LOCK_TRADE = 5;
    private static final byte ACCEPT = 7;

    private static TransactionService i;

    private TransactionService() {
    }

    public static TransactionService gI() {
        if (i == null) {
            i = new TransactionService();
            Executors.newSingleThreadExecutor().submit(i);
        }
        return i;
    }

    public void controller(Player pl, Message msg) {
        try {
            byte action = msg.reader().readByte();
            int playerId = -1;
            Player plMap = null;
            Trade trade = PLAYER_TRADE.get(pl);
            if (pl.baovetaikhoan) {
                Service.gI().sendThongBao(pl, "Chức năng bảo vệ đã được bật. Bạn vui lòng kiểm tra lại");
                return;
            }
            if (Maintenance.isRunning && action != CANCEL_TRADE) {
                if (trade != null) {
                    trade.cancelTrade();
                }
                Service.gI().sendThongBao(pl, "Server đang bảo trì, giao dịch tạm khóa");
                return;
            }
            if (action == SEND_INVITE_TRADE) {
                pl.idMark.setTransactionWP(false);
                pl.idMark.setTransactionWVP(false);
            }
            switch (action) {
                case SEND_INVITE_TRADE:
                case ACCEPT_TRADE:
                    if (!pl.getSession().actived) {
                        Service.gI().sendThongBao(pl,
                                "Truy Cập: " + ServerManager.DOMAIN + "\n Để Mở Thành Viên");
                        return;
                    }
                    playerId = msg.reader().readInt();
                    plMap = pl.zone != null ? pl.zone.getPlayerInMap(playerId) : null;
                    if (plMap != null && plMap != pl && plMap.isPl() && !pl.isDie() && !plMap.isDie()
                            && pl.zone != null && pl.zone.equals(plMap.zone)) {
                        if (plMap.tradeWVP) {
                            return;
                        }
                        trade = PLAYER_TRADE.get(pl);
                        if (trade == null) {
                            trade = PLAYER_TRADE.get(plMap);
                        }
                        if (trade == null) {
                            if (Maintenance.isRunning && action != CANCEL_TRADE) {
                if (trade != null) {
                    trade.cancelTrade();
                }
                Service.gI().sendThongBao(pl, "Server đang bảo trì, giao dịch tạm khóa");
                return;
            }
            if (action == SEND_INVITE_TRADE) {
                                if (Util.canDoWithTime(pl.idMark.getLastTimeTrade(), TIME_DELAY_TRADE)
                                        && Util.canDoWithTime(plMap.idMark.getLastTimeTrade(), TIME_DELAY_TRADE)) {
                                    boolean checkLogout1 = false;
                                    boolean checkLogout2 = false;
                                    try (Connection con = BlackGokuManager.getConnection()) {
                                        checkLogout1 = PlayerDAO.checkLogout(con, pl);
                                        checkLogout2 = PlayerDAO.checkLogout(con, plMap);
                                    } catch (Exception e) {
                                    }
                                    if (checkLogout1) {
                                        Client.gI().kickSession(pl.getSession());
                                        break;
                                    }
                                    if (checkLogout2) {
                                        Client.gI().kickSession(plMap.getSession());
                                        break;
                                    }
                                    pl.idMark.setLastTimeTrade(System.currentTimeMillis());
                                    pl.idMark.setPlayerTradeId((int) plMap.id);
                                    sendInviteTrade(pl, plMap);
                                } else {
                                    Service.gI().sendThongBao(pl, "Thử lại sau "
                                            + TimeUtil.getTimeLeft(Math.max(pl.idMark.getLastTimeTrade(), plMap.idMark.getLastTimeTrade()), TIME_DELAY_TRADE / 1000));
                                }
                            } else {
                                if (plMap.idMark.getPlayerTradeId() == pl.id) {
                                    Trade startedTrade = null;
                                    boolean busy = false;
                                    synchronized (PLAYER_TRADE) {
                                        trade = PLAYER_TRADE.get(pl);
                                        if (trade == null) {
                                            trade = PLAYER_TRADE.get(plMap);
                                        }
                                        if (trade == null && plMap.idMark.getPlayerTradeId() == pl.id) {
                                            startedTrade = new Trade(pl, plMap);
                                            PLAYER_TRADE.put(pl, startedTrade);
                                            PLAYER_TRADE.put(plMap, startedTrade);
                                        } else if (trade != null) {
                                            busy = true;
                                        }
                                    }
                                    if (startedTrade != null) {
                                        startedTrade.openTabTrade();
                                    } else if (busy) {
                                        Service.gI().sendThongBao(pl, "Không thể thực hiện");
                                    }
                                }
                            }

                        } else {
                            Service.gI().sendThongBao(pl, "Không thể thực hiện");
                        }
                    }
                    break;
                case ADD_ITEM_TRADE:
                    if (trade != null) {
                        byte index = msg.reader().readByte();
                        int quantity = msg.reader().readInt();
                        if (quantity < 0) {
                            Service.gI().sendThongBao(pl, "Không thể thực hiện");
                            trade.cancelTrade();
                            break;
                        }
                        if (index != -1 && quantity > Trade.QUANLITY_MAX) {
                            Service.gI().sendThongBao(pl, "Đã quá giới hạn giao dịch...");
                            trade.cancelTrade();
                            break;
                        }
                        trade.addItemTrade(pl, index, quantity);
                    }
                    break;
                case CANCEL_TRADE:
                    if (trade != null) {
                        trade.cancelTrade();
                    }
                    break;
                case LOCK_TRADE:
                    if (Maintenance.isRunning) {
                        if (trade != null) trade.cancelTrade();
                        break;
                    }
                    if (trade != null) {
                        trade.lockTran(pl);
                    }
                    break;
                case ACCEPT:
                    if (Maintenance.isRunning) {
                        if (trade != null) trade.cancelTrade();
                        break;
                    }
                    if (trade != null) {
                        trade.acceptTrade(pl);
                        if (trade.accept == 1) {
                            Service.gI().sendThongBao(pl, "Xin chờ đối phương đồng ý");
                        }
                    }
                    break;
            }
        } catch (Exception e) {
            Logger.logException(this.getClass(), e);
        }
    }

    /**
     * Mời giao dịch
     */
    private void sendInviteTrade(Player plInvite, Player plReceive) {
        Message msg = null;
        try {
            msg = new Message(-86);
            msg.writer().writeByte(0);
            msg.writer().writeInt((int) plInvite.id);
            plReceive.sendMessage(msg);
        } catch (Exception e) {
        } finally {
            if (msg != null) {
                msg.cleanup();
                msg = null;
            }
        }
    }

    public static Trade tryStartTrade(Player pl1, Player pl2, BiFunction<Player, Player, Trade> factory) {
        if (pl1 == null || pl2 == null || pl1 == pl2 || factory == null) {
            return null;
        }
        synchronized (PLAYER_TRADE) {
            if (PLAYER_TRADE.get(pl1) != null || PLAYER_TRADE.get(pl2) != null) {
                return null;
            }
            Trade created = factory.apply(pl1, pl2);
            if (created != null) {
                PLAYER_TRADE.put(pl1, created);
                PLAYER_TRADE.put(pl2, created);
            }
            return created;
        }
    }

    /**
     * Hủy giao dịch
     *
     * @param player
     */
    public void cancelTrade(Player player) {
        if (player == null) {
            return;
        }
        Trade trade = PLAYER_TRADE.get(player);
        if (trade != null) {
            trade.cancelTrade();
        }
    }

    /** Cancels all active player trades safely during server maintenance shutdown. */
    public void cancelAllTrades() {
        Set<Trade> uniqueTrades = Collections.newSetFromMap(new IdentityHashMap<>());
        uniqueTrades.addAll(PLAYER_TRADE.values());
        for (Trade trade : uniqueTrades) {
            if (trade != null) {
                trade.cancelTrade();
            }
        }
    }

    public boolean check(Player player) {
        return player != null && PLAYER_TRADE.get(player) != null;
    }

    /** Runs one deduplicated update pass across active trades (once per Trade, not once per participant entry). */
    public int tickActiveTradesOnce() {
        Set<Trade> uniqueTrades = Collections.newSetFromMap(new IdentityHashMap<>());
        uniqueTrades.addAll(PLAYER_TRADE.values());
        int updated = 0;
        for (Trade trade : uniqueTrades) {
            if (trade == null) {
                continue;
            }
            try {
                trade.update();
                updated++;
            } catch (Exception e) {
                Logger.logException(TransactionService.class, e, "Lỗi cập nhật giao dịch");
            }
        }
        return updated;
    }

    @Override
    public void run() {
        while (!Maintenance.isRunning) {
            try {
                long st = System.currentTimeMillis();
                tickActiveTradesOnce();
                Functions.sleep(Math.max(300 - (System.currentTimeMillis() - st), 10));
            } catch (Exception e) {
                Logger.logException(TransactionService.class, e, "Lỗi vòng lặp TransactionService");
            }
        }
    }
}
