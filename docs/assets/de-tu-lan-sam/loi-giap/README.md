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

## Trang cá nhân → Đệ tử

Đây là bảng xem trang bị, chỉ số và kỹ năng, không phải menu cấp đệ của admin. Nếu đã có đủ 31 mảnh v15 trên bản đồ, chỉ cần triển khai bản server mới và [chân dung 16124](../../../../data/icon/x4/16124.png) vào đúng thư mục ảnh x4. Chân dung 216×216 là tệp độc lập, không do script tách 31 mảnh tạo lại.

1. Lưu dữ liệu và dừng máy chủ bằng chức năng bảo trì. Nếu chạy từ IDE, biên dịch lại và chạy `server.ServerManager`; nếu dùng JAR, chạy `java -jar .\dist\NgocRongOnline.jar` từ gốc dự án. Chỉ chọn một cách.
2. Đăng nhập lại V231 để nhận bảng chân dung mới. Khi `head_avatar` chưa có đầu 1689, server gửi thêm cặp 1689 → 16124. Nếu đã có cấu hình riêng, server giữ cấu hình đó. Không cần chạy SQL, xóa cache, đổi phiên bản hay cấp lại đệ.
3. Mở Đệ tử, kiểm tra chân dung, HP/KI, sức đánh, trạng thái, trang bị và cuộn tới cuối danh sách. Đệ VIP hiển thị 5 ô theo mốc dưới đây; đệ thường giữ 4 ô. Thử thay trang bị, đóng mở lại bảng và đăng nhập lại.
4. Nếu vẫn trống, kiểm tra đang chạy đúng bản server, đúng thư mục ảnh và `SELECT head_id, avatar_id FROM head_avatar WHERE head_id = 1689;`. Không có dòng nào là hợp lệ trên bản mới; nếu có dòng, kiểm tra PNG theo chính ID đó. Nếu vẫn lỗi, ghi lại loại đệ, mức zoom, ảnh bảng và log lúc bấm. Để quay lui, dùng lại JAR cũ hoặc biên dịch bản `b5a8c1cb`, sau đó đăng nhập lại; không cần phục hồi DB.

## Sức mạnh mở chiêu VIP

Tính theo **sức mạnh của đệ tử**, không phải của chủ hay số điểm tiềm năng. Khi chưa đạt, mỗi ô hiện dấu hỏi và dòng yêu cầu. Đạt đúng mốc là dùng được, không cần sách mở chiêu. Đóng và mở lại bảng Đệ tử để xem số liệu mới.

| Ô | Chiêu cố định | Mốc mở |
| --- | --- | --- |
| 1 | Chiêu đấm Dragon | Có ngay |
| 2 | Kamejoko | 150 triệu |
| 3 | Thái Dương Hạ San | 1,5 tỷ |
| 4 | Biến hình | 20 tỷ |
| 5 | Khiên năng lượng | 40 tỷ |

Đệ mới nhận ở 1,5 triệu chỉ dùng Dragon. Đệ tiến hóa giữ sức mạnh đang có nên mở ngay những ô đủ mốc. Đệ cũ có sẵn cả 5 chiêu cũng áp dụng quy tắc này, không mất cấp đã nâng. Sách không bị trừ khi ô còn khóa. Bộ chiêu cố định không đổi được qua điều ước. Nếu sức mạnh chạm trần trước mốc, kiểm tra giới hạn sức mạnh **của đệ** tại Quốc Vương, không phải cấp của chủ.

Áp dụng bản server mới theo bước 1 ở trên rồi đăng nhập lại, không cần SQL hay cấp lại đệ. Nếu đủ sức mạnh nhưng ô báo “Chưa có kỹ năng”, kiểm tra dữ liệu chiêu đã lưu thay vì cấp đè lên đệ hiện tại. Muốn bỏ riêng luật mở chiêu, dùng lại JAR đã sao lưu sau bản sửa giao diện, không khôi phục DB.

## Kiểm tra dáng chân và chiêu lúc farm

