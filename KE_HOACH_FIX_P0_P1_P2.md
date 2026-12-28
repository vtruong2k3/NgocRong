# Kế hoạch sửa NRO_BLACK_GOKU từ P0 đến P2

**Ngày đối chiếu 14/12/2026 · Kế hoạch đang được triển khai**

Mục tiêu đầu tiên là bảo vệ tài khoản và tài sản người chơi. Sau đó xử lý mất dữ liệu, ổn định máy chủ và sửa luật chơi. Giữ Java 17, giao thức client hiện có và dữ liệu nhân vật cũ. Mọi thay đổi giá, tỉ lệ, quà hoặc lịch sự kiện phải được tách riêng khỏi việc sửa lỗi.

| Đợt | Phạm vi                                                     | Kết quả bắt buộc trước khi chuyển đợt                                                        | Công dự kiến |
| --- | ----------------------------------------------------------- | -------------------------------------------------------------------------------------------- | ------------ |
| 0   | Chuẩn bị môi trường, kiểm thử, bản khôi phục                | Có thể dựng lại bản cũ và so sánh trước/sau                                                  | 1–2 ngày     |
| 1   | P0-01 đến 04, chặn sớm các chức năng có thể làm mất tài sản | Quyền quản trị, tài khoản và tài nguyên được kiểm soát. Tính năng chưa an toàn được tạm khóa | 2–4 ngày     |
| 2   | P0-05 đến 11, P0-17, P1-01 đến 02                           | Thành tích, tiềm năng, shop, nâng cấp và vòng quay lưu đúng sau đăng nhập lại                | 5–8 ngày     |
| 3   | P0-12 đến 16, P0-18 đến 19                                  | Giao dịch, ký gửi, tặng ngọc, cược, nhặt đồ và NPC vượt kiểm thử đồng thời                   | 6–10 ngày    |
| 4   | P1-03 đến 10 và P2-03                                       | Chỉ một nơi cập nhật nhân vật, đo được tải, bảo trì lưu xong mới thoát                       | 5–9 ngày     |
| 5   | P2-01, P2-02 và P2-04 đến 10                                | Không mất tài sản khi ước, chế tạo, nhận mã. Các ca gameplay cốt lõi đạt yêu cầu             | 4–7 ngày     |
| 6   | P2-11 đến 16 và kiểm thử phát hành                          | Tài nguyên có danh sách kiểm tra, event và tính năng dở dang có trạng thái rõ ràng           | 3–6 ngày     |

**Ước lượng sơ bộ 26–46 ngày công** cho một lập trình viên có môi trường thử và client tương thích. Tính cả kiểm thử từng đợt. Chưa tính thời gian chờ mã nguồn cổng web, tìm tài nguyên gốc, khôi phục tài sản lịch sử hay phát triển trọn vẹn tính năng đang bỏ dở. Hiệu chỉnh sau khi hoàn thành đợt 0 và thử một giao dịch lưu hai nhân vật.

### Cách dùng kế hoạch

Áp dụng [quy tắc làm task](AGENTS.md) cho từng mã. Trước khi sửa mã, đọc luồng liên quan và lưu phương án theo [mẫu plan](docs/plans/MAU.md). Sau mỗi lượt, ghi [nhật ký thay đổi](CHANGELOG.md), cập nhật tài liệu và tiến độ. Xem [hướng dẫn kiểm thử và nghiệm thu](docs/README.md).

- Mỗi mã dưới đây là một đầu việc. Chỉ đánh dấu hoàn thành khi có thay đổi được rà soát, ca kiểm thử đạt và bằng chứng sau khi đăng nhập lại nếu có ghi dữ liệu.
- Đường dẫn Java viết ngắn trong nội dung tính từ `src/`. Số dòng tham chiếu bản đã đọc. Dùng tên lớp và phương thức nếu dòng thay đổi.
- Các mục P1-01, P1-02 được làm sớm vì cách lưu dữ liệu ảnh hưởng trực tiếp đến P0. Giữ số P2 theo báo cáo, nhưng bảo vệ ngay các luồng có thể trừ tiền, tiêu vật phẩm hoặc đóng máy chủ. Không cần đợi hết P1 mới chặn các luồng này.
- Các con số trong cột công, ngưỡng thử tải và lựa chọn khi luật chơi chưa rõ đều là đề xuất. Báo cáo và mã nguồn chưa đủ để xác nhận tác động thực tế trên máy chủ đang chạy.

### Tiến độ triển khai

**Chưa hoàn thành.** `test/run-tests.ps1` biên dịch toàn bộ 504 file Java với `--release 17` và hiện đạt 979 assertion trong test suite không cần thư viện ngoài; `build.bat` đóng gói sạch `dist\NgocRongOnline.jar`. Đã xác minh thêm [ConsignShopDAO](src/database/ConsignShopDAO.java) trên MariaDB `nroblackgoku` (migration schema `AUTO_INCREMENT` + `buyer_id`, JSON `itemOption`, khóa trạng thái `isBuy`, rollback InnoDB). Kiểm thử liên kết symbolic bị hệ điều hành từ chối trên tài khoản Windows hiện tại. Các mục đã sửa vẫn để checkbox mở cho tới khi có kiểm thử luồng thực tế trên server/client và review dữ liệu lưu.

| Mục   | Đã sửa và đã kiểm tra                                                                                                                                                                                                                                                                                                                                                                             | Còn phải làm trước khi đánh dấu hoàn thành                                                                                                                            |
| ----- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| P0-01 | Bổ sung kiểm tra quyền tại lúc mở form và lúc xử lý cấp đồ, tìm/đổi tên, ban, phát đệ và menu quản trị. Có test cờ admin cơ bản.                                                                                                                                                                                                                                                                  | Chạy kiểm thử packet giả, thu hồi quyền sau khi mở menu, và từng hành động quản trị tìm người chơi.                                                                   |
| P0-02 | Lệnh ban cập nhật `ban = 1`, chỉ báo thành công khi đúng một tài khoản được cập nhật. Hàm yêu cầu admin và ghi log lỗi DB.                                                                                                                                                                                                                                                                        | Thử DB lỗi, tài khoản online/offline/đã khóa và đăng nhập lại bằng DB thử.                                                                                            |
| P0-04 | Thêm allowlist, kiểm tra tên/zoom và chuẩn hóa đường dẫn thực. Test tên hợp lệ, dò đường dẫn, file thiếu và zoom sai.                                                                                                                                                                                                                                                                             | Kiểm tra liên kết symbolic ra ngoài. Phép thử này bị hệ điều hành từ chối trên tài khoản Windows hiện tại.                                                            |
| P0-05 | Thêm hàm trừ tiền dùng chung cho bốn ví trong shop. Test loại tiền, thiếu tiền, giá sai và hai lần trừ đồng thời.                                                                                                                                                                                                                                                                                 | Rà toàn bộ nơi cấp/trừ tài sản; hiện helper mới dùng trong các nhánh shop đã sửa.                                                                                     |
| P0-06 | Thêm transaction cho hai ví/túi và lịch sử Trade trên cùng connection; RAM chỉ đổi sau commit. Kiểm tra snapshot túi/vàng, khóa đề nghị theo phiên bản, chống xác nhận lặp một bên, chặn lưu lại RAM cũ sau lỗi DB. Test approval, settlement và rollback giả lập lỗi ở lần ghi người thứ hai/lịch sử.                                                                                            | Cần DB thử để xác nhận rollback, đăng nhập lại sau thành công/lỗi, cạnh tranh với lưu nhân vật và đối soát dữ liệu thật. Cơ chế mã giao dịch bền vững chưa được thêm. |
| P0-07 | Kiểm tra chỉ số thành tích, phần thưởng âm/tràn ngọc, đồng bộ thao tác cập nhật và chặn nhận lặp trong RAM. Test biên, template null và hai lượt nhận đồng thời.                                                                                                                                                                                                                                  | Chạy `confirmAchievement` qua session thật và xác minh lưu/đăng nhập lại, lỗi DB theo P0-06.                                                                          |
| P0-08 | Dùng hàm trừ tiền có khóa và kiểm tra loại tiền/giá. Test đủ bốn ví, thiếu tiền, giá âm/sai loại và hai giao dịch đồng thời.                                                                                                                                                                                                                                                                      | Kiểm tra mua tóc, vật phẩm, danh hiệu đã sở hữu/hết hạn và thêm đồ thất bại qua shop đầy đủ.                                                                          |
| P0-09 | Mở Thành Viên hiển thị/thu 10.000 VND, câu SQL trừ tiền và kích hoạt có điều kiện trước khi cập nhật session.                                                                                                                                                                                                                                                                                     | Chạy trên DB thử với hai xác nhận đồng thời, biên số dư và lỗi kết nối.                                                                                               |
| P0-10 | Nâng Kích Hoạt và phân rã sách kiểm tra đầu vào, số dư, chỗ trống, tính phí, và làm rỗng danh sách kết hợp sau thành công để chặn gửi lại menu cũ.                                                                                                                                                                                                                                                | Kiểm tra end-to-end thiếu tiền, túi đầy, xác nhận lặp và đối chiếu đồ trước/sau trên client thử.                                                                      |
| P0-11 | Tách `LuckyRound.planSpin`, tính tổng vàng bằng `long` (`Math.multiplyExact`), giới hạn `1..7` quả và kiểm tra sức chứa rương phụ `100` ô; tạo quà trước rồi mới trừ tiền/vé dưới khóa `player.inventory`. Test cả `planSpin` lẫn đường gọi thật `readOpenBall`.                                                                                                                                  | Chạy client thử để đối chiếu luồng mở rương phụ `itemsBoxCrackBall` và lưu/nạp lại DB sau quay.                                                                       |
| P0-13 | Tách `ConsignShopDAO` + `PlayerDAO.updateConsignInventory`, bỏ `TRUNCATE` ở `ConsignShopManager.save`, thêm `AUTO_INCREMENT` + `buyer_id` trong [nro.sql](nro.sql) và `ensureSchema`, chuẩn hóa JSON `itemOption` và khóa đơn + túi theo trạng thái `0 → 1 → 2` / `0 → 3` qua `JdbcTransaction`. Đã test đồng thời mua/hủy/lĩnh, rollback giả lập và tích hợp `ConsignShopDAO` trên MariaDB thật. | Kiểm thử end-to-end qua client đăng bán, mua offline, up-top và khởi động lại server với dữ liệu `player` + `shop_ky_gui` đầy đủ.                                     |
| P0-14 | Tách `SELECT_LUCKYNUMBER = 515` khỏi `TANG_NGOC_HONG = 514`; tách `Input.transferRuby` khóa hai `inventory` theo thứ tự ID, kiểm tra tự tặng/số âm/tràn `Integer.MAX_VALUE`, trừ đúng `ruby` (không trừ `gem`) và bắt `NumberFormatException`. Test cả `transferRuby` và `doInput`.                                                                                                               | Chạy client + DB thử để xác nhận tặng hồng ngọc với vật phẩm điều kiện và lưu ví hai bên sau thoát game.                                                              |
| P0-15 | Tách khởi tạo trận đấu ra khỏi constructor `PVP` bằng `begin()`; đồng bộ `lose()` và `dispose()` một lần; giữ cược trả trước/hoàn tiền khi hủy ở `ThachDau`; kiểm tra đầu vào ở `PVPService`; tách `OttSettlement` + khóa `idMark` nguyên tử ở `NpcFactory` (`OTT`/`OTT_ACCEPT`). Test đồng thời `ThachDau`, `OttSettlement` và đường gọi thật `CON_MEO.confirmMenu`.                             | Kiểm thử end-to-end chạy map/rời game khi thách đấu và lưu trạng thái gián đoạn khi server khởi động lại.                                                             |
| P0-16 | Đồng bộ `MagicTree` (`update`, `upgradeMagicTree`, `unupgradeMagicTree`, `fastUpgradeMagicTree`), lưu `upgradeGoldPaid`, chạy `update()` trước để loại trừ hoàn tất với hủy nâng, bổ sung `Inventory.addGold(long)`. Test hủy lúc chưa nâng, hủy đồng thời 2 luồng và hủy ngay khi vừa hết giờ.                                                                                                   | Chạy server + DB thử để xác minh lưu/tải lại `upgradeGoldPaid` và chu kỳ cây đậu qua restart.                                                                         |
| P0-17 | Tách công thức giá, kiểm tra tràn/giá trị âm và giới hạn số điểm. Test 666 tổ hợp giá theo từng điểm, giá trị biên và overflow.                                                                                                                                                                                                                                                                   | Đối chiếu bảng giá gameplay và kiểm tra thao tác trừ tiềm năng/nhiệm vụ bằng player trong server thử.                                                                 |
| P0-18 | Đồng bộ `Zone.items`, kiểm tra `isPickedUp` và sự tồn tại trong khu dưới khóa `ItemMap` + `player.inventory` trong `Zone.pickItem` và `ItemMapService.removeItemMapAndSendClient`; giữ đồ dùng lại tại nhà `74` (21–23) và `78` (42–44). Test tranh nhặt đa luồng và đồ dùng lại.                                                                                                                 | Test trực tiếp trên client với gói tin nhặt liên tiếp, xóa đồ hết hạn đồng thời và nhiệm vụ nhặt vật phẩm.                                                            |
| P0-19 | Thêm `NpcOpenPolicy` siết `<= 60 px` cho NPC giao dịch/cường hóa/ký gửi/tài sản và map Sao Đen; giữ mở từ xa cho NPC thường/`LY_TIEU_NUONG`/`CALICK`/`DAU_THAN` (21–23); kiểm tra ở `Npc.canOpenNpc`, `canConfirmNpc`, `MenuController`, `QuocVuong` và xóa `npcChose` ở `ChangeMapService.exitMap` cũng như khi bị từ chối.                                                                      | Kiểm thử trên client khi đi bộ qua ngưỡng 60 px giữa lúc mở menu, chuyển map/khu và dùng các NPC dịch vụ thực tế.                                                     |

