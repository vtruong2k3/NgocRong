package map;

/*
 * @Author Coder: Nguyễn Tấn Tài
 * @Description: Ngọc Rồng Kiwi - Máy Chủ Chuẩn Teamobi 2025
 * @Group Zalo: https://zalo.me/g/toiyeuvietnam2025
 */
import consts.ConstTask;
import data.MapAssetCache;
import data.MapAssetCache.AssetType;
import boss.Boss;
import boss.BossID;
import item.Item;
import mob.Mob;
import npc.Npc;
import map.Service.NpcManager;
import player.Player;
import network.Message;
import boss.Training.TrainingBoss;
import consts.ConstMob;
import map.Service.ItemMapService;
import services.ItemService;
import map.Service.MapService;
import player.Service.PlayerService;
import services.Service;
import services.TaskService;
import player.Service.InventoryService;
import utils.FileIO;
import utils.Logger;
import utils.Util;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import npc.NonInteractiveNPC;
import server.PlayerUpdateCoordinator;

public class Zone {

    public static final byte PLAYERS_TIEU_CHUAN_TRONG_MAP = 7;

    public int countItemAppeaerd = 0;

    public Map map;
    public int zoneId;
    public int maxPlayer;
    public int shenronType = -1;

    private final Object membershipLock = new Object();
    private final List<Player> nonInteractiveNPCs; //npc
    private final List<Player> humanoids; //player, boss, pet
    private final List<Player> notBosses; //player, pet
    private final List<Player> players; //player
    private final List<Player> bosses; //boss
    private final List<Player> pets; //pet

    public final List<Mob> mobs;
    public final List<ItemMap> items;

    public long lastTimeDropBlackBall;
    public boolean finishBlackBallWar;
    public boolean finishMapMaBu;

    public boolean isbulon1Alive = true;
    public boolean isbulon2Alive = true;
    public boolean isTUTAlive = true;
    public boolean isGoldenFriezaAlive;

    public boolean isCompeting;
    public String rankName1;
    public String rankName2;
    public int rank1;
    public int rank2;

    public List<TrapMap> trapMaps;
    public List<MaBuHold> maBuHolds;

    @Setter
    @Getter
    public Player Npc;

    public boolean isFullPlayer() {
        synchronized (this.membershipLock) {
            return this.players.size() >= this.maxPlayer;
        }
    }

    public List<Player> getNonInteractiveNPCs() {
        synchronized (this.membershipLock) {
            return new ArrayList<>(this.nonInteractiveNPCs);
        }
    }

    public List<Player> getHumanoids() {
        synchronized (this.membershipLock) {
            return new ArrayList<>(this.humanoids);
        }
    }

    public List<Player> getNotBosses() {
        synchronized (this.membershipLock) {
            return new ArrayList<>(this.notBosses);
        }
    }

    public List<Player> getPlayers() {
        synchronized (this.membershipLock) {
            return new ArrayList<>(this.players);
        }
    }

    public List<Player> getBosses() {
        synchronized (this.membershipLock) {
            return new ArrayList<>(this.bosses);
        }
    }

    public List<Player> getPets() {
        synchronized (this.membershipLock) {
            return new ArrayList<>(this.pets);
        }
    }

    private void udMob() {
        for (int i = this.mobs.size() - 1; i >= 0; i--) {
            try {
                mobs.get(i).update();
            } catch (Exception e) {
                Logger.logException(Zone.class, e, "Lỗi update mobs");
            }
        }
    }

    public record ZoneTickResult(int playerUpdates, int npcUpdates) {
    }

    private int udNonInteractiveNPC(PlayerUpdateCoordinator coordinator, long tickId) {
        List<Player> snapshot = getNonInteractiveNPCs();
        if (snapshot.isEmpty()) {
            return 0;
        }
        int updated = 0;
        try {
            for (int i = snapshot.size() - 1; i >= 0; i--) {
                Player pl = snapshot.get(i);
                if (pl != null && pl.zone != null) {
                    if (coordinator.updatePlayerInTick(pl, tickId, PlayerUpdateCoordinator.UpdateSource.NON_INTERACTIVE_NPC)) {
                        updated++;
                    }
                }
            }
        } catch (Exception e) {
            Logger.logException(Zone.class, e, "Lỗi update npcs");
        }
        return updated;
    }