- [Chân 16111](../../../../data/icon/x4/16111.png) là ô đầu của atlas chân, dùng cho hai nhịp đứng, chưởng và khiên. Hai ủng phải cùng chạm đất, thấy rõ đùi dưới đai và giáp gối ở cả hai hướng. Nếu đã có bộ Lôi Giáp cũ, cập nhật JAR hoặc biên dịch lại mã server và thay đúng PNG này. Không đổi SQL, `part` hay ID ảnh. Sau khi khởi động lại server, nếu V231 vẫn hiện chân cũ, đóng game và chuyển **riêng** tệp `2Small16111` (x2, thay số đầu theo zoom) ra thư mục dự phòng ngoài `Data Game`, sau đó đăng nhập lại. Không cần xóa các ảnh khác.
- Chọn **Tấn công** hoặc **Bảo vệ**, cho chủ đánh quái, kiểm tra đệ còn thể lực và KI. Chọn quái còn sống, nhiều HP, cách đệ khoảng 160 đơn vị, trong tầm tìm quái 300. Từ 150 triệu sức mạnh, đệ bắn Kamejoko ngay tại chỗ khi đủ KI và hết hồi chiêu. Khi áp sát (≤50), đệ luân phiên Dragon/Kame theo chiêu đã dùng gần nhất nếu cả hai đều sẵn sàng. Khi chưa mở Kame hoặc không đủ KI bắn, đệ có thể áp sát để đấm. Đi theo và Về nhà không tự farm.
- Không dùng chiêu hỗ trợ khi chưa có mục tiêu. Thái Dương Hạ San cấp 1 cần mục tiêu trong tầm 150. Khi Biến hình đang thi triển, chờ hoàn tất mới thử chiêu khác. Thái Dương, Biến hình và Khiên cấp 1 tốn lần lượt 45%, 10% và 51% KI tối đa; cả ba không thể ra liên tiếp từ một bình KI nếu chưa hồi. Kiểm tra lại sau khi hồi KI hoặc đợi hết thời gian hồi chiêu. Nếu chủ đã ngừng đánh lâu và không có bùa đệ tử, hãy cho chủ đánh lại trước khi thử.

## Xem trong game và khôi phục

1. Bản này giữ `vsData=15`, part 1689–1691 và các độ dịch v15. Nếu đã dùng đúng [mapping v15](../../../../sql/detu_vip_lan_sam_parts.sql), không cần chạy SQL hay cấp lại đệ. Ba ảnh đứng là 16093, 16099 và 16111. Nếu máy chủ vẫn dùng mapping cũ, kiểm tra phiên bản và bản sao DB trước khi nâng cấp; không ghi đè cấu hình riêng.
2. Sao lưu dải 31 PNG cũ. Triển khai đủ 31 ảnh cùng lúc. Dùng chức năng bảo trì để lưu và dừng máy chủ trước khi khởi động lại từ thư mục gốc bằng `java -jar .\dist\NgocRongOnline.jar`. Việc này làm mới ảnh x1–x3 giữ trong bộ nhớ; ảnh không được đóng trong JAR.
3. Thoát hẳn V231. Nếu vẫn hiện áo vải hoặc cổ vuông, khi client đã đóng, chuyển riêng các tệp cache tương ứng 16093–16123 ra thư mục dự phòng ngoài `Data Game` (ví dụ `2Small16093` khi chơi x2), rồi mở lại. Không xóa cả thư mục, thông tin đăng nhập hay `NR_part`. Tên ảnh giữ nguyên nên chỉ đăng nhập lại không bảo đảm tải lại PNG.
4. Dùng đệ type 5 ở trạng thái thường. Xem đứng qua hai nhịp ở hai hướng, chạy, bay, đánh, tung chiêu, bật khiên rồi đăng nhập lại. Nếu còn lỗi, ghi mức zoom, ảnh và tư thế cụ thể để so với [bài kiểm tra điểm nối](../../../../test/DisciplePoseTest.java).
5. Muốn quay lại ngoại hình v15 trước Lôi Giáp, khôi phục đồng bộ 31 PNG đã sao lưu rồi làm mới bộ nhớ máy chủ và cache ảnh như trên. Không dùng rollback SQL để đổi hình cùng ID.
