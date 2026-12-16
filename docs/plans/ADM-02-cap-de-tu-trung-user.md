# ADM-02 · Menu admin cấp đệ tử / trứng cho user và nở trứng khi chưa có đệ

Ngày lập 16/12/2026 · Trạng thái **Done**

## Mục tiêu và hiện trạng

- Yêu cầu người dùng và các điểm đã chốt:
  - Chỉ đặt trong **menu Admin** (khi dùng `menu` → `Tìm kiếm người chơi` hoặc bấm vào người chơi trên map qua `SubMenuService.BUFF_PET`) để admin chọn cấp trực tiếp 1 trong 5 loại đệ tử (`Đệ tử thường`, `Mabư`, `Beerus`, `Black Goku`, `Black Goku Rose`) **hoặc phát `Quả Trứng` Mabư (`568`)** cho người chơi mục tiêu; không thêm menu nhận đệ miễn phí cho user ở NPC Nhà (`Ông Gôhan`/`Moori`/`Paragus`).
  - Sửa **Quả Trứng Mabư (`568` / `MabuEgg` / `QuaTrung`)** và vật phẩm **`Đệ Black Goku` (`1774`)** để user có thể ấp/nở/sử dụng thành công **ngay cả khi chưa có đệ tử** (`player.pet == null`), đồng thời vẫn hỗ trợ thay thế an toàn nếu đã có đệ.
