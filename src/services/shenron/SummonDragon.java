package services.shenron;

/*
 * @Author Coder: Nguyễn Tấn Tài
 * @Description: Ngọc Rồng Kiwi - Máy Chủ Chuẩn Teamobi 2025
 * @Group Zalo: https://zalo.me/g/toiyeuvietnam2025
 */
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.ArrayList;
import item.Item;
import consts.ConstNpc;
import consts.ConstPlayer;
import item.Item.ItemOption;
import map.Zone;
import map.Service.NpcService;
import player.Inventory;
import player.Pet;
import player.Player;
import services.Service;
import utils.Util;
import network.Message;
import services.ItemService;
import player.Service.PlayerService;
import player.Service.InventoryService;
import utils.Logger;
import java.util.List;
import server.Maintenance;

public class SummonDragon {

    public static final byte WISHED = 0;
    public static final byte TIME_UP = 1;

    public static final byte DRAGON_SHENRON = 0;
    public static final byte DRAGON_PORUNGA = 1;

    public static final short NGOC_RONG_1_SAO = 14;
    public static final short NGOC_RONG_2_SAO = 15;
    public static final short NGOC_RONG_3_SAO = 16;
    public static final short NGOC_RONG_4_SAO = 17;
    public static final short NGOC_RONG_5_SAO = 18;
    public static final short NGOC_RONG_6_SAO = 19;
    public static final short NGOC_RONG_7_SAO = 20;

    public static final String SUMMON_SHENRON_TUTORIAL
            = "Có 3 cách gọi rồng thần. Gọi từ ngọc 1 sao, gọi từ ngọc 2 sao, hoặc gọi từ ngọc 3 sao\n"
            + "Các ngọc 4 sao đến 7 sao không thể gọi rồng thần được\n"
            + "Để gọi rồng 1 sao cần ngọc từ 1 sao đến 7 sao\n"
            + "Để gọi rồng 2 sao cần ngọc từ 2 sao đến 7 sao\n"
            + "Để gọi rồng 3 sao cần ngọc từ 3 sao đến 7sao\n"
            + "Điều ước rồng 3 sao: Capsule 3 sao, hoặc 2 triệu sức mạnh, hoặc 200k vàng\n"
            + "Điều ước rồng 2 sao: Capsule 2 sao, hoặc 20 triệu sức mạnh, hoặc 2 triệu vàng\n"
            + "Điều ước rồng 1 sao: Capsule 1 sao, hoặc 200 triệu sức mạnh, hoặc +10 tỷ vàng, hoặc đẹp trai, hoặc....\n"
            + "Ngọc rồng sẽ mất ngay khi gọi rồng dù bạn có ước hay không\n"
            + "Quá 5 phút nếu không ước rồng thần sẽ bay mất";
    public static final String SHENRON_SAY
            = "Ta sẽ ban cho người 1 điều ước, ngươi có 5 phút, hãy suy nghĩ thật kỹ trước khi quyết định";

    public static final String[] SHENRON_1_STAR_WISHES_1
            = new String[]{"Giàu có\n+10 Tỏi\nVàng", "Găng tay\nđang mang\nlên 1 cấp", "Chí mạng\nGốc +2%",
                "Thay\nChiêu 2-3\nĐệ tử", "Điều ước\nkhác"};
    public static final String[] SHENRON_1_STAR_WISHES_2
            = new String[]{"Đẹp trai\nnhất\nVũ trụ", "Giàu có\n+10K\nNgọc", "+200 Tr\nSức mạnh\nvà tiềm\nnăng",
                "Găng tay đệ\nđang mang\nlên 1 cấp",
                "Điều ước\nkhác"};
    public static final String[] SHENRON_1_STAR_WISHES_3
            = new String[]{"Quần\nđang mang\nlên 1 cấp", "Quần đệ\nđang mang\nlên 1 cấp",
                "Điều ước\nkhác"};
    public static final String[] SHENRON_2_STARS_BlackGokuHES
            = new String[]{"Giàu có\n+2K\nNgọc", "+20 Tr\nSức mạnh\nvà tiềm năng", "Giàu có\n+200 Tr\nVàng"};
    public static final String[] SHENRON_3_STARS_BlackGokuHES
            = new String[]{"Giàu có\n+200\nNgọc", "+2 Tr\nSức mạnh\nvà tiềm năng", "Giàu có\n+20 Tr\nVàng"};
    //--------------------------------------------------------------------------
    public static final long SELECTION_TTL_MS = 600_000L;

