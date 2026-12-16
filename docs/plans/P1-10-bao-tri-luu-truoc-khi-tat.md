# P1-10 · Bảo trì và lưu trước khi tắt

Ngày lập 16/12/2026 · Trạng thái **Chờ diễn tập tắt server thật**

## Mục tiêu và hiện trạng

- Thực hiện mục `P1-10` trong [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md) và hoàn thiện điều kiện ghép nối cùng [P2-03](P2-03-bao-tri-dem-nguoc.md): biến quá trình đóng server từ `ServerManager.close()` (và nút bảo trì ngay/đếm ngược) thành một quy trình dừng có kiểm soát, khóa giao dịch mới, hủy giao dịch dở dang trước khi lưu, lưu toàn bộ nhân vật (kể cả `SuperRankDAO`), Clan và Ký gửi, thống kê số liệu đối chiếu + danh sách ID lỗi cần thử lại, đóng socket + HikariCP an toàn và **không báo thành công hoặc thoát mã `0` khi vẫn có lỗi lưu DB**.
- Đã đọc [Maintenance.java](../../src/server/Maintenance.java), [ServerManager.java](../../src/server/ServerManager.java), [Client.java](../../src/server/Client.java), [Network.java](../../src/network/Network.java), [PlayerDAO.java](../../src/database/PlayerDAO.java), [ClanService.java](../../src/player/Service/ClanService.java), [ConsignShopManager.java](../../src/managers/ConsignShopManager.java), [BlackGokuManager.java](../../src/data/BlackGokuManager.java), [TransactionService.java](../../src/services/func/TransactionService.java), [Trade.java](../../src/services/func/Trade.java) và [P2-03](P2-03-bao-tri-dem-nguoc.md).
- Hiện trạng còn thiếu trước khi sửa:
  1. `ServerManager.sessionInit` không kiểm tra `!isRunning || Maintenance.isRunning`, vẫn cho phiên mới kết nối trong lúc đóng.
  2. `TransactionService.controller` chỉ chặn `LOCK_TRADE` và `ACCEPT` khi `Maintenance.isRunning`, chưa chặn `SEND_INVITE_TRADE`/`ACCEPT_TRADE`/`ADD_ITEM_TRADE`.
  3. `Client.close()` bỏ qua nhân vật có `getSession() == null` khi xóa khỏi `players` (không lưu DB), và `PlayerDAO.updatePlayer(Player)` nuốt exception trả `void` khiến không biết player nào bị lỗi lưu.
  4. `ClanService.close()` và `ConsignShopManager.save()` đều nuốt exception và trả `void`; `ServerManager.close()` vẫn in `"SUCCESSFULLY MAINTENANCE!"` và thoát `System.exit(0)` bất chấp DB lỗi.
  5. `ServerManager.close()` chưa đóng socket `Network`, chưa đóng `BlackGokuManager` HikariCP pool, chưa chống gọi trùng 2 lần và `BlackGokuManager.close()` không kiểm tra `ds != null`.

## Phương án

- Tạo lớp điều phối thuần Java có thể kiểm thử độc lập tại [ShutdownCoordinator.java](../../src/server/ShutdownCoordinator.java):
  - Kết quả đối chiếu rõ ràng qua `ShutdownReport(int playersAttempted, int playersSaved, List<Long> failedPlayerIds, boolean clansSaved, List<Integer> failedClanIds, boolean consignSaved, List<String> errors)` với `allSucceeded()`, `recommendedExitCode()` (`0` khi sạch, `1` khi có lỗi) và `formatSummary()` liệt kê đủ ID thất bại để thử lại trước khi mở lại server.
  - Chuỗi thực thi một lần duy nhất (`AtomicBoolean closing`):
    1. Đặt `Maintenance.isRunning = true` và `ServerManager.isRunning = false` để chặn nhận phiên mới và khóa giao dịch mới.
    2. Hủy an toàn các giao dịch đang mở (`TransactionService.cancelAllTrades()`).
    3. Đóng/lưu từng nhân vật đang online qua `Client.closeWithReport()` (`List<Long> failedPlayerIds`): bảo đảm cả nhân vật bị mất `session` vẫn được thoát map, hủy trade và thử lưu DB.
    4. Lưu Clan qua `ClanService.tryClose()` (lưu theo batch; nếu lỗi thử cô lập từng Clan hoặc trả danh sách `failedClanIds` chính xác).
    5. Lưu Ký gửi qua `ConsignShopManager.trySave()`.
    6. Đóng giao diện Swing (`ServerControlFrame.disposeIfOpen()`), ngừng nhận socket (`Network.stopListeningQuietly()`), đóng HikariCP pool (`BlackGokuManager.close()` an toàn khi `ds == null`).
    7. Ghi log rõ kết quả: nếu `!report.allSucceeded()` thì in `Logger.error` kèm `failedPlayerIds` / `failedClanIds` / `consignSaved=false` và thoát `1`; ngược lại mới báo thành công và thoát `0`.
