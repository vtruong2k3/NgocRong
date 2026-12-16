# P1-05 · Vòng đời kết nối và thứ tự thông điệp (`Session` / `QueueHandler` / `Sender`)

Ngày lập 16/12/2026 · Trạng thái **Chờ kiểm thử trên server/client thật**

## Mục tiêu và hiện trạng

- Thực hiện mục `P1-05` trong [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md): đo đạc số luồng tạo ra so với số luồng thực chạy sau bắt tay, kích thước hàng đợi vào/ra và thời gian chờ; bảo đảm đóng socket, dừng đọc/ghi, dọn hàng đợi và bỏ đăng ký **đúng một lần**; thay vòng dò `33 ms` bằng cơ chế chặn có đánh thức khi đóng; giữ xử lý nối tiếp FIFO từng phiên, chặn tăng hàng đợi vô hạn khi client đọc chậm và giữ nguyên giao thức.
- Đã đọc [Session.java](../../src/network/Session.java), [Collector.java](../../src/network/Collector.java), [QueueHandler.java](../../src/network/QueueHandler.java), [Sender.java](../../src/network/Sender.java), [SessionManager.java](../../src/network/SessionManager.java), [Network.java](../../src/network/Network.java), [MySession.java](../../src/network/MySession.java), [ISession.java](../../src/interfaces/ISession.java) và [Client.java](../../src/server/Client.java#L238-L250).
- Hiện trạng phát hiện qua đọc mã:
  1. `Network.run()` (`Network.java:124-125`) luôn gọi `SessionManager.gI().putSession(session)` kể cả khi `acceptHandler.sessionInit(session)` đã gọi `is.disconnect()` do bảo trì/đóng cổng/giới hạn IP — tạo ra phiên mồ côi vĩnh viễn trong `SessionManager`.
  2. `Session.disconnect()` và `Session.dispose()` không đồng bộ/idempotent (`Session.java:143-181`): `Collector.run()` gọi cả `acceptHandler.sessionDisconnect(session)` lẫn `this.session.disconnect()`, dễ gây double disconnect, NPE khi `this.session`/`this.sender`/`this.socket` bị gán `null` từ luồng khác và trừ trùng bộ đếm IP.
  3. `QueueHandler.run()` (`38`) và `Sender.run()` (`49`) đều dùng `LinkedBlockingDeque` + `poll(5, TimeUnit.SECONDS)` + `Thread.sleep(33 ms)`, vừa dò vòng 33 ms vô ích khi rỗi vừa đóng chậm/khó đánh thức tức thì; `QueueHandler.addMessage` kiểm tra `< 500` không nguyên tử và bỏ rơi `Message` không gọi `cleanup()`; `Sender.messages` **không hề giới hạn dung lượng** (client đọc chậm làm hàng đợi phình vô hạn tới OOM).
  4. `Session` tạo sẵn 3 đối tượng `Thread` (`tSender`, `tCollector`, `tQueueHandler`) ngay trong constructor trước bắt tay (`tQueueHandler` không đặt tên), trong đó `tSender` chỉ được start sau gói `GET_SESSION_ID` (`MySession.sendKey()`), nhưng `Session` chưa phân biệt số luồng đã tạo với số luồng thực sự chạy sau bắt tay cũng như chưa có số đo hàng đợi vào/ra và thời gian chờ.
  5. `SessionManager` dùng `ArrayList` không đồng bộ (gây `ConcurrentModificationException` khi duyệt cùng `Client.update()`) và `findByID(id)` giả định danh sách luôn tăng dần.

## Phương án

- Tạo lớp đo đạc [NetworkMetrics.java](../../src/network/NetworkMetrics.java): ghi nhận luồng cấp phát vs luồng thực chạy (`threadsCreated`, `collectorsStarted`, `queueHandlersStarted`, `sendersStarted`, `*Active`, `handshakesCompleted`), độ sâu hiện tại & cực đại hàng đợi vào/ra (`inboundQueueDepth`, `maxInboundQueueDepth`, `outboundQueueDepth`, `maxOutboundQueueDepth`), tổng gói đã xử lý/bỏ rơi (`inboundProcessed`, `inboundDropped`, `outboundSent`, `outboundDropped`), thời gian chờ trong hàng đợi (`lastInboundWaitMs`, `maxInboundWaitMs`, `lastOutboundWaitMs`, `maxOutboundWaitMs`) và số lần đóng/dọn dẹp một lần (`disconnectsExecuted`, `disposesExecuted`, `slowClientDisconnects`).
- Cập nhật [QueueHandler.java](../../src/network/QueueHandler.java) và [Sender.java](../../src/network/Sender.java):
  - Dùng `LinkedBlockingQueue<Packet>` FIFO có giới hạn (`INBOUND_CAPACITY = 500`, `OUTBOUND_CAPACITY = 2048` mặc định, có thể truyền giới hạn riêng khi kiểm thử client đọc chậm).
  - Thay vòng dò `33 ms` bằng `queue.take()` kết hợp gói đánh thức `SENTINEL`: tiêu tốn 0% CPU khi rỗi, xử lý nối tiếp FIFO chặt chẽ trong một phiên, ghi chính xác thời gian chờ (`System.nanoTime() - enqueuedNanos`).
  - Khi `close()` chạy: đặt `closed = true`, rút sạch và `cleanup()` toàn bộ `Message` tồn đọng để trả bộ nhớ ngay, đưa `SENTINEL` vào hàng đợi và đánh thức luồng xử lý tức thì (hỗ trợ `attachWorkerThread(Thread)`).
  - Khi hàng đợi vào đầy (`addMessage`) hoặc không còn kết nối: `cleanup()` `Message` bị từ chối và tăng `inboundDropped`.
  - Khi hàng đợi ra ở `Sender` đầy (`client đọc chậm`): `cleanup()` gói bị tràn, tăng `outboundDropped`, và ngắt phiên có kiểm soát (`slowClientDisconnects`) khi vượt ngưỡng tràn cấu hình được (`disconnectAfterOutboundDrops`) thay vì để hàng đợi phình vô hạn.
  - Bảo vệ `Sender.doSendMessage` trước `closed`/`dos == null`/`sendCollect == null`.
- Cập nhật [Session.java](../../src/network/Session.java), [Collector.java](../../src/network/Collector.java), [SessionManager.java](../../src/network/SessionManager.java), [Network.java](../../src/network/Network.java) và [Client.java](../../src/server/Client.java):
  - `Session`: đồng bộ/idempotent `disconnect()` và `dispose()` bằng `AtomicBoolean disconnected`/`disposed`; tách idempotent start cho `startCollect()`, `startQueueHandler()`, `startSend()` (chỉ start nếu chưa `disconnected`, đặt tên `"QueueHandler - IP : ..."` rõ ràng, chỉ đếm luồng thực sự `.start()`); gắn `attachThread` cho `QueueHandler`/`Sender` để `close()` đánh thức ngay lập tức kể cả khi `startSend()` chưa từng chạy (ngắt trước bắt tay).
  - `Collector`: kiểm tra `!closed` và giữ tham chiếu cục bộ an toàn cho `ISession`/`QueueHandler` trước khi kết thúc; ngắt socket/EOF gọi `acceptHandler.sessionDisconnect` và `session.disconnect()` thông qua cờ idempotent của `Session`.
  - `SessionManager`: thay `ArrayList` bằng `CopyOnWriteArrayList<ISession>` + `ConcurrentHashMap<Long, ISession>` cho `findByID`, `putSession` từ chối phiên chưa `isConnected()` hoặc trùng lặp, `removeSession` trả `boolean` chính xác, thêm `getSessionsSnapshot()`; cập nhật `Client.update()` duyệt qua snapshot.
  - `Network.run()`: chỉ gọi `SessionManager.gI().putSession(session)` nếu `session.isConnected()` (tránh đăng ký phiên bị `sessionInit` từ chối).
- Không sửa giao thức client hoặc schema DB; quay lui bằng `git revert`.

## Các bước triển khai

1. Tạo [NetworkMetrics.java](../../src/network/NetworkMetrics.java).
2. Cập nhật [QueueHandler.java](../../src/network/QueueHandler.java), [Sender.java](../../src/network/Sender.java), [Collector.java](../../src/network/Collector.java), [Session.java](../../src/network/Session.java), [SessionManager.java](../../src/network/SessionManager.java), [Network.java](../../src/network/Network.java) và [Client.java](../../src/server/Client.java).
3. Thêm ca test `testNetworkSessionLifecycleAndOrdering()` vào [TestSuite.java](../../test/TestSuite.java) kiểm chứng:
   - Ngắt kết nối trước bắt tay (`startCollect` + `startQueueHandler`, chưa `startSend`): không start `tSender`, `disconnect()` 2 lần đồng thời chỉ dọn và `removeSession` đúng một lần, không còn phiên mồ côi trong `SessionManager`.
   - Ngắt sau bắt tay (`startSend` đã chạy): phân biệt được `threadsCreated` vs `sendersStarted`, sau `disconnect()` cả 3 luồng thoát nhanh (`< 500 ms` thay vì đợi kẹt `poll`/`33ms`), hàng đợi vào/ra được làm rỗng.
   - Kết nối lại & thứ tự FIFO + tải tài nguyên burst: 50 gói gửi vào `QueueHandler` và 50 gói gửi ra `Sender` qua loopback TCP giữ nguyên thứ tự `0..49`, ghi nhận `maxWaitMs` và độ sâu hàng đợi.
   - Client đọc chậm / tràn hàng đợi `Sender`: với giới hạn `outboundCapacity = 8`, bơm tràn không làm hàng đợi vượt `8`, tăng `outboundDropped` và tự ngắt phiên đọc chậm sạch sẽ (`SessionManager` về `0`).
   - `Network.sessionInit` từ chối không để lọt phiên mồ côi vào `SessionManager`; `SessionManager.findByID` tra chính xác bất kể thứ tự ID.
4. Chạy `test\run-tests.ps1`, `build.bat`, cập nhật tài liệu + `CHANGELOG.md`.

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| Ngắt trước/sau bắt tay & dọn đúng 1 lần | Tạo `Session` qua TCP loopback, ngắt trước bắt tay (`!isSenderStarted`) và sau bắt tay; gọi `disconnect()` đồng thời 2 lần | Trước bắt tay không start `tSender`; sau `disconnect()` mọi luồng dừng nhanh, `SessionManager` về `0`, `removeSession` chạy đúng 1 lần | `testNetworkSessionLifecycleAndOrdering` (`run-tests.ps1`, 3.245 assertion; `SKIP: symlink traversal check`): `sendersStarted == 0` trước bắt tay, `disconnectsExecuted == 1`, `disposesExecuted == 1` | Đạt unit/loopback test |
| Thứ tự FIFO & không dùng vòng dò 33ms | Đẩy 50 gói đánh số `0..49` qua `QueueHandler` và `Sender` rồi đóng ngay | Nhận đủ `0..49` đúng thứ tự; đo được `maxQueueDepth` và thời gian chờ; đóng phiên thoát tức thì | `testNetworkSessionLifecycleAndOrdering`: đủ `0..49` vào/ra đúng FIFO, `disconnect` + dừng toàn bộ thread `< 1s`, `inboundQueueDepth == 0`, `outboundQueueDepth == 0` | Đạt loopback TCP test |
| Client đọc chậm không phình hàng đợi | Cấu hình `Sender` với `maxOutboundCapacity = 8` và `Socket` phía nhận ngừng đọc khi bơm `500` gói | Hàng đợi ra không vượt quá `8`, tăng `outboundDropped`, tự ngắt phiên đọc chậm và dọn `SessionManager` về `0` | `testNetworkSessionLifecycleAndOrdering` (`cap=6, threshold=3`): `maxObservedQueue <= 6`, `slowClientDisconnects == 1`, `outboundDropped >= 3`, tự ngắt sạch | Đạt unit/loopback test |
| `SessionManager` an toàn đa luồng & không phiên mồ côi | Gọi `putSession` với phiên đã ngắt, `findByID` không theo thứ tự ID và cập nhật đồng thời | Phiên đã ngắt bị từ chối; `findByID` tìm đúng; không `ConcurrentModificationException` | `testNetworkSessionLifecycleAndOrdering` + `build.bat` OK (`dist\NgocRongOnline.jar` `1.550.657` byte) | Đạt unit test (chờ tải nhiều client thật) |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Đọc `Session`, `Collector`, `QueueHandler`, `Sender`, `SessionManager`, `Network`, `MySession`, `ISession`, `Client`; lập kế hoạch `P1-05`. | Chưa sửa mã. | **Đang triển khai** bước 1–4. |
| 16/12/2026 | Tạo `NetworkMetrics` và `BoundedPacketQueue`, cập nhật `Session`/`Collector`/`QueueHandler`/`Sender`/`SessionManager`/`Network`/`Client.update()` và sửa race đồng bộ đếm độ sâu hàng đợi trong `BoundedPacketQueue` + race dọn khóa trong `TaskScheduler`. Thêm `testNetworkSessionLifecycleAndOrdering`. | `run-tests.ps1` đạt **3.245 assertion** (`SKIP: symlink traversal check unavailable on this Windows account`); `build.bat` thành công ra `dist\NgocRongOnline.jar` (`1.550.657` byte). | **Chờ kiểm thử tải nhiều client thật** trước khi cam kết số người online. |

## Trước khi đánh dấu Done

- [ ] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng (đã đạt loopback TCP & unit test `3.245` assertion; còn chờ đo khả năng phục vụ với nhiều client thật cùng lúc).
- [x] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [x] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md).
