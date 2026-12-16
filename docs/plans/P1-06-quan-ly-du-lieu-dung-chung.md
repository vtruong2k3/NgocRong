# P1-06 · Quản lý dữ liệu dùng chung

Ngày lập 16/12/2026 · Trạng thái **Chờ kiểm thử trên server/client thật**

## Mục tiêu và hiện trạng

- Thực hiện mục `P1-06` trong [KE_HOACH_FIX_P0_P1_P2.md](../../KE_HOACH_FIX_P0_P1_P2.md): gia cố các bảng tra cứu, danh sách thực thể, phòng đấu/giao dịch, ngữ cảnh hội thoại và hàng đợi phát toàn máy chủ để truy cập đa luồng an toàn, không rò rỉ tham chiếu sau khi hủy/thoát game, không phình hàng đợi khi spam và không `ConcurrentModificationException`.
- Đã đọc mã liên quan của 4 nhóm:
  1. [ServerManager.java](../../src/server/ServerManager.java), [MySession.java](../../src/network/MySession.java), [Client.java](../../src/server/Client.java), [Input.java](../../src/services/func/Input.java).
  2. [Zone.java](../../src/map/Zone.java), [BossManager.java](../../src/boss/BossManager/BossManager.java).
  3. [PVPManager.java](../../src/managers/PVPManager.java), [PVP.java](../../src/matches/PVP.java), [TransactionService.java](../../src/services/func/TransactionService.java), [Trade.java](../../src/services/func/Trade.java), [DeathOrAliveArenaManager.java](../../src/matches/tournament/DeathOrAliveArenaManager.java), [The23rdMartialArtCongressManager.java](../../src/matches/tournament/The23rdMartialArtCongressManager.java), [WorldMartialArtsTournamentManager.java](../../src/matches/tournament/WorldMartialArtsTournamentManager.java), [WorldMartialArtsTournamentService.java](../../src/matches/The23rdMartialArtCongress/WorldMartialArtsTournamentService.java), [WorldMartialArtsTournament.java](../../src/matches/The23rdMartialArtCongress/WorldMartialArtsTournament.java), [NonInteractiveNPC.java](../../src/npc/NonInteractiveNPC.java).
  4. [NpcFactory.java](../../src/npc/NpcFactory.java), [MenuController.java](../../src/server/MenuController.java), [NpcService.java (map)](../../src/map/Service/NpcService.java), [NpcService.java (services)](../../src/services/NpcService.java), [Npc.java](../../src/npc/Npc.java), [MrPoPo.java](../../src/npc/list/MrPoPo.java), [QuyLaoKame.java](../../src/npc/list/QuyLaoKame.java), [ThanVuTru.java](../../src/npc/list/ThanVuTru.java), [ChangeMapService.java](../../src/map/Service/ChangeMapService.java), [SummonDragon.java](../../src/services/shenron/SummonDragon.java), [ChatGlobalService.java](../../src/services/ChatGlobalService.java).
