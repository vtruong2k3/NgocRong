# P1-01 & P1-02 · Đồng bộ đọc/ghi nhân vật và lịch sử Siêu Hạng

Ngày lập 16/12/2026 · Trạng thái **Chờ kiểm thử đăng nhập lại trên server/DB thử**

## Mục tiêu và hiện trạng

- Thực hiện đồng thời `P1-01` (Đồng bộ cấu trúc đọc và ghi nhân vật) và `P1-02` (Lịch sử Siêu Hạng) trong [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md).
- Đã đọc [NTTSqlFetcher.java](../../src/database/NTTSqlFetcher.java), [PlayerDAO.java](../../src/database/PlayerDAO.java), [SuperRankDAO.java](../../src/database/SuperRankDAO.java), [ResultSetImpl.java](../../src/data/ResultSetImpl.java), [BlackGokuResultSet.java](../../src/data/BlackGokuResultSet.java), [ItemTime.java](../../src/item/ItemTime.java), [ItemEvent.java](../../src/player/ItemEvent.java), [SuperRank.java](../../src/player/SuperRank.java) và [nro.sql](../../nro.sql).
- **Thống kê schema và dữ liệu thực tế bằng truy vấn chỉ đọc trên DB thử `nroblackgoku` (MariaDB `localhost:3306`):**
  - Cột `player`:
    - `masterDoesNotAttack` (`type=text`, `NOT NULL`, `DEFAULT 0`): có 2 bản ghi mẫu (`id=4` `admin`, `id=6` `admintai`), giá trị đều là `'0'`. Cột `masterDoesAttack` không tồn tại. Ngoài lỗi sai tên cột ở `NTTSqlFetcher` dòng `932`, `ResultSetImpl.getBoolean(String)` còn ép `(int)` rồi `(boolean)` nên chuỗi `'0'`/`'1'` từ cột `TEXT` sẽ ném `ClassCastException` nếu dùng `getBoolean`.
    - `data_item_time` (`type=text`, `NOT NULL`): cả 2 bản ghi mẫu dài `27` phần tử `[0,...,0]`. `PlayerDAO.updatePlayer` ghi `isUseBuaSanta` ở vị trí `13` và ghi `0` ở vị trí `25`, `26`; `PlayerDAO.createNewPlayer` chỉ ghi `21` số `0`; trong khi `NTTSqlFetcher` bỏ trống vị trí `13` và lại đọc `timeBuaSanta` từ vị trí `25`.
    - `data_item_event` (`type=varchar(1000)`, `NOT NULL`): cả 2 bản ghi mẫu chỉ dài **`6` phần tử** `[0,0,0,0,0,0]` vì `PlayerDAO.updatePlayer` mới ghi `3` cặp (`TVGS`, `HH`, `BN`), thiếu `5` cặp sau (`BanhQuy`, `KeoNguoiTuyet`, `CaTuyet`, `ChuongDong`, `KeoDuong` → tổng `8` cặp = `16` phần tử). Khi `NTTSqlFetcher` đọc tới vị trí `6` bị `IndexOutOfBoundsException` rồi reset toàn bộ `16` trường về `0`.
    - `conduongrandoc` (`type=varchar(255)`, `NOT NULL`): dài `4` phần tử (`[false,0,false,false]`), `PlayerDAO.updatePlayer` ghi đúng `[joinCDRD, lastTimeJoinCDRD, talkToThuongDe, talkToThanMeo]`, nhưng `NTTSqlFetcher` đọc cả `talkToThuongDe` và `talkToThanMeo` cùng tại vị trí `2`, bỏ qua vị trí `3`, và truy cập `player.clan.ConDuongRanDoc` khi `player.clan` có thể `null`.
  - Bảng `super_rank`: có 3 bản ghi mẫu (`pid=1, 4, 6`), `history='[]'`. `SuperRankDAO.insertData` và `updateData` đang gọi `historyList.add(history.toJSONString())` (ghi phần tử thành chuỗi JSON lồng chuỗi) thay vì thêm trực tiếp `JSONObject`, và `insertData` gán mọi entry dùng `player.superRank.lastPKTime` thay vì `lastTime.get(i)`; trong khi `readData` và `loadData` ép `(JSONObject) obj` gây lỗi đọc ngược và không chia sẻ cùng bộ phân tích. Ngoài ra `SuperRankDAO.updatePlayer` cập nhật hai bảng rời và chưa kiểm tra cờ `player.skipDatabaseSaveAfterTradeFailure` của `P0-06`.

