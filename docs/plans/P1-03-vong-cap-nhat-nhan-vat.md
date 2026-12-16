# P1-03 · Rà trùng lặp vòng cập nhật nhân vật (`PlayerUpdateCoordinator`)

Ngày lập 16/12/2026 · Trạng thái **Chờ kiểm thử trên server/client thật**

## Mục tiêu và hiện trạng

- Thực hiện mục `P1-03` trong [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md): đo đạc số lần `Player.update()` theo từng ID, thời lượng mỗi vòng map và số lần chồng lấn khi đổi khu/đăng nhập lại; loại bỏ trùng lặp giữa vòng `Player.run()` và `Zone.udPlayer()`, đồng thời dứt điểm rò rỉ thread từ `Player.start()`.
- Đã đọc [Controller.java](../../src/server/Controller.java#L888-L916), [MySession.java](../../src/network/MySession.java#L118-L163), [Player.java](../../src/player/Player.java#L358-L558), [Zone.java](../../src/map/Zone.java#L100-L231), [Map.java](../../src/map/Map.java#L156-L170), [Manager.java](../../src/server/Manager.java#L140-L174), [Client.java](../../src/server/Client.java#L37-L220), [ChangeMapService.java](../../src/map/Service/ChangeMapService.java#L744-L802) và [Pet.java](../../src/player/Pet.java#L80-L115).
- Hiện trạng phát hiện qua đọc mã:
  1. `Manager.initMap()` chạy luồng `"Update Maps"` mỗi ~1000 ms gọi `zone.update()` → `zone.udPlayer()`, duyệt `notBosses` và gọi `pl.update()` cho mọi nhân vật chính trong khu.
  2. Song song với đó, `MySession.login()` gọi `Controller.sendInfo()` → `player.start()` (`Player.java:372-374`). Hàm `player.start()` tạo một `Executors.newSingleThreadExecutor()` mới cho **từng người chơi**, **không lưu tham chiếu để `shutdown()`** (rò rỉ thread + giữ sống `Player` sau khi thoát) và tự lặp `while` gọi lại `this.update()` mỗi ~1000 ms.
  3. Hệ quả: mỗi nhân vật ở trong map bị gọi `update()` **2 lần/giây từ 2 luồng khác nhau** (`"Update Maps"` và executor riêng của `Player`), làm cộng trùng `ConstAchievement.HOAT_DONG_CHAM_CHI`, `itemTime`, `magicTree`, `pet.update()`, hồi HP/MP Chibi và nguy cơ tranh chấp khi chuyển khu.
  4. Ngoài ra, nếu nhân vật chuyển map trong đúng lúc vòng `"Update Maps"` đang quét `MAPS` (ví dụ chuyển từ Map 0 sang Map 45 cùng một nhịp), nhân vật có thể bị `Zone.udPlayer()` cập nhật thêm lần nữa; hoặc nếu chuyển lùi / tạm ở trạng thái `zone == null` (giữa `exitMap` và `goToMap`), có thể bị lọt nhịp. Đồng thời `Map.run()` vẫn triển khai `Runnable` không có khóa chống chạy song song với `Manager`.

## Phương án

- Tạo lớp điều phối và đo đạc thuần Java tại [PlayerUpdateCoordinator.java](../../src/server/PlayerUpdateCoordinator.java):
  - Quản lý số thứ tự nhịp tăng đơn điệu (`AtomicLong tickSequence`), khóa chống chạy song song giữa `Manager` `"Update Maps"` và `Map.run()`, cùng bộ đếm chẩn đoán: `totalTicks`, `lastLoopDurationMs`, `maxLoopDurationMs`, `totalPlayerUpdates`, `duplicateBlockedCount`, `overlapBlockedCount`, và bản đồ đếm theo từng `playerId` (`ConcurrentHashMap<Long, AtomicLong>`, được dọn khi người chơi thoát để không rò rỉ).
  - Trong một nhịp `runWorldTick(maps, onlinePlayers)`:
    1. Chụp thời gian đầu (`System.nanoTime()`), tạo `tickId`.
    2. Duyệt các `Map` → `Zone` → `zone.updateTick(coordinator, tickId)`:
       - `udPlayer` và `udNonInteractiveNPC` lấy bản chụp an toàn dưới khóa danh sách tương ứng (tránh giữ khóa khi chạy `update()` và tránh `IndexOutOfBoundsException` khi đổi khu đồng thời).
       - Mọi lần cập nhật `Player` đi qua `coordinator.updatePlayerInTick(player, tickId, UpdateSource.ZONE)`: đánh dấu nguyên tử `AtomicBoolean updating` + `lastUpdateTick` trên `Player`. Nếu cùng `player` đã được cập nhật ở nhịp `tickId` (ví dụ chuyển map xuôi trong cùng nhịp) → tăng `duplicateBlockedCount` và bỏ qua; nếu đang có luồng khác chạy song song trên cùng nhân vật → tăng `overlapBlockedCount` và bỏ qua.
    3. Sau khi quét hết các khu, kiểm tra danh sách chụp `Client` online (`Client.gI().getPlayersSnapshot()`): nếu còn nhân vật online hợp lệ (`!beforeDispose`, kể cả trường hợp tạm `zone == null`, đang chuyển khu hoặc vừa chuyển lùi sang map đã quét) có `lastUpdateTick < tickId` → cập nhật đúng `1` lần với `UpdateSource.CLIENT_FALLBACK`.
    4. Cập nhật `lastLoopDurationMs` / `maxLoopDurationMs` và trả `TickReport`.
- Cập nhật [Player.java](../../src/player/Player.java), [Controller.java](../../src/server/Controller.java), [Zone.java](../../src/map/Zone.java), [Manager.java](../../src/server/Manager.java), [Map.java](../../src/map/Map.java) và [Client.java](../../src/server/Client.java):
  - `Player.start()` không còn sinh `Executors.newSingleThreadExecutor()`, thay vào đó bật trạng thái hoạt động (`managedUpdateActive = true`) để nhận cập nhật từ vòng chuẩn của `PlayerUpdateCoordinator` (giữ nguyên hợp đồng gọi tại `Controller.sendInfo`). `Player.run()` chặn chạy trùng nếu vòng quản lý của `Manager` đang chạy.
  - `Client.put` / `removeAndReport` / `getPlayersSnapshot` đồng bộ nhẹ danh sách `players`, và khi `removeAndReport` / `Player.dispose()` chạy sẽ tắt cờ cập nhật và gọi `PlayerUpdateCoordinator.DEFAULT.unregisterPlayer(id)` để không còn bất kỳ tham chiếu hay tác vụ nền nào giữ `Player`.
  - `Pet` và `NewPet` vẫn được bỏ qua ở `Zone.udPlayer` và cập nhật đúng 1 lần bên trong `master.update()`; nhân vật ở nhà (`map 21/22/23`) đều có 1 `Zone` nên đi qua luồng chuẩn; `NonInteractiveNPC` chạy trong `udNonInteractiveNPC`.
  - `Map.run()` từ chối chạy nếu `PlayerUpdateCoordinator.DEFAULT.isManagerLoopActive()` đang bật để tránh chạy song song với `Manager`.
- Không thay đổi schema DB hoặc giao thức client; quay lui bằng `git revert`.

## Các bước triển khai

1. Tạo [PlayerUpdateCoordinator.java](../../src/server/PlayerUpdateCoordinator.java) kèm bộ đếm đo thời lượng, số lần cập nhật/ID, chặn trùng nhịp & chồng lấn.
2. Cập nhật [Player.java](../../src/player/Player.java), [Zone.java](../../src/map/Zone.java), [Map.java](../../src/map/Map.java), [Manager.java](../../src/server/Manager.java) và [Client.java](../../src/server/Client.java).
3. Thêm ca test `testPlayerUpdateSingleOwnerAndNoLeak()` vào [TestSuite.java](../../test/TestSuite.java):
   - Mô phỏng 60 nhịp ổn định trên map (kể cả map nhà + `Pet` + `NonInteractiveNPC`): kiểm tra mỗi người cập nhật **đúng 60 lần**, `Pet` cập nhật đúng 60 lần, thành tích `HOAT_DONG_CHAM_CHI` cộng đúng 60 lần (`60_000 ms`), `overlapBlockedCount == 0`.
   - Mô phỏng chuyển khu tiến (`Map 0 -> Map 2`) và chuyển khu lùi / tạm `zone == null` giữa nhịp: vẫn giữ **đúng 1 lần/nhịp** không nhân đôi hoặc bỏ sót, ghi nhận `duplicateBlockedCount` khi gặp lại trong cùng nhịp.
   - Kiểm tra `Player.start()` + `Map.run()` khi `Manager` loop bật không sinh luồng/executor rò rỉ; sau `remove`/`dispose` và GC, `WeakReference<Player>` được giải phóng hoàn toàn và bộ đếm `unregisterPlayer` được dọn sạch.
4. Chạy `test\run-tests.ps1`, `build.bat`, cập nhật tài liệu + `CHANGELOG.md`.

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| 60 nhịp ổn định không trùng/lọt | Chạy 60 nhịp `runWorldTick` với người chơi ở map thường, map nhà `21`, có `Pet`, `NonInteractiveNPC` và `ItemTime`/`HOAT_DONG_CHAM_CHI` | Mỗi nhân vật & pet cập nhật đúng `60` lần; không gọi đúp `update()`; `overlapBlockedCount == 0` | `testPlayerUpdateSingleOwnerAndNoLeak` (`run-tests.ps1`, 3.018 assertion; `SKIP: symlink traversal check`): `normalPlayer=60`, `pet=60`, `HOAT_DONG_CHAM_CHI=60_000`, `homePlayer=60`, `npc=60` | Đạt unit/simulated test |
| Chuyển khu & `zone == null` đúng 1 lần/nhịp | Giả lập chuyển tiến (`Map 0 -> Map 2`), chuyển lùi (`Map 2 -> Map 0`) và trạng thái `zone == null` trong cùng nhịp | Không cập nhật 2 lần và không bỏ sót nhịp; thống kê đo đạc khớp số lần chặn trùng | `testPlayerUpdateSingleOwnerAndNoLeak`: `moverUpdates == 1` (`duplicatesBlocked == 1`) khi chuyển `Map 0 -> Map 45` và `moverUpdates == 2` qua fallback `zone == null` | Đạt unit test |
| Không chồng `Map.run()` & không rò rỉ sau thoát | Bật cờ `managerLoopActive`, gọi `player.start()`, `map.run()`, rồi thoát qua `dispose`/unregister + `WeakReference<Player>` + `System.gc()` | Không sinh thread rò rỉ; `Map.run()` tự thoát; `WeakReference` được thu hồi sau thoát | `testPlayerUpdateSingleOwnerAndNoLeak`: `trackedPlayerCount == 0`, `WeakReference<Player>.get() == null`, chặn `Player.run()` & `Map.run()` (`build.bat` OK `1.530.137` byte) | Đạt unit test (chờ server thật) |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Đọc `Controller`, `MySession`, `Player`, `Zone`, `Map`, `Manager`, `Client`, `ChangeMapService`, `Pet`; lập kế hoạch `P1-03`. | Chưa sửa mã. | **Đang triển khai** bước 1–4. |
| 16/12/2026 | Tạo `PlayerUpdateCoordinator` (đo thời lượng, số lần/ID, chống trùng nhịp/chồng lấn), bỏ `Executors.newSingleThreadExecutor()` trong `Player.start()`, nối `Zone`/`Manager`/`Map`/`Client` và thêm `testPlayerUpdateSingleOwnerAndNoLeak` trong `TestSuite`. | `run-tests.ps1` đạt **3.018 assertion** (`SKIP: symlink traversal check unavailable on this Windows account`); `build.bat` thành công ra `dist\NgocRongOnline.jar` (`1.530.137` byte). | **Chờ kiểm thử trên server/client thật** (đo tải nhiều phiên chuyển khu, ở nhà, pet và đăng nhập lại). |

## Trước khi đánh dấu Done

- [ ] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng (đã đạt unit test `3.018` assertion; còn chờ test tải nhiều phiên/chuyển map trên server thật).
- [x] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [x] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md).