    private void udItem() {
        List<ItemMap> snapshot;
        synchronized (this.items) {
            if (this.items.isEmpty()) {
                return;
            }
            snapshot = new ArrayList<>(this.items);
        }
        try {
            for (int i = snapshot.size() - 1; i >= 0; i--) {
                try {
                    ItemMap item = snapshot.get(i);
                    if (item != null && item.itemTemplate != null) {
                        item.update();
                    } else {
                        synchronized (this.items) {
                            this.items.remove(item);
                        }
                    }
                } catch (Exception e) {
                    Logger.logException(Zone.class, e, "Lỗi item");
                }
            }
        } catch (Exception e) {
            Logger.logException(Zone.class, e, "Lỗi update items");
        }
    }

    public void update() {
        updateTick(PlayerUpdateCoordinator.DEFAULT, PlayerUpdateCoordinator.DEFAULT.nextTickId());
    }

    public ZoneTickResult updateTick(PlayerUpdateCoordinator coordinator, long tickId) {
        PlayerUpdateCoordinator activeCoordinator = coordinator != null ? coordinator : PlayerUpdateCoordinator.DEFAULT;
        udMob();
        udItem();
        int playerUpdates = udPlayer(activeCoordinator, tickId);
        int npcUpdates = udNonInteractiveNPC(activeCoordinator, tickId);
        return new ZoneTickResult(playerUpdates, npcUpdates);
    }

    public Zone(Map map, int zoneId, int maxPlayer) {
        this.map = map;
        this.zoneId = zoneId;
        this.maxPlayer = maxPlayer;
        this.nonInteractiveNPCs = new ArrayList<>();
        this.humanoids = new ArrayList<>();
        this.notBosses = new ArrayList<>();
        this.players = new ArrayList<>();
        this.bosses = new ArrayList<>();
        this.pets = new ArrayList<>();
        this.mobs = new ArrayList<>();
        this.items = new ArrayList<>();
        this.trapMaps = new ArrayList<>();
        this.maBuHolds = new ArrayList<>();
    }

    public int getNumOfPlayers() {
        synchronized (this.membershipLock) {
            return this.players.size();
        }
    }

    public int getNumOfBosses() {
        synchronized (this.membershipLock) {
            return this.bosses.size();
        }
    }

    public boolean isBossCanJoin(Boss boss) {
        if (boss == null) {
            return false;
        }
        synchronized (this.membershipLock) {
            for (Player b : this.bosses) {
                if (b != null && b.id == boss.id) {
                    return false;
                }
            }
            return true;
        }
    }

    public void addPlayer(Player player) {
        if (player == null) {
            return;
        }
        synchronized (this.membershipLock) {
            if (!this.humanoids.contains(player)) {
                this.humanoids.add(player);
            }

            if (player instanceof NonInteractiveNPC) {
                if (!this.nonInteractiveNPCs.contains(player)) {
                    this.nonInteractiveNPCs.add(player);
                }
            }

            if (!player.isBoss && !player.isNewPet && !(player instanceof NonInteractiveNPC)) {
                if (!this.notBosses.contains(player)) {
                    this.notBosses.add(player);
                }
            }

            if (!player.isBoss && !player.isNewPet && !player.isPet && !(player instanceof NonInteractiveNPC)) {
                if (!this.players.contains(player)) {
                    this.players.add(player);
                }
            }

            if (player.isBoss && !this.bosses.contains(player)) {
                this.bosses.add(player);
            }
            if ((player.isPet || player.isNewPet) && !this.pets.contains(player)) {
                this.pets.add(player);
            }
        }
    }

    private int udPlayer(PlayerUpdateCoordinator coordinator, long tickId) {
        List<Player> snapshot = getNotBosses();
        if (snapshot.isEmpty()) {
            return 0;
        }
        int updated = 0;
        for (int i = snapshot.size() - 1; i >= 0; i--) {
            Player pl = snapshot.get(i);
            if (pl != null && !pl.isPet && !pl.isNewPet) {
                if (coordinator.updatePlayerInTick(pl, tickId, PlayerUpdateCoordinator.UpdateSource.ZONE)) {
                    updated++;
                }
            }
        }
        return updated;
    }

