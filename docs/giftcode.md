# Vận hành giftcode

## Tạo mã mới

Giftcode nằm trong bảng `giftcode`. Mỗi mã cần ID riêng, code không rỗng, `count_left >= 0` hoặc `-1` cho không giới hạn, `datecreate < expired`, và `detail` là mảng JSON không rỗng. Mỗi phần tử có dạng:

```json
{"id": 821, "quantity": 2, "options": [{"id": 30, "param": 5}]}
```

ID vật phẩm không được lặp. Mỗi `options` phải là mảng, kể cả khi rỗng. ID vật phẩm âm `-1`, `-2`, `-3` lần lượt là vàng, ngọc và ngọc khóa; loại này không nhận option. Số lượng phải là số nguyên dương. Vật phẩm và option phải có template đang được server hỗ trợ. Quà đặc biệt làm thay đổi trạng thái ngoài ví/túi (như ngọc rồng, bùa, vật phẩm mở rộng túi/rương) không được đóng gói trong giftcode.

Thời gian có hiệu lực theo timestamp của DB: `datecreate <= thời điểm hiện tại < expired`. `count_left = -1` được giữ nguyên khi nhận; mã hữu hạn chỉ giảm một lượt sau khi ghi nhận toàn bộ phần thưởng thành công.

## Luồng nhận và lỗi

Server kiểm tra toàn bộ mã, template, option, số dư sau khi cộng và khả năng thêm trọn bộ vật phẩm vào túi. Nếu túi thiếu chỗ, ví chạm trần, dữ liệu quà lỗi, mã đã hết hạn/hết lượt hoặc đã nhận, giao dịch không phát quà và không trừ lượt.

Khi nhận thành công, DB ghi giảm lượt (nếu hữu hạn), `data_inventory`, `items_bag` và `player.giftcode` trong một transaction. Server chỉ cập nhật RAM sau commit. Nếu DB báo lỗi, thông báo cho người chơi thử lại và giữ nguyên snapshot trong RAM. Loader bỏ qua từng dòng cấu hình sai và ghi ID dòng vào log để các mã hợp lệ khác vẫn hoạt động.

Giới hạn ví: vàng `Inventory.LIMIT_GOLD` (200 tỷ), ngọc và ngọc khóa 200 triệu. Mã bị từ chối nếu cộng đủ phần thưởng sẽ vượt giới hạn; server không cắt bớt quà rồi tiêu lượt.

## Cài mới và dữ liệu hiện hữu

Bản `nro.sql` mới không seed các giftcode mẫu cũ vì một số dòng sai JSON và phần thưởng quá lớn. Quản trị viên tạo mã riêng sau khi rà nội dung.

Không chạy UPDATE tự động trên DB hiện hữu. Trước khi chỉnh một dòng cũ, sao lưu đúng `id`, `code`, `count_left`, `detail`, `datecreate`, `expired`; kiểm tra cú pháp JSON, ID và số lượng từng món; xác nhận số lượt và hạn với chủ vận hành; chỉ cập nhật `detail` đã đối chiếu, giữ nguyên lượt và hai timestamp. Sau khi cập nhật, kiểm tra log nạp mã và thử trên bản sao DB trước khi phát hành.
