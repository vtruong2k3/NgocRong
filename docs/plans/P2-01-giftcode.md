# P2-01 · Giftcode đúng hạn, đủ quà và không mất lượt

Ngày lập 15/12/2026 · Trạng thái **Đang làm**

## Mục tiêu và hiện trạng

- Tiếp tục thứ tự P2 trong `KE_HOACH_FIX_P0_P1_P2.md`; task trước trong changelog là P2-02, P2-05, P2-06 và P2-10.
- Đã đọc `GiftCode`, `GiftCodeManager`, `GiftCodeService`, phần nạp giftcode trong `Manager`, lưu/tải `player.giftcode`, các cột `data_inventory`/`items_bag`, `InventoryService`, `JdbcTransaction`, `PlayerDAO`, dữ liệu `giftcode` trong `nro.sql`, `TestSuite` và hướng dẫn kiểm thử.
- Hiện `GiftCode.timeCode()` so ngày tạo với ngày hết hạn thay vì thời gian hiện tại. `GiftCodeManager.checkUseGiftCode()` giảm lượt và ghi dấu đã dùng trước khi `GiftCodeService` kiểm tra hạn hoặc cấp quà; lỗi ghi lượt bị bỏ qua. JSON hỏng có thể nạp thành mã không có quà, và lỗi ở một dòng có thể dừng nạp các mã còn lại.
- `GiftCodeService` giới hạn vàng ở 2 tỷ, cắt ngọc khi chạm trần nhưng vẫn nhận mã, có thể cấp quà một phần, và dùng chung danh sách option. Bộ cài mới có sáu giftcode mẫu với lượng quà rất lớn; năm dòng sai cú pháp JSON.
- Lưu nhân vật đang ghi lịch sử nhận, ví và túi ở các cột riêng. Có `JdbcTransaction` và helper lưu snapshot túi/ví, nhưng chưa có thao tác nguyên tử kết hợp các cột đó với lượt giftcode.

## Phương án

- So sánh `datecreate <= now < dateexpired` theo epoch milliseconds; ngày thiếu hoặc cấu trúc không hợp lệ thì từ chối mã.
- Nạp và kiểm tra từng dòng độc lập: ID, lượt (`-1` giữ nghĩa không giới hạn), hai mốc thời gian, JSON không rỗng, ID quà không trùng, số lượng dương, template và option hợp lệ. Ghi log ID dòng lỗi rồi tiếp tục nạp mã khác; không tạo mã rỗng thay thế.
- Chuẩn bị trước snapshot ví, túi và lịch sử đã nhận. Kiểm tra giới hạn ví, sức chứa thật của túi, option và loại quà trước khi thay đổi trạng thái. Mỗi ItemOption được tạo riêng cho vật phẩm mới.
- Trong một JDBC transaction, trừ lượt bằng cập nhật có điều kiện (giữ `-1` không giới hạn) và lưu ví/túi/lịch sử nhận nhân vật. Chỉ áp dụng snapshot vào RAM sau commit; lỗi hoặc hết lượt thì rollback và giữ nguyên cả hai phía. Dùng khóa theo nhân vật và giftcode trong tiến trình.
- Không tự sửa dữ liệu DB đang chạy. Bản cài mới bỏ các mã mẫu nguy hiểm; hướng dẫn vận hành yêu cầu sao lưu và đối chiếu đủ `detail`, lượt và hạn trước khi sửa dữ liệu cũ.
- Không đổi giao thức client. Mã chứa quà không hợp lệ hoặc phần thưởng không thể nhận sẽ bị từ chối, không trừ lượt.

### File dự kiến

- `src/player/system/GiftCode.java`
- `src/managers/GiftCodeManager.java`
- `src/server/Manager.java`
- `src/services/GiftCodeService.java`
- `src/database/PlayerDAO.java` và lớp DAO giftcode nếu cần cô lập thao tác JDBC
- `nro.sql`, `test/TestSuite.java`
- `docs/giftcode.md`, `docs/README.md`, `CHANGELOG.md`, `KE_HOACH_FIX_P0_P1_P2.md`

### Rủi ro và quay lui

- Giftcode hiện hữu có JSON hỏng, template/option đã bị xóa hoặc phần thưởng vượt sức chứa sẽ bị cách ly/từ chối thay vì tiêu lượt. Trước khi sửa DB cũ phải sao lưu đúng dòng và xác nhận từng món, lượt còn lại, hạn; không chạy migration tự động.
- Transaction chỉ đảm bảo nguyên tử trong cùng DB và một bản ghi nhân vật. Client thật, nhiều server dùng chung session hoặc các luồng khác sửa túi ngoài khóa cần kiểm thử vận hành riêng.
- Nếu phát hiện sai lệch, dừng nhận mã, đối chiếu `giftcode.count_left`, `player.giftcode`, `data_inventory` và `items_bag` trên bản sao; chỉ khôi phục bản ghi đã xác định, không phục hồi đè toàn DB đang hoạt động.

