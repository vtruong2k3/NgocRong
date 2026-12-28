# P2-08 · Sửa chỉ số đệ tử (KI hợp thể, sức đánh, chỉ số gốc)

Ngày lập 28/12/2026 · Trạng thái **Chờ kiểm thử client** cho ba lỗi trong plan; các mục còn lại của `P2-08` chưa làm

## Mục tiêu và hiện trạng

Sửa ba lỗi công thức đệ tử. Các mục còn lại của `P2-08` (bùa Trí Tuệ 4 cộng trùng, Makankosappo, làm tròn tốc độ) **không nằm trong đợt này** nên mã vẫn mở.

Đã đọc: `player/NPoint.java` (`calPoint`, `setHpMax`, `setMpMax`, `setDame`, `resetPoint`), `services/PetService.java` (`createNewPet`, `createOrReplacePet`, ba hàm `getData*`), `combine/NangCapDeTuVoCucHacThan.java`, `test/TestSuite.java` (`testVipPetUpgradeAndCombatProfile`).

### Lỗi A · KI đệ tăng dần sau mỗi lần tính lại

`setMpMax` (dòng 899–919) cộng theo `this.mpMax` là kết quả của **lần tính trước**, không phải biến `mpMax` đang tính. `resetPoint` không xóa `this.mpMax`. Khối đệ Mabư còn bị lồng trong `if (worldcup == 2)`.

Với đệ Rose/VIP hợp thể Porata, KI gốc `B`: lần 1 `1,6B`, lần 2 `1,96B`, lần 3 `2,18B`, tiến dần tới `2,5B`. Đúng ra luôn là `1,6B`. Mỗi lần sư phụ mặc hay tháo đồ, `calPoint` tính lại đệ. Test hiện có đạt vì chỉ gọi một lần. `setHpMax` làm đúng và dùng làm mẫu.

### Lỗi B · Đệ Black Goku cộng sức đánh hai lần

`setDame` (dòng 1003–1019) có hai khối cùng điều kiện `typePet == 3`: +20% rồi +40%, thành +68%. HP và KI chỉ cộng +40%. Rose/VIP là +60%.

### Lỗi C · Chỉ số gốc đệ mới bị chọn sai

`PetService.java:430`: `isMabu ? isBlackGokuRose ? getDataPetMabu() : getDataBlack() : getDataPetNormal()`. Hai cờ không bao giờ cùng bật, nên `getDataPetMabu` không được gọi.

| Đệ | Đang nhận | Sức đánh gốc | Đề xuất | Sức đánh gốc đề xuất |
|---|---|---|---|---|
| Thường | Normal | 20–45 | Normal | 20–45 |
| Mabư | Black | 70–140 | Mabu | 50–120 |
| Beerus, Black Goku, Rose, VIP cấp mới | Normal | 20–45 | Black | 70–140 |

Đệ VIP nâng từ Rose giữ chỉ số gốc của Rose đó.

## Quyết định đã chốt (28/12/2026)

- **Sức đánh hợp thể của Black Goku:** +40%, khớp HP và KI (giảm từ +68%).
- **Chỉ số gốc đệ mới:** theo cột đề xuất ở bảng trên. Đây là đổi cân bằng game: đệ Mabư mới yếu hơn, Beerus/Black/Rose mới mạnh hơn. Đệ đã có giữ nguyên.

## Phương án

Sửa đúng ba chỗ. Chỉ số gốc đã lưu trong DB (`hpg`, `mpg`, `dameg`) **không đổi**, không tạo lại đệ cũ. KI tối đa và sức đánh được tính lại lúc chạy, nên người đang có KI hợp thể bị thổi phồng sẽ thấy KI **giảm** về đúng mức. Cần thông báo cho người chơi.

Quay lui bằng cách hoàn tác commit. Đệ mới tạo trong thời gian chạy bản sửa giữ chỉ số đã nhận.

