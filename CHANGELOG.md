# Nhật ký thay đổi

Mỗi lượt làm việc có một mục, mới nhất ở trên. Xem [quy trình và mẫu ghi](docs/README.md). Hai mục đầu tiên theo thời gian được tổng hợp lại từ [kế hoạch P0–P2](KE_HOACH_FIX_P0_P1_P2.md) và các thay đổi trong mã.

## Chưa phát hành

### 16/12/2026 · ADM-02 · Menu admin cấp đệ tử/trứng cho user và nở trứng khi chưa có đệ · Chờ client tích hợp

- Thêm `ConstNpc.MENU_ADMIN_TARGET_PET = 535` (`ConstNpc.java`), bổ sung nút `"Cấp đệ tử"` vào `MENU_FIND_PLAYER` (`Input.java`, `NpcFactory.java`) và chuyển hướng `SubMenuService.BUFF_PET` sang helper chung `NpcFactory.openAdminTargetPetMenu` để admin cấp đủ 5 loại đệ tử (`grantPetToTargetForAdmin`) hoặc phát `1` `Quả Trứng` Mabư (`568`, `grantMabuEggToTargetForAdmin`, kiểm tra ô trống túi) cho user mục tiêu.
- Sửa `MabuEgg.openEgg` (`MabuEgg.java`), `QuaTrung` (`QuaTrung.java`) và `UseItem` (`UseItem.java` cho `568` và `1774`) để user nở Trứng Mabư hoặc kích hoạt vật phẩm `Đệ Black Goku` (`1774`) thành công ngay cả khi chưa có đệ tử (`pet == null`), đồng thời dọn đệ cũ an toàn khi đã có đệ.
- `test/run-tests.ps1` đạt **`PASS: 1245 assertions`** (thêm `testAdminTargetPetAndEggHatching`; bỏ qua ca symlink Windows của `P0-04`); `build.bat` đóng gói sạch trong `build\adm-02-package-qa` (`NgocRongOnline.jar` 1.484.289 byte). Còn chờ rebuild JAR, chạy lại server và kiểm thử trực tiếp trên client. Xem [plan ADM-02](docs/plans/ADM-02-cap-de-tu-trung-user.md).

### 16/12/2026 · ADM-01 · Menu chọn toàn bộ loại đệ tử admin · Chờ client tích hợp

- Thêm `ConstNpc.MENU_ADMIN_PET = 534` (`ConstNpc.java`), cập nhật nhánh `Đệ tử` trong `MENU_ADMIN` (`NpcFactory.java`) để mở bảng chọn đầy đủ 5 loại đệ tử hiện có (`Đệ tử thường`, `Mabư`, `Beerus`, `Black Goku`, `Black Goku Rose`, kèm nút `Đóng`) và kiểm tra quyền `player.isAdmin()` khi mở lẫn lúc xác nhận.
- Thêm `PetService.grantPetForAdmin` / `createOrReplacePet` (`PetService.java`) dọn đệ tử cũ/hợp thể an toàn (`unFusion`, `beforeDispose = true`, `dispose`), tạo đệ mới đồng bộ, gọi `joinMapMaster()` để đệ xuất hiện ngay cạnh admin ngoài map và gửi thông báo xác nhận.
- `test/run-tests.ps1` đạt **`PASS: 1214 assertions`** (thêm `testAdminPetSelectionMenu`; bỏ qua ca symlink Windows của `P0-04`); `build.bat` đóng gói sạch trong `build\adm-01-package-qa` (`NgocRongOnline.jar` 1.482.062 byte). Còn chờ test thực tế trên client. Xem [plan ADM-01](docs/plans/ADM-01-menu-chon-de-tu-admin.md).

### 16/12/2026 · P2-12 · Icon theo mức zoom và kiểm kê hiệu ứng bản đồ · Chờ client tích hợp

