# Hướng dẫn làm task

Đọc [quy tắc dự án](../AGENTS.md) trước khi bắt đầu. [Kế hoạch P0–P2](../KE_HOACH_FIX_P0_P1_P2.md) chứa phạm vi và tiêu chí của từng mã. [Changelog](../CHANGELOG.md) ghi lịch sử các lượt làm việc.

Xem [hướng dẫn vận hành giftcode](giftcode.md) để tạo mã, kiểm tra quà và xử lý an toàn dữ liệu cũ.

## Bắt đầu hoặc tiếp tục

1. Tìm mã task trong kế hoạch, changelog và `docs/plans/`. Nếu chưa có mã, chọn một mã ngắn chưa dùng, ví dụ `DOC-02`.
2. Đọc mã và test liên quan. Nếu là việc đang làm, đối chiếu nhật ký gần nhất với diff hiện tại.
3. Sao chép [mẫu plan](plans/MAU.md) thành `docs/plans/<MA-TASK>-<ten-ngan>.md` hoặc cập nhật plan đã có. Ghi phương án và các ca thử trước khi sửa mã. Có thể tham khảo [plan DOC-01](plans/DOC-01-quy-trinh-task.md).
4. Khi sửa xong, thực hiện các kiểm tra bên dưới. Ghi rõ lỗi, cách sửa và kết quả chạy lại.

## Kiểm tra tại thư mục gốc

Chạy trong PowerShell với JDK hỗ trợ Java 17. Dự án dùng các thư viện trong `lib/`.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\test\run-tests.ps1
```

[Script kiểm thử](../test/run-tests.ps1) biên dịch mã và test với `--release 17` vào `build/qa-tests/`, sau đó chạy [TestSuite](../test/TestSuite.java) với assertion bật. Khi thêm ca tự động, bảo đảm `TestSuite.main` gọi tới ca đó. Đọc mã thoát, dòng `PASS`, mọi dòng `SKIP` và lỗi trên console. Ghi kết quả mới nhất, kể cả khi tổng số assertion giống lần trước.

```powershell
.\build.bat
```

[Script đóng gói](../build.bat) cần `javac` và `jar.exe`, có lệnh `pause` và ghi vào `dist/`. Khi chỉ kiểm tra đóng gói, có thể sao chép `src/`, `lib/` và `build.bat` hiện tại sang một thư mục tạm trống rồi chạy ở đó để tránh ghi đè JAR đang được Git theo dõi. Kiểm tra mã thoát, thông báo thành công và file `dist/NgocRongOnline.jar` vừa tạo.

```powershell
git status --short
git diff
git diff --check
git diff --cached --check
```

Đọc riêng các file mới chưa được Git theo dõi. Đối với Markdown, mở các liên kết tương đối từ thư mục chứa file và đối chiếu tên file, lớp, lệnh với dự án.

## Chọn kiểm tra theo thay đổi

| Phạm vi | Bằng chứng cần ghi vào plan |
|---|---|
| Logic game, menu, NPC | Ca đúng, sai, sát biên, hủy và xác nhận lặp. Nếu sửa giao diện hoặc gói tin, ghi phiên bản client và kết quả chơi thử. |
| Ví, vật phẩm, lưu DB | So sánh số dư, số lượng và option trước/sau, sau đăng nhập lại và sau lỗi ghi. Với giao dịch hai bên, đối chiếu cả hai người và lịch sử. Dùng DB thử tách biệt. |
| Luồng, thời gian, bảo trì | Ghi thời lượng thực, số lần thực thi, kết quả khi gọi đồng thời và dữ liệu sau khởi động lại nếu liên quan. |
| Tài liệu | Đường dẫn, liên kết, lệnh, ví dụ và trạng thái phải khớp mã hiện tại. |

Ví dụ, nếu script in `PASS` và bỏ qua thử nghiệm liên kết tượng trưng, ghi riêng ca bỏ qua. P0-04 vẫn chờ kiểm thử liên kết nếu chưa có bằng chứng khác cho tiêu chí đó.

## Ghi nhận cuối mỗi lượt

Thêm mục mới ở đầu phần **Chưa phát hành** của changelog. Ghi cả khi tiếp tục cùng một task trong cùng ngày. Dùng mẫu sau và thay toàn bộ phần trong dấu ngoặc nhọn.

```markdown
### <dd/mm/yyyy> · <Mã task> · <Tên ngắn> · <Trạng thái>

- <Thay đổi và tác động đến người dùng hoặc vận hành>
- <Lệnh đã chạy, kết quả, lỗi và ca bỏ qua hoặc lý do chưa kiểm tra>
- <Việc còn thiếu và cách tiếp tục, nếu có>
- [Kế hoạch](docs/plans/<ten-file>.md) · [Tài liệu](docs/<ten-file>.md)
```

Cập nhật tài liệu tính năng hoặc vận hành để người khác biết cách dùng, cách kiểm tra và xử lý lỗi. Nếu chỉ thay đổi nội bộ, ghi ảnh hưởng kỹ thuật và cách kiểm tra trong plan. Đối chiếu từng tiêu chí trước khi đổi trạng thái theo [quy tắc đóng task](../AGENTS.md).
