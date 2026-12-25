# Mỏ Đá 185 · Vị trí Santa

Từ Santa ở Đảo Kamê (5), Đảo Guru (13) hoặc Vách núi đen (20), chọn **Mỏ Đá**. Người chơi cần 80 tỷ sức mạnh để vào, trừ admin. Điểm vào ở **(348,168)**, Santa đứng bên trái ở **(300,168)**. Khoảng cách 48 nằm trong tầm mở menu 60. Chọn **Về Santa** để trở về Đảo Kamê (984,408), kể cả khi đã xuống dưới ngưỡng vào.

## Cập nhật và kiểm tra

1. Dùng bảo trì để lưu và dừng máy chủ. Nếu chạy từ IDE, biên dịch lại và chạy `server.ServerManager`; nếu dùng JAR, chạy `java -jar .\dist\NgocRongOnline.jar` tại thư mục gốc. Không chạy hai phiên cùng lúc.
2. Với map 185 đã có tên `Mỏ Đá`, loại 0, tile 31, nền 18 và Santa cũ (120,192), bản server mới tự sửa tọa độ khi tạo NPC. **Không cần chạy SQL hoặc xóa cache.** DB có thể vẫn ghi vị trí cũ. Server không tự dời Santa có tọa độ tùy chỉnh.
3. Đăng nhập lại, ra khỏi mỏ nếu nhân vật đã ở trong đó rồi vào lại qua Santa để thử đúng điểm đến mới. Kiểm tra chân NPC ở mặt đường, không chìm vào đá, tên và menu nhìn thấy được. Bấm Về Santa ngay khi tới. Không suy ra lỗi nếu nhân vật đăng nhập lại đúng vị trí lưu cũ trong mỏ.
4. Nếu còn lỗi, kiểm tra đúng bản server, thư mục `data` và cấu hình bằng truy vấn chỉ đọc:

```sql
SELECT id, NAME, type, tile_id, bg_id, npcs FROM map_template WHERE id = 185;
```

Nếu cài mới, [seed](../nro.sql) và [migration cài map](../sql/detu_01_da_mai_farm.sql) dùng `[[39,300,168]]`. Migration còn xử lý hàng farm thử nghiệm cũ ở ID 164; xem nội dung và sao lưu trước khi áp dụng. Không nhập lại toàn bộ seed lên DB đang chơi. [Rollback cài map](../sql/detu_01_da_mai_farm_rollback.sql) **gỡ map**, không dùng để lùi riêng tọa độ. Nếu cần quay lui bản sửa vị trí, khôi phục JAR cũ và trường `npcs` đã sao lưu nếu từng cập nhật SQL, sau đó khởi động lại.
