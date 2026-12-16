# P2-03 · Đếm ngược bảo trì đúng đơn vị

Ngày lập 16/12/2026 · Trạng thái **Chờ kiểm thử tích hợp server/P1-10**

## Mục tiêu và hiện trạng

- Thực hiện mục `P2-03` trong [kế hoạch P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md): thống nhất hàm hẹn giờ bảo trì có đơn vị thời gian rõ ràng, giữ thao tác bảo trì ngay tách biệt, hiển thị rõ mốc `30 giây` trên nút quản trị, tính thời gian còn lại từ hạn kết thúc thực thay vì đếm số vòng lặp, và giữ người chơi cập nhật bình thường trong thời gian báo trước.
- Đã đọc [AGENTS.md](../../AGENTS.md), [CHANGELOG.md](../../CHANGELOG.md), [docs/README.md](../README.md), [Maintenance.java](../../src/server/Maintenance.java), [NpcFactory.java](../../src/npc/NpcFactory.java), [Command.java](../../src/server/Command.java), [ServerManager.java](../../src/server/ServerManager.java), [Controller.java](../../src/server/Controller.java), [MySession.java](../../src/network/MySession.java), [Player.java](../../src/player/Player.java) và [maintenanceConfig.txt](../../maintenanceConfig.txt).
- Hiện trạng trong mã nguồn:
  - `Command.initAdminCommands()` hiển thị nút `"Bảo trì"` trong `MENU_ADMIN`. Khi chọn mục này, `NpcFactory` (`MENU_ADMIN`, lựa chọn `2`) gọi `Maintenance.gI().start(30)`.
  - `Maintenance.start(int min)` đặt `isRunning = true`, bỏ qua tham số `min` để gán cứng `this.time = 2` (2 giây), rồi gọi `Thread.start()` (lỗi nếu singleton đã chạy một lần). `Maintenance.startNew(int min)` lại dùng tham số `min` làm số giây trực tiếp trong `run()` nhưng đặt tên biến là `min` và tạo `Executors.newSingleThreadExecutor()` không tắt.
  - `Maintenance.run()` dùng biến đếm vòng `this.time -= sec` và `Thread.sleep(sec * 1000)` nên dễ trôi thời gian nếu luồng bị trễ hoặc tạm dừng.
  - Việc bật `Maintenance.isRunning = true` ngay lúc mới bắt đầu đếm ngược làm các vòng `while (!Maintenance.isRunning ...)` trong `Player.run()`, `Manager.run()`, `ServerNotify`, `ChatGlobalService`, các phó bản và nhánh mua/bán ở `Controller` dừng hoặc bị chặn ngay trong thời gian báo trước.

## Phương án

- Tách rõ trạng thái đếm ngược báo trước (`Maintenance.isScheduled` / `isCountingDown()`) khỏi trạng thái dừng hệ thống thực tế (`Maintenance.isRunning`):
  - Khi gọi hẹn bảo trì (`startAfter` / `start` / `startNew`), chỉ đặt `isScheduled = true`, giữ `isRunning = false` để vòng cập nhật người chơi (`Player.run()`, `Player.update()`), map, thông báo và gameplay tiếp tục hoạt động đến hết hạn đếm ngược.
  - Chỉ đặt `isRunning = true` tại thời điểm hết giờ (hoặc khi gọi `startImmediately()`), ngay trước khi thực thi callback đóng máy chủ một lần duy nhất (`AtomicBoolean` bảo đảm không đóng hai lần kể cả khi gọi lặp hoặc gọi song song).
- Thống nhất API có đơn vị thời gian rõ ràng trong [Maintenance.java](../../src/server/Maintenance.java):
  - Thêm `public boolean startAfter(long duration, TimeUnit unit)`: kiểm tra `duration > 0` và `unit != null`, khóa nguyên tử để gọi lặp khi đang đếm ngược hoặc đang dừng trả về `false` mà không tạo luồng hay lịch đóng thứ hai.
  - Đổi `start(int seconds)` và `startNew(int seconds)` cùng ủy quyền sang `startAfter(seconds, TimeUnit.SECONDS)` để giữ tương thích chữ ký cũ và sửa bỏ gán cứng `2` giây.
  - Giữ `startImmediately()` riêng biệt cho thao tác dừng khẩn cấp ngay lập tức, dùng chung bảo vệ đóng một lần (`AtomicBoolean`).
