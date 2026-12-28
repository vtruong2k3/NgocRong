# P1-11 · Lưu định kỳ nhân vật đang online

Ngày lập 28/12/2026 · Trạng thái **Chờ kiểm thử server/DB thật** (đã sửa mã, đạt unit test)

## Mục tiêu và hiện trạng

Mục tiêu: server sập hay mất điện thì người chơi mất tối đa khoảng một chu kỳ lưu, không phải cả phiên. Lưu định kỳ không được làm khựng vòng cập nhật và không ghi đè dữ liệu mới bằng dữ liệu cũ.

Đã đọc: `server/Client.java` (`removeAndReport`, `run`), `server/ShutdownCoordinator.java`, `server/TaskScheduler.java`, `server/Manager.java` (`loadProperties`), `server/ServerManager.java`, `server/PlayerUpdateCoordinator.java`, `database/PlayerDAO.java` (`tryUpdatePlayer`, `updatePlayer`), `database/NTTSqlFetcher.java` (`loadById`, `loadPlayer`), `database/SuperRankDAO.java`, `database/TraningDAO.java`, `services/func/Trade.java`, `network/QueueHandler.java`, `network/Session.java`.

Hiện tại nhân vật được lưu khi thoát, khi bảo trì và ở vài thao tác riêng (ký gửi, giao dịch, giftcode, chế tạo). `Client.run` không lưu định kỳ.

**Không thể chỉ gọi `updatePlayer` theo hẹn giờ.** Đọc mã thấy các vấn đề sau:

| # | Vấn đề | Bằng chứng |
|---|---|---|
| 1 | Người đang online sẽ bị lưu vào **map 0** | `updatePlayer` dùng `mapIdBeforeLogout`, trường này chỉ được gán lúc thoát (`Client.java:180`) |
| 2 | Người được nạp offline rồi lưu lại cũng bị lưu map 0 (lỗi có sẵn) | `loadPlayer` không gán `mapIdBeforeLogout` |
| 3 | Đường tính vị trí có thể dịch chuyển nhân vật đang chơi | `MapService.getMapCanJoin` ghi vào `player.location` ở các map phó bản |
| 4 | Giữ `synchronized (player)` khi ghi DB làm đứng combat | `Player.injured` là `synchronized`. `tryUpdatePlayer` giữ monitor suốt lần ghi |
| 5 | Ảnh chụp lệch: đồ đang chuyển giữa túi và rương bị mất hoặc nhân đôi trong bản lưu | Danh sách đồ không có khóa, gói tin của người chơi sửa chúng liên tục |
| 6 | Bản cũ ghi đè bản mới sau giao dịch | Cần một khóa ghi chung cho mọi nơi ghi hàng `player` |

## Quyết định đã chốt (28/12/2026)

- **Chu kỳ lưu:** 300 giây. `0` là tắt, giá trị dương nhỏ hơn 60 được nâng lên 60.

## Phương án

1. **Chụp và ghi ngay trên luồng gói tin của chính người chơi.** `AutoSaveService` chỉ xếp một tác vụ nội bộ vào `QueueHandler`. Trong lúc lưu, gói tin của người đó đứng chờ vài mili giây nên túi, rương, shop, ghép đồ của họ không đổi giữa chừng. Cách này không cần thêm khóa vào từng thao tác đồ.
2. **Chỉ dùng `saveLock`** (thêm ở `P0-20`), không giữ monitor của `Player`.
3. **Lưu online luôn ghi vị trí về nhà** (map `gender + 21`, 300, 336). Sau sự cố người chơi xuất hiện ở nhà. Thoát bình thường vẫn giữ vị trí như cũ.
4. **Chia tải.** Mỗi giây xếp tối đa 5 người đến hạn, đủ cho khoảng 1.500 người với chu kỳ 300 giây.

Phương án đã loại: dùng khóa trên mọi thao tác đồ (sửa quá nhiều chỗ), hoặc chụp hai lần rồi so sánh (vẫn có khe hở).

Giới hạn còn lại:

- Luồng khác vẫn có thể sửa dữ liệu trong lúc chụp (thưởng giải đấu, cho đậu). Hiếm và được sửa ở lần lưu kế tiếp.
- Cược OTT, thách đấu và cho đậu không nằm trong giao dịch DB. Sập đúng lúc một bên đã lưu, bên kia chưa, sẽ lệch tài sản. Bước 7 thu hẹp khe này từ vài phút xuống mức mili giây, không xóa hẳn.
- `database.max=1` khiến các lần lưu xếp hàng chung với đăng nhập. Đo trước, nếu cần thì nâng ở `P1-07`.

Không đổi schema hay giao thức. Quay lui nhanh bằng `server.autosave.seconds=0`.

| File | Thay đổi |
|---|---|
| `src/database/PlayerDAO.java` | `resolveSavePosition`, `tryAutoSave` |
| `src/database/NTTSqlFetcher.java` | Gán `mapIdBeforeLogout`, `lastSavedAt` khi nạp |
| `src/player/Player.java` | `volatile long lastSavedAt` |
| `src/network/InternalTaskMessage.java` | Mới |
| `src/network/QueueHandler.java` | Chạy tác vụ nội bộ |
| `src/server/AutoSaveService.java` | Mới |
| `src/server/Manager.java`, `ServerManager.java`, `ShutdownCoordinator.java`, `Config.properties` | Cấu hình, khởi động, dừng |
| `ConsignShopService`, `GiftCodeService`, `CheTaoTrangBiThienSu`, `SuperRankDAO`, `TraningDAO` | Lấy `saveLock` |
| `NpcFactory` (OTT), `ThachDau`, `ClanService` (cho đậu) | Yêu cầu lưu ngay cả hai bên |

## Các bước triển khai

Mỗi bước viết test trước, chạy thấy lỗi, sửa, chạy lại `test/run-tests.ps1`.

1. **Vị trí lưu.** Thay đoạn dòng 376–393 của `PlayerDAO.updatePlayer`:

```java
/** {mapId, x, y}. Người đang online luôn lưu về nhà để không đụng tới map đang chạy. */
public static int[] resolveSavePosition(Player player) {
    int[] home = {player.gender + 21, 300, 336};
    if (player.isDie() || (!player.isOffline && !player.beforeDispose)) {
        return home;
    }
    int mapId = player.mapIdBeforeLogout;
    int x = player.location.x; // đọc trước vì getMapCanJoin có thể ghi vào location
    int y = player.location.y;
    if (MapService.gI().isMapDoanhTrai(mapId) || MapService.gI().isMapBlackBallWar(mapId)
            || ChangeMapService.gI().checkMapCanJoin(player,
                    MapService.gI().getMapCanJoin(player, mapId, 0)) == null) {
        return home;
    }
    return new int[]{mapId, x, y};
}
```

`hp`, `mp` giữ quy tắc cũ: chết thì ghi `1`, còn sống ghi giá trị hiện tại. Trong `loadPlayer`, ngay trước dòng `player.zone = MapService.gI().getMapCanJoin(player, mapId, -1)` thêm `player.mapIdBeforeLogout = mapId;` và `player.lastSavedAt = System.currentTimeMillis();`.

2. **Khóa ghi.** Mọi nơi ghi hàng `player` lấy `saveLock` trước khi mượn kết nối. `tryUpdatePlayer`, `VndExchange` và `Trade` đã làm ở `P0-20`. Còn lại:
   - `ConsignShopService`: bọc ngoài các khối `synchronized (pl.inventory)` ở dòng 110, 291, 352, 476, 537.
   - `CheTaoTrangBiThienSu` dòng 179, `GiftCodeService` dòng 38.
   - `SuperRankDAO.updatePlayer(Player)`, `TraningDAO.updatePlayer`.

3. **Hàm lưu online** trong `PlayerDAO`:

```java
/** Lưu người đang online. Không giữ monitor của Player vì combat cần monitor đó. */
public static boolean tryAutoSave(Player player) {
    if (player == null) {
        return true;
    }
    player.saveLock.lock();
    try {
        if (player.beforeDispose || player.isOffline || player.skipDatabaseSaveAfterTradeFailure
                || player.idMark == null || !player.idMark.isLoadedAllDataPlayer()) {
            return true;
        }
        try (Connection con = BlackGokuManager.getConnection()) {
            JdbcTransaction.execute(con, tx -> {
                updatePlayer(tx, player);
                return null;
            });
            return true;
        } catch (Exception e) {
            Logger.logException(PlayerDAO.class, e, "Lỗi lưu định kỳ player " + player.id);
            return false;
        }
    } finally {
        player.saveLock.unlock();
    }
}
```

