# P2-04 · Chế tạo Thiên Sứ chỉ xảy ra khi xác nhận

Ngày lập 16/12/2026 · Trạng thái **Chờ DB/client tích hợp**

## Mục tiêu và hiện trạng

- Thực hiện mục `P2-04` trong [kế hoạch P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md): tách hoàn toàn bước xem trước khỏi bước xác nhận chế tạo trang bị Thiên Sứ; thống nhất một định nghĩa công thức cho cả hiển thị, xác thực và trừ nguyên liệu/vàng; giữ nguyên option yêu cầu sức mạnh (`id = 21`) khi tăng chỉ số chiến đấu; áp dụng kiểm tra tồn kho và ghi transaction theo chuẩn P0-05, P0-06.
- Đã đọc [AGENTS.md](../../AGENTS.md), [CHANGELOG.md](../../CHANGELOG.md), [docs/README.md](../README.md), [Whis.java](../../src/npc/list/Whis.java), [CombineService.java](../../src/combine/CombineService.java), [CheTaoTrangBiThienSu.java](../../src/combine/CheTaoTrangBiThienSu.java), [Item.java](../../src/item/Item.java), [ItemService.java](../../src/services/ItemService.java), [PlayerDAO.java](../../src/database/PlayerDAO.java) và dữ liệu `1066..1086`, shop `THIEN_SU`, `item_option_template` trong [nro.sql](../../nro.sql).
- Hiện trạng trong mã nguồn:
  - `CheTaoTrangBiThienSu.showInfoCombine(player)` (nhánh xem trước khi chọn nguyên liệu ở bảng ghép đồ) lại trực tiếp trừ `10.000.000` vàng, trừ `999` Mảnh Thiên Sứ, Công thức VIP, Đá nâng cấp, Đá may mắn, tung xúc xắc, cộng đồ và gọi `reOpenItemCombine` mà không hiển thị menu xác nhận nào.
  - Ngoài ra `showInfoCombine` nhân `tilemacdinh = 100` (+100% mọi option trừ `id 0` và `id 20`), dẫn đến bỏ sót option `0` (Tấn công của Găng Thiên Sứ) trong khi lại nhân đôi nhầm option `21` (Yêu cầu sức mạnh 30 tỷ) và option `30` (Không thể giao dịch).
  - `CheTaoTrangBiThienSu.CheTaoTS(player)` (nhánh xác nhận từ `Whis.confirmMenu`) dùng luật khác hoàn toàn: kiểm tra `size() == 4`, đòi trang bị Hủy Diệt (`isDHD()`), tìm mảnh `>= 5` nhưng trừ `99` mảnh, dùng `.findFirst().get()` không kiểm tra `isPresent()`, và trừ `500.000.000` vàng với tỉ lệ 100%.
  - `CombineService.showInfoCombine(player, index[])` không kiểm tra biên mảng/trùng chỉ số túi khi nạp `player.combineNew.itemsCombine`.
- **Quyết định công thức đã chốt cùng người dùng (16/12/2026):**
  - Công thức chuẩn: `1` Công thức / Công thức VIP (`1071..1073` hoặc `1084..1086`), `999` Mảnh Thiên Sứ (`1066..1070`), `1` Đá nâng cấp (`1074..1078`), `1` Đá may mắn (`1079..1083`), phí vàng `10.000.000` (trừ khi chế tạo kể cả lúc thất bại).
  - Mức cộng thêm chỉ số khi chế tạo thành công: **cộng ngẫu nhiên `0–15%`** lên nhóm chỉ số chiến đấu (`0` Tấn công, `14` Chí mạng, `22` HP, `23` KI, `47` Giáp), **không tăng** option `21` (Yêu cầu sức mạnh) hay `30` (Không thể giao dịch).

## Phương án