## Các bước triển khai

1. Tách kiểm tra thời gian, phân tích/kiểm tra từng quà và chuẩn bị snapshot an toàn; bổ sung test biên.
2. Thêm ghi nhận atomic cho lượt, ví, túi và lịch sử nhận; chỉ cập nhật RAM sau commit; test rollback, code hết lượt và nhận lặp.
3. Sửa bộ dữ liệu cài mới, thêm hướng dẫn vận hành giftcode và cập nhật kế hoạch/changelog.
4. Chạy test suite, build trên bản sao để không ghi đè JAR theo dõi, rà diff và ghi bằng chứng mới.

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| Cửa sổ hiệu lực | Đồng hồ giả trước lúc tạo, đúng lúc tạo, trước hạn, đúng lúc hết hạn | Chỉ nhận khi `datecreate <= now < dateexpired` | `testGiftCodeRules`: 999/1000/1999/2000 ms; đạt | Đạt unit |
| Loader cô lập dòng lỗi | JSON sai, ID quà trùng, option ngoài danh sách và metadata đảo hạn | Parser từ chối cấu hình lỗi; loader bắt lỗi từng dòng; không tạo mã rỗng | Parser có ca malformed/duplicate/unknown option/reversed dates. Chưa nạp từ DB thật; đạt unit | Đạt unit |
| Nhận đủ quà an toàn | Ví trên 2 tỷ, sát trần 200 tỷ, túi đủ/đầy, option | Được nhận trọn gói hoặc từ chối toàn bộ; không mất phần quà | `testGiftCodeRules`: thêm vàng trên 2 tỷ, tràn trần và túi đủ/đầy; đạt | Đạt unit |
| Lượt hữu hạn/vô hạn và nhận lặp | Lượt cuối cạnh tranh; `count_left = -1`; lịch sử có code | Chỉ một claim cuối thành công; `-1` không bị giảm; nhân vật không nhận mã lần hai | `testGiftCodeTransaction` và `testGiftCodeLastUseConcurrency` với JDBC giả lập; đạt | Đạt mô phỏng |
| Giao dịch lỗi | Giả lập lỗi khi cập nhật player sau bước trừ lượt | JDBC rollback; service chưa thay đổi RAM khi DAO thất bại | JDBC giả lập lỗi lần ghi player; rollback được gọi và không commit; đạt | Đạt mô phỏng |
| Cô lập option | Thay option cấu hình sau khi chuẩn bị snapshot | Snapshot giữ giá trị riêng, không tham chiếu option cấu hình | `testGiftCodeRules` thay param sau prepare; snapshot không đổi; đạt | Đạt unit |
| SQL bộ cài mới | Kiểm tra bảng giftcode trong `nro.sql` | Không seed sáu mã mẫu có quà quá lớn/JSON sai | Đã xóa câu INSERT mã mẫu; bảng và schema còn nguyên; đạt kiểm tra tĩnh | Đạt |
| Tích hợp | DB thử, client thử, thoát/đăng nhập lại | DB và RAM khớp; một lượt và một bộ quà sau đăng nhập lại | Chưa có DB/client thử được xác nhận | Chưa chạy |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 15/12/2026 | Đọc kế hoạch và luồng giftcode; thêm kiểm tra/loader theo dòng, snapshot phần thưởng, ghi nhận nguyên tử, bỏ mã mẫu bản cài mới, hướng dẫn và test. | `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1`: `PASS: 1019 assertions`; bỏ qua symlink trên Windows. Test compile đầu tiên bắt assertion overload mơ hồ, đã sửa và chạy lại. Các log lỗi Consign là ca giả lập đã mong đợi. Build `build.bat` thành công trong `build\p2-01-package-qa`, JAR 1,465,541 byte. Chưa có DB/client tích hợp. | Chờ DB/client thử và nghiệm thu; không tự migration dữ liệu DB cũ. |

## Trước khi đánh dấu Done

- [ ] Tất cả tiêu chí tự động đã đạt trên bản cuối; lỗi DB/client tích hợp được kiểm tra trên môi trường thử.
- [ ] Đã rà diff, file mới, log lỗi/cảnh báo và ca bỏ qua.
- [ ] Đã cập nhật [changelog](../../CHANGELOG.md), [hướng dẫn giftcode](../giftcode.md) và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md).
