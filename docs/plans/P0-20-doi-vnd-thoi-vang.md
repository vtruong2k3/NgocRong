# P0-20 · Đổi VND lấy Thỏi vàng an toàn

Ngày lập 28/12/2026 · Trạng thái **Chờ kiểm thử client/DB thật** (đã sửa mã, đạt unit test)

## Mục tiêu và hiện trạng

Mục tiêu: mỗi lần đổi chỉ có hai kết quả. Hoặc trừ VND **và** Thỏi vàng đã nằm trong DB, hoặc không có gì thay đổi.

Đã đọc: `services/func/Input.java` (nhánh `TRADE_GOLD`, dòng 131–155), `database/PlayerDAO.java` (`subvnd` dòng 1145, `tryUpdatePlayer` dòng 324, `updateTradeInventory` dòng 980, `MuaThanhVien` dòng 1163), `player/Service/InventoryService.java` (`addItemBag`, `addItemList`), `services/ConsignShopService.java` (`copyBag`, mua hàng), `services/func/Trade.java` (xử lý lỗi DB), `data/JdbcTransaction.java`, `data/JdbcExecutor.java`. Bảng `account` và `player` đều là InnoDB.

Luồng hiện tại: kiểm tra `session.vnd` trong RAM → `PlayerDAO.subvnd` chạy `update account set vnd = vnd - ?` → **không đọc kết quả** → `addItemBag` → **không đọc kết quả** → báo thành công.

| # | Lỗi (đọc từ mã, chưa tái hiện khi chạy game) | Nguyên nhân |
|---|---|---|
| 1 | Trừ tiền lỗi nhưng vẫn nhận Thỏi vàng | `Input` bỏ qua giá trị `false` của `subvnd` |
| 2 | Mất tiền, không nhận gì, vẫn báo thành công | Bỏ qua giá trị `false` của `addItemBag`. Xảy ra khi túi đầy và không có chồng `457` **cùng option** để gộp (chồng có option 30 "không thể giao dịch" không gộp được với Thỏi vàng mới) |
| 3 | Server sập sau khi đổi thì mất tiền | VND ghi DB ngay, túi chỉ nằm trong RAM |
| 4 | Có thể âm số dư nếu web trừ tiền song song | Câu SQL không có `and vnd >= ?` |
| 5 | Nhập 10.999đ bị trừ 10.999đ, chỉ nhận 20 thỏi | `(cuantity1 / 1000) * 2` bỏ phần lẻ nhưng vẫn trừ đủ |

`subvnd` chỉ có một nơi gọi nên có thể xóa.

## Quyết định đã chốt (28/12/2026)

- **Số tiền không chẵn 1.000đ:** từ chối, yêu cầu nhập bội của 1.000đ. Không trừ tiền.

Giữ nguyên tỉ lệ 1.000đ = 2 Thỏi vàng, tối thiểu 10.000đ, tối đa 500.000đ.

## Phương án

Tách luồng đổi sang lớp `services/func/VndExchange`, ghi `account.vnd` và `player.items_bag` trong **một giao dịch DB**, RAM chỉ đổi sau khi commit. Đây là mẫu `Trade` và ký gửi đang dùng.

Thêm khóa ghi cho nhân vật, dùng chung với `P1-11`:

```java
// player/Player.java
/** Tuần tự hóa mọi lần ghi DB của nhân vật. Thứ tự khóa: monitor Player -> saveLock -> inventory. */
public final java.util.concurrent.locks.ReentrantLock saveLock = new java.util.concurrent.locks.ReentrantLock();
```

Lấy `saveLock` **trước** khi mượn kết nối DB, vì pool hiện chỉ có 1 kết nối.

`Trade` cũng phải lấy khóa này. Nó chạy trên luồng của người chơi bên kia và thay cả túi sau khi commit, nên nếu chạy song song với lần đổi thì một bên ghi đè bên kia.

| File | Thay đổi |
|---|---|
| `src/player/Player.java` | Thêm `saveLock` |
| `src/database/PlayerDAO.java` | `tryUpdatePlayer` lấy `saveLock` bên trong `synchronized (player)`, xóa `subvnd` |
| `src/services/func/Trade.java` | `acceptTrade` lấy `saveLock` của cả hai người |
| `src/services/func/VndExchange.java` | Mới |
| `src/services/func/Input.java` | Nhánh `TRADE_GOLD` gọi `VndExchange` |
| `test/TestSuite.java` | Thêm `testVndExchange` |

Không đổi schema, gói tin hay dữ liệu cũ. Quay lui bằng cách hoàn tác commit.

Rủi ro: khi giao dịch DB lỗi, không biết chắc server DB đã commit chưa. Cách xử lý giống `Trade`: đặt `skipDatabaseSaveAfterTradeFailure`, ngắt phiên, người chơi đăng nhập lại đọc trạng thái thật. Tiến độ chưa lưu của phiên đó bị mất cho tới khi có `P1-11`.

## Các bước triển khai