## Các bước triển khai

1. Thêm `testDiscipleStatFormulas` vào `TestSuite` theo bảng nghiệm thu, chạy để thấy lỗi.
2. Thay khối dòng 898–920 của `setMpMax`:

```java
// Xử lý set worldcup
if (this.player.setClothes.worldcup == 2) {
    mpMax += (mpMax * 10 / 100L);
}

// Thưởng KI cho đệ khi sư phụ hợp thể Porata
if (this.player.isPet) {
    Pet pet = (Pet) this.player;
    if (pet.master.fusion.typeFusion == ConstPlayer.HOP_THE_PORATA
            || pet.master.fusion.typeFusion == ConstPlayer.HOP_THE_PORATA2) {
        int percent = switch (pet.typePet) {
            case 1 -> 5;
            case 2 -> 30;
            case 3 -> 40;
            case 4, Pet.TYPE_VIP -> 60;
            default -> 0;
        };
        mpMax += (mpMax * percent / 100L);
    }
}
```

3. Xóa khối `// Xử lý pet pic` (dòng 1003–1006) trong `setDame`.
4. Thay dòng 430 của `PetService`:

```java
int[] data = isMabu ? getDataPetMabu()
        : (isBeerus || isBlack || isBlackGokuRose) ? getDataBlack()
        : getDataPetNormal();
```

5. Chạy `test/run-tests.ps1` và `build.bat`. Ghi thay đổi cân bằng vào changelog.

## Tiêu chí nghiệm thu và kiểm thử

Tạo đệ bằng `PetService.gI().createOrReplacePet`, đặt `mpg = 5.000`, `dameg = 1.000`, hợp thể Porata.

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| KI ổn định | Đệ type 4, `calPoint` 5 lần | Cả 5 lần cùng một giá trị (lỗi cũ: 8.000 rồi 9.800) | `testDiscipleStatFormulas`: ổn định qua 5 lần | Đạt (unit) |
| KI từng loại | Type 0, 1, 2, 3 hợp thể | Nền +0%, +5%, +30%, +40% | Đạt cả bốn loại, ổn định khi tính lại | Đạt (unit) |
| Đệ VIP | Type 5 hợp thể, gọi 3 lần | Nền +60%, không đổi | Đạt | Đạt (unit) |
| Tách hợp thể | Đặt `NON_FUSION`, `calPoint` | Về đúng mức nền | Đạt | Đạt (unit) |
| Sức đánh Black | Type 3 hợp thể | Nền +40% (lỗi cũ +68%) | Đạt: 1.000 → 1.400 | Đạt (unit) |
| Chỉ số gốc | Tạo 200 đệ mỗi loại 1 và 3 | Mabư 50–120, Black 70–140 | Đạt cả hai khoảng | Đạt (unit) |
| Đệ cũ | Đệ đã lưu `dameg = 30`, `calPoint` | Giữ `30` | Đạt | Đạt (unit) |
| Client | Hợp thể, thay đồ 5 lần | KI hiển thị không tăng dần | — | Chưa chạy |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 28/12/2026 | Đọc mã và lập plan | Chưa sửa mã | Đã chốt +40% và bảng chỉ số gốc |
| 28/12/2026 | Sửa `NPoint.setMpMax` (dùng `mpMax` đang dựng, đưa khối Mabư ra ngoài `worldcup`), bỏ khối cộng trùng trong `setDame`, sửa chọn chỉ số gốc ở `PetService.createNewPet` | `testDiscipleStatFormulas` đạt; suite `PASS: 4923 assertions`; `build.bat` trong bản sao tạm đạt. Test cũ `testVipPetUpgradeAndCombatProfile` vẫn đạt | Chờ thử trên client; các mục còn lại của `P2-08` chưa làm |

## Trước khi đánh dấu Done

- [ ] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng.
- [ ] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua.
- [ ] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md) nếu có.
