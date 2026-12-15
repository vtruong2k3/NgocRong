# Quy tắc làm việc trong NRO_BLACK_GOKU

Áp dụng cho mọi task trong kho mã này, kể cả khi tiếp tục việc từ lượt trước. Viết kế hoạch, tài liệu và nhật ký bằng tiếng Việt, dùng UTF-8.

**Chỉ bắt đầu sửa mã sau khi đã đọc mã liên quan, chọn phương án và lưu kế hoạch trong dự án. Chỉ ghi Done khi đã kiểm thử đạt, rà lỗi và cập nhật đủ tài liệu.**

## 1. Đọc trước khi sửa

- Xem `git status --short` và diff liên quan để nhận biết phần việc đang làm. Giữ nguyên thay đổi ngoài phạm vi.
- Đọc [kế hoạch P0–P2](KE_HOACH_FIX_P0_P1_P2.md), [changelog](CHANGELOG.md) và kế hoạch riêng nếu task đã có. Dùng lại mã task qua các lượt.
- Lần theo luồng thực tế từ nơi gọi đến chỗ xử lý, ghi dữ liệu và trả kết quả. Đọc test, cấu hình và schema liên quan. Ghi lại lớp, hàm, hành vi hiện tại và nguyên nhân hoặc giả thuyết cần xác minh.

## 2. Chọn phương án và viết plan

- Tạo hoặc cập nhật `docs/plans/<MA-TASK>-<ten-ngan>.md` theo [mẫu](docs/plans/MAU.md) **trước khi thay đổi mã, test, cấu hình hoặc SQL**. Với task tài liệu, đọc tài liệu và mã được mô tả trước khi lập kế hoạch.
- Nêu mục tiêu, ý tưởng, lý do chọn, phạm vi file, rủi ro, các bước, tiêu chí nghiệm thu và cách kiểm tra từng tiêu chí. Xác định cách quay lui nếu thay đổi dữ liệu.
- Nếu phát hiện làm thay đổi hướng xử lý hoặc phạm vi, cập nhật plan trước khi triển khai tiếp.

## 3. Triển khai theo plan

- Chia thay đổi thành các bước có thể rà soát. Tuân theo cấu trúc dự án, giữ tương thích Java 17, giao thức client và dữ liệu cũ. Ghi riêng các thay đổi luật chơi, giá, tỉ lệ, quà và lịch đã được chốt.
- Với lỗi, bổ sung ca tái hiện để ngăn tái phát khi có thể tự động hóa. Nếu phải kiểm tra thủ công, ghi cách tái hiện, kết quả mong đợi và thực tế.

## 4. Test và kiểm tra lỗi sau khi sửa

- Sau khi sửa mã, chạy các ca liên quan và bộ test từ thư mục gốc bằng `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1`. Kiểm tra đóng gói bằng `build.bat` khi thay đổi mã phát hành, thư viện hoặc quy trình build.
- Rà diff, chạy `git diff --check`, kiểm tra cả file mới, đọc lỗi, cảnh báo và các ca bị bỏ qua. Với task chỉ sửa tài liệu, kiểm tra nội dung, liên kết, đường dẫn và lệnh được hướng dẫn.
- Sửa lỗi phát hiện trong phạm vi task rồi chạy lại các kiểm tra bị ảnh hưởng trên phiên bản cuối. Ghi lệnh, môi trường, kết quả, ca bỏ qua và bằng chứng vào plan. Không dùng kết quả của lần chạy cũ để kết luận cho mã mới.
- Khi có ghi dữ liệu, đối chiếu trước/sau trên môi trường thử và sau đăng nhập lại. Kiểm tra rollback, xác nhận lặp, chạy đồng thời và khởi động lại khi liên quan. Xem [hướng dẫn kiểm thử](docs/README.md).

## 5. Ghi lại mỗi lượt và đóng task

- **Sau mỗi lượt làm việc**, kể cả khi dở dang hoặc bị chặn, thêm một mục vào [CHANGELOG.md](CHANGELOG.md). Ghi ngày, mã, thay đổi, kết quả test, trạng thái, việc còn lại và liên kết đến plan. Giữ lịch sử các lượt trước.
- Cập nhật nhật ký trong plan, tài liệu liên quan trong `docs/` và tiến độ P0–P2 nếu có mã tương ứng. Tài liệu phải nêu cách dùng hoặc vận hành sau thay đổi, điều kiện, giới hạn và cách xử lý lỗi liên quan.
- Nếu còn lỗi, chưa chạy đủ kiểm tra bắt buộc hoặc thiếu bằng chứng, ghi **Đang làm**, **Chờ kiểm thử** hoặc **Bị chặn** cùng nguyên nhân và bước tiếp theo. Giữ checkbox `[ ]`.
- Chỉ ghi **Done** và đánh dấu `[x]` khi mọi tiêu chí có bằng chứng đạt, đã rà lỗi trên bản cuối, plan, docs và changelog đã cập nhật. Báo cho người dùng phần đã làm, kết quả kiểm tra và giới hạn còn lại.