4. **Tác vụ nội bộ.** `QueueHandler.run` hiện thoát vòng lặp khi có ngoại lệ, nên tác vụ phải tự bắt mọi lỗi.

```java
package network;

import utils.Logger;

/** Việc server tự xếp vào luồng gói tin của một phiên. Client không tạo được lớp này. */
public final class InternalTaskMessage extends Message {

    private final Runnable task;

    public InternalTaskMessage(Runnable task) {
        super(0);
        this.task = task;
    }

    void run() {
        try {
            task.run();
        } catch (Throwable t) {
            Logger.error("Internal task lỗi: " + t + "\n");
        }
    }
}
```

Trong `QueueHandler.run`, trước khi gọi `handler.onMessage`:

```java
if (message instanceof InternalTaskMessage internal) {
    if (currentSession.isConnected()) {
        internal.run();
    }
} else if (handler != null && currentSession.isConnected()) {
    handler.onMessage(currentSession, message);
}
```

5. **Bộ điều phối.**

```java
package server;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.BiPredicate;
import java.util.function.LongSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import player.Player;
import utils.Logger;

/** Xếp lịch lưu người chơi online, chia đều theo từng giây (P1-11). */
public final class AutoSaveService {

    static final int MAX_PER_SWEEP = 5;
    static final long RETRY_MS = 30_000L;

    private final Supplier<List<Player>> online;
    private final BiPredicate<Player, Runnable> dispatcher;
    private final Predicate<Player> saver;
    private final LongSupplier clock;
    private final long intervalMs;
    private ScheduledExecutorService timer;

    public AutoSaveService(Supplier<List<Player>> online, BiPredicate<Player, Runnable> dispatcher,
            Predicate<Player> saver, LongSupplier clock, long intervalMs) {
        this.online = online;
        this.dispatcher = dispatcher;
        this.saver = saver;
        this.clock = clock;
        this.intervalMs = intervalMs;
    }

    public synchronized void start() {
        if (intervalMs <= 0 || timer != null) {
            return;
        }
        timer = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "nro-autosave");
            thread.setDaemon(true);
            return thread;
        });
        timer.scheduleWithFixedDelay(() -> {
            try {
                sweep();
            } catch (Throwable t) {
                Logger.error("Autosave sweep lỗi: " + t + "\n");
            }
        }, 1, 1, TimeUnit.SECONDS);
    }

    public synchronized void stop() {
        if (timer != null) {
            timer.shutdownNow();
            timer = null;
        }
    }

    public int sweep() {
        if (intervalMs <= 0 || Maintenance.isRunning) {
            return 0;
        }
        long now = clock.getAsLong();
        int dispatched = 0;
        for (Player player : online.get()) {
            if (dispatched >= MAX_PER_SWEEP) {
                break;
            }
            if (player != null && !player.beforeDispose && now - player.lastSavedAt >= intervalMs
                    && requestNow(player)) {
                dispatched++;
            }
        }
        return dispatched;
    }

    public boolean requestNow(Player player) {
        if (player == null || intervalMs <= 0) {
            return false;
        }
        long previous = player.lastSavedAt;
        // Đánh dấu trước để không xếp trùng; lưu lỗi thì thử lại sau RETRY_MS.
        player.lastSavedAt = clock.getAsLong() - intervalMs + RETRY_MS;
        boolean queued = dispatcher.test(player, () -> {
            if (saver.test(player)) {
                player.lastSavedAt = clock.getAsLong();
            }
        });
        if (!queued) {
            player.lastSavedAt = previous;
        }
        return queued;
    }
}
```

Thêm `public static volatile AutoSaveService ACTIVE;` để `ShutdownCoordinator` và các điểm ở bước 7 gọi được. `ServerManager.run` tạo với:

```java
(player, task) -> player.getSession() != null && player.getSession().getQueueHandler() != null
        && player.getSession().getQueueHandler().addMessage(new InternalTaskMessage(task))
```