## Phương án

- **Tách bộ giải mã/mã hóa dùng chung cho `P1-01` tại [PlayerDataCodec.java](../../src/database/PlayerDataCodec.java):**
  1. Định nghĩa tập trung hằng số độ dài và chỉ số cột (`ITEM_TIME_LENGTH = 27`, `INDEX_BUA_SANTA = 13`, `ITEM_EVENT_LENGTH = 16`, `CDRD_LENGTH = 4`, `MASTER_DOES_NOT_ATTACK_COLUMN = "masterDoesNotAttack"`).
  2. `readMasterDoesNotAttack(BlackGokuResultSet rs, int playerId, List<String> diagnostics)`: đọc an toàn từ `rs.getObject("masterDoesNotAttack")` hỗ trợ `"0"`/`"1"`, `"true"`/`"false"`, `Number` và `Boolean` để tương thích cột `TEXT` và `TINYINT` (chỉ kiểm tra `"masterDoesAttack"` nếu cột chuẩn trả `null`), không quăng `ClassCastException`.
  3. `encodeItemTime(ItemTime, long nowMillis)` + `defaultItemTimeJson()` (`27` số `0`) + `decodeItemTime(String, ItemTime, long nowMillis, int playerId, List<String> diagnostics)`: chuẩn hóa Bùa Santa duy nhất tại vị trí `13`, không cộng hay tự suy diễn vị trí `25`, kẹp `>= 0` để buff hết hạn không ghi số âm; đọc độc lập từng phần tử có kiểm tra biên để mảng ngắn/lỗi 1 ô không làm hỏng các ô hợp lệ khác.
  4. `encodeItemEvent(ItemEvent)` (`16` phần tử / `8` cặp đủ) + `defaultItemEventJson()` + `decodeItemEvent(...)`: giữ giá trị hợp lệ của mảng `0`, `6`, `16` phần tử hoặc mảng có ô hỏng đơn lẻ; chỉ đặt `0` cho ô thiếu/hỏng và ghi mã lỗi kèm ID nội bộ (`P1-01/ITEM_EVENT_INVALID`).
  5. `encodeConDuongRanDoc(...)` (`4` phần tử) + `decodeConDuongRanDoc(...)`: đọc `talkToThuongDe` tại `2`, `talkToThanMeo` tại `3`, kiểm tra `player.clan != null && player.clan.ConDuongRanDoc != null && player.lastTimeJoinCDRD == player.clan.lastTimeOpenConDuongRanDoc`.
  6. Nối `PlayerDataCodec` vào [NTTSqlFetcher.java](../../src/database/NTTSqlFetcher.java) và [PlayerDAO.java](../../src/database/PlayerDAO.java) (kể cả `createNewPlayer` và `updatePlayer`). Ghi log mã lỗi khi gặp dữ liệu hỏng.