    private record DragonStarSelection(byte star, long updatedAtMs) {
    }

    private static SummonDragon instance;
    private final ConcurrentHashMap<Long, DragonStarSelection> pl_dragonStar;
    private long lastTimeShenronAppeared;
    private long lastTimeShenronWait;
    private final int timeResummonShenron = 600000;
    private boolean isShenronAppear;
    private final int timeShenronWait = 300000;

    private final Thread update;
    private boolean active;

    public boolean isPlayerDisconnect;
    public Player playerSummonShenron;
    private int playerSummonShenronId;
    private Zone mapShenronAppear;
    private byte shenronStar;
    private int menuShenron;
    private byte select;

    private SummonDragon() {
        this(true);
    }

    private SummonDragon(boolean startWatcher) {
        this.pl_dragonStar = new ConcurrentHashMap<>();
        if (startWatcher) {
            this.update = new Thread(() -> {
                while (active && !Maintenance.isRunning) {
                    try {
                        if (isShenronAppear) {
                            if (isPlayerDisconnect) {
                                List<Player> players = mapShenronAppear.getPlayers();
                                for (Player plMap : players) {
                                    if (plMap.isPl() && plMap.id == playerSummonShenronId) {
                                        playerSummonShenron = plMap;
                                        reSummonShenron();
                                        isPlayerDisconnect = false;
                                        break;
                                    }
                                }

                            }
                            if (Util.canDoWithTime(lastTimeShenronWait, timeShenronWait)) {
                                shenronLeave(playerSummonShenron, TIME_UP);
                            }
                        }
                        Thread.sleep(1000);
                    } catch (Exception e) {
                        Logger.logException(SummonDragon.class, e);
                    }
                }
            }, "SummonDragon-Watcher");
            this.update.setDaemon(true);
            this.active();
        } else {
            this.update = null;
        }
    }

    /** Creates an isolated instance without background thread for deterministic unit tests. */
    public static SummonDragon createForTest() {
        return new SummonDragon(false);
    }

    /** Seeds an active Shenron wish session for unit testing menu paging and wish fulfillment. */
    public synchronized void prepareActiveWishForTest(Player player, byte star, int menu) {
        this.playerSummonShenron = player;
        this.playerSummonShenronId = player != null ? (int) player.id : -1;
        this.shenronStar = star;
        this.menuShenron = menu;
        this.select = -1;
        this.isShenronAppear = true;
        this.mapShenronAppear = player != null ? player.zone : null;
        if (player != null) {
            putDragonStar(player.id, star);
        }
    }

    private void putDragonStar(long playerId, byte star) {
        pruneExpiredSelections(System.currentTimeMillis());
        this.pl_dragonStar.put(playerId, new DragonStarSelection(star, System.currentTimeMillis()));
    }

    private Byte getDragonStar(long playerId) {
        DragonStarSelection sel = this.pl_dragonStar.get(playerId);
        if (sel == null) {
            return null;
        }
        if (System.currentTimeMillis() - sel.updatedAtMs() >= SELECTION_TTL_MS && !this.isShenronAppear) {
            this.pl_dragonStar.remove(playerId, sel);
            return null;
        }
        return sel.star();
    }

    public void clearPlayerSelection(long playerId) {
        if (playerId >= 0) {
            this.pl_dragonStar.remove(playerId);
        }
    }

    public static void clearSelectionOnDisconnect(long playerId) {
        SummonDragon current = instance;
        if (current != null) {
            current.clearPlayerSelection(playerId);
        }
    }

    public int getTrackedSelectionsCount() {
        return this.pl_dragonStar.size();
    }

    public Byte getPlayerSelectionForTest(long playerId) {
        return getDragonStar(playerId);
    }