- Thêm [IconProvider](src/data/IconProvider.java) cho `DataGame.sendIcon` (`DataGame.java`): ưu tiên đọc file gốc `data/icon/x<zoom>` nếu có, tự fallback từ `data/icon/x4` và scale đúng tỷ lệ `1:2:3:4` (ARGB bilinear, tối thiểu `1x1`) kèm cache LRU tối đa `4.096` mục cho client `x1–x3` (khắc phục lỗi mất hình nhân vật/NPC/avatar trên client `Mod Vũ Đăng V231` chạy ở `zoomLevel = 2`). Không gửi gói `-67` rỗng khi thiếu icon cả ở `x4` hoặc file PNG hỏng; kiểm tra `bgItem`/`effItem` khác null trước khi ghi trong `Zone.mapInfo`.
- Kiểm kê toàn bộ `data/icon/x4` (`14.847` PNG hợp lệ; đủ 100% `11.775` icon của `1.689` bộ `part`, chỉ thiếu `6` ID phụ trong DB gồm `item 673` và avatar `5` NPC custom), `data/mob/x1..x4` (`107` file, thiếu `10` quái `90, 91, 109..116`), `eff_map` (`111` file `0..110` hợp lệ, `52` map `111..163` chưa có hiệu ứng), `item_bg_map_data` (`177` file hợp lệ, `9` map thiếu nền) và `tile_map_data` (`8` map thiếu địa hình).
- `test/run-tests.ps1` đạt **`PASS: 1163 assertions`** (thêm `testIconProviderAndMapAssets`; bỏ qua ca symlink Windows của `P0-04`); `build.bat` đóng gói sạch trong `build\p2-12-package-qa` (`NgocRongOnline.jar` 1.480.721 byte). Còn chờ rebuild JAR, khởi động lại server và kiểm thử trực tiếp trên client `x1–x4`. Xem [plan P2-12](docs/plans/P2-12-icon-hieu-ung-map.md).

### 16/12/2026 · P2-04 · Chế tạo Thiên Sứ chỉ xảy ra khi xác nhận · Chờ DB/client tích hợp

- Thống nhất một định nghĩa công thức `AngelCraftRecipe` (`1` Công thức `1071..1073`/`1084..1086`, `999` Mảnh Thiên Sứ, `1` Đá nâng cấp, `1` Đá may mắn, phí `10.000.000` vàng, cộng thêm `0–15%` chỉ số chiến đấu `{0, 14, 22, 23, 47}` và giữ nguyên option `21` yêu cầu sức mạnh).
- Tách `CheTaoTrangBiThienSu.showInfoCombine` chỉ hiển thị menu (tuyệt đối không trừ đồ/vàng lúc xem trước), sửa `CheTaoTS`/`craft` khóa `inventory` đọc lại trạng thái thật và ghi `PlayerDAO.updateTradeInventory` trong cùng `JdbcTransaction`, chặn chỉ số túi trùng/ngoài biên ở `CombineService` và kiểm tra ngữ cảnh ở `Whis.confirmMenu`.
- `test/run-tests.ps1` đạt **`PASS: 1120 assertions`** (thêm `testAngelEquipmentCrafting`; bỏ qua ca symlink Windows của `P0-04`), `build.bat` đóng gói sạch trong `build\p2-04-package-qa` (`NgocRongOnline.jar` 1.476.798 byte). Còn chờ test client + DB thật. Xem [plan P2-04](docs/plans/P2-04-che-tao-thien-su.md).

### 16/12/2026 · P2-03 · Đếm ngược bảo trì đúng đơn vị · Chờ kiểm thử tích hợp

- Thống nhất `Maintenance.startAfter(long, TimeUnit)` (đưa `start(int)` và `startNew(int)` về cùng đơn vị giây thay vì gán cứng `2` giây), tách trạng thái báo trước (`isScheduled`) khỏi `isRunning` để người chơi vẫn cập nhật trong thời gian đếm ngược, tính thời gian còn lại theo `deadlineMillis`, chặn gọi lặp/đóng hai lần bằng `AtomicBoolean`, và đổi nút quản trị thành `"Bảo trì\n30 giây"` (`Command.java`, `NpcFactory.java`).
- `test/run-tests.ps1` đạt **`PASS: 1058 assertions`** (thêm `testMaintenanceCountdown` cho các mốc 2/30/60/120 giây bằng đồng hồ giả, trễ nhịp 95 giây, gọi song song, ngắt bằng `startImmediately()`, và ca bỏ qua symlink trên Windows); `build.bat` đóng gói thành công trong `build\p2-03-package-qa` (`NgocRongOnline.jar` 1.468.198 byte), `git diff --check` sạch.
- Còn chờ diễn tập chạy tắt server/client thực tế cùng `P1-10`. Xem [plan P2-03](docs/plans/P2-03-bao-tri-dem-nguoc.md).

