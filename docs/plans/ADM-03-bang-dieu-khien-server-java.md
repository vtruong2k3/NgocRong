# ADM-03 · Bảng điều khiển Java cho thông báo, EXP và bảo trì server

Ngày lập 16/12/2026 · Trạng thái **Done**

## Mục tiêu và hiện trạng

- Yêu cầu người dùng: tạo một giao diện menu Java trên phía server để quản trị viên có thể:
  1. Gửi thông báo toàn server (bao gồm thông báo bảo trì/thông báo chung tới người chơi online).
  2. Chỉnh tỉ lệ EXP toàn server (`Manager.RATE_EXP_SERVER`) ngay lúc server đang chạy.
  3. Nhấn bắt đầu bảo trì server (đếm ngược theo giây hoặc bảo trì ngay an toàn).
- Đã đọc [AGENTS.md](../../AGENTS.md), [CHANGELOG.md](../../CHANGELOG.md), [ServerManager.java](../../src/server/ServerManager.java), [Manager.java](../../src/server/Manager.java), [Maintenance.java](../../src/server/Maintenance.java), [ServerNotify.java](../../src/server/ServerNotify.java), [Service.java](../../src/services/Service.java) (`sendThongBaoAllPlayer`) và [NPoint.java](../../src/player/NPoint.java#L1523).
- Hiện trạng:
  - [ServerManager.java](../../src/server/ServerManager.java#L36-L37) có sẵn import `JFrame` và `JPanel` bỏ trống, chưa có cửa sổ điều khiển server; mọi thao tác đổi EXP phải sửa `Config.properties` rồi khởi động lại server, còn bảo trì chỉ bấm được qua NPC admin trong game.
  - `Manager.RATE_EXP_SERVER` đang khai báo `byte` không `volatile` và chưa có bước kiểm tra biên `1..100` ở một điểm cập nhật chung.
  - [Maintenance.java](../../src/server/Maintenance.java) đã có sẵn `startAfter(long, TimeUnit)`, `startImmediately()`, `isCountingDown()`, `isMaintenanceRunning()`, chỉ còn thiếu getter `getRemainingSeconds()` để giao diện hiển thị đếm ngược trực tiếp.

## Phương án

- Tách phần logic điều khiển khỏi giao diện Swing để kiểm thử được 100% không cần môi trường đồ họa:
  - Tạo [ServerAdminControl.java](../../src/server/ServerAdminControl.java):
    - `sendServerNotice(String message, NoticeMode mode)`: chuẩn hóa đầu vào, từ chối chuỗi rỗng hoặc quá 500 ký tự, phát tới toàn bộ người chơi qua thông báo giữa màn hình (`Service.sendThongBaoAllPlayer`), chữ chạy trên đỉnh (`ServerNotify.notify`) hoặc cả hai.
    - `updateExpRate(int rate, boolean announce)`: kiểm tra `1 <= rate <= 100` (tránh tràn `byte` sang số âm tại `NPoint.java#L1523`), cập nhật biến `volatile Manager.RATE_EXP_SERVER`, và gửi thông báo toàn server nếu bật `announce`.
    - `scheduleMaintenance(long seconds)` và `maintainImmediately()`: kiểm tra `1 <= seconds <= 86400`, ủy quyền cho `Maintenance` (chống bấm đếm ngược trùng hai lần), cung cấp `snapshot()` đọc online, session, EXP và trạng thái bảo trì.
  - Tạo [ServerControlFrame.java](../../src/server/ServerControlFrame.java) (Java Swing, `JFrame`):
    - Chỉ khởi chạy khi `!GraphicsEnvironment.isHeadless()` qua `launchIfDesktopSupported()` trên `SwingUtilities.invokeLater`, đảm bảo môi trường headless và bộ test không bị lỗi.
    - Bố cục rõ ràng gồm: thanh trạng thái live mỗi 1 giây (`Online`, `Sessions`, `EXP hiện tại`, `Trạng thái bảo trì`), khung nhập **Thông báo toàn server** kèm chọn kiểu gửi, khung **Chỉnh EXP toàn server** (`1..100` + các nút nhanh `x1/x2/x5/x10/x20/x50` + checkbox thông báo), và khung **Bảo trì server** (nhập số giây + nút nhanh `30s / 1 phút / 5 phút`, nút **Bảo trì đếm ngược**, nút **Bảo trì ngay** có hộp thoại xác nhận).
    - Nút đóng cửa sổ `X` hỏi ẩn bảng điều khiển thay vì `EXIT_ON_CLOSE` để tránh làm tắt đột ngột server khi chưa lưu Clan và Ký gửi; khi `ServerManager.close()` chạy thì gọi `ServerControlFrame.disposeIfOpen()` để thoát JVM gọn gàng.
- Cập nhật tối thiểu ở [Manager.java](../../src/server/Manager.java) (`volatile byte RATE_EXP_SERVER`), [Maintenance.java](../../src/server/Maintenance.java) (`getRemainingSeconds()`), và [ServerManager.java](../../src/server/ServerManager.java) (mở UI khi `run()`, đóng UI khi `close()`).
- Không sửa schema hay file cấu hình; quay lui bằng `git revert`.

## Các bước triển khai

1. Bổ sung `volatile` cho `RATE_EXP_SERVER` trong [Manager.java](../../src/server/Manager.java) và `getRemainingSeconds()` trong [Maintenance.java](../../src/server/Maintenance.java).
2. Tạo [ServerAdminControl.java](../../src/server/ServerAdminControl.java) và [ServerControlFrame.java](../../src/server/ServerControlFrame.java), nối vào [ServerManager.java](../../src/server/ServerManager.java).
3. Viết ca kiểm thử `testServerAdminControlPanel()` trong [TestSuite.java](../../test/TestSuite.java) kiểm tra: gửi thông báo (rỗng, quá dài `> 500`, `POPUP_ONLY`, `MARQUEE_ONLY`, `POPUP_AND_MARQUEE`), chỉnh EXP biên `0`, `1`, `100`, `101` + đọc lại `Manager.RATE_EXP_SERVER` + tự thông báo khi `announce = true`, và bảo trì (`0`, `-1`, `86401`, `30s`, bấm trùng lần 2 bị chặn, `maintainImmediately()`, snapshot trạng thái).
4. Chạy `test\run-tests.ps1`, kiểm tra đóng gói `build.bat`, rà diff và cập nhật plan + [CHANGELOG.md](../../CHANGELOG.md).

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| Gửi thông báo toàn server | Gọi `sendServerNotice` với chuỗi rỗng, `501` ký tự, chuỗi hợp lệ với 3 chế độ | Rỗng/quá dài trả `false` và không gửi; chế độ `POPUP_AND_MARQUEE`/`POPUP_ONLY`/`MARQUEE_ONLY` gọi đúng kênh tương ứng | `run-tests.ps1` (`testServerAdminControlPanel`) | Đạt (tự động) |
| Chỉnh EXP toàn server | Gọi `updateExpRate` với `0`, `-5`, `101`, `1`, `10`, `100` | Ngoài `1..100` trả `false` và giữ EXP cũ; hợp lệ cập nhật đúng giá trị, `announce=true` phát thông báo xN | `run-tests.ps1` (`testServerAdminControlPanel`) | Đạt (tự động) |
| Bảo trì đếm ngược & ngay | Gọi `scheduleMaintenance` với `0`, `86401`, `30`, gọi trùng lần 2, và `maintainImmediately()` trên `Maintenance.createForTest` | Ngoài biên hoặc gọi trùng trả `false`; đếm ngược đúng trên đồng hồ giả; `maintainImmediately()` gọi đóng server đúng 1 lần | `run-tests.ps1` (`testServerAdminControlPanel`) | Đạt (tự động) |
| Giao diện Swing khi chạy server | Build JAR, chạy `run.bat`, kiểm tra cửa sổ Swing mở trên desktop và thử bấm 3 chức năng + vào client xem thông báo / EXP / bảo trì | Hiện đủ nút, đổi EXP áp dụng ngay cho quái/nhân vật, thông báo hiện trên client, bảo trì lưu dữ liệu trước khi tắt | Đã build `dist\NgocRongOnline.jar` (`1497487` byte), người dùng chạy `run.bat` và test trực tiếp với client xác nhận đạt (`tôi test client oke hết rồi`) | Đạt (client) |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Đọc `ServerManager`, `Manager`, `Maintenance`, `ServerNotify`, `Service`, `NPoint`; lập kế hoạch `ADM-03`. | Chưa sửa mã. | **Đang triển khai** bước 1–4. |
| 16/12/2026 | Triển khai `ServerAdminControl`, `ServerControlFrame`, cập nhật `Manager.RATE_EXP_SERVER` (`volatile`), `Maintenance.getRemainingSeconds()`, `ServerManager`, và thêm `testServerAdminControlPanel` trong `test/TestSuite.java`. Cách dùng: chạy `run.bat` trên môi trường desktop để mở bảng điều khiển Swing; trên môi trường headless sẽ tự bỏ qua UI; đóng cửa sổ `X` chỉ ẩn bảng điều khiển để không tắt server đột ngột, hãy dùng nút bảo trì khi muốn tắt an toàn. | `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1` → `PASS: 1296 assertions` (`SKIP: symlink traversal check unavailable on this Windows account`); `build.bat` → `[OK] Build thanh cong: dist\NgocRongOnline.jar` (`1497487` byte). | **Chờ kiểm thử trực tiếp** trên `run.bat` + client thật. |
| 16/12/2026 | Người dùng đã chạy thử thực tế bảng điều khiển Swing cùng client và xác nhận hoạt động tốt; chốt hoàn tất `ADM-03`. Giới hạn: tính năng lưu toàn bộ bảng/hệ thống đồng bộ khi bảo trì (`P1-10`) vẫn theo dõi riêng ở kế hoạch `P0–P2`. | `run-tests.ps1`: `PASS: 1296 assertions`; `build.bat`: `dist\NgocRongOnline.jar` (`1497487` byte); người dùng xác nhận test trực tiếp OK. | **Done**. |

## Trước khi đánh dấu Done

- [x] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng (gồm chạy `run.bat` và test các nút Swing với client).
- [x] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [x] Đã cập nhật [changelog](../../CHANGELOG.md) và tài liệu liên quan.