    private void pruneExpiredSelections(long nowMs) {
        if (this.isShenronAppear) {
            return;
        }
        for (Map.Entry<Long, DragonStarSelection> entry : this.pl_dragonStar.entrySet()) {
            DragonStarSelection sel = entry.getValue();
            if (sel != null && nowMs - sel.updatedAtMs() >= SELECTION_TTL_MS) {
                this.pl_dragonStar.remove(entry.getKey(), sel);
            }
        }
    }

    public boolean isShenronAppear() {
        return isShenronAppear;
    }

    public int getMenuShenron() {
        return menuShenron;
    }

    private void active() {
        if (!active) {
            active = true;
            this.update.start();
        }
    }

    public static SummonDragon gI() {
        if (instance == null) {
            instance = new SummonDragon();
        }
        return instance;
    }

    public void openMenuSummonShenron(Player pl, byte dragonBallStar) {
        if (pl == null) {
            return;
        }
        putDragonStar(pl.id, dragonBallStar);
        NpcService.gI().createMenuConMeo(pl, ConstNpc.SUMMON_SHENRON, -1, "Bạn muốn gọi rồng thần ?",
                "Hướng\ndẫn thêm\n(mới)", "Gọi\nRồng Thần\n" + dragonBallStar + " Sao");
    }

    public void summonShenron(Player pl) {
        if (pl == null || pl.zone == null) {
            return;
        }
        if (pl.zone.map.mapId == 0 || pl.zone.map.mapId == 7 || pl.zone.map.mapId == 14) {
            Byte selectedStar = getDragonStar(pl.id);
            if (selectedStar == null) {
                Service.gI().sendThongBao(pl, "Không tìm thấy thông tin ngọc rồng đã chọn");
                return;
            }
            if (checkShenronBall(pl)) {
                if (isShenronAppear) {
                    Service.gI().sendThongBao(pl, "Không thể thực hiện");
                    return;
                }

                if (Util.canDoWithTime(lastTimeShenronAppeared, timeResummonShenron)) {
                    //gọi rồng
                    playerSummonShenron = pl;
                    playerSummonShenronId = (int) pl.id;
                    mapShenronAppear = pl.zone;
                    byte dragonStar = selectedStar;
                    int begin = NGOC_RONG_1_SAO;
                    switch (dragonStar) {
                        case 2:
                            begin = NGOC_RONG_2_SAO;
                            break;
                        case 3:
                            begin = NGOC_RONG_3_SAO;
                            break;
                    }
                    for (int i = begin; i <= NGOC_RONG_7_SAO; i++) {
                        try {
                            InventoryService.gI().subQuantityItemsBag(pl, InventoryService.gI().findItemBag(pl, i), 1);
                        } catch (Exception ex) {
                        }
                    }
                    InventoryService.gI().sendItemBags(pl);
                    sendNotifyShenronAppear();
                    activeShenron(pl, true, SummonDragon.DRAGON_SHENRON);
                    sendBlackGokuhesShenron(pl);
                } else {
                    int timeLeft = (int) ((timeResummonShenron - (System.currentTimeMillis() - lastTimeShenronAppeared)) / 1000);
                    Service.gI().sendThongBao(pl, "Vui lòng đợi " + (timeLeft < 7200 ? timeLeft + " giây" : timeLeft / 60 + " phút") + " nữa");
                }
            }
        } else {
            Service.gI().sendThongBao(pl, "Chỉ được gọi rồng thần ở ngôi làng trước nhà");
        }
    }

    private void reSummonShenron() {
        activeShenron(playerSummonShenron, true, SummonDragon.DRAGON_SHENRON);
        sendBlackGokuhesShenron(playerSummonShenron);
    }

    private void sendBlackGokuhesShenron(Player pl) {
        Byte selectedStar = pl != null ? getDragonStar(pl.id) : null;
        byte dragonStar = selectedStar != null ? selectedStar : this.shenronStar;
        this.shenronStar = dragonStar;
        switch (dragonStar) {
            case 1:
                NpcService.gI().createMenuRongThieng(pl, ConstNpc.SHENRON_1_1, SHENRON_SAY, SHENRON_1_STAR_WISHES_1);
                break;
            case 2:
                NpcService.gI().createMenuRongThieng(pl, ConstNpc.SHENRON_2, SHENRON_SAY, SHENRON_2_STARS_BlackGokuHES);
                break;
            case 3:
                NpcService.gI().createMenuRongThieng(pl, ConstNpc.SHENRON_3, SHENRON_SAY, SHENRON_3_STARS_BlackGokuHES);
                break;
        }
    }