- Tách cấu trúc định nghĩa công thức thuần (`AngelCraftRecipe` + hàm kiểm tra/tính kế hoạch `planCraft(...)`) trong [CheTaoTrangBiThienSu.java](../../src/combine/CheTaoTrangBiThienSu.java) dùng chung cho cả `showInfoCombine` và `CheTaoTS`:
  - Nguyên liệu bắt buộc (đúng 4 ô phân biệt trong hành trang người chơi): `1` Công thức / Công thức VIP (`isCongThucVip()`), `1` ô Mảnh Thiên Sứ (`isManhTS()`) đủ `>= 999` mảnh, `1` Đá nâng cấp (`isDaNangCap1()`, `1074..1078`), `1` Đá may mắn (`isDaMayMan()`, `1079..1083`).
  - Phí vàng: `10_000_000L`; khi thất bại vẫn trừ `10_000_000L` và các nguyên liệu trên, chỉ phát hiệu ứng thất bại.
  - Tỉ lệ thành công: `90 + (daNC.template.id - 1073)`% (91–95%); tỉ lệ bonus dòng: `5 + 5 * (daMM.template.id - 1078)`% (10–30%).
  - Chỉ số trang bị thành phẩm: `0–15%` cộng vào các option thuộc tập `COMBAT_STAT_OPTION_IDS = {0, 14, 22, 23, 47}`; giữ nguyên option `21` (Yêu cầu sức mạnh) và `30` (Không thể giao dịch); áp dụng phần bonus option may mắn (`15` và 1–3 dòng từ `{50, 77, 103, 94, 5}`) sau khi đã cộng %.
- Sửa `showInfoCombine(player)` chỉ đọc và hiển thị menu Whis (`CombineService.CHE_TAO_TRANG_BI_THIEN_SU` nếu đủ điều kiện, hoặc `ConstNpc.IGNORE_MENU` / dialog thông báo nếu thiếu nguyên liệu/vàng/ô trống), tuyệt đối không thay đổi vàng, túi đồ hay `itemsCombine`.
- Sửa `CheTaoTS(player)` (và thêm overload `craft(Player, ConnectionSupplier, RandomSource)` phục vụ test):
  - Khóa `synchronized (player.inventory)`, đọc lại trạng thái thật từ `player.inventory.itemsBag` (chặn thiếu một mảnh, trùng ô túi, mất vật phẩm sau khi mở menu, chưa tải dữ liệu `isLoadedAllDataPlayer()`, túi đầy, thiếu vàng, hoặc xác nhận lặp).
  - Chuẩn bị snapshot `goldAfter` và `bagAfter` (dùng `InventoryService.subQuantityItem` và `addItemList` trên bản sao túi), ghi nguyên tử `data_inventory` + `items_bag` qua `JdbcTransaction` + `PlayerDAO.updateTradeInventory(...)`, chỉ áp dụng `goldAfter`/`bagAfter` và xóa `itemsCombine` vào RAM sau khi DB commit thành công.
- Vá kiểm tra chỉ số `index` hợp lệ & phân biệt trong `CombineService.showInfoCombine`, sửa câu hướng dẫn `getTextInfoTabCombine(CHE_TAO_TRANG_BI_THIEN_SU)` bỏ lỗi diễn đạt đòi cả 2 công thức, và kiểm tra chặt `typeCombine` khi xác nhận ở `Whis.confirmMenu`.
- Không sửa schema hay dữ liệu DB nên không cần script quay lui dữ liệu; quay lui mã nguồn đơn giản bằng `git revert`.

## Các bước triển khai