P0-06 đã chuyển luồng Trade sang một transaction DB cho cả hai người và lịch sử, nhưng chưa có DB thử để chứng minh rollback toàn luồng `Trade`, tải lại sau đăng nhập hoặc xử lý mã giao dịch bền vững. Hiện không có lỗi test đã biết; các mục đã sửa vẫn giữ trạng thái mở cho tới khi kiểm thử tích hợp với DB/client đạt yêu cầu.

**Còn lại chưa triển khai hoặc mới hoàn tất một phần (cập nhật 16/12/2026, `dist\NgocRongOnline.jar` `1.550.657` byte, `3.245` assertion đạt):**

- **Đã hoàn tất & nghiệm thu ngoài danh sách P0–P2 ban đầu:** `ADM-01` (menu admin chọn 6 loại đệ, gồm Vô Cực Hắc Thần type 5, + sửa `calPoint()` hiện đệ ngay; test `testAdminPetSelectionMenu`), `ADM-02` (menu admin cấp 6 loại đệ/trứng Mabư cho user; test `testAdminTargetPetAndEggHatching` + nở trứng `568`/`1774` khi chưa có đệ), `ADM-03` (bảng điều khiển Java Swing gửi thông báo, chỉnh EXP, bảo trì), `QA-02` (bổ sung unit test cho `P1-08`, `P2-02`, `P2-05`, `P2-06`, `P2-10` và vá lỗi nhảy trần `LIMIT_GOLD` ở điều ước vàng 2–3 sao `SummonDragon`).
- **P0 còn lại:** `P0-03` (băm mật khẩu Argon2id, bỏ tài khoản mẫu `nro.sql`) chưa triển khai. **`P0-12`** (`Trade` + `TransactionService` tích hợp `TradePersistence`, kiểm tra cùng `Zone`/còn sống/chưa bảo trì, chuẩn hóa `quantity=0` đúng món đơn chiếc, vá NPE `Trade.dispose` sau `kickSession` lỗi DB; xem [plan P0-12](docs/plans/P0-12-giao-dich-hai-nguoi.md)) đã hoàn thiện luồng code và đạt kiểm thử end-to-end giả lập JDBC (`testTradeEndToEndWorkflow`), còn chờ test 2 client thật trên DB thử (và cột mã giao dịch bền vững nếu bổ sung schema).
- **P1:** `P1-06` và `P1-07` chưa bắt đầu. **`P1-09` đã Done** (`MapAssetCache` cache LRU 1024 mục / 8 MiB, versioned `reload()`, phân biệt `LOADED`/`MISSING`/`EMPTY`/`ERROR`, preload lúc khởi động trong `Manager.initMap`, đạt `2.879` assertion + test chuyển map trên client thật; xem [plan P1-09](docs/plans/P1-09-cache-tai-nguyen-chuyen-map.md)). `P1-01` (`PlayerDataCodec`), `P1-02` (`SuperRankDAO`), **`P1-03`** (`PlayerUpdateCoordinator` gom vòng cập nhật nhân vật về `Manager`/`Zone`, bỏ `Executors.newSingleThreadExecutor()` rò rỉ trong `Player.start()`, chống chạy trùng `Player.run()` / `Map.run()`, xem [plan P1-03](docs/plans/P1-03-vong-cap-nhat-nhan-vat.md)), **`P1-04`** (`TaskScheduler` thay `Executors.newSingleThread*Executor()` ở `Logger.fileLog` bằng hàng đợi giới hạn `1024`, `Util`, `Service.sendMabuEat`/`NguyenTanTai_LogicEffect` có khóa chống gỡ hiệu ứng mới, `TraThu`, 2 bản `TrainingService`, 6 phó bản/khu định kỳ và nối `ShutdownCoordinator`, xem [plan P1-04](docs/plans/P1-04-vong-doi-luong-va-hen-gio.md)), **`P1-05`** (`NetworkMetrics` + `BoundedPacketQueue`, đóng/dọn phiên đúng 1 lần, chặn hàng đợi ra cho client đọc chậm, thay vòng dò `33ms` bằng sentinel đánh thức tức thì, sửa `SessionManager`/`Network` tránh phiên mồ côi, xem [plan P1-05](docs/plans/P1-05-vong-doi-ket-noi-thong-diep.md)), `P1-08` (Boss tự nổ/BigBoss) và **`P1-10`** (`ShutdownCoordinator` khóa phiên/giao dịch mới khi đóng, hủy trade dở, lưu player + clan + ký gửi có báo ID lỗi và mã thoát `1` khi lỗi DB, đóng socket + HikariCP an toàn; xem [plan P1-10](docs/plans/P1-10-bao-tri-luu-truoc-khi-tat.md)) đều đã triển khai và **đạt unit test** (`3.245` assertion), còn chờ kiểm thử DB/server thật (`P1-10` qua `run.bat`).
- **P2:** `P2-08`, `P2-11` và `P2-13` đến `P2-16` chưa bắt đầu. **`P2-09` đã Done** (`RewardService.getListItemLuckyRound` rẽ nhánh nghiêm ngặt `if (vip)` / `else` giữa bảng VIP và bảng thường, giữ nguyên xác suất từng bảng, thêm overload `Random`, đạt `2.879` assertion + test ở Thượng Đế map 45 trên client thật; lưu ý riêng nút `Vòng quay đặc biệt` tại [ThuongDe.java](src/npc/list/ThuongDe.java#L145) vẫn đang truyền `USING_GOLD`, xem [plan P2-09](docs/plans/P2-09-vong-quay-bang-thuong-vip.md)) và **`P2-12` đã Done** (`IconProvider` fallback/scale `x4` -> `x1..x3` kèm cache LRU cho `DataGame.sendIcon`, null guard `Zone.mapInfo`, người dùng xác nhận hiển thị OK trên client `Mod Vũ Đăng V231`; giữ nguyên giới hạn tài nguyên gốc thiếu trên đĩa theo báo cáo kiểm kê). `P2-01` (Giftcode), `P2-03` (Đếm ngược bảo trì — đã ghép cùng `P1-10`, chờ diễn tập tắt server thật), `P2-04` (Chế tạo Thiên Sứ) đã triển khai và đạt bộ test đơn vị/transaction/đồng hồ giả (xem [plan P2-01](docs/plans/P2-01-giftcode.md), [plan P2-03](docs/plans/P2-03-bao-tri-dem-nguoc.md), [plan P2-04](docs/plans/P2-04-che-tao-thien-su.md)). `P2-02` (Rồng Thần + vá điều ước vàng 2–3 sao không nhảy `LIMIT_GOLD`), `P2-05` (ĐHVT 180s thực + thưởng 5 hạng giải), `P2-06` (Boss Bản Đồ Kho Báu cấp 1–110 không tràn `int`), **`P2-07`** (`Player.updateChibi` bỏ thoát sớm `return` cắt ngang `Player.update()`, sửa `EffectSkillService.removeChibi` tính lại `hpMax` & cắt trần `hp`, xem [plan P2-07](docs/plans/P2-07-tach-xu-ly-chibi.md)) và `P2-10` (`itemBodyToBox`, `addEnemy`) **đều đã đạt unit test** trong `TestSuite`; còn chờ kiểm thử tích hợp server/DB/client và chốt quy tắc tiêu ngọc rồng khi hết giờ/ngắt kết nối của `P2-02`.
- **Kiểm thử ngày 16/12/2026** đạt **3.245 assertion** (`test/run-tests.ps1`, `SKIP: symlink traversal check unavailable on this Windows account`) và đóng gói trực tiếp `build.bat` thành công ra `dist\NgocRongOnline.jar` (`1.550.657` byte).

**Thứ tự làm tiếp đề xuất.** Viết bộ test bổ sung cho 5 mục đã sửa ở đợt trước (`P1-08`, `P2-02`, `P2-05`, `P2-06`, `P2-10`), rồi triển khai `P2-07..P2-16`, `P0-03`, hoàn thiện `P0-12` và `P1-01..P1-10`.

## Đợt 0 · Dựng mốc so sánh và môi trường thử

1. **Chụp bản gốc.** Lưu phiên bản mã, cấu hình đã che thông tin nhạy cảm, thư viện, danh sách tài nguyên và mã kiểm tra JAR. Sao lưu cơ sở dữ liệu có bảo vệ truy cập. Thử phục hồi sang cơ sở dữ liệu riêng, đối chiếu số bản ghi và tổng tiền, túi, trang bị, ký gửi của nhóm nhân vật kiểm thử.
2. **Dựng môi trường tách biệt.** [nro.sql](nro.sql#L1) được xuất từ MariaDB 10.6.7. Xác định phiên bản hệ quản trị đang dùng, chế độ SQL và múi giờ. Dùng dữ liệu giả hoặc đã ẩn danh, tài khoản thử, cổng riêng, tắt kết nối thanh toán và không gửi thông báo ra ngoài. Không nhập lại toàn bộ `nro.sql` vào cơ sở dữ liệu có người chơi.
3. **Tạo đường chạy kiểm thử.** [build.bat](build.bat) biên dịch `src` với `--release 17`, đóng gói JAR và có `pause`. Thư mục `test/` có test harness Java không cần thư viện ngoài tại [TestSuite.java](test/TestSuite.java) và [run-tests.ps1](test/run-tests.ps1). Script biên dịch Java 17 vào `build/qa-tests`, không đưa thư viện kiểm thử vào `dist/lib`. Kiểm tra cả cấu hình [NetBeans/Ant](nbproject/project.properties) khi thêm thư viện.
4. **Dữ liệu mẫu cố định.** Chuẩn bị người chơi A, B, C, một quản trị viên thử, tài khoản bị khóa, người chơi mới và nhân vật cũ có pet, bùa, nhiệm vụ, thành tích, thử thách, đồ có nhiều option. Lưu bản trước/sau gồm số dư từng loại, số lượng theo mẫu và option, vị trí trang bị, trạng thái giao dịch, dữ liệu DB.
5. **Đo trước khi sửa.** Ghi phiên bản JVM, CPU, RAM, số phiên, số luồng, thời gian cập nhật map và boss, thời gian chờ kết nối DB, số thông điệp mỗi giây, thời gian đăng nhập và đổi map. Tách kết quả chạy không tải khỏi chạy có người chơi.
6. **Giảm rủi ro ngay nếu đang vận hành.** Tạm đóng từng chức năng chưa qua thử nghiệm bằng kiểm tra phía máy chủ, ưu tiên chuyển tài sản, chế tạo Thiên Sứ, nhận mã lỗi và điều ước chưa xử lý. Cho phép xem và đối soát đơn cũ, giữ nguyên tài sản chờ nhận. Nếu chưa có công tắc tính năng, bổ sung ở điểm thực thi và kiểm tra cả menu đã mở trước đó. Dùng quy trình đóng có kiểm soát khi chưa sửa bộ đếm bảo trì.

### Những điểm đã đối chiếu lại

| Nội dung báo cáo           | Kết quả kiểm tra tại thư mục hiện tại                                                                                                                                                                        | Ảnh hưởng đến kế hoạch                                                                                 |
| -------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------ |
| Hiệu ứng map chưa giải nén | 111 tên file số trên đĩa trùng danh sách trong `eff_map.rar`. Trong 177 file địa hình, 108 file có hiệu ứng cùng tên và 69 file chưa có                                                                      | Kiểm tra cấu hình và khả năng hiển thị từng nhóm. Không giải nén đè hoặc kết luận cả 69 map đều hỏng   |
| 5/6 giftcode lỗi           | 5 chuỗi sai JSON chuẩn. Thử trực tiếp với `lib/json-simple-1.1.jar` cho thấy cả 6 vẫn đọc thành mảng và có mảng option                                                                                       | Sửa định dạng và kiểm tra quà thực nhận, tách khỏi lỗi trừ lượt và hết hạn                             |
| Thách đấu                  | [PVPService](src/matches/PVPService.java#L200) có kiểm tra tiền của cả hai. [PVP](src/matches/PVP.java#L25) gọi `start()` quá sớm, [ThachDau](src/matches/ThachDau.java#L53) còn trừ tiền ở bước báo kết quả | Đo chênh lệch tiền cả trận, tránh sửa thứ tự rồi thu hai lần                                           |
| Luồng cập nhật người chơi  | Có đường gọi từ [Controller](src/server/Controller.java#L913) và [Zone](src/map/Zone.java#L210). Chưa đo số lần thực thi thực tế                                                                             | Đếm theo nhân vật trước khi đổi lịch. Chỉ thay bộ tạo luồng có thể vẫn cập nhật trùng                  |
| Chibi dừng cập nhật        | [Player.update](src/player/Player.java#L373) đã chạy một số bước trước khi thoát sớm tại dòng 424                                                                                                            | Tách xử lý Chibi, kiểm thử cả các bước trước và sau nhánh này                                          |
| Ký gửi và luồng            | Đã thấy thao tác xóa cả bảng, ghép SQL và nhiều executor không có bước đóng rõ ràng                                                                                                                          | Xử lý phòng ngừa, chưa kết luận khả năng khai thác, mức mất dữ liệu hoặc tốc độ tăng luồng khi chưa đo |

### Đối chiếu bổ sung sau khi đọc lại mã (15/12/2026)

Các dòng dưới đây đã được xác nhận trực tiếp trong mã. Một số làm thay đổi mức ưu tiên hoặc cách hiểu của các mục P0.

| Nội dung                            | Kết quả kiểm tra                                                                                                                                                 | Ảnh hưởng đến kế hoạch                                                                                                                                                                  |
| ----------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Tặng hồng ngọc                      | Không có nơi nào gọi `createFormTangRuby`. `TANG_NGOC_HONG` và `SELECT_LUCKYNUMBER` cùng giá trị 514                                                             | Lỗi trừ nhầm ví hiện chưa chạm tới được. Vẫn sửa trước khi bật lại và tách mã biểu mẫu, nhưng không tính là rủi ro đang mở                                                              |
| Cấp/lấy đồ bằng biểu mẫu            | `GIVE_IT`, `GET_IT` chỉ mở được qua lệnh admin trong `Command`. Loại biểu mẫu lưu ở `idMark.typeInput` phía server                                               | Thiếu kiểm tra quyền trong `GIVE_IT` là lớp phòng thủ thứ hai, không phải đường truy cập từ xa. Giữ trong P0-01                                                                         |
| Khóa và phát đệ qua menu người chơi | Gói `-30` lệnh con `64` do client gửi `menuId` tùy ý tới `SubMenuService.controller`. Bước xác nhận trong `NpcFactory` lúc đầu cũng không kiểm tra quyền         | Đây là đường truy cập thật. Trước khi vá, ai cũng kích hoạt được khóa hoặc phát đệ cho người khác. Vì vậy `ban = 1` chỉ được đưa vào sau khi có kiểm tra quyền (đã làm đúng thứ tự này) |
| Thách đấu                           | Constructor cha gọi `start()` khi `goldThachDau` còn 0, nên bước trừ cược không chạy. Thực tế người thua bị trừ cả mức cược ở `sendResult`, người thắng nhận 80% | Không có cược giữ trước. Người thua có thể tiêu hết vàng giữa trận rồi bị âm số dư. P0-15 vẫn đúng, nhưng "không trừ cược" nghĩa là "không giữ cược"                                    |
| Khoảng cách NPC                     | `canOpenNpc` dùng `<= 60 \|\| !isMapBlackBallWar`, nên chỉ map Sao Đen bị giới hạn 60 px                                                                         | **Đã chốt (15/12/2026):** Giữ nguyên cho NPC thường, chỉ siết 60 px đối với các NPC có giao dịch tiền/tài sản và kiểm tra lại ngữ cảnh khi xác nhận                                     |
| Boss sự kiện                        | `BossManager.createBoss` có nhánh tạo 10 boss sự kiện, nhưng `loadBoss` không gọi và 5 manager sự kiện không được chạy. `EVENT_SEVER` không được đọc ở đâu       | P2-14 cần hai việc: lịch và cách sinh boss, khởi chạy manager                                                                                                                           |
| Giftcode mẫu                        | 6 mã mẫu tặng số lượng rất lớn (ví dụ 99.999.999 Thỏi vàng, 9.999.999 mảnh Thiên Sứ), mỗi mã còn khoảng 9,7 nghìn lượt                                           | Loại hoặc vô hiệu hóa khỏi bản cài mới, tách khỏi việc sửa định dạng JSON                                                                                                               |

## P0 · Quyền truy cập và tài sản

### P0-01 · Kiểm tra quyền ở từng thao tác quản trị

- [ ] Rà [Command](src/server/Command.java#L91), [SubMenuService](src/services/SubMenuService.java#L45), [Input](src/services/func/Input.java#L110) và [NpcFactory](src/npc/NpcFactory.java#L405). Áp dụng chung một kiểm tra quyền phía máy chủ khi mở, xác nhận và thực thi khóa tài khoản, chỉnh đệ, cấp vật phẩm, tìm người chơi và bảo trì. Kiểm tra danh tính người thực hiện độc lập với đối tượng được chọn.
- Gắn yêu cầu xác nhận với phiên, hành động và ID mục tiêu. Hủy khi dùng xong, đổi phiên, hết hạn hoặc mất quyền. Ghi người thực hiện, mục tiêu, thời điểm và kết quả, loại dữ liệu nhạy cảm khỏi nhật ký. Tham khảo [OWASP về kiểm tra quyền](https://cheatsheetseries.owasp.org/cheatsheets/Authorization_Cheat_Sheet.html).
- **Đạt khi** người chơi thường, phiên hết hạn và quản trị viên bị thu hồi quyền đều không thay đổi được trạng thái. Quản trị viên hợp lệ thực hiện đúng một lần trên đúng mục tiêu. Các menu thông thường vẫn hoạt động.

### P0-02 · Khóa và mở khóa tài khoản đúng trạng thái

- [ ] Trong [PlayerService.banPlayer](src/player/Service/PlayerService.java#L237), tách khóa và mở khóa thành hai hành động có tên rõ. Khóa ghi `ban = 1`, mở ghi `ban = 0`, thống nhất với [NTTSqlFetcher](src/database/NTTSqlFetcher.java#L92). Kiểm tra quyền P0-01, số dòng thay đổi và kết quả DB trước khi thông báo hoặc ngắt phiên.
- Đưa ngắt phiên ra khỏi điều kiện nhân vật đang ở map nào. Nếu DB lỗi, không báo đã khóa. Dọn xác nhận cũ và lưu nhật ký.
- **Đạt khi** khóa ở nhà hoặc ngoài map đều có tác dụng sau đăng nhập lại, mở khóa cho phép vào lại, thao tác lặp không gây thêm tác dụng và lỗi DB không làm sai trạng thái.

### P0-03 · Chuyển mật khẩu và loại tài khoản mẫu khỏi bản phát hành

- [ ] Kiểm kê các nơi đọc/ghi `account.password` trong [MySession](src/network/MySession.java#L123), [NTTSqlFetcher](src/database/NTTSqlFetcher.java#L71), [Service](src/services/Service.java#L1480), đăng ký, đổi và khôi phục mật khẩu trên web nếu dùng chung bảng. Không giữ mật khẩu trong `session.pp` suốt phiên. Bỏ in truy vấn kèm tham số xác thực trong [BlackGokuManager](src/data/BlackGokuManager.java#L110).
- Dùng thư viện Java 17 hỗ trợ Argon2id, salt riêng và chuỗi băm có thông tin tham số. Điểm khởi đầu đề xuất 19 MiB, 2 vòng, độ song song 1 theo [hướng dẫn OWASP](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html). Đo CPU và RAM khi đăng nhập đồng thời, giới hạn số tác vụ băm cùng lúc.
- Tạo cột băm riêng đủ dài, ví dụ `password_hash VARCHAR(255)`, cho phép bỏ trống cột cũ bằng NULL khi chuyển xong. Cập nhật đồng bộ các bên đọc/ghi, chuyển theo lô có điểm tiếp tục, xác minh từng lô rồi xóa giá trị rõ. Khi đã có hash, chỉ xác minh hash. Tài khoản có khả năng lộ thông tin phải đặt lại mật khẩu. Không chuyển ngược thành văn bản rõ khi quay lui.
- Loại dữ liệu đăng nhập mẫu khỏi bản SQL cài mới, đối chiếu và vô hiệu hóa tài khoản mẫu đã xác định trên môi trường thật. Dùng tài khoản DB riêng với quyền tối thiểu, đưa bí mật ra khỏi file chia sẻ. Không xóa hàng loạt quản trị viên.
- **Đạt khi** đăng nhập đúng/sai, tài khoản cũ/mới, đổi mật khẩu, đặt lại, tài khoản bị khóa và đăng nhập từ web nếu có đều qua thử nghiệm. Chạy lại chuyển đổi không băm chồng. Không còn mật khẩu rõ trong dữ liệu hoạt động, gói cài hoặc nhật ký.

### P0-04 · Chỉ phục vụ ảnh trong danh mục được phép

- [ ] Tại [DataGame.sendImageByName](src/data/DataGame.java#L387), lập danh mục tên ảnh thực theo mức zoom khi nạp tài nguyên. Chỉ tra cứu theo khóa nằm trong danh mục. Chuẩn hóa và kiểm tra đường dẫn thực nằm trong thư mục gốc, kể cả liên kết tệp. Từ chối mức zoom hoặc tên ngoài danh mục trước khi đọc đĩa.
- **Đạt khi** ảnh hợp lệ trả đúng nội dung và số khung. Yêu cầu không hợp lệ được xử lý theo giao thức hiện tại, không đọc ngoài thư mục, không lộ đường dẫn máy chủ và phiên vẫn dùng được.

### P0-05 · Dùng chung quy tắc cộng trừ tiền và vật phẩm

- [ ] Tách phần tính thay đổi khỏi phần áp dụng trong [Inventory](src/player/Inventory.java#L9), [InventoryService](src/player/Service/InventoryService.java), [PlayerDAO](src/database/PlayerDAO.java#L336). Lập danh sách nơi sửa trực tiếp vàng, gem, ruby, coupon, VND và đồ trong túi. Chuyển các luồng P0 sang cùng quy tắc trước.
- Mọi lần thu hoặc cấp đều xác định rõ loại tài sản, số lượng dương, giới hạn, nguồn giá phía server, chủ sở hữu, ô đồ và khả năng xếp chồng. Dùng `long` từ phép tính đầu tiên, kiểm tra tràn trước khi ép kiểu. Vàng dùng `Inventory.LIMIT_GOLD`, hiện là 200 tỷ. Rà riêng giới hạn gem, ruby, coupon và kiểu dữ liệu client.
- Lập bản thay đổi dự kiến gồm toàn bộ chi phí và kết quả, sao chép sâu option. Không trừ trước rồi hy vọng bước thêm đồ thành công. Tách giá miễn phí do cấu hình khỏi giá bị thiếu. Không tự cắt mất phần vượt trần khi chuyển tài sản.
- **Đạt khi** số lượng sai, thiếu một đơn vị, đủ đúng giá, túi đầy nhưng còn chỗ gộp, vượt trần và lỗi tạo phần thưởng đều cho kết quả xác định. Thao tác bị từ chối giữ nguyên toàn bộ ví, đồ và trạng thái nhiệm vụ.

### P0-06 · Lưu giao dịch và chống ghi đè sau khi thoát

**Phần đang triển khai:** `TradePersistence` ghi hai túi, hai số dư và lịch sử trên cùng transaction; RAM đổi sau commit. Hai người khóa/xác nhận cùng phiên bản đề nghị; snapshot cũ bị từ chối. Lỗi DB chặn lưu RAM cũ rồi buộc đăng nhập lại. Test JDBC giả lập rollback ở lần ghi thứ hai và lần ghi lịch sử. Chưa có mã giao dịch bền vững, cập nhật ký gửi hoặc kiểm thử bằng DB thử.

- [ ] Bổ sung cách truyền cùng một JDBC `Connection` vào các hàm ghi của [BlackGokuManager](src/data/BlackGokuManager.java), [PlayerDAO](src/database/PlayerDAO.java#L1034), [HistoryTransactionDAO](src/database/HistoryTransactionDAO.java) và phần lưu ký gửi. Không mở kết nối lồng trong giao dịch, nhất là khi pool hiện có một kết nối.
- Tạo mã nghiệp vụ phía server gắn với lần xác nhận, ví dụ mã phiên giao dịch và phiên bản đề nghị. Đề xuất lưu mã duy nhất, người tham gia, loại, kết quả và thời điểm trong bảng riêng. Lịch sử trao đổi có chu kỳ dọn riêng, không dùng làm cơ chế duy nhất chống ghi lặp.
- Tuần tự hóa thay đổi tài sản theo ID người chơi tăng dần, sau đó đến đơn ký gửi nếu có. Khóa đúng phạm vi, đặt thời hạn chờ, không chờ client trong giao dịch. Dùng dữ liệu RAM mới nhất đã được bảo vệ, kiểm tra phiên bản bản ghi DB. Cả lưu định kỳ và lưu khi thoát phải kiểm tra cùng phiên bản.
- Tính trước kết quả → ghi các cột liên quan của tất cả bên, đơn và nhật ký trong một giao dịch → xác nhận DB → áp dụng bản đã chốt vào RAM → gửi kết quả. Nếu DB từ chối thì hủy toàn bộ. Nếu không rõ đã xác nhận hay chưa, tra lại mã nghiệp vụ trước khi thử tiếp. Nếu đã ghi DB nhưng RAM chưa đồng bộ, chặn thao tác tiếp theo và nạp lại phần tài sản.
- **Đạt khi** giả lập lỗi sau từng lần ghi, mất kết nối sau khi DB xác nhận, hai người thoát cùng lúc và lưu cũ đến muộn. Sau khởi động lại chỉ tồn tại trạng thái trước hoặc sau đầy đủ. Không có trường hợp một bên đã trả và bên kia chưa nhận.

### P0-07 · Thành tích chỉ nhận thưởng một lần

- [ ] Tại [AchievementService.confirmAchievement](src/services/AchievementService.java#L47) kiểm tra chỉ số trong cả danh sách người chơi và mẫu trước khi gọi [Achievement.canReward](src/player/Achievement.java#L59). Kiểm tra lại trong lúc giữ quyền cập nhật nhân vật, lưu `data_achievement` và `data_inventory` cùng nhau theo P0-06.
- Giữ điều kiện ô trống hiện có trong bản vá ban đầu. Tách việc bỏ điều kiện này cho thưởng chỉ có ngọc thành quyết định gameplay riêng.
- **Đạt khi** chưa đạt mốc không nhận được, đạt đúng mốc nhận đúng số ngọc, xác nhận lặp hoặc đăng nhập lại không nhận lần hai. DB lỗi thì mốc chưa bị đánh dấu.

### P0-08 · Shop đặc biệt, tóc, ngọc và danh hiệu

- [ ] Trong [ShopService](src/shop/ShopService.java#L486) kiểm tra món thuộc shop và tab đang mở, điều kiện mua, giá và loại tiền từ mẫu server. Nhánh `SANTA_HEAD` chỉ đổi đầu sau khi thanh toán. Sửa so sánh ruby với đúng ví và trừ gem khi thanh toán bằng vật phẩm quy đổi tương ứng.
- Trong [buyDanhHieu và changeDanhHieu](src/shop/ShopService.java#L784) từ chối ngay khi chưa mở khóa, không sở hữu hoặc hết hạn. Phân biệt mua mới và trang bị danh hiệu. Đồng bộ với P2-13. Kiểm tra trường hợp phiếu đổi, mua lại, giảm giá để tránh thu phí lần hai.
- **Đạt khi** từng loại tiền thử với giá thiếu một, vừa đủ và dư. Chỉ ví được chỉ định thay đổi. Mua thất bại giữ nguyên tóc, danh hiệu, phiếu và tiền. Giao diện khớp dữ liệu sau khi vào lại.

### P0-09 · Kích hoạt thành viên đúng giá

- [ ] Thống nhất giá hiện hành 10.000 VND tại [LyTieuNuong](src/npc/list/LyTieuNuong.java#L43) và [PlayerDAO.MuaThanhVien](src/database/PlayerDAO.java#L1049). Cập nhật tài khoản theo điều kiện chưa kích hoạt và đủ số dư. Ghi trừ tiền và bật thành viên trong cùng một thao tác DB. Chỉ cập nhật phiên sau khi xác nhận thành công.
- **Đạt khi** thử 9.999, 10.000, 10.001 VND, tài khoản đã kích hoạt, hai lần xác nhận đồng thời và DB gián đoạn. Tài khoản hợp lệ chỉ mất 10.000 VND một lần. Số dư trên web nếu dùng chung DB khớp số dư trong game.

### P0-10 · Thu phí nâng cấp Kích Hoạt và phân rã sách

- [ ] Đưa giá tại [NangCapKichHoat](src/combine/NangCapKichHoat.java#L36) và [PhanRaSach](src/combine/PhanRaSach.java#L32) về cùng nguồn cho hiển thị và thực thi. Hiện hai màn hình ghi lần lượt 500 triệu và 10 triệu vàng. Xác nhận lại nguyên liệu, ô trống và phí, sau đó lưu cả vàng, nguyên liệu và thành phẩm.
- **Đạt khi** xem trước hoặc hủy không thay đổi gì. Xác nhận hợp lệ chỉ thu phí công bố một lần. Đổi đồ sau khi mở menu, thiếu vàng, hết ô hoặc lỗi lưu đều giữ nguyên tài sản.

### P0-11 · Vòng quay vàng, ngọc và vé

- [ ] Trong [LuckyRound](src/services/func/LuckyRound.java#L79), tập trung kiểm tra số lượt hợp lệ theo giao diện từng client, sức chứa rương phụ 100 ô và tổng giá. Mốc hiện có là 250 triệu vàng, 4 ngọc hoặc 1 vé mỗi lượt. Tạo trước danh sách quà hợp lệ rồi mới ghi ví và `items_box_lucky_round` cùng nhau. Dùng P2-09 để sửa cách chọn bảng quà.
- **Đạt khi** thử từng loại thanh toán với rương trống, vừa đầy, vượt một ô, số lượt ngoài quy định, tổng giá vượt miền `int` và lỗi tạo quà. Mỗi lượt thu đúng giá, có đúng số quà, mở lại rương sau đăng nhập khớp hoàn toàn.

### P0-12 · Giao dịch trực tiếp giữa hai người

- [ ] Đổi [TransactionService](src/services/func/TransactionService.java#L157) và [Trade](src/services/func/Trade.java#L372) để xác nhận gắn với người thực hiện. Theo dõi từng bên đã khóa và đã đồng ý với phiên bản đề nghị nào. Chỉ chốt khi hai người khác nhau đồng ý cùng một phiên bản. Khi sửa đề nghị, xóa xác nhận cũ hoặc yêu cầu mở lại.
- Rà quy ước client cũ dùng số lượng 0 cho một món đơn chiếc, giới hạn việc chuyển đổi này đúng ngữ cảnh. Kiểm tra số dư, số lượng, đồ cấm, option hạn chế, định danh và trạng thái thực của món tại thời điểm chốt. Không thay cả túi hiện tại bằng bản sao lúc mở giao dịch nếu túi đã đổi.
- Tính số dư cuối bằng số hiện có trừ phần gửi cộng phần nhận. Thử gộp đồ và sức chứa cả hai túi trước khi ghi bằng P0-06. Hủy sạch cả hai tham chiếu nếu hết 180 giây, thoát, đổi khu không hợp lệ hoặc bảo trì.
- **Đạt khi** một người đồng ý nhiều lần vẫn phải chờ người còn lại. Thử sửa đề nghị, tiêu tiền giữa chừng, túi đầy, ngắt kết nối và xác nhận đồng thời. Tổng vàng và số lượng theo món kèm option của hai bên được bảo toàn qua khởi động lại.

### P0-13 · Ký gửi có trạng thái bền vững

- [ ] Sửa [ConsignShopService](src/services/ConsignShopService.java#L69), [ConsignShopManager.save](src/managers/ConsignShopManager.java#L27), [Manager](src/server/Manager.java#L593) và [schema shop_ky_gui](nro.sql#L8566). Bỏ xóa toàn bảng khi tắt máy. `TRUNCATE` gây xác nhận ngầm trên [MariaDB](https://mariadb.com/docs/server/reference/sql-statements/table-statements/truncate-table). Ghi từng thao tác với [truy vấn tham số hóa](https://cheatsheetseries.owasp.org/cheatsheets/SQL_Injection_Prevention_Cheat_Sheet.html).
- Dùng ID do DB cấp, giữ nguyên ID đơn cũ và kiểm tra phạm vi ID client hiển thị. Bổ sung đúng `player_name` bắt buộc và định dạng `itemOption` gồm `id`, `param`. Chuyển `isBuy` cũ thành trạng thái tương ứng, giữ nguyên đơn bán xong đang chờ lĩnh. Không suy diễn người mua cũ nếu thiếu dữ liệu.
- Đăng bán kiểm tra thành viên, chủ món, số lượng 1–99 trong tồn kho, giá dương, loại tiền, phí 5 ngọc và quyền ký gửi. Lưu món đã tách khỏi túi cùng đơn. Lên đầu danh sách chỉ thu 5 triệu vàng một lần cho một thao tác hợp lệ.
- Chỉ cho phép **đang bán → đã bán → đã lĩnh** hoặc **đang bán → đã hủy**. Mỗi bước kiểm tra trạng thái cũ trong DB và số dòng bị thay đổi. Mua ghi cùng ví và túi người mua. Hủy trả đủ món, lĩnh trả đúng loại tiền trừ thuế 5% với quy tắc làm tròn hiện hành. Cập nhật danh sách RAM sau khi ghi thành công.
- Chi tiết cần vá trong `ConsignShopService` (đã đọc mã): `buyItem` đặt `isBuy = true` sau khi trừ tiền nên hai người mua cùng lúc đều qua được kiểm tra. `claimOrDel` hành động 2 cộng tiền trước khi xóa đơn nên nhận lặp được. `KiGui` chỉ chặn `quantity > it.quantity` (số âm lọt qua và `subQuantityItem` sẽ cộng thêm đồ), kiểm tra biên túi dùng `size() < id` (lệch một), và trừ phí 5 ngọc trước khi kiểm tra loại tiền. Khi vá: khóa theo mã đơn, đổi trạng thái trước rồi mới trả tài sản, kiểm tra `0 ≤ id < size`, `1 ≤ quantity ≤ min(99, tồn kho)` và loại tiền hợp lệ trước khi thu phí.
- `ConsignShopManager.save` chỉ chạy khi tắt máy. Nếu máy chủ sập, mọi đơn mới và đơn đã bán chưa lĩnh trong phiên đó sẽ mất. Ngoài việc bỏ `TRUNCATE`, cần ghi từng thao tác hoặc ghi định kỳ.
- **Đạt khi** hai người cùng mua chỉ một người nhận. Mua đồng thời với hủy chỉ một hành động thành công. Nhận tiền lặp, người bán offline, người mua hết chỗ, DB lỗi, tắt và mở máy giữa các bước đều không làm mất đơn hoặc nhân đôi tài sản.

### P0-14 · Tặng hồng ngọc

- [ ] Trong [Input](src/services/func/Input.java#L300), tách định danh biểu mẫu đang trùng với chọn số. Kiểm tra phiên, hai người khác nhau, đúng ví ruby, chỗ nhận và điều kiện vật phẩm 2002. Nếu cần vật phẩm thì kiểm tra trước và tiêu cùng lần chuyển. Thống nhất nội dung thông báo.
- Hiện mã này chưa có đường gọi nên chưa khai thác được. Mục tiêu là sửa xong trước khi ai đó nối menu vào, không phải chữa một lỗ hổng đang mở.
- **Đạt khi** ví ruby người gửi giảm đúng phần người nhận tăng, gem không đổi, vật phẩm điều kiện chỉ trừ một lần. Người nhận thoát hoặc chạm trần thì không bên nào bị trừ.

### P0-15 · Thách đấu và oẳn tù tì

- [ ] Tại [PVP](src/matches/PVP.java#L18), [PVPService](src/matches/PVPService.java#L180) và [ThachDau](src/matches/ThachDau.java#L17), tách khởi tạo khỏi bắt đầu. Cập nhật đồng bộ nơi tạo `TraThu`, `DHVT`, `LuyenTap`, `PKCommeson`. Chỉ đăng ký trận sau khi đã có đủ dữ liệu.
- Đề xuất giữ kết quả kinh tế người thua mất một mức cược, người thắng nhận 80% một mức cược theo cách làm tròn hiện hành. Giữ trước số cược của hai bên, trả phần giữ của người thắng, xử lý phần thua và phí một lần. Trận hủy hợp lệ trả hai bên. `sendResult` chỉ thông báo. Ghi trạng thái để xử lý trận gián đoạn khi khởi động lại.
- Với [oẳn tù tì](src/npc/NpcFactory.java#L445), kiểm tra cả hai đủ 5 triệu trước khi chốt, hòa không trừ, thắng nhận 4,8 triệu, phí 200 nghìn. Khóa kết quả theo lượt.
- Nhánh xác nhận oẳn tù tì trong `NpcFactory` cộng/trừ vàng của cả hai người mà không kiểm tra lại số dư và không khóa theo lượt. Người chơi có thể tiêu hết vàng giữa lúc mời và lúc chấp nhận.
- **Đạt khi** thử thắng, thua, hòa, bỏ chạy, mất kết nối, hết giờ và hai đường kết thúc cùng lúc. Tổng thay đổi đúng phí đã chốt, không ai âm tiền. Kiểm tra hồi quy cả bốn loại PvP còn lại.

### P0-16 · Hủy nâng cây đậu

- [ ] Trong [MagicTree](src/npc/MagicTree.java#L196), ghi nhận lần nâng, cấp, số vàng đã thu và thời điểm. Chỉ cho hoàn khi lần nâng đó còn hiệu lực. Hủy và hoàn tất phải loại trừ nhau. Với dữ liệu cũ thiếu giá, đối chiếu bảng phí theo cấp trước khi cho hoàn.
- **Đạt khi** chưa nâng, vừa hoàn tất hoặc hủy lần hai đều không sinh vàng. Hủy một lần hoàn đúng tiền đã thu. Tải lại giữa lúc nâng vẫn kết thúc đúng một lần.

### P0-17 · Giá cộng chỉ số và tràn số tiềm năng

- [ ] Trong [NPoint.increasePoint](src/player/NPoint.java#L1732) kiểm tra loại, số điểm, giới hạn theo cấp trước khi tính. Tách hàm tính giá cho HP, KI, sức đánh, giáp và chí mạng. Đơn giá giáp và chí mạng phải tính cho từng bậc đi qua. Dùng số rộng, kiểm tra tràn và từ chối phí không hợp lệ. Cập nhật nhiệm vụ sau khi cộng thành công.
- **Đạt khi** tăng gộp k điểm có giá và chỉ số bằng tăng từng điểm k lần từ cùng trạng thái. Thử một điểm, mức tối đa hợp lệ, thiếu đúng một tiềm năng và vượt giới hạn. Giao dịch lỗi không đổi chỉ số hoặc nhiệm vụ.

### P0-18 · Nhặt đồ đúng một lần

- [ ] [Zone.pickItem](src/map/Zone.java#L285) đã có khóa trên vật phẩm. Kiểm tra lại vật còn trong khu, chủ sở hữu và hạn dùng bên trong khóa. Chuyển trạng thái sau khi thêm đồ thành công, trước khi gửi thông báo. Phối hợp với luồng xóa đồ hết hạn. Nếu thêm thất bại, trả trạng thái ban đầu.
- Giữ ngoại lệ vật phẩm dùng lại theo cặp ID và map, đặc biệt 74 tại 21–23 và 78 tại 42–44. Rà các loại ngọc nhiệm vụ và vật phẩm sự kiện cần nguyên liệu.
- **Đạt khi** hai người nhặt cùng lúc chỉ một người nhận đồ thường, đầy túi vẫn còn vật dưới đất, lỗi gửi thông báo không cấp lần hai. Vật dùng lại tuân theo luật riêng.

### P0-19 · Điều kiện mở và xác nhận NPC

- [ ] Trong [Npc.canOpenNpc](src/npc/Npc.java#L160), [NpcFactory](src/npc/NpcFactory.java) và dịch vụ menu, định nghĩa rõ NPC thường, NPC ảo, cây đậu tại nhà, Lý Tiểu Nương và map Ngọc Rồng Sao Đen. Đề xuất mặc định cùng map, khu phù hợp và khoảng cách tối đa 60 px với NPC thường. Kiểm tra lại khi xác nhận, loại bỏ lựa chọn từ phiên hoặc map cũ.
- **Đã chốt (15/12/2026):** Chỉ siết khoảng cách tối đa 60 px cho các NPC giao dịch tiền/tài sản/shop/cường hóa và map Ngọc Rồng Sao Đen; giữ nguyên cơ chế mở từ xa cho `LY_TIEU_NUONG`, `CALICK`, `DAU_THAN` (map nhà 21–23) và các NPC dẫn đường thông thường khác. Khi đổi map/khu, xóa ngữ cảnh NPC đã chọn để chặn xác nhận trễ.
- **Đạt khi** thử 59, 60 và 61 px trên NPC giao dịch tiền, đổi khu sau mở, NPC ảo và từng trường hợp ngoại lệ. Không làm gián đoạn nhiệm vụ khởi đầu, gọi rồng hoặc menu hệ thống.

### P0-20 · Đổi VND lấy Thỏi vàng

- [ ] **Đã triển khai, chờ kiểm thử client/DB thật (28/12/2026):** [VndExchange](src/services/func/VndExchange.java) trừ VND và ghi túi trong một giao dịch, câu lệnh có `and vnd >= ?`, số tiền phải là bội 1.000đ, thêm `Player.saveLock` dùng chung với `Trade` và `tryUpdatePlayer`, xóa `PlayerDAO.subvnd`; `testVndExchange` đạt trong `PASS: 4868 assertions`, xem [plan P0-20](docs/plans/P0-20-doi-vnd-thoi-vang.md) và [hướng dẫn](docs/doi-vnd.md).
- **Đạt khi** DB lỗi, túi đầy, số tiền sai hoặc hai lần đổi đồng thời không làm mất tiền hay sinh thêm Thỏi vàng, và kết quả khớp sau đăng nhập lại.

**Điều kiện hoàn tất P0.** Tất cả luồng đã mở phải qua kiểm thử quyền, từ chối không đổi tài sản, giao dịch đồng thời, lỗi giữa chừng và đăng nhập lại. Luồng đã tạm khóa vẫn là việc tồn, không ghi là đã sửa. Chưa mở máy chủ công khai chỉ dựa vào kết quả biên dịch.

## P1 · Dữ liệu, hiệu năng và vận hành

### P1-01 · Đồng bộ cấu trúc đọc và ghi nhân vật

- [ ] Tách hàm đọc và ghi dùng chung một định nghĩa trường cho [NTTSqlFetcher](src/database/NTTSqlFetcher.java), [PlayerDAO](src/database/PlayerDAO.java) và dữ liệu tạo mới. Trước khi chuyển đổi, thống kê độ dài các mảng, bản ghi sai định dạng và biến thể schema thực tế bằng truy vấn chỉ đọc. Giữ nguyên trường chưa biết.

| Dữ liệu               | Sai lệch hiện tại                                                   | Cách sửa và ca thử                                                                                                                                                             |
| --------------------- | ------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `masterDoesNotAttack` | Ghi đúng tên trong SQL, đọc `masterDoesAttack` tại dòng 932         | Đọc đúng cột, kiểm tra cả hai giá trị và ngữ nghĩa phủ định. Nếu bản cũ có tên khác, ánh xạ có kiểm soát                                                                       |
| `data_item_time`      | Bùa Santa ghi vị trí 13, đọc vị trí 25. Bản ghi hiện tại đặt 0 ở 25 | Chuẩn hóa ở 13 theo bản ghi hiện tại. Chỉ đọc vị trí cũ khi có bằng chứng về định dạng cũ. Không cộng hai vị trí. Thử còn hạn, hết hạn, mảng ngắn và hai vị trí mâu thuẫn      |
| `data_item_event`     | Ghi 6 phần tử, đọc 16. Lỗi khi thiếu trường có thể đặt lại cả nhóm  | Giữ 3 cặp cũ, bổ sung 5 cặp cho bánh quy, kẹo người tuyết, cá tuyết, chuông đồng và kẹo đường. Thử mảng 0, 6, 16 và dữ liệu hỏng một trường. Ghi đủ 8 cặp số lượt và thời gian |
| `conduongrandoc`      | Hai cờ hội thoại cùng đọc vị trí 2                                  | Đọc Thượng Đế ở 2 và Thần Mèo ở 3. Thử 4 tổ hợp cờ, kiểm soát thời điểm hết hạn để phân biệt với reset hợp lệ                                                                  |

- **Đạt khi** dữ liệu giả lập cũ và mới qua hai vòng đọc → ghi → đọc vẫn tương đương, trừ thời gian hợp lệ đã trôi. Trường hỏng có mã lỗi và ID nội bộ để xử lý. Nếu không thể phục hồi dữ liệu quan trọng thì giữ bản gốc, chặn ghi đè bằng giá trị mặc định. Các giá trị đã mất từ trước chỉ khôi phục được khi có bản sao hoặc lịch sử phù hợp.

### P1-02 · Lịch sử Siêu Hạng

- [ ] Trong [SuperRankDAO](src/database/SuperRankDAO.java#L114), dùng cùng bộ đọc cho màn hình lịch sử và khi đăng nhập. Chấp nhận tạm phần tử là đối tượng hoặc chuỗi JSON cũ, kiểm tra `event` và `timestamp` từng phần tử. Cả `insertData` và `updateData` ghi đối tượng trực tiếp, ghép đúng thời gian với từng sự kiện. Rà `updatePlayer` của lớp này khi áp dụng kiểm tra phiên bản ví ở P0-06.
- **Đạt khi** danh sách rỗng, dạng cũ, mới, trộn lẫn và có một phần tử hỏng vẫn giữ đúng các mục hợp lệ, thứ tự và thời điểm. Đọc nhiều lần không nhân đôi hoặc làm thay đổi điểm xếp hạng.

### P1-03 · Chỉ cập nhật nhân vật từ một nơi

- [ ] Gắn bộ đếm vào [Controller](src/server/Controller.java#L913) → [Player.run](src/player/Player.java#L360) và [Manager](src/server/Manager.java#L140) → [Zone.udPlayer](src/map/Zone.java#L210). Đo số lần cập nhật cùng ID, thời lượng một vòng, số lần chồng lấn khi đổi map và khi đăng nhập lại.
- **Đã triển khai, chờ kiểm thử server/client thật (16/12/2026):** Tạo [PlayerUpdateCoordinator](src/server/PlayerUpdateCoordinator.java) đo thời lượng vòng, số lần cập nhật/ID, chặn trùng nhịp & chồng lấn; bỏ `Executors.newSingleThreadExecutor()` rò rỉ trong `Player.start()`, nối `Zone`/`Manager`/`Map.run()`/`Client` với quét fallback `zone == null` và đóng/hủy theo dõi khi thoát; `testPlayerUpdateSingleOwnerAndNoLeak` đạt `3.018` assertion trong `run-tests.ps1`, xem [plan P1-03](docs/plans/P1-03-vong-cap-nhat-nhan-vat.md).
- Ưu tiên dùng vòng cập nhật khu cho nhân vật đang ở map nếu đo đạt ngân sách thời gian. Có thể chia nhóm khu cho các luồng cố định khi cần. Chỉ bỏ `Player.start()` sau khi đã bao phủ đăng nhập, ở nhà, đang chuyển khu, nhân vật chưa có zone, pet, NPC và thoát game. Tránh chạy lại vòng `Map.run()` song song với `Manager`.
- **Đạt khi** với đồng hồ thử 60 nhịp trên map ổn định, mỗi người được cập nhật đúng 60 lần và không chồng lấn. Đổi khu không cộng hai lần thành tích, bùa, hồi phục hay tác vụ pet. Sau thoát không còn công việc giữ đối tượng nhân vật.

### P1-04 · Quản lý vòng đời luồng và tác vụ hẹn giờ

- [ ] Tách tác vụ chạy một lần, định kỳ và công việc ghi đĩa. Dùng bộ lập lịch chung cho tác vụ ngắn, hàng đợi có giới hạn cho ghi log. Lưu tham chiếu tác vụ để hủy khi đối tượng kết thúc. Không chuyển nguyên vòng `while` chạy vô hạn vào nhóm ít luồng.
- **Đã triển khai, chờ kiểm thử server thật (16/12/2026):** Tạo [TaskScheduler](src/server/TaskScheduler.java) (pool định kỳ chung, hàng đợi `fileLog` giới hạn `1024`, hẹn giờ theo khóa/generation chống hiệu ứng cũ gỡ hiệu ứng mới), chuyển `Logger.fileLog`, `Util.setTimeout`/`threadPool`, `Service.sendMabuEat`/`NguyenTanTai_LogicEffect`, `TraThu`, hai bản `TrainingService` và 6 lớp `BlackBallWar`, `DestronGas`, `MajinBuu14H`, `RedRibbonHQ`, `SnakeWay`, `TreasureUnderSea` sang chu kỳ ngắn `150ms` có handle hủy trong `dispose()`, nối `TaskScheduler.shutdown()` vào `ShutdownCoordinator`; `testTaskSchedulerAndLifecycle` đạt `3.057` assertion trong `run-tests.ps1`, xem [plan P1-04](docs/plans/P1-04-vong-doi-luong-va-hen-gio.md).
- Đợt đầu xử lý [Logger.fileLog](src/utils/Logger.java#L168), [Util.setTimeout](src/utils/Util.java#L354), [Service](src/services/Service.java#L2011) và phần gỡ hiệu ứng dòng 2232, [TraThu](src/matches/TraThu.java#L28), hai bản `TrainingService`. Hiệu ứng cũ hết hạn không được gỡ hiệu ứng mới vừa gia hạn.
- Tiếp theo chuyển `BlackBallWar`, `DestronGas`, `MajinBuu14H`, `RedRibbonHQ`, `SnakeWay`, `TreasureUnderSea` thành lượt cập nhật ngắn có hạn kết thúc riêng. Phân biệt tác vụ sống suốt phiên server với tác vụ sinh mỗi lần mở phó bản. Kiểm kê bộ hẹn giờ kỹ năng và các luồng quản lý chạy nền khi đóng máy.
- **Đạt khi** 100 chu kỳ mở/đóng phòng, đăng nhập/thoát, tạo và hủy hiệu ứng không tích lũy tác vụ mồ côi. Sau thời gian nghỉ, số luồng trở về mức nền cộng các luồng thường trực đã giải thích được. Lỗi một tác vụ không dừng cả nhóm.

### P1-05 · Vòng đời kết nối và thứ tự thông điệp

- [ ] Đo [Session](src/network/Session.java#L54), [Collector](src/network/Collector.java), [QueueHandler](src/network/QueueHandler.java#L27), [Sender](src/network/Sender.java) và [SessionManager](src/network/SessionManager.java). Phân biệt luồng được tạo với luồng thực chạy sau bắt tay. Ghi kích thước hàng đợi vào/ra và thời gian chờ.
- **Đã triển khai, chờ kiểm thử tải nhiều client thật (16/12/2026):** Tạo [NetworkMetrics](src/network/NetworkMetrics.java) và [BoundedPacketQueue](src/network/BoundedPacketQueue.java), thay vòng dò `33ms` bằng sentinel đánh thức tức thì, đồng bộ/idempotent `Session.disconnect`/`dispose` (tránh NPE và trừ trùng), giới hạn hàng đợi ra (`2048`) và tự ngắt client đọc chậm vượt ngưỡng tràn, sửa `Network` + `SessionManager` (`CopyOnWriteArrayList` + `ConcurrentHashMap`, chặn phiên bị `sessionInit` từ chối khỏi thành phiên mồ côi) và `Client.update()`; `testNetworkSessionLifecycleAndOrdering` đạt `3.245` assertion trong `run-tests.ps1`, xem [plan P1-05](docs/plans/P1-05-vong-doi-ket-noi-thong-diep.md).
- Bảo đảm đóng socket, dừng đọc/ghi, dọn hàng đợi và bỏ đăng ký đúng một lần. Thay vòng dò 33 ms bằng cơ chế chờ có thể đánh thức khi đóng nếu đo cho thấy có lợi. Nếu cần chia sẻ luồng xử lý, duy trì xử lý nối tiếp trong một phiên và đúng thứ tự gửi. Không thay giao thức trong đợt này.
- **Đạt khi** thử ngắt trước/sau đăng nhập, tải tài nguyên, client đọc chậm và kết nối lại. Không còn phiên mồ côi, sai thứ tự hay tăng hàng đợi vô hạn. Đo khả năng phục vụ trước khi cam kết số người online.

### P1-06 · Quản lý dữ liệu dùng chung

- [ ] Xác định nơi được phép ghi và cách dọn các nhóm sau. Đổi loại collection đơn lẻ không giải quyết được thao tác nhiều bước.
- **Đã triển khai, chờ kiểm thử trên server/client thật (16/12/2026):** Đã gia cố đồng thời đủ 4 nhóm: IP slot nguyên tử + xóa khóa về 0 (`ServerManager`/`MySession`) và đồng bộ 4 chỉ mục `Client` + dọn lúc thoát game; khóa thành viên & trả snapshot tách biệt ở `Zone` và `BossManager` (+ `runManagedBossLoop()` dùng chung cho 6 manager con); chống trùng/double-tick/NPE cho `PVPManager`, `TransactionService.PLAYER_TRADE` (`Trade` chỉ update 1 lần/tick) và 3 manager giải đấu; gắn TTL + dọn theo sự kiện cho `NpcFactory`/`Input`/`SummonDragon` (`pl_dragonStar` theo `player.id`) và chặn `COUNT_WAIT` đồng nhất cho mọi kênh `ChatGlobalService`. `run-tests.ps1` đạt `PASS: 3294 assertions` (`SKIP: symlink traversal check unavailable on this Windows account`), xem [plan P1-06](docs/plans/P1-06-quan-ly-du-lieu-dung-chung.md).

| Khu vực                                                                                                               | Việc cần làm                                                                                               | Kiểm tra                                                                           |
| --------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------- |
| [ServerManager.CLIENTS](src/server/ServerManager.java#L129), [Client](src/server/Client.java)                         | Tăng, giảm bộ đếm IP nguyên tử, chỉ giảm phiên đã đăng ký. Xóa khóa về 0 và đồng bộ các chỉ mục người chơi | Đóng lặp, đăng nhập lại, nhiều phiên cùng IP, chỉ mục tên và ID khớp               |
| [Zone](src/map/Zone.java#L182), [BossManager](src/boss/BossManager/BossManager.java#L118)                             | Tập trung thêm, bớt theo khu hoặc hàng đợi thay đổi. Dùng bản chụp nhất quán khi duyệt và phát thông báo   | Chuyển khu, sinh và xóa boss trong cùng nhịp, không lặp hoặc bỏ sót                |
| [PVPManager](src/managers/PVPManager.java), `TransactionService.PLAYER_TRADE`, [các giải đấu](src/matches/tournament) | Đăng ký hai người cùng lúc, chỉ một kết quả cuối và dọn cả hai phía                                        | Thoát, hủy, hết giờ và kết thúc đồng thời không giữ người cũ                       |
| `NpcFactory.PLAYERID_OBJECT`, `SummonDragon.pl_dragonStar`, [ChatGlobalService](src/services/ChatGlobalService.java)  | Ưu tiên ID và mã phiên có thời hạn. Dọn ở thành công, hủy, hết giờ, ngắt kết nối. Giới hạn hàng đợi chat   | Sau chu kỳ đăng nhập, mở menu, gọi rồng và thoát, số tham chiếu trở về mốc ban đầu |

- **Đạt khi** không có dữ liệu trùng, ngoại lệ sửa danh sách trong khi duyệt hay tranh chấp khóa kéo dài. Rà cả chỗ đang bắt và bỏ qua ngoại lệ.

### P1-07 · Đo và điều chỉnh HikariCP

- [ ] [Config.properties](Config.properties#L22) đặt min và max bằng 1, [BlackGokuManager](src/data/BlackGokuManager.java#L167) dùng các giá trị này. Đo thời gian giữ kết nối, chờ mượn, truy vấn chậm và số yêu cầu đang chờ. Sửa truy vấn hoặc giao dịch giữ kết nối quá lâu trước khi tăng giới hạn.
- Thử cùng tải trên cấu hình max 1, 4, 8 nếu DB đủ ngân sách, tính cả kết nối web và công cụ vận hành. Chọn mức nhỏ nhất đạt mục tiêu, đặt thời hạn chờ và đóng pool sau khi hoàn tất lưu. Không cố định một con số cho mọi máy.
- **Đạt khi** đăng nhập, thoát, giao dịch và bảng xếp hạng chạy đồng thời không hết thời gian chờ ở mức tải dự kiến. Đo p95 thời gian chờ, CPU DB và số kết nối trước/sau. Không mở kết nối thứ hai trong cùng giao dịch P0-06.

### P1-08 · Loại vòng chờ bận và thông báo quái chết lặp

- [ ] Thay vòng chờ trong [Boss](src/boss/Boss.java#L825) bằng trạng thái có thời hạn 2,5 giây trong vòng cập nhật. Bảo đảm sự kiện kết thúc đúng một lần, hủy an toàn khi boss rời khu. [BossManager.run](src/boss/BossManager/BossManager.java#L421) tính phần thời gian còn lại của chu kỳ 150 ms, ghi số lần quá hạn, không truyền thời gian âm vào hàm ngủ.
- Sửa [MobEffectSkill](src/mob/MobEffectSkill.java#L27) để chỉ gỡ hiệu ứng mù nếu quái đang bị mù và một trong hai điều kiện đúng (hiệu ứng đã hết hạn hoặc quái đã chết). [RobotBaoVe](src/mob/bigboss/RobotBaoVe.java#L15) và [VuaBachTuoc](src/mob/bigboss/VuaBachTuoc.java#L16) chỉ phát thông báo chết khi chuyển trạng thái, đặt lại cờ khi hồi sinh.
- **Đạt khi** thử nhiều vòng sống → chết → hồi sinh, có và không có hiệu ứng. Mỗi lần chết phát đúng một thông báo tương ứng. Nhân vật mới vào khu nhận được trạng thái hiện thời. Tác vụ khác vẫn tiến triển trong thời gian chờ.

### P1-09 · Giảm đọc đĩa lúc chuyển map

- [x] **Done (16/12/2026):** Tại [Zone](src/map/Zone.java#L661) và [Manager](src/server/Manager.java#L136) nạp một lần hoặc lưu đệm theo ID map cho nền và hiệu ứng. Đã tạo [MapAssetCache](src/data/MapAssetCache.java) (LRU 1024 mục / 8 MiB, versioned `reload()`, phân biệt `LOADED`/`MISSING`/`EMPTY`/`ERROR`), nối `Zone.mapInfo` và `Manager.initMap` preload; `testMapAssetCacheAndZoneMapInfo` đạt trong `run-tests.ps1` (`2.879` assertion) và người dùng xác nhận test trên client thật OK (giữ ghi chú `p95` tải cao và `reload()` mới kiểm chứng ở unit test, xem [plan P1-09](docs/plans/P1-09-cache-tai-nguyen-chuyen-map.md)).
- **Đạt khi** gói dữ liệu của cùng map trước và sau giống nhau với tài nguyên hợp lệ. Chuyển lặp không mở lại file đã lưu đệm. Trường hợp vắng hiệu ứng hợp lệ vẫn ghi trường rỗng đúng giao thức. So sánh p95 đổi map và bộ nhớ.

### P1-10 · Bảo trì và lưu trước khi tắt

- [ ] Phối hợp [Maintenance](src/server/Maintenance.java), [ServerManager.close](src/server/ServerManager.java#L156), [Client](src/server/Client.java#L85) và [PlayerDAO](src/database/PlayerDAO.java#L336). Tách trạng thái báo trước khỏi trạng thái dừng vì nhiều vòng cập nhật đang kiểm tra `Maintenance.isRunning`. Dùng bộ đếm P2-03.
- Trình tự đề xuất là báo trước → ngừng nhận phiên mới ở thời điểm đóng → khóa giao dịch mới → hoàn tất hoặc hủy có kiểm soát việc đang xử lý → chụp dữ liệu nhất quán → lưu nhân vật, bang, đơn, xếp hạng → chờ kết quả → dừng tác vụ, socket và pool. Thay các đường thoát ngay bằng một quy trình đóng duy nhất.
- **Đạt khi** chạy bảo trì lúc có giao dịch và phó bản, mô phỏng DB chậm hoặc lỗi. Không báo thành công hay thoát với mã thành công khi vẫn có bản ghi lỗi. Có danh sách ID cần thử lại, số liệu đối chiếu và quy trình tiếp tục khi mở lại.

### P1-11 · Lưu định kỳ nhân vật đang online

- [ ] **Đã triển khai, chờ kiểm thử server/DB thật (28/12/2026):** [AutoSaveService](src/server/AutoSaveService.java) xếp lưu trên luồng gói tin của từng người, chu kỳ `server.autosave.seconds` (mặc định 300, `0` là tắt), chia 5 người/giây, thử lại sau 30 giây; [InternalTaskMessage](src/network/InternalTaskMessage.java) chạy trong `QueueHandler`; `PlayerDAO.tryAutoSave` chỉ dùng `saveLock`, không giữ monitor `Player`; `resolveSavePosition` lưu người online về nhà; lưu ngay sau OTT, thách đấu và cho đậu. `testAutoSaveScheduling`, `testSavePositionResolution`, `testInternalTaskMessage` đạt trong `PASS: 4961 assertions`, xem [plan P1-11](docs/plans/P1-11-luu-dinh-ky-nhan-vat.md).
- **Đạt khi** tắt ngang server thì người chơi mất tối đa khoảng một chu kỳ, lưu định kỳ không ghi đè giao dịch và không làm đứng vòng cập nhật.

**Điều kiện hoàn tất P1.** Mọi kiểu dữ liệu có bài thử tương thích. Không tăng dần số tác vụ hoặc số tham chiếu sau khi nghỉ. Có kết quả đo cùng tải trước/sau và đã diễn tập tắt, khởi động lại, đọc lại dữ liệu.

## P2 · Gameplay, cấu hình và tài nguyên

### P2-01 · Giftcode đúng hạn, đủ quà và không mất lượt

- [ ] [Manager](src/server/Manager.java#L793) kiểm tra metadata, JSON, template, option, số lượng và ID quà trùng theo từng dòng; log và bỏ riêng dòng lỗi. DB cũ không tự migration. Bản cài mới bỏ sáu code mẫu có JSON lỗi/quà số lượng lớn.
- [GiftCode.timeCode](src/player/system/GiftCode.java#L22) và service so thời gian hiện tại với `datecreate <= now < expired`. Chuẩn bị toàn bộ ví/túi trước khi ghi; kiểm tra giới hạn vàng 200 tỷ, ngọc/ngọc khóa 200 triệu và không cắt quà.
- [GiftCodeDAO](src/database/GiftCodeDAO.java) khóa lịch sử nhân vật, cập nhật lượt có điều kiện trong cùng transaction với `data_inventory`, `items_bag` và `player.giftcode`. `count_left = -1` vẫn không giới hạn; RAM chỉ cập nhật sau commit. Mã chứa quà sai hoặc loại quà có side effect ngoài snapshot bị từ chối, không tiêu lượt.
- **Đã triển khai, chờ kiểm thử và nghiệm thu:** trước/sát/đúng hạn, JSON hỏng, ID trùng, option sai, ví sát trần, túi đầy, nhận lặp, cạnh tranh lượt cuối, rollback DB và cô lập option. Chưa có DB/client tích hợp để xác nhận sau đăng nhập lại.

### P2-02 · Rồng Thần và điều ước trang ba

- [ ] Sửa đồng thời [NpcFactory](src/npc/NpcFactory.java#L283) và [SummonDragon](src/services/shenron/SummonDragon.java#L286). Hiện trang 2 quay về trang 1, điều kiện trang 3 kiểm tra nhầm trang và `confirmWish` thiếu nhánh trang 3. Dùng một bảng ánh xạ cho hiển thị, chuyển trang, xem lại và xác nhận.
- Hỗ trợ nâng quần người chơi hoặc đệ đúng một cấp, kiểm tra có đệ, món đang mặc và trần nâng. Hiện [lúc triệu hồi](src/services/shenron/SummonDragon.java#L156) đã trừ bộ ngọc. Đề xuất giữ bộ ngọc theo phiên triệu hồi, chỉ chốt tiêu khi điều ước thành công. Lỗi kỹ thuật thì cho chọn lại hoặc hoàn từ bản ghi giữ. Chốt riêng quy tắc hết giờ, chủ động thoát và mất kết nối để tránh hoàn trùng.
- **Đã chốt (15/12/2026):** Điều ước vàng trang 1 (`SHENRON_1_1` lựa chọn 0) hiện đang gán đè `inventory.gold = 2_000_000_000` thay vì cộng thêm. Đổi sang **cộng thêm 10 tỷ vàng (`10_000_000_000L`)** có kiểm tra trần `Inventory.LIMIT_GOLD` (200 tỷ), cập nhật chữ menu tương ứng (`+10 Tỏi Vàng`), và tách khỏi phần chốt mức thưởng bộ 2 sao / 3 sao nếu còn sai lệch.
- **Đạt khi** đi được 1 → 2 → 3 → 1, hủy xác nhận rồi chọn lại không thu thêm. Hai lựa chọn trang 3 tác động đúng món, chỉ kết thúc sau khi cấp thành công. Thử thêm bộ 2 và 3 sao, hết giờ, mất kết nối và khởi động lại.

### P2-03 · Đếm ngược bảo trì đúng đơn vị

- [ ] [Maintenance](src/server/Maintenance.java) tách trạng thái báo trước (`isScheduled`) khỏi `isRunning` để người chơi vẫn cập nhật trong thời gian đếm ngược, thống nhất `startAfter(long, TimeUnit)` (đưa `start(int)` và `startNew(int)` về cùng đơn vị giây, giữ `startImmediately()` riêng), khóa kết thúc một lần bằng `AtomicBoolean`, và tính thời gian còn lại theo `deadlineMillis`.
- [Command](src/server/Command.java#L54) ghi rõ `"Bảo trì\n30 giây"` và [NpcFactory](src/npc/NpcFactory.java) gọi `Maintenance.gI().startAfter(30, TimeUnit.SECONDS)`.
- **Đã triển khai, chờ kiểm thử tích hợp server cùng P1-10:** [TestSuite](test/TestSuite.java) đã thử đồng hồ giả 2, 30, 60, 120 giây, bước nhảy đồng hồ khi trễ 95 giây, gọi đồng thời/ngắt bằng `startImmediately()` và giữ cập nhật người chơi trong thời gian đếm ngược (xem [plan P2-03](docs/plans/P2-03-bao-tri-dem-nguoc.md)). Chưa diễn tập tắt server/client thật qua `P1-10`.

### P2-04 · Chế tạo Thiên Sứ chỉ xảy ra khi xác nhận

- [ ] **Đã chốt (16/12/2026) & đã triển khai, chờ DB/client tích hợp:** Thống nhất một định nghĩa công thức `AngelCraftRecipe` (`1` Công thức/VIP `1071..1073`/`1084..1086`, `999` Mảnh Thiên Sứ, `1` Đá nâng cấp, `1` Đá may mắn, phí `10.000.000` vàng, cộng `0–15%` chỉ số chiến đấu `{0, 14, 22, 23, 47}` và giữ nguyên option `21`).
- [CheTaoTrangBiThienSu.showInfoCombine](src/combine/CheTaoTrangBiThienSu.java) chỉ hiển thị menu, không trừ đồ hay vàng; `CheTaoTS`/`craft` khóa `player.inventory`, kiểm tra lại 4 ô phân biệt trong túi, ghi `PlayerDAO.updateTradeInventory` trong `JdbcTransaction` trước khi cập nhật RAM và xóa `itemsCombine`.
- [CombineService](src/combine/CombineService.java) kiểm tra biên/trùng chỉ số túi và [Whis](src/npc/list/Whis.java#L141) xác thực đúng loại ghép; đã đạt unit/rollback trong [TestSuite](test/TestSuite.java) (xem [plan P2-04](docs/plans/P2-04-che-tao-thien-su.md)).

### P2-05 · Thời lượng và tiền thưởng Đại hội võ thuật

- [ ] [WorldMartialArtsTournament](src/matches/The23rdMartialArtCongress/WorldMartialArtsTournament.java#L56) có nhịp khoảng 150 ms nhưng giảm bộ đếm 180 theo vòng. Dùng thời gian thực đã trôi từ lúc bắt đầu thi đấu, tách thời gian giới thiệu và chờ rời đài. Kiểm tra lịch vòng kế tiếp trong [WorldMartialArtsTournamentManager](src/matches/tournament/WorldMartialArtsTournamentManager.java#L175).
- Chụp mức thưởng giải khi ghép trận từ [ConstTournament](src/consts/ConstTournament.java). Thay cộng một đơn vị bằng số vàng hoặc ngọc đúng cấu hình. Phân biệt thưởng thắng trận, quà rơi thêm và thưởng vô địch. Chốt một lần theo trận.
- **Đạt khi** trận không kết thúc sớm kéo dài 180 giây với nhịp đều hoặc bị trễ. Thử cả 5 hạng giải, thắng do bỏ cuộc, hết giờ và hai tín hiệu kết thúc. Thông báo trùng với biến động ví, không cấp trùng quà vô địch.

### P2-06 · Máu boss Bản Đồ Kho Báu

- [ ] Trong [TreasureUnderSea](src/dungeon/TreasureUnderSea.java#L178) nhân bằng `long` ngay từ đầu, áp trần 2 tỷ HP và 200 triệu sức đánh trước khi chuyển kiểu. Kiểm tra cấp 1–110 ở đầu vào và giá trị cuối sau khi khởi tạo boss.
- **Đạt khi** cấp 1 có 200 triệu HP, cấp 10, 11 và 110 có 2 tỷ theo trần hiện tại. Không âm hoặc giảm do tràn số, cấp ngoài khoảng bị từ chối.

### P2-07 · Chibi không làm gián đoạn các tác vụ khác

- [ ] Tách hàm xử lý Chibi trong [Player.update](src/player/Player.java#L424). Điều kiện kích hoạt, hồi HP/MP, cộng tiềm năng và hết hiệu lực chỉ kiểm soát phần tương ứng. Giữ đúng điều kiện nhân vật sống, khu hợp lệ và loại hiệu ứng. Làm sau khi có số đo ở P1-03.
- **Đã triển khai, chờ kiểm thử server/client thật (16/12/2026):** Tách `Player.updateChibi` bỏ thoát sớm cắt ngang `Player.update()`, sửa `EffectSkillService.removeChibi` tính lại `hpMax` và cắt `hp <= hpMax`, thêm null guard ở `NPoint`; `testChibiUpdateTypesAndIsolation` đạt `3.033` assertion trong `run-tests.ps1`, xem [plan P2-07](docs/plans/P2-07-tach-xu-ly-chibi.md).
- **Đạt khi** thử ba loại Chibi, lúc bắt đầu, đang tác dụng, hết hạn, nhân vật chết và đổi khu. Hồi đúng nhịp, không vượt trần, thành tích và các bước cập nhật phía sau vẫn chạy khi đủ điều kiện.

### P2-08 · Công thức chỉ số và loại đệ tử

- [ ] Trong [NPoint](src/player/NPoint.java#L1469) loại lần cộng Trí Tuệ 4 trùng. Với Makankosappo khi đủ bộ, nhân 3 bằng số rộng rồi chia 2 và áp trần sau cùng. Tốc độ tính phần trăm trước khi làm tròn, kiểm tra giới hạn của trường gửi client.
- Thống nhất bảng chỉ số 5 loại đệ trong [PetService](src/services/PetService.java#L212) và [NPoint](src/player/NPoint.java#L992). Hiện có 3 hàm sinh dữ liệu gốc cho 5 loại và hai nhánh tăng sức đánh cho loại 3, lần lượt 20% và 40%. Chốt một mức theo thiết kế. Tách khởi tạo đệ mới khỏi đọc đệ cũ, không tự tạo lại chỉ số đã luyện.
- **Đạt khi** chỉ có bùa Trí Tuệ 4 thì 100 tiềm năng cơ sở thành 400. Sát thương cơ sở 100 khi đủ điều kiện hệ số 1,5 thành 150. Tốc độ cơ sở 8 cộng 25% thành 10 nếu không có hiệu ứng khác. Thử từng loại đệ khi không hợp thể và cả hai loại Porata. Tính lại nhiều lần không cộng dồn.

- **Đã sửa ba lỗi, chờ kiểm thử client (28/12/2026):** KI hợp thể không còn tăng dần, đệ Black Goku hợp thể +40% thay vì +68%, đệ mới nhận đúng chỉ số gốc (Mabư 50–120, Beerus/Black/Rose 70–140); `testDiscipleStatFormulas` đạt, xem [plan P2-08](docs/plans/P2-08-chi-so-de-tu.md). Các ý còn lại của mã này (bùa Trí Tuệ 4, Makankosappo, làm tròn tốc độ) chưa làm.

### P2-09 · Vòng quay đúng bảng thưởng

- [x] **Done (16/12/2026):** Đưa cờ `vip` của [RewardService.getListItemLuckyRound](src/services/RewardService.java#L38) vào nhánh chọn bảng. Đã rẽ nhánh nghiêm ngặt `if (vip)` / `else` giữa bảng VIP (ngọc/vé) và bảng thường (vàng), giữ nguyên xác suất từng bảng, gom `createVipRewardItem` và thêm overload truyền `Random`; `testLuckyRoundRewardTableSelection` đạt trong `run-tests.ps1` (`2.879` assertion) và người dùng xác nhận test vòng quay tại Thượng Đế OK (lưu ý riêng nút `Vòng quay đặc biệt` tại [ThuongDe.java](src/npc/list/ThuongDe.java#L145) vẫn truyền `USING_GOLD`, xem [plan P2-09](docs/plans/P2-09-vong-quay-bang-thuong-vip.md)).
- **Đạt khi** cùng chuỗi số ngẫu nhiên, ba cách trả phí đi đúng bảng và đủ số món. Kiểm tra riêng option, hạn sử dụng và trường hợp quà mặc định. So sánh phân bố mô phỏng với bảng đã chốt trước khi mở.

### P2-10 · Chuyển đồ đang mặc và danh sách kẻ thù

- [ ] [InventoryService.itemBodyToBox](src/player/Service/InventoryService.java#L524) phải thoát ngay với chỉ số ngoài phạm vi, kiểm tra ô có đồ và chỗ trong rương. Chỉ bỏ trang bị khi chuyển thành công, sau đó tính lại chỉ số và ngoại hình. [FriendAndEnemyService.addEnemy](src/player/Service/FriendAndEnemyService.java#L290) so sánh ID đang duyệt với ID mục tiêu.
- **Đạt khi** thử ô đầu, cuối, rỗng, ngoài biên, rương đầy. Tổng đồ không đổi. Thêm liên tiếp A, B, A cho người chơi C giữ đúng hai người sau đăng nhập lại.

### P2-11 · Lệnh quản trị và chat có từ khóa sự kiện

- [ ] [Command](src/server/Command.java#L66) chỉ coi văn bản đúng cú pháp `n<số>` là lệnh nhiệm vụ, kiểm tra phạm vi trước khi thay đổi. Rà xử lý tham số số của lệnh map và vật phẩm theo cùng nguyên tắc. Tin nhắn thường bắt đầu bằng chữ n vẫn được chuyển tiếp.
- [Service.chat](src/services/Service.java#L403) cần gửi tin bình thường đồng thời duy trì tín hiệu sự kiện cho [LanCon](src/boss/event/Newyear/LanCon.java#L213). Giới hạn ghi nhận tín hiệu theo sự kiện và phiên, tránh dùng lại tin cũ ngoài ngữ cảnh. Không in nguyên nội dung chat ra console.
- **Đạt khi** người thường và quản trị viên chat câu bắt đầu bằng n hoặc chứa “thang” đều hiển thị đúng một lần. Nhiệm vụ chỉ đổi với lệnh hợp lệ. Sự kiện khi bật vẫn nhận tín hiệu đúng.

### P2-12 · Icon và hiệu ứng bản đồ

- [x] **Done (16/12/2026):** [DataGame.sendIcon](src/data/DataGame.java#L298) gọi [IconProvider](src/data/IconProvider.java) ưu tiên file gốc theo `zoomLevel` (`1..4`) và tự scale từ `data/icon/x4` (`14.847` PNG hợp lệ) đúng tỷ lệ `1:2:3:4` kèm cache LRU (`4096` mục) khi thiếu `x1–x3`; đủ 100% `11.775` icon của `1.689` bộ `part`, chỉ bỏ qua `6` ID DB phụ thiếu ở `x4` (`item 673` và avatar `5` NPC custom `76, 104, 105, 108, 110`) thay vì NPE; làm sạch kiểm tra null cho `bgItem`/`effItem` trong [Zone.mapInfo](src/map/Zone.java#L676). Đã đối chiếu `data/mob/x1..x4` (`107` quái, thiếu `10` quái `90, 91, 109..116`), `111` file `eff_map` (`0..110` hợp lệ, `52` map `111..163` không có hiệu ứng), `177` file `item_bg_map_data` (hợp lệ; `9` map DB thiếu nền) và `8` map DB thiếu địa hình (`tile_map_data`). `testIconProviderAndMapAssets` kiểm tra đủ `x1..x4` và người dùng đã xác nhận hiển thị OK trên client `Mod Vũ Đăng V231` (giới hạn tài nguyên gốc thiếu trên đĩa giữ nguyên theo báo cáo kiểm kê, xem [plan P2-12](docs/plans/P2-12-icon-hieu-ung-map.md)).
- So sánh ID từ `map_template`, địa hình, nền và hiệu ứng với [Zone](src/map/Zone.java#L661). Phân loại không có hiệu ứng theo thiết kế, thiếu tài nguyên và file không đọc được. Kiểm tra nội dung nhị phân ngoài việc trùng tên. Không giải nén đè, không tự tạo hàng loạt file rỗng.
- **Đạt khi** báo cáo tài nguyên theo ID và mức zoom nêu rõ file nào cần bổ sung. Kiểm tra vào game, túi, shop, kỹ năng, map có và không có hiệu ứng trên x1–x4. Mức chưa có client hoặc tài nguyên để thử phải được ghi là chưa xác nhận.

### P2-13 · Hiệu lực chỉ số danh hiệu

- [ ] [BagesTemplate.sendListItemOption](src/player/badges/BagesTemplate.java#L59) lấy option đang dùng. Đối chiếu [BadgesService](src/player/badges/BadgesService.java), dữ liệu nạp từ `data_badges` và P0-08. Nếu danh hiệu có chỉ số, áp dụng đúng một lần cho danh hiệu sở hữu, đang đeo và còn hạn trong `NPoint`. Nếu chỉ trang trí, giao diện cần phản ánh đúng quy tắc.
- **Đạt khi** trang bị, đổi, hết hạn và vào lại cho cùng chỉ số kỳ vọng. Không tích lũy thưởng sau nhiều lần tính lại hoặc khi sở hữu nhiều danh hiệu.

### P2-14 · Năm nhóm boss theo mùa

- [ ] Kiểm kê [ServerManager](src/server/ServerManager.java#L85) và [các lớp quản lý boss](src/boss/BossManager) cho Halloween, Giáng sinh, Tết, Trung thu và Hùng Vương. Lập cấu hình riêng cho lịch, múi giờ, map, cách sinh boss, phần thưởng và dọn sau sự kiện. Giữ trạng thái tắt mặc định khi chưa có lịch.
- Kiểm kê cho thấy thiếu cả hai đầu: manager không chạy và `loadBoss` không có lệnh sinh boss sự kiện. Chỉ khởi chạy manager sẽ không có boss nào xuất hiện, còn chỉ thêm lệnh sinh boss sẽ tạo boss không được cập nhật.
- **Đạt khi** thử riêng từng nhóm với đồng hồ giả trước, trong và sau sự kiện. Bật hai lần hoặc khởi động lại không sinh thêm nhóm trùng. Tắt không để boss, tác vụ hoặc phần thưởng ngoài lịch.

### P2-15 · Công thức và chức năng dang dở

- [ ] Rà [LamPhepNhapDa](src/combine/LamPhepNhapDa.java), [CombineService](src/combine/CombineService.java#L595), `PHAN_RA_DO_THAN_LINH` và [Cừu sát](src/services/SubMenuService.java#L87). Kiểm tra đủ đường mở, xem trước, xác nhận và hủy. Nếu chưa có luật được duyệt hoặc chưa có xử lý, ẩn lựa chọn, từ chối an toàn và không trừ lượt. Rà nhiệm vụ liên quan Bardock, ToriBot, Vados trước khi thay menu tạm.
- **Đạt khi** đối chiếu từng lựa chọn hiển thị với chức năng phía server. Không có menu im lặng, thu nguyên liệu hoặc trừ lượt cho tính năng chưa hoạt động. Phần phát triển nội dung mới được theo dõi riêng.

### P2-16 · Hợp nhất hai lớp luyện tập

- [ ] So sánh [services/TrainingService](src/services/TrainingService.java) với [services/dungeon/TrainingService](src/services/dungeon/TrainingService.java). Các đường gọi đã kiểm tra trong `Controller`, `Mob` và NPC dùng bản `dungeon`. Chọn bản này làm ứng viên chính, so kết quả từng hàm rồi mới bỏ bản thừa. Kết hợp P1-04 cho tác vụ trễ.
- **Đạt khi** quá trình khiêu chiến, kết thúc luyện tập và chuyển map hoạt động đúng. Mỗi lần tập offline chỉ cộng sức mạnh và thu phí hợp lệ một lần, kể cả sau khi đăng nhập lại. Kiểm tra sát mốc 60 giây, 30 phút, 24 giờ và vượt 24 giờ. Cả hai đường build đều biên dịch sau khi dọn import.

### P2-17 · Mục tiêu của boss lớn

- [ ] **Đã triển khai, chờ kiểm thử client (28/12/2026):** `Mob.getPlayerCanAttack` chỉ nới tầm cho boss lớn, không còn bỏ qua người chết, người vô hình, vệ tinh phòng thủ hay đệ kiểng; `testBigBossTargetFilter` đạt, xem [plan P2-17, P2-18](docs/plans/P2-17-P2-18-muc-tieu-quai-gia-quoc-vuong.md).
- **Đạt khi** boss lớn chỉ đánh mục tiêu hợp lệ, quái thường giữ hành vi cũ.

### P2-18 · Giá mở giới hạn sức mạnh ở Quốc Vương

- [ ] **Đã triển khai, chờ kiểm thử client (28/12/2026):** `OpenPowerService.buySpeedOpen` thu 500 triệu vàng qua `ShopCostPayment`, nhãn nút và đơn vị bị trừ đã khớp; `testSpeedOpenPowerPayment` đạt, xem [plan P2-17, P2-18](docs/plans/P2-17-P2-18-muc-tieu-quai-gia-quoc-vuong.md).
- **Đạt khi** đơn vị hiển thị và đơn vị bị trừ trùng nhau, thiếu tiền không đổi gì.

## Thứ tự triển khai và nghiệm thu

### Các thay đổi nên làm trước

| Thứ tự | Phạm vi của một lần thay đổi                                                                                      | Bằng chứng cần có                                                                 |
| ------ | ----------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------- |
| 1      | Dựng môi trường thử, bản phục hồi và dữ liệu mẫu. Tạo công tắc tạm dừng các thao tác có nguy cơ làm mất tài sản   | Kết quả build gốc, báo cáo phục hồi, ảnh chụp số dư và trạng thái mẫu             |
| 2      | P0-01, P0-02 và P0-04. Chuẩn bị chuyển đổi tài khoản P0-03 cùng hệ thống web                                      | Ma trận quyền người thường, quản trị viên, người mất quyền và tài khoản bị khóa   |
| 3      | P1-01, P1-02 rồi P0-05, P0-06. Thử đầu tiên trên luồng nhận thành tích P0-07                                      | Một lần nhận duy nhất, khớp DB sau đăng nhập lại và sau lỗi giả lập               |
| 4      | P0-08 đến 11 và P0-17. Sau đó dùng chung cách lưu cho giao dịch P0-12, ký gửi P0-13, chuyển ruby P0-14            | Bảng đối chiếu từng ví, túi và đơn trước/sau. Kết quả hai người cùng xác nhận     |
| 5      | P0-15, P0-16, P0-18, P0-19. Kiểm tra lại các trường hợp đặc biệt                                                  | Tổng phí trận, hoàn cây đậu, số người nhận đồ và phạm vi NPC đúng luật            |
| 6      | P1-03 đến 10. Làm P2-03 cùng P1-10. Không đồng thời đổi lịch cập nhật và công thức chỉ số trong một lần phát hành | Số lần cập nhật, luồng, hàng đợi, lỗi DB, thời gian chờ và kết quả đóng máy       |
| 7      | Hoàn thiện P2 theo nhóm, ưu tiên P2-01, 02 và 04 trước khi mở lại các tính năng liên quan                         | Kết quả chơi thử, ảnh giao diện, dữ liệu sau khi vào lại và danh sách mục còn tắt |

### Các quyết định cần chốt trước khi bật tính năng

| Chủ đề                     | Đề xuất trong thời gian chờ                                                                                                                | Điều cần xác nhận                                                                         |
| -------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------- |
| Tài khoản                  | Dựng thử chuyển đổi trên bản sao, giữ đường khôi phục bằng bản hỗ trợ hash                                                                 | Web, ứng dụng quản trị và máy chủ nào đang ghi chung bảng tài khoản                       |
| Quà tân thủ                | Giữ quy tắc [Ông Gohan](src/npc/list/OngGohan.java#L49) tách khỏi lỗi thành tích. Ghi riêng nguồn ngọc này trong đối soát                  | Mốc 20 triệu là trần số dư, hạn mức nhận trọn đời hay quà chỉ dành cho môi trường thử     |
| Thách đấu                  | Dùng mô hình giữ cược và quyết toán một lần ở P0-15 cho bài thử                                                                            | Phí, cách làm tròn, xử lý hòa, bỏ chạy, mất kết nối và trần ví                            |
| Thiên Sứ và gọi rồng       | Chưa mở nhánh có thể tiêu sai nguyên liệu. Cho xem lại điều ước nếu nội dung không hợp lệ; điều ước vàng trang 1 tăng sang +10 tỷ cộng dồn | Công thức chuẩn Thiên Sứ, mức bộ 2/3 sao, quy định khi triệu hồi hết giờ                  |
| Đệ, danh hiệu và vòng quay | Giữ nguyên dữ liệu đã có. Tạo bảng so sánh chỉ số, bảng quà trước/sau                                                                      | Mức cộng từng loại, loại danh hiệu có chỉ số, ngọc và vé có dùng cùng bảng VIP hay không  |
| Lịch và nội dung           | Hiện rõ đơn vị thời gian bảo trì. Tắt nội dung chưa có lịch hoặc công thức                                                                 | Thời gian báo trước, sự kiện theo mùa, NPC ngoại lệ, tính năng dở dang nào cần phát triển |

### Bộ kiểm thử phát hành

Các ngưỡng hiệu năng dưới đây là mục tiêu ban đầu trên máy thử. Chốt lại bằng kết quả đợt 0 và tải thực tế. Kiểm tra tài sản và tính toàn vẹn dữ liệu luôn yêu cầu không có sai lệch chưa giải thích.

| Mã thử | Kịch bản                                                                                                                                                 | Kết quả yêu cầu                                                                                                                                                   |
| ------ | -------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| T01    | Build sạch Java 17, cài mới, nâng cấp DB cũ, nạp tài nguyên, khởi động lại                                                                               | Khởi động thành công, không lỗi nạp dữ liệu bị bỏ qua. Kiểm kê số bản ghi trước/sau                                                                               |
| T02    | Người thường, quản trị, tài khoản khóa, thu hồi quyền, đổi mật khẩu                                                                                      | Đúng ma trận quyền. Không in bí mật, không mất khả năng đăng nhập hợp lệ                                                                                          |
| T03    | Từng thao tác với số dư thiếu, vừa đủ, sát trần, túi đầy và lỗi DB                                                                                       | Bị từ chối thì mọi tài sản giữ nguyên. Thành công đúng số lượng, phí và chủ sở hữu                                                                                |
| T04    | Trong bài thử dịch vụ nội bộ, cho hai tác vụ cùng bắt đầu ở bước chốt. Lặp 100 lần cho từng nhóm giao dịch, ký gửi, nhận thưởng, nhặt đồ và tặng ngọc    | Không nhân đôi, mất đồ, âm tiền, kẹt khóa hay báo thành công sai. Số lần chốt theo đúng quy tắc từng nghiệp vụ                                                    |
| T05    | Giả lập lỗi trước và sau xác nhận DB, thoát đột ngột trên máy thử, đăng nhập lại                                                                         | Trạng thái đầy đủ trước hoặc sau giao dịch. Không ghi đè bằng dữ liệu cũ, không tự cấp lại                                                                        |
| T06    | Dữ liệu cũ, mảng thiếu trường, dữ liệu lịch sử nhiều định dạng, hai vòng lưu và đọc                                                                      | Không tự đặt lại tiến độ, không mất trường hợp lệ. Bản lỗi được ghi nhận để phục hồi                                                                              |
| T07    | Chạy cùng kịch bản đăng nhập, đổi map, đánh quái, giao dịch, giải đấu và thoát. Tăng lần lượt 10, 50, 100 phiên rồi đến mục tiêu nếu máy thử đủ khả năng | Duy trì đúng nhịp. Đề xuất p95 thời gian xử lý một vòng map dưới 1.000 ms, boss dưới 150 ms, không tính thời gian ngủ. Không có lần chờ DB hết hạn ở tải mục tiêu |
| T08    | Chạy ổn định 2 giờ tại mức tải đạt T07, sau đó ngừng tải 10 phút. So luồng, bộ nhớ sau thu gom, hàng đợi, kết nối và số phiên                            | Không có xu hướng tăng liên tục hoặc tài nguyên bị giữ bởi phiên đã thoát. Ghi rõ số phiên cao nhất đã kiểm chứng                                                 |
| T09    | Chơi thử các phiên bản client đang hỗ trợ, đặc biệt quanh các mốc 216, 222, 231 nếu có, với zoom x1–x4                                                   | Đăng nhập, tải ảnh, chuyển map, giao dịch, trang bị, pet, ước, chế tạo và giải đấu đúng. Ghi rõ tổ hợp nào chưa thử                                               |
| T10    | Bảo trì khi có người online, DB chậm, khởi động lại và diễn tập quay lui                                                                                 | Bảo trì đúng thời gian, không mất giao dịch đã chốt, đối soát trước/sau đạt yêu cầu                                                                               |

**Cách đối soát.** Với giao dịch trực tiếp, tổng của từng loại tài sản giữa hai người phải được bảo toàn. Với ký gửi, tính cả hàng còn trên sàn, tiền chờ lĩnh và phí đã thu. Với chế tạo hoặc thưởng, so với định mức của công thức và số lần đã chốt. Khi so vật phẩm, tính cả option, hạn dùng và số lượng. Không chỉ đếm số ô túi.

### Chuyển đổi dữ liệu, phát hành và quay lui

1. **Trước khi nâng cấp**, lưu bản JAR, cấu hình, schema, dữ liệu và mốc giao dịch đồng bộ. Chuẩn bị tập lệnh chuyển đổi riêng theo phiên bản, có chế độ báo cáo trước, chạy lại được và thống kê bản ghi bị bỏ qua. Bản SQL cài mới phải khớp cấu trúc sau nâng cấp.
2. **Thêm cấu trúc tương thích trước**, gồm nơi lưu hash, phiên bản dữ liệu tài sản, mã giao dịch và trạng thái ký gửi nếu dùng thiết kế đề xuất. Phát hành bộ đọc tương thích dữ liệu cũ và mới trước khi chuyển ghi. Thử chuyển dữ liệu theo lô trên bản sao, so sánh với mốc ban đầu. Tách bước thay schema khỏi giao dịch ghi tài sản.
3. **Mở theo nhóm chức năng** trên máy thử rồi trong đợt vận hành có giám sát. Với cùng cơ sở dữ liệu, tránh chạy đồng thời hai bản có quy tắc ghi tài sản khác nhau. Sau từng nhóm, đối chiếu số dư và lịch sử trước khi mở nhóm kế tiếp.
4. **Dừng phát hành** khi có sai quyền, sai số dư, cấp trùng, mất dữ liệu, lỗi chuyển đổi chưa rõ nguyên nhân hoặc máy chủ không lưu xong khi bảo trì. Tạm đóng đúng luồng lỗi, giữ nhật ký, mã giao dịch và bản chụp hiện tại để xác định phạm vi.
5. **Quay lui có kiểm soát.** Dùng bản tương thích với schema và hash hiện tại hoặc sửa tiếp nếu bản cũ không đọc được. Tránh chạy lại bản có cơ chế xóa bảng ký gửi khi đóng. Nếu cần phục hồi, dựng bản sao tách biệt, đối chiếu giao dịch phát sinh sau mốc sao lưu rồi mới khôi phục phần bị ảnh hưởng. Không phục hồi đè toàn bộ DB đang có giao dịch mới.
6. **Kết thúc từng đợt**, lưu phiên bản mã, thay đổi schema, mã thử đã chạy, kết quả, chỉ số trước/sau, chức năng còn tắt và cách khôi phục. Chỉ dọn cột cũ sau khi tất cả bên dùng DB đã chuyển đổi và bản phục hồi được kiểm chứng.

### Phạm vi đã kiểm tra khi lập kế hoạch

Đã đọc báo cáo, đối chiếu các vị trí liên quan trong mã, schema, cấu hình và tài nguyên. Đã kiểm tra cú pháp 6 chuỗi quà và thử bộ phân tích JSON đi kèm. Chưa chạy server, chưa kết nối DB đang dùng, chưa kiểm thử client, chưa đo tải và chưa thực hiện bất kỳ chuyển đổi dữ liệu nào. Các ô công việc đang để trống để phân biệt kế hoạch với kết quả sửa thực tế.