    private void activeShenron(Player pl, boolean appear, byte type) {
        Message msg;
        try {
            msg = new Message(-83);
            msg.writer().writeByte(appear ? 0 : (byte) 1);
            if (appear) {
                msg.writer().writeShort(pl.zone.map.mapId);
                msg.writer().writeShort(pl.zone.map.bgId);
                msg.writer().writeByte(pl.zone.zoneId);
                msg.writer().writeInt((int) pl.id);
                msg.writer().writeUTF("NgocRongBlackGoku");
                msg.writer().writeShort(pl.location.x);
                msg.writer().writeShort(pl.location.y);
                msg.writer().writeByte(type);
                lastTimeShenronWait = System.currentTimeMillis();
                isShenronAppear = true;
                pl.idMark.setShenronType(-1);
            }
            Service.gI().sendMessAllPlayer(msg);
        } catch (Exception e) {
        }
    }

    private boolean checkShenronBall(Player pl) {
        Byte selectedStar = pl != null ? getDragonStar(pl.id) : null;
        if (selectedStar == null) {
            return false;
        }
        byte dragonStar = selectedStar;
        if (dragonStar == 1) {
            if (!InventoryService.gI().isExistItemBag(pl, NGOC_RONG_2_SAO)) {
                Service.gI().sendThongBao(pl, "Bạn còn thiếu 1 viên ngọc rồng 2 sao");
                return false;
            }
            if (!InventoryService.gI().isExistItemBag(pl, NGOC_RONG_3_SAO)) {
                Service.gI().sendThongBao(pl, "Bạn còn thiếu 1 viên ngọc rồng 3 sao");
                return false;
            }
        } else if (dragonStar == 2) {
            if (!InventoryService.gI().isExistItemBag(pl, NGOC_RONG_3_SAO)) {
                Service.gI().sendThongBao(pl, "Bạn còn thiếu 1 viên ngọc rồng 3 sao");
                return false;
            }
        }
        if (!InventoryService.gI().isExistItemBag(pl, NGOC_RONG_4_SAO)) {
            Service.gI().sendThongBao(pl, "Bạn còn thiếu 1 viên ngọc rồng 4 sao");
            return false;
        }
        if (!InventoryService.gI().isExistItemBag(pl, NGOC_RONG_5_SAO)) {
            Service.gI().sendThongBao(pl, "Bạn còn thiếu 1 viên ngọc rồng 5 sao");
            return false;
        }
        if (!InventoryService.gI().isExistItemBag(pl, NGOC_RONG_6_SAO)) {
            Service.gI().sendThongBao(pl, "Bạn còn thiếu 1 viên ngọc rồng 6 sao");
            return false;
        }
        if (!InventoryService.gI().isExistItemBag(pl, NGOC_RONG_7_SAO)) {
            Service.gI().sendThongBao(pl, "Bạn còn thiếu 1 viên ngọc rồng 7 sao");
            return false;
        }
        return true;
    }

    private void sendNotifyShenronAppear() {
        Message msg = null;
        try {
            msg = new Message(-25);
            msg.writer().writeUTF(playerSummonShenron.name + " vừa gọi rồng thần tại "
                    + playerSummonShenron.zone.map.mapName + " khu vực " + playerSummonShenron.zone.zoneId);
            Service.gI().sendMessAllPlayerIgnoreMe(playerSummonShenron, msg);
        } catch (Exception e) {
        } finally {
            if (msg != null) {
                msg.cleanup();
            }
        }
    }

