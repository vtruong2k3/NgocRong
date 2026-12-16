# P0-12 · Giao dịch trực tiếp giữa hai người (`TransactionService` & `Trade`)

Ngày lập 16/12/2026 · Trạng thái **Chờ kiểm thử DB/client thật**

## Mục tiêu và hiện trạng

- Hoàn thiện và kiểm thử end-to-end luồng `Trade` / `TransactionService` theo `P0-12` trong [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md) (nối tiếp phần nền `P0-06`: `TradePersistence`, `TradeApproval`, `TradeSettlement`).
- Đã đọc [Trade.java](../../src/services/func/Trade.java), [TransactionService.java](../../src/services/func/TransactionService.java), [TradePersistence.java](../../src/services/func/TradePersistence.java), [TradeApproval.java](../../src/services/func/TradeApproval.java), [TradeSettlement.java](../../src/services/func/TradeSettlement.java), [HistoryTransactionDAO.java](../../src/database/HistoryTransactionDAO.java), [Template.java](../../src/player/system/Template.java) và đối chiếu schema bảng `history_transaction` trong [nro.sql](../../nro.sql) lẫn MariaDB `nroblackgoku` (`ENGINE=InnoDB`, `id` có `PRIMARY KEY` + `AUTO_INCREMENT`).
- Hiện trạng còn thiếu / cần hoàn thiện trên [Trade.java](../../src/services/func/Trade.java) và [TransactionService.java](../../src/services/func/TransactionService.java):
  1. `Trade` chưa kiểm tra hai người còn sống, còn kết nối và còn trong cùng một `Zone` (`tradeZone`) ở các bước `openTabTrade`, `addItemTrade`, `lockTran`, `acceptTrade`, `startTrade`, `update` → người chơi có thể đổi map/khu hoặc tử vong giữa chừng mà giao dịch vẫn hoàn tất.
  2. `TransactionService.controller` chuyển cứng `quantity == 0 -> 1` trước khi kiểm tra bản chất vật phẩm; cần giới hạn quy ước client cũ (`0 -> 1`) ở [Trade.addItemTrade](../../src/services/func/Trade.java) chỉ cho vật phẩm đơn chiếc (`!item.template.isUpToUp || item.quantity == 1`), từ chối an toàn `quantity == 0` với vật phẩm xếp chồng nhiều cái (`isUpToUp && item.quantity > 1`), trong khi giữ `index == -1, quantity == 0` để đặt lại vàng giao dịch về `0`.
  3. Đoạn tách stack cho receiver `version < 222` và bình thường đang lặp 3 khối giống nhau trong `Trade.addItemTrade`.
  4. `Trade` lấy trực tiếp `BlackGokuManager.getConnection()` nên [TestSuite.java](../../test/TestSuite.java) mới chỉ test rời `TradeApproval` / `TradeSettlement` / `TradePersistence`, chưa test trực tiếp chu trình thật của `Trade` (khóa -> sửa đề nghị mở khóa -> xác nhận lặp -> đổi khu/hết giờ -> lỗi túi đầy -> lỗi DB kích hoạt `skipDatabaseSaveAfterTradeFailure` và kick cả hai phiên).

## Phương án

- Cập nhật [Trade.java](../../src/services/func/Trade.java):
  - Thêm `TradeConnectionSupplier` mặc định trỏ tới `BlackGokuManager::getConnection` và constructor package/public phục vụ test kết nối giả lập.
  - Bổ sung `tradeZone` và kiểm tra `areParticipantsReadyInSameZone()` (không đang `Maintenance.isRunning`, hai người khác null/khác nhau, còn session, còn sống, cùng `zone` ban đầu); nếu vi phạm ở `openTabTrade`, `addItemTrade`, `lockTran`, `acceptTrade`, `update` hoặc `startTrade`, hủy sạch giao dịch (`cancelTrade()`), dọn `PLAYER_TRADE` và `idMark.setPlayerTradeId(-1)`.
  - Chuẩn hóa quy ước `quantity == 0` đúng ngữ cảnh vật phẩm đơn chiếc (`!item.template.isUpToUp || item.quantity == 1`), rút gọn 3 nhánh staging thành helper `stageOfferedItem(...)`, bổ sung `tradeId` UUID để truy vết trong log.
- Cập nhật [TransactionService.java](../../src/services/func/TransactionService.java):
  - Gỡ ép cứng `quantity == 0 -> 1` ở tầng `controller` để `Trade.addItemTrade` quyết định theo `ItemTemplate.isUpToUp`.
  - Khi `SEND_INVITE_TRADE` / `ACCEPT_TRADE`: kiểm tra thêm `!pl.isDie() && !plMap.isDie() && pl.zone != null && pl.zone.equals(plMap.zone)`.
- Thêm ca test tích hợp `testTradeEndToEndWorkflow()` vào [TestSuite.java](../../test/TestSuite.java) kiểm tra trọn vòng đời `Trade` (đã có `HistoryTransactionDAO` schema InnoDB khớp sẵn trên DB; chưa tạo bảng `trade_business_id` mới để giữ tương thích schema cũ — ghi rõ giới hạn này).
- Không sửa schema SQL; quay lui bằng `git revert`.