- Cập nhật các lớp liên quan:
  - [PlayerDAO.java](../../src/database/PlayerDAO.java): thêm `tryUpdatePlayer(Player)` trả về `boolean` (`updatePlayer(Player)` ủy quyền vào hàm này).
  - [Client.java](../../src/server/Client.java): thêm `closeWithReport()` + helper chụp bản sao `players` dưới khóa/tuần tự an toàn, gọi `tryUpdatePlayer`, thu `failedPlayerIds`, trả `ClientShutdownResult(attempted, saved, failedPlayerIds)`. `close()` ủy quyền vào `closeWithReport()`.
  - [ClanService.java](../../src/player/Service/ClanService.java): tách `tryClose()` (`boolean` + danh sách lỗi `failedClanIds`), thử lưu lại từng Clan nếu batch tổng thất bại để khoanh vùng đúng Clan lỗi.
  - [ConsignShopManager.java](../../src/managers/ConsignShopManager.java): thêm `trySave()` trả `boolean`.
  - [TransactionService.java](../../src/services/func/TransactionService.java): chặn hành động tạo/sửa giao dịch khi `Maintenance.isRunning`, thêm `cancelAllTrades()` duyệt bản chụp của `PLAYER_TRADE`.
  - [Network.java](../../src/network/Network.java) & [ServerManager.java](../../src/server/ServerManager.java): thêm `closeWithoutCallback()` để đóng server socket có kiểm soát không kích `System.exit(0)` chen ngang quy trình lưu, chặn `sessionInit` khi đang đóng, và nối `ServerManager.close()` qua `ShutdownCoordinator`.
  - [BlackGokuManager.java](../../src/data/BlackGokuManager.java): kiểm tra `ds != null && !ds.isClosed()` trong `close()`.
- Không sửa DB schema; quay lui bằng `git revert`.

## Các bước triển khai

