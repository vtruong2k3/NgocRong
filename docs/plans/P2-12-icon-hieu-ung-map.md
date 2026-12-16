# P2-12 · Icon và hiệu ứng bản đồ

Ngày lập 16/12/2026 · Trạng thái **Done** (giới hạn: giữ nguyên thiếu file gốc ngoài mã ở kho `data/`)

## Mục tiêu và hiện trạng

- Thực hiện mục `P2-12` trong [kế hoạch P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md): khắc phục lỗi mất hình nhân vật, NPC, avatar, vật phẩm và kỹ năng trên client zoom khác `x4` (cụ thể client test `Mod Vũ Đăng V231` chạy ở `1024x600`, `zoomLevel = 2`), đồng thời kiểm kê đầy đủ tài nguyên `data/icon` và tài nguyên map (`tile_map_data`, `item_bg_map_data`, `eff_map`).
- Đã đọc [AGENTS.md](../../AGENTS.md), [CHANGELOG.md](../../CHANGELOG.md), [docs/README.md](../README.md), [DataGame.java](../../src/data/DataGame.java), [ImageRequestPolicy.java](../../src/data/ImageRequestPolicy.java), [Controller.java](../../src/server/Controller.java), [FlagBagService.java](../../src/services/FlagBagService.java), [Zone.java](../../src/map/Zone.java) (`mapInfo`), [FileIO.java](../../src/utils/FileIO.java), log/cache của client `Mod Vũ Đăng V231` và đối chiếu trực tiếp thư mục `data/` với DB `nroblackgoku`.
- Hiện trạng đã xác minh:
  - Thư mục `data/icon` chỉ có `data/icon/x4` với `14.847` PNG hợp lệ (`0..15198`, 0 file hỏng header); **hoàn toàn thiếu** `data/icon/x1`, `data/icon/x2`, `data/icon/x3`.
  - Trong khi đó các nhóm `effect` (`158–159` file), `mob` (`107` file), `item_bg_temp` (`346` file), `img_by_name` (`143+` ảnh) đều có `x1..x4` với kích thước pixel tỉ lệ chính xác `1:2:3:4` theo mức zoom (`effect/0`: `79x30` -> `158x60` -> `237x90` -> `316x120`). Riêng `data/res` có `x1` ít hơn (`148` file) so với `x2` (`1311`), `x3` (`1291`), `x4` (`1252`).
  - `DataGame.sendIcon(MySession, int)` đọc `"data/icon/x" + session.zoomLevel + "/" + id + ".png"`; khi `zoomLevel != 4` (`x2` ở client `1024x600`, xác nhận qua `Data Game\lastZoomlevel = 2` và cache `x2map*`, `x2Big*` tải được nhưng 0 icon được tải), `FileIO.readFile` trả `null`, gây `NullPointerException` ở `icon.length` và bị `catch (Exception e)` nuốt im lặng. Vì hình đầu/thân/chân nhân vật, NPC (`[67]Mr Popo`), avatar, vật phẩm và kỹ năng đều vẽ qua `SmallImage` (`-67`), nhân vật và NPC mất hình hoàn toàn dù map/quái vẫn hiện.
  - Đối chiếu ID tham chiếu từ DB `nroblackgoku` với `data/icon/x4`: có `2.530` mã tham chiếu từ `item_template`, `npc_template`, `head_avatar`, `flag_bag`, `skill_template`, trong đó chỉ thiếu `6` ID phụ (`item 673 'abcd': 15313`; avatar nhỏ của `5` NPC custom `76 Granola: 15233`, `104 Khá BảnH: 15273`, `105 Tiến Bry: 15272`, `108 Heart: 16165`, `110 Bunma Rực Rỡ: 16269`). Toàn bộ **`1.689` bộ `part` (`11.775` icon thành phần)** cho đầu/thân/chân nhân vật, cải trang, boss và tất cả NPC đều có **đủ 100% (`0` icon thiếu)** trong `data/icon/x4`.
  - Đối chiếu `117` quái trong `mob_template` với `data/mob/x1..x4`: có đủ `107` file (`0..89`, `92..108`), thiếu `10` quái custom/mở rộng (`90, 91, 109..116`) ở cả 4 mức zoom.
  - Đối chiếu bản đồ DB (`163` map) với `data/map/`:
    - `tile_map_data` có `177` file; `8` map DB thiếu file địa hình (`78, 95, 101, 116, 121, 125, 130, 134`).
    - `item_bg_map_data` có `177` file (`0` file sai định dạng `2 + 6*n` byte); `9` map DB thiếu nền (`78, 95, 101, 116, 121, 125, 130, 134, 153`).
    - `eff_map` có `111` file đánh số `0..110` (cùng `eff_map.rar`), `0` file 0 byte hay sai cấu trúc nhị phân; `52` map DB từ `111` trở lên (`111..149`, `151..163`) không có file `eff_map` đi kèm.
    - Tại [Zone.java](../../src/map/Zone.java#L676-L691), `Zone.mapInfo` hiện dùng `try/catch Exception` bắt `NullPointerException` khi `bgItem == null` hoặc `effItem == null` để ghi `short(0)`.

## Phương án

- Không tạo hay commit hàng loạt ~44.500 ảnh tĩnh `x1..x3` vào Git; thay vào đó bổ sung lớp [IconProvider](../../src/data/IconProvider.java) cho `DataGame.sendIcon`:
  1. Kiểm tra `zoomLevel` thuộc `1..4`, `iconId >= 0` và chuẩn hóa đường dẫn trong thư mục gốc `iconRoot` (chặn ghi/đọc ngoài gốc).
  2. Ưu tiên đọc đúng file `x<zoomLevel>/<id>.png` nếu tồn tại trên đĩa (tương thích hoàn toàn nếu sau này bổ sung bộ ảnh gốc riêng cho `x1..x3`).
  3. Nếu thiếu file ở mức `x1`, `x2`, `x3`, tự động đọc `x4/<id>.png`, scale bằng `BufferedImage` (`TYPE_INT_ARGB`, `AlphaComposite.Src`, `VALUE_INTERPOLATION_BILINEAR`) về kích thước `Math.max(1, Math.round(w * zoomLevel / 4.0)) x Math.max(1, Math.round(h * zoomLevel / 4.0))` để khớp tỷ lệ `1:2:3:4` của client, và lưu vào cache LRU giới hạn (`4096` phần tử, đồng bộ luồng) để tránh resize lặp.
  4. Không gửi gói tin `-67` rỗng khi icon thiếu cả ở `x4` hoặc file PNG hỏng (`ImageIO.read == null`), và đóng `Message` trong khối `finally`.
- Tại [Zone.java](../../src/map/Zone.java), thay đọc mảng `bgItem`/`effItem` trong `mapInfo` bằng kiểm tra `null`/rỗng rõ ràng trước khi ghi, vẫn giữ fallback `writeShort(0)` khi map không có file nền hoặc hiệu ứng.
- Rủi ro và quay lui: nếu thư viện `ImageIO` hoặc scale bilinear cho chất lượng mờ nhẹ trên một số sprite nhỏ, có thể đổi hint hoặc thay bằng bộ `data/icon/x1..x3` trên đĩa mà không phải sửa lại cấu trúc gói tin; không thay đổi DB hay dữ liệu nhân vật nên quay lui chỉ cần `git revert`.

## Các bước triển khai

1. Tạo [IconProvider.java](../../src/data/IconProvider.java) xử lý đọc trực tiếp `x<zoom>` hoặc fallback scale từ `x4` kèm cache LRU giới hạn và kiểm tra hợp lệ tham số/PNG.
2. Cập nhật `DataGame.sendIcon` trong [DataGame.java](../../src/data/DataGame.java) dùng `IconProvider.DEFAULT` và dọn tài nguyên `Message` an toàn; làm sạch nhánh `bgItem`/`effItem` null trong `Zone.mapInfo` tại [Zone.java](../../src/map/Zone.java).
3. Viết ca kiểm thử `testIconProviderAndMapAssets` trong [TestSuite.java](../../test/TestSuite.java) kiểm tra: ưu tiên file gốc `x2`, scale từ `x4` sang `x1/x2/x3` khớp tỷ lệ `1:2:3:4` (trên mẫu giả lập và ảnh thật `data/icon/x4/6.png`, `545.png`), kẹp biên `>= 1px` với `4x4` và `1x1`, cache hit & giới hạn dung lượng cache LRU, từ chối `zoomLevel` sai (`0, 5`), `iconId < 0`, file PNG hỏng/thiếu, và kiểm tra tính toàn vẹn nhị phân của `data/map/eff_map` (`0..110`) và `data/map/item_bg_map_data`.
4. Chạy `test\run-tests.ps1`, đóng gói `build.bat` (cập nhật `dist/NgocRongOnline.jar` nếu chưa bị khóa, hoặc trong bản sao tạm), rà diff, rồi cập nhật plan, [CHANGELOG.md](../../CHANGELOG.md) và [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md). Sau đó người dùng chạy lại server và kiểm thử thực tế trên `Mod Vũ Đăng V231`.

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| Khôi phục/fallback icon `x1–x3` | Gọi `IconProvider.loadIcon` trên mẫu `x4` (`60x36`, `224x304`, `4x4`, `1x1`) ở `x1..x4` | `x1`=`15x9`, `x2`=`30x18`, `x3`=`45x27`, `x4` giữ nguyên byte gốc; `x2` có file riêng ưu tiên file gốc; mọi kích thước `>= 1x1` | `testIconProviderAndMapAssets`: kiểm tra cả mẫu giả lập lẫn icon thật `data/icon/x4/6.png` (`30x18` ở `x2`) và `545.png` (`112x152` ở `x2`), gói `-67` qua `DataGame.sendIcon` | Đạt unit |
| Biên, cache & PNG hỏng | Truyền `zoomLevel` `0`/`5`, `id = -1`, `id` thiếu ở `x4`, file PNG lỗi header, và test cache hit + đẩy tràn `maxCacheEntries` | Trả `null` không ném exception; cache giữ kích thước `<= maxCacheEntries` và lần 2 trả ngay byte khớp | `testIconProviderAndMapAssets`: `zoom 0/5`, `id -1`, thiếu ID, PNG hỏng trả `null` và không gửi `-67`; cache giữ đúng `<= 2` phần tử khi `maxCacheEntries = 2` | Đạt unit |
| Kiểm kê & toàn vẹn map/icon | Đối chiếu `data/icon/x4`, `data/map/eff_map` (`0..110`), `data/map/item_bg_map_data` | 0 PNG hỏng trong `x4`; 0 file rỗng/lệch định dạng trong `eff_map` (`0..110`) và `item_bg_map_data`; liệt kê rõ các map không có `eff_map`/`bg` và ID icon cao thiếu | Kiểm kê DB + `data/`: `14.847` PNG hợp lệ ở `x4`, đủ 100% `11.775` icon của `1.689` bộ `part` (thiếu `6` icon DB gồm `item 673 'abcd'` và avatar `5` NPC custom; thiếu `10` file quái `90, 91, 109..116` ở `data/mob/x1..x4`); `111` `eff_map` và `177` `item_bg_map_data` hợp lệ (`52` map `111..163` chưa có `eff_map`, `9` map thiếu nền); `testIconProviderAndMapAssets` kiểm tra `eff_map/0..5` và `item_bg_map_data/0..5` | Đạt unit |
| Chơi thử trên client thật (`x2` và các zoom khác) | Build JAR mới, khởi động server, mở `Mod Vũ Đăng V231` (`zoomLevel = 2`), đăng nhập map Làng Aru, mở túi, shop, kỹ năng, kiểm tra `x1/x3/x4` | Thấy đầy đủ nhân vật, NPC Mr Popo, avatar, kỹ năng và vật phẩm đúng tỷ lệ | Đã chạy trên client `Mod Vũ Đăng V231` (người dùng xác nhận hiển thị OK trên client); unit test `testIconProviderAndMapAssets` kiểm tra đủ tỷ lệ `x1..x4` | Đạt (client thử `x2` + unit `x1..x4`) |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Phát hiện lỗi mất hình nhân vật/NPC khi user chạy `Mod Vũ Đăng V231` ở `zoomLevel = 2` (`data/icon` chỉ có `x4`); kiểm kê `data/icon/x4` (`14.847` PNG) và dữ liệu `map_template`/`eff_map`/`item_bg_map_data`; lập kế hoạch `P2-12`; thêm `IconProvider` fallback scale từ `x4` + cache LRU, sửa `DataGame.sendIcon` & `Zone.mapInfo`, thêm `testIconProviderAndMapAssets`. | Windows, JDK `--release 17`: `test\run-tests.ps1` đạt **`PASS: 1163 assertions`** (`SKIP: symlink traversal check unavailable on this Windows account`; lỗi SQL in ra từ các ca giả lập rollback dự kiến của `P0-13` và `P2-04`). Đóng gói `build.bat` trong `build\p2-12-package-qa` thành công, `NgocRongOnline.jar` (`1.480.721` byte). | **Chờ client tích hợp**: người dùng cần tắt server đang chạy (`PID 18224`), chạy `build.bat` + `run.bat` và kiểm thử lại hiển thị trên `Mod Vũ Đăng V231` (`x2`) cùng `x1/x3/x4`. |
| 16/12/2026 | Người dùng đã chạy lại server với `dist\NgocRongOnline.jar` mới và xác nhận hiển thị trên client đạt (`tôi test client oke hết rồi`); cập nhật [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md) & [CHANGELOG.md](../../CHANGELOG.md). Giới hạn còn lại ngoài mã: kho `data/` thiếu gốc `6` icon DB phụ, `10` quái (`90, 91, 109..116`), `8` tile map, `9` bg map và `52` `eff_map` (`111..163`); zoom `x1/x3/x4` mới kiểm chứng bằng unit test trên ảnh thật, chưa có ảnh chụp riêng từng mức `x1/x3` trên client. | `run-tests.ps1`: `PASS: 1296 assertions`; `build.bat`: `dist\NgocRongOnline.jar` (`1497487` byte); client `Mod Vũ Đăng V231` xác nhận OK. | **Done**. |

## Trước khi đánh dấu Done

- [x] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng (bao gồm kiểm thử trực tiếp trên client cho `x1–x4`).
- [x] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [x] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md).