    public void removePlayer(Player player) {
        if (player == null) {
            return;
        }
        synchronized (this.membershipLock) {
            this.nonInteractiveNPCs.remove(player);
            this.humanoids.remove(player);
            this.notBosses.remove(player);
            this.players.remove(player);
            this.bosses.remove(player);
            this.pets.remove(player);
        }
    }

    public ItemMap getItemMapByItemMapId(int itemId) {
        synchronized (this.items) {
            for (ItemMap item : this.items) {
                if (item != null && item.itemMapId == itemId) {
                    return item;
                }
            }
            return null;
        }
    }

    public ItemMap getItemMapByTempId(int tempId) {
        synchronized (this.items) {
            for (ItemMap item : this.items) {
                if (item != null && item.itemTemplate != null && item.itemTemplate.id == tempId) {
                    return item;
                }
            }
            return null;
        }
    }

    public List<ItemMap> getItemMapsForPlayer(Player player) {
        List<ItemMap> list = new ArrayList<>();
        synchronized (this.items) {
            for (ItemMap item : items) {
                if (item == null || item.itemTemplate == null) {
                    continue;
                }
                if (item.itemTemplate.id == 78) {
                    if (TaskService.gI().getIdTask(player) != ConstTask.TASK_3_1) {
                        continue;
                    }
                }
                if (item.itemTemplate.id == 74) {
                    if (TaskService.gI().getIdTask(player) < ConstTask.TASK_3_0) {
                        continue;
                    }
                }
                if (item.itemTemplate.id == 726 && item.playerId != player.id) {
                    continue;
                }
                list.add(item);
            }
        }
        return list;
    }

    public Player getPlayerInMap(long idPlayer) {
        synchronized (this.membershipLock) {
            for (Player pl : humanoids) {
                if (pl != null && pl.id == idPlayer) {
                    return pl;
                }
            }
            return null;
        }
    }

    public Player getPlayerInMapOffline(Player player, long idPlayer) {
        synchronized (this.membershipLock) {
            for (Player pl : bosses) {
                if (pl != null && pl.id == idPlayer && pl instanceof TrainingBoss && ((TrainingBoss) pl).playerAtt.equals(player)) {
                    return pl;
                }
            }
            return null;
        }
    }