1. Viết `testVndExchange` theo bảng nghiệm thu, gọi từ `TestSuite.main`. Chạy `test/run-tests.ps1`, mong đợi lỗi biên dịch vì chưa có `VndExchange`.
2. Thêm `saveLock` và sửa `tryUpdatePlayer`:

```java
synchronized (player) {
    player.saveLock.lock();
    try {
        // toàn bộ thân hàm hiện tại (dòng 329-355), gồm cả dispose() của người chơi offline
    } finally {
        player.saveLock.unlock();
    }
}
```

   Trong `Trade.acceptTrade`, thay lời gọi `this.startTrade()` bên trong hai khối `synchronized` (dòng 439):

```java
firstLock.saveLock.lock();
try {
    secondLock.saveLock.lock();
    try {
        this.startTrade();
    } finally {
        secondLock.saveLock.unlock();
    }
} finally {
    firstLock.saveLock.unlock();
}
```

3. Tạo `VndExchange`:

```java
package services.func;

import consts.ConstItem;
import data.JdbcExecutor;
import data.JdbcTransaction;
import database.PlayerDAO;
import item.Item;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import network.MySession;
import player.Player;
import player.Service.InventoryService;
import services.ItemService;
import utils.Logger;

/** Đổi VND lấy Thỏi vàng trong một giao dịch DB. */
public final class VndExchange {

    public static final int MIN_VND = 10_000;
    public static final int MAX_VND = 500_000;
    public static final int STEP_VND = 1_000;
    public static final int BARS_PER_STEP = 2;

    public enum Result {
        SUCCESS, INVALID_AMOUNT, NOT_ACTIVED, NOT_ENOUGH_VND, BAG_FULL, UNAVAILABLE, DATABASE_ERROR
    }

    @FunctionalInterface
    public interface ConnectionSupplier {
        Connection get() throws Exception;
    }

    private static final class NotEnoughVnd extends Exception {
    }

    private VndExchange() {
    }

    public static Result exchange(Player player, int vnd, ConnectionSupplier connections) {
        if (player == null || player.inventory == null || player.getSession() == null) {
            return Result.UNAVAILABLE;
        }
        if (vnd < MIN_VND || vnd > MAX_VND || vnd % STEP_VND != 0) {
            return Result.INVALID_AMOUNT;
        }
        MySession session = player.getSession();
        if (!session.actived) {
            return Result.NOT_ACTIVED;
        }
        player.saveLock.lock();
        try {
            if (player.beforeDispose || player.skipDatabaseSaveAfterTradeFailure
                    || player.idMark == null || !player.idMark.isLoadedAllDataPlayer()) {
                return Result.UNAVAILABLE;
            }
            synchronized (player.inventory) {
                List<Item> bagAfter = copyBag(player.inventory.itemsBag);
                Item bars = ItemService.gI().createNewItem((short) ConstItem.THOI_VANG,
                        vnd / STEP_VND * BARS_PER_STEP);
                if (!InventoryService.gI().addItemList(bagAfter, bars)) {
                    return Result.BAG_FULL;
                }
                Connection con;
                try {
                    con = connections.get();
                } catch (Exception e) {
                    Logger.logException(VndExchange.class, e, "Không mở được kết nối đổi VND");
                    return Result.UNAVAILABLE;
                }
                try (con) {
                    JdbcTransaction.execute(con, tx -> {
                        int rows = JdbcExecutor.executeUpdate(tx,
                                "update account set vnd = vnd - ? where id = ? and vnd >= ?",
                                vnd, session.userId, vnd);
                        if (rows != 1) {
                            throw new NotEnoughVnd();
                        }
                        PlayerDAO.updateTradeInventory(tx, player, player.inventory.gold, bagAfter);
                        return null;
                    });
                } catch (NotEnoughVnd e) {
                    return Result.NOT_ENOUGH_VND;
                } catch (Exception e) {
                    Logger.logException(VndExchange.class, e, "Đổi VND lỗi, player=" + player.id);
                    player.skipDatabaseSaveAfterTradeFailure = true;
                    return Result.DATABASE_ERROR;
                }
                player.inventory.itemsBag = bagAfter;
                session.vnd -= vnd;
                return Result.SUCCESS;
            }
        } finally {
            player.saveLock.unlock();
        }
    }

    private static List<Item> copyBag(List<Item> source) {
        List<Item> copy = new ArrayList<>(source.size());
        for (Item item : source) {
            copy.add(item == null || !item.isNotNullItem()
                    ? ItemService.gI().createItemNull()
                    : ItemService.gI().copyItem(item));
        }
        return copy;
    }
}
```

4. Thay nhánh `TRADE_GOLD` trong `Input.doInput`:

```java
case TRADE_GOLD: {
    int amount;
    try {
        amount = Integer.parseInt(text[0].trim());
    } catch (NumberFormatException e) {
        Service.gI().sendThongBao(player, "Số tiền không hợp lệ");
        break;
    }
    VndExchange.Result result = VndExchange.exchange(player, amount, BlackGokuManager::getConnection);
    String message = switch (result) {
        case SUCCESS -> "Đã đổi thành công. Bạn nhận được "
                + amount / VndExchange.STEP_VND * VndExchange.BARS_PER_STEP + " Thỏi vàng.";
        case INVALID_AMOUNT -> "Nhập từ 10.000đ đến 500.000đ, là bội của 1.000đ";
        case NOT_ACTIVED -> "Vui lòng kích hoạt tài khoản!";
        case NOT_ENOUGH_VND -> "Số dư không đủ vui lòng nạp thêm!\n Web: NroBlackgoku.click";
        case BAG_FULL -> "Hành trang đã đầy, chưa trừ tiền";
        case UNAVAILABLE, DATABASE_ERROR -> "Chưa đổi được, vui lòng thử lại";
    };
    Service.gI().sendThongBao(player, message);
    if (result == VndExchange.Result.SUCCESS) {
        InventoryService.gI().sendItemBags(player);
    } else if (result == VndExchange.Result.DATABASE_ERROR) {
        Client.gI().kickSession(player.getSession());
    }
    break;
}
```

5. Xóa `PlayerDAO.subvnd`, chạy test, rồi `build.bat` trên bản sao tạm.
6. Viết `docs/doi-vnd.md` (tỉ lệ, điều kiện, cách đối soát khi người chơi báo mất tiền), cập nhật `CHANGELOG.md` và kế hoạch P0–P2.

## Tiêu chí nghiệm thu và kiểm thử

Test dùng JDBC giả bằng `Proxy` như `testTradePersistenceAtomicity`, session tạo bằng `new MySession(socket)`.

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| Đổi thành công | `vnd=50.000`, đổi `10.000` | `SUCCESS`, còn `40.000`, túi có 20 thỏi, đúng 1 commit gồm 2 câu update | `testVndExchange`: đạt | Đạt (unit) |
| Thiếu tiền trong DB | Câu update `account` trả 0 dòng | `NOT_ENOUGH_VND`, rollback, RAM nguyên, không ngắt phiên | Đạt: 0 commit, 1 rollback, VND và túi nguyên | Đạt (unit) |
| Ghi túi lỗi | Câu update `player` ném `SQLException` | `DATABASE_ERROR`, rollback, RAM nguyên, cờ bỏ lưu bật | Đạt: rollback, cờ `skipDatabaseSaveAfterTradeFailure` bật | Đạt (unit) |
| Không mở được kết nối | Supplier ném lỗi | `UNAVAILABLE`, không ngắt phiên | Đạt, VND nguyên, cờ bỏ lưu không bật | Đạt (unit) |
| Túi đầy | Không còn ô trống, chỉ có chồng `457` mang option 30 | `BAG_FULL`, supplier không được gọi | Đạt, không mượn kết nối | Đạt (unit) |
| Số tiền sai | `-1`, `0`, `9.999`, `10.500`, `500.001` | `INVALID_AMOUNT`, DB không bị gọi | Đạt cả 5 giá trị | Đạt (unit) |
| Chưa kích hoạt / đang thoát | `actived=false`; `beforeDispose=true` | `NOT_ACTIVED`; `UNAVAILABLE` | Đạt | Đạt (unit) |
| Hai lần đổi cùng lúc | Số dư `15.000`, hai luồng đổi `10.000` | Đúng một `SUCCESS`, số dư `5.000` | Đạt: 1 thành công, 1 `NOT_ENOUGH_VND`, DB khớp RAM, chỉ 20 thỏi | Đạt (unit) |
| Câu lệnh có điều kiện số dư | Đọc SQL thực thi | `update account set vnd = vnd - ? where id = ? and vnd >= ?` | Đạt | Đạt (unit) |
| Đổi VND khi đang chốt giao dịch | Giữ lần đổi ở câu update, cho người kia chốt giao dịch | Giao dịch chờ rồi bị từ chối vì túi đã đổi, không mất hay nhân đôi đồ | — | Chưa chạy (cần DB thật) |
| Client và DB thật | Đổi 10.000đ, đăng xuất, đăng nhập lại | `account.vnd` và Thỏi vàng khớp | — | Chưa chạy |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 28/12/2026 | Đọc mã và lập plan | Chưa sửa mã. Suite trước khi sửa: `PASS: 4826 assertions`, bỏ qua symlink trên Windows | Đã chốt từ chối số lẻ |
| 28/12/2026 | Triển khai `VndExchange`, `Player.saveLock`, sửa `Input`/`Trade`, xóa `PlayerDAO.subvnd` | `test/run-tests.ps1` đạt `PASS: 4868 assertions` (thêm 42), bỏ qua symlink trên Windows. `build.bat` trong bản sao tạm đạt, JAR 1.578.660 byte. Năm ca viết sai kỳ vọng trong lúc làm test đã sửa: fake trả sai số dòng, rollback thay vì commit, auto-commit được khôi phục, số thỏi cộng dồn, fake luôn trả 1 dòng ở ca đồng thời | Chờ kiểm thử client/DB thật và ca đổi VND xen giữa lúc chốt giao dịch |

## Trước khi đánh dấu Done

- [ ] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng.
- [ ] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [ ] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md) nếu có.
