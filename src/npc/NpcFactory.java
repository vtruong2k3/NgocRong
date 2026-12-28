package npc;

/*
 * @Author Coder: Nguyễn Tấn Tài
 * @Description: Ngọc Rồng Kiwi - Máy Chủ Chuẩn Teamobi 2025
 * @Group Zalo: https://zalo.me/g/toiyeuvietnam2025
 */
import npc.list.Whis;
import npc.list.LinhCanh;
import npc.list.Bulma;
import npc.list.Cargo;
import npc.list.ThanVuTru;
import npc.list.Tapion;
import npc.list.DocNhan;
import npc.list.TruongLaoGuru;
import npc.list.Rong5Sao;
import npc.list.Santa;
import npc.list.Cui;
import npc.list.ToSuKaio;
import npc.list.Kibit;
import npc.list.Appule;
import npc.list.QuaTrung;
import npc.list.KyGui;
import npc.list.Rong7Sao;
import npc.list.Potage;
import npc.list.Babiday;
import npc.list.OngGohan;
import npc.list.DrDrief;
import npc.list.Karin;
import npc.list.LyTieuNuong;
import npc.list.Rong1Sao;
import npc.list.MrPoPo;
import npc.list.Bill;
import npc.list.Rong6Sao;
import npc.list.Bardock;
import npc.list.Uron;
import npc.list.VuaVegeta;
import npc.list.GokuSSJ;
import npc.list.RongOmega;
import npc.list.BulmaTuongLai;
import npc.list.GhiDanh;
import npc.list.QuyLaoKame;
import npc.list.Calick;
import npc.list.Rong2Sao;
import npc.list.BaHatMit;
import npc.list.RuongDo;
import npc.list.ThuongDe;
import npc.list.OngParagus;
import npc.list.GiuMaDauBo;
import npc.list.Vados;
import npc.list.TrongTai;
import npc.list.Rong4Sao;
import npc.list.Rong3Sao;
import npc.list.BoMong;
import npc.list.Dende;
import npc.list.Jaco;
import npc.list.QuocVuong;
import npc.list.Osin;
import npc.list.DauThan;
import npc.list.OngMoori;
import npc.list.DaiThienSu;
import npc.list.GokuSSJ2;
import services.ConsignShopService;
import player.Service.ClanService;
import services.Service;
import services.ItemService;
import services.dungeon.NgocRongNamecService;
import player.Service.IntrinsicService;
import player.Service.InventoryService;
import map.Service.NpcService;
import services.PetService;
import player.Service.PlayerService;
import player.Service.FriendAndEnemyService;
import consts.ConstNpc;
import boss.BossManager.BossManager;
import clan.Clan;

import java.util.concurrent.TimeUnit;
import java.util.HashMap;

import map.Service.ChangeMapService;

import player.Player;
import player.Pet;
import item.Item;
import matches.PVPService;
import server.AutoSaveService;
import server.Client;
import server.Maintenance;
import server.Manager;
import services.func.Input;
import utils.Logger;
import utils.Util;
import services.dungeon.SuperDivineWaterService;
import services.SubMenuService;
import services.shenron.Shenron_Service;
import java.util.List;
import npc.list.ToriBot;
import services.shenron.SummonDragon;
import services.shenron.SummonDragonNamek;
import java.util.concurrent.ConcurrentHashMap;

public class NpcFactory {

    public static final long MENU_CONTEXT_TTL_MS = 120_000L;
    public static final java.util.Map<Long, Object> PLAYERID_OBJECT = new ConcurrentHashMap<>();

    private record MenuContextMeta(int sessionToken, long expiresAtMs) {
    }

    private static final ConcurrentHashMap<Long, MenuContextMeta> MENU_CONTEXT_META = new ConcurrentHashMap<>();

    private static int sessionTokenOf(Player player) {
        if (player == null || player.getSession() == null) {
            return 0;
        }
        return System.identityHashCode(player.getSession());
    }

    public static void putMenuObject(Player player, Object object) {
        putMenuObject(player, object, MENU_CONTEXT_TTL_MS);
    }

    public static void putMenuObject(Player player, Object object, long ttlMs) {
        if (player == null) {
            return;
        }
        if (PLAYERID_OBJECT.size() > 64) {
            pruneExpiredMenuObjects(System.currentTimeMillis());
        }
        if (object == null) {
            clearMenuObject(player.id);
            return;
        }
        long effectiveTtl = ttlMs > 0 ? ttlMs : MENU_CONTEXT_TTL_MS;
        long expiresAt = System.currentTimeMillis() + effectiveTtl;
        PLAYERID_OBJECT.put(player.id, object);
        MENU_CONTEXT_META.put(player.id, new MenuContextMeta(sessionTokenOf(player), expiresAt));
    }