    public void pickItem(Player player, int itemMapId) {
        if (player == null || player.inventory == null) {
            return;
        }
        ItemMap itemMap = getItemMapByItemMapId(itemMapId);
        if (itemMap == null || itemMap.isPickedUp) {
            return;
        }
        synchronized (itemMap) {
            if (itemMap.isPickedUp || itemMap.itemTemplate == null) {
                return;
            }
            synchronized (this.items) {
                if (!this.items.contains(itemMap)) {
                    return;
                }
            }
            if (itemMap.itemTemplate.type == 22) {
                return;
            }
            int playerId = Math.abs(itemMap.playerId > 100_000_000 ? 1_000_000_000 - (int) itemMap.playerId : (int) itemMap.playerId);
            if (playerId != player.id && itemMap.playerId != player.id && itemMap.playerId != -1) {
                Service.gI().sendThongBao(player, "Không thể nhặt vật phẩm của người khác");
                return;
            }
            Item item = ItemService.gI().createItemFromItemMap(itemMap);
            if (item.template.id == 648 && !InventoryService.gI().findItemTatVoGiangSinh(player)) {
                Service.gI().sendThongBao(player, "Cần thêm Tất,vớ giáng sinh");
                return;
            }
            boolean isReusableMapItem = (this.map.mapId >= 21 && this.map.mapId <= 23 && itemMap.itemTemplate.id == 74)
                    || (this.map.mapId >= 42 && this.map.mapId <= 44 && itemMap.itemTemplate.id == 78);
            boolean added;
            synchronized (player.inventory) {
                added = InventoryService.gI().addItemBag(player, item);
                if (added) {
                    if (item.template.id == 648) {
                        Item tat = InventoryService.gI().findItemBag(player, 649);
                        if (tat != null) {
                            InventoryService.gI().subQuantityItemsBag(player, tat, 1);
                        }
                    }
                    if (!isReusableMapItem) {
                        itemMap.isPickedUp = true;
                        removeItemMap(itemMap);
                    }
                }
            }
            if (!added) {
                if (!ItemMapService.gI().isBlackBall(item.template.id) && !ItemMapService.gI().isNamecBall(item.template.id) && !ItemMapService.gI().isNamecBallStone(item.template.id)) {
                    Service.gI().sendThongBao(player, "Hành trang không còn chỗ trống, không thể nhặt thêm");
                }
                return;
            }
            int itemType = item.template.type;
            Message msg;
            try {
                msg = new Message(-20);
                msg.writer().writeShort(itemMapId);
                switch (itemType) {
                    case 9, 10, 34 -> {
                        msg.writer().writeUTF(item.quantity > Short.MAX_VALUE ? "Bạn vừa nhận được " + Util.formatNumber(item.quantity) + " " + item.template.name : "");
                        PlayerService.gI().sendInfoHpMpMoney(player);
                    }
                    default -> {
                        switch (item.template.id) {
                            case 73 ->
                                msg.writer().writeUTF("");
                            case 74 ->
                                msg.writer().writeUTF("Bạn mới vừa ăn " + item.template.name);
                            case 78 ->
                                msg.writer().writeUTF("Wow, một cậu bé dễ thương!");
                            default -> {
                                if (item.template.type >= 0 && item.template.type < 5) {
                                    msg.writer().writeUTF("Bạn nhận được " + item.template.name);
                                }
                                InventoryService.gI().sendItemBags(player);
                            }
                        }
                    }
                }
                msg.writer().writeShort(item.quantity > Short.MAX_VALUE ? 9999 : item.quantity);
                player.sendMessage(msg);
                msg.cleanup();
                Service.gI().sendToAntherMePickItem(player, itemMapId);
            } catch (Exception e) {
                Logger.logException(Zone.class, e);
            }
            TaskService.gI().checkDoneTaskPickItem(player, itemMap);
            TaskService.gI().checkDoneSideTaskPickItem(player, itemMap);
            TaskService.gI().checkDoneClanTaskPickItem(player, itemMap);
        }
    }

    public void addItem(ItemMap itemMap) {
        if (itemMap != null) {
            synchronized (this.items) {
                if (!items.contains(itemMap)) {
                    items.add(0, itemMap);
                }
            }
        }
    }

    public void removeItemMap(ItemMap itemMap) {
        synchronized (this.items) {
            this.items.remove(itemMap);
        }
    }

    public Player getRandomPlayerInMap() {
        List<Player> plNotVoHinh = new ArrayList<>();
        for (Player pl : getNotBosses()) {
            if (pl != null && (pl.effectSkin == null || !pl.effectSkin.isVoHinh) && pl.maBuHold == null && !pl.isMabuHold) {
                plNotVoHinh.add(pl);
            }
        }

        if (!plNotVoHinh.isEmpty()) {
            return plNotVoHinh.get(Util.nextInt(0, plNotVoHinh.size() - 1));
        }

        return null;
    }

    public void load_Me_To_Another(Player player) { //load thông tin người chơi cho những người chơi khác
        try {
            if (player != null && player.zone != null) {
                List<Player> snapshot = getPlayers();
                if (MapService.gI().isMapOffline(this.map.mapId)) {
                    //Load boss
                    if (player instanceof TrainingBoss || player instanceof NonInteractiveNPC) {
                        for (int i = snapshot.size() - 1; i >= 0; i--) {
                            Player pl = snapshot.get(i);
                            if (pl != null && !player.equals(pl) && (player instanceof NonInteractiveNPC || ((TrainingBoss) player).playerAtt.equals(pl))) {
                                infoPlayer(pl, player);
                            }
                        }
                    }
                } else {
                    for (int i = snapshot.size() - 1; i >= 0; i--) {
                        Player pl = snapshot.get(i);
                        if (pl != null && !player.equals(pl)) {
                            infoPlayer(pl, player);
                        }
                    }
                }
            }
        } catch (Exception e) {
            Logger.logException(MapService.class, e);
        }
    }

