# P2-07 · Tách xử lý Chibi không làm gián đoạn tác vụ khác

Ngày lập 16/12/2026 · Trạng thái **Chờ kiểm thử trên server/client thật**

## Mục tiêu và hiện trạng

- Thực hiện mục `P2-07` trong [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md) ngay sau khi đã hoàn thành đo đạc & tách vòng cập nhật đơn chủ sở hữu `P1-03`.
- Đã đọc [Player.java](../../src/player/Player.java#L462-L580), [EffectSkill.java](../../src/player/EffectSkill.java#L220-L242), [EffectSkillService.java](../../src/services/EffectSkillService.java#L438-L461), [NPoint.java](../../src/player/NPoint.java#L846-L865), [NPoint.java](../../src/player/NPoint.java#L1468-L1495), [InventoryService.java](../../src/player/Service/InventoryService.java#L753-L765) và [Service.java](../../src/services/Service.java#L137-L205).
- Hiện trạng phát hiện qua đọc mã:
  1. Trong `Player.update()` (`Player.java:465-495`), ngay trước khối xử lý Chibi có lệnh thoát sớm:
     `if (!this.isPl() || this.isDie() || this.effectSkill == null || this.effectSkill.isChibi) { return; }`
  2. Khi nhân vật đang bật Chibi (`isChibi == true`), đang chết (`isDie() == true`) hoặc không phải `isPl()`, lệnh `return;` kết thúc luôn toàn bộ `Player.update()`, khiến:
     - Nhánh hồi MP (`typeChibi == 1`) và hồi HP (`typeChibi == 3`) ở ngay các dòng dưới trở thành **mã chết không bao giờ chạy được**.
     - Mọi tác vụ phía sau trong `Player.update()` đều bị gián đoạn: thành tích `HOAT_DONG_CHAM_CHI`, cập nhật `subTask`, danh hiệu (`autoSendBadges`, `BadgesTaskService`), thông báo quà ngày, tháo `MabuHold` / `xHPKI` / `xDame` / `BlackBallWar`, trứng Mabư, `isPhuHoMapMabu`, chuyển map Con Đường Rắn Độc, thưởng `SuperRank`, `dropItem.update()`, `MajinBuuService`, `SuperDivineWaterService`, quay về Tương Lai.
  3. Khi hiệu lực Chibi loại `3` (`hpMax * 2`) hết hạn qua `EffectSkillService.removeChibi(Player)`, hàm tắt cờ `isChibi`/`typeChibi` nhưng **chưa gọi `nPoint.calPoint()` và cắt trần `hp <= hpMax`**, nên `hpMax` x2 vẫn còn giữ lại cho tới lần tính lại chỉ số khác.

## Phương án

- Tách riêng phương thức `public void updateChibi()` (kèm overload hỗ trợ kiểm thử với thời gian truyền vào `updateChibi(long nowMs, boolean allowRandomActivation, boolean sendNetworkUpdates)`) trong [Player.java](../../src/player/Player.java):
  - Không dùng `return` thoát khỏi `Player.update()` — chỉ kiểm tra điều kiện Chibi nội bộ trong `updateChibi()`:
    - Kích hoạt Chibi: chỉ xét khi `this.isPl() && !this.isDie() && this.effectSkill != null && !this.effectSkill.isChibi && this.zone != null && this.zone.map != null && !MapService.gI().isMapBlackBallWar(this.zone.map.mapId)` và đủ thời gian chờ `300_000 ms` (`Util.isTrue(1, 1000)` khi `allowRandomActivation == true`).
    - Hồi theo nhịp `1_000 ms` khi đang có Chibi: chỉ chạy khi `this.isPl() && !this.isDie() && this.effectSkill != null && this.effectSkill.isChibi && this.zone != null && nowMs - this.lastTimeUpdateChibi >= 1000`:
      - `typeChibi == 1`: hồi `nPoint.mpMax / 10` MP cộng an toàn qua `long`, không vượt trần `nPoint.mpMax`.
      - `typeChibi == 3`: hồi `nPoint.hpMax / 10` HP cộng an toàn qua `long`, không vượt trần `nPoint.hpMax`.
  - Mọi bước sau `updateChibi()` trong `Player.update()` (tích lũy `HOAT_DONG_CHAM_CHI`, nhiệm vụ, danh hiệu, kiểm tra khu Mabu/Sao Đen/Rắn Độc, `dropItem`, dịch vụ phụ bản...) giữ nguyên điều kiện riêng từng bước để luôn tiếp tục bình thường kể cả khi Chibi đang bật.
- Cập nhật [EffectSkillService.removeChibi](../../src/services/EffectSkillService.java#L454): lưu `wasType3`, tắt `isChibi = false; typeChibi = -1;`, nếu `wasType3 && player.nPoint != null` thì gọi `calPoint()`, cắt `hp <= hpMax` và gửi đồng bộ điểm/info nếu có kết nối; thêm null guard trong `NPoint` khi đọc `effectSkill.isChibi`.
- Không sửa DB schema hoặc giao thức client; quay lui bằng `git revert`.

## Các bước triển khai

1. Tách `updateChibi` trong [Player.java](../../src/player/Player.java) bỏ lệnh `return` cắt ngang `Player.update()`.
2. Cập nhật [EffectSkillService.java](../../src/services/EffectSkillService.java) (`removeChibi` tính lại `hpMax` + clamp `hp` khi hết loại `3`) và kiểm tra null-safe trong [NPoint.java](../../src/player/NPoint.java#L1475).
3. Thêm ca test `testChibiUpdateTypesAndIsolation()` vào [TestSuite.java](../../test/TestSuite.java) kiểm tra:
   - Cả ba hiệu ứng gameplay Chibi (`typeChibi == 1` hồi MP, `typeChibi == 2` cộng tiềm năng `calSubTNSM`, `typeChibi == 3` x2 `hpMax` & hồi HP) không vượt trần `mpMax`/`hpMax`.
   - Lúc bắt đầu, đang tác dụng (thành tích `HOAT_DONG_CHAM_CHI` và bước phía sau vẫn chạy), hết hạn (`removeChibi` đưa `hpMax` về bình thường và `hp <= hpMax`), khi nhân vật chết (`isDie()` không hồi HP/MP Chibi nhưng không chặn phần khác) và khi đổi khu (hợp lệ vs `BlackBallWar` không kích hoạt mới, `zone == null` không hồi).
4. Chạy `test\run-tests.ps1`, `build.bat`, cập nhật tài liệu + `CHANGELOG.md`.

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| Ba loại Chibi hồi đúng nhịp & không vượt trần | Bật lần lượt `typeChibi = 1` (hồi MP), `typeChibi = 2` (tiềm năng `NPoint`), `typeChibi = 3` (x2 HP & hồi HP) theo nhịp `1000 ms` | MP/HP tăng đúng `10%` mỗi nhịp >= `1s` và dừng đúng `mpMax`/`hpMax`; loại `2` cộng thêm `95%` tiềm năng | `testChibiUpdateTypesAndIsolation` (`run-tests.ps1`, 3.033 assertion; `SKIP: symlink traversal check`) | Đạt unit test |
| Không gián đoạn tác vụ phía sau khi Chibi bật | Chạy `Player.update()` khi `isChibi = true` trên khu thường | `HOAT_DONG_CHAM_CHI` vẫn tăng `1000 ms`, các bước sau vẫn chạy | `testChibiUpdateTypesAndIsolation`: sau 2 lần `update()` khi `isChibi=true`, `HOAT_DONG_CHAM_CHI` đạt `2_000L` | Đạt unit test |
| Chết, đổi khu & hết hạn Chibi | Thử `isDie()`, đổi sang map `BlackBallWar` / `zone == null`, và hết hạn `EffectSkill.update()` -> `removeChibi()` | Khi chết không hồi HP/MP; trong `BlackBallWar` không tự bật Chibi; khi hết hạn `typeChibi = -1`, `hpMax` về gốc và `hp <= hpMax` | `testChibiUpdateTypesAndIsolation` + `build.bat` OK (`dist\NgocRongOnline.jar` `1.530.357` byte) | Đạt unit test (chờ client thật) |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Đọc `Player`, `EffectSkill`, `EffectSkillService`, `NPoint`, `InventoryService`, `Service`; lập kế hoạch `P2-07`. | Chưa sửa mã. | **Đang triển khai** bước 1–4. |
| 16/12/2026 | Tách `Player.updateChibi` bỏ thoát sớm cắt ngang `Player.update()`, cập nhật `EffectSkillService.removeChibi` tính lại `hpMax` + cắt `hp <= hpMax`, thêm null guard ở `NPoint` và bổ sung `testChibiUpdateTypesAndIsolation`. | `run-tests.ps1` đạt **3.033 assertion** (`SKIP: symlink traversal check unavailable on this Windows account`); `build.bat` thành công ra `dist\NgocRongOnline.jar` (`1.530.357` byte). | **Chờ kiểm thử trên server/client thật** khi nhận/hết hạn Chibi. |

## Trước khi đánh dấu Done

- [ ] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng (đã đạt unit test `3.033` assertion; còn chờ test trực tiếp trên client thật).
- [x] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [x] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md).