    public static Object getMenuObject(Player player) {
        if (player == null) {
            return null;
        }
        MenuContextMeta meta = MENU_CONTEXT_META.get(player.id);
        if (meta != null) {
            long now = System.currentTimeMillis();
            int currentSession = sessionTokenOf(player);
            boolean sessionMismatch = meta.sessionToken() != 0 && currentSession != 0 && meta.sessionToken() != currentSession;
            if (now >= meta.expiresAtMs() || sessionMismatch) {
                clearMenuObject(player.id);
                return null;
            }
        }
        return PLAYERID_OBJECT.get(player.id);
    }

    public static Object consumeMenuObject(Player player) {
        if (player == null) {
            return null;
        }
        Object obj = getMenuObject(player);
        clearMenuObject(player.id);
        return obj;
    }

    public static void clearMenuObject(long playerId) {
        PLAYERID_OBJECT.remove(playerId);
        MENU_CONTEXT_META.remove(playerId);
    }

    public static int pruneExpiredMenuObjects(long nowMs) {
        int removed = 0;
        for (java.util.Map.Entry<Long, MenuContextMeta> entry : MENU_CONTEXT_META.entrySet()) {
            MenuContextMeta meta = entry.getValue();
            if (meta != null && nowMs >= meta.expiresAtMs()) {
                if (MENU_CONTEXT_META.remove(entry.getKey(), meta)) {
                    PLAYERID_OBJECT.remove(entry.getKey());
                    removed++;
                }
            }
        }
        return removed;
    }