    public void load_Another_To_Me(Player player) { //load những player trong map và gửi cho player vào map
        try {
            List<Player> snapshot = getHumanoids();
            if (MapService.gI().isMapOffline(this.map.mapId)) {
                //Load boss
                for (int i = snapshot.size() - 1; i >= 0; i--) {
                    Player pl = snapshot.get(i);
                    if (pl != null && (pl instanceof NonInteractiveNPC
                            || pl instanceof TrainingBoss && ((TrainingBoss) pl).playerAtt.equals(player))) {
                        infoPlayer(player, pl);
                    }
                }
            } else {
                for (int i = snapshot.size() - 1; i >= 0; i--) {
                    Player pl = snapshot.get(i);
                    if (pl != null && !player.equals(pl)) {
                        infoPlayer(player, pl);
                    }
                }
            }
        } catch (Exception e) {
            Logger.logException(MapService.class, e);
        }
    }

    public void loadBoss(Boss boss) {
        try {
            List<Player> snapshot = getBosses();
            if (MapService.gI().isMapOffline(this.map.mapId)) {
                //Load boss
                for (Player pl : snapshot) {
                    if (pl != null && !boss.equals(pl) && !pl.isPl() && !pl.isPet && !pl.isNewPet) {
                        infoPlayer(boss, pl);
                        infoPlayer(pl, boss);
                    }
                }
            } else {
                for (Player pl : snapshot) {
                    if (pl != null && !boss.equals(pl)) {
                        infoPlayer(boss, pl);
                        infoPlayer(pl, boss);
                    }
                }
            }
        } catch (Exception e) {
            Logger.logException(MapService.class, e);
        }
    }

    private void infoPlayer(Player plReceive, Player plInfo) {
        Message msg;
        try {
            msg = new Message(-5);
            msg.writer().writeInt((int) plInfo.id);
            if (plInfo.clan != null) {
                msg.writer().writeInt(plInfo.clan.id);
            } else if (plInfo.isBoss && (plInfo.id == BossID.MABU || plInfo.id == BossID.SUPERBU)) {
                msg.writer().writeInt(-100);
            } else if (plInfo.isCopy) {
                msg.writer().writeInt(-2);
            } else {
                msg.writer().writeInt(-1);
            }
            msg.writer().writeByte(Service.gI().getCurrLevel(plInfo));
            msg.writer().writeBoolean(false);
            msg.writer().writeByte(plInfo.typePk);
            msg.writer().writeByte(plInfo.gender);
            msg.writer().writeByte(plInfo.gender);
            msg.writer().writeShort(plInfo.getHead());
            msg.writer().writeUTF(Service.gI().name(plInfo));
            msg.writer().writeInt(plInfo.nPoint.hp);
            msg.writer().writeInt(plInfo.nPoint.hpMax);
            msg.writer().writeShort(plInfo.getBody());
            msg.writer().writeShort(plInfo.getLeg());
            int flagbag = plInfo.getFlagBag();
            if (plReceive.isPl() && plReceive.getSession() != null && plReceive.getSession().version >= 228) {
                switch (flagbag) {
                    case 83:
                        flagbag = 205;
                        break;
                }
            }
            msg.writer().writeByte(flagbag); //bag
            msg.writer().writeByte(-1);
            msg.writer().writeShort(plInfo.location.x);
            msg.writer().writeShort(plInfo.location.y);
            msg.writer().writeShort(0); // effbuffhp
            msg.writer().writeShort(0); // effbuffmp

            msg.writer().writeByte(0); // num eff

            //byte templateId, int timeStart, int timeLenght, short param
            msg.writer().writeByte(plInfo.idMark.getIdSpaceShip());

            msg.writer().writeByte(plInfo.effectSkill != null && plInfo.effectSkill.isMonkey ? 1 : 0);
            msg.writer().writeShort(plInfo.getMount());
            msg.writer().writeByte(plInfo.cFlag);

            msg.writer().writeByte(0);
            msg.writer().writeShort(plInfo.getAura()); //idauraeff
            msg.writer().writeByte(plInfo.getEffFront()); //seteff
            msg.writer().writeShort(plInfo.getHat()); //id hat

            plReceive.sendMessage(msg);
            msg.cleanup();
        } catch (Exception e) {
            e.printStackTrace();
        }
        Service.gI().sendFlagPlayerToMe(plReceive, plInfo);
        try {
            if (plInfo.isPl()) {
                if (plInfo.effectSkill != null && plInfo.effectSkill.isChibi) {
                    Service.gI().sendChibiFollowToMe(plReceive, plInfo);
                }
            }
        } catch (Exception e) {
    }

        try {
            if (plInfo.isDie()) {
                msg = new Message(-8);
                msg.writer().writeInt((int) plInfo.id);
                msg.writer().writeByte(0);
                msg.writer().writeShort(plInfo.location.x);
                msg.writer().writeShort(plInfo.location.y);
                plReceive.sendMessage(msg);
                msg.cleanup();
            }
        } catch (Exception e) {

        }
    }