    public void confirmWish(Player confirmer) {
        if (this.playerSummonShenron == null || confirmer != this.playerSummonShenron) {
            return;
        }
        String[] choices = getWishOptions(this.menuShenron);
        if (choices == null || this.select < 0 || this.select >= choices.length
                || (getNextWishPage(this.menuShenron) != -1 && this.select == choices.length - 1)) {
            reOpenShenronWishes(this.playerSummonShenron);
            return;
        }
        switch (this.menuShenron) {
            case ConstNpc.SHENRON_1_1:
                switch (this.select) {
                    case 0: // +10 tỷ vàng
                        this.playerSummonShenron.inventory.addGold(10_000_000_000L);
                        PlayerService.gI().sendInfoHpMpMoney(this.playerSummonShenron);
                        break;
                    case 1: //găng tay đang đeo lên 1 cấp
                        if (!upgradeEquippedItem(playerSummonShenron, 2, "Găng tay", false)) {
                            return;
                        }
                        break;
                    case 2: //chí mạng +2%
                        if (this.playerSummonShenron.nPoint.critdragon < 9) {
                            this.playerSummonShenron.nPoint.critdragon += 2;
                        } else {
                            Service.gI().sendThongBao(playerSummonShenron, "Điều ước này đã quá sức với ta, ta sẽ cho ngươi chọn lại");
                            reOpenShenronWishes(playerSummonShenron);
                            return;
                        }
                        break;
                    case 3: //thay chiêu 2-3 đệ tử
                        if (playerSummonShenron.pet != null) {
                            if (playerSummonShenron.pet.typePet == Pet.TYPE_VIP) {
                                Service.gI().sendThongBao(playerSummonShenron, "Kỹ năng của đệ tử VIP đã được cố định");
                                reOpenShenronWishes(playerSummonShenron);
                                return;
                            }
                            if (playerSummonShenron.pet.playerSkill.skills.get(1).skillId != -1) {
                                playerSummonShenron.pet.openSkill2();
                                if (playerSummonShenron.pet.playerSkill.skills.get(2).skillId != -1) {
                                    playerSummonShenron.pet.openSkill3();
                                }
                            } else {
                                Service.gI().sendThongBao(playerSummonShenron, "Ít nhất đệ tử ngươi phải có chiêu 2 chứ!");
                                reOpenShenronWishes(playerSummonShenron);
                                return;
                            }
                        } else {
                            Service.gI().sendThongBao(playerSummonShenron, "Ngươi làm gì có đệ tử?");
                            reOpenShenronWishes(playerSummonShenron);
                            return;
                        }
                        break;
                }
                break;
            case ConstNpc.SHENRON_1_2:
                switch (this.select) {
                    case 0: //đẹp trai nhất vũ trụ
                        if (InventoryService.gI().getCountEmptyBag(playerSummonShenron) > 0) {
                            byte gender = this.playerSummonShenron.gender;
                            Item avtVip = ItemService.gI().createNewItem((short) (gender == ConstPlayer.TRAI_DAT ? 227
                                    : gender == ConstPlayer.NAMEC ? 228 : 229));
                            avtVip.itemOptions.add(new ItemOption(97, Util.nextInt(5, 10)));
                            avtVip.itemOptions.add(new ItemOption(77, Util.nextInt(10, 20)));
                            InventoryService.gI().addItemBag(playerSummonShenron, avtVip);
                            InventoryService.gI().sendItemBags(playerSummonShenron);
                        } else {
                            Service.gI().sendThongBao(playerSummonShenron, "Hành trang đã đầy");
                            reOpenShenronWishes(playerSummonShenron);
                            return;
                        }
                        break;
                    case 1: //+1,5 ngọc
                        this.playerSummonShenron.inventory.gem += 10000;
                        PlayerService.gI().sendInfoHpMpMoney(this.playerSummonShenron);
                        break;
                    case 2: //+200 tr smtn
                        Service.gI().addSMTN(this.playerSummonShenron, (byte) 2, 200000000, false);
                        break;
                    case 3: //găng tay đệ lên 1 cấp
                        if (playerSummonShenron.pet == null) {
                            Service.gI().sendThongBao(playerSummonShenron, "Ngươi đâu có đệ tử");
                            reOpenShenronWishes(playerSummonShenron);
                            return;
                        }
                        if (!upgradeEquippedItem(playerSummonShenron.pet, 2, "Găng tay của đệ", false)) {
                            return;
                        }
                        break;
                }
                break;
            case ConstNpc.SHENRON_1_3:
                switch (this.select) {
                    case 0:
                        if (!upgradeEquippedItem(playerSummonShenron, 1, "Quần", true)) {
                            return;
                        }
                        break;
                    case 1:
                        if (playerSummonShenron.pet == null) {
                            Service.gI().sendThongBao(playerSummonShenron, "Ngươi đâu có đệ tử");
                            reOpenShenronWishes(playerSummonShenron);
                            return;
                        }
                        if (!upgradeEquippedItem(playerSummonShenron.pet, 1, "Quần của đệ", true)) {
                            return;
                        }
                        break;
                }
                break;
            case ConstNpc.SHENRON_2:
                switch (this.select) {
                    case 0: //+150 ngọc
                        this.playerSummonShenron.inventory.gem += 2000;
                        PlayerService.gI().sendInfoHpMpMoney(this.playerSummonShenron);
                        break;
                    case 1: //+20 tr smtn
                       Service.gI().addSMTN(this.playerSummonShenron, (byte) 2, 20000000, false);
                        break;
                    case 2: //200 tr vàng
                        this.playerSummonShenron.inventory.addGold(200_000_000L);
                        PlayerService.gI().sendInfoHpMpMoney(this.playerSummonShenron);
                        break;
                }
                break;
            case ConstNpc.SHENRON_3:
                switch (this.select) {
                    case 0: //+15 ngọc
                        this.playerSummonShenron.inventory.gem += 200;
                        PlayerService.gI().sendInfoHpMpMoney(this.playerSummonShenron);
                        break;
                    case 1: //+2 tr smtn
                        Service.gI().addSMTN(this.playerSummonShenron, (byte) 2, 2000000, false);
                        break;
                    case 2: //20 tr vàng
                        this.playerSummonShenron.inventory.addGold(20_000_000L);
                        PlayerService.gI().sendInfoHpMpMoney(this.playerSummonShenron);
                        break;
                }
                break;
        }
        shenronLeave(this.playerSummonShenron, WISHED);
    }

