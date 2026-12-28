# Nhật ký thay đổi

Mỗi lượt làm việc có một mục, mới nhất ở trên. Xem [quy trình và mẫu ghi](docs/README.md). Hai mục đầu tiên theo thời gian được tổng hợp lại từ [kế hoạch P0–P2](KE_HOACH_FIX_P0_P1_P2.md) và các thay đổi trong mã.

## Chưa phát hành

### 28/12/2026 · P2-08 · Vá NPE khi đệ đã giải phóng mà vẫn tính KI · Chờ kiểm thử client

- Rà lại bản sửa `P2-08` phát hiện khối thưởng KI mới đọc `pet.master.fusion` mà chỉ kiểm tra `isPet`. `Pet.dispose()` đặt `master = null` và `Pet.unFusion()` gọi `Service.gI().point(master)`, nên đường này có thể ném `NullPointerException`. Thêm kiểm tra `master != null` trước khi đọc `fusion`. Không đổi công thức và không ảnh hưởng đệ đang hoạt động bình thường.
- `test/run-tests.ps1`: `PASS: 4961 assertions`, bỏ qua symlink trên Windows. Chưa tái hiện được đường NPE trên client nên đây là phòng ngừa theo mã, không phải ca đã thấy lỗi thực tế.
- [Kế hoạch P2-08](docs/plans/P2-08-chi-so-de-tu.md)

### 28/12/2026 · P1-11 · Lưu định kỳ nhân vật đang online · Chờ kiểm thử server/DB thật

- Thêm [AutoSaveService](src/server/AutoSaveService.java): mỗi giây xếp lưu tối đa 5 người đến hạn, chu kỳ đọc từ `server.autosave.seconds` (mặc định 300, `0` là tắt, dưới 60 nâng lên 60), thử lại sau 30 giây khi lỗi, tự dừng khi bảo trì.
- Tác vụ chạy trên luồng gói tin của chính người chơi qua [InternalTaskMessage](src/network/InternalTaskMessage.java) nên túi và rương không đổi giữa chừng; tác vụ lỗi không làm chết vòng xử lý gói tin.
- [PlayerDAO.tryAutoSave](src/database/PlayerDAO.java) chỉ giữ `saveLock`, không giữ monitor `Player` nên combat không bị đứng. `resolveSavePosition` lưu người online về nhà, người đã thoát giữ map lúc thoát; map phó bản và Sao Đen vẫn đưa về nhà. Sửa thêm lỗi cũ: `getMapCanJoin` trả null khi khu đầy từng bị hiểu nhầm là map bị cấm.
- Gán `mapIdBeforeLogout` và mốc lưu khi nạp nhân vật. Lưu ngay cả hai bên sau cược OTT, thách đấu và cho đậu.
- `test/run-tests.ps1`: `PASS: 4961 assertions` (thêm `testAutoSaveScheduling`, `testSavePositionResolution`, `testInternalTaskMessage`), bỏ qua symlink trên Windows. `build.bat` trong bản sao tạm đạt, JAR 1.585.838 byte. Chưa diễn tập sập nguồn trên DB thử và chưa đo tải.
- [Kế hoạch P1-11](docs/plans/P1-11-luu-dinh-ky-nhan-vat.md) · [Hướng dẫn lưu định kỳ](docs/luu-dinh-ky.md)

### 28/12/2026 · P2-17, P2-18, P2-08 · Mục tiêu boss lớn, giá Quốc Vương và chỉ số đệ tử · Chờ kiểm thử client

- **P2-17:** `Mob.getPlayerCanAttack` không còn dùng `|| isBigBoss()` để bỏ qua toàn bộ điều kiện lọc. Robot Bảo Vệ và Vua Bạch Tuộc chỉ giữ tầm đánh không giới hạn, không chọn người đã chết, người vô hình, người có vệ tinh phòng thủ hay đệ kiểng. Quái thường giữ nguyên hành vi.
- **P2-18:** thêm `OpenPowerService.buySpeedOpen`, thu 500 triệu **vàng** qua `ShopCostPayment` cho cả bản thân và đệ; nhãn nút của đệ sửa từ ngọc sang vàng. Nhánh xác nhận của đệ kiểm tra `pet == null` thay vì lỗi.
- **P2-08 (ba lỗi đầu):** `NPoint.setMpMax` tính trên `mpMax` đang dựng nên KI hợp thể không còn tăng dần (8.000 → 9.800 → 9.800…), đưa khối thưởng Mabư ra khỏi điều kiện set World Cup; bỏ khối cộng trùng +20% trong `setDame` nên đệ Black Goku hợp thể còn +40%, khớp HP và KI; `PetService.createNewPet` chọn đúng bảng chỉ số gốc (Mabư 50–120, Beerus/Black/Rose 70–140). Đệ đã lưu giữ nguyên chỉ số gốc.
- **Cảnh báo cân bằng:** người đang có KI hợp thể bị thổi phồng sẽ thấy KI **giảm** về đúng mức; đệ Black Goku hợp thể yếu hơn; đệ Mabư tạo mới yếu hơn, đệ Beerus/Black/Rose tạo mới mạnh hơn.
- `test/run-tests.ps1`: `PASS: 4923 assertions` (thêm `testBigBossTargetFilter`, `testSpeedOpenPowerPayment`, `testDiscipleStatFormulas`), bỏ qua symlink trên Windows. `build.bat` trong bản sao tạm đạt, JAR 1.580.664 byte. Chưa thử trên client.
- [Plan P2-17, P2-18](docs/plans/P2-17-P2-18-muc-tieu-quai-gia-quoc-vuong.md) · [Plan P2-08](docs/plans/P2-08-chi-so-de-tu.md)

### 28/12/2026 · P0-20 · Đổi VND lấy Thỏi vàng trong một giao dịch · Chờ kiểm thử client/DB thật

- Thêm [VndExchange](src/services/func/VndExchange.java): tính túi trước, trừ `account.vnd` bằng câu lệnh có điều kiện số dư, ghi túi trong cùng giao dịch, RAM chỉ đổi sau commit. Số tiền phải từ 10.000đ đến 500.000đ và là bội của 1.000đ; số lẻ bị từ chối thay vì trừ đủ mà nhận thiếu. Lỗi DB không xác định được thì chặn lần lưu kế tiếp và ngắt phiên để đăng nhập lại.
- Thêm `Player.saveLock` dùng chung cho `tryUpdatePlayer`, `VndExchange` và `Trade`, tránh ghi đè túi giữa hai luồng. Xóa `PlayerDAO.subvnd`. Nhánh đổi tiền trong [Input](src/services/func/Input.java) báo đúng từng lỗi và chỉ gửi lại túi khi thành công.
- `test/run-tests.ps1`: `PASS: 4868 assertions` (thêm `testVndExchange`, 42 assertion), bỏ qua symlink trên Windows. `build.bat` trong bản sao tạm đạt, JAR 1.578.660 byte. Chưa thử client, DB thật hay ca đổi VND xen giữa lúc chốt giao dịch.
- [Kế hoạch P0-20](docs/plans/P0-20-doi-vnd-thoi-vang.md) · [Hướng dẫn đổi VND](docs/doi-vnd.md)

### 28/12/2026 · P0-20, P1-11, P2-08, P2-17, P2-18 · Lập plan sửa lỗi lưu, đổi VND và chỉ số · Đã lập kế hoạch

- Lập plan cho: đổi VND lấy Thỏi vàng, lưu định kỳ, chỉ số đệ tử, mục tiêu boss lớn và giá ở Quốc Vương. Thêm bốn mã mới vào kế hoạch P0–P2. Chưa sửa mã, test, cấu hình hay SQL.
- Chỉ đọc mã và đổi tài liệu nên không chạy lại suite; kết quả gần nhất trong ngày là `PASS: 4826 assertions`.
- Đã chốt: từ chối số tiền không chẵn 1.000đ; lưu mỗi 300 giây; đệ Black Goku hợp thể +40% sức đánh; chỉ số gốc đệ mới Mabư 50–120, Beerus/Black/Rose 70–140; Quốc Vương thu 500 triệu vàng. Thứ tự làm: `P0-20`, `P2-17`/`P2-18`, `P2-08`, `P1-11`.
- [P0-20](docs/plans/P0-20-doi-vnd-thoi-vang.md) · [P1-11](docs/plans/P1-11-luu-dinh-ky-nhan-vat.md) · [P2-08](docs/plans/P2-08-chi-so-de-tu.md) · [P2-17, P2-18](docs/plans/P2-17-P2-18-muc-tieu-quai-gia-quoc-vuong.md)

### 28/12/2026 · DOC-02 · Đọc lại và tổng hợp hiện trạng dự án · Chỉ đọc, không đổi mã

- Rà khởi động, mạng, lưu dữ liệu, gameplay, kinh tế, NPC, quản trị, schema và test trên `main` (`61d55090`). Không sửa mã, test, cấu hình hay SQL nên không lập plan riêng.
- `test/run-tests.ps1` đạt `PASS: 4826 assertions` (JDK 21.0.11, `--release 17`; bỏ qua kiểm tra symlink trên Windows). Không chạy build, server, DB hoặc client.
- Ghi nhận thêm một số rủi ro chưa có mã task, chủ yếu ở lưu dữ liệu và đổi tiền nạp. Chi tiết đã trả lời trong cuộc trò chuyện; bước tiếp là chốt mã task và lập plan trong [kế hoạch P0–P2](KE_HOACH_FIX_P0_P1_P2.md).

### 19/12/2026 · DETU-01 · Dời Santa lên mặt đường Mỏ Đá 185 · Chờ kiểm thử V231