- Đã đọc [AGENTS.md](../../AGENTS.md), [CHANGELOG.md](../../CHANGELOG.md), [ConstNpc.java](../../src/consts/ConstNpc.java), [Input.java](../../src/services/func/Input.java), [SubMenuService.java](../../src/services/SubMenuService.java), [NpcFactory.java](../../src/npc/NpcFactory.java), [PetService.java](../../src/services/PetService.java), [MabuEgg.java](../../src/npc/MabuEgg.java), [QuaTrung.java](../../src/npc/list/QuaTrung.java), [UseItem.java](../../src/services/func/UseItem.java), [InventoryService.java](../../src/player/Service/InventoryService.java), [OngGohan.java](../../src/npc/list/OngGohan.java) và bảng `item_template` (`568`, `1774`, `is_up_to_up = 1`).
- Hiện trạng trong mã nguồn:
  - [Input.java](../../src/services/func/Input.java#L217-L219) (`FIND_PLAYER`) chỉ mở `MENU_FIND_PLAYER` với 5 nút (`Đi tới`, `Gọi tới đây`, `Đổi tên`, `Ban`, `Kick`), chưa có nút cấp đệ tử / phát trứng cho user đó.
  - [SubMenuService.java](../../src/services/SubMenuService.java#L58-L64) (`BUFF_PET`) và [NpcFactory.java](../../src/npc/NpcFactory.java#L408-L420) chỉ xác nhận cấp duy nhất Đệ tử thường và bỏ qua nếu `pl.pet != null`, không cho chọn 5 loại đệ hoặc phát trứng.
  - [MabuEgg.java](../../src/npc/MabuEgg.java#L53-L70) chặn `if (this.player.pet != null)` với thông báo `"Yêu cầu phải có đệ tử"` nên user chưa có đệ không thể cho trứng Mabư nở; ngoài ra `openEgg` ngủ 4 giây rồi mới gọi `createMabuPet` bất đồng bộ trước khi `changeMapInYard`, dễ lệch lúc chuyển map.
  - [UseItem.java](../../src/services/func/UseItem.java#L1031-L1039) (`Black` cho item `1774`) cũng chặn `if (player.pet != null)` nên user chưa có đệ không dùng được vật phẩm `Đệ Black Goku` (`1774`); trường hợp `568` ở dòng `737` thiếu kiểm tra `pl.zone != null` và không gửi thông báo hướng dẫn về nhà ấp trứng khi sử dụng ngoài nhà.

## Phương án

- Thêm `ConstNpc.MENU_ADMIN_TARGET_PET = 535` trong [ConstNpc.java](../../src/consts/ConstNpc.java).
- Thêm các hàm cấp mục tiêu vào [PetService.java](../../src/services/PetService.java):
  - `grantPetToTargetForAdmin(Player admin, Player target, byte typePet)`: kiểm tra lại `admin.isAdmin()` và `target` hợp lệ (chưa bị `dispose` / `nPoint != null`), dùng lại `createOrReplacePet(target, typePet, target.gender)`, gửi thông báo cho `target` và gửi xác nhận cho `admin` (nếu `admin != target`).
  - `grantMabuEggToTargetForAdmin(Player admin, Player target)`: kiểm tra `admin.isAdmin()`, khóa `target.inventory`, tạo `Item` mẫu `568` (`1` quả), gọi `InventoryService.gI().addItemBag(target, egg)`. Nếu hành trang đầy thì báo admin và giữ nguyên túi; ngược lại cập nhật `sendItemBags(target)` và thông báo cho hai bên.
- Gom mở menu cấp đệ/trứng mục tiêu thành một helper dùng chung `NpcFactory.openAdminTargetPetMenu(Player admin, Player target)` trong [NpcFactory.java](../../src/npc/NpcFactory.java):
  - Hiển thị thông tin mục tiêu (tên, tình trạng đệ hiện tại, trạng thái trứng Mabư) cùng 7 lựa chọn: `"Đệ tử\nthường"`, `"Đệ tử\nMabư"`, `"Đệ tử\nBeerus"`, `"Đệ tử\nBlack Goku"`, `"Black Goku\nRose"`, `"Phát Trứng\nMabư"`, `"Đóng"`.
  - Gọi từ hai lối vào: nút `case 5` (`"Cấp đệ tử"`) mới trong [Input.java](../../src/services/func/Input.java) (`MENU_FIND_PLAYER`) và `case BUFF_PET` trong [SubMenuService.java](../../src/services/SubMenuService.java).
  - Ở xử lý `ConstNpc.MENU_ADMIN_TARGET_PET`: kiểm tra lại `player.isAdmin()`, lấy & gỡ `PLAYERID_OBJECT.remove(player.id)` để tránh giữ tham chiếu cũ (giữ kiểm tra quyền ở `ConstNpc.BUFF_PET` để tương thích ngược).
- Sửa cơ chế nở trứng / dùng item triệu hồi cho user khi `pet == null`:
  - Trong [MabuEgg.java](../../src/npc/MabuEgg.java): tách `openEgg(int gender, long delayMs)` (`openEgg(int gender)` giữ `4000L` cho luồng game thật, test gọi `0L`); xóa điều kiện chặn `player.pet != null`; gọi `destroyEgg()`, dùng `PetService.gI().createOrReplacePet(targetPlayer, (byte) 1, gender)` đồng bộ để tạo/đổi đệ Mabư ngay cả khi chưa có đệ, rồi mới chuyển map ra sân nhà (`targetPlayer.gender * 7`) nếu `targetPlayer.zone != null`.
  - Trong [QuaTrung.java](../../src/npc/list/QuaTrung.java): kiểm tra `player.mabuEgg != null` ở `openBaseMenu` trước khi gửi trạng thái trứng; hiển thị câu xác nhận phù hợp khi `player.pet == null` vs `player.pet != null`.
  - Trong [UseItem.java](../../src/services/func/UseItem.java): `case 568` kiểm tra `pl.zone != null` và thông báo `"Bạn đã nhận được Trứng Mabư, hãy về nhà để ấp nở"`; `Black(Player, Item)` dùng `PetService.gI().createOrReplacePet(player, (byte) 3, player.gender)` để kích hoạt được cả khi `player.pet == null` và chỉ trừ item `1774` khi thành công.
- Không sửa DB/schema hay NPC Nhà; quay lui bằng `git revert`.

## Các bước triển khai

1. Thêm `ConstNpc.MENU_ADMIN_TARGET_PET = 535` trong [ConstNpc.java](../../src/consts/ConstNpc.java).
2. Thêm `grantPetToTargetForAdmin` và `grantMabuEggToTargetForAdmin` trong [PetService.java](../../src/services/PetService.java).
3. Thêm `"Cấp đệ tử"` ở [Input.java](../../src/services/func/Input.java), trỏ [SubMenuService.java](../../src/services/SubMenuService.java) (`BUFF_PET`) và `MENU_FIND_PLAYER` (`case 5`) qua helper chung ở [NpcFactory.java](../../src/npc/NpcFactory.java).
4. Sửa [MabuEgg.java](../../src/npc/MabuEgg.java), [QuaTrung.java](../../src/npc/list/QuaTrung.java) và [UseItem.java](../../src/services/func/UseItem.java) cho phép user nở/dùng trứng kể cả khi `player.pet == null`.
5. Thêm `testAdminTargetPetAndEggHatching()` vào [TestSuite.java](../../test/TestSuite.java), chạy `test\run-tests.ps1`, kiểm tra đóng gói `build.bat`, rà diff và cập nhật plan + [CHANGELOG.md](../../CHANGELOG.md).

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| Quyền admin cho mục tiêu | User thường mở `SubMenuService.BUFF_PET`, xác nhận `MENU_ADMIN_TARGET_PET` hoặc `MENU_FIND_PLAYER` | Bị từ chối, không đổi `target.pet`, không thêm trứng vào túi `target` | `testAdminTargetPetAndEggHatching`: `isAdmin=false` bị từ chối ở `SubMenuService.BUFF_PET` và `MENU_ADMIN_TARGET_PET`, `target.pet == null` | Đạt unit |
| Cấp 5 loại đệ & Trứng Mabư cho user | Admin tìm/chọn user `target` qua `MENU_FIND_PLAYER` (`case 5`) và `SubMenuService.BUFF_PET`; chọn `0..4`, `5` (túi còn chỗ & túi đầy), `6` (Đóng) | `target` nhận đúng loại đệ `0..4`, `target` nhận `1` trứng `568` khi túi còn chỗ, từ chối an toàn khi túi đầy, nút `Đóng` giữ nguyên trạng thái | `testAdminTargetPetAndEggHatching`: tìm qua `Input.FIND_PLAYER`, xác nhận 6/7 nút menu, cấp Beerus (`typePet=2`), từ chối khi 0 ô trống, cấp 1 trứng `568` khi có chỗ, nút `Đóng` giữ nguyên | Đạt unit |
| Nở Quả Trứng (`MabuEgg`) khi `pet == null` và `pet != null` | Cho user `pet == null` dùng item `568` -> gọi `mabuEgg.openEgg(gender, 0L)`; sau đó thử lại khi đã có `pet` khác | `mabuEgg == null`, `item 568` bị trừ `1`, `player.pet` thành Mabư (`typePet = 1`) đúng giới tính, đệ cũ bị `dispose` | `testAdminTargetPetAndEggHatching`: `UseItem.doItem` với `568` tạo `MabuEgg`, `openEgg(ConstPlayer.NAMEC, 0L)` nở thành Mabư (`typePet=1`, Namếc) khi `pet == null`; `QuaTrung.openBaseMenu` không lỗi khi `mabuEgg == null` | Đạt unit |
| Dùng Đệ Black Goku (`1774`) khi `pet == null` và `pet != null` | Cho user `pet == null` dùng item `1774` qua `UseItem.doUseItem`; thử lại khi có đệ khác | `player.pet` thành Black Goku (`typePet = 3`), trừ đúng `1` item `1774`, đệ cũ được dọn sạch | `testAdminTargetPetAndEggHatching`: `UseItem.doItem` với `1774` tạo `typePet=3` khi `pet == null` và thay thế + `dispose` đệ cũ khi đã có đệ | Đạt unit |
| Kiểm thử trên client thật | Build JAR, chạy `run.bat`, dùng `menu -> Tìm kiếm người chơi -> Cấp đệ tử` và thử ấp/nở `568` / dùng `1774` trên acc user chưa có đệ | Menu hiển thị đủ, user nhận được đệ/trứng và trứng nở ra đệ Mabư bình thường | Đã build `dist\NgocRongOnline.jar` (`1497487` byte), người dùng chạy server mới và xác nhận test client đạt (`tôi test client oke hết rồi`) | Đạt (client) |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Đọc `Input`, `SubMenuService`, `NpcFactory`, `PetService`, `MabuEgg`, `QuaTrung`, `UseItem`, `OngGohan`, `InventoryService`; chốt phạm vi cùng người dùng (`A1`: chỉ qua menu Admin cho mục tiêu; `A2`: sửa `Quả Trứng` `568` và `1774` nở được cả khi chưa có đệ); lập kế hoạch `ADM-02`; thêm `MENU_ADMIN_TARGET_PET = 535`, `grantPetToTargetForAdmin`/`grantMabuEggToTargetForAdmin`, nút `Cấp đệ tử` ở `MENU_FIND_PLAYER` và `SubMenuService.BUFF_PET`, sửa `MabuEgg`/`QuaTrung`/`UseItem`, thêm `testAdminTargetPetAndEggHatching`. | Windows, JDK `--release 17`: `test\run-tests.ps1` đạt **`PASS: 1245 assertions`** (`SKIP: symlink traversal check unavailable on this Windows account`; log SQL rollback giả lập dự kiến ở `P0-13`, `P2-04`). `build.bat` trong `build\adm-02-package-qa` tạo sạch `NgocRongOnline.jar` (`1.484.289` byte). | **Chờ client tích hợp**: người dùng cần tắt server cũ (`14445`), chạy `build.bat` rồi `run.bat` để test trực tiếp menu `Tìm kiếm người chơi -> Cấp đệ tử` và nở trứng/dùng `1774` trên client. |
| 16/12/2026 | Nghiệm thu sau kiểm thử client: người dùng xác nhận chạy client đạt toàn bộ; `test\run-tests.ps1` trên bản mới nhất đạt `1296 assertions`, `dist\NgocRongOnline.jar` (`1497487` byte), rà diff sạch. | `run-tests.ps1`: `PASS: 1296 assertions` (`SKIP` symlink Windows); `build.bat`: `1497487` byte; người dùng xác nhận test client OK. | **Done**. |

## Trước khi đánh dấu Done

- [x] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng (gồm kiểm thử trên client thật).
- [x] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [x] Đã cập nhật [changelog](../../CHANGELOG.md) và tài liệu liên quan.