    public void handleWishMenuSelection(Player pl, int menu, int selected) {
        String[] options = getWishOptions(menu);
        if (pl == null || pl != this.playerSummonShenron || !this.isShenronAppear) {
            return;
        }
        if (options == null || selected < 0 || selected >= options.length) {
            Service.gI().sendThongBao(pl, "Điều ước không hợp lệ");
            return;
        }
        int nextPage = getNextWishPage(menu);
        if (nextPage != -1 && selected == options.length - 1) {
            NpcService.gI().createMenuRongThieng(pl, nextPage, SHENRON_SAY, getWishOptions(nextPage));
            return;
        }
        showConfirmShenron(pl, menu, (byte) selected);
    }

    public void showConfirmShenron(Player pl, int menu, byte select) {
        String[] options = getWishOptions(menu);
        if (pl == null || pl != this.playerSummonShenron || !this.isShenronAppear
                || options == null || select < 0 || select >= options.length
                || (getNextWishPage(menu) != -1 && select == options.length - 1)) {
            return;
        }
        this.menuShenron = menu;
        this.select = select;
        NpcService.gI().createMenuRongThieng(pl, ConstNpc.SHENRON_CONFIRM,
                "Ngươi có chắc muốn ước?", options[select], "Từ chối");
    }

    private boolean upgradeEquippedItem(Player equippedPlayer, int bodyIndex, String itemName,
            boolean upgradeAllStats) {
        Player owner = this.playerSummonShenron;
        if (equippedPlayer == null || equippedPlayer.inventory == null
                || bodyIndex < 0 || bodyIndex >= equippedPlayer.inventory.itemsBody.size()) {
            Service.gI().sendThongBao(owner, "Không tìm thấy " + itemName + " đang mặc");
            reOpenShenronWishes(owner);
            return false;
        }
        Item item = equippedPlayer.inventory.itemsBody.get(bodyIndex);
        if (item == null || !item.isNotNullItem()) {
            Service.gI().sendThongBao(owner, "Ngươi hiện tại không mặc " + itemName);
            reOpenShenronWishes(owner);
            return false;
        }

        ItemOption levelOption = null;
        for (ItemOption option : item.itemOptions) {
            if (option.optionTemplate.id == 72) {
                levelOption = option;
                break;
            }
        }
        int currentLevel = levelOption == null ? 0 : levelOption.param;
        if (currentLevel < 0 || currentLevel >= 7) {
            Service.gI().sendThongBao(owner, itemName + " đã đạt cấp tối đa");
            reOpenShenronWishes(owner);
            return false;
        }

        List<ItemOption> optionsToUpgrade = new ArrayList<>();
        List<Integer> upgradedParams = new ArrayList<>();
        for (ItemOption option : item.itemOptions) {
            int optionId = option.optionTemplate.id;
            boolean canUpgrade = upgradeAllStats
                    ? InventoryService.gI().optionCanUpgrade(optionId)
                    : optionId == 0;
            if (!canUpgrade) {
                continue;
            }
            long upgradedParam = (long) option.param + (long) option.param * 10 / 100;
            if (upgradedParam < Short.MIN_VALUE || upgradedParam > Short.MAX_VALUE) {
                Service.gI().sendThongBao(owner, "Chỉ số " + itemName + " vượt giới hạn");
                reOpenShenronWishes(owner);
                return false;
            }
            optionsToUpgrade.add(option);
            upgradedParams.add((int) upgradedParam);
        }
        if (optionsToUpgrade.isEmpty()) {
            Service.gI().sendThongBao(owner, "Không thể nâng chỉ số của " + itemName);
            reOpenShenronWishes(owner);
            return false;
        }

        if (levelOption == null) {
            item.itemOptions.add(new ItemOption(72, 1));
        } else {
            levelOption.param = currentLevel + 1;
        }
        for (int i = 0; i < optionsToUpgrade.size(); i++) {
            optionsToUpgrade.get(i).param = upgradedParams.get(i);
        }
        InventoryService.gI().sendItemBody(equippedPlayer);
        Service.gI().point(equippedPlayer.isPet ? owner : equippedPlayer);
        return true;
    }