### 15/12/2026 · P2-01 · Giftcode đúng hạn, đủ quà và không mất lượt · Chờ DB/client tích hợp

- Nạp từng giftcode độc lập và từ chối cấu hình JSON, template, option, ngày, số lượng hoặc ID trùng không hợp lệ. Thời gian nhận dùng `datecreate <= now < expired`; `count_left = -1` vẫn không giới hạn.
- Chuẩn bị toàn bộ quà trước khi ghi. Lượt, ví, túi và lịch sử nhân vật dùng cùng transaction; RAM đổi sau commit. Vàng dùng trần 200 tỷ, ngọc/ngọc khóa 200 triệu; phần thưởng vượt trần hoặc thiếu chỗ bị từ chối nguyên gói.
- Bỏ sáu giftcode mẫu có quà quá lớn/JSON sai khỏi `nro.sql`; không tự sửa DB cũ. Xem [hướng dẫn giftcode](docs/giftcode.md) và [plan P2-01](docs/plans/P2-01-giftcode.md).
- `test/run-tests.ps1` đạt **1.019 assertions**; bỏ qua kiểm tra symlink trên Windows. JDBC giả lập kiểm tra rollback, code vô hạn, nhận lặp và hai người tranh lượt cuối. `build.bat` thành công trên bản sao tạm; JAR 1.465.541 byte. Chưa có DB/client tích hợp nên task vẫn chờ nghiệm thu.

### 15/12/2026 · DOC-01 · Quy trình làm task · Done

- Thêm [quy tắc dự án](AGENTS.md), [mẫu plan](docs/plans/MAU.md) và [hướng dẫn](docs/README.md). Mỗi lượt làm việc đều phải cập nhật nhật ký, kể cả khi task còn mở.
- Đã kiểm tra các liên kết nội bộ, lệnh và diff. Trên mã hiện tại, `test/run-tests.ps1` đạt 979 assertion, bỏ qua một ca liên kết tượng trưng trên Windows. `build.bat` tạo JAR thành công trong bản sao riêng.
- [Kế hoạch và kết quả DOC-01](docs/plans/DOC-01-quy-trinh-task.md) ghi chi tiết kiểm tra. Năm mục ở hai lượt trước vẫn chờ nghiệm thu riêng.

### 15/12/2026 · P2-02, P2-05 · Rồng Thần và Đại hội võ thuật · Chờ kiểm thử

- Menu điều ước 1 sao chuyển theo vòng 1 → 2 → 3 → 1. Người triệu hồi có thể chọn nâng quần của mình hoặc đệ. Điều ước vàng cộng tối đa 10 tỷ, giới hạn tổng số dư ở 200 tỷ.
- Trận đấu tính 180 giây từ lúc bắt đầu thi đấu, lấy mức thưởng khi ghép trận và chặn quyết toán lặp.
- Lượt sửa này đã chạy `git diff --check`, chưa chạy build hoặc test. Cần thử các trang, giới hạn trang bị, hết giờ, mất kết nối, cả 5 hạng giải và các cách kết thúc trận. Quy tắc tiêu ngọc khi hết giờ hoặc ngắt kết nối còn chờ chốt.

### 15/12/2026 · P1-08, P2-06, P2-10 · Boss, trang bị và kẻ thù · Chờ kiểm thử

- Chuyển thời gian chờ của boss sang vòng cập nhật, sửa điều kiện gỡ mù và thông báo chết lặp. Giới hạn chỉ số boss kho báu sau khi nhân bằng `long`.
- Kiểm tra ô trang bị và chỗ trống trước khi cất đồ. Đối chiếu đúng ID khi thêm kẻ thù.
- Lượt sửa này đã chạy `git diff --check`, chưa chạy build hoặc test. Cần kiểm tra hồi sinh, người mới vào khu, cấp 1/10/11/110, rương đầy và dữ liệu sau đăng nhập lại.
