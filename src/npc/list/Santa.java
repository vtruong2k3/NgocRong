package npc.list;

/*
 * @Author Coder: Nguyễn Tấn Tài
 * @Description: Ngọc Rồng Kiwi - Máy Chủ Chuẩn Teamobi 2025
 * @Group Zalo: https://zalo.me/g/toiyeuvietnam2025
 */
import consts.ConstMap;
import consts.ConstNpc;
import item.Item;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import npc.Npc;
import map.Service.ChangeMapService;
import player.Player;
import shop.ShopService;
import services.func.Input;
import player.Service.InventoryService;

public class Santa extends Npc {

    private static final int MINE_SANTA_X = 300;
    private static final int MINE_FLOOR_Y = 168;
    private static final int MINE_ENTRY_X = MINE_SANTA_X + 48;

    public Santa(int mapId, int status, int cx, int cy, int tempId, int avartar) {
        super(mapId, status, cx, cy, tempId, avartar);
        // DB cũ đặt Santa dưới sàn một ô. Không thay tọa độ riêng của các máy chủ khác.
        if (mapId == ConstMap.MAP_MO_DA_MAI && cx == 120 && cy == 192
                && map != null && map.tileId == 31 && map.bgId == 18 && map.type == ConstMap.MAP_NORMAL
                && "Mỏ Đá".equals(map.mapName)) {
            this.cx = MINE_SANTA_X;
            this.cy = MINE_FLOOR_Y;
        }
    }

    @Override
    public void openBaseMenu(Player player) {
        if (canOpenNpc(player)) {
            if (this.mapId == ConstMap.MAP_MO_DA_MAI) {
                createOtherMenu(player, ConstNpc.BASE_MENU,
                        "Đây là Mỏ Đá. Muốn về chỗ Santa không?", new String[]{"Về Santa"});
                return;
            }

            Item pGG = InventoryService.gI().findItem(player.inventory.itemsBag, 459);
            int soLuong = 0;
            if (pGG != null) {
                soLuong = pGG.quantity;
            }
            List<String> menu = new ArrayList<>(Arrays.asList(
                    "Cửa hàng",
                    "Mở rộng\nHành trang\nRương đồ",
                    "Nhập mã\nquà tặng",
                    "Cửa hàng\nHạn sử dụng",
                    "Tiệm\nHớt tóc",
                    "Danh\nhiệu",
                    "Shop Vip"
            ));

            if (soLuong >= 1) {
                menu.add(1, "Giảm giá\n80%");
            }
            if (this.mapId == 5 || this.mapId == 13 || this.mapId == 20) {
                menu.add("Mỏ Đá");
            }

            String[] menus = menu.toArray(new String[0]);

            createOtherMenu(player, ConstNpc.BASE_MENU,
                    "Xin chào, ta có một số vật phẩm đặc biệt cậu có muốn xem không?", menus);
        }

    }

    @Override
    public void confirmMenu(Player player, int select) {
        if (canOpenNpc(player)) {
            Item pGG = InventoryService.gI().findItem(player.inventory.itemsBag, 459);
            int soLuong = 0;
            if (pGG != null) {
                soLuong = pGG.quantity;
            }

            if (this.mapId == ConstMap.MAP_MO_DA_MAI && player.idMark.isBaseMenu()) {
                if (select == 0) {
                    ChangeMapService.gI().changeMapNonSpaceship(player, 5, 984, 408);
                }
                return;
            }

            if (this.mapId == 5 || this.mapId == 13 || this.mapId == 20) {
                if (player.idMark.isBaseMenu()) {
                    if (soLuong >= 1 && select == 1) {
                        ShopService.gI().opendShop(player, "SANTA_GIAM_GIA", false);
                        return;
                    }
                    int menuOption = select;
                    if (soLuong >= 1 && select > 1) {
                        menuOption--;
                    }
                    switch (menuOption) {
                        case 0 -> ShopService.gI().opendShop(player, "SANTA", false);
                        case 1 -> ShopService.gI().opendShop(player, "SANTA_MO_RONG_HANH_TRANG", false);
                        case 2 -> Input.gI().createFormGiftCode(player);
                        case 3 -> ShopService.gI().opendShop(player, "SANTA_HAN_SU_DUNG", false);
                        case 4 -> ShopService.gI().opendShop(player, "SANTA_HEAD", false);
                        case 5 -> ShopService.gI().opendShop(player, "SANTA_DANH_HIEU", false);
                        case 6 -> ShopService.gI().opendShop(player, "SHOP_VIP", false);
                        case 7 -> ChangeMapService.gI().changeMapNonSpaceship(
                                player, ConstMap.MAP_MO_DA_MAI, MINE_ENTRY_X, MINE_FLOOR_Y);
                    }
                }
            }
        }
    }
}