    public static Npc createNPC(int mapId, int status, int cx, int cy, int tempId) {
        int avatar = Manager.NPC_TEMPLATES.get(tempId).avatar;
        try {
            return switch (tempId) {
                case ConstNpc.GHI_DANH ->
                    new GhiDanh(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.TRONG_TAI ->
                    new TrongTai(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.POTAGE ->
                    new Potage(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.MR_POPO ->
                    new MrPoPo(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.QUY_LAO_KAME ->
                    new QuyLaoKame(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.TRUONG_LAO_GURU ->
                    new TruongLaoGuru(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.VUA_VEGETA ->
                    new VuaVegeta(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.CUA_HANG_KY_GUI ->
                    new KyGui(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.ONG_GOHAN ->
                    new OngGohan(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.ONG_MOORI ->
                    new OngMoori(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.ONG_PARAGUS ->
                    new OngParagus(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.BUNMA ->
                    new Bulma(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.DENDE ->
                    new Dende(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.APPULE ->
                    new Appule(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.DR_DRIEF ->
                    new DrDrief(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.CARGO ->
                    new Cargo(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.CUI ->
                    new Cui(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.SANTA ->
                    new Santa(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.URON ->
                    new Uron(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.BA_HAT_MIT ->
                    new BaHatMit(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.RUONG_DO ->
                    new RuongDo(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.DAU_THAN ->
                    new DauThan(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.CALICK ->
                    new Calick(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.JACO ->
                    new Jaco(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.THUONG_DE ->
                    new ThuongDe(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.VADOS ->
                    new Vados(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.THAN_VU_TRU ->
                    new ThanVuTru(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.KIBIT ->
                    new Kibit(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.OSIN ->
                    new Osin(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.TORIBOT ->
                    new ToriBot(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.BABIDAY ->
                    new Babiday(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.LY_TIEU_NUONG ->
                    new LyTieuNuong(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.LINH_CANH ->
                    new LinhCanh(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.QUA_TRUNG ->
                    new QuaTrung(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.QUOC_VUONG ->
                    new QuocVuong(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.BUNMA_TL ->
                    new BulmaTuongLai(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.RONG_OMEGA ->
                    new RongOmega(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.RONG_1S ->
                    new Rong1Sao(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.RONG_2S ->
                    new Rong2Sao(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.RONG_3S ->
                    new Rong3Sao(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.RONG_4S ->
                    new Rong4Sao(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.RONG_5S ->
                    new Rong5Sao(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.RONG_6S ->
                    new Rong6Sao(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.RONG_7S ->
                    new Rong7Sao(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.DAI_THIEN_SU ->
                    new DaiThienSu(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.WHIS ->
                    new Whis(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.BILL ->
                    new Bill(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.BO_MONG ->
                    new BoMong(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.THAN_MEO_KARIN ->
                    new Karin(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.GOKU_SSJ ->
                    new GokuSSJ(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.GOKU_SSJ_2 ->
                    new GokuSSJ2(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.TAPION ->
                    new Tapion(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.DOC_NHAN ->
                    new DocNhan(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.GIUMA_DAU_BO ->
                    new GiuMaDauBo(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.TO_SU_KAIO ->
                    new ToSuKaio(mapId, status, cx, cy, tempId, avatar);
                case ConstNpc.BARDOCK ->
                    new Bardock(mapId, status, cx, cy, tempId, avatar);
                default ->
                    new Npc(mapId, status, cx, cy, tempId, avatar) {
                        @Override
                        public void openBaseMenu(Player player) {
                            if (canOpenNpc(player)) {
                                super.openBaseMenu(player);
                            }
                        }

                        @Override
                        public void confirmMenu(Player player, int select) {
                            if (canOpenNpc(player)) {
                            }
                        }
                    };
            };
        } catch (Exception e) {
            Logger.logException(NpcFactory.class,
                    e, "Lỗi load npc");
            return null;
        }
    }

    public static void createNpcRongThieng() {
        new Npc(-1, -1, -1, -1, ConstNpc.RONG_THIENG, -1) {
            @Override
            public void confirmMenu(Player player, int select) {
                switch (player.idMark.getIndexMenu()) {
                    case ConstNpc.IGNORE_MENU:
                        clearMenuObject(player.id);
                        break;
                    case ConstNpc.SHOW_SHENRON_NAMEK_CONFIRM:
                        SummonDragonNamek.gI().showConfirmShenron(player, player.idMark.getIndexMenu(), (byte) select);
                        break;
                    case ConstNpc.SHENRON_NAMEK_CONFIRM:
                        if (select == 0) {
                            SummonDragonNamek.gI().confirmWish();
                        } else if (select == 1) {
                            SummonDragonNamek.gI().sendBlackGokuhesNamec(player);
                        }
                        break;
                    case ConstNpc.SHOW_SHENRON_EVENT_CONFIRM:
                        if (player.shenronEvent != null) {
                            player.shenronEvent.showConfirmShenron((byte) select);
                        }
                        break;
                    case ConstNpc.SHENRON_EVENT_CONFIRM:
                        if (player.shenronEvent != null) {
                            if (select == 0) {
                                player.shenronEvent.confirmWish();
                            } else if (select == 1) {
                                player.shenronEvent.sendBlackGokuhesShenron();
                            }
                        }
                        break;
                    case ConstNpc.SHENRON_CONFIRM:
                        if (select == 0) {
                            SummonDragon.gI().confirmWish(player);
                        } else if (select == 1) {
                            SummonDragon.gI().reOpenShenronWishes(player);
                        }
                        break;
                    case ConstNpc.SHENRON_1_1:
                    case ConstNpc.SHENRON_1_2:
                    case ConstNpc.SHENRON_1_3:
                        SummonDragon.gI().handleWishMenuSelection(player, player.idMark.getIndexMenu(), select);
                        break;
                    case ConstNpc.SHENRON_2:
                    case ConstNpc.SHENRON_3:
                        SummonDragon.gI().handleWishMenuSelection(player, player.idMark.getIndexMenu(), select);
                        break;
                    default:
                        break;
                }
            }
        };
    }

    public static void createNpcConMeo() {
        new Npc(-1, -1, -1, -1, ConstNpc.CON_MEO, 351) {
            @Override
            public void confirmMenu(Player player, int select) {
                switch (player.idMark.getIndexMenu()) {
                    case ConstNpc.IGNORE_MENU -> {
                        clearMenuObject(player.id);
                    }

                    case ConstNpc.SUMMON_SHENRON_EVENT -> {
                        if (select == 0) {
                            Shenron_Service.gI().summonShenron(player);
                        }
                    }

                    case ConstNpc.MAKE_MATCH_PVP -> {
                        if (Maintenance.isRunning) {
                        }
                        PVPService.gI().sendInvitePVP(player, (byte) select);
                    }
                    case ConstNpc.MAKE_FRIEND -> {
                        Object playerId = consumeMenuObject(player);
                        if (select == 0 && playerId != null) {
                            try {
                                FriendAndEnemyService.gI().acceptMakeFriend(player,
                                        Integer.parseInt(String.valueOf(playerId)));
                            } catch (NumberFormatException e) {
                            }
                        }
                    }
                    case ConstNpc.REVENGE -> {
                        if (select == 0) {
                            PVPService.gI().acceptRevenge(player);
                        }
                    }

                    case ConstNpc.TUTORIAL_SUMMON_DRAGON -> {
                        if (select == 0) {
                            NpcService.gI().createTutorial(player, -1, SummonDragon.SUMMON_SHENRON_TUTORIAL);
                        }
                    }
                    case ConstNpc.SUMMON_SHENRON -> {
                        if (select == 0) {
                            NpcService.gI().createTutorial(player, -1, SummonDragon.SUMMON_SHENRON_TUTORIAL);
                        } else if (select == 1) {
                            SummonDragon.gI().summonShenron(player);
                        }
                    }

                    case ConstNpc.MENU_OPTION_USE_ITEM726 -> {
                        if (select == 0) {
                            SuperDivineWaterService.gI().joinMapThanhThuy(player);
                        }
                    }
                    case ConstNpc.MENU_SIEU_THAN_THUY -> {
                        if (select == 0) {
                            ChangeMapService.gI().changeMap(player, 46, -1, Util.nextInt(300, 400), 408);
                        }
                    }
                    case ConstNpc.TAP_TU_DONG_CONFIRM -> {
                        if (select == 0) {
                            ChangeMapService.gI().changeMapBySpaceShip(player, player.lastMapOffline, player.lastZoneOffline, player.lastXOffline);
                        }
                    }
                    case ConstNpc.INTRINSIC -> {
                        switch (select) {
                            case 0 ->
                                IntrinsicService.gI().showAllIntrinsic(player);
                            case 1 ->
                                IntrinsicService.gI().showConfirmOpen(player);
                            case 2 ->
                                IntrinsicService.gI().showConfirmOpenVip(player);
                            default -> {
                            }
                        }
                    }
                    case ConstNpc.CONFIRM_OPEN_INTRINSIC -> {
                        if (select == 0) {
                            IntrinsicService.gI().open(player);
                        }
                    }
                    case ConstNpc.CONFIRM_OPEN_INTRINSIC_VIP -> {
                        if (select == 0) {
                            IntrinsicService.gI().openVip(player);
                        }
                    }
                    case ConstNpc.CONFIRM_LEAVE_CLAN -> {
                        if (select == 0) {
                            ClanService.gI().leaveClan(player);
                        }
                    }
                    case ConstNpc.CONFIRM_NHUONG_PC -> {
                        Object memberObj = consumeMenuObject(player);
                        if (select == 0 && memberObj instanceof Number memberId) {
                            ClanService.gI().phongPc(player, memberId.intValue());
                        }
                    }

                    case ConstNpc.BAN_PLAYER -> {
                        Object targetObj = consumeMenuObject(player);
                        if (!player.isAdmin()) {
                            Service.gI().sendThongBao(player, "Không đủ quyền hạn!");
                            break;
                        }
                        Player target = targetObj instanceof Player p ? p : null;
                        if (select == 0 && target != null && PlayerService.gI().banPlayer(player, target)) {
                            Service.gI().sendThongBao(player, "Ban người chơi " + target.name + " thành công");
                        } else if (select == 0) {
                            Service.gI().sendThongBao(player, "Không thể khóa người chơi này");
                        }
                    }
                    case ConstNpc.BUFF_PET -> {
                        Object targetObj = consumeMenuObject(player);
                        if (!player.isAdmin()) {
                            Service.gI().sendThongBao(player, "Không đủ quyền hạn!");
                            break;
                        }
                        if (select == 0 && targetObj instanceof Player pl) {
                            PetService.gI().grantPetToTargetForAdmin(player, pl, (byte) 0);
                        }
                    }
                    case ConstNpc.MENU_ADMIN_TARGET_PET -> {
                        Object targetObj = consumeMenuObject(player);
                        if (!player.isAdmin()) {
                            Service.gI().sendThongBao(player, "Không đủ quyền hạn!");
                            break;
                        }
                        if (!(targetObj instanceof Player target)) {
                            Service.gI().sendThongBao(player, "Không tìm thấy người chơi mục tiêu");
                            break;
                        }
                        if (select >= 0 && select <= 3) {
                            PetService.gI().grantPetToTargetForAdmin(player, target, (byte) select);
                        } else if (select == 4) {
                            openAdminTargetPetMoreMenu(player, target);
                        }
                    }
                    case ConstNpc.MENU_ADMIN_TARGET_PET_MORE -> {
                        Object targetObj = consumeMenuObject(player);
                        if (!player.isAdmin()) {
                            Service.gI().sendThongBao(player, "Không đủ quyền hạn!");
                            break;
                        }
                        if (!(targetObj instanceof Player target)) {
                            Service.gI().sendThongBao(player, "Không tìm thấy người chơi mục tiêu");
                            break;
                        }
                        if (target.beforeDispose || target.nPoint == null) {
                            Service.gI().sendThongBao(player, "Người chơi không tồn tại hoặc đang offline");
                            break;
                        }
                        switch (select) {
                            case 0 -> PetService.gI().grantPetToTargetForAdmin(player, target, (byte) 4);
                            case 1 -> PetService.gI().grantPetToTargetForAdmin(player, target, Pet.TYPE_VIP);
                            case 2 -> PetService.gI().grantMabuEggToTargetForAdmin(player, target);
                            case 3 -> openAdminTargetPetMenu(player, target);
                        }
                    }
                    case ConstNpc.OTT -> {
                        Object targetObj = consumeMenuObject(player);
                        if (select >= 0 && select < 3) {
                            if (!(targetObj instanceof Player pl) || pl.equals(player) || pl.zone == null || !pl.zone.equals(player.zone)) {
                                Service.gI().sendThongBao(player, "Đối thủ không có ở gần");
                                return;
                            }
                            if (player.inventory.gold < OttSettlement.WAGER_GOLD) {
                                Service.gI().sendThongBao(player, "Bạn không đủ 5tr vàng để chơi");
                                return;
                            }
                            if (pl.inventory.gold < OttSettlement.WAGER_GOLD) {
                                Service.gI().sendThongBao(player, "Đối thủ không đủ 5tr vàng để chơi");
                                return;
                            }
                            synchronized (player.idMark) {
                                player.idMark.setOtt(select);
                            }
                            String[] selects = new String[]{"Kéo", "Búa", "Bao", "Hủy"};
                            NpcService.gI().createMenuConMeo(pl, ConstNpc.OTT_ACCEPT, -1,
                                    player.name + " muốn chơi oẳn tù tì với bạn mức cược 5tr.", selects, player);
                        } else if (player.idMark != null) {
                            synchronized (player.idMark) {
                                player.idMark.setOtt(-1);
                            }
                        }
                    }
                    case ConstNpc.OTT_ACCEPT -> {
                        Object challengerObj = consumeMenuObject(player);
                        if (!(challengerObj instanceof Player pl) || pl.equals(player)) {
                            return;
                        }
                        if (select < 0 || select >= 3) {
                            if (pl.idMark != null) {
                                synchronized (pl.idMark) {
                                    pl.idMark.setOtt(-1);
                                }
                            }
                            return;
                        }
                        if (pl.zone == null || !pl.zone.equals(player.zone)) {
                            Service.gI().sendThongBao(player, "Đối thủ đã rời đi");
                            return;
                        }
                        int slp1;
                        synchronized (pl.idMark) {
                            slp1 = pl.idMark.getOtt();
                            if (slp1 < 0 || slp1 > 2) {
                                return;
                            }
                            pl.idMark.setOtt(-1);
                        }
                        int slp2 = select;
                        OttSettlement.Result result = OttSettlement.settle(pl, player, slp1, slp2);
                        if (result == OttSettlement.Result.INSUFFICIENT_GOLD) {
                            Service.gI().sendThongBao(pl, "Không đủ 5tr vàng để cược");
                            Service.gI().sendThongBao(player, "Không đủ 5tr vàng để cược");
                            return;
                        }
                        if (result == OttSettlement.Result.INVALID) {
                            return;
                        }
                        String[] selects = new String[]{"Kéo", "Búa", "Bao"};
                        Service.gI().chat(pl, selects[slp1]);
                        Service.gI().chat(player, selects[slp2]);
                        Service.gI().sendEffAllPlayer(pl, 1000 + slp1, 1, 2, 1);
                        Service.gI().sendEffAllPlayer(player, 1000 + slp2, 1, 2, 1);
                        if (result == OttSettlement.Result.TIE) {
                            Service.gI().sendThongBao(pl, "Hòa!");
                            Service.gI().sendThongBao(player, "Hòa!");
                        } else if (result == OttSettlement.Result.PLAYER1_WIN) {
                            Service.gI().sendThongBao(pl, "Thắng!");
                            Service.gI().sendThongBao(player, "Thua!");
                            Service.gI().sendMoney(pl);
                            Service.gI().sendMoney(player);
                        } else {
                            Service.gI().sendThongBao(pl, "Thua!");
                            Service.gI().sendThongBao(player, "Thắng!");
                            Service.gI().sendMoney(pl);
                            Service.gI().sendMoney(player);
                        }
                        AutoSaveService saver = AutoSaveService.ACTIVE;
                        if (saver != null) {
                            saver.requestNow(pl);
                            saver.requestNow(player);
                        }
                    }
                    case ConstNpc.SUB_MENU -> {
                        Object subTarget = consumeMenuObject(player);
                        if (subTarget instanceof Player pl) {
                            switch (select) {
                                case 0 ->
                                    SubMenuService.gI().controller(player, (int) pl.id, SubMenuService.OTT);
                                case 1 ->
                                    SubMenuService.gI().controller(player, (int) pl.id, SubMenuService.CUU_SAT);
                            }
                        }
                    }

                    case ConstNpc.BUY_BACK -> {
//                        if (select == 0) {
//                            Player pl = (Player) PLAYERID_OBJECT.get(player.id);
//                            BuyBackService.gI().buyItem(player, pl);
//                        }
                    }
                    case ConstNpc.MENU_ADMIN -> {
                        if (!player.isAdmin()) {
                            Service.gI().sendThongBao(player, "Không đủ quyền hạn!");
                            break;
                        }
                        switch (select) {
                            case 0 -> {
                                for (int i = 14; i <= 20; i++) {
                                    Item item = ItemService.gI().createNewItem((short) i);
                                    InventoryService.gI().addItemBag(player, item);
                                }
                                InventoryService.gI().sendItemBags(player);
                            }
                            case 1 -> {
                                openAdminPetMenu(player);
                            }
                            case 2 -> {
                                if (player.isAdmin()) {
                                    System.out.println(player.name + " Đang bảo trì game!");
                                    Maintenance.gI().startAfter(30, TimeUnit.SECONDS);
                                }
                            }
                            case 3 ->
                                Input.gI().createFormFindPlayer(player);
                            case 4 ->
                                BossManager.gI().showListBoss(player);
                        }
                    }
                    case ConstNpc.MENU_ADMIN_PET -> {
                        if (!player.isAdmin()) {
                            Service.gI().sendThongBao(player, "Không đủ quyền hạn!");
                            break;
                        }
                        if (select >= 0 && select <= 3) {
                            PetService.gI().grantPetForAdmin(player, (byte) select);
                        } else if (select == 4) {
                            openAdminPetMoreMenu(player);
                        }
                    }
                    case ConstNpc.MENU_ADMIN_PET_MORE -> {
                        if (!player.isAdmin()) {
                            Service.gI().sendThongBao(player, "Không đủ quyền hạn!");
                            break;
                        }
                        switch (select) {
                            case 0 -> PetService.gI().grantPetForAdmin(player, (byte) 4);
                            case 1 -> PetService.gI().grantPetForAdmin(player, Pet.TYPE_VIP);
                            case 2 -> openAdminPetMenu(player);
                        }
                    }
                    case ConstNpc.CONFIRM_DISSOLUTION_CLAN -> {
                        switch (select) {
                            case 0 -> {
                                Clan clan = player.clan;
                                clan.deleteDB(clan.id);
                                Manager.CLANS.remove(clan);
                                player.clan = null;
                                player.clanMember = null;
                                ClanService.gI().sendMyClan(player);
                                ClanService.gI().sendClanId(player);
                                Service.gI().sendThongBao(player, "Đã giải tán bang hội.");
                            }


                        }
                    }
                    case 671 -> {
                        switch (select) {
                            case 0 -> {
                                long[] time = new long[]{900000, 1800000, 3600000, 86400000, 259200000, 604800000, 1296000000};
                                var bb = ItemService.gI().getTemplate(player.LearnSkill.ItemTemplateSkillId);
                                String[] subName = bb.name.split("");
                                byte level = Byte.parseByte(subName[subName.length - 1]);
                                player.LearnSkill.Time = time[level - 1] + System.currentTimeMillis();
                                player.nPoint.tiemNang -= player.LearnSkill.Potential;
                                Service.gI().point(player);
                                Service.gI().ClosePanel(player);
                                NpcService.gI().createTutorial(player, NpcService.gI().getAvatar(13 + player.gender), "Con đã học thành công, hãy cố gắng chờ đợi nha");
                                break;
                            }
                            case 1 -> {

                                break;
                            }
                        }
                    }
                    case ConstNpc.event3 -> {
                        Item gm = InventoryService.gI().findItemBag(player, 1505);
                        int giayMauCount = (gm != null) ? gm.quantity : 0;

                        if (giayMauCount < 99) {
                            Service.gI().sendThongBaoOK(player, "Bạn chưa có đủ 99 Giấy Màu");
                            break;
                        }

                        InventoryService.gI().subQuantityItemsBag(player, gm, 99);

                        Item tv = ItemService.gI().createNewItem((short) 1506, 1);
                        InventoryService.gI().addItemBag(player, tv);
                        InventoryService.gI().sendItemBags(player);

                        break;
                    }
                    case ConstNpc.event3_1 -> {
                        Item socola = InventoryService.gI().findItemBag(player, 1507);
                        Item hoahonggiay = InventoryService.gI().findItemBag(player, 1508);
                        Item notrangtri = InventoryService.gI().findItemBag(player, 1509);
                        Item hopdungqua = InventoryService.gI().findItemBag(player, 1506);

                        if (socola == null || socola.quantity < 5) {
                            Service.gI().sendThongBaoOK(player, "Bạn chưa đủ 5 Socola.");
                            break;
                        }

                        if (hoahonggiay == null || hoahonggiay.quantity < 30) {
                            Service.gI().sendThongBaoOK(player, "Bạn chưa đủ 30 Hoa Hồng Giấy.");
                            break;
                        }

                        if (notrangtri == null || notrangtri.quantity < 1) {
                            Service.gI().sendThongBaoOK(player, "Bạn chưa đủ 1 Nơ Trang Trí.");
                            break;
                        }

                        if (hopdungqua == null || hopdungqua.quantity < 1) {
                            Service.gI().sendThongBaoOK(player, "Bạn chưa đủ 1 Hộp Đựng Quà.");
                            break;
                        }

                        switch (select) {
                            case 0 -> {
                                Item hopqua_01 = ItemService.gI().createNewItem((short) 1510, 1);
                                InventoryService.gI().subQuantityItemsBag(player, socola, 5);
                                InventoryService.gI().subQuantityItemsBag(player, hoahonggiay, 30);
                                InventoryService.gI().subQuantityItemsBag(player, hopdungqua, 1);
                                InventoryService.gI().addItemBag(player, hopqua_01);
                                InventoryService.gI().sendItemBags(player);

                                Service.gI().sendThongBaoOK(player, "Bạn nhận được quà");
                            }
                            case 1 -> {
                                Item hopqua_02 = ItemService.gI().createNewItem((short) 1511, 1);
                                InventoryService.gI().subQuantityItemsBag(player, socola, 5);
                                InventoryService.gI().subQuantityItemsBag(player, hoahonggiay, 30);
                                InventoryService.gI().subQuantityItemsBag(player, hopdungqua, 1);
                                InventoryService.gI().subQuantityItemsBag(player, notrangtri, 1);
                                InventoryService.gI().addItemBag(player, hopqua_02);
                                InventoryService.gI().sendItemBags(player);

                                Service.gI().sendThongBaoOK(player, "Bạn nhận được quà");
                            }

                        }

                        break;
                    }

                    case ConstNpc.CONFIRM_REMOVE_ALL_ITEM_LUCKY_ROUND -> {
                        if (select == 0) {
                            for (int i = 0; i < player.inventory.itemsBoxCrackBall.size(); i++) {
                                player.inventory.itemsBoxCrackBall.set(i, ItemService.gI().createItemNull());
                            }
                            player.inventory.itemsBoxCrackBall.clear();
                            Service.gI().sendThongBao(player, "Đã xóa hết vật phẩm trong rương");
                        }
                    }

                    case ConstNpc.MENU_FIND_PLAYER -> {
                        Object findObj = consumeMenuObject(player);
                        if (!player.isAdmin()) {
                            Service.gI().sendThongBao(player, "Không đủ quyền hạn!");
                            break;
                        }
                        if (findObj instanceof Player p) {
                            switch (select) {
                                case 0 -> {
                                    if (p.zone != null) {
                                        ChangeMapService.gI().changeMapYardrat(player, p.zone, p.location.x, p.location.y);
                                    }
                                }
                                case 1 -> {
                                    if (p.zone != null) {
                                        ChangeMapService.gI().changeMap(p, player.zone, player.location.x, player.location.y);
                                    }
                                }
                                case 2 ->
                                    Input.gI().createFormChangeName(player, p);
                                case 3 -> {
                                    String[] selects = new String[]{"Đồng ý", "Hủy"};
                                    NpcService.gI().createMenuConMeo(player, ConstNpc.BAN_PLAYER, -1,
                                            "Bạn có chắc chắn muốn ban " + p.name, selects, p);
                                }
                                case 4 -> {
                                    Service.gI().sendThongBao(player, "Kik người chơi " + p.name + " thành công");
                                    if (p.getSession() != null) {
                                        Client.gI().kickSession(p.getSession());
                                    } else {
                                        Client.gI().removePlayer(p);
                                    }
                                }
                                case 5 ->
                                    openAdminTargetPetMenu(player, p);
                            }
                        }
                    }
                    case ConstNpc.CONFIRM_TELE_NAMEC -> {
                        if (select == 0) {
                            NgocRongNamecService.gI().teleportToNrNamec(player);
                            player.inventory.subGem(10);
                            Service.gI().sendMoney(player);
                        }
                    }
                    case ConstNpc.MA_BAO_VE -> {
                        if (select == 0) {
                            if (player.mbv == 0) {
                                if (player.inventory.gold >= 500_000) {
                                    player.inventory.gold -= 500_000;
                                    Service.gI().sendMoney(player);
                                    player.mbv = player.idMark.getMbv();
                                    player.baovetaikhoan = true;
                                    Service.gI().sendThongBao(player, "Kích hoạt thành công, tài khoản đang được bảo vệ");
                                } else {
                                    Service.gI().sendThongBao(player, "Bạn không đủ tiền để kích hoạt bảo vệ tài khoản");
                                }
                            } else {
                                if (player.baovetaikhoan) {
                                    player.baovetaikhoan = false;
                                    Service.gI().sendThongBao(player, "Chức năng bảo vệ tài khoản đang tắt");
                                } else {
                                    player.baovetaikhoan = true;
                                    Service.gI().sendThongBao(player, "Tài khoản đang được bảo vệ");
                                }
                            }
                        }
                    }
                    case ConstNpc.UP_TOP_ITEM -> {
                        if (select == 0) {
                            ConsignShopService.gI().confirmUpTop(player, player.idMark.getIdItemUpTop());
                        }
                    }
                    case ConstNpc.RUONG_GO -> {
                        int i = player.indexWoodChest;
                        if (i < 0) {
                            return;
                        }
                        Item itemWoodChest = player.itemsWoodChest.get(i);
                        player.indexWoodChest--;
                        String info = "|1|" + itemWoodChest.template.name;
                        String info2 = "\n|2|";
                        if (!itemWoodChest.itemOptions.isEmpty()) {
                            for (Item.ItemOption io : itemWoodChest.itemOptions) {
                                if (io.optionTemplate.id != 102 && io.optionTemplate.id != 73) {
                                    info2 += io.getOptionString() + "\n";
                                }
                            }
                        }
                        info = (info2.length() > "\n|2|".length() ? (info + info2).trim() : info.trim()) + "\n|0|" + itemWoodChest.template.description;
                        NpcService.gI().createMenuConMeo(player, ConstNpc.RUONG_GO, -1, "Bạn nhận được\n"
                                + info.trim(), "OK" + (i > 0 ? " [" + i + "]" : ""));
                    }
                    case ConstNpc.MENU_XUONG_TANG_DUOI -> {
                        if (player.fightMabu.pointMabu >= player.fightMabu.POINT_MAX && player.zone.map.mapId != 120) {
                            ChangeMapService.gI().changeMap(player, player.zone.map.mapIdNextMabu((short) player.zone.map.mapId), -1, -1, 100);
                        }
                    }
                }
            }
        };
    }

    /** Opens the admin pet/egg grant menu for the specified target player. */
    public static void openAdminTargetPetMenu(Player admin, Player target) {
        if (admin == null || !admin.isAdmin()) {
            if (admin != null) {
                Service.gI().sendThongBao(admin, "Không đủ quyền hạn!");
            }
            return;
        }
        if (target == null || target.beforeDispose || target.nPoint == null) {
            Service.gI().sendThongBao(admin, "Người chơi không tồn tại hoặc đang offline");
            return;
        }
        String petSummary = target.pet == null
                ? "Đệ hiện tại: chưa có"
                : "Đệ hiện tại: " + target.pet.name.replace("$", "") + " ("
                        + PetService.getPetTypeDisplayName(target.pet.typePet) + ")";
        String eggSummary = target.mabuEgg == null ? "Trứng Mabư: chưa có" : "Trứng Mabư: đang ấp";
        NpcService.gI().createMenuConMeo(admin, ConstNpc.MENU_ADMIN_TARGET_PET, -1,
                "|0|Cấp đệ tử / trứng cho " + target.name + "\n" + petSummary + " | " + eggSummary,
                new String[]{
                    "Đệ tử\nthường", "Đệ tử\nMabư", "Đệ tử\nBeerus",
                    "Đệ tử\nBlack Goku", "Xem thêm\nđệ tử", "Đóng"
                },
                target);
    }

    private static void openAdminPetMenu(Player admin) {
        String petSummary = admin.pet == null
                ? "Hiện tại: chưa có đệ tử"
                : "Hiện tại: " + admin.pet.name.replace("$", "") + " ("
                        + PetService.getPetTypeDisplayName(admin.pet.typePet) + ")";
        NpcService.gI().createMenuConMeo(admin, ConstNpc.MENU_ADMIN_PET, -1,
                "|0|Chọn loại đệ tử muốn nhận\n" + petSummary,
                "Đệ tử\nthường", "Đệ tử\nMabư", "Đệ tử\nBeerus",
                "Đệ tử\nBlack Goku", "Xem thêm\nđệ tử", "Đóng");
    }

    private static void openAdminPetMoreMenu(Player admin) {
        String petSummary = admin.pet == null
                ? "Hiện tại: chưa có đệ tử"
                : "Hiện tại: " + admin.pet.name.replace("$", "") + " ("
                        + PetService.getPetTypeDisplayName(admin.pet.typePet) + ")";
        NpcService.gI().createMenuConMeo(admin, ConstNpc.MENU_ADMIN_PET_MORE, -1,
                "|0|Các đệ tử cấp cao\n" + petSummary,
                "Black Goku\nRose", "Vô Cực\nHắc Thần", "Quay lại", "Đóng");
    }

    private static void openAdminTargetPetMoreMenu(Player admin, Player target) {
        if (admin == null || !admin.isAdmin()) {
            if (admin != null) {
                Service.gI().sendThongBao(admin, "Không đủ quyền hạn!");
            }
            return;
        }
        if (target == null || target.beforeDispose || target.nPoint == null) {
            Service.gI().sendThongBao(admin, "Người chơi không tồn tại hoặc đang offline");
            return;
        }
        String petSummary = target.pet == null
                ? "Đệ hiện tại: chưa có"
                : "Đệ hiện tại: " + target.pet.name.replace("$", "") + " ("
                        + PetService.getPetTypeDisplayName(target.pet.typePet) + ")";
        String eggSummary = target.mabuEgg == null ? "Trứng Mabư: chưa có" : "Trứng Mabư: đang ấp";
        NpcService.gI().createMenuConMeo(admin, ConstNpc.MENU_ADMIN_TARGET_PET_MORE, -1,
                "|0|Cấp đệ tử / trứng cho " + target.name + "\n" + petSummary + " | " + eggSummary,
                new String[]{
                    "Black Goku\nRose", "Vô Cực\nHắc Thần", "Phát Trứng\nMabư",
                    "Quay lại", "Đóng"
                },
                target);
    }

}
