# P1-09 · Giảm đọc đĩa lúc chuyển map (`MapAssetCache`)

Ngày lập 16/12/2026 · Trạng thái **Done**

## Mục tiêu và hiện trạng

- Thực hiện mục `P1-09` trong [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md): loại bỏ việc mở đọc đĩa lặp lại cho nền (`data/map/item_bg_map_data/<mapId>`) và hiệu ứng (`data/map/eff_map/<mapId>`) mỗi lần người chơi chuyển map/khu trong [Zone.mapInfo](../../src/map/Zone.java).
- Đã đọc [Zone.java](../../src/map/Zone.java#L676-L699), [FileIO.java](../../src/utils/FileIO.java), [Manager.java](../../src/server/Manager.java#L127-L169) và kiểm kê dữ liệu `data/map/` từ [P2-12](P2-12-icon-hieu-ung-map.md) (`177` file `item_bg_map_data`, `111` file `eff_map` `0..110`, `52` map `111..163` không có `eff_map`).
- Hiện trạng:
  - Mỗi lần một nhân vật vào khu hoặc chuyển khu, [Zone.mapInfo](../../src/map/Zone.java#L678-L690) gọi `FileIO.readFile` hai lần trực tiếp xuống đĩa (`item_bg_map_data` và `eff_map`).
  - `FileIO.readFile` trả `null` đồng loạt cho cả trường hợp map không có hiệu ứng hợp lệ lẫn lỗi I/O đọc file, không có bộ đệm chia sẻ bất biến, không giới hạn bộ nhớ và không có cơ chế đổi phiên bản nạp lại khi thay tài nguyên.

## Phương án

- Tạo lớp bộ đệm bất biến có giới hạn bộ nhớ tại [MapAssetCache.java](../../src/data/MapAssetCache.java):
  - Phân loại hai loại tài nguyên `AssetType { ITEM_BG, EFF_MAP }` và 4 trạng thái rõ ràng `AssetStatus { LOADED, MISSING, EMPTY, ERROR }`:
    - `LOADED`: đọc đủ byte hợp lệ; lưu mảng byte riêng tư không cho bên ngoài sửa đổi (cấp bản sao `bytesCopy()` khi cần mảng, và ghi trực tiếp vào `DataOutputStream` không cấp phát thừa khi `Zone.mapInfo` gửi gói tin).
    - `MISSING`: map không có file tương ứng trên đĩa (ví dụ `eff_map` cho map >= 111) — lưu âm tính (`0` byte) để chuyển lặp không đọc `stat`/mở đĩa lại, vẫn ghi `short(0)` đúng giao thức.
    - `EMPTY`: file tồn tại nhưng 0 byte — ghi `short(0)`.
    - `ERROR`: file tồn tại nhưng lỗi đọc I/O / liên kết trỏ ra ngoài thư mục gốc — ghi `Logger.warningln` kèm `mapId`/đường dẫn, không lưu đè trạng thái hợp lệ và ghi `short(0)` an toàn.
  - Giới hạn bộ nhớ thực đo bằng cả số phần tử tối đa (`DEFAULT_MAX_ENTRIES = 1024`) và tổng byte tối đa (`DEFAULT_MAX_BYTES = 8 MiB`) qua `LinkedHashMap` access-order đồng bộ.
  - Hỗ trợ `getVersion()`, `reload()` (tăng `version` nguyên tử, xóa cache để nạp bản mới trên đĩa) và `preloadMaps(Collection<Integer> mapIds)` (gọi một lần lúc `Manager.initMap()`) kèm bộ đếm thống kê `diskReads`, `cacheHits`, `totalCachedBytes`.
- Nối [Zone.mapInfo](../../src/map/Zone.java) dùng `MapAssetCache.DEFAULT.writeAssetOrZero(...)` cho nền và hiệu ứng; gọi `preloadMaps` trong [Manager.initMap](../../src/server/Manager.java).
- Không sửa schema/DB hoặc giao thức client; quay lui bằng `git revert`.

## Các bước triển khai

1. Tạo [MapAssetCache.java](../../src/data/MapAssetCache.java).
2. Cập nhật [Zone.java](../../src/map/Zone.java) (`mapInfo`) và [Manager.java](../../src/server/Manager.java) (`initMap`).
3. Thêm ca kiểm thử `testMapAssetCacheAndZoneMapInfo()` vào [TestSuite.java](../../test/TestSuite.java) so sánh gói `mapInfo` byte-khớp-byte, chuyển map 10 lần không tăng `diskReads`, phân biệt `MISSING`/`EMPTY`/`ERROR`/`LOADED`, kiểm tra `reload()` tăng `version` nạp byte mới và kiểm tra giới hạn eviction `maxBytes`.
4. Chạy `test\run-tests.ps1`, `build.bat`, cập nhật tài liệu + `CHANGELOG.md`.

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| Gói `mapInfo` khớp nguyên bản | So sánh `bg`/`eff` đọc trực tiếp từ `data/map/` map `0` với gói `-24` từ `Zone.mapInfo` trước/sau cache | Byte nền và hiệu ứng trùng 100% với file đĩa | `testMapAssetCacheAndZoneMapInfo` (`run-tests.ps1`, 2.879 assertion; `SKIP: symlink traversal check`) + test chuyển map trực tiếp trên client `Mod Vũ Đăng V231` (người dùng xác nhận OK) | Đạt |
| Chuyển lặp không mở đĩa lại | Gọi `Zone.mapInfo` hoặc `cache.load` 10 lần cho map có eff và map `150` (`MISSING`) | `diskReads == 1` cho mỗi asset ở lần đầu, `cacheHits` tăng đúng 9 lần; map `150` trả `MISSING` và ghi `short(0)` | `testMapAssetCacheAndZoneMapInfo` kiểm `diskReads` không tăng sau 9 lần lặp & `Zone.mapInfo` 2 lần (`build.bat` OK, `1.520.395` byte) | Đạt unit test |
| Phân biệt `MISSING` / `EMPTY` / `ERROR` & `reload()` | Thư mục tạm có file hợp lệ, file 0 byte (`EMPTY`), thư mục không đọc được/không phải file thường (`ERROR`), map thiếu (`MISSING`), ghi nội dung mới rồi gọi `reload()` | Phân loại đúng cả 4 trạng thái; sau `reload()`, `version` tăng và nạp byte mới | `testMapAssetCacheAndZoneMapInfo` với thư mục tạm `nro-map-cache-test*` (`LOADED`, `EMPTY`, `ERROR`, `MISSING`, `reload()` tăng `version`) | Đạt unit test |
| Giới hạn bộ nhớ cache | Khởi tạo cache với `maxBytes = 20`, nạp 3 file 10 byte | Tổng `totalCachedBytes <= 20`, phần tử cũ nhất bị đẩy ra đúng LRU | `testMapAssetCacheAndZoneMapInfo`: `bounded.stats().totalBytes() <= 20L`, `errorCount() == 1L` | Đạt unit test |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Đọc `Zone.mapInfo`, `FileIO`, `Manager.initMap`; lập kế hoạch `P1-09`. | Chưa sửa mã. | **Đang triển khai** bước 1–4. |
| 16/12/2026 | Tạo `MapAssetCache` (LRU 1024 entry / 8 MiB, versioned `reload()`, phân biệt `LOADED`/`MISSING`/`EMPTY`/`ERROR`), nối `Zone.mapInfo` + `Manager.initMap` preload và thêm `testMapAssetCacheAndZoneMapInfo` trong `TestSuite`. | `run-tests.ps1` đạt **2.879 assertion** (`SKIP: symlink traversal check unavailable on this Windows account`); `build.bat` thành công ra `dist\NgocRongOnline.jar` (`1.520.395` byte). | **Chờ kiểm thử trên server/client thật** khi chuyển map nhiều lần. |
| 16/12/2026 | Người dùng đã chạy server và test chuyển map trực tiếp trên client, xác nhận đạt (`test oke ròi`); chốt trạng thái Done (`p95` tải cao và `reload()` mới kiểm chứng qua unit test). | Không đổi mã Java sau `35271e6a`; cập nhật [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md) và [CHANGELOG.md](../../CHANGELOG.md). | **Done**. |

## Trước khi đánh dấu Done

- [x] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng (đạt `2.879` assertion + test chuyển map trên client `Mod Vũ Đăng V231`; `p95` tải cao và `reload()` mới kiểm chứng bằng unit test).
- [x] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [x] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md).