    public void mapInfo(Player pl) {
        Message msg;
        try {
            msg = new Message(-24);
            msg.writer().writeByte(this.map.mapId);
            msg.writer().writeByte(this.map.planetId);
            msg.writer().writeByte(this.map.tileId);
            msg.writer().writeByte(this.map.bgId);
            msg.writer().writeByte(this.map.type);
            msg.writer().writeUTF(this.map.mapName);
            msg.writer().writeByte(this.zoneId);

            msg.writer().writeShort(pl.location.x);
            msg.writer().writeShort(pl.location.y);

            // waypoint
            try {
                List<WayPoint> wayPoints = this.map.wayPoints;
                msg.writer().writeByte(wayPoints.size());
                for (WayPoint wp : wayPoints) {
                    msg.writer().writeShort(wp.minX);
                    msg.writer().writeShort(wp.minY);
                    msg.writer().writeShort(wp.maxX);
                    msg.writer().writeShort(wp.maxY);
                    msg.writer().writeBoolean(wp.isEnter);
                    msg.writer().writeBoolean(wp.isOffline);
                    msg.writer().writeUTF(wp.name);
                }
            } catch (Exception e) {
                msg.writer().writeByte(0);
            }

            // mob
            try {
                List<Mob> mobs = new ArrayList<>();
                for (Mob mob : this.mobs) {
                    if (mob.isBigBoss() && mob.tempId != 70 && mob.isDie()) {
                        continue;
                    }
                    mobs.add(mob);
                }
                msg.writer().writeByte(mobs.size());
                for (Mob mob : mobs) {
                    msg.writer().writeBoolean(false); //is disable
                    msg.writer().writeBoolean(false); //is dont move
                    msg.writer().writeBoolean(false); //is fire
                    msg.writer().writeBoolean(false); //is ice
                    msg.writer().writeBoolean(false); //is wind
                    msg.writer().writeByte(mob.tempId);
                    msg.writer().writeByte(0); // sys
                    msg.writer().writeInt(mob.point.gethp());
                    msg.writer().writeByte(mob.level);
                    msg.writer().writeInt((mob.point.getHpFull()));
                    msg.writer().writeShort(mob.location.x);
                    msg.writer().writeShort(mob.location.y);
                    msg.writer().writeByte(mob.status);
                    msg.writer().writeByte(mob.lvMob);
                    msg.writer().writeBoolean(mob.tempId == ConstMob.GAU_TUONG_CUOP || mob.tempId >= ConstMob.VOI_CHIN_NGA && mob.tempId <= ConstMob.PIANO); //is bigboss
                }
            } catch (Exception e) {
                msg.writer().writeByte(0);
            }

            msg.writer().writeByte(0);

            // npc
            try {
                List<Npc> npcs = NpcManager.getNpcsByMapPlayer(pl);
                msg.writer().writeByte(npcs.size());
                for (Npc npc : npcs) {
                    msg.writer().writeByte(npc.status);
                    msg.writer().writeShort(npc.cx);
                    msg.writer().writeShort(npc.cy);
                    msg.writer().writeByte(npc.tempId);
                    msg.writer().writeShort(npc.avartar);
                }
            } catch (Exception e) {
                msg.writer().writeByte(0);
            }

            // item
            try {
                List<ItemMap> itemsMap = this.getItemMapsForPlayer(pl);
                msg.writer().writeByte(itemsMap.size());
                for (ItemMap it : itemsMap) {
                    msg.writer().writeShort(it.itemMapId);
                    msg.writer().writeShort(it.itemTemplate.id);
                    msg.writer().writeShort(it.x);
                    msg.writer().writeShort(it.y);
                    msg.writer().writeInt((int) it.playerId);
                }
            } catch (Exception e) {
                msg.writer().writeByte(0);
            }

            // bg item
            try {
                MapAssetCache.DEFAULT.writeAssetOrZero(AssetType.ITEM_BG, this.map.mapId, msg.writer());
            } catch (Exception e) {
                msg.writer().writeShort(0);
            }

            // eff item
            try {
                MapAssetCache.DEFAULT.writeAssetOrZero(AssetType.EFF_MAP, this.map.mapId, msg.writer());
            } catch (Exception e) {
                msg.writer().writeShort(0);
            }

            msg.writer().writeByte(this.map.bgType);
            msg.writer().writeByte(pl.idMark.getIdSpaceShip());
            msg.writer().writeByte(this.map.mapId == 148 ? 1 : 0);
            pl.sendMessage(msg);

            msg.cleanup();

        } catch (Exception e) {
            Logger.logException(Service.class, e);
        }
    }