- Dời Santa từ (120,192) tới (300,168) và điểm vào từ (48,192) tới (348,168). Có thể bấm **Về Santa** ngay khi đến. Giữ nguyên 17 quái, yêu cầu sức mạnh, tỉ lệ rơi và các map khác. Server mới nhận cấu hình mặc định cũ mà không cần ghi DB.
- `PASS: 4826 assertions` (Windows bỏ qua symlink), 8 ca SQL bảng tạm, build Java 17 và 7 ca chạy lại trên JAR đạt. Chưa dừng máy chủ hay thử trực tiếp V231. Xem [cách vào lại mỏ](docs/mo-da.md) và [kế hoạch DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 18/12/2026 · DETU-01 · Cân chân đứng và sửa cách đệ VIP dùng chiêu khi farm · Chờ kiểm thử V231

- Chỉnh riêng chân 16111: hạ đáy quần, nối giáp gối và căn hai đế giày. [Dáng đứng hai hướng](docs/assets/de-tu-lan-sam/loi-giap/dung.png).
- **Đổi hành vi AI VIP:** khi đánh quái ở Tấn công/Bảo vệ, bắn Kame từ xa thay vì chạy sát trước khi bắn, xen kẽ đấm/chưởng khi ở gần. Chỉ dùng hỗ trợ khi có mục tiêu, kiểm tra tầm Thái Dương. Giữ mốc, KI, thời gian hồi và sát thương.
- Test đạt `PASS: 4782 assertions` (bỏ qua symlink trên Windows), build Java 17 đạt, thử lặp AI trên JAR và rà 136 ảnh ghép. Chưa khởi động lại server hoặc thử client. Xem [cách cập nhật ảnh và thử chiêu](docs/assets/de-tu-lan-sam/loi-giap/README.md) và [kế hoạch DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 18/12/2026 · DETU-01 · Đóng gói thay đổi bảng đệ tử và mốc mở chiêu · Chờ kiểm thử V231

- Gom bản sửa chân dung, bảng kỹ năng, mốc sức mạnh, test và JAR vào cùng nhánh. Đã đối chiếu mã nguồn, JAR, PNG với bản đã thử và kiểm tra diff; không chạy lại suite trong lượt commit. Còn xác nhận trên V231 theo [kế hoạch DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 18/12/2026 · DETU-01 · Đệ VIP farm sức mạnh để mở chiêu · Chờ kiểm thử V231

- **Đổi luật:** chỉ có Dragon lúc mới nhận; Kamejoko mở ở 150 triệu, Thái Dương Hạ San 1,5 tỷ, Biến hình 20 tỷ, Khiên năng lượng 40 tỷ sức mạnh của đệ. Ô khóa hiện dấu hỏi kèm yêu cầu. Áp dụng cả đệ cũ, giữ cấp chiêu đã nâng và không trừ sách khi chưa đủ sức mạnh. Đổi chiêu cố định không mất lượt ước.
- Ảnh người dùng xác nhận bảng đã hiện đủ 5 hàng trước khi đổi luật. Bộ test bản mới đạt `PASS: 4718 assertions` (bỏ qua symlink trên Windows), build Java 17 và 7 ca trực tiếp trên JAR đạt. Cần khởi động lại và thử farm, mở bảng, đăng nhập lại trên V231. [Cách kiểm tra](docs/assets/de-tu-lan-sam/loi-giap/README.md) · [Kế hoạch DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 18/12/2026 · DETU-01 · Sửa trang chỉ số và kỹ năng đệ tử · Chờ kiểm thử V231

- Bổ sung [chân dung Lôi Giáp](data/icon/x4/16124.png) cho đầu 1689 khi DB chưa cấu hình. Gói -107/2 gửi đúng 5 ô VIP (gồm Khiên năng lượng) hoặc 4 ô thường, không gửi ô dự phòng và không thay đổi dữ liệu lưu.
- Hai ca hồi quy bắt lỗi trên bản cũ. Bộ test đạt `PASS: 4215 assertions` (bỏ qua symlink trên Windows). Build Java 17 và kiểm tra trực tiếp gói tin trên JAR đạt. Chưa thử trên client sau sửa; cần [khởi động lại và đăng nhập lại](docs/assets/de-tu-lan-sam/loi-giap/README.md). Xem [kế hoạch DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 18/12/2026 · DETU-01 · Khoanh vùng lỗi bảng Đệ tử trống · Đang làm

- Ảnh client đã có Lôi Giáp trên bản đồ. Kiểm tra chỉ đọc cho thấy bảng chân dung thiếu đầu VIP và gói kỹ năng khai báo 4 nhưng ghi 7 ô. Lượt phân tích chưa sửa mã hoặc chạy test; bước kế tiếp là tái hiện bằng gói tin theo [kế hoạch DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 18/12/2026 · DETU-01 · Lôi Giáp không cổ, sửa khe dưới cằm · Chờ kiểm thử V231

- Bỏ dải da trên cả hai ảnh đầu. Chỉnh 16 thân giáp theo đường hàm và dùng 13 khung chân mới. [Hai nhịp đứng](docs/assets/de-tu-lan-sam/loi-giap/dung.png) và [các tư thế](docs/assets/de-tu-lan-sam/loi-giap/tu-the.png) chỉ dùng bộ mới, không chèn áo cũ ở ô đầu.
- Chạy lại script hai lần cho kết quả giống nhau. Đạt 68 tổ hợp tư thế và zoom, bắt lại lỗi khi thử thay đầu hoặc thân cũ. Bộ test đạt `PASS: 4010 assertions` (bỏ qua symlink trên Windows); `build.bat` trong bản sao đạt Java 17.
- Giữ ID 16093–16123 và bảng ghép v15. Chưa khởi động lại máy chủ hoặc thử trên V231. Xem [hướng dẫn làm mới ảnh](docs/assets/de-tu-lan-sam/loi-giap/README.md) và [kế hoạch DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 17/12/2026 · DETU-01 · Đối chiếu ảnh đứng v15 và đề xuất sửa cổ áo · Chờ kiểm thử

- Ảnh quay trái khớp ba mảnh đứng v15. Hai nhịp đứng mô phỏng x2 lộ 12 và 26 pixel cổ. Thử hạ cả hai khung đầu một đơn vị làm áo chạm vùng mặt ở 15/17 tư thế x4, nên ưu tiên sửa viền áo và bóng dưới cằm.
- [Ảnh gốc và mẫu vẽ thử](docs/assets/de-tu-lan-sam/lan-sam-v15-goi-y-co-ao.png) chỉ khác 85 pixel ở vùng cổ. Chưa đổi game, không chạy test Java, build hay client. Còn duyệt mẫu và kiểm tra chuyển động theo [kế hoạch DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 17/12/2026 · DETU-01 · Thu gọn tỉ lệ đệ tử ngang chuẩn Rose 553 và bỏ cổ dài (v15) · Chờ kiểm thử

- Ảnh chụp V231 so sánh trực tiếp đệ tử Lân Sấm `v14` với nhân vật màu hồng (`553/551/552`, `5173=88×96`, `5143=84×56`, `5159=72×56`) cho thấy `v14` to cao hơn tới `16 px` ở `x2` (`104 px` vs `88 px`) và lộ cổ dài trên cổ áo.
- Cập nhật `prepare_lan_sam_icons.ps1` thu gọn trực tiếp một bước NearestNeighbor bộ 31 icon sang dải ID mới `16093–16123` về đúng tỉ lệ NRO: đầu `16093–16094` (`96×112`, chỉ giữ tab cổ ngắn lồng sau áo, không lộ cổ dài), thân `16095–16110` (`104×88`, giữ vai vạm vỡ ôm gọn hai bên hàm và mở V-collar rõ mặt, riêng `b3` mở thoáng bên phải), chân `16111–16123` (`120×72`, tỉ lệ `0.84×0.90` và cân `dx=+4` đạt cân tâm bóng ở cả `x1–x4`). Đồng thời cập nhật `nro.sql`, `sql/detu_vip_lan_sam_parts*.sql`, nâng `DataGame.vsData` lên `15` và siết trần chiều cao đứng `<= 46*zoom` trong `DisciplePoseTest`.
- Kiểm tra DB `nroblackgoku` (áp lặp `v14 -> v15`, rollback, reapply 2 lần) cùng bảng tạm (cài trống, `v12 -> v15 -> rollback`, giữ hàng tùy chỉnh), gói `-87` từ `dist/NgocRongOnline.jar` (`vsData=15`, `72.534` byte SHA-256 `04F5BC83...`), `.\build.bat`, `git diff --check` và `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1` (`PASS: 4010 assertions`; symlink check bỏ qua trên Windows, log persistence là ca mô phỏng). Xem [ảnh đối chiếu v14–v15](docs/assets/de-tu-lan-sam/lan-sam-v14-v15.png) và [kế hoạch DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 17/12/2026 · DETU-01 · Sửa cổ áo V231 che cằm đệ tử Vô Cực Hắc Thần (v14) · Chờ kiểm thử

- Ảnh chụp V231 khi bật `v13` cho thấy client vẽ theo thứ tự `legs -> head -> body` (`body` đè lên `head`), khiến phần vòm cổ áo cao ở `16033–16048` đè che mất cằm, miệng và phần vệt sét vàng của đầu `16031–16032` (không có cổ và đang đặt thấp `-17/-18`).
- Cập nhật `prepare_lan_sam_icons.ps1` dựng dải icon hoàn toàn mới `16062–16092` để vượt qua cache `2Small16031..16056` của V231: thêm vùng cổ đổ bóng dưới cằm cho 2 frame đầu (`16062–16063`), mở cổ áo chữ V gọn trên 16 frame thân (`16064–16079`, tách rõ vùng vạt phải `x >= 60` cho `16072` và giữ nguyên hào quang/khiên `16077–16078`), giữ nguyên 13 frame chân (`16080–16092`); nâng vị trí đầu ngang chuẩn `Rose` (`-21/-22`), chỉnh nhẹ `b8/b13/b14` trong `nro.sql` và migration `sql/detu_vip_lan_sam_parts*.sql`, đồng thời nâng `DataGame.vsData` lên `14`.
- Bộ test `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1` đạt `PASS: 4010 assertions` (symlink check bỏ qua trên Windows; lỗi JDBC/persistence trong log là ca mô phỏng), kèm `DisciplePoseTest` siết `0` pixel che mặt ở cả `17 × 4 = 68` tổ hợp zoom `1–4` và test hồi quy bắt lỗi `v13`. `.\build.bat` đóng gói `dist/NgocRongOnline.jar` Java 17 thành công; DB `nroblackgoku` và bảng tạm kiểm thử đã xác minh cài lặp, rollback, reapply, giữ hàng tùy chỉnh và gói `-87` từ JAR (`vsData=14`, `part` `72.534` byte SHA-256 `4AE142A2...`). Xem [ảnh đối chiếu v13–v14](docs/assets/de-tu-lan-sam/lan-sam-v13-v14.png) và [kế hoạch DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 16/12/2026 · DETU-01 · Căn khớp đệ tử theo tư thế đứng V231 · Chờ kiểm thử

- Cache x2 trùng dữ liệu v12 nhưng hình vẫn hở cổ và lệch chân. Bản v13 đổi ô đứng sang thân 16037 và chân 16049, căn từng khung theo vùng ảnh nhìn thấy và tăng phiên bản dữ liệu để client tải bảng ghép mới.
- DB `nroblackgoku` đã cập nhật ba dòng và đối chiếu sau khi kết nối lại. Thử cài mới, nâng cấp, lặp, quay lui và giữ tùy chỉnh trên bảng tạm. Đã kiểm tra gói -87 từ JAR và 16 ảnh x2 trong cache.
- Bộ test đạt `PASS: 4010 assertions` cùng 68 phép ghép tư thế theo mức zoom trong `DisciplePoseTest`. Bỏ qua symlink do quyền Windows. Build Java 17 và `git diff --check` đạt. Còn kiểm tra đứng, chạy và đánh sau khi khởi động lại server và game. Xem [ảnh mô phỏng](docs/assets/de-tu-lan-sam/lan-sam-v12-v13.png) và [hướng dẫn v13](docs/plans/DETU-01-de-tu-vip.md#vận-hành-bản-v13).

### 16/12/2026 · DETU-01 · Căn lại pivot đệ tử theo ảnh client · Chờ xác nhận client

- Ảnh sau bản v11 xác nhận icon mới đã nạp nhưng đầu/thân/chân vẫn nhìn lệch. Nguyên nhân là lần trước tăng kích thước PNG nhưng giữ nguyên offsets của Rose.
- Căn offsets part `1689–1691`: đầu dịch phải 2/xuống 4, thân xuống 2, chân dịch trái 2; tăng `DataGame.vsData` lên `12`, giữ nguyên icon IDs/PNG. JDBC migration chạy hai lần, rollback về snapshot rỗng, reapply hai lần đều đạt.
- `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1`: `PASS: 4021 assertions`; symlink traversal bỏ qua trên Windows, lỗi JDBC/persistence trong log là ca mô phỏng. `build.bat`: thành công, Java 17; `git diff --check`: exit 0 (chỉ cảnh báo LF/CRLF). Cần restart server/client bản v12 để xác nhận mối nối thực tế. Xem [plan DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 16/12/2026 · DETU-01 · Sửa thân/chân đệ tử bị tách · Chờ xác nhận client

- Ảnh client cho thấy đầu Lân Sấm lớn nhưng thân/chân nhỏ và nhìn rời. Tăng frame thân `88×88`→`112×112`, chân `108×64`→`144×88`; giữ đầu `112×132`. Tạo icon mới `16031–16061` để tránh ảnh cũ trong cache và tăng `DataGame.vsData` lên `11`.
- Cập nhật part rows `1689–1691`, seed/migration/rollback và test packet PNG. DB `nroblackgoku`: migration chạy lặp, rollback về trạng thái rỗng đã lưu, reapply lặp vẫn còn đúng 3 mapping mới. Không sửa pet/skill hay protocol ngoài version part.
- `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1`: `PASS: 4015 assertions`; symlink traversal bỏ qua trên Windows, lỗi JDBC/persistence trong log là ca mô phỏng. `build.bat`: thành công, Java 17; `git diff --check`: exit 0, chỉ cảnh báo chuẩn hóa LF/CRLF. Asset sheet và preview ghép đã rà. Cần restart server/client để xác nhận render thực tế. Xem [plan DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 16/12/2026 · DETU-01 · Chia trang menu đệ tử bị trống · Chờ xác nhận client

- Ảnh client cho thấy khung menu mở nhưng không có chữ/nút. Menu admin tự cấp đang gửi 7 lựa chọn, menu cấp mục tiêu gửi 8; client V231 đóng gói và assembly bị obfuscate nên giới hạn hiển thị chưa xác minh trực tiếp.
- Chia menu thành trang tối đa 6 lựa chọn: trang đầu bốn loại đệ phổ biến + Xem thêm + Đóng; trang phụ có Rose/VIP và Quay lại/Đóng; menu mục tiêu có thêm Trứng Mabư. Giữ đúng người chơi mục tiêu khi chuyển trang.
- Test suite đạt PASS 4011 assertions; symlink traversal bị bỏ qua trên Windows, lỗi JDBC/persistence là log mô phỏng. Build Java 17 thành công, JAR mới ở dist/NgocRongOnline.jar. Cần restart server, mở lại menu và xác nhận panel client có chữ/nút. Xem plan DETU-01.

### 16/12/2026 · DETU-01 · Thêm đệ VIP vào menu admin · Chờ xác nhận client

- Rà toàn bộ cấu hình đệ Vô Cực Hắc Thần: type 5, tên/part, 5 kỹ năng, chỉ số combat, AI Khiên, bonus hợp thể, thưởng TN/SM và lưu/nạp qua PlayerDAO/NTTSqlFetcher. Backend đã đủ; thiếu lựa chọn pet type 5 trong hai menu admin.
- Bổ sung Vô Cực Hắc Thần ở index 5 trong menu admin tự cấp và menu cấp cho người chơi. Menu cấp mục tiêu giữ Trứng Mabư ở index 6, Đóng ở index 7; menu tự cấp Đóng ở index 6. Thêm test chặn user thường và kiểm tra đầy đủ pet khi admin cấp.
- powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1: PASS 3984 assertions; symlink traversal bị bỏ qua trên Windows, các cảnh báo javac và lỗi JDBC/persistence là ca mô phỏng trong suite. build.bat: thành công, Java 17. Chưa restart server/client để thử render thực tế. Xem [plan DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 16/12/2026 · DETU-01 · Buộc client V231 tải lại part · Chờ xác nhận client

- Xác nhận client Vũ Đăng V231 ở Downloads có cache `Data Game\NR_part`; SHA-256 của cache trùng file `data/update_data/part` cũ trên server, dù DB part đã đổi. Luồng server gửi version qua `DataGame.sendVersionGame`, dữ liệu part khi client gọi `-87`, và PNG icon theo ID khi gọi `-67`.
- Tăng `DataGame.vsData` từ `9` lên `10` để client nhận ra phiên bản khác. Không cần vá `.exe` hay sửa cache bằng tay; sau khi chạy JAR mới, `Manager.loadDatabase` sẽ dựng file part từ DB và client tải lại.
- `test/run-tests.ps1`: lần cuối `PASS: 3941 assertions`; symlink test bỏ qua trên Windows, lỗi persistence trong log là ca mô phỏng. `build.bat`: thành công, Java 17. Còn chờ khởi động JAR mới và đăng nhập V231 để xác nhận `NR_part` đổi và sprite render. Xem [plan DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 16/12/2026 · DETU-01 · Bổ sung đủ frame x4 cho Lân Sấm · Chờ kiểm thử client

- Sửa thiếu khung ảnh: thay 3 PNG tĩnh lặp lại bằng 31 frame riêng theo cấu trúc Rose trong `data/icon/x4`: đầu `16000–16001`, thân `16002–16017`, chân `16018–16030`. Script `scripts/prepare_lan_sam_icons.ps1` cắt atlas, giữ nền trong suốt và đúng kích thước x4; tạo sheet rà tại [lan-sam-x4-frames-review.png](docs/assets/de-tu-lan-sam/lan-sam-x4-frames-review.png). Part `1689–1691` giữ pivot/offset gốc và sentinel trống.
- Cập nhật seed `nro.sql`, migration/rollback SQL; DB `nroblackgoku` đã chạy migration hai lần, rollback rồi áp dụng lại hai lần. JDBC xác nhận 3 part đúng JSON từng frame, slot lần lượt 3/17/14 và không có hàng sai.
- `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1`: lần chạy cuối `PASS: 3937 assertions`; symlink test bị bỏ qua trên tài khoản Windows, các lỗi persistence trong log là ca mô phỏng. `build.bat`: thành công, Java 17. `git diff --check`: exit 0, chỉ cảnh báo Git chuẩn hóa LF/CRLF. Chưa restart server/client nên chưa xác nhận render thật. Xem [plan DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 16/12/2026 · DETU-01 · Rà tích hợp ngoại hình Lân Sấm · Bị chặn bởi client

- Đánh giá concept bám thiết kế người dùng gửi: tóc ngọc bích/lọn trắng, sừng vàng, dấu sét, áo tím viền xanh, đai cam; tiếp tục kiểm tra cách đưa sprite vào pet type 5.
- `Pet.getHead/getBody/getLeg` dùng part Rose `1624/1628/1629`; `Manager` gửi part dạng image ID số. Ảnh theo tên ở `DataGame.sendImageByName` chỉ được trả khi client chủ động yêu cầu. Workspace không có client source/binary hoặc asset packer; thêm PNG/part row phía server sẽ không khiến client render sprite mới.
- Không thêm mapping giả. Tích hợp runtime bị chặn đến khi có source client hoặc định dạng/packer tương thích; client hiện vẫn dùng Rose. Không chạy test/build vì không sửa mã/DB. Xem [plan DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 16/12/2026 · DETU-01 · Concept hình ảnh đệ tử Lân Sấm · Chờ tích hợp client

- Dựa trên ảnh thiết kế người dùng gửi và rà dữ liệu đệ tử hiện có, tạo 2 sheet PNG nền trong suốt: chuyển động đứng/chạy/Dragon/Kame và kỹ năng Thái Dương/khiên/biến hình khỉ. Lưu tại [lan-sam-basic-animations.png](docs/assets/de-tu-lan-sam/lan-sam-basic-animations.png) và [lan-sam-skills.png](docs/assets/de-tu-lan-sam/lan-sam-skills.png).
- `data/res/x4` hiện chỉ cung cấp ảnh địa hình/tiles; bảng `part` có mapping đệ tử nhưng không có PNG rời cho ngoại hình mới. Hai sheet là concept art, chưa ánh xạ image ID/part vào client; runtime vẫn dùng sprite Rose. Chưa chạy test/build vì chỉ thêm hình và tài liệu.
- Cần xác định định dạng frame và mapping tương thích client trước khi tích hợp. Xem [plan DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 16/12/2026 · DETU-01 · Sửa địa hình map farm và tên Santa · Chờ kiểm thử client/server

- Ảnh người dùng cho thấy map `164` đang hiện tên “Tranh ngọc Namec” và các dải địa hình rời. Giữ nguyên asset/map `164`; chuyển Mỏ Đá sang ID `185`, dùng bản sao tile map hang động `160` (60×80), cùng tile set `31`/nền `18`. Mob dùng tọa độ nền hợp lệ, Santa ở gần lối vào. Menu, lời thoại, thông báo gate và tên map DB đổi thành “Mỏ Đá”; vật phẩm rơi vẫn là Đá mài.
- DB `nroblackgoku`: migration chạy hai lần chỉ còn một hàng `185`; dọn hàng `164` Mỏ Đá Mài do phiên bản task trước tạo, giữ asset `164`; rollback đưa số hàng farm về 0, áp dụng lại còn một hàng `185` tên UTF-8 “Mỏ Đá”. 17 mob gồm 9 con HP 1,5 tỷ và 8 con HP 2 tỷ; static check xác nhận mọi mob, Santa và điểm vào nằm trên tile top. SHA-256 file `185` trùng `160`.
- `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1`: `PASS: 3427 assertions`; kiểm tra symlink bị bỏ qua trên tài khoản Windows, các lỗi persistence trong log là ca mô phỏng cố ý. `build.bat`: thành công, Java 17. `git diff --check`: exit 0, chỉ có cảnh báo Git về chuẩn hóa LF/CRLF.
- Chưa restart server/client; ảnh cũ vẫn có thể đang từ process/JAR khác. Cần mở server từ thư mục dự án để dùng `data/map/tile_map_data/185`, rồi xác nhận map, tên Santa, di chuyển, quái và loot. Xem [plan DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 16/12/2026 · DETU-01 · Admin vào map farm không cần ngưỡng · Chờ restart/client

- Người dùng báo gate 80 tỷ chặn nhầm admin. `Player.isAdmin()` xác định quyền qua `session.isAdmin`; cập nhật policy map và hai luồng chuyển map để chỉ admin đang xác thực được miễn ngưỡng.
- `test/run-tests.ps1`: `PASS: 3422 assertions`; `testAdminIdentityFlag` xác nhận admin session được vào dù power 0, người thường và admin mất session bị chặn, pet admin theo chủ. Symlink test bị bỏ qua trên Windows; `build.bat` thành công với Java 17. Chưa restart server, còn chờ xác nhận client. Xem [plan DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 16/12/2026 · DETU-01 · Map farm Mỏ Đá Mài miễn phí · Chờ restart/client

- Thêm map `164` Mỏ Đá Mài, vào từ Santa ở map `5/13/20`, yêu cầu ít nhất `80.000.000.000` sức mạnh. Gate nằm ở cả chuyển map chung và đường `MapService`; được rời map/chuyển khu khi sức mạnh xuống thấp. Quái thường có `1.500.000.000–2.000.000.000` HP; phép tính sát thương và hút HP dùng trung gian `long` tránh tràn. Mỗi quái thường bị hạ tại map164 có tỉ lệ `1/500` rơi một Đá mài `[1439]`. Pet hạ quái thì loot thuộc chủ. Giá shop Santa giữ nguyên `1.000` Thỏi vàng item `[457]` mỗi viên.
- DB `nroblackgoku`: xác nhận ID164 ban đầu chưa tồn tại; áp dụng `sql/detu_01_da_mai_farm.sql` hai lần không nhân đôi; chạy rollback đưa về 0; áp dụng lại và JDBC hậu kiểm còn đúng một map với tên UTF-8, tile31/bg18, 17 mob gồm 9 con HP 1,5 tỷ và 8 con HP 2 tỷ cùng NPC Santa. Rollback chỉ xóa hàng map, giữ nguyên tile asset có sẵn.
- `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1`: `PASS: 3418 assertions` (symlink traversal check bỏ qua trên tài khoản Windows này); `build.bat`: thành công, Java 17; `git diff --check`: không có lỗi whitespace, có cảnh báo chuẩn hóa LF/CRLF. Chưa restart server, nên còn chờ kiểm tra hiển thị map, vào/ra, combat và loot trên client/runtime. Xem [plan DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 16/12/2026 · DETU-01 · Phí 9.999 Đá mài và nguồn mua tại Santa · Chờ restart/client

- Theo yêu cầu mới, phí tiến hóa là `9.999` Đá mài `[1439]`. Thêm tab `Nguyên liệu` vào Shop VIP Santa; mỗi viên giá `1.000` Thỏi vàng `[457]` (item trong túi). Mua đủ nguyên liệu và tiến hóa tốn tổng cộng `19.999.000` Thỏi vàng. Chọn nguồn bán tại shop, không tạo map farm.
- Cập nhật seed `nro.sql`, migration và rollback `sql/detu_vip_stone_shop*.sql`. DB `nroblackgoku` trước đó chưa có tab 58/listing 909; JDBC xác nhận sau migration có đúng một listing giá 1.000, icon 4028. Chạy lặp không nhân đôi, rollback đưa về 0, sau đó áp dụng lại còn đúng một listing. Shop dùng luồng `ShopCostPayment.chargeItem` để trừ Thỏi vàng qua nhiều stack.
- `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1`: `PASS: 3398 assertions` (symlink traversal check bỏ qua trên Windows); `build.bat`: thành công, Java 17 target. Chờ restart để kiểm tra tab và giao dịch trên client; chưa restart server. Giữ snapshot DB để rollback tới khi xác nhận. Xem [plan DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 16/12/2026 · DETU-01 · Triển khai đệ tử Vô Cực Hắc Thần · Chờ kiểm thử client/server thật

- Người dùng chấp thuận triển khai cấu hình đề xuất: typePet `5`, nâng cấp chắc chắn từ Black Goku Rose bằng 10.000.000 Thỏi vàng `[457]` và 1 Đá mài `[1439]`, 5 skill Dragon/Kame/Thái Dương Hạ San/Biến Khỉ/Khiên; chỉ số VIP theo [plan DETU-01](docs/plans/DETU-01-de-tu-vip.md).
- Đã thêm lựa chọn tại Bà Hạt Mít; nâng cấp giữ nguyên đối tượng pet và trang bị, thu 10 triệu item `[457]` qua nhiều stack cùng một Đá mài, đặt 5 skill cố định, chỉ số VIP, Khiên ô 5, bonus TN/SM chủ và hành vi hợp thể/PvP kế thừa Rose. Không sửa DB/schema vì JSON pet đã chứa type, skill và trang bị.
- `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1`: `PASS: 3389 assertions` (symlink traversal check bỏ qua trên Windows); `build.bat`: `[OK] Build thanh cong: dist\NgocRongOnline.jar`; `git diff --check`: sạch, chỉ cảnh báo LF/CRLF. Các lỗi persistence trong log là test mô phỏng cố ý.
- Trạng thái **Chờ kiểm thử client/server thật**: chưa restart server, kiểm tra đăng nhập lại/lưu nạp pet VIP hoặc xác minh ngoại hình trong client. Sprite/avatar hiện dùng lại Black Goku Rose vì repo không có client assets. Giữ checkbox nghiệm thu client mở.

### 16/12/2026 · DETU-01 · Chốt thứ tự kỹ năng đệ tử VIP · Chờ hoàn tất cấu hình

- Ghi nhận thứ tự skill ô 1–5: Đấm Dragon, Kame, Thái Dương Hạ San, Biến Khỉ và Khiên Năng Lượng; đối chiếu template ID `0, 1, 6, 13, 19` trong `Skill.java`.
- Dữ liệu có slot skill thứ 5 nhưng AI pet chưa tự dùng khiên. Lúc ghi nhận chưa sửa mã/DB; phần triển khai sau đã cố định đủ 5 skill và thêm AI dùng khiên. Xem [plan DETU-01](docs/plans/DETU-01-de-tu-vip.md).

### 16/12/2026 · DETU-01 · Đề xuất đệ tử VIP mới · Chờ chốt concept

- Rà `PetService`, `Pet` và nhánh nâng cấp Black Goku Rose: server hiện hỗ trợ loại pet `0..4`; loại mới cần mapping ngoại hình phía client mà repo này không chứa.
- Đề xuất concept “Vô Cực Hắc Thần”, hướng pet farm/chiến đấu mạnh và ghi cấu hình dự kiến trong [plan DETU-01](docs/plans/DETU-01-de-tu-vip.md). Lúc này còn chờ chốt concept, sprite, chỉ số và giá; các quyết định sau đã thay trạng thái chờ này.

### 16/12/2026 · SHOP-01 · Sửa thanh toán Thỏi vàng chia stack · Chờ restart

- Xác nhận Shop Santa `type_shop=3` dùng `iconSpec=4028` để yêu cầu vật phẩm `[457] Thỏi vàng`; ví vàng thông thường không được dùng trong nhánh này. Option `30` “Không thể giao dịch” không ngăn server tiêu thụ item.
- Nguyên nhân: `subIemByItemShop` chỉ đọc stack đầu tiên qua `findItemBag`. Thêm `ShopCostPayment.chargeItem` để cộng và trừ số lượng cùng template qua nhiều stack dưới lock, chỉ trừ sau khi xác nhận đủ. Giữ nguyên options còn lại của stack.
- Regression test đủ/thiếu vật phẩm, option no-trade và hai lượt mua đồng thời. `test/run-tests.ps1`: `PASS: 3343 assertions` (symlink check bỏ qua trên Windows); `build.bat`: thành công, Java 17 target. Cần restart server nạp JAR mới rồi thử mua lại. Xem [plan SHOP-01](docs/plans/SHOP-01-nang-cap-chi-so-shop-vip-santa.md).

### 16/12/2026 · SHOP-01 · Đổi giá cải trang VIP sang 10 triệu vàng · Chờ restart

- Theo yêu cầu mới, đổi Super Black Goku Rose (`item_shop_id=908`) từ `100.000` ruby sang `10.000.000` vàng (`type_sell=0`). Đồng bộ `nro.sql`, `sql/shop_vip_upgrade.sql` và DB sống bằng transaction có điều kiện; đúng 1 dòng đổi, giữ nguyên 17 option.
- Giá vàng khớp icon vàng mà client đang vẽ. `test/run-tests.ps1`: `PASS: 3331 assertions` (bỏ qua symlink check trên Windows); không build lại vì không có thay đổi Java phát hành. 100.000 ruby đã cấp cho `admintai` trước đó vẫn giữ nguyên.
- Server PID `32656` vẫn chạy và cache giá ruby cũ; cần restart trước khi mua hoặc xác nhận giá mới trong shop. Xem [plan SHOP-01](docs/plans/SHOP-01-nang-cap-chi-so-shop-vip-santa.md).
### 16/12/2026 · SHOP-01 · Biểu tượng giá ruby đang hiện vàng · Bị chặn chờ client

- Đính chính nhận định packet ở ghi chú cũ: `ShopService.openShopType3` gửi `template.id`, `iconSpec`, một số `cost`, options và cờ mới; packet **không gửi loại tiền `typeSell`**. Client vì vậy vẫn vẽ icon vàng như ảnh.
- Khi mua, backend dùng `ShopCostPayment.charge(player.inventory, is.typeSell, is.cost)`; DB item `908` có `type_sell=3`, giá `100000`, nên giao dịch trừ ruby dù icon đang gây nhầm lẫn.
- Repo chỉ có server source, không có client UI/renderer để đổi icon hoặc giao thức an toàn. Cần client source để hiện đúng ruby; đến lúc đó icon trong shop vẫn sai. Xem [plan SHOP-01](docs/plans/SHOP-01-nang-cap-chi-so-shop-vip-santa.md).

### 16/12/2026 · SHOP-01 · TN/SM 100% và cấp 100k ruby · Chờ xác nhận

- Đồng bộ option `101` (`+#% tiềm năng, sức mạnh`) của Super Black Goku Rose (`item_shop_id=908`) lên `100` trong migration và seed. Hậu kiểm DB cho thấy giá trị đã là `100`; lệnh cập nhật có điều kiện không cần sửa thêm dòng nào.
- Thêm kiểm tra `tlTNSM` nhận 100% vào test premium costume. `test/run-tests.ps1`: `PASS: 3331 assertions`; `git diff --check`: sạch. Build không chạy lại vì lượt này chỉ sửa SQL, fixture test, dữ liệu DB và tài liệu; build mã phát hành trước đó đã thành công.
- Theo yêu cầu trước đó, cộng thêm `100.000` ruby cho `admintai` (ID `6`) bằng transaction sau khi xác nhận server dừng. Số dư DB trước/sau: `[4250003143,1016,0,0,0]` → `[4250003143,1016,100000,0,0]`; các ví khác giữ nguyên. Chờ đăng nhập lại để xác nhận trong game.
- Cần đóng/mở lại Shop Santa hoặc đăng nhập lại để xác nhận client nạp cấu hình mới. Xem [plan SHOP-01](docs/plans/SHOP-01-nang-cap-chi-so-shop-vip-santa.md).
### 16/12/2026 · SHOP-01 · Nâng mọi chỉ số cải trang VIP lên 60+ · Chờ restart/client

- Cải trang Super Black Goku Rose (`item_shop_id=908`, template `1454`) giữ giá `100.000` ruby. Nâng 15 chỉ số số học lên ít nhất `60`; sức đánh, HP, KI và sức đánh chí mạng là `100`. Giữ `106:1` và `116:1` vì đây là cờ hiệu ứng. Đồng bộ migration `sql/shop_vip_upgrade.sql`, seed `nro.sql` và DB đang dùng.
- `ShopVipDbPostcheck`: 17 option VIP đúng; 70 món, 528 option, không thiếu option chung/template, không trùng option; snapshot `189`. Test `PASS: 3330 assertions`; build thành công. `git diff --check` sạch.
- Ảnh người dùng gửi vẫn hiện shop cũ. Server chưa restart nên chưa xác nhận món mới trong giao diện; giao thức shop hiện gửi ruby vào trường giá ngọc và không có source client để kiểm tra icon. Xem [plan SHOP-01](docs/plans/SHOP-01-nang-cap-chi-so-shop-vip-santa.md).

### 16/12/2026 · SHOP-01 · Đặt cải trang VIP giá 100.000 ruby · Chờ restart/client

- Đổi Super Black Goku Rose (item_shop `908`, template `1454`) từ 2 tỷ vàng sang `type_sell=3`, giá `100000` ruby. Đồng bộ `sql/shop_vip_upgrade.sql` và `nro.sql`; cập nhật DB có điều kiện thành công 1 dòng. Hậu kiểm: 252 món vàng, 479 món ngọc, 1 món ruby; shop vẫn 70 món/528 option, không thiếu option chung, snapshot còn 189 dòng.
- Sửa hai thông báo thiếu ruby trong [ShopService.java](src/shop/ShopService.java), để báo đúng loại tiền. Giao thức mở shop hiện gửi giá ruby vào trường ngọc; không có mã client trong kho nên biểu tượng ruby chưa xác minh sau restart.
- Xác nhận khi người dùng hỏi: biểu tượng ruby chưa được kiểm tra trong game vì server/client chưa restart; theo packet hiện tại giá có thể hiện bằng icon ngọc. Tiêu chí UI vẫn chờ.
- `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1`: `PASS: 3313 assertions` (bỏ qua symlink check trên Windows). `build.bat`: thành công. `git diff --check`: sạch. Cần restart và kiểm tra giao diện/client; rollback riêng chưa thử. Xem [plan SHOP-01](docs/plans/SHOP-01-nang-cap-chi-so-shop-vip-santa.md).

### 16/12/2026 · SHOP-01 · Đổi cải trang VIP sang vàng · Chờ restart server/client

- Audit DB `nroblackgoku` trước đổi: vàng (`type_sell=0`, 252 món, tối đa 2 tỷ), ngọc (`type_sell=1`, 480 món, tối đa 10.000), không có món dùng ruby/điểm; sau khi chuyển một món VIP sang vàng, DB có 253 món vàng và 479 món ngọc. Mã mở shop chỉ có ô hiển thị giá vàng/ngọc, nên cải trang VIP dùng vàng để hiện đúng loại tiền.
- Đổi item_shop `908` (`1454` Super Black Goku Rose) sang `type_sell=0`, giá `2.000.000.000` vàng. Đồng bộ `sql/shop_vip_upgrade.sql` và `nro.sql`; cập nhật DB có điều kiện thành công 1 dòng. `ShopVipDbPostcheck` xác nhận giá/loại tiền, 17 option, số lượng shop, option chung và snapshot 189 dòng.
- Không sửa Java nên không chạy lại bộ test trong lượt này; lần chạy gần nhất trước đó đạt `PASS: 3313 assertions`. `git diff --check`: không có lỗi whitespace. Server cần restart để nạp lại giá; client và rollback riêng chưa kiểm tra. Xem [plan SHOP-01](docs/plans/SHOP-01-nang-cap-chi-so-shop-vip-santa.md).

### 16/12/2026 · SHOP-01 · Bổ sung chỉ số mọi nhóm và cải trang VIP · Chờ restart/client

- Bổ sung hút HP, tốc độ chạy và giáp cho mọi món ở các tab cải trang, đeo lưng, ván bay, pet và Giáp cấp 4. Giữ `9:0` của Giáp cấp 4; thêm Super Black Goku Rose (template `1454`, item_shop `908`) với 17 option, giá cao nhất Shop VIP là `1.000` ngọc.
- Migration đã commit trên `nroblackgoku`: 70 món, 528 option; mỗi tab không thiếu option `95/16/94`; không thiếu template/option, không trùng option; snapshot rollback 189 dòng. Đã dọn 271 dòng profile mới bị ghi nhầm vào snapshot để chỉ giữ dữ liệu gốc.
- `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1`: `PASS: 3313 assertions`; bỏ qua kiểm tra symlink traversal trên Windows. Chưa restart server, thử rollback trên DB riêng hoặc kiểm tra giao diện/client. Xem [plan SHOP-01](docs/plans/SHOP-01-nang-cap-chi-so-shop-vip-santa.md).

### 16/12/2026 · SHOP-01 · Áp dụng dữ liệu Shop VIP · Chờ restart server/client

- Xác nhận trước cập nhật DB `nroblackgoku` có `19/21/5/5/1` món theo tab, 188 option gốc, ID mới còn trống và đủ 18 template. Đã chạy migration qua kết nối JDBC của ứng dụng; snapshot lưu 188 dòng, thêm 18 món và ghi 364 option.
- Kiểm tra sau cập nhật: tab có `22/26/9/11/1` món; 364 option, không thiếu template/option, không có option trùng; giáp tập luyện giữ `9:0`. DB đã đổi nhưng server cần khởi động lại để nạp shop mới.
- Chưa thử rollback trên DB riêng và chưa xác nhận giao diện/client sau restart. Xem [plan SHOP-01](docs/plans/SHOP-01-nang-cap-chi-so-shop-vip-santa.md).

### 16/12/2026 · SHOP-01 · Nâng cấp Shop VIP Santa · Chờ kiểm thử DB/client

- Thêm 18 món từ mẫu đã có, phân bổ chỉ số cho 69 món ở tab 52–56 và sửa `NPoint.setSpeed()` để phần trăm tốc độ nhỏ hơn 100% có hiệu lực. Bổ sung script nâng cấp có snapshot và script rollback.
- `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1`: `PASS: 3305 assertions`; bỏ qua kiểm tra symlink traversal trên Windows. `build.bat`: thành công, tạo `dist\NgocRongOnline.jar`. Seed rà tĩnh có 22/26/9/11/1 món và 364 option mới.
- Chưa chạy SQL trên DB, chưa thử rollback DB và chưa kiểm tra server/client thật; không ghi dữ liệu DB trong lượt này. Xem [plan SHOP-01](docs/plans/SHOP-01-nang-cap-chi-so-shop-vip-santa.md).

### 16/12/2026 · SHOP-01 · Rà soát ý tưởng Shop VIP Santa · Chờ chốt mức chỉ số và danh sách món

- Đối chiếu `SHOP_VIP` trong `nro.sql`: hiện có `51` món — `19` cải trang, `21` đeo lưng, `5` ván bay, `5` pet và `1` giáp tập luyện. Đọc luồng nạp tab/option trong `ShopDAO`, mở shop trong `ShopService`, tính chỉ số trong `NPoint` và hồi HP/KI theo sát thương trong `SkillService`.
- Ghi vào [plan SHOP-01](docs/plans/SHOP-01-nang-cap-chi-so-shop-vip-santa.md) ý tưởng dùng mẫu sẵn có để mở rộng hàng (cải trang Hit/Black Gohan Rose; pet Capybara, Hải Ly, Thỏ Ú, Rồng Xương, Giru, Rồng Xanh, tuần lộc; thêm đeo lưng và ván bay/thú cưỡi), đồng thời đề xuất mức chỉ số thấp hơn bản nháp ban đầu vì option hút máu cộng dồn qua nhiều ô.
- Phát hiện `NPoint.setSpeed()` chia nguyên nên option tốc độ dưới `100%` chưa có tác dụng. Chưa sửa mã, SQL hay dữ liệu shop trong lượt xin ý tưởng; chưa chạy test hoặc build. Trạng thái **Chờ chốt** mức sức mạnh và danh sách món trước khi tạo script có rollback.

### 16/12/2026 · P1-06 · Quản lý dữ liệu dùng chung (`ServerManager`/`Client`/`Zone`/`BossManager`/`PVP`/`Trade`/giải đấu/`Npc`/`Shenron`/`ChatGlobal`) · Chờ kiểm thử trên server/client thật

- **Thay đổi:**
  - **Nhóm `ServerManager.CLIENTS` & `Client`:** Bổ sung `ipSlotRegistered` trên [MySession.java](src/network/MySession.java) và helper nguyên tử `tryAcquireIpSlot`/`releaseIpSlot` trên [ServerManager.java](src/server/ServerManager.java) dùng `ConcurrentHashMap` (chỉ giảm bộ đếm cho phiên đã đăng ký, xóa khóa khi về `0`, chặn giảm trùng ở `sessionDisconnect` + `Client.removeAndReport`); đồng bộ hóa 4 chỉ mục trong [Client.java](src/server/Client.java), cập nhật chỉ mục tên khi đổi tên trong [Input.java](src/services/func/Input.java), trả `Collections.unmodifiableList(getPlayersSnapshot())` từ `Client.getPlayers()`, tối ưu vòng lặp ở [Service.java](src/services/Service.java) và dọn ngữ cảnh phụ thuộc khi thoát game.
  - **Nhóm `Zone` & `BossManager`:** Đồng bộ danh sách thành viên dưới `membershipLock` và trả snapshot an toàn ở [Zone.java](src/map/Zone.java); đồng bộ [BossManager.java](src/boss/BossManager/BossManager.java) dưới `bossLock` kèm `runManagedBossLoop()` chia sẻ cho 6 manager boss con ([GasDestroyManager.java](src/boss/BossManager/GasDestroyManager.java), [OtherBossManager.java](src/boss/BossManager/OtherBossManager.java), [RedRibbonHQManager.java](src/boss/BossManager/RedRibbonHQManager.java), [SkillSummonedManager.java](src/boss/BossManager/SkillSummonedManager.java), [SnakeWayManager.java](src/boss/BossManager/SnakeWayManager.java), [TreasureUnderSeaManager.java](src/boss/BossManager/TreasureUnderSeaManager.java)).
  - **Nhóm `PVPManager`, `TransactionService` & 3 giải đấu:** Đồng bộ hóa và chống ghép trùng/NPE ở [PVPManager.java](src/managers/PVPManager.java) và [PVP.java](src/matches/PVP.java); gộp `Trade` duy nhất theo `IdentityHashMap` trong `TransactionService.run()` ([TransactionService.java](src/services/func/TransactionService.java)) để mỗi giao dịch chỉ `update()` 1 lần/tick kèm `tryStartTrade`; đồng bộ [DeathOrAliveArenaManager.java](src/matches/tournament/DeathOrAliveArenaManager.java), [The23rdMartialArtCongressManager.java](src/matches/tournament/The23rdMartialArtCongressManager.java) (null-check `plCheck`) và [WorldMartialArtsTournamentManager.java](src/matches/tournament/WorldMartialArtsTournamentManager.java) cùng caller ([WorldMartialArtsTournamentService.java](src/matches/The23rdMartialArtCongress/WorldMartialArtsTournamentService.java), [WorldMartialArtsTournament.java](src/matches/The23rdMartialArtCongress/WorldMartialArtsTournament.java), [NonInteractiveNPC.java](src/npc/NonInteractiveNPC.java)).
  - **Nhóm `NpcFactory`, `SummonDragon` & `ChatGlobalService`:** Thêm TTL (`120_000 ms`) + kiểm tra token phiên và dọn `PLAYERID_OBJECT` trên hủy/xác nhận/thoát map/ngắt kết nối ([NpcFactory.java](src/npc/NpcFactory.java), [MenuController.java](src/server/MenuController.java), [ChangeMapService.java](src/map/Service/ChangeMapService.java), [NpcService (map)](src/map/Service/NpcService.java), [NpcService (services)](src/services/NpcService.java), [Npc.java](src/npc/Npc.java), [MrPoPo.java](src/npc/list/MrPoPo.java), [QuyLaoKame.java](src/npc/list/QuyLaoKame.java), [ThanVuTru.java](src/npc/list/ThanVuTru.java)); đổi khóa `pl_dragonStar` sang `player.id` và dọn sạch khi `shenronLeave`/thoát game trong [SummonDragon.java](src/services/shenron/SummonDragon.java); đồng bộ & giới hạn `COUNT_WAIT` thống nhất cho cả `ThongBaoRoiDo`, `ThongBaoDapDo`, `chatVip`, `chat` trong [ChatGlobalService.java](src/services/ChatGlobalService.java).
- **Kiểm thử & đóng gói:**
  - Thêm `testSharedStateConcurrencyAndCleanup` trong [TestSuite.java](test/TestSuite.java) (đồng thời IP slot, đổi tên/xóa `Client`, đồng thời `Zone` + `BossManager`, `PVPManager` + `TransactionService` 1 tick/Trade + 3 giải đấu, TTL/session/thoát map `NpcFactory`, `SummonDragon.pl_dragonStar`, burst `ChatGlobalService`); cập nhật chỗ `TestSuite` cũ gọi `.getPlayers().add/remove` sang `put`/`removeIndexEntries`.
  - `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1` đạt **`PASS: 3294 assertions`** (`SKIP: symlink traversal check unavailable on this Windows account`).
  - `build.bat` đóng gói thành công `dist\NgocRongOnline.jar` (`1.559.257` byte).
- **Kế hoạch & việc còn lại:** [plan P1-06](docs/plans/P1-06-quan-ly-du-lieu-dung-chung.md) ở trạng thái **Chờ kiểm thử trên server/client thật**.

### 16/12/2026 · P1-05 · Vòng đời kết nối, hàng đợi FIFO có giới hạn và đo luồng mạng (`NetworkMetrics`) · Chờ kiểm thử tải nhiều client thật

- **Thay đổi:**
  - Tạo [NetworkMetrics.java](src/network/NetworkMetrics.java) và [BoundedPacketQueue.java](src/network/BoundedPacketQueue.java): phân biệt rõ luồng được tạo với luồng thực chạy sau bắt tay (`collectorsStarted`/`queueHandlersStarted`/`sendersStarted`, `handshakesCompleted`), đo kích thước hiện tại & cực đại hàng đợi vào/ra, thời gian chờ và số gói bị bỏ qua (`inboundDropped`/`outboundDropped`); thay vòng dò `33 ms` ở `QueueHandler` và `Sender` bằng hàng đợi FIFO chặn `take()` kèm gói đánh thức `WAKE_SENTINEL` khi đóng và khóa đồng bộ cập nhật độ sâu hàng đợi.
  - Cập nhật [Session.java](src/network/Session.java), [Collector.java](src/network/Collector.java), [QueueHandler.java](src/network/QueueHandler.java), [Sender.java](src/network/Sender.java), [SessionManager.java](src/network/SessionManager.java), [Network.java](src/network/Network.java) và [Client.java](src/server/Client.java): idempotent `disconnect()`/`dispose()` một lần duy nhất, đặt tên `tQueueHandler`, giới hạn hàng đợi ra `2048` (`slowClientDisconnects` khi client đọc chậm tràn liên tiếp), `SessionManager` dùng `CopyOnWriteArrayList` + `ConcurrentHashMap` (`findByID` không phụ thuộc thứ tự tăng dần), `Network.run()` chỉ đưa vào `SessionManager` khi `session.isConnected()` (chặn phiên mồ côi khi bị `sessionInit` từ chối), và sửa dọn khóa tức thì ở `TaskScheduler.scheduleKeyedOnce`.
- **Kiểm thử & đóng gói:**
  - Thêm `testNetworkSessionLifecycleAndOrdering` trong [TestSuite.java](test/TestSuite.java) (ngắt trước/sau bắt tay, đóng trùng đa luồng 1 lần, 50 gói vào/ra đúng FIFO qua loopback TCP, client đọc chậm tràn ngưỡng tự ngắt, kết nối lại, từ chối phiên đã ngắt ở `SessionManager`).
  - `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1` đạt **`PASS: 3245 assertions`** (`SKIP: symlink traversal check unavailable on this Windows account`).
  - `build.bat` đóng gói thành công `dist\NgocRongOnline.jar` (`1.550.657` byte).
- **Kế hoạch & việc còn lại:** [plan P1-05](docs/plans/P1-05-vong-doi-ket-noi-thong-diep.md) ở trạng thái **Chờ kiểm thử tải nhiều client thật**.

### 16/12/2026 · P1-04 · Quản lý vòng đời luồng, hàng đợi log và hẹn giờ tập trung (`TaskScheduler`) · Chờ kiểm thử server thật

- **Thay đổi:**
  - Tạo [TaskScheduler.java](src/server/TaskScheduler.java): `ScheduledExecutorService` chung (daemon pool), `oneShotWorker`, hàng đợi ghi log giới hạn (`ArrayBlockingQueue<>(1024)` + đếm `droppedFileLogs`), `scheduleLoop` chạy từng nhịp ngắn có `LoopHandle.cancel()` (không đưa vòng `while` vào pool và cô lập exception từng tick), và `scheduleKeyedOnce` theo generation token (ngăn hẹn giờ hiệu ứng cũ gỡ hiệu ứng mới vừa gia hạn); nối `TaskScheduler.DEFAULT.shutdown()` vào [ShutdownCoordinator.java](src/server/ShutdownCoordinator.java).
  - Đợt 1: chuyển `Logger.fileLog` ([Logger.java](src/utils/Logger.java)), `Util.setTimeout`/`threadPool` ([Util.java](src/utils/Util.java)), `Service.sendMabuEat`/`NguyenTanTai_LogicEffect` ([Service.java](src/services/Service.java)), `TraThu` ([TraThu.java](src/matches/TraThu.java), [PVP.java](src/matches/PVP.java)) và 2 bản `TrainingService` ([services/TrainingService.java](src/services/TrainingService.java), [services/dungeon/TrainingService.java](src/services/dungeon/TrainingService.java)) khỏi `Executors.newSingleThread*Executor()` rò rỉ.
  - Đợt 2: chuyển 6 lớp [BlackBallWar.java](src/dungeon/BlackBallWar.java), [MajinBuu14H.java](src/dungeon/MajinBuu14H.java), [DestronGas.java](src/dungeon/DestronGas.java), [RedRibbonHQ.java](src/dungeon/RedRibbonHQ.java), [SnakeWay.java](src/dungeon/SnakeWay.java), [TreasureUnderSea.java](src/dungeon/TreasureUnderSea.java) sang lượt cập nhật `150ms` trên `TaskScheduler` kèm hủy handle ở `dispose()`/`stop()` và bảo vệ double `dispose()` khi `clan == null`.
- **Kiểm thử & đóng gói:**
  - Thêm `testTaskSchedulerAndLifecycle` trong [TestSuite.java](test/TestSuite.java) kiểm chứng 100 chu kỳ mở/đóng không rò rỉ thread, gia hạn hiệu ứng không bị timer cũ xóa, cô lập lỗi 1 task, giới hạn hàng đợi `fileLog`, `TraThu` hủy trước 3s và vòng đời 6 phó bản/khu.
  - `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1` đạt **`PASS: 3057 assertions`** (`SKIP: symlink traversal check unavailable on this Windows account`).
  - `build.bat` đóng gói thành công `dist\NgocRongOnline.jar` (`1.538.868` byte).
- **Kế hoạch & việc còn lại:** [plan P1-04](docs/plans/P1-04-vong-doi-luong-va-hen-gio.md) ở trạng thái **Chờ kiểm thử trên server thật**.

### 16/12/2026 · P2-07 · Tách xử lý Chibi không gián đoạn `Player.update` · Chờ kiểm thử server/client thật

- **Thay đổi:**
  - Tách `Player.updateChibi` (và overload kiểm thử `updateChibi(long nowMs, boolean allowRandomActivation, boolean sendNetworkUpdates)`) trong [Player.java](src/player/Player.java), loại bỏ lệnh `return;` sớm khiến nhánh hồi MP (`typeChibi == 1`), hồi HP (`typeChibi == 3`) thành mã chết và cắt ngang toàn bộ tác vụ phía sau trong `Player.update()` (`HOAT_DONG_CHAM_CHI`, nhiệm vụ, danh hiệu, Mabu, SuperRank...).
  - Cập nhật [EffectSkillService.removeChibi](src/services/EffectSkillService.java#L454): tính lại `nPoint.calPoint()` và cắt trần `hp <= hpMax` khi hết Chibi loại `3` (`x2 hpMax`); bổ sung null guard ở [NPoint.java](src/player/NPoint.java#L1475).
- **Kiểm thử & đóng gói:**
  - Thêm `testChibiUpdateTypesAndIsolation` trong [TestSuite.java](test/TestSuite.java) kiểm tra hồi MP/HP loại `1`/`3`, tiềm năng loại `2`, thành tích phía sau vẫn tăng khi `isChibi = true`, khi chết/`zone == null`/`BlackBallWar` và khi hết hạn `removeChibi`.
  - `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1` đạt **`PASS: 3033 assertions`** (`SKIP: symlink traversal check unavailable on this Windows account`).
  - `build.bat` đóng gói thành công `dist\NgocRongOnline.jar` (`1.530.357` byte).
- **Kế hoạch & việc còn lại:** [plan P2-07](docs/plans/P2-07-tach-xu-ly-chibi.md) ở trạng thái **Chờ kiểm thử trên server/client thật**.

### 16/12/2026 · P1-03 · Điều phối vòng cập nhật nhân vật đơn chủ sở hữu (`PlayerUpdateCoordinator`) · Chờ kiểm thử server/client thật

- **Thay đổi:**
  - Tạo [PlayerUpdateCoordinator.java](src/server/PlayerUpdateCoordinator.java): đo thời lượng mỗi vòng world tick (`lastLoopDurationMs`, `maxLoopDurationMs`), đếm số lần cập nhật theo `playerId` (`updatesByPlayerId`, dọn khi thoát), chặn cập nhật trùng trong cùng nhịp (`duplicateBlockedCount`) và chặn chồng lấn đa luồng (`overlapBlockedCount`).
  - Cập nhật [Player.java](src/player/Player.java), [Zone.java](src/map/Zone.java), [Manager.java](src/server/Manager.java), [Map.java](src/map/Map.java) và [Client.java](src/server/Client.java): loại bỏ `Executors.newSingleThreadExecutor()` không đóng trong `Player.start()` (nguyên nhân vừa rò rỉ thread vừa gọi `Player.update()` 2 lần/giây song song với `Zone.udPlayer()`), chặn `Player.run()` và `Map.run()` chạy trùng khi vòng `"Update Maps"` của `Manager` đang chạy, chụp bản chụp an toàn `notBosses`/`nonInteractiveNPCs`/`Client.players`, đồng thời giữ quét fallback một lần/nhịp cho người chơi tạm ở `zone == null` hoặc vừa đổi map trong nhịp.
- **Kiểm thử & đóng gói:**
  - Thêm `testPlayerUpdateSingleOwnerAndNoLeak` trong [TestSuite.java](test/TestSuite.java): xác nhận 60 nhịp ổn định trên map thường, map nhà `21`, `Pet`, `NonInteractiveNPC` và `zone == null` đều cập nhật đúng `60` lần (`HOAT_DONG_CHAM_CHI = 60_000`), chuyển map tiến/lùi cùng nhịp đúng `1` lần/nhịp, không sinh thread rò rỉ và `WeakReference<Player>` được GC thu hồi sau `dispose`.
  - `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1` đạt **`PASS: 3018 assertions`** (`SKIP: symlink traversal check unavailable on this Windows account`).
  - `build.bat` đóng gói thành công `dist\NgocRongOnline.jar` (`1.530.137` byte).
- **Kế hoạch & việc còn lại:** [plan P1-03](docs/plans/P1-03-vong-cap-nhat-nhan-vat.md) đang ở trạng thái **Chờ kiểm thử trên server/client thật** (đo tải nhiều phiên chuyển map, ở nhà, pet và đăng nhập lại).

### 16/12/2026 · P1-09 & P2-09 · Nghiệm thu sau test trên server/client · Done

- Người dùng đã chạy server từ bản dựng `35271e6a` (`dist\NgocRongOnline.jar` `1.520.395` byte), di chuyển bản đồ tới Thần Điện (`map 45`), quay Vòng quay May mắn ở NPC Thượng Đế và xác nhận đạt (`test oke ròi`).
- Đánh dấu **Done** và cập nhật checkbox `[x]` trong [plan P1-09](docs/plans/P1-09-cache-tai-nguyen-chuyen-map.md), [plan P2-09](docs/plans/P2-09-vong-quay-bang-thuong-vip.md) và [KE_HOACH_FIX_P0_P1_P2.md](KE_HOACH_FIX_P0_P1_P2.md).
- Giữ ghi chú giới hạn minh bạch: `p95` đổi map khi tải cao và `MapAssetCache.reload()` mới kiểm chứng bằng unit test (`testMapAssetCacheAndZoneMapInfo`); đối với `P2-09`, nút `"Vòng quay đặc biệt"` tại [ThuongDe.java](src/npc/list/ThuongDe.java#L145) hiện vẫn truyền `LuckyRound.USING_GOLD` (nếu đổi phí sang ngọc/vé sẽ xử lý riêng ở NPC).
- Kiểm tra tự động trên mã nguồn cuối (`35271e6a`): `test/run-tests.ps1` đạt **`PASS: 2879 assertions`** (`SKIP: symlink traversal check unavailable on this Windows account`), `build.bat` đóng gói `dist\NgocRongOnline.jar` (`1.520.395` byte).

### 16/12/2026 · P1-09 & P2-09 · Cache tài nguyên chuyển map (`MapAssetCache`) và tách bảng thưởng Vòng quay May Mắn (`RewardService`) · Chờ kiểm thử server/client thật

- **Thay đổi (`P1-09`):**
  - Thêm [MapAssetCache.java](src/data/MapAssetCache.java): cache LRU giới hạn (`DEFAULT_MAX_ENTRIES = 1024`, `DEFAULT_MAX_BYTES = 8 MiB`), an toàn đa luồng, có phiên bản (`version`, `reload()`), phân biệt rõ `AssetStatus` (`LOADED`, `MISSING`, `EMPTY`, `ERROR`), sao chép phòng vệ (`bytesCopy()`) và ghi trực tiếp vào gói mạng (`writeAssetOrZero`).
  - Nối `Zone.mapInfo` trong [Zone.java](src/map/Zone.java#L676-L690) đọc `item_bg_map_data` và `eff_map` qua `MapAssetCache.DEFAULT` thay cho `FileIO.readFile` mở đĩa mỗi lần chuyển map; preload danh sách map đã biết ở cuối `Manager.initMap` trong [Manager.java](src/server/Manager.java#L140-L146).
- **Thay đổi (`P2-09`):**
  - Sửa `RewardService.getListItemLuckyRound` trong [RewardService.java](src/services/RewardService.java#L38-L170) rẽ nhánh nghiêm ngặt theo tham số `vip` (`true` vào bảng VIP gồm `1208, 1209, 1210, 884, 860, 955, 956`; `false` vào bảng thường) thay vì tung đồng xu `Util.isTrue(1, 2)` bỏ qua `vip`; gom helper `createVipRewardItem` và thêm overload nhận `Random`.
- **Kiểm thử & đóng gói:**
  - Bổ sung `testMapAssetCacheAndZoneMapInfo` và `testLuckyRoundRewardTableSelection` trong [TestSuite.java](test/TestSuite.java).
  - `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1` đạt **2.879 assertion** (`SKIP: symlink traversal check unavailable on this Windows account`).
  - `build.bat` đóng gói thành công `dist\NgocRongOnline.jar` (`1.520.395` byte).
- **Kế hoạch & việc còn lại:** [plan P1-09](docs/plans/P1-09-cache-tai-nguyen-chuyen-map.md), [plan P2-09](docs/plans/P2-09-vong-quay-bang-thuong-vip.md) đang ở trạng thái **Chờ kiểm thử trên server/client thật** (chuyển map lặp nhiều lần và quay vòng may mắn bằng Vàng vs Ngọc/Vé).

### 16/12/2026 · P0-12 · Hoàn thiện kiểm tra vùng/quy ước giao dịch hai người · Chờ kiểm thử DB/client thật
- Cập nhật [Trade.java](src/services/func/Trade.java) và [TransactionService.java](src/services/func/TransactionService.java): kiểm tra cùng `Zone` (`tradeZone`), còn sống và chưa bảo trì ở `openTabTrade`/`addItemTrade`/`lockTran`/`acceptTrade`/`update`/`startTrade` (hủy sạch nếu đổi khu hoặc tử vong); giới hạn quy ước client cũ `quantity == 0 -> 1` chỉ cho vật phẩm đơn chiếc (`!isUpToUp || item.quantity == 1`) trong [Trade.java](src/services/func/Trade.java); rút gọn helper `stageOfferedItem`; bổ sung `TradeConnectionSupplier`, `tradeId` UUID và **sửa lỗi NPE ở `Trade.dispose()`** khi `player.idMark` bị giải phóng sau `kickSession` lúc rollback DB thất bại; bổ sung `ServerManager.recordDisconnect` tránh kéo bootstrap `Manager` khi dọn phiên.
- Thêm `testTradeEndToEndWorkflow` trong [TestSuite.java](test/TestSuite.java) kiểm chứng khóa/sửa đề nghị/chống xác nhận lặp, quy ước `0`, đổi zone/tử vong hủy trade, stale inventory và rollback lỗi DB trên bản sao kết nối giả lập.
- Kiểm tra: `test/run-tests.ps1` đạt `PASS: 1459 assertions` (`SKIP: symlink traversal check unavailable on this Windows account`), `build.bat` đóng gói `dist\NgocRongOnline.jar` (`1511749` byte); còn chờ kiểm thử 2 client thật trên server/DB thử; xem [plan P0-12](docs/plans/P0-12-giao-dich-hai-nguoi.md).

### 16/12/2026 · P1-10 (+ ghép P2-03) · Quy trình bảo trì lưu trước khi tắt · Chờ diễn tập server thật
- Tạo [ShutdownCoordinator.java](src/server/ShutdownCoordinator.java) và gắn vào [ServerManager.java](src/server/ServerManager.java): ngừng nhận kết nối mới lúc tắt (`sessionInit` + `Network.closeWithoutCallback`), khóa & hủy toàn bộ giao dịch dở (`TransactionService.cancelAllTrades` + chặn action != `CANCEL_TRADE` khi `Maintenance.isRunning`), lưu từng người chơi qua [Client.java](src/server/Client.java) (`closeWithReport`, bảo vệ cả player mất session hoặc `zone == null`) + [PlayerDAO.java](src/database/PlayerDAO.java) (`tryUpdatePlayer`), lưu Clan qua [ClanService.java](src/player/Service/ClanService.java) (`saveAllWithReport` cô lập ID lỗi), lưu Ký gửi qua [ConsignShopManager.java](src/managers/ConsignShopManager.java) (`trySave`), đóng UI Swing và đóng an toàn HikariCP pool ([BlackGokuManager.java](src/data/BlackGokuManager.java)).
- Chỉ báo thành công và thoát mã `0` khi mọi bước lưu sạch sẽ; nếu có lỗi DB ở player, clan hoặc ký gửi sẽ ghi log rõ danh sách `failedPlayerIds` / `failedClanIds` cần thử lại và thoát mã `1`.
- Kiểm tra: `test/run-tests.ps1` đạt `PASS: 1439 assertions` (`testShutdownCoordinatorSequenceAndFailureExit` gồm luồng ghép `Maintenance` của `P2-03`; `SKIP: symlink traversal check unavailable on this Windows account`), `build.bat` đóng gói `dist\NgocRongOnline.jar` (`1510540` byte); còn chờ diễn tập tắt server thật trên `run.bat`, xem [plan P1-10](docs/plans/P1-10-bao-tri-luu-truoc-khi-tat.md) và [plan P2-03](docs/plans/P2-03-bao-tri-dem-nguoc.md).

### 16/12/2026 · P1-01, P1-02 · Đồng bộ đọc/ghi nhân vật và lịch sử Siêu Hạng · Chờ kiểm thử đăng nhập lại
- Tạo [PlayerDataCodec.java](src/database/PlayerDataCodec.java) và nối vào [PlayerDAO.java](src/database/PlayerDAO.java) + [NTTSqlFetcher.java](src/database/NTTSqlFetcher.java): đọc `masterDoesNotAttack` an toàn qua giá trị cột `TEXT` (`'0'`/`'1'`, tránh lỗi `ClassCastException` của `ResultSetImpl.getBoolean` và sai tên cột `masterDoesAttack`); chuẩn hóa `data_item_time` (Bùa Santa tại vị trí `13`, không cộng vị trí `25`, thống nhất `27` ô cả khi tạo nhân vật mới); đọc/ghi đủ `16` ô `data_item_event` (8 cặp) không làm mất dữ liệu hợp lệ khi mảng ngắn hoặc hỏng ô đơn lẻ; đọc đúng `talkToThuongDe` (`2`) và `talkToThanMeo` (`3`) của `conduongrandoc` kèm bảo vệ `clan == null`.
- Cập nhật [SuperRankDAO.java](src/database/SuperRankDAO.java): thống nhất parser `parseHistoryEntries` dùng chung cho `readData` và `loadFromResultSet` (hỗ trợ cả `JSONObject` mới và chuỗi JSON cũ, bỏ qua riêng phần tử hỏng), chuẩn hóa `serializeHistory` ghi trực tiếp `JSONObject` khớp từng `timestamp` trong `insertData`/`updateData`, đồng bộ `updatePlayer` theo `JdbcTransaction` và tôn trọng cờ `skipDatabaseSaveAfterTradeFailure` (`P0-06`).
- Kiểm tra: `test/run-tests.ps1` đạt `PASS: 1419 assertions` (`SKIP: symlink traversal check unavailable on this Windows account`), `build.bat` tạo `dist\NgocRongOnline.jar` (`1502437` byte), probe chỉ đọc MariaDB `nroblackgoku` xác nhận schema thực tế; còn chờ test đăng nhập lại trên server/DB thử; xem [plan P1-01 & P1-02](docs/plans/P1-01-P1-02-dong-bo-du-lieu-nhan-vat-sieu-hang.md).

### 16/12/2026 · QA-02 · Kiểm thử `P1-08`, `P2-02`, `P2-05`, `P2-06`, `P2-10` và sửa điều ước vàng 2–3 sao · Done
- Bổ sung 5 ca test tự động trong [TestSuite.java](test/TestSuite.java): `testBossPrepareBomAndMobDeathOnce` (`P1-08`), `testShenronWishFlowAndRewards` (`P2-02`), `testTournamentRealTimeAndRewards` (`P2-05`), `testTreasureUnderSeaBossStats` (`P2-06`), `testItemBodyToBoxAndEnemyList` (`P2-10`); tách test seam cho [Boss.java](src/boss/Boss.java), [SummonDragon.java](src/services/shenron/SummonDragon.java), [WorldMartialArtsTournament.java](src/matches/The23rdMartialArtCongress/WorldMartialArtsTournament.java) và [TreasureUnderSea.java](src/dungeon/TreasureUnderSea.java).
- Vá lỗi thực tế phát hiện khi rà mã `P2-02` tại [SummonDragon.java](src/services/shenron/SummonDragon.java): điều ước vàng `SHENRON_2` / `SHENRON_3` không còn so sánh mốc cũ `1.8B`/`1.98B` để nhảy vọt lên `Inventory.LIMIT_GOLD` (200 tỷ), đổi sang dùng `inventory.addGold(200_000_000L)` / `addGold(20_000_000L)`, đồng thời đặt `setDaemon(true)` cho watcher thread Rồng Thần.
- Kiểm tra: `test/run-tests.ps1` đạt `PASS: 1374 assertions` (`SKIP: symlink traversal check unavailable on this Windows account`), `build.bat` đóng gói `dist\NgocRongOnline.jar` (`1498349` byte); còn giữ mở tích hợp server/client và quy tắc tiêu ngọc rồng `P2-02` trong [KE_HOACH_FIX_P0_P1_P2.md](KE_HOACH_FIX_P0_P1_P2.md); xem [plan QA-02](docs/plans/QA-02-kiem-thu-dot-15-12.md).

### 16/12/2026 · ADM-01, ADM-02, ADM-03, P2-12 · Nghiệm thu sau test client · Done
- Sau khi chạy `dist\NgocRongOnline.jar` (`1497487` byte) qua `run.bat` và test trực tiếp trên client, người dùng xác nhận đạt toàn bộ nhóm `ADM-01`, `ADM-02`, `ADM-03` và `P2-12`.
- Đánh dấu **Done** và cập nhật checkbox `[x]` trong [plan ADM-01](docs/plans/ADM-01-menu-chon-de-tu-admin.md), [plan ADM-02](docs/plans/ADM-02-cap-de-tu-trung-user.md), [plan ADM-03](docs/plans/ADM-03-bang-dieu-khien-server-java.md), [plan P2-12](docs/plans/P2-12-icon-hieu-ung-map.md) và mục `P2-12` trong [KE_HOACH_FIX_P0_P1_P2.md](KE_HOACH_FIX_P0_P1_P2.md) (giữ nguyên ghi chú giới hạn thiếu file gốc trong kho `data/` đối với `P2-12` và tách phần tắt server lưu DB sang `P1-10`).
- Kiểm tra trên bản cuối trước commit: `test/run-tests.ps1` đạt `PASS: 1296 assertions` (`SKIP: symlink traversal check unavailable on this Windows account`), `build.bat` đóng gói `dist\NgocRongOnline.jar` (`1497487` byte).

### 16/12/2026 · ADM-03 · Tạo bảng điều khiển server bằng Java Swing · Chờ kiểm thử trực tiếp
- Đã tạo [ServerAdminControl](src/server/ServerAdminControl.java), giao diện Swing [ServerControlFrame](src/server/ServerControlFrame.java), gắn vào [ServerManager](src/server/ServerManager.java), chuyển `Manager.RATE_EXP_SERVER` sang `volatile` trong [Manager.java](src/server/Manager.java), bổ sung `getRemainingSeconds()` trong [Maintenance.java](src/server/Maintenance.java) và thêm ca kiểm thử `testServerAdminControlPanel` trong [TestSuite.java](test/TestSuite.java).
- Tính năng: gửi thông báo toàn server (popup/chữ chạy, tối đa `500` ký tự), chỉnh hệ số EXP toàn server (`1..100`, preset nhanh `x1/x2/x5/x10/x20/x50`, tùy chọn báo toàn server), kích hoạt bảo trì đếm ngược (`1..86400` giây) hoặc bảo trì ngay, làm mới trạng thái mỗi 1 giây; bỏ qua UI khi `GraphicsEnvironment.isHeadless()` và đóng nút `X` chỉ ẩn cửa sổ để tránh tắt ngang server.
- Kiểm tra: `powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1` đạt `PASS: 1296 assertions` (`SKIP: symlink traversal check unavailable on this Windows account`); `build.bat` đóng gói `dist\NgocRongOnline.jar` (`1497487` byte).
- Việc còn lại: chạy `run.bat` trên desktop và đăng nhập client để xác nhận trực tiếp giao diện Swing, thông báo, EXP thực tế và luồng bảo trì trước khi đánh dấu Done; xem [kế hoạch ADM-03](docs/plans/ADM-03-bang-dieu-khien-server-java.md).

### 16/12/2026 · ADM-01 · Sửa đệ tử mới nhận bị chậm xuất hiện do thiếu `calPoint()` · Chờ client tích hợp

- Gọi `pet.nPoint.calPoint()` trước `pet.nPoint.setFullHpMp()` trong `PetService.createNewPet` (`PetService.java`) để đệ tử mới có ngay `hpMax > 0`, `hp > 0` (`!isDie()`) và `joinMapMaster()` đưa đệ tử vào khu đồng bộ ngay khi nhận thay vì bị trễ chờ chu kỳ sau.
- Mở rộng `testAdminPetSelectionMenu` (`TestSuite.java`) kiểm tra `!isDie()`, `hp > 0`, `hpMax > 0`, đệ vào `Zone` của sư phụ và gửi gói `-5` đồng bộ cho cả 5 loại `0..4`. `test/run-tests.ps1` đạt **`PASS: 1260 assertions`** (bỏ qua ca symlink Windows của `P0-04`), `build.bat` đóng gói sạch trong `build\adm-01-fix-qa` (`NgocRongOnline.jar` 1.484.307 byte). Còn chờ rebuild JAR, khởi động lại server và kiểm thử trên client. Xem [plan ADM-01](docs/plans/ADM-01-menu-chon-de-tu-admin.md).

### 16/12/2026 · ADM-02 · Menu admin cấp đệ tử/trứng cho user và nở trứng khi chưa có đệ · Chờ client tích hợp

- Thêm `ConstNpc.MENU_ADMIN_TARGET_PET = 535` (`ConstNpc.java`), bổ sung nút `"Cấp đệ tử"` vào `MENU_FIND_PLAYER` (`Input.java`, `NpcFactory.java`) và chuyển hướng `SubMenuService.BUFF_PET` sang helper chung `NpcFactory.openAdminTargetPetMenu` để admin cấp đủ 5 loại đệ tử (`grantPetToTargetForAdmin`) hoặc phát `1` `Quả Trứng` Mabư (`568`, `grantMabuEggToTargetForAdmin`, kiểm tra ô trống túi) cho user mục tiêu.
- Sửa `MabuEgg.openEgg` (`MabuEgg.java`), `QuaTrung` (`QuaTrung.java`) và `UseItem` (`UseItem.java` cho `568` và `1774`) để user nở Trứng Mabư hoặc kích hoạt vật phẩm `Đệ Black Goku` (`1774`) thành công ngay cả khi chưa có đệ tử (`pet == null`), đồng thời dọn đệ cũ an toàn khi đã có đệ.
- `test/run-tests.ps1` đạt **`PASS: 1245 assertions`** (thêm `testAdminTargetPetAndEggHatching`; bỏ qua ca symlink Windows của `P0-04`); `build.bat` đóng gói sạch trong `build\adm-02-package-qa` (`NgocRongOnline.jar` 1.484.289 byte). Còn chờ rebuild JAR, chạy lại server và kiểm thử trực tiếp trên client. Xem [plan ADM-02](docs/plans/ADM-02-cap-de-tu-trung-user.md).

### 16/12/2026 · ADM-01 · Menu chọn toàn bộ loại đệ tử admin · Chờ client tích hợp

- Thêm `ConstNpc.MENU_ADMIN_PET = 534` (`ConstNpc.java`), cập nhật nhánh `Đệ tử` trong `MENU_ADMIN` (`NpcFactory.java`) để mở bảng chọn đầy đủ 5 loại đệ tử hiện có (`Đệ tử thường`, `Mabư`, `Beerus`, `Black Goku`, `Black Goku Rose`, kèm nút `Đóng`) và kiểm tra quyền `player.isAdmin()` khi mở lẫn lúc xác nhận.
- Thêm `PetService.grantPetForAdmin` / `createOrReplacePet` (`PetService.java`) dọn đệ tử cũ/hợp thể an toàn (`unFusion`, `beforeDispose = true`, `dispose`), tạo đệ mới đồng bộ, gọi `joinMapMaster()` để đệ xuất hiện ngay cạnh admin ngoài map và gửi thông báo xác nhận.
- `test/run-tests.ps1` đạt **`PASS: 1214 assertions`** (thêm `testAdminPetSelectionMenu`; bỏ qua ca symlink Windows của `P0-04`); `build.bat` đóng gói sạch trong `build\adm-01-package-qa` (`NgocRongOnline.jar` 1.482.062 byte). Còn chờ test thực tế trên client. Xem [plan ADM-01](docs/plans/ADM-01-menu-chon-de-tu-admin.md).

### 16/12/2026 · P2-12 · Icon theo mức zoom và kiểm kê hiệu ứng bản đồ · Chờ client tích hợp

- Thêm [IconProvider](src/data/IconProvider.java) cho `DataGame.sendIcon` (`DataGame.java`): ưu tiên đọc file gốc `data/icon/x<zoom>` nếu có, tự fallback từ `data/icon/x4` và scale đúng tỷ lệ `1:2:3:4` (ARGB bilinear, tối thiểu `1x1`) kèm cache LRU tối đa `4.096` mục cho client `x1–x3` (khắc phục lỗi mất hình nhân vật/NPC/avatar trên client `Mod Vũ Đăng V231` chạy ở `zoomLevel = 2`). Không gửi gói `-67` rỗng khi thiếu icon cả ở `x4` hoặc file PNG hỏng; kiểm tra `bgItem`/`effItem` khác null trước khi ghi trong `Zone.mapInfo`.
- Kiểm kê toàn bộ `data/icon/x4` (`14.847` PNG hợp lệ; đủ 100% `11.775` icon của `1.689` bộ `part`, chỉ thiếu `6` ID phụ trong DB gồm `item 673` và avatar `5` NPC custom), `data/mob/x1..x4` (`107` file, thiếu `10` quái `90, 91, 109..116`), `eff_map` (`111` file `0..110` hợp lệ, `52` map `111..163` chưa có hiệu ứng), `item_bg_map_data` (`177` file hợp lệ, `9` map thiếu nền) và `tile_map_data` (`8` map thiếu địa hình).
- `test/run-tests.ps1` đạt **`PASS: 1163 assertions`** (thêm `testIconProviderAndMapAssets`; bỏ qua ca symlink Windows của `P0-04`); `build.bat` đóng gói sạch trong `build\p2-12-package-qa` (`NgocRongOnline.jar` 1.480.721 byte). Còn chờ rebuild JAR, khởi động lại server và kiểm thử trực tiếp trên client `x1–x4`. Xem [plan P2-12](docs/plans/P2-12-icon-hieu-ung-map.md).

### 16/12/2026 · P2-04 · Chế tạo Thiên Sứ chỉ xảy ra khi xác nhận · Chờ DB/client tích hợp

- Thống nhất một định nghĩa công thức `AngelCraftRecipe` (`1` Công thức `1071..1073`/`1084..1086`, `999` Mảnh Thiên Sứ, `1` Đá nâng cấp, `1` Đá may mắn, phí `10.000.000` vàng, cộng thêm `0–15%` chỉ số chiến đấu `{0, 14, 22, 23, 47}` và giữ nguyên option `21` yêu cầu sức mạnh).
- Tách `CheTaoTrangBiThienSu.showInfoCombine` chỉ hiển thị menu (tuyệt đối không trừ đồ/vàng lúc xem trước), sửa `CheTaoTS`/`craft` khóa `inventory` đọc lại trạng thái thật và ghi `PlayerDAO.updateTradeInventory` trong cùng `JdbcTransaction`, chặn chỉ số túi trùng/ngoài biên ở `CombineService` và kiểm tra ngữ cảnh ở `Whis.confirmMenu`.
- `test/run-tests.ps1` đạt **`PASS: 1120 assertions`** (thêm `testAngelEquipmentCrafting`; bỏ qua ca symlink Windows của `P0-04`), `build.bat` đóng gói sạch trong `build\p2-04-package-qa` (`NgocRongOnline.jar` 1.476.798 byte). Còn chờ test client + DB thật. Xem [plan P2-04](docs/plans/P2-04-che-tao-thien-su.md).

### 16/12/2026 · P2-03 · Đếm ngược bảo trì đúng đơn vị · Chờ kiểm thử tích hợp

- Thống nhất `Maintenance.startAfter(long, TimeUnit)` (đưa `start(int)` và `startNew(int)` về cùng đơn vị giây thay vì gán cứng `2` giây), tách trạng thái báo trước (`isScheduled`) khỏi `isRunning` để người chơi vẫn cập nhật trong thời gian đếm ngược, tính thời gian còn lại theo `deadlineMillis`, chặn gọi lặp/đóng hai lần bằng `AtomicBoolean`, và đổi nút quản trị thành `"Bảo trì\n30 giây"` (`Command.java`, `NpcFactory.java`).
- `test/run-tests.ps1` đạt **`PASS: 1058 assertions`** (thêm `testMaintenanceCountdown` cho các mốc 2/30/60/120 giây bằng đồng hồ giả, trễ nhịp 95 giây, gọi song song, ngắt bằng `startImmediately()`, và ca bỏ qua symlink trên Windows); `build.bat` đóng gói thành công trong `build\p2-03-package-qa` (`NgocRongOnline.jar` 1.468.198 byte), `git diff --check` sạch.
- Còn chờ diễn tập chạy tắt server/client thực tế cùng `P1-10`. Xem [plan P2-03](docs/plans/P2-03-bao-tri-dem-nguoc.md).

### 15/12/2026 · P2-01 · Giftcode đúng hạn, đủ quà và không mất lượt · Chờ DB/client tích hợp

- Nạp từng giftcode độc lập và từ chối cấu hình JSON, template, option, ngày, số lượng hoặc ID trùng không hợp lệ. Thời gian nhận dùng `datecreate <= now < expired`; `count_left = -1` vẫn không giới hạn.
- Chuẩn bị toàn bộ quà trước khi ghi. Lượt, ví, túi và lịch sử nhân vật dùng cùng transaction; RAM đổi sau commit. Vàng dùng trần 200 tỷ, ngọc/ngọc khóa 200 triệu; phần thưởng vượt trần hoặc thiếu chỗ bị từ chối nguyên gói.
- Bỏ sáu giftcode mẫu có quà quá lớn/JSON sai khỏi `nro.sql`; không tự sửa DB cũ. Xem [hướng dẫn giftcode](docs/giftcode.md) và [plan P2-01](docs/plans/P2-01-giftcode.md).
- `test/run-tests.ps1` đạt **1.019 assertions**; bỏ qua kiểm tra symlink trên Windows. JDBC giả lập kiểm tra rollback, code vô hạn, nhận lặp và hai người tranh lượt cuối. `build.bat` thành công trên bản sao tạm; JAR 1.465.541 byte. Chưa có DB/client tích hợp nên task vẫn chờ nghiệm thu.

### 15/12/2026 · DOC-01 · Quy trình làm task · Done

- Thêm [quy tắc dự án](AGENTS.md), [mẫu plan](docs/plans/MAU.md) và [hướng dẫn](docs/README.md). Mỗi lượt làm việc đều phải cập nhật nhật ký, kể cả khi task còn mở.
- Đã kiểm tra các liên kết nội bộ, lệnh và diff. Trên mã hiện tại, `test/run-tests.ps1` đạt 979 assertion, bỏ qua một ca liên kết tượng trưng trên Windows. `build.bat` tạo JAR thành công trong bản sao riêng.
- [Kế hoạch và kết quả DOC-01](docs/plans/DOC-01-quy-trinh-task.md) ghi chi tiết kiểm tra. Năm mục ở hai lượt trước vẫn chờ nghiệm thu riêng.

### 15/12/2026 · P2-02, P2-05 · Rồng Thần và Đại hội võ thuật · Chờ kiểm thử

- Menu điều ước 1 sao chuyển theo vòng 1 → 2 → 3 → 1. Người triệu hồi có thể chọn nâng quần của mình hoặc đệ. Điều ước vàng cộng tối đa 10 tỷ, giới hạn tổng số dư ở 200 tỷ.
- Trận đấu tính 180 giây từ lúc bắt đầu thi đấu, lấy mức thưởng khi ghép trận và chặn quyết toán lặp.
- Lượt sửa này đã chạy `git diff --check`, chưa chạy build hoặc test. Cần thử các trang, giới hạn trang bị, hết giờ, mất kết nối, cả 5 hạng giải và các cách kết thúc trận. Quy tắc tiêu ngọc khi hết giờ hoặc ngắt kết nối còn chờ chốt.

### 15/12/2026 · P1-08, P2-06, P2-10 · Boss, trang bị và kẻ thù · Chờ kiểm thử

- Chuyển thời gian chờ của boss sang vòng cập nhật, sửa điều kiện gỡ mù và thông báo chết lặp. Giới hạn chỉ số boss kho báu sau khi nhân bằng `long`.
- Kiểm tra ô trang bị và chỗ trống trước khi cất đồ. Đối chiếu đúng ID khi thêm kẻ thù.
- Lượt sửa này đã chạy `git diff --check`, chưa chạy build hoặc test. Cần kiểm tra hồi sinh, người mới vào khu, cấp 1/10/11/110, rương đầy và dữ liệu sau đăng nhập lại.