- **Chuẩn hóa `P1-02` tại [SuperRankDAO.java](../../src/database/SuperRankDAO.java):**
  1. Thêm `record HistoryEntry(String event, long timestamp)` và hai hàm dùng chung: `parseHistoryEntries(String historyJson)` (dùng chung cho `readData` lẫn `loadData`) và `serializeHistory(List<String> history, List<Long> lastTime, long fallbackTimestamp)` (dùng chung cho `insertData` và `updateData`).
  2. `parseHistoryEntries` chấp nhận cả phần tử `JSONObject` lẫn chuỗi JSON cũ, kiểm tra `event` là chuỗi không rỗng và `timestamp` kiểu `Number`; bỏ qua riêng phần tử lỗi để không mất phần tử hợp lệ hoặc làm mất trật tự danh sách. `loadData` dọn và nạp lại `history`/`lastTime` từ bộ parser chung mà không nhân đôi nếu gọi lại.
  3. `serializeHistory` đưa thẳng `JSONObject` vào `JSONArray` và ghép đúng `lastTime.get(i)` với từng sự kiện.
  4. `updatePlayer(Player)` kiểm tra thêm `!player.skipDatabaseSaveAfterTradeFailure` và cập nhật `super_rank` + `player.data_inventory` trong cùng một `JdbcTransaction`.
- **An toàn và quay lui:** giữ nguyên schema bảng `player` và `super_rank` (tương thích hoàn toàn với dữ liệu cũ `6` phần tử và chuỗi lịch sử JSON cũ nếu có); nếu cần quay lui chỉ dùng `git revert`. Không tự động sửa đè toàn bảng bằng script migration.

## Các bước triển khai

