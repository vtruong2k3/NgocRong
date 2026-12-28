# Đổi VND lấy Thỏi vàng

Người chơi mở form ở **Lý Tiểu Nương** (mục đổi thỏi vàng) và nhập số tiền. Tỉ lệ **1.000đ = 2 Thỏi vàng**.

## Điều kiện

- Tài khoản đã kích hoạt thành viên.
- Số tiền từ **10.000đ đến 500.000đ** và là **bội của 1.000đ**. Số lẻ bị từ chối, không trừ tiền.
- Túi phải còn chỗ cho Thỏi vàng nếu chưa có chồng Thỏi vàng cùng loại để gộp.

## Cách hệ thống xử lý

`services.func.VndExchange` ghi `account.vnd` và `player.items_bag` trong **một giao dịch**:

1. Tính trước túi sau khi cộng Thỏi vàng. Không đủ chỗ thì dừng, chưa chạm DB.
2. `update account set vnd = vnd - ? where id = ? and vnd >= ?`. Không đúng một dòng nghĩa là số dư DB không đủ, hủy toàn bộ.
3. Ghi túi trong cùng giao dịch. Commit xong mới cộng Thỏi vàng vào bộ nhớ và trừ VND hiển thị.

Vì vậy mỗi lần đổi chỉ có hai kết quả: hoặc cả hai đã ghi, hoặc không đổi gì.

## Khi có sự cố

- Báo "Hành trang đã đầy, chưa trừ tiền": người chơi dọn túi rồi làm lại.
- Báo "Chưa đổi được, vui lòng thử lại" và bị ngắt kết nối: server không xác định được DB đã ghi hay chưa. Người chơi đăng nhập lại để đọc trạng thái thật. Không cộng tay trước khi đối chiếu.
- Đối chiếu: so `account.vnd`, số Thỏi vàng `457` trong `player.items_bag` và thời điểm trong log `Lỗi update vvnd`/`Đổi VND lỗi`.
- Trước khi có lưu định kỳ (`P1-11`), tiến độ khác trong phiên bị ngắt có thể mất. Đây là hành vi đã biết.

## Ghi chú kỹ thuật

- Mọi lần ghi DB của nhân vật dùng chung `Player.saveLock`. `Trade` và `PlayerDAO.tryUpdatePlayer` cũng lấy khóa này để không ghi đè nhau.
- `PlayerDAO.subvnd` đã bị xóa; chỉ còn `VndExchange` trừ VND.