- Hiện trạng lỗi đã xác nhận từ mã:
  1. **Nhóm `ServerManager.CLIENTS` & `Client`:** `CLIENTS` là `HashMap` không đồng bộ; `canConnectWithIp` đọc rồi `put` không nguyên tử; `recordDisconnect` trừ đếm bất kể phiên có thực sự vượt kiểm tra `sessionInit` hay chưa và giữ lại khóa với giá trị `0` thay vì xóa khỏi map. `Client` giữ 4 cấu trúc `players_id`, `players_userId`, `players_name`, `players` bằng `HashMap`/`ArrayList` không đồng bộ (`containsValue` O(N), không xóa tên cũ khi đổi tên, có nguy cơ lệch chỉ mục khi xóa nếu session/name đã thay đổi).
  2. **Nhóm `Zone` & `BossManager`:** `Zone` lộ trực tiếp các `ArrayList` dùng chung (`players`, `bosses`, `notBosses`, `humanoids`, `nonInteractiveNPCs`, `pets`) qua `@Getter`, vừa dễ `ConcurrentModificationException` khi duyệt ở `load_Me_To_Another`/`load_Another_To_Me`/`loadBoss`/`getRandomPlayerInMap`, vừa không chặn thêm trùng lặp. `BossManager.bosses` (được kế thừa bởi `15` manager con) là `ArrayList` sửa đồng thời khi `run()` và luồng truy vấn duyệt trực tiếp.
  3. **Nhóm `PVPManager`, `TransactionService.PLAYER_TRADE` & 3 giải đấu:** `PVPManager` dùng `ArrayList` không đồng bộ, `getPVP` lỗi `NullPointerException` nếu `p1 == null`, `addPVP` không kiểm tra cặp đấu trùng. `TransactionService.run()` duyệt `PLAYER_TRADE.entrySet()` làm mỗi `Trade` có 2 người chơi bị gọi `update()` **2 lần mỗi tick** và nuốt ngoại lệ. Cả 3 manager giải đấu (`DeathOrAliveArenaManager`, `The23rdMartialArtCongressManager`, `WorldMartialArtsTournamentManager`) dùng `ArrayList` không khóa; `WorldMartialArtsTournamentService.dangky_huy` kiểm tra `listReg.contains` trước khi trừ vàng/ngọc rồi mới `add` (nguy cơ đăng ký trùng/mất phí hai lần); `plCheck` giả định `mc.getPlayer() != null`.
  4. **Nhóm `NpcFactory.PLAYERID_OBJECT`, `SummonDragon.pl_dragonStar`, `ChatGlobalService`:** `PLAYERID_OBJECT` là `HashMap<Long, Object>` không giới hạn và chỉ xóa một vài nhánh menu nên rò rỉ tham chiếu `Player`/ngữ cảnh khi người chơi đóng menu, chuyển map hoặc mất kết nối (tương tự `Input.PLAYER_ID_OBJECT`). `SummonDragon.pl_dragonStar` lấy đối tượng `Player` làm key và không bao giờ `remove` sau khi Rồng Thần rời đi hay thoát game. `ChatGlobalService` dùng `ArrayList`/`LinkedList` không đồng bộ và 3 luồng thông báo (`ThongBaoRoiDo`, `ThongBaoDapDo`, `chatVip`) bỏ qua giới hạn `COUNT_WAIT = 100`.

## Phương án

- **Nhóm 1 (`ServerManager`, `MySession`, `Client`, `Input`):**
  - Thêm cờ nguyên tử `ipSlotRegistered` trong `MySession` (`markIpSlotRegistered`, `consumeIpSlotRegistered`). Dùng `ConcurrentHashMap` cho `ServerManager.CLIENTS` cùng helper nguyên tử `tryAcquireIpSlot` / `releaseIpSlot`: giới hạn theo `Manager.MAX_PER_IP`, trừ đúng 1 lần cho phiên đã đăng ký và xóa khóa khi số kết nối về `0`.
  - Bọc đồng bộ (`indexLock`) thống nhất mọi thao tác trên 4 chỉ mục của `Client` (`put`, `removeAndReport`, `refreshPlayerName`, `getPlayer*`, `getPlayersSnapshot`). `removeAndReport` xóa đầy đủ mọi chỉ mục (kể cả quét fallback theo `player.id`/`userId`), đồng thời dọn ngữ cảnh ở `NpcFactory`, `Input` và `SummonDragon`. Gọi `Client.gI().refreshPlayerName` khi đổi tên trong `Input`.
- **Nhóm 2 (`Zone`, `BossManager`):**
  - Đồng bộ hóa mọi danh sách thành viên trong `Zone` dưới `membershipLock`, chặn thêm trùng, giữ thao tác gửi mạng ngoài lock bằng cách trả snapshot copy ở `getPlayers()`, `getBosses()`, `getNotBosses()`, `getHumanoids()`, `getNonInteractiveNPCs()`.
  - Đồng bộ hóa `BossManager.bosses` bằng `bossLock` (chống trùng, `removeBoss`, `getBossesSnapshot()`, `getBossById`, `checkBosses`) và duyệt trên snapshot trong `run()`.
