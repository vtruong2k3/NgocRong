# P2-17, P2-18 · Mục tiêu của boss lớn và giá mở giới hạn ở Quốc Vương

Ngày lập 28/12/2026 · Trạng thái **Chờ kiểm thử client** (đã sửa mã, đạt unit test)

## Mục tiêu và hiện trạng

Đã đọc: `mob/Mob.java` (`attack`, `getPlayerCanAttack`, `getFirstPlayerCanAttack`, `isBigBoss`), `mob/bigboss/RobotBaoVe.java`, `mob/bigboss/VuaBachTuoc.java`, `npc/list/QuocVuong.java`, `services/OpenPowerService.java`, `shop/ShopCostPayment.java`.

### P2-17

`Mob.java:300` có dạng `(A && B && ... ) || isBigBoss()`. Với boss lớn, mọi điều kiện loại trừ bị bỏ qua: người đã chết, boss, đệ kiểng, người đang vô hình và người được vệ tinh phòng thủ đều có thể bị chọn. Chỉ **Robot Bảo Vệ** và **Vua Bạch Tuộc** dùng hàm này; các boss lớn khác tự chọn mục tiêu.

### P2-18

`QuocVuong.java:44` ghi nút `"500 triệu vàng"` cho bản thân nhưng dòng 76–78 trừ **ngọc**. Nhánh đệ tử ghi và trừ ngọc. Giá là `COST_SPEED_OPEN_LIMIT_POWER = 500.000.000`. Mức này rất khó đạt bằng ngọc, nên nhiều khả năng ý định ban đầu là vàng (suy luận; người dùng đã chốt thu vàng). Ngoài ra nhánh xác nhận của đệ không kiểm tra `player.pet == null`.

## Quyết định đã chốt (28/12/2026)

- **Đơn vị tiền mở giới hạn nhanh:** 500 triệu **vàng** cho cả bản thân và đệ.

## Phương án

P2-17 chỉ sửa điều kiện chọn mục tiêu. Tầm đánh của boss lớn (không giới hạn, chọn người hợp lệ cuối danh sách) giữ nguyên.

P2-18 gom kiểm tra, trừ tiền và mở giới hạn vào một hàm để test được, dùng `ShopCostPayment.charge`.

Không đổi dữ liệu hay giao thức. Quay lui bằng cách hoàn tác commit.

## Các bước triển khai

1. Thêm `testBigBossTargetFilter` và `testSpeedOpenPowerPayment` vào `TestSuite`, chạy để thấy lỗi.
2. Thay vòng lặp trong `getPlayerCanAttack`:

```java
boolean bigBoss = isBigBoss();
boolean aggressive = bigBoss || this.tempId > 18 || (this.tempId > 9 && this.type == 4);
int distance = 100;
try {
    List<Player> players = this.zone.getNotBosses();
    for (Player pl : players) {
        if (!aggressive || pl.isDie() || pl.isBoss || pl.isNewPet
                || (pl.satellite != null && pl.satellite.isDefend)
                || (pl.effectSkin != null && pl.effectSkin.isVoHinh)) {
            continue;
        }
        int dis = Util.getDistance(pl, this);
        if (dis <= distance || bigBoss) {
            plAttack = pl;
            distance = dis;
        }
    }
    this.timeAttack = 2000;
} catch (Exception e) {
}
```

3. Thêm vào `OpenPowerService`:

```java
public enum SpeedOpenResult { SUCCESS, UNAVAILABLE, NOT_ENOUGH_GOLD }

public SpeedOpenResult buySpeedOpen(Player payer, Player target) {
    if (payer == null || target == null || target.nPoint.limitPower >= NPoint.MAX_LIMIT) {
        return SpeedOpenResult.UNAVAILABLE;
    }
    if (ShopCostPayment.charge(payer.inventory, ShopCostPayment.COST_GOLD,
            COST_SPEED_OPEN_LIMIT_POWER) != ShopCostPayment.Result.SUCCESS) {
        return SpeedOpenResult.NOT_ENOUGH_GOLD;
    }
    openPowerSpeed(target);
    return SpeedOpenResult.SUCCESS;
}
```

4. Trong `QuocVuong`, cả hai nhánh gọi một hàm chung và đổi nhãn nút đệ thành `vàng`:

```java
private void speedOpen(Player player, Player target) {
    switch (OpenPowerService.gI().buySpeedOpen(player, target)) {
        case SUCCESS -> Service.gI().sendMoney(player);
        case NOT_ENOUGH_GOLD -> Service.gI().sendThongBao(player, "Bạn không đủ vàng để mở, còn thiếu "
                + Util.numberToMoney(OpenPowerService.COST_SPEED_OPEN_LIMIT_POWER - player.inventory.gold)
                + " vàng");
        case UNAVAILABLE -> Service.gI().sendThongBao(player, "Không thể thực hiện");
    }
}
```

Gọi `speedOpen(player, player)` cho bản thân và `speedOpen(player, player.pet)` cho đệ.

5. Chạy `test/run-tests.ps1` và `build.bat`, cập nhật changelog và kế hoạch P0–P2.

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| Bỏ người chết | Robot Bảo Vệ; A sống, B chết đứng sau A trong danh sách | Chọn A | `testBigBossTargetFilter`: chọn đúng người sống | Đạt (unit) |
| Bỏ vô hình, vệ tinh, đệ kiểng | Mỗi loại đứng sau A | Chọn A | Đạt cùng ca trên | Đạt (unit) |
| Không còn mục tiêu | Chỉ còn người chết | `null`, boss không đánh, không lỗi | Đạt: trả `null` | Đạt (unit) |
| Quái thường | `tempId` 1, danh sách chỉ có mục tiêu không hợp lệ | Không chọn mục tiêu không hợp lệ | Đạt | Đạt (unit) |
| Đủ vàng | `gold = 500.000.000`, `gem = 0` | Vàng `0`, ngọc `0`, giới hạn +1 | `testSpeedOpenPowerPayment`: đạt | Đạt (unit) |
| Thiếu 1 vàng | `gold = 499.999.999` | Không đổi gì | Đạt: `NOT_ENOUGH_GOLD`, giới hạn nguyên | Đạt (unit) |
| Đã tối đa | `limitPower = MAX_LIMIT` | Không trừ tiền | Đạt: `UNAVAILABLE`, vàng nguyên | Đạt (unit) |
| Đệ nhận bậc | Chủ có đủ vàng, đệ `limitPower = 1` | Đệ +1, trừ vàng của chủ | Đạt | Đạt (unit) |
| Không có đệ | `pet = null` | Thông báo, không lỗi, không trừ tiền | Đạt | Đạt (unit) |
| Client | Mở menu Quốc Vương, đánh Robot Bảo Vệ khi có người chết | Chữ đúng đơn vị; boss không đánh xác | — | Chưa chạy |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 28/12/2026 | Đọc mã và lập plan | Chưa sửa mã | Đã chốt thu vàng |
| 28/12/2026 | Sửa điều kiện chọn mục tiêu trong `Mob.getPlayerCanAttack`; thêm `OpenPowerService.buySpeedOpen` và gom nhánh Quốc Vương vào `speedOpen` | `testBigBossTargetFilter` và `testSpeedOpenPowerPayment` đạt; suite `PASS: 4923 assertions`; `build.bat` trong bản sao tạm đạt, JAR 1.580.664 byte | Chờ thử trên client |

## Trước khi đánh dấu Done

- [ ] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng.
- [ ] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [ ] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md) nếu có.
