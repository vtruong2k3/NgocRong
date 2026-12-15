# Nhật ký thay đổi

Mỗi lượt làm việc có một mục, mới nhất ở trên. Xem [quy trình và mẫu ghi](docs/README.md). Hai mục đầu tiên theo thời gian được tổng hợp lại từ [kế hoạch P0–P2](KE_HOACH_FIX_P0_P1_P2.md) và các thay đổi trong mã.

## Chưa phát hành

### 15/12/2026 · DOC-01 · Quy trình làm task · Done

- Thêm [quy tắc dự án](AGENTS.md), [mẫu plan](docs/plans/MAU.md) và [hướng dẫn](docs/README.md). Mỗi lượt làm việc đều phải cập nhật nhật ký, kể cả khi task còn mở.
- Đã kiểm tra các liên kết nội bộ, lệnh và diff. Trên mã hiện tại, `test/run-tests.ps1` đạt 979 assertion, bỏ qua một ca liên kết tượng trưng trên Windows. `build.bat` tạo JAR thành công trong bản sao riêng.
- [Kế hoạch và kết quả DOC-01](docs/plans/DOC-01-quy-trinh-task.md) ghi chi tiết kiểm tra. Năm mục ở hai lượt trước vẫn chờ nghiệm thu riêng.

### 15/12/2026 · P2-02, P2-05 · Rồng Thần và Đại hội võ thuật · Chờ kiểm thử

- Menu điều ước 1 sao chuyển theo vòng 1 → 2 → 3 → 1. Người triệu hồi có thể chọn nâng quần của mình hoặc đệ. Điều ước vàng cộng tối đa 10 tỷ, giới hạn tổng số dư ở 200 tỷ.
- Trận đấu tính 180 giây từ lúc bắt đầu thi đấu, lấy mức thưởng khi ghép trận và chặn quyết toán lặp.
- Lượt sửa này đã chạy `git diff --check`, chưa chạy build hoặc test. Cần thử các trang, giới hạn trang bị, hết giờ, mất kết nối, cả 5 hạng giải và các cách kết thúc trận. Quy tắc tiêu ngọc khi hết giờ hoặc ngắt kết nối còn chờ chốt.

### 15/12/2026 · P1-08, P2-06, P2-10 · Boss, trang bị và kẻ thù · Chờ kiểm thử

- Chuyển thời gian chờ của boss sang vòng cập nhật, sửa điều kiện gỡ mù và thông báo chết lặp. Giới hạn chỉ số boss kho báu sau khi nhân bằng `long`.
- Kiểm tra ô trang bị và chỗ trống trước khi cất đồ. Đối chiếu đúng ID khi thêm kẻ thù.
- Lượt sửa này đã chạy `git diff --check`, chưa chạy build hoặc test. Cần kiểm tra hồi sinh, người mới vào khu, cấp 1/10/11/110, rương đầy và dữ liệu sau đăng nhập lại.