- **Nhóm 3 (`PVPManager`, `PVP`, `TransactionService`, `Trade`, 3 giải đấu):**
  - Đồng bộ hóa `PVPManager` với `tryAddPVP` nguyên tử (chặn tham gia 2 trận đồng thời), chống null ở `getPVP`, duyệt snapshot + log lỗi ở `update()`.
  - Trong `TransactionService.run()`, gom tập `Trade` duy nhất theo tham chiếu (`IdentityHashMap`) để mỗi giao dịch chỉ `update()` 1 lần/tick; cung cấp `tryStartTrade` kiểm tra & đăng ký cặp người chơi nguyên tử dưới cùng lock, bổ sung log lỗi thay vì nuốt.
  - Đồng bộ hóa danh sách ở `DeathOrAliveArenaManager`, `The23rdMartialArtCongressManager`, `WorldMartialArtsTournamentManager`; sửa `plCheck` chống null; thêm thao tác nguyên tử `tryRegisterPlayer`, `unregisterPlayer`, `addWaitPlayerIfAbsent`, `getChatTextSnapshot` dùng trong `WorldMartialArtsTournamentService`, `WorldMartialArtsTournament`, `NonInteractiveNPC`.
- **Nhóm 4 (`NpcFactory`, `MenuController`, `ChangeMapService`, `Input`, `SummonDragon`, `ChatGlobalService`):**
  - Bọc ngữ cảnh menu theo `playerId` kèm TTL (`120_000 ms`) + giữ tương thích map `NpcFactory.PLAYERID_OBJECT` (`ConcurrentHashMap`) và bổ sung `putMenuObject`/`peekMenuObject`/`consumeMenuObject`/`clearMenuObject`/`pruneExpiredMenuObjects`. Dọn ngữ cảnh khi chọn xong, khi `IGNORE_MENU`/hủy menu (`MenuController`), chuyển map (`ChangeMapService.exitMap`), đổi tên (`Input`) và thoát game (`Client`).
  - Đổi khóa `SummonDragon.pl_dragonStar` sang `Long` (`player.id`) với `ConcurrentHashMap<Long, Byte>` + dấu thời gian hết hạn; xóa ngay khi `shenronLeave`, hết giờ chờ hoặc `Client` ngắt kết nối.
  - Đồng bộ hóa `ChatGlobalService` trên `queueLock` và bắt buộc kiểm tra giới hạn `COUNT_WAIT` ở mọi đường `enqueueWaitingChat` (`chat`, `chatVip`, `ThongBaoRoiDo`, `ThongBaoDapDo`); duyệt bản sao an toàn trong `run()`.
- Không đổi giao thức mạng hay schema CSDL; quay lui bằng `git revert`.

## Các bước triển khai

1. Gia cố `MySession`, `ServerManager`, `Client`, `Input` (nhóm 1).
2. Đồng bộ `Zone` và `BossManager` (nhóm 2).
3. Gia cố `PVPManager`, `PVP`, `TransactionService`, `Trade` và 3 manager giải đấu cùng caller (nhóm 3).
4. Bổ sung vòng đời TTL/dọn dẹp cho `NpcFactory`/`Input`/`SummonDragon` và đồng bộ giới hạn hàng đợi `ChatGlobalService` (nhóm 4).
5. Bổ sung ca kiểm thử `testSharedStateConcurrencyAndCleanup` trong [TestSuite.java](../../test/TestSuite.java), chạy `test\run-tests.ps1`, `build.bat`, cập nhật tài liệu + `CHANGELOG.md`.

## Tiêu chí nghiệm thu và kiểm thử