1. Xây dựng định nghĩa công thức `AngelCraftRecipe`, `CraftPlan`, `RandomSource`, tách `showInfoCombine` chỉ hiển thị và `CheTaoTS` xác nhận nguyên tử trong [CheTaoTrangBiThienSu.java](../../src/combine/CheTaoTrangBiThienSu.java).
2. Bổ sung kiểm tra biên/trùng chỉ số túi và sửa mô tả tab ở [CombineService.java](../../src/combine/CombineService.java); siết ngữ cảnh ở [Whis.java](../../src/npc/list/Whis.java).
3. Viết bộ test tự động `testAngelEquipmentCrafting` trong [TestSuite.java](../../test/TestSuite.java) cho: mở/xem trước/đổi nguyên liệu/hủy nhiều lần không đổi túi & vàng; thiếu 1 mảnh (998 vs 999); trùng slot túi; túi đầy; thiếu vàng; thành công với `0%` và `+15%` kiểm tra option `0/14/22/23/47` và giữ nguyên option `21`; thất bại trừ đúng phí/nguyên liệu; rollback DB khi `PlayerDAO` lỗi; và xác nhận lặp bị từ chối.
4. Chạy `test\run-tests.ps1`, kiểm tra đóng gói `build.bat` trong bản sao tạm, kiểm tra `git diff --check`, rồi cập nhật nhật ký trong plan, [CHANGELOG.md](../../CHANGELOG.md) và [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md).

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| Xem trước không đổi tài sản | Gọi `showInfoCombine` lặp lại, đổi nguyên liệu, từ chối | Túi đồ và vàng giữ nguyên 100%; hiển thị đúng menu xác nhận hoặc báo thiếu | `testAngelEquipmentCrafting`: gọi xem trước 998 & 999 mảnh nhiều lần không trừ vàng/nguyên liệu; `CombineService` chặn index trùng/lệch | Đạt unit |
| Biên nguyên liệu & ô trống | Mảnh 998 vs 999; thiếu vàng; trùng index; túi đầy 0 ô trống; không đủ 4 món | Từ chối an toàn, không trừ vàng/nguyên liệu và không ném exception | `testAngelEquipmentCrafting`: 998 mảnh (`IGNORE_MENU`), thiếu vàng (`9.999.999`), túi đầy (0 ô trống), trùng index đều trả `REJECTED` | Đạt unit |
| Thành công giữ option `21` | Ép thành công với bonus `0%` và `15%` trên 5 loại (Áo/Quần/Găng/Giày/Nhẫn) | Trừ 10M vàng, 1 CT, 999 mảnh, 1 đá NC, 1 đá MM; nhận 1 món TS; chỉ số `0/14/22/23/47` tăng đúng %; option `21` giữ nguyên `30` | `testAngelEquipmentCrafting`: kiểm tra 5 món (`1048/1051/1054/1057/1060`) với `0%` & `15%`, dòng `21` giữ `30`, dòng `30` giữ `1`, ép thành công `1054` | Đạt unit |
| Thất bại & xác nhận lặp | Ép trượt theo tỉ lệ; gọi xác nhận lần 2 ngay sau lần 1 | Lần 1 trừ đủ phí/nguyên liệu theo công thức, xóa `itemsCombine`; lần 2 không trừ thêm | `testAngelEquipmentCrafting`: roll `95 >= 91` trả `FAILURE_CONSUMED`, trừ 10M vàng và 999/1000 mảnh; xác nhận lần 2 bị `REJECTED` | Đạt unit |
| Rollback DB | Giả lập `Connection` lỗi ở bước `PlayerDAO.updateTradeInventory` | Transaction rollback; vàng, túi và `itemsCombine` trong RAM giữ nguyên | `testAngelEquipmentCrafting`: JDBC giả lập lỗi trả `DB_ERROR`, `rollback == 1`, `commit == 0`, vàng/túi RAM giữ nguyên | Đạt mô phỏng |
| Kiểm thử client/server thật | Mở tab chế tạo tại Whis trên game client, kiểm tra DB sau đăng nhập lại | Hiển thị giao diện đúng, hiệu ứng/túi/tiền khớp DB | Cần server + DB + client thử | Chưa chạy |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Đọc mã `Whis`, `CombineService`, `CheTaoTrangBiThienSu`, `Item`, `ItemService`, `nro.sql`; chốt công thức chuẩn (`Công thức + 999 mảnh + Đá NC + Đá MM + 10M vàng`, cộng `0–15%` chỉ số chiến đấu) cùng người dùng; lập kế hoạch `P2-04`; tách `AngelCraftRecipe`/`CraftPlan`, tách xem trước chỉ hiển thị khỏi `craft(...)` nguyên tử (P0-05/P0-06), sửa chặn trùng/biên `itemsCombine`, thêm `testAngelEquipmentCrafting`. | Windows, JDK `--release 17`: `test\run-tests.ps1` đạt **`PASS: 1120 assertions`** (bỏ qua ca symlink Windows của `P0-04`; lỗi SQL in ra từ các ca giả lập rollback đã dự kiến). Lần chạy test đầu phát hiện assert nhầm vị trí slot túi sau `InventoryService.sendItemBags` (`sortItems` dồn ô trống), đã sửa sang kiểm tra theo template ID còn lại trong túi và chạy lại đạt. Đóng gói `build.bat` trong `build\p2-04-package-qa` thành công, `NgocRongOnline.jar` (1.476.798 byte). | **Chờ DB/client tích hợp** để kiểm tra UI Whis thật và nạp lại DB sau đăng nhập lại. |

## Trước khi đánh dấu Done

- [ ] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng (gồm kiểm thử client + DB thật).
- [ ] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [ ] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md).