    public TrapMap isInTrap(Player player) {
        for (TrapMap trap : this.trapMaps) {
            if (player.location.x >= trap.x && player.location.x <= trap.x + trap.w
                    && player.location.y >= trap.y && player.location.y <= trap.y + trap.h) {
                return trap;
            }
        }
        return null;
    }

    public void sendBigBoss(Player player) {
        if (player == null) {
            return;
        }
        for (Mob mob : this.mobs) {
            if (mob.tempId == ConstMob.HIRUDEGARN) {
                if (!mob.isDie()) {
                    if (mob.lvMob >= 1) {
                        Service.gI().sendBigBoss2(player, 6, mob);
                    }
                    if (mob.lvMob >= 2) {
                        Service.gI().sendBigBoss2(player, 5, mob);
                    }
                }
            } else if (mob.isDie() && mob.tempId == ConstMob.ROBOT_BAO_VE) {
                Service.gI().sendBigBoss(player, 6);
            } else if (mob.isDie() && mob.tempId == ConstMob.VUA_BACH_TUOC) {
                Service.gI().sendBigBoss(player, 7);
            }
        }
    }

    public MaBuHold getMaBuHold() {
        for (MaBuHold hold : MapService.gI().getMapById(128).zones.get(this.zoneId).maBuHolds) {
            if (hold.player == null) {
                return hold;
            }
        }
        return null;
    }

    public void setMaBuHold(int slot, int zoneId, Player player) {
        MapService.gI().getMapById(128).zones.get(zoneId).maBuHolds.set(slot, new MaBuHold(slot, player));
    }
    public boolean isKhongCoTrongTaiTrongKhu() {
        boolean kovao = true;
        for (Player pl : getPlayers()) {
            if (pl == null) {
                continue;
            }
            if (!pl.isPl()) {
                kovao = false;
                break;
            }
            if ((pl.zone.map.mapId >= 21 
                    && pl.zone.map.mapId <= 23) 
                    || pl.zone.map.mapId == 170 
                    || pl.zone.map.mapId == 153
                    || pl.zone.map.mapId == 52 
                    || pl.zone.map.mapId == 113
                    || pl.zone.map.mapId == 129
                    || MapService.gI().isMapDoanhTrai(pl.zone.map.mapId)
                    || MapService.gI().isMapBlackBallWar(pl.zone.map.mapId)
                    || MapService.gI().isMapBanDoKhoBau(pl.zone.map.mapId)
                    || MapService.gI().isMapPhoBan(pl.zone.map.mapId)
                    || MapService.gI().isMapMaBu(pl.zone.map.mapId)
                    || MapService.gI().isMapKhiGasHuyDiet(pl.zone.map.mapId)
                    || MapService.gI().isMapConDuongRanDoc(pl.zone.map.mapId)
                    || MapService.gI().isMapOffline(pl.zone.map.mapId)) {
                kovao = false;
            }
        }
        return kovao;
    }

}
