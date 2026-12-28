# Lưu định kỳ nhân vật

Server lưu nhân vật đang online theo chu kỳ để sập nguồn không mất cả phiên.

## Cấu hình

`Config.properties`:

```properties
server.autosave.seconds=300
```

- `300`: lưu mỗi 5 phút. Người chơi mất tối đa khoảng 5 phút tiến độ nếu server sập.
- `0`: tắt hoàn toàn.
- Giá trị dương nhỏ hơn `60` được nâng lên `60` để không tạo tải DB quá lớn.

Đổi xong phải khởi động lại server.

## Cách chạy

- Mỗi giây bộ điều phối xếp lưu tối đa **5 người** đã đến hạn. Với chu kỳ 300 giây, mức này đủ cho khoảng 1.500 người online.
- Tác vụ chạy trên **luồng gói tin của chính người đó**. Trong vài mili giây lưu, gói tin của họ chờ lại, nên túi và rương không đổi giữa chừng.
- Lưu xong mới cập nhật mốc thời gian. Lưu lỗi thì thử lại sau **30 giây**, không chờ hết chu kỳ.
- Khi bảo trì bắt đầu, chu kỳ tự dừng. Lần lưu đang dở vẫn an toàn vì lưu khi tắt máy chờ khóa ghi của nhân vật.
- Cược OTT, thách đấu và cho đậu yêu cầu lưu ngay cả hai bên sau khi chốt.

## Vị trí sau khi sập nguồn

Người đang online luôn được lưu ở **nhà** (map `21`–`23` theo hành tinh, tọa độ 300/336). Lý do: map đang chơi có thể là phó bản hoặc khu đã đầy, nạp lại giữa chừng không an toàn.

Người đã thoát bình thường vẫn giữ map lúc thoát. Map phó bản, Sao Đen và map đã bị cấm vào đều được đưa về nhà.

## Giới hạn đã biết

- Cược OTT, thách đấu và cho đậu **không** nằm trong giao dịch DB. Nếu sập đúng lúc một bên đã lưu, bên kia chưa, tài sản hai bên có thể lệch. Việc lưu ngay sau khi chốt thu hẹp khe này xuống mức mili giây, không xóa hẳn.
- Pool DB đang đặt 1 kết nối. Nếu nhiều người đến hạn cùng lúc, các lần lưu xếp hàng chung với đăng nhập. Đo tải trước khi tăng số người; nếu cần thì nâng `database.max` ở `P1-07`.
- Chỉ lưu hàng `player`. Bang hội và ký gửi vẫn chỉ lưu khi tắt máy như trước.