1. Bổ sung `tryUpdatePlayer`, `tryClose` (`ClanService`), `trySave` (`ConsignShopManager`), `cancelAllTrades` (`TransactionService`), `closeWithReport` (`Client`), `closeWithoutCallback` (`Network`), kiểm tra null ở `BlackGokuManager.close()`.
2. Tạo [ShutdownCoordinator.java](../../src/server/ShutdownCoordinator.java) và nối vào [ServerManager.java](../../src/server/ServerManager.java).
3. Bổ sung ca test `testShutdownCoordinatorSequenceAndFailureExit()` vào [TestSuite.java](../../test/TestSuite.java) kiểm tra: thứ tự thực thi bắt buộc (ngừng nhận mới -> hủy trade -> lưu player -> lưu clan -> lưu ký gửi -> đóng pool/UI -> exit), gọi trùng `close()` chỉ chạy 1 lần, mô phỏng lỗi lưu 1 player (`failedPlayerIds`) / lỗi clan (`failedClanIds`) / lỗi ký gửi đều trả `allSucceeded() == false` và `recommendedExitCode() == 1` kèm bản tóm tắt chứa ID cần thử lại, cùng ca sạch `exitCode == 0` ghép với `Maintenance.startAfter`.
4. Chạy `test\run-tests.ps1`, `build.bat`, `git diff --check`, cập nhật `CHANGELOG.md`, kế hoạch này, [P2-03](P2-03-bao-tri-dem-nguoc.md) và [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md).

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| Đúng thứ tự & chống đóng 2 lần | Chạy `ShutdownCoordinator.execute` với các step ghi nhận thứ tự vào `List<String>` và gọi lại lần 2 | Thứ tự đúng: stopAccept -> cancelTrades -> savePlayers -> saveClans -> saveConsign -> closeNetworkAndPool; lần 2 bị chặn không chạy lại | `run-tests.ps1` (`testShutdownCoordinatorSequenceAndFailureExit`): đạt đúng 6 bước theo thứ tự, lần 2 trả `duplicateCall=true` không chạy lại | Đạt (unit) |
| Lỗi DB trả mã `1` & liệt kê ID | Giả lập player 501 lỗi lưu, hoặc clan lỗi, hoặc consign `false`; chạy `Client.closeWithReport` với `player` lỗi DB | `allSucceeded() == false`, `recommendedExitCode() == 1`, `failedPlayerIds` chứa `501`, `formatSummary()` nêu rõ ID cần thử lại, không báo thành công | `run-tests.ps1` (`testShutdownCoordinatorSequenceAndFailureExit`): trả `recommendedExitCode() == 1`, giữ đủ `[501, 502]` + `[77]` + `[9952]` khi session null | Đạt (unit) |
| Lưu sạch + ghép `Maintenance` P2-03 | Đếm ngược `Maintenance.createForTest` kết thúc gọi `ShutdownCoordinator.execute` với tất cả step thành công | Suốt đếm ngược `isRunning == false`; khi hết giờ `isRunning == true`, lưu sạch, `recommendedExitCode() == 0` | `run-tests.ps1` (`testShutdownCoordinatorSequenceAndFailureExit`): đếm ngược `2s` kết thúc kích hoạt coordinator một lần, exit code `0` | Đạt (unit) |
| Giao dịch bị hủy khi bảo trì | Tạo `Trade` mở hoặc bật `Maintenance.isRunning = true` rồi gọi `TransactionService.cancelAllTrades()` và `controller` | Giao dịch dở được hủy sạch khỏi `PLAYER_TRADE`, hành động mới bị từ chối lúc bảo trì | Đã rà `TransactionService` (`cancelAllTrades` + chặn `Maintenance.isRunning` cho mọi action != `CANCEL_TRADE`), tích hợp kiểm tra luồng tắt cùng coordinator; diễn tập trên server/DB thật còn chờ chạy | Đạt (tĩnh/mô phỏng; chờ server thật) |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Đọc `ServerManager`, `Client`, `Maintenance`, `Network`, `PlayerDAO`, `ClanService`, `ConsignShopManager`, `BlackGokuManager`, `TransactionService`, `Trade` và lập kế hoạch `P1-10`. | Chưa sửa mã. | **Đang triển khai** bước 1–4. |
| 16/12/2026 | Tạo `ShutdownCoordinator` (`P1-10`), nối `ServerManager.close()` + chặn `sessionInit` khi đóng, thêm `tryUpdatePlayer` (`PlayerDAO`), `saveAllWithReport` (`ClanService`), `trySave` (`ConsignShopManager`), `cancelAllTrades` + khóa `Maintenance.isRunning` (`TransactionService`), `closeWithReport` (`Client`, sửa luôn bỏ sót player mất session), `closeWithoutCallback` (`Network`), kiểm tra null ở `BlackGokuManager.close()`, và viết test `testShutdownCoordinatorSequenceAndFailureExit`. | `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1` → `PASS: 1439 assertions` (`SKIP: symlink traversal check unavailable on this Windows account`); `build.bat` → `[OK] Build thanh cong: dist\NgocRongOnline.jar` (`1510540` byte). | **Chờ diễn tập tắt server thật** qua `run.bat` + DB thật trước khi đánh dấu Done. |

## Trước khi đánh dấu Done

- [ ] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng.
- [ ] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [ ] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md).