- Dùng bộ đếm theo hạn kết thúc (`CountdownController` gắn ngay trong `Maintenance` với `LongSupplier clockMillis`, `Consumer<String> broadcaster`, `Runnable shutdownAction`):
  - Xác định `deadlineMillis = clockMillis.getAsLong() + totalMillis`.
  - Ở mỗi nhịp còn `remainingMillis = Math.max(0L, deadlineMillis - now)`, quy đổi `remainingSeconds = (remainingMillis + 999L) / 1000L`:
    - `remainingSeconds == 60`: phát `"Hệ thống sẽ bảo trì sau 1 phút nữa hãy thoát game ngay để tránh mất mát vật phẩm."`, bước kế `1` giây.
    - `0 < remainingSeconds < 60`: phát `"Hệ thống sẽ bảo trì sau " + remainingSeconds + " giây nữa"`, bước kế `1` giây.
    - `remainingSeconds > 60`: định dạng `"X giờ Y phút Z giây nữa"` (chỉ kèm thành phần `> 0`), bước kế bằng `remainingSeconds % 60 == 0 ? 60 : remainingSeconds % 60` giây để không bị bỏ sót mốc `60` giây (ví dụ `120 → 60 → 59 → ... → 1`).
  - Tính thời điểm đánh thức tiếp theo trực tiếp từ `deadlineMillis` (`nextWakeMillis = deadlineMillis - (remainingSeconds - stepSec) * 1000L`), khử trôi giờ và chống phát trùng mốc nếu thức dậy sớm hơn dự kiến; nếu đồng hồ vượt quá `deadlineMillis`, thoát vòng đếm ngay để tiến hành đóng.
  - Luồng chạy nền đếm ngược dùng daemon `Thread` riêng cho từng phiên hợp lệ, tự kết thúc sạch sau khi gọi đóng (không để executor mồ côi).
- Cập nhật [Command.java](../../src/server/Command.java) đổi chữ nút admin thành `"Bảo trì\n30 giây"` và cập nhật [NpcFactory.java](../../src/npc/NpcFactory.java) gọi `Maintenance.gI().startAfter(30, TimeUnit.SECONDS)`.
- Ghi chú giới hạn phạm vi P1-10: quy trình dừng có kiểm soát các kết nối, lưu bang/ký gửi/người chơi khi `ServerManager.gI().close()` gọi `System.exit(0)` thuộc phạm vi `P1-10`; trong `P2-03`, `Maintenance` đảm bảo kích hoạt hành động kết thúc đúng một lần tại mốc 0 và giữ `isRunning = false` suốt thời gian báo trước.
- Không sửa schema hay dữ liệu DB nên không cần kịch bản quay lui dữ liệu; quay lui mã nguồn đơn giản bằng `git revert`.

## Các bước triển khai

