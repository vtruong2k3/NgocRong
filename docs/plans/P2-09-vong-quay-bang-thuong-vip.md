# P2-09 · Vòng quay đúng bảng thưởng (`LuckyRound` & `RewardService`)

Ngày lập 16/12/2026 · Trạng thái **Done**

## Mục tiêu và hiện trạng

- Thực hiện mục `P2-09` trong [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md): đưa cờ `vip` của [RewardService.getListItemLuckyRound](../../src/services/RewardService.java#L38) vào nhánh chọn bảng thưởng để quay bằng vàng (`vip = false`) dùng bảng thường, còn quay bằng ngọc hoặc vé (`vip = true`) dùng bảng VIP.
- Đã đọc [LuckyRound.java](../../src/services/func/LuckyRound.java), [RewardService.java](../../src/services/RewardService.java#L38-L185), [Util.java](../../src/utils/Util.java) và [TestSuite.java](../../test/TestSuite.java) (`testLuckyRound`).
- Hiện trạng trong [RewardService.getListItemLuckyRound](../../src/services/RewardService.java#L38-L175):
  - `LuckyRound.planSpin` đã xác định đúng `USING_GOLD -> vip = false`, `USING_GEM / USING_TICKET -> vip = true` và truyền `initialPlan.vip()` xuống `RewardService.getListItemLuckyRound(player, num, vip)`.
  - Tuy nhiên `RewardService.getListItemLuckyRound` lại bỏ qua tham số `vip`, thay vào đó gọi `if (Util.isTrue(1, 2))` để chọn ngẫu nhiên 50/50 giữa bảng VIP và bảng thường bất kể quay vàng, ngọc hay vé!
  - Ngoài ra ở nhánh VIP, `if (it.quantity == 0) { it = itemRand(it, success); }` không bao giờ chạy vì `it` mặc định đã được gán `quantity = 5_000..50_000`; đồng thời không thể truyền `Random` cố định để kiểm chứng phân bố bảng.

## Phương án

- Giữ nguyên mọi tỉ lệ xác suất hiện hành bên trong từng bảng (`5%`/`1%` ở bảng VIP; `50%`/`1%`/`3.3%` ở bảng thường và `itemRand` vàng mặc định), chỉ sửa nhánh rẽ chọn bảng theo đúng tham số `vip`:
  - `if (vip)` (ngọc / vé): chỉ xét bảng thưởng VIP (`1208, 1209, 1210, 884, 860, 955, 956`); nếu không trúng món VIP nào thì giữ cơ chế trả quà mặc định vàng `189` (`itemRand` dùng `success` hoặc vàng cơ sở `5_000..50_000` -> giữ `itemRand(it, success)` nhất quán với không trúng thưởng).
  - `else` (`!vip`, vàng): chỉ xét bảng thưởng thường (`467..1001`, `18..20`, `220..224`, `828..842`) rồi đi qua `itemRand(it, success)`, tuyệt đối không lọt sang bảng VIP.
- Tách hàm helper `createVipFashionReward(...)` tránh lặp code option ở 5 nhánh trang bị VIP (`1208, 1209, 1210, 884, 860`) và bổ sung overload `getListItemLuckyRound(Player player, int num, boolean vip, Random rng)` nhận nguồn `Random` xác định để kiểm thử phân bố + option + HSD (`93`, `30`, `154`) + fallback `189`.
- Không thay đổi schema DB hoặc giao thức client; quay lui bằng `git revert`.

## Các bước triển khai

1. Cập nhật [RewardService.java](../../src/services/RewardService.java) dùng `if (vip)` và thêm overload `Random`, tách helper tránh lặp tạo option VIP.
2. Thêm ca test `testLuckyRoundRewardTableSelection()` vào [TestSuite.java](../../test/TestSuite.java) kiểm tra cùng `Random` seed: `vip = false` (vàng) chỉ ra vật phẩm bảng thường/vàng `189` (0 vật phẩm VIP), `vip = true` (ngọc/vé) chỉ ra vật phẩm bảng VIP/vàng `189` (0 vật phẩm bảng thường), kiểm tra đủ option `154`/`93`/`30`/HSD và số lượng món khớp `num`.
3. Chạy `test\run-tests.ps1`, `build.bat`, cập nhật tài liệu + `CHANGELOG.md`.

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| Vàng (`vip=false`) vs Ngọc/Vé (`vip=true`) | Dùng `LuckyRound.planSpin` kiểm tra `vip` 3 loại phí rồi chạy `getListItemLuckyRound(..., new Random(seed))` 500 lượt cho `vip=false` và `vip=true` | Cùng seed: `vip=false` không bao giờ ra `1208,1209,1210,884,860,955,956`; `vip=true` không bao giờ ra đồ bảng thường `467..471,741..1001,220..224,828..842` | `testLuckyRoundRewardTableSelection` (`run-tests.ps1`, 2.879 assertion; `SKIP: symlink traversal check`) + test thực tế NPC Thượng Đế map 45 trên client (người dùng xác nhận OK; ghi chú riêng nút `Vòng quay đặc biệt` tại `ThuongDe.java:145` vẫn truyền `USING_GOLD`) | Đạt |
| Đủ số lượng, option & fallback mặc định | Kiểm tra trả về đủ `num` món cho `num=0, 1, 7`; kiểm tra option `154`/`93` trên đồ VIP, option `30`/`93` trên đồ thường và fallback `189` | Số món luôn bằng `Math.max(0, num)`; option và mặc định đúng thiết kế hiện hành | `testLuckyRoundRewardTableSelection` kiểm `num=0`, `num=500` (cả thường & VIP), option `30`/`93` (nhóm thời trang) & `154` (giáp VIP) & vàng `189`; `build.bat` OK (`1.520.395` byte) | Đạt unit test |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Đọc `LuckyRound`, `RewardService`, `Util`; lập kế hoạch `P2-09`. | Chưa sửa mã. | **Đang triển khai** bước 1–3. |
| 16/12/2026 | Tách nhánh `if (vip)` / `else` nghiêm ngặt trong `RewardService.getListItemLuckyRound`, gom helper `createVipRewardItem` và thêm overload truyền `Random` phục vụ kiểm thử; bổ sung `testLuckyRoundRewardTableSelection` trong `TestSuite`. | `run-tests.ps1` đạt **2.879 assertion** (`SKIP: symlink traversal check unavailable on this Windows account`); `build.bat` thành công ra `dist\NgocRongOnline.jar` (`1.520.395` byte). | **Chờ kiểm thử trên server/client thật** (quay Vàng vs Ngọc/Vé). |
| 16/12/2026 | Người dùng đã chạy server, quay thưởng ở NPC Thượng Đế và xác nhận đạt (`test oke ròi`); chốt trạng thái Done cho `P2-09` (giữ ghi chú nút `Vòng quay đặc biệt` ở `ThuongDe.java:145` hiện vẫn truyền `USING_GOLD`). | Không đổi mã Java sau `35271e6a`; cập nhật [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md) và [CHANGELOG.md](../../CHANGELOG.md). | **Done**. |

## Trước khi đánh dấu Done

- [x] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng (đạt `2.879` assertion cho cả Gold/Gem/Ticket + test thực tế NPC Thượng Đế trên client; giữ ghi chú `ThuongDe.java:145` vẫn truyền `USING_GOLD` cho nút `Vòng quay đặc biệt`).
- [x] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [x] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md).