| Tiêu chí | Cách thử và dữ liệu đầu vào | Mong đợi | Thực tế và bằng chứng | Kết quả |
|---|---|---|---|---|
| `ServerManager.CLIENTS` & `Client` đồng thời | Giả lập đăng ký/hủy IP đồng thời qua 8 luồng; ngắt phiên chưa đăng ký IP; `Client.put`, đổi tên, `removeAndReport` đồng thời | Không vượt `MAX_PER_IP`, trừ trùng bị chặn, map xóa khóa khi về 0; 4 chỉ mục `Client` luôn khớp sau đổi tên & xóa | `testSharedStateConcurrencyAndCleanup` (`run-tests.ps1`, `PASS: 3294 assertions`; `SKIP: symlink traversal check`): giới hạn IP chuẩn `5/5`, xóa khóa về `0`, đổi tên + dọn đủ 4 chỉ mục và không NPE khi đồng thời | Đạt unit/concurrency test |
| `Zone` & `BossManager` chống CME & trùng lặp | Thêm/xóa/duyệt đồng thời `Player`/`Boss` trong `Zone` và `BossManager` qua nhiều luồng | Không `ConcurrentModificationException`, không trùng bản ghi, snapshot tách biệt | `testSharedStateConcurrencyAndCleanup` (`6` luồng vừa ghi vừa duyệt đồng thời): không CME, `addPlayer`/`addBoss` chống trùng bản ghi; tái sử dụng `runManagedBossLoop()` ở 6 manager boss con | Đạt unit/concurrency test |
| `PVPManager`, `TransactionService`, 3 giải đấu | Thử ghép cặp PVP & Trade trùng người chơi đồng thời; đếm số lần `Trade.update()` trong `run()`; đăng ký/hủy WMAT đồng thời + `plCheck` null | Chỉ 1 cặp được tạo, không trùng người chơi; mỗi `Trade` update tối đa 1 lần/tick; 3 giải đấu an toàn đa luồng & không NPE | `testSharedStateConcurrencyAndCleanup`: `pvpAdmitted == 1`, `tickOnce()` dọn trận kết thúc; `tradeTicks == 1` mỗi tick; `WMAT` `tryRegisterPlayer` chỉ cho phép `1` trong `8` luồng, `plCheck` null an toàn | Đạt unit/concurrency test |
| `NpcFactory`, `SummonDragon`, `ChatGlobalService` | Đóng menu / thoát map / hết TTL menu; gọi & thả Rồng Thần; bơm > `COUNT_WAIT` tin ở `chatVip`, `ThongBaoRoiDo`, `ThongBaoDapDo` | Ngữ cảnh menu & Rồng Thần (`pl_dragonStar`) được dọn sạch; hàng đợi `ChatGlobalService` không vượt `COUNT_WAIT` và không CME | `testSharedStateConcurrencyAndCleanup` + `build.bat` OK (`dist\NgocRongOnline.jar` `1.559.257` byte): TTL & lệch phiên & `exitMap` & `IGNORE_MENU` dọn sạch `PLAYERID_OBJECT`; `pl_dragonStar` về `0` sau `shenronLeave`/hủy; 5 luồng x 50 tin chỉ nhận đúng `100` (`COUNT_WAIT`) | Đạt unit/concurrency test (chờ test server/client thật) |

## Nhật ký từng lượt

| Ngày | Thay đổi và lý do | Môi trường, lệnh, kết quả và lỗi đã sửa | Trạng thái và bước tiếp |
|---|---|---|---|
| 16/12/2026 | Đọc đầy đủ mã nguồn 4 nhóm dùng chung và lập kế hoạch `P1-06`. | Chưa sửa mã. | **Đang triển khai** bước 1–5. |
| 16/12/2026 | Triển khai đủ 4 nhóm: `MySession`/`ServerManager`/`Client`/`Input`/`Service`, `Zone`/`BossManager` + 6 manager con (`runManagedBossLoop`), `PVPManager`/`PVP`/`TransactionService`/3 giải đấu, và `NpcFactory` (TTL + session token + dọn ở `MenuController`/`ChangeMapService`/`Client`)/`SummonDragon` (`pl_dragonStar` theo `playerId`)/`ChatGlobalService` (`COUNT_WAIT` ở mọi kênh). Phát hiện & sửa `Client.getPlayers()` trả snapshot nhưng test cũ tự `.add`/`.remove` lên nó (đổi `getPlayers()` sang unmodifiable snapshot và cập nhật `Client.put`/`removeIndexEntries` trong `TestSuite` + `NpcFactory`). | `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1` đạt **`PASS: 3294 assertions`** (`SKIP: symlink traversal check unavailable on this Windows account`); `build.bat` đóng gói `dist\NgocRongOnline.jar` (`1.559.257` byte). | **Chờ kiểm thử trên server/client thật** rồi mới đánh dấu Done. |

## Trước khi đánh dấu Done

- [ ] Tất cả tiêu chí bắt buộc đã đạt trên bản cuối và có bằng chứng (gồm kiểm thử trên server/client thật).
- [x] Đã rà diff, file mới, lỗi, cảnh báo và các ca bỏ qua trên bản build thử nghiệm (`PASS: 3294 assertions`, `dist\NgocRongOnline.jar` `1.559.257` byte).
- [x] Đã cập nhật [changelog](../../CHANGELOG.md), tài liệu liên quan và [tiến độ P0–P2](../../KE_HOACH_FIX_P0_P1_P2.md).