1. Tái cấu trúc [Maintenance.java](../../src/server/Maintenance.java) tách `isScheduled`, thống nhất `startAfter(long, TimeUnit)`, dùng hạn kết thúc `deadlineMillis` có thể tiêm đồng hồ giả/broadcaster/shutdownAction để kiểm thử tự động, và đảm bảo `startImmediately()` + hết giờ đều chỉ đóng một lần.
2. Cập nhật nút quản trị `"Bảo trì\n30 giây"` trong [Command.java](../../src/server/Command.java) và lời gọi `Maintenance.gI().startAfter(30, TimeUnit.SECONDS)` trong [NpcFactory.java](../../src/npc/NpcFactory.java).
3. Bổ sung ca kiểm thử trong [TestSuite.java](../../test/TestSuite.java) cho mốc 2, 30, 60, 120 giây bằng đồng hồ giả, gọi lặp/song song, tham số không hợp lệ, bước nhảy đồng hồ (trễ nhịp), trạng thái `isRunning` khi người chơi vẫn cập nhật trong thời gian báo trước và `startImmediately()`.
4. Chạy `test/run-tests.ps1`, chạy kiểm tra đóng gói `build.bat` trong bản sao tạm (tránh ghi đè `dist/NgocRongOnline.jar` đang theo dõi), rà `git diff --check`, cập nhật [CHANGELOG.md](../../CHANGELOG.md) và [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md).

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| Đếm ngược 2 giây | Đồng hồ giả chạy mốc 2s qua `Maintenance.createForTest` + `runCountdownBlocking(2, SECONDS)` | Phát `2 giây nữa`, `1 giây nữa`; đóng đúng 1 lần | `testMaintenanceCountdown` kiểm tra đủ 2 thông báo khớp từng chữ, `close2 == 1` | Đạt unit |
| Đếm ngược 30 giây | Đồng hồ giả chạy mốc 30s (`startAfter(30, SECONDS)` và `start(30)`) | Phát đủ `30 giây nữa` … `1 giây nữa`; không gán cứng 2s; đóng đúng 1 lần | `testMaintenanceCountdown`: đủ 30 thông báo từ `30 giây nữa` đến `1 giây nữa`, `close30 == 1` | Đạt unit |
| Đếm ngược 60 giây | Đồng hồ giả chạy mốc 60s | Phát thông báo 1 phút + `59` … `1 giây nữa`; đóng đúng 1 lần | `testMaintenanceCountdown`: 60 thông báo đúng chuỗi 1 phút + 59..1 giây, `close60 == 1` | Đạt unit |
| Đếm ngược 120 giây | Đồng hồ giả chạy mốc 120s | Phát `2 phút nữa`, sau 60s chuyển `1 phút nữa` rồi `59` … `1 giây nữa`; đóng đúng 1 lần | `testMaintenanceCountdown`: 61 thông báo (`2 phút nữa` → `1 phút nữa...` → `59..1 giây`), `close120 == 1` | Đạt unit |
| Tính từ deadline khi trễ | Cho đồng hồ giả nhảy +95s giữa chặng 120s | Nhảy thẳng sang mốc còn lại `25 giây nữa`; không đếm bù theo số vòng | `testMaintenanceCountdown`: 26 thông báo (`2 phút nữa` → `25 giây nữa` ... `1 giây`), `closeStall == 1` | Đạt unit |
| Gọi lặp & gọi song song | Hai luồng cùng gọi `startAfter(30, SECONDS)` + gọi lặp `start(60)`, `startNew(120)`, `startImmediately()` x2 | Chỉ 1 phiên chạy và callback đóng thực thi đúng 1 lần | `acceptedCount == 1`, `closeRace == 1`; luồng nền được ngắt khi đóng ngay | Đạt mô phỏng |
| Người chơi vẫn cập nhật | Kiểm tra `Maintenance.isRunning`, `isCountingDown()`, `isMaintenanceRunning()` và gọi `player.update()` lúc đếm ngược | `isCountingDown() == true`, `Maintenance.isRunning == false` suốt báo trước; chuyển `running = true` sau hết giờ | `testMaintenanceCountdown`: `playerUpdatedDuringNotice == true`, `isMaintenanceRunning() == true` sau khi kết thúc | Đạt unit |
| Nút admin & lời gọi `NpcFactory` | Kiểm tra tĩnh chữ `"Bảo trì\n30 giây"`, lời gọi `startAfter(30, TimeUnit.SECONDS)` và tham số `0 / -30 / null` | Nhãn nút rõ đơn vị; `startAfter(0 / -30 / null)` bị từ chối | Đọc chuỗi nguồn `Command.java` và `NpcFactory.java` + ca từ chối tham số sai trong `TestSuite` | Đạt unit |
| Quy trình P1-10 đầy đủ trên server | Chạy server thử thật đến khi đóng qua `ServerManager.close()` | Quy trình lưu bang/ký gửi/player và thoát đúng 1 lần | Đã nối `ShutdownCoordinator` (`P1-10`) với `Maintenance`; ca mô phỏng `2s` trong `testShutdownCoordinatorSequenceAndFailureExit` đạt, còn chờ diễn tập trên server/DB thật | Đạt mô phỏng (chờ server thật) |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Lập kế hoạch `P2-03`, sửa `Maintenance.java` (tách `isScheduled`/`isRunning`, `startAfter(long, TimeUnit)`, bộ đếm theo `deadlineMillis`, khóa đóng một lần), cập nhật nhãn `"Bảo trì\n30 giây"` ở `Command.java` và `startAfter(30, TimeUnit.SECONDS)` ở `NpcFactory.java`, bổ sung `testMaintenanceCountdown` vào `TestSuite.java`. | Windows, JDK `--release 17`: `test\run-tests.ps1` đạt **`PASS: 1058 assertions`** (bỏ qua ca symlink Windows của `P0-04`; lỗi SQL in ra là ca giả lập của `P0-13`). Đóng gói `build.bat` trong `build\p2-03-package-qa` thành công, tạo `NgocRongOnline.jar` (1.468.198 byte) rồi xóa thư mục tạm để không ghi đè JAR theo dõi. `git diff --check` sạch (chỉ có cảnh báo CRLF trên Windows). | **Chờ kiểm thử tích hợp server/P1-10.** Còn chờ diễn tập tắt server/client thật qua `P1-10`. |
| 16/12/2026 | Hoàn thiện quy trình tắt server `P1-10` ([ShutdownCoordinator](../../src/server/ShutdownCoordinator.java)) và bổ sung kiểm thử ghép `Maintenance` + `ShutdownCoordinator` trong `testShutdownCoordinatorSequenceAndFailureExit`. | `test/run-tests.ps1` → `PASS: 1439 assertions`, `build.bat` → `dist\NgocRongOnline.jar` (`1510540` byte). | **Chờ diễn tập tắt server thật** qua `run.bat` + DB trước khi đánh dấu Done. |

## Trước khi đánh dấu Done

- [ ] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng (gồm kiểm thử tích hợp `P1-10` khi đóng server thật).
- [ ] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [ ] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md).