    public static String[] getWishOptions(int menu) {
        return switch (menu) {
            case ConstNpc.SHENRON_1_1 -> SHENRON_1_STAR_WISHES_1;
            case ConstNpc.SHENRON_1_2 -> SHENRON_1_STAR_WISHES_2;
            case ConstNpc.SHENRON_1_3 -> SHENRON_1_STAR_WISHES_3;
            case ConstNpc.SHENRON_2 -> SHENRON_2_STARS_BlackGokuHES;
            case ConstNpc.SHENRON_3 -> SHENRON_3_STARS_BlackGokuHES;
            default -> null;
        };
    }

    public static int getNextWishPage(int menu) {
        return switch (menu) {
            case ConstNpc.SHENRON_1_1 -> ConstNpc.SHENRON_1_2;
            case ConstNpc.SHENRON_1_2 -> ConstNpc.SHENRON_1_3;
            case ConstNpc.SHENRON_1_3 -> ConstNpc.SHENRON_1_1;
            default -> -1;
        };
    }

    public void reOpenShenronWishes(Player pl) {
        if (pl == null || pl != this.playerSummonShenron || !this.isShenronAppear) {
            return;
        }
        String[] options = getWishOptions(this.menuShenron);
        if (options != null) {
            NpcService.gI().createMenuRongThieng(pl, this.menuShenron, SHENRON_SAY, options);
        }
    }

    public void shenronLeave(Player pl, byte type) {
        if (pl != null) {
            if (type == WISHED) {
                NpcService.gI().createTutorial(pl, 0, "Điều ước của ngươi đã trở thành sự thật\nHẹn gặp ngươi lần sau, ta đi ngủ đây, bái bai");
            } else {
                NpcService.gI().createMenuRongThieng(pl, ConstNpc.IGNORE_MENU, "Ta buồn ngủ quá rồi\nHẹn gặp ngươi lần sau, ta đi đây, bái bai");
            }
            clearPlayerSelection(pl.id);
        }
        if (this.playerSummonShenronId >= 0) {
            clearPlayerSelection(this.playerSummonShenronId);
        }
        activeShenron(pl, false, SummonDragon.DRAGON_SHENRON);
        this.isShenronAppear = false;
        this.menuShenron = -1;
        this.select = -1;
        this.playerSummonShenron = null;
        this.playerSummonShenronId = -1;
        this.shenronStar = -1;
        this.mapShenronAppear = null;
        lastTimeShenronAppeared = System.currentTimeMillis();
        pruneExpiredSelections(lastTimeShenronAppeared);
    }

}
