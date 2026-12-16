# ADM-01 · Menu chọn toàn bộ loại đệ tử trong menu admin

Ngày lập 16/12/2026 · Trạng thái **Done**

## Mục tiêu và hiện trạng

- Yêu cầu người dùng: khi mở menu admin (`menu`) rồi bấm nút **"Đệ tử"**, phải hiển thị danh sách toàn bộ các loại đệ tử hiện có trong game để admin chọn và nhận/đổi đệ tử rõ ràng, xuất hiện ngay.
- Đã đọc [AGENTS.md](../../AGENTS.md), [CHANGELOG.md](../../CHANGELOG.md), [docs/README.md](../README.md), [ConstNpc.java](../../src/consts/ConstNpc.java), [Command.java](../../src/server/Command.java), [NpcFactory.java](../../src/npc/NpcFactory.java), [PetService.java](../../src/services/PetService.java), [Pet.java](../../src/player/Pet.java), [Player.java](../../src/player/Player.java) và bảng `part` trong `nroblackgoku`.
- Hiện trạng trong mã nguồn:
  - Trong [NpcFactory.java](../../src/npc/NpcFactory.java#L533-L535), `ConstNpc.MENU_ADMIN` nhánh `case 1` ("Đệ tử") gọi thẳng `PetService.gI().createNormalPet(player, null);` rồi đóng menu, không mở menu con nào, không có thông báo xác nhận, và không cho chọn `Mabư`, `Beerus`, `Black Goku`, `Black Goku Rose` dù [PetService.java](../../src/services/PetService.java#L212-L236) và [Pet.java](../../src/player/Pet.java#L725-L845) định nghĩa đủ 5 loại (`typePet` `0..4`).
  - `PetService.createNormalPet` tạo `Pet` trong `new Thread` với `Thread.sleep(1000)` mà không dọn/thoát hợp thể đệ tử cũ (`player.pet`) trước khi ghi đè `player.pet = pet`, không gọi `pet.joinMapMaster()` ngay, khiến nếu admin đứng trong Nhà (`mapId 21–23`, [Player.java](../../src/player/Player.java#L395) bỏ qua `pet.update()`) hoặc đang ở Làng Aru chưa tới chu kỳ `Player.update()`, đệ tử không hiện ngay hoặc đệ tử cũ kẹt trạng thái.
  - Kiểm tra khi thử nghiệm thực tế trên client: nhận đệ xong hiện thông báo ngay nhưng đệ không xuất hiện tức thì mà một lúc sau mới hiện. Nguyên nhân: `PetService.createNewPet` chỉ gán `hpg/mpg` rồi gọi `pet.nPoint.setFullHpMp()` mà chưa gọi `pet.nPoint.calPoint()`, làm `hpMax = 0`, `hp = 0` → `pet.isDie() == true` → `Pet.joinMapMaster()` bị bỏ qua ở thời điểm tạo cho đến khi có chu kỳ cập nhật sau tính lại chỉ số và hồi sinh đệ.

## Phương án

- Thêm hằng số `ConstNpc.MENU_ADMIN_PET = 534` trong [ConstNpc.java](../../src/consts/ConstNpc.java) (không trùng các menu `CON_MEO` hiện có).
- Thêm bảng mô tả `PetOption` (`typePet` `0..4`) và hàm `grantPetForAdmin(Player player, byte typePet)` / `createOrReplacePet(Player player, byte typePet, byte gender)` trong [PetService.java](../../src/services/PetService.java):
  - Xác thực `player != null`, `0 <= typePet <= 4`, chuẩn hóa `gender` (`0..2`, mặc định theo `player.gender`).
  - Nếu `player.pet != null`: gỡ hợp thể an toàn (`unFusion()` nếu `player.zone != null`, ngược lại đặt lại `player.fusion.typeFusion = ConstPlayer.NON_FUSION`) rồi gọi `player.pet.dispose()` (tự thoát map cũ và giải phóng tham chiếu `master`), gán `player.pet = null` trước khi tạo đệ mới.
  - Tạo đệ đồng bộ qua `createNewPet(player, typePet == 1, typePet == 2, typePet == 3, typePet == 4, gender)` giữ nguyên chỉ số gốc của từng loại (tách khỏi `P2-08`), và gọi `pet.nPoint.calPoint()` trước `pet.nPoint.setFullHpMp()` để đệ tử có ngay `hpMax > 0`, `hp > 0` (`!isDie()`) và `joinMapMaster()` đẩy gói `-5` vào map đồng bộ ngay khi nhận.
  - Nếu `player.zone != null`: gọi ngay `player.pet.joinMapMaster()`, thông báo `"Đã nhận đệ tử <Tên>"` qua `Service.gI().sendThongBao`, và gửi lời chào trên đệ tử nếu đệ vào cùng khu với sư phụ.
- Cập nhật [NpcFactory.java](../../src/npc/NpcFactory.java):
  - `MENU_ADMIN` nhánh `case 1`: kiểm tra `player.isAdmin()` (đã có ở đầu switch `MENU_ADMIN`) và mở `ConstNpc.MENU_ADMIN_PET` hiển thị đủ 5 loại đệ tử (`"Đệ tử\nthường"`, `"Đệ tử\nMabư"`, `"Đệ tử\nBeerus"`, `"Đệ tử\nBlack Goku"`, `"Black Goku\nRose"`, `"Đóng"`) kèm thông tin đệ hiện tại.
  - Thêm `case ConstNpc.MENU_ADMIN_PET` trong `CON_MEO.confirmMenu`: kiểm tra lại `player.isAdmin()` theo `P0-01`; `select` trong `0..4` gọi `PetService.gI().grantPetForAdmin(player, (byte) select)`; `select == 5` ("Đóng") hoặc ngoài biên bỏ qua an toàn.
- Giữ nguyên chữ ký các hàm `create*Pet`/`change*Pet` cũ cho `MabuEgg`, `UseItem`, `SuperBroly`, `NangCapDeTuBlackGokuRose` và `BUFF_PET`. Không thay đổi schema hay DB nên quay lui bằng `git revert`.

## Các bước triển khai

1. Thêm `MENU_ADMIN_PET` vào [ConstNpc.java](../../src/consts/ConstNpc.java).
2. Bổ sung `PetOption` và `grantPetForAdmin` / `createOrReplacePet` vào [PetService.java](../../src/services/PetService.java).
3. Cập nhật nhánh `MENU_ADMIN` (`case 1`) và thêm `case ConstNpc.MENU_ADMIN_PET` trong [NpcFactory.java](../../src/npc/NpcFactory.java).
4. Thêm `testAdminPetSelectionMenu()` vào [TestSuite.java](../../test/TestSuite.java) kiểm tra: từ chối người không có `isAdmin` ở cả bước mở và xác nhận, mở menu hiển thị đủ 5 loại mà không sửa `player.pet`, chọn từng loại `0..4`, thay thế đệ cũ đang hợp thể (`dispose()` + `beforeDispose == true` + reset `fusion`), và chọn `"Đóng"` / chỉ số sai giữ nguyên đệ hiện tại.
5. Chạy `test\run-tests.ps1`, kiểm tra đóng gói `build.bat`, rà diff và cập nhật plan, [CHANGELOG.md](../../CHANGELOG.md).

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| Kiểm tra quyền admin (P0-01) | Gọi `CON_MEO.confirmMenu` ở `MENU_ADMIN` (`select=1`) và `MENU_ADMIN_PET` (`select=0..4`) với `isAdmin=false` | Không mở menu đệ, không tạo/thay `player.pet` | `testAdminPetSelectionMenu`: `isAdmin=false` giữ nguyên `indexMenu` và `player.pet == null` | Đạt unit |
| Mở menu hiển thị đủ 5 đệ | Admin gọi `MENU_ADMIN` (`select=1`) | Mở `ConstNpc.MENU_ADMIN_PET` với đủ 5 loại (`0..4`) và nút `"Đóng"`, chưa đổi `player.pet` | `testAdminPetSelectionMenu`: chuyển sang `ConstNpc.MENU_ADMIN_PET` (`534`), gói `32` chứa đủ `"Đệ tử\nthường"`, `"Đệ tử\nMabư"`, `"Đệ tử\nBeerus"`, `"Đệ tử\nBlack Goku"`, `"Black Goku\nRose"`, `"Đóng"` | Đạt unit |
| Tạo và thay thế cả 5 loại | Admin chọn lần lượt `select = 0, 1, 2, 3, 4`, kể cả khi đang hợp thể Porata và khi đang đứng trong map | `player.pet.typePet` khớp `0..4`, `hp > 0`, `hpMax > 0`, `!isDie()`, đệ vào ngay `player.zone` và gửi gói `-5` đồng bộ, đệ cũ bị `dispose`, fusion reset | `testAdminPetSelectionMenu`: cả 5 loại `0..4` khớp `typePet`, đầu (`285/297/508/1627/1624`), thân, chân, `-player.id`, `hp > 0`, `hpMax > 0`, `!isDie()`, `current.zone == testZone`, `Message(-5)` gửi đồng bộ ngay lúc nhận; đệ cũ `master == null`, `beforeDispose == true`, `nPoint == null`, `fusion == NON_FUSION` | Đạt unit |
| Đóng menu và chỉ số biên | Admin chọn `select = 5` ("Đóng"), `-1`, `9` | Giữ nguyên `player.pet` hiện tại, không ném exception | `testAdminPetSelectionMenu`: đệ hiện tại giữ nguyên không bị `dispose` | Đạt unit |
| Thử trực tiếp trên client | Build JAR, chạy `run.bat`, mở `Mod Vũ Đăng V231`, chat `menu` -> `Đệ tử` -> chọn từng loại | Hiện bảng đủ 5 loại, nhận đệ xong thấy đệ đứng cạnh ngay | Đã build `dist\NgocRongOnline.jar` (`1497487` byte), người dùng chạy `run.bat` và test trực tiếp trên client xác nhận đạt (`tôi test client oke hết rồi`) | Đạt (client) |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Đọc `NpcFactory`, `PetService`, `Pet`, `Player`, `ConstNpc`, `UseItem` và kiểm tra DB `part`; lập kế hoạch `ADM-01`; thêm `ConstNpc.MENU_ADMIN_PET = 534`, `PetService.grantPetForAdmin` / `createOrReplacePet` (dọn đệ cũ/hợp thể, đặt `beforeDispose = true`, gọi `joinMapMaster()` ngay, thông báo + chat), cập nhật `NpcFactory` mở đủ 5 loại đệ, và thêm `testAdminPetSelectionMenu`. | Windows, JDK `--release 17`: lần chạy test đầu phát hiện `Player` giả lập cần `isPlayer = true` để qua `NpcService.createMenu`, lần hai phát hiện `Player.dispose()` không tự đặt `beforeDispose = true` (đã thêm `player.pet.beforeDispose = true` trước `dispose()`). Chạy lại `test\run-tests.ps1` đạt **`PASS: 1214 assertions`** (`SKIP: symlink traversal check unavailable on this Windows account`; log SQL rollback giả lập dự kiến ở `P0-13`, `P2-04`). `build.bat` trong `build\adm-01-package-qa` tạo sạch `NgocRongOnline.jar` (`1.482.062` byte). | Đã commit trong `b7cb1876`, chờ test thực tế trên client. |
| 16/12/2026 | Test thực tế phát hiện nhận đệ báo thành công nhưng một lúc sau đệ mới hiện. Xác định nguyên nhân tại `PetService.createNewPet` thiếu `pet.nPoint.calPoint()` trước `setFullHpMp()`, làm `hpMax = 0`, `hp = 0` (`isDie() == true`), khiến `joinMapMaster()` bỏ qua ở thời điểm tạo. Sửa gọi `pet.nPoint.calPoint()` trước `setFullHpMp()` và bổ sung assert `!isDie()` + `Zone` spawn đồng bộ (`Message(-5)`) vào `testAdminPetSelectionMenu`. | Windows, JDK `--release 17`: `test\run-tests.ps1` đạt **`PASS: 1260 assertions`** (`SKIP: symlink traversal check unavailable on this Windows account`; log SQL rollback giả lập dự kiến ở `P0-13`, `P2-04`). `build.bat` trong `build\adm-01-fix-qa` tạo sạch `NgocRongOnline.jar` (`1.484.307` byte). | **Chờ client tích hợp**: người dùng cần tắt server đang giữ cổng `14445`, chạy `build.bat` rồi `run.bat` và test lại nhận đệ tức thì trên client. |
| 16/12/2026 | Nghiệm thu sau kiểm thử thực tế trên `dist\NgocRongOnline.jar` mới (`1497487` byte) và `run.bat`: người dùng xác nhận test client đạt toàn bộ; tổng bộ test hiện tại đạt `1296 assertions` (`run-tests.ps1`), `git diff --check` sạch. | `run-tests.ps1`: `PASS: 1296 assertions` (`SKIP` symlink Windows); `build.bat`: `dist\NgocRongOnline.jar` (`1497487` byte); người dùng xác nhận test client OK. | **Done**. |

## Trước khi đánh dấu Done

- [x] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng (gồm kiểm thử trên client thật).
- [x] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [x] Đã cập nhật [changelog](../../CHANGELOG.md) và tài liệu liên quan.