## Các bước triển khai

1. Cập nhật [Trade.java](../../src/services/func/Trade.java) và [TransactionService.java](../../src/services/func/TransactionService.java).
2. Thêm `testTradeEndToEndWorkflow()` vào [TestSuite.java](../../test/TestSuite.java).
3. Chạy `test\run-tests.ps1`, `build.bat`, `git diff --check`, cập nhật `CHANGELOG.md`, kế hoạch này và [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md).

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| Khóa đề nghị, sửa đề nghị & chống xác nhận lặp | P1 xác nhận trước khi khóa; hai bên khóa; P1 đồng ý 2 lần; P2 sửa đề nghị -> phải khóa lại; chốt đủ hai bên qua fake JDBC | Chưa khóa không chốt; xác nhận 2 lần cùng 1 bên không hoàn tất; sửa đề nghị reset lock/accept; commit thành công cập nhật cả hai túi + vàng + lịch sử | `run-tests.ps1` (`testTradeEndToEndWorkflow`): chặn chưa khóa, sửa đề nghị xóa `accept=0`, chống xác nhận lặp, chốt 1 lần với túi và vàng hai bên khớp | Đạt (unit/JDBC giả) |
| Quy ước `quantity = 0` & túi đầy/biến động RAM | Đưa món đơn chiếc `isUpToUp=false` với `quantity=0`; đưa stack `isUpToUp=true, qty=5` với `quantity=0`; cho 1 bên đổi vàng/túi hoặc túi nhận đầy trước khi chốt | Đơn chiếc nhận `1`; stack `qty=5` bị từ chối; biến động túi/vàng -> `FAIL_STALE_INVENTORY`, túi đầy -> hoàn nguyên hai bên, tổng tài sản bảo toàn | `run-tests.ps1` (`testTradeEndToEndWorkflow` + `testTradeSettlement`): đơn chiếc `0->1`, stack `5` từ chối `0`, biến động vàng chặn `FAIL_STALE_INVENTORY` | Đạt (unit) |
| Đổi khu / rời map / hết 180s / bảo trì | Di chuyển P1 sang zone khác hoặc vượt 180s hoặc bật `Maintenance.isRunning` rồi gọi `update()`/`lockTran()`/`acceptTrade()` | Giao dịch bị hủy, hai `PLAYER_TRADE` và `playerTradeId` được dọn sạch, không thay đổi ví/túi | `run-tests.ps1` (`testTradeEndToEndWorkflow`): đổi `zone` hủy giao dịch trong `update()`, nhân vật tử vong (`hp=0`) hủy ngay trong `lockTran()`, xóa sạch `PLAYER_TRADE` | Đạt (unit) |
| Rollback DB khi chốt giao dịch | Giả lập `HistoryTransactionDAO.insert` lỗi trên `fakeCon` qua `Trade` | Không ghi vào RAM `player1`/`player2`, bật `skipDatabaseSaveAfterTradeFailure=true` và ngắt kết nối cả hai bên | `run-tests.ps1` (`testTradeEndToEndWorkflow` + vá NPE `Trade.dispose` khi `idMark == null` sau `kickSession`): rollback `1`, `commits=0`, cả hai bên bật `skipDatabaseSaveAfterTradeFailure`, `PLAYER_TRADE` sạch | Đạt (unit/JDBC giả) |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Đọc `Trade`, `TransactionService`, `TradePersistence`, `TradeApproval`, `TradeSettlement`, `HistoryTransactionDAO`, `Template` và kiểm tra schema `history_transaction` trên MariaDB `nroblackgoku` (`InnoDB`, `id AUTO_INCREMENT`); lập kế hoạch `P0-12`. | Chưa sửa mã. | **Đang triển khai** bước 1–3. |
| 16/12/2026 | Hoàn thiện `Trade` (`TradeConnectionSupplier`, `tradeZone`, `areParticipantsReadyInSameZone`, chuẩn hóa `quantity=0` theo `isUpToUp`, `stageOfferedItem`, `tradeId`, **sửa NPE ở `Trade.dispose()` sau `kickSession` lỗi DB**), cập nhật `TransactionService` & `ServerManager.recordDisconnect`, và thêm `testTradeEndToEndWorkflow` trong `TestSuite.java`. | `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1` → `PASS: 1459 assertions` (`SKIP: symlink traversal check unavailable on this Windows account`); `build.bat` → `[OK] Build thanh cong: dist\NgocRongOnline.jar` (`1511749` byte). | **Chờ kiểm thử DB/client thật** (2 client đồng thời trên server thật và bảng mã giao dịch bền vững nếu bổ sung schema). |

## Trước khi đánh dấu Done

- [ ] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng (gồm kiểm thử DB/client thật và quy chế mã giao dịch bền vững nếu bổ sung cột DB riêng).
- [ ] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [ ] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md).
