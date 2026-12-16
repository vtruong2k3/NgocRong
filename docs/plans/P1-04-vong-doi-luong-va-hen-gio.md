# P1-04 · Quản lý vòng đời luồng và tác vụ hẹn giờ (`TaskScheduler`)

Ngày lập 16/12/2026 · Trạng thái **Chờ kiểm thử trên server thật**

## Mục tiêu và hiện trạng

- Thực hiện mục `P1-04` trong [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md): tách rõ tác vụ một lần, tác vụ định kỳ, công việc ghi file log hàng đợi giới hạn và hẹn giờ có khóa hủy để chấm dứt tình trạng tạo `Executors.newSingleThreadExecutor()` / `newSingleThreadScheduledExecutor()` không bao giờ `shutdown()`, tránh tích lũy thread mồ côi và ngăn hiệu ứng cũ hết hạn gỡ mất hiệu ứng mới vừa gia hạn.
- Đã đọc [Logger.java](../../src/utils/Logger.java#L167-L185), [Util.java](../../src/utils/Util.java#L328-L361), [Service.java](../../src/services/Service.java#L2021-L2047), [Service.java](../../src/services/Service.java#L2233-L2265), [TraThu.java](../../src/matches/TraThu.java), [PVP.java](../../src/matches/PVP.java), hai bản `TrainingService` ([services/TrainingService.java](../../src/services/TrainingService.java#L142-L182), [services/dungeon/TrainingService.java](../../src/services/dungeon/TrainingService.java#L137-L177)), cùng 6 lớp khu/phó bản ([BlackBallWar.java](../../src/dungeon/BlackBallWar.java), [DestronGas.java](../../src/dungeon/DestronGas.java), [MajinBuu14H.java](../../src/dungeon/MajinBuu14H.java), [RedRibbonHQ.java](../../src/dungeon/RedRibbonHQ.java), [SnakeWay.java](../../src/dungeon/SnakeWay.java), [TreasureUnderSea.java](../../src/dungeon/TreasureUnderSea.java)) và [ShutdownCoordinator.java](../../src/server/ShutdownCoordinator.java).
- Hiện trạng phát hiện qua đọc mã:
  1. `Logger.fileLog` tạo mới `Executors.newSingleThreadExecutor()` trên **từng dòng log** và không bao giờ `shutdown()`.
  2. `Util.setTimeout` tạo mới `Executors.newSingleThreadExecutor()` + `Thread.sleep(delay)` không đóng và không có handle hủy. (`Util.threadPool` tạo 1 pool riêng cho từng task dù có `shutdown()`).
  3. `Service.sendMabuEat` tạo mới `Executors.newSingleThreadExecutor()` rồi ngủ nối tiếp `3s + 0.5s + 1.5s`; `Service.NguyenTanTai_LogicEffect` tạo mới `Executors.newSingleThreadScheduledExecutor()` không `shutdown()` và nếu cùng hiệu ứng `id` được gia hạn/kích lại thì hẹn giờ cũ vẫn chạy `removeEffectChar`, xóa mất hiệu ứng mới!
  4. `TraThu.start` tạo `Executors.newSingleThreadExecutor()` mới ngủ 3 giây và không có cơ chế hủy nếu trận bị hủy/thoát sớm trước 3 giây.
  5. Cả hai bản `TrainingService.tnsmLuyenTapUp` đều gọi `Executors.newSingleThreadExecutor().submit(... Thread.sleep(1000) ...)` không đóng pool.
  6. Cả 6 lớp `BlackBallWar`, `DestronGas`, `MajinBuu14H`, `RedRibbonHQ`, `SnakeWay`, `TreasureUnderSea` đều tự gọi `Executors.newSingleThreadExecutor().submit(this, ...)` cho một vòng `while` 150 ms vô hạn **không lưu tham chiếu và không `shutdown()`**: mỗi lần mở Doanh Trại, Bản Đồ Kho Báu, Khí Gas, Con Đường Rắn Độc lại để sót thêm 1 thread mồ côi khi kết thúc, và vòng lặp chưa có cơ chế điều khiển bởi một scheduler chung có giới hạn chu kỳ.

## Phương án

- Tạo bộ điều phối tác vụ tập trung [TaskScheduler.java](../../src/server/TaskScheduler.java) (có cả `DEFAULT` dùng chung cho runtime và constructor riêng cho kiểm thử cô lập, không làm rò rỉ giữa các test):
  1. **Scheduled pool chung (`ScheduledExecutorService`)** dùng các luồng daemon đặt tên rõ (`nro-scheduler-*`), kích thước cố định (`clamp(cores, 2..8)`):
     - `scheduleOnce(Runnable task, long delayMs)`: thực thi 1 lần với lớp bọc `try/catch Throwable` ghi log lỗi để lỗi một tác vụ không dừng scheduler.
     - `scheduleLoop(BooleanSupplier continueRunning, Runnable step, Runnable onStop, long periodMs)`: **không đưa vòng `while` vô hạn vào pool**, chỉ lên lịch từng lượt cập nhật ngắn (`scheduleWithFixedDelay`), tự hủy `ScheduledFuture.cancel(false)` ngay khi `!continueRunning.getAsBoolean()` (và chạy callback `onStop` nếu có) hoặc qua `ScheduledTaskHandle.cancel()`. Lỗi ở 1 tick chỉ log lỗi tick đó, không làm hỏng các tick hay phòng khác.
     - `scheduleKeyedOnce(Object key, Runnable task, long delayMs)` & `cancelKey(Object key)`: quản lý theo generation token `ConcurrentHashMap<Object, KeyedEntry>`; khi gia hạn cùng khóa (ví dụ `"effect:" + playerId + ":" + effectId`), tự động hủy `ScheduledFuture` cũ và từ chối thực thi nếu generation không còn khớp — bảo đảm **hiệu ứng cũ hết hạn tuyệt đối không xóa hiệu ứng mới vừa gia hạn**.
  2. **Shared worker pool cho một lần (`submitOneShot`)**: thay thế `Util.threadPool` / `Executors.newSingleThreadExecutor()` rời rạc bằng `ThreadPoolExecutor` daemon có tên `nro-worker-*` và giới hạn hàng đợi.
  3. **Hàng đợi ghi file log có giới hạn (`submitFileLog`)**: một worker daemon duy nhất (`nro-file-log`) lấy từ `BlockingQueue` (hoặc `ThreadPoolExecutor(1, 1, ..., new ArrayBlockingQueue<>(1024))` với `DiscardOldest` + đếm `droppedFileLogs`) thay cho `Executors.newSingleThreadExecutor()` trên từng dòng log của `Logger.fileLog`.
  4. **Vòng đời tắt sạch (`shutdown()`)**: hủy mọi `ScheduledTaskHandle` đang hoạt động, đóng scheduler/worker/log pool và nối vào `ShutdownCoordinator.createDefault()`.
- **Chuyển các mục Đợt 1:**
  - `Logger.fileLog`: gửi qua `TaskScheduler.DEFAULT.submitFileLog(...)`.
  - `Util.setTimeout` & `Util.threadPool`: ủy quyền sang `TaskScheduler.DEFAULT.scheduleOnce` và `submitOneShot` (kèm `Util.scheduleTimeout(...)` trả `ScheduledFuture<?>`).
  - `Service.sendMabuEat` & `Service.NguyenTanTai_LogicEffect`: dùng `scheduleOnce` chuỗi bước ngắn kiểm tra `!beforeDispose && zone != null`, và dùng `scheduleKeyedOnce` theo `(player.id, effectId)` để chống hiệu ứng cũ gỡ hiệu ứng mới.
  - `TraThu`: lưu `ScheduledFuture<?> pendingStartTask`, hủy ở `finish()`/`dispose()`, kiểm tra `!isFinished() && p1 != null && p2 != null` trước `super.start()`.
  - Hai bản `TrainingService`: chuyển `tnsmLuyenTapUp` sang `TaskScheduler.DEFAULT.scheduleOnce(..., 1000L)` (giữ đồng bộ cả hai bản trước khi hợp nhất ở `P2-16`).
- **Chuyển các mục Đợt 2 (6 lớp phó bản / khu định kỳ):**
  - Tách rõ vòng sống **suốt phiên server** (`BlackBallWar`, `MajinBuu14H`) và vòng sống **mỗi lần mở phòng** (`DestronGas`, `RedRibbonHQ`, `SnakeWay`, `TreasureUnderSea`): tất cả lưu `ScheduledTaskHandle updateTask`, chuyển `init`/`start` sang `TaskScheduler.DEFAULT.scheduleLoop(...)` chạy một bước `stepUpdate()` mỗi `150ms` (tự hủy khi `!isOpened || Maintenance.isRunning`) và hủy tường minh trong `dispose()` / `stop()`, đồng thời kiểm tra `this.clan != null` trong `dispose()` của 4 phó bản bang hội để gọi lặp `dispose()` không NPE.
- Không sửa schema DB hoặc giao thức client; quay lui bằng `git revert`.

## Các bước triển khai

1. Tạo [TaskScheduler.java](../../src/server/TaskScheduler.java) và tích hợp đóng ở [ShutdownCoordinator.java](../../src/server/ShutdownCoordinator.java).
2. Cập nhật `Logger`, `Util`, `Service`, `PVP`/`TraThu` và hai bản `TrainingService`.
3. Chuyển 6 lớp `BlackBallWar`, `DestronGas`, `MajinBuu14H`, `RedRibbonHQ`, `SnakeWay`, `TreasureUnderSea` sang tác vụ ngắn định kỳ có handle hủy.
4. Bổ sung `testTaskSchedulerAndLifecycle()` vào [TestSuite.java](../../test/TestSuite.java) kiểm tra:
   - 100 chu kỳ mở/đóng tác vụ phó bản mô phỏng + `Logger.fileLog` + `Util.setTimeout` không tích lũy thread mới hay key mồ côi.
   - Gia hạn hiệu ứng cùng `(playerId, effectId)` hủy hẹn giờ cũ: chỉ hết hạn theo thời điểm gia hạn mới nhất.
   - Lỗi ở một tác vụ / một phòng không dừng các tác vụ khác trong `TaskScheduler`.
   - Hàng đợi `fileLog` giới hạn không tạo executor mới và tôn trọng kích thước hàng đợi khi tràn.
   - `TraThu` hủy/thoát trước `3s` không kích `super.start()`; `dispose()` lặp ở phó bản không NPE và hủy task ngay.
5. Chạy `test\run-tests.ps1`, `build.bat`, cập nhật tài liệu + `CHANGELOG.md`.

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| 100 chu kỳ không rò rỉ luồng/tác vụ | Mở/đóng 100 chu kỳ vòng lặp phó bản giả, gọi 100 lần `Util.setTimeout` + `Logger.fileLog` + `TraThu` hủy sớm | Số luồng sau khi nghỉ quay về mức nền cố định; `activeTaskCount == 0`; `TraThu` bị hủy trước hạn không gọi `super.start()` | `testTaskSchedulerAndLifecycle` (`run-tests.ps1`, 3.057 assertion; `SKIP: symlink traversal check`): 100 chu kỳ đạt `activeLoops == 0`, thread giữ ổn định mức nền (`<= baseThreads + 4`), `TraThu.dispose()` hủy trước 3s không set `started` | Đạt unit test |
| Gia hạn hiệu ứng không bị hẹn giờ cũ gỡ | Lên lịch khóa `"effect:1:99"` trễ 120ms, sau 40ms gia hạn lại 250ms; đo trạng thái ở 160ms và 340ms | Tại 160ms hiệu ứng mới vẫn còn (`removed == false`); chỉ bị gỡ 1 lần sau 250ms tính từ lần gia hạn mới | `testTaskSchedulerAndLifecycle`: `staleRemovals == 0`, `renewedRemovals == 1`, `Service.NguyenTanTai_LogicEffect` thay 1 key duy nhất trên `DEFAULT` | Đạt unit test |
| Lỗi 1 tác vụ & giới hạn hàng đợi log | Ném `RuntimeException` trong 1 task định kỳ khi tác vụ khác đang chạy; đẩy quá tải vào `TaskScheduler` log queue có chặn worker | Tác vụ bình thường tiếp tục chạy đủ chu kỳ; queue bị giới hạn (`droppedFileLogs > 0`), không OOM/không tăng thread | `testTaskSchedulerAndLifecycle`: `healthyCount >= 3` khi task anh em ném exception, queue `cap=2` nhận `accepted <= 2` và `droppedFileLogs >= 6`, `Logger.fileLog` ghi xong `qa_p104_probe_log.txt` | Đạt unit test |
| 6 lớp phó bản/khu + `TrainingService` dùng scheduler chung | Khởi tạo và `dispose()` `DestronGas`, `RedRibbonHQ`, `SnakeWay`, `TreasureUnderSea`, `BlackBallWar`, `MajinBuu14H`; gọi `dispose()` lần 2 | Tất cả chạy qua `scheduleLoop`, hủy handle sạch khi `dispose()`, không NPE khi `dispose()` lặp hoặc `!Maintenance.isRunning` | `testTaskSchedulerAndLifecycle`: `BBW`/`Mabu14H` + 4 phó bản bang hội mở/đóng trả `activeLoops` về đúng mốc cũ, double `dispose()` không NPE; `build.bat` OK (`1.538.868` byte) | Đạt unit test (chờ server thật) |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Đọc `Logger`, `Util`, `Service`, `TraThu`, `PVP`, hai bản `TrainingService`, 6 lớp dungeon và `ShutdownCoordinator`; lập kế hoạch `P1-04`. | Chưa sửa mã. | **Đang triển khai** bước 1–5. |
| 16/12/2026 | Tạo `TaskScheduler` (pool định kỳ chung, hàng đợi `fileLog` giới hạn `1024`, khóa thế hệ chống hiệu ứng cũ gỡ hiệu ứng mới), chuyển `Logger`/`Util`/`Service`/`TraThu`/2 bản `TrainingService` và 6 lớp `BlackBallWar`, `DestronGas`, `MajinBuu14H`, `RedRibbonHQ`, `SnakeWay`, `TreasureUnderSea`, nối `ShutdownCoordinator.shutdown()`, thêm `testTaskSchedulerAndLifecycle`. | `run-tests.ps1` đạt **3.057 assertion** (`SKIP: symlink traversal check unavailable on this Windows account`); `build.bat` thành công ra `dist\NgocRongOnline.jar` (`1.538.868` byte). | **Chờ kiểm thử trên server thật** (diễn tập mở/đóng phó bản & tắt server). |

## Trước khi đánh dấu Done

- [ ] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng (đã đạt unit test `3.057` assertion; còn chờ kiểm thử thực tế các luồng dài hạn và phó bản trên server thật).
- [x] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [x] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md).