6. **Cấu hình và dừng.** `Manager.loadProperties` đọc `server.autosave.seconds` (mặc định 300). Thêm khóa này vào `Config.properties`. `ShutdownCoordinator` gọi `stop()` trong bước `stop-accepting`. Lần lưu đang dở vẫn an toàn vì lưu khi tắt máy chờ `saveLock`.
7. **Lưu ngay cả hai bên** sau `OttSettlement.settle` (NpcFactory dòng 590), `ThachDau.sendResult` và cho đậu trong `ClanService` (dòng 190).
8. Chạy suite, `build.bat`, rồi diễn tập trên DB thử. Viết `docs/luu-dinh-ky.md`, cập nhật changelog và kế hoạch P0–P2.

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| Đúng hạn | Đồng hồ giả, chu kỳ 300 giây, gọi `sweep` ở 299 và 300 giây | 0 rồi 1 | `testAutoSaveScheduling`: đạt | Đạt (unit) |
| Chia tải | 12 người cùng đến hạn | Ba lượt `5, 5, 2`, không ai trùng | Đạt | Đạt (unit) |
| Lỗi và thử lại | `saver` trả `false` | Thử lại sau 30 giây | Đạt: mốc 330.000, không xếp ở 629.000, xếp ở 630.000 | Đạt (unit) |
| Tắt tính năng | `intervalMs = 0` | Không xếp tác vụ | Đạt, `requestNow` cũng từ chối | Đạt (unit) |
| Chuẩn hóa chu kỳ | `0`, `5`, `300` giây | `0`, `60.000 ms`, `300.000 ms` | Đạt | Đạt (unit) |
| Bảo trì | `Maintenance.isRunning = true` | Không xếp tác vụ | Đạt | Đạt (unit) |
| Vị trí | Online ở map bất kỳ; offline ở map 45; offline ở map Sao Đen | Lần lượt nhà, map 45, nhà | `testSavePositionResolution`: đạt | Đạt (unit) |
| Tác vụ lỗi | Tác vụ nội bộ ném `IllegalStateException` | Không ném ra ngoài, vòng gói tin sống | `testInternalTaskMessage`: đạt | Đạt (unit) |
| Không ghi đè giao dịch | Giữ `saveLock` của A giữa chừng lần lưu rồi cho `Trade` chốt | Giao dịch chờ, DB cuối là trạng thái sau giao dịch | — | Chưa chạy (cần DB thật) |
| Không deadlock | 200 vòng lưu A, B song song với giao dịch A–B | Xong trong 10 giây | — | Chưa chạy |
| Combat không đứng | Lưu chậm 2 giây (giả lập), gọi `injured` từ luồng khác | Trả về ngay | — | Chưa chạy |
| Sập thật | DB thử, chu kỳ 60 giây, nhặt đồ, chờ 70 giây, `taskkill /F` | Đăng nhập lại còn đồ, xuất hiện ở nhà | — | Chưa chạy |
| Tải | 50 phiên, đo thời gian lưu và chờ kết nối | Ghi số đo, quyết định có nâng pool | — | Chưa chạy |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 28/12/2026 | Đọc mã và lập plan | Chưa sửa mã | Đã chốt chu kỳ 300 giây |
| 28/12/2026 | Thêm `AutoSaveService`, `InternalTaskMessage`, `PlayerDAO.tryAutoSave`/`resolveSavePosition`, `Player.lastSavedAt`, cấu hình `server.autosave.seconds`, nối vào `ServerManager`/`ShutdownCoordinator`, gán `mapIdBeforeLogout` khi nạp, lưu ngay sau OTT/thách đấu/cho đậu | `test/run-tests.ps1` đạt `PASS: 4961 assertions` (thêm 38), bỏ qua symlink. `build.bat` trong bản sao tạm đạt, JAR 1.585.838 byte. Sửa hai lỗi trong lúc làm: `getMapCanJoin` trả null khi khu đầy bị hiểu nhầm là map cấm (đổi sang kiểm tra map và khu đầu), nhân vật thử mặc định `hp = 0` nên bị coi là đã chết | Chờ diễn tập sập nguồn trên DB thử và đo tải |

## Trước khi đánh dấu Done

- [ ] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng.
- [ ] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [ ] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md) nếu có.