1. Tạo [PlayerDataCodec.java](../../src/database/PlayerDataCodec.java) và nối vào [PlayerDAO.java](../../src/database/PlayerDAO.java) + [NTTSqlFetcher.java](../../src/database/NTTSqlFetcher.java).
2. Cập nhật [SuperRankDAO.java](../../src/database/SuperRankDAO.java) dùng bộ đọc/ghi lịch sử thống nhất và transaction `updatePlayer`.
3. Thêm ca test `testPlayerDataCodecCompatibility()` (`P1-01`) và `testSuperRankHistoryCodecAndPersistence()` (`P1-02`) vào [TestSuite.java](../../test/TestSuite.java), kiểm tra cả hai vòng đọc → ghi → đọc, dữ liệu hỏng từng phần và DB thật/giả lập.
4. Chạy `test\run-tests.ps1`, `build.bat`, `git diff --check` và cập nhật `CHANGELOG.md`, kế hoạch này và `KE_HOACH_FIX_P0_P1_P2.md`.

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| `P1-01` `masterDoesNotAttack` | Đọc `BlackGokuResultSet` với cột `masterDoesNotAttack` kiểu `TEXT` `"1"`, `"0"`, `"true"`, `Boolean` | `"1"`/`"true"` trả `true`, `"0"`/`"false"` trả `false`, không ném `ClassCastException` | `run-tests.ps1` (`testPlayerDataCodecCompatibility`): `TEXT '1'/'0'/'true'` và fallback `Boolean` đều đạt, `diagnostics` rỗng | Đạt (unit) |
| `P1-01` `data_item_time` (Bùa Santa) | Thử Bùa Santa còn hạn, hết hạn (`0` / âm), mảng ngắn `< 14`, và mảng mâu thuẫn `(idx13=12000, idx25=99000)` lẫn `(idx13=0, idx25=99000)` | Chỉ đọc/ghi tại `13`, không cộng `13+25`; còn hạn khôi phục đúng `isUseBuaSanta`, hết hạn về `false`; ghi lại giữ đủ `27` phần tử; qua 2 vòng đọc-ghi-đọc giữ nguyên | `run-tests.ps1` (`testPlayerDataCodecCompatibility`): `27` phần tử cả mới/lưu, mâu thuẫn giữ `13`, hết hạn ghi `0`, mảng ngắn an toàn, 2 vòng roundtrip khớp | Đạt (unit) |
| `P1-01` `data_item_event` | Mảng `0`, `6`, `16` phần tử và mảng có 1 ô sai kiểu (`"broken"`); ghi qua `encodeItemEvent` rồi đọc lại 2 vòng | Đủ `16` phần tử khi ghi; mảng `6` hoặc hỏng 1 ô vẫn giữ các ô hợp lệ khác và ghi mã lỗi kèm playerId | `run-tests.ps1` (`testPlayerDataCodecCompatibility`): ghi `16` phần tử, 2 vòng lossless, mảng hỏng `[7,100,8,200,9,"bad",11]` giữ nguyên các ô đúng và phát mã `P1-01/DATA_ITEM_EVENT_ELEM:player=103` | Đạt (unit) |
| `P1-01` `conduongrandoc` | Thử đủ 4 tổ hợp `(false,false)`, `(true,false)`, `(false,true)`, `(true,true)` khi `clan.ConDuongRanDoc` khớp thời gian, khi hết hạn/lệch thời gian và khi `clan == null` | `talkToThuongDe` đọc đúng `idx 2`, `talkToThanMeo` đọc đúng `idx 3`; lệch thời gian hoặc `clan == null` đặt về `false` an toàn | `run-tests.ps1` (`testPlayerDataCodecCompatibility`): đủ 4 tổ hợp đạt, lệch thời gian và `clan == null` tự dọn `false` không NPE | Đạt (unit) |
| `P1-02` `SuperRankDAO` | Lịch sử rỗng, dạng `JSONObject`, chuỗi JSON cũ, trộn lẫn, có phần tử hỏng; chạy cả `readData`, `loadData`, `insertData`, `updateData` (qua fake JDBC connection) và `updatePlayer` khi `skipDatabaseSaveAfterTradeFailure=true` | `readData` và `loadData` cho kết quả khớp nhau, giữ nguyên mục hợp lệ; `insertData`/`updateData` ghi trực tiếp `JSONObject` khớp từng `timestamp`; không nhân đôi; tôn trọng cờ P0-06 | `run-tests.ps1` (`testSuperRankHistoryCodecAndPersistence`): parser trộn mới/cũ + bỏ mục hỏng, `readData` khớp `loadFromResultSet`, gọi lại không nhân đôi, fake JDBC ghi trực tiếp `JSONObject`, tôn trọng cờ P0-06 | Đạt (unit) |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Đọc `NTTSqlFetcher`, `PlayerDAO`, `SuperRankDAO`, `ResultSetImpl` và chạy truy vấn chỉ đọc trên `nroblackgoku` (`player` 2 bản ghi, `super_rank` 3 bản ghi); phát hiện thêm `ResultSetImpl.getBoolean` sẽ ném `ClassCastException` trên cột `TEXT` `masterDoesNotAttack` và `insertData`/`updateData` gói đôi `toJSONString()`; lập plan `P1-01 & P1-02`. | Probe MariaDB `localhost:3306/nroblackgoku` xác nhận `data_item_time` dài `27`, `data_item_event` dài `6`, `conduongrandoc` dài `4`, `masterDoesNotAttack` kiểu `TEXT`. | **Đang triển khai** bước 1–4. |
| 16/12/2026 | Tạo `PlayerDataCodec` (`P1-01`) nối vào `PlayerDAO` & `NTTSqlFetcher`; chuẩn hóa bộ đọc/ghi chung và transaction `updatePlayer` trong `SuperRankDAO` (`P1-02`); bổ sung `testPlayerDataCodecCompatibility` và `testSuperRankHistoryCodecAndPersistence` trong `TestSuite.java`. Sửa lỗi chữ ký `JdbcTransaction.execute(con, ...)` ở lần biên dịch đầu và khởi tạo `itemsBody` cho mock `SuperRankTester`. | `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1` → `PASS: 1419 assertions` (`SKIP: symlink traversal check unavailable on this Windows account`); `build.bat` → `[OK] Build thanh cong: dist\NgocRongOnline.jar` (`1502437` byte). | **Chờ kiểm thử đăng nhập lại trên server/DB thử** để đối chiếu thực tế trước khi đánh dấu `[x] Done`. |

## Trước khi đánh dấu Done

- [ ] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng.
- [ ] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [ ] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md).
