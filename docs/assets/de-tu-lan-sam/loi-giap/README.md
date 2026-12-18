# Lôi Giáp · Đệ tử VIP không cổ

[Hai nhịp đứng và cận cảnh hai hướng](dung.png) · [17 tư thế, ô cuối là ảnh đứng lật trái](tu-the.png) · [31 mảnh theo ID](../lan-sam-x4-frames-review.png)

Đây là ảnh ghép kiểm thử từ PNG do `IconProvider` trả về, không phải ảnh chụp V231. Hàng dưới của ảnh đứng lần lượt là x1, x2 và x3. Ở nhịp vai thấp, viền giáp ôm hai bên hàm; khi vai nâng lên, giáp không được che miệng. Đầu rời phải dừng ở cằm.

## Tạo lại ảnh

Từ thư mục gốc, trên Windows với PowerShell, System.Drawing và JDK hỗ trợ Java 17:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\scripts\prepare_lan_sam_icons.ps1
powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1
```

Lệnh đầu ghi lại 31 PNG trong [data/icon/x4](../../../../data/icon/x4/) và bảng mảnh theo ID. Sửa ảnh nguồn trước khi chạy; không sửa riêng PNG đầu ra. Hai ảnh ghép ở đầu trang là bằng chứng của lần kiểm thử, không tự cập nhật theo lệnh này.

| Nguồn | Cách đọc từ trái sang phải, từ trên xuống | ID xuất |
| --- | --- | --- |
| [Đầu](../parts-source/head-frames.png) | 2 ô 815×965. Thu nhỏ vào ô 96×112, hạ 5 px; hàng cuối của cằm là 105 và 107, tính từ 0. | 16093–16094 |
| [Thân giáp](body-frames.png) | 4×4 ô 104×88, cắt nguyên cỡ. | 16095–16110 |
| [Chân](legs-frames.png) | 4×4 ô 120×72, cắt 13 ô đầu, ba ô cuối trống. | 16111–16123 |

## Xem trong game và khôi phục

1. Bản này giữ `vsData=15`, part 1689–1691 và các độ dịch v15. Nếu đã dùng đúng [mapping v15](../../../../sql/detu_vip_lan_sam_parts.sql), không cần chạy SQL hay cấp lại đệ. Ba ảnh đứng là 16093, 16099 và 16111. Nếu máy chủ vẫn dùng mapping cũ, kiểm tra phiên bản và bản sao DB trước khi nâng cấp; không ghi đè cấu hình riêng.
2. Sao lưu dải 31 PNG cũ. Triển khai đủ 31 ảnh cùng lúc. Dùng chức năng bảo trì để lưu và dừng máy chủ trước khi khởi động lại từ thư mục gốc bằng `java -jar .\dist\NgocRongOnline.jar`. Việc này làm mới ảnh x1–x3 giữ trong bộ nhớ; ảnh không được đóng trong JAR.
3. Thoát hẳn V231. Nếu vẫn hiện áo vải hoặc cổ vuông, khi client đã đóng, chuyển riêng các tệp cache tương ứng 16093–16123 ra thư mục dự phòng ngoài `Data Game` (ví dụ `2Small16093` khi chơi x2), rồi mở lại. Không xóa cả thư mục, thông tin đăng nhập hay `NR_part`. Tên ảnh giữ nguyên nên chỉ đăng nhập lại không bảo đảm tải lại PNG.
4. Dùng đệ type 5 ở trạng thái thường. Xem đứng qua hai nhịp ở hai hướng, chạy, bay, đánh, tung chiêu, bật khiên rồi đăng nhập lại. Nếu còn lỗi, ghi mức zoom, ảnh và tư thế cụ thể để so với [bài kiểm tra điểm nối](../../../../test/DisciplePoseTest.java).
5. Muốn quay lại ngoại hình v15 trước Lôi Giáp, khôi phục đồng bộ 31 PNG đã sao lưu rồi làm mới bộ nhớ máy chủ và cache ảnh như trên. Không dùng rollback SQL để đổi hình cùng ID.
