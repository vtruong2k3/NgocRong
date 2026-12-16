# QA-02 · Kiểm thử và rà lỗi 5 mục đợt 15/12/2026 (`P1-08`, `P2-02`, `P2-05`, `P2-06`, `P2-10`)

Ngày lập 16/12/2026 · Trạng thái **Done**

## Mục tiêu và hiện trạng

- Thực hiện bước 2 từ kế hoạch tổng hợp: bổ sung bộ test tự động cho 5 mục đã sửa mã từ đợt 15/12/2026 (`P1-08`, `P2-02`, `P2-05`, `P2-06`, `P2-10`), rà lỗi còn sót và chỉ đánh dấu đạt những mục đã được chứng minh bằng test.
- Đã đọc [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md), [CHANGELOG.md](../../CHANGELOG.md), [Boss.java](../../src/boss/Boss.java), [BossManager.java](../../src/boss/BossManager/BossManager.java), [MobEffectSkill.java](../../src/mob/MobEffectSkill.java), [RobotBaoVe.java](../../src/mob/bigboss/RobotBaoVe.java), [VuaBachTuoc.java](../../src/mob/bigboss/VuaBachTuoc.java), [BigBoss.java](../../src/mob/BigBoss.java), [Mob.java](../../src/mob/Mob.java), [SummonDragon.java](../../src/services/shenron/SummonDragon.java), [Inventory.java](../../src/player/Inventory.java), [WorldMartialArtsTournament.java](../../src/matches/The23rdMartialArtCongress/WorldMartialArtsTournament.java), [ConstTournament.java](../../src/consts/ConstTournament.java), [TreasureUnderSea.java](../../src/dungeon/TreasureUnderSea.java), [InventoryService.java](../../src/player/Service/InventoryService.java), [FriendAndEnemyService.java](../../src/player/Service/FriendAndEnemyService.java), [Service.java](../../src/services/Service.java) và [TestSuite.java](../../test/TestSuite.java).
- Kết quả rà mã trước khi viết test:
  - **Phát hiện lỗi thực tế tại `P2-02` ([SummonDragon.java](../../src/services/shenron/SummonDragon.java#L402-L428)):** điều ước vàng ở `SHENRON_2` (`+200 Tr`) và `SHENRON_3` (`+20 Tr`) đang so sánh `gold > 1_800_000_000` / `gold > 1_980_000_000` rồi gán thẳng `gold = Inventory.LIMIT_GOLD` (`200_000_000_000L` — 200 tỷ), khiến người chơi có trên 1,8 tỷ vàng khi ước 2–3 sao bị nhảy vọt lên 200 tỷ vàng. Ngoài ra thread `update` của `SummonDragon` chưa đặt `setDaemon(true)`.
  - **`P1-08`:** `Boss.updatePrepareBom()` cần điểm nối `stepPrepareBom(long nowMillis)` để kiểm thử mốc `< 2500 ms` và `>= 2500 ms` không bị trễ sleep `2.5s`; `MobEffectSkill.update()`, `RobotBaoVe.update()`, `VuaBachTuoc.update()` kiểm tra được trực tiếp với `Zone` + `Mob` + `MySession` giả lập.
  - **`P2-05`:** cần tách công thức `computeRemainingSeconds(long elapsedMillis)` và test hook `createForTest` / không sleep dài `5s` để thử đủ 5 hạng giải (`ConstTournament`), tính `180s` theo thời gian thực và chặn quyết toán lặp trong `finish()`.
  - **`P2-06`:** cần tách các hàm tính chỉ số tĩnh có kiểm tra biên (`isValidLevel`, `calculateBossDamage`, `calculateBossMaxHealth`, `calculateMobDamage`, `calculateMobMaxHealth`) dùng chung giữa `TreasureUnderSea.init()` và bộ test cho cấp `1, 10, 11, 110` và cấp lỗi `0, -1, 111`.
  - **`P2-10`:** `InventoryService.itemBodyToBox` và `FriendAndEnemyService.addEnemy` kiểm thử được trực tiếp qua `Player` và `MySession` giả lập.

## Phương án

- Chỉnh sửa nhỏ, tập trung vào khả năng kiểm thử và sửa đúng lỗi phát hiện được:
  1. **[SummonDragon.java](../../src/services/shenron/SummonDragon.java):** sửa nhánh vàng `SHENRON_2` thành `addGold(200_000_000L)` và `SHENRON_3` thành `addGold(20_000_000L)` (giữ nguyên mệnh giá hiện tại của 2 sao/3 sao, chặn lỗi nhảy trần 200 tỷ); đặt `setDaemon(true)` cho watcher thread; thêm `createForTest()` + `setupActiveWishForTest(...)` để test luồng trang `1 -> 2 -> 3 -> 1`, `+10 tỷ vàng`, nâng quần trang 3 (chủ và đệ), xác thực người gọi và hủy an toàn.
  2. **[Boss.java](../../src/boss/Boss.java):** tách `stepPrepareBom(long nowMillis)` (gọi từ `updatePrepareBom()`) để test không phải chờ 2,5 giây thực.
  3. **[WorldMartialArtsTournament.java](../../src/matches/The23rdMartialArtCongress/WorldMartialArtsTournament.java):** thêm `computeRemainingSeconds(long elapsedMillis)` và `createForTest(...)` bỏ qua sleep kết thúc trận trong test để kiểm tra 5 hạng giải, cộng thưởng đúng cấu hình, giới hạn tràn ví và chặn `finish()` hai lần.
  4. **[TreasureUnderSea.java](../../src/dungeon/TreasureUnderSea.java):** tách `isValidLevel`, `calculateBossDamage`, `calculateBossMaxHealth`, `calculateMobDamage`, `calculateMobMaxHealth` dùng chung trong `init()` và `TestSuite`.
  5. **[TestSuite.java](../../test/TestSuite.java):** thêm 5 hàm test riêng `testBossPrepareBomAndMobDeathOnce()`, `testShenronWishFlowAndRewards()`, `testTournamentRealTimeAndRewards()`, `testTreasureUnderSeaBossStats()`, `testItemBodyToBoxAndEnemyList()`.
- Không thay đổi DB schema hoặc giao thức client; quay lui bằng `git revert`.
- Lưu ý giới hạn vẫn giữ ở trạng thái mở với `P2-02` nếu cần chốt thêm quy tắc tiêu ngọc rồng khi hết giờ/mất kết nối.

## Các bước triển khai

1. Cập nhật test seam + fix lỗi vàng 2–3 sao trong [SummonDragon.java](../../src/services/shenron/SummonDragon.java), [Boss.java](../../src/boss/Boss.java), [WorldMartialArtsTournament.java](../../src/matches/The23rdMartialArtCongress/WorldMartialArtsTournament.java) và [TreasureUnderSea.java](../../src/dungeon/TreasureUnderSea.java).
2. Thêm 5 ca kiểm thử vào [TestSuite.java](../../test/TestSuite.java).
3. Chạy `test\run-tests.ps1`, `build.bat`, `git diff --check`, rồi cập nhật tài liệu, [CHANGELOG.md](../../CHANGELOG.md) và [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md).

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| `P1-08` tự nổ boss, mù & chết BigBoss | `Boss.stepPrepareBom` ở `1000ms` và `2500ms`; rời `zone` giữa lúc `prepareBom`; `MobEffectSkill.update()` khi chết; `RobotBaoVe`/`VuaBachTuoc` chết -> cập nhật 2 lần -> hồi sinh -> chết lại | Không ngủ bận, không nổ trước `2500ms`, nổ đúng 1 lần; gỡ mù `-124` đúng 1 lần khi chết; BigBoss gửi tin chết đúng 1 lần mỗi lượt chết | `run-tests.ps1` (`testBossPrepareBomAndMobDeathOnce`): toàn bộ các mốc `1000ms`/`2600ms`, hủy `LEAVE_MAP`, gỡ mù `-124` (1 gói) và thông báo BigBoss `102` (1 -> hồi sinh -> 2) đều đạt | Đạt |
| `P2-02` Rồng Thần & sửa nhảy 200 tỷ | `1 -> 2 -> 3 -> 1`, người khác `confirmWish`, `+10 tỷ` có kẹp trần 200 tỷ, `SHENRON_2`/`SHENRON_3` từ `1.9 tỷ` vàng, nâng quần trang 3 cho người chơi và đệ (kể cả lỗi thiếu pet/max cấp) | Vòng trang đúng; `1.9 tỷ + 200M = 2.1 tỷ` (không nhảy 200 tỷ); nâng quần tăng cấp option `72` và `+10%` chỉ số | `run-tests.ps1` (`testShenronWishFlowAndRewards`): vòng trang, chặn `intruder`, `+10 tỷ`, `1.9B -> 2.1B`, `1.99B -> 2.01B`, nâng quần chủ & đệ đạt | Đạt |
| `P2-05` ĐHVT 180s & 5 hạng giải | `computeRemainingSeconds` tại `0`, `90000`, `179001`, `180000`, `200000`; `finish()` cho cả 5 hạng giải `ConstTournament`, gọi `finish()` 2 lần và test chạm trần ví | Giây đếm từ `180` về `0` theo thời gian thực; thắng nhận đúng gem/gold theo hạng; gọi `finish()` lần 2 không cộng thêm | `run-tests.ps1` (`testTournamentRealTimeAndRewards`): đồng hồ `180/90/1/0`, đủ 5 hạng giải nhận thưởng đúng 1 lần dù gọi `finish()` 2 lần đều đạt | Đạt |
| `P2-06` Boss Bản Đồ Kho Báu | `isValidLevel` với `0, -1, 1, 110, 111`; `calculateBossMaxHealth`/`calculateBossDamage` tại cấp `1, 10, 11, 110`; công thức mob ở cấp `110` | `1`: `200M` HP/`200K` dame; `10`: `2B`/`2M`; `11`: `2B`/`2.2M`; `110`: `2B`/`22M`, không âm do tràn `int` | `run-tests.ps1` (`testTreasureUnderSeaBossStats`): từ chối `0/-1/111`, cấp `1/10/11/110` và công thức mob không tràn `int` đều đạt | Đạt |
| `P2-10` cất đồ mặc & kẻ thù | `itemBodyToBox` với `-1`, ô rỗng, rương đầy, ô đầu `0`, ô cuối; `addEnemy` thêm `A, B, A` và tự thêm chính mình | Biên/rương đầy giữ nguyên; cất đồ thành công giảm 1 đồ mặc, tăng 1 đồ rương, tổng đồ không đổi; danh sách kẻ thù giữ `[A, B]` đúng 2 ID | `run-tests.ps1` (`testItemBodyToBoxAndEnemyList`): biên/rương đầy, ô `0` và `7`, bảo toàn tổng đồ và danh sách `[A, B]` đạt | Đạt |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Đọc mã nguồn 5 mục `P1-08`, `P2-02`, `P2-05`, `P2-06`, `P2-10`; phát hiện thêm lỗi nhảy trần `LIMIT_GOLD` ở điều ước vàng 2–3 sao `SummonDragon` và lập plan `QA-02`. | Chưa sửa mã. | **Đang triển khai** bước 1–3. |
| 16/12/2026 | Sửa lỗi nhảy 200 tỷ ở điều ước vàng 2–3 sao `SummonDragon` + bật `setDaemon(true)` cho thread Rồng Thần; bổ sung điểm nối test cho `Boss`, `SummonDragon`, `WorldMartialArtsTournament`, `TreasureUnderSea`; viết đủ 5 ca kiểm thử trong `TestSuite.java`. Quá trình chạy test phát hiện `Player.setDie` kích hoạt `NgocRongNamecService` lúc chưa nạp map, `Mob(Mob)` reset HP đầy và `FriendAndEnemyService.addEnemy` đọc `itemsBody.get(5)` → đã chỉnh setup mock đúng với hành vi thật và kiểm tra lại toàn bộ. | `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1` → `PASS: 1374 assertions` (thoát mã `0`; `SKIP: symlink traversal check unavailable on this Windows account`); `build.bat` → `[OK] Build thanh cong: dist\NgocRongOnline.jar` (`1498349` byte). Giới hạn còn mở ở kế hoạch `P0–P2`: phần tích hợp server/client thật cho 5 mục và quy tắc tiêu ngọc rồng khi hết giờ/mất kết nối ở `P2-02` vẫn theo dõi tại `KE_HOACH_FIX_P0_P1_P2.md`. | **Done** (`QA-02`). |

## Trước khi đánh dấu Done

- [x] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng.
- [x] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [x] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md).
