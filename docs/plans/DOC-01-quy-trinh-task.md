# DOC-01 · Quy trình làm task

Ngày lập 15/12/2026 · Trạng thái **Done**

## Mục tiêu và hiện trạng

Mỗi task phải có kế hoạch trước khi sửa, bằng chứng kiểm thử sau khi sửa và nhật ký sau mỗi lượt làm việc. Người tiếp nhận phải biết phần nào còn thiếu để nghiệm thu.

- [Kế hoạch P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md) đã có tiêu chí cho từng mã. Năm mục P1-08, P2-02, P2-05, P2-06 và P2-10 có thay đổi trong thư mục làm việc và đang chờ kiểm thử.
- [Script QA](../../test/run-tests.ps1) biên dịch với `--release 17` rồi gọi [TestSuite.main](../../test/TestSuite.java). Bộ test có thể báo `SKIP` cùng với `PASS`. [build.bat](../../build.bat) ghi vào `dist/`, nơi Git đang theo dõi JAR.
- Dự án chưa có quy tắc chung, mẫu kế hoạch từng task hoặc changelog. Ví dụ, [TradePersistence.persist](../../src/services/func/TradePersistence.java) ghi dữ liệu cả hai người và lịch sử. Kiểm thử giả lập riêng lẻ chưa chứng minh dữ liệu đúng sau đăng nhập lại.

## Phương án và các bước

Đặt quy tắc bắt buộc ở gốc để áp dụng cho cả dự án. Mỗi mã có một kế hoạch dùng tiếp qua nhiều lượt. Changelog ghi từng lượt, còn tài liệu hướng dẫn mô tả cách làm hiện hành.

1. Viết `AGENTS.md`, hướng dẫn trong `docs/` và mẫu kế hoạch. Quy định rõ thời điểm được sửa mã và điều kiện được đánh dấu Done.
2. Tạo `CHANGELOG.md`, ghi lại hai lượt sửa trước theo các thay đổi đang có. Liên kết quy trình từ kế hoạch P0–P2.
3. Kiểm tra tài liệu và chạy QA trên mã hiện tại. Đóng gói trên bản sao riêng để bảo toàn JAR trong thư mục làm việc.
4. Ghi kết quả, ca bỏ qua và việc còn thiếu. Giữ mở các mã gameplay chưa đủ bằng chứng nghiệm thu.

## Tiêu chí nghiệm thu

- [x] [Quy tắc](../../AGENTS.md) và [mẫu](MAU.md) bao quát đọc mã, phương án, kế hoạch, triển khai, kiểm thử, sửa lỗi, viết tài liệu và cập nhật tiến độ.
- [x] [Hướng dẫn](../README.md) nêu cách ghi nhận cả lượt dở dang và cách tiếp tục cùng mã task.
- [x] Liên kết nội bộ và đường dẫn lệnh đúng. Đã rà thay đổi và ghi kết quả kiểm tra thực tế, tách riêng tình trạng của năm mục cũ.

## Nhật ký

| Ngày | Công việc | Kết quả |
|---|---|---|
| 15/12/2026 | Đọc mã, script, kế hoạch và trạng thái Git | Đã xác định phạm vi tài liệu, giữ nguyên mã game và JAR hiện có. |
| 15/12/2026 | Soạn quy tắc, mẫu, hướng dẫn và [changelog](../../CHANGELOG.md) | Đã liên kết từ kế hoạch P0–P2 và ghi lại hai lượt sửa trước. |
| 15/12/2026 | Kiểm tra trên Windows, JDK 21, biên dịch với `--release 17` | Kiểm tra tài liệu đạt. Kết quả QA chung bên dưới chưa đủ để nghiệm thu năm mục cũ. |

## Bằng chứng

- Đã rà các file mới, kiểm tra đích liên kết Markdown nội bộ trong sáu file và chạy `git diff --check`, `git diff --cached --check`. Git cảnh báo chuyển LF sang CRLF trên Windows.
- `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1` trả mã 0, đạt 979 assertion. Ca liên kết tượng trưng của P0-04 bị bỏ qua do quyền Windows. Ba lỗi SQL trong log khớp ca giả lập lỗi ghi và mã đơn vượt giới hạn trong `testConsignShopPersistenceAndConcurrency`.
- `build.bat` chạy trên bản sao của `src/`, `lib/` và script trong `build/doc01-package-qa/`, trả mã 0 và tạo JAR 1.452.567 byte. Trình biên dịch có cảnh báo `unchecked or unsafe operations`. Chưa chạy server, client hoặc kiểm thử tích hợp DB trong lượt này.
