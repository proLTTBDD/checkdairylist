# Báo cáo Kiểm thử, Test Case và Ghi nhận lỗi – DailyFlow

Tài liệu tổng hợp bộ ca kiểm thử chức năng (Test Case), kết quả kiểm thử tự động (Unit Test & API Script) và nhật ký các lỗi đã phát hiện – khắc phục trong quá trình hoàn thiện ứng dụng **DailyFlow**.

---

## 1. Bảng Test Case kiểm thử chức năng (Manual & API)

| Mã TC | Nhóm chức năng | Kịch bản kiểm thử | Dữ liệu đầu vào | Kết quả mong đợi | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **TC01** | Đăng ký | Đăng ký tài khoản hợp lệ | Username `user01`, email hợp lệ, pass `123456`, khớp xác nhận | Trả `201 Created`, tự tạo 3 danh mục mặc định (*Học tập, Công việc, Cá nhân*), chuyển về Đăng nhập kèm banner thành công | Pass |
| **TC02** | Đăng ký | Đăng ký trùng email đã tồn tại | Email `admin@gmail.com` | Trả `409 Conflict`, hiện thông báo *"Email đã được sử dụng"* | Pass |
| **TC03** | Đăng ký | Bỏ trống hoặc nhập mật khẩu xác nhận không khớp | Pass `123456`, Confirm `12345` | Chặn ngay tại client, hiện lỗi đỏ dưới ô `TextInputLayout` | Pass |
| **TC04** | Đăng nhập | Đăng nhập đúng tài khoản | `admin@gmail.com` / `3977933@Tt` | Trả `200 OK` kèm JWT, lưu token vào `TokenStore`, mở `TaskListActivity` | Pass |
| **TC05** | Đăng nhập | Nhập sai mật khẩu / sai email | `admin@gmail.com` / `sai123` | Trả `401 Unauthorized`, thông báo chung *"Email hoặc mật khẩu không đúng"* | Pass |
| **TC06** | Đăng nhập | Tắt mở lại app khi đã đăng nhập | Mở lại app không bấm đăng xuất | Tự đọc token hợp lệ và vào thẳng `TaskListActivity` | Pass |
| **TC07** | Danh mục | Thêm danh mục mới có chọn màu | Tên *"Đồ án"*, màu `#2196F3` | Lưu xuống DB (`201`), hiển thị trên danh sách danh mục và bảng chọn ở màn chính | Pass |
| **TC08** | Danh mục | Xóa danh mục đang chứa công việc | Xóa danh mục *"Đồ án"* | Danh mục bị xóa (`204`); công việc bên trong vẫn còn nguyên, `category_id` chuyển về `NULL` (*Chưa phân loại*) | Pass |
| **TC09** | Bảo mật | Tài khoản A gọi API xóa danh mục / công việc của tài khoản B | Token user A + `id` của user B | Trả `403 Forbidden`, không sửa/xóa được dữ liệu | Pass |
| **TC10** | Công việc | Thêm nhanh qua thanh Quick Add | Gõ *"Nộp báo cáo"* + bấm `+` | Tạo việc với ngày hôm nay, trạng thái `TODO`, mức `MEDIUM`, hiện banner *"Đã lưu công việc mới"* | Pass |
| **TC11** | Công việc | Thêm/Sửa chi tiết công việc có hẹn giờ | Tiêu đề, mô tả, ngày hôm nay, giờ `14:30`, ưu tiên Cao | Lưu DB (`200/201`), đặt lịch `AlarmManager`, quay về danh sách kèm banner giờ nhắc | Pass |
| **TC12** | Công việc | Đánh dấu hoàn thành / Gắn sao ưu tiên 1 chạm | Bấm checkbox tròn / icon ngôi sao | Gạch ngang tiêu đề, đẩy việc `DONE` xuống cuối, đẩy việc `HIGH` lên đầu, cập nhật phân số đếm | Pass |
| **TC13** | Tìm kiếm & Lọc | Tìm kiếm không dấu & lọc theo danh mục/chip | Gõ `bao cao` trên thanh tìm kiếm | Khớp công việc *"Báo cáo cuối kỳ"* dù không gõ dấu | Pass |
| **TC14** | Dashboard | Mở bảng Thống kê tiến độ theo ngày | Bấm `...` → *Thống kê tiến độ* (hoặc chạm vào phân số `0/3`) | Gọi `GET /api/v1/dashboard/summary`, hiển thị đúng `total`, `todo`, `inProgress`, `done` và thanh tiến độ `%` | Pass |
| **TC15** | Dashboard | Đổi ngày xem thống kê trên Dashboard | Chọn một ngày không có công việc | Hiển thị `0` ở các chỉ số và `0%` (không lỗi chia cho 0) | Pass |
| **TC16** | Nhắc việc | Chuông báo khi đến giờ hẹn (app đang tắt) | Hẹn việc sau 2 phút, vuốt ẩn app | Đúng giờ phát thông báo có chuông + rung qua `ReminderReceiver` | Pass |
| **TC17** | Nhắc việc | Bấm *Hoàn thành* ngay trên thanh thông báo | Chạm nút *Hoàn thành* trên notification | `ReminderReceiver` gọi API cập nhật `DONE` bằng `goAsync()`, đóng thông báo và hủy nhắc lại | Pass |
| **TC18** | Phiên hết hạn | Gửi yêu cầu khi token sai hoặc hết hạn 24h | Token không hợp lệ | Nhận `401`, xóa `TokenStore`, hủy báo thức và đẩy về `LoginActivity` kèm banner cảnh báo | Pass |
| **TC19** | Danh mục | Bỏ trống tên danh mục khi thêm mới | Để trống ô tên, bấm *Lưu* | Chặn ngay tại client, hiện lỗi đỏ *"Vui lòng nhập tên danh mục"* dưới `TextInputLayout`, không gửi API | Pass |
| **TC20** | Công việc | Xóa công việc đã hẹn giờ | Mở chi tiết công việc → bấm *Xóa* → xác nhận | Gọi `DELETE /api/v1/tasks/{id}` (`204`), xóa khỏi danh sách, gọi `ReminderScheduler.cancel()` hủy báo thức và hiện banner đã xóa | Pass |
| **TC21** | Nhắc việc | Bấm *Tạm hoãn 15 phút* (Snooze) & kiểm tra thông báo quá hạn | Chạm nút *Tạm hoãn 15 phút* trên notification; mở app khi có task quá hạn | Đóng thông báo hiện tại, `ReminderScheduler.snooze()` đặt lịch nhắc lại sau 15 phút; hiển thị thông báo tổng hợp việc quá hạn (`id = 8888`) | Pass |
| **TC22** | Giao diện | Đổi chủ đề (Theme) và tắt mở lại app | Bấm `...` → *Đổi chủ đề giao diện* → chọn 1 trong 6 theme (vd *Đại dương*) | Giao diện đổi màu tức thì; tắt mở lại app vẫn giữ đúng chủ đề đã lưu trong `SharedPreferences` | Pass |
| **TC23** | Đăng xuất | Đăng xuất chủ động từ menu tùy chọn | Bấm `...` → *Đăng xuất tài khoản* → xác nhận | Xóa JWT trong `TokenStore`, hủy toàn bộ báo thức đang hẹn và thông báo quá hạn, chuyển về `LoginActivity` | Pass |

---

## 2. Danh sách Unit Test & Script kiểm thử tự động

| Thành phần | File kiểm thử | Phạm vi kiểm tra |
| :--- | :--- | :--- |
| Backend – Auth | `backend/src/test/java/com/dailyflow/auth/AuthServiceTest.java` | Băm mật khẩu BCrypt, tạo 3 danh mục mặc định, chặn trùng email, sinh & giải mã JWT, từ chối sai mật khẩu (4 test) |
| Backend – Task | `backend/src/test/java/com/dailyflow/task/TaskServiceTest.java` | Gán giá trị mặc định khi tạo, giữ nguyên thuộc tính khi sửa, chặn xem/gán danh mục chéo người dùng `403`, báo không tìm thấy `404` (5 test) |
| Backend – Category | `backend/src/test/java/com/dailyflow/category/CategoryControllerTest.java` | Lấy danh sách theo user, màu mặc định khi bỏ trống, xóa danh mục chính chủ, chặn xóa chéo user `403`, báo `404` (5 test) |
| Backend – Dashboard | `backend/src/test/java/com/dailyflow/dashboard/DashboardControllerTest.java` | Làm tròn tỷ lệ hoàn thành (`2/3 -> 67%`), xử lý 0 công việc (`0%`), mặc định ngày hôm nay khi không truyền tham số `date` (3 test) |
| Android – Thời gian | `app/src/test/java/vn/edu/baicuoikynhom5/TimeUtilTest.java` | Cắt định dạng `HH:mm`, đổi khoảng thời gian sang tiếng Việt, đếm ngược trạng thái `DONE`, kiểm tra đầu vào `null` (4 test) |
| Android – Bộ gõ Telex | `app/src/test/java/vn/edu/baicuoikynhom5/VietnameseTelexHelperTest.java` | Chuyển đổi dấu Telex, giữ nguyên từ tiếng Anh (`tasks`, `spring`, `bugs`...), thêm dấu câu tự động (3 test) |
| Integration API | `scripts/test-api.ps1` | Chạy tuần tự toàn bộ luồng thật `health -> register -> login -> categories -> tasks CRUD -> dashboard/summary` |

---

## 3. Nhật ký Ghi nhận lỗi và Khắc phục (Bug Report)

| Mã lỗi | Màn hình / Thành phần | Mô tả hiện tượng lỗi | Nguyên nhân gốc | Cách khắc phục | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **BUG01** | `LoginActivity`, `RegisterActivity` | Nhập mật khẩu rồi bấm ẩn/hiện (icon con mắt) thì chữ bị khuất một nửa hoặc đăng nhập báo sai dù nhập đúng | Bàn phím gửi ký tự xuống dòng `\n` lọt vào cuối `EditText`; khi đổi `TransformationMethod` sang `null`, ô nhập chuyển sang cuộn dòng 2 và gửi kèm `\n` lên server | Gắn `InputFilter` chặn `\r`/`\n`, dùng `SingleLineTransformationMethod` khi hiện mật khẩu và cắt ký tự xuống dòng trước khi gọi API | Đã sửa |
| **BUG02** | `ApiClient` | Chạy trên máy ảo Android bị báo *"Không kết nối được server"* dù Backend đang chạy | `BASE_URL` ghi cứng địa chỉ IP LAN của máy khác (`192.168.1.59`) thay vì `10.0.2.2` của Emulator | Viết hàm `isEmulator()` kiểm tra `android.os.Build` để tự chọn `http://10.0.2.2:8080/api/v1/` trên máy ảo và IP LAN trên máy thật | Đã sửa |
| **BUG03** | `TaskEditActivity` | Khi bấm *Lưu việc*, thông báo `Toast` mặc định chứa emoji thô và bị che bởi nút FAB ở góc dưới | Dùng `Toast.makeText` mặc định của Android ngay trước khi gọi `finish()` | Xây dựng lớp `UiNotifier` dạng Floating Pill Banner trượt từ trên xuống, có cơ chế `queueForNextScreen` / `consumePending` hiển thị mượt trên màn hình đích | Đã sửa |
| **BUG04** | `TaskListActivity` | Bảng chọn danh mục, đổi chủ đề và menu tùy chọn dùng `AlertDialog` mặc định màu trắng vuông, thiếu đồng bộ với nền giao diện | Sử dụng `AlertDialog.Builder` chuẩn hệ thống chưa tùy biến layout | Tạo bộ `UiDialogs` chuẩn hóa `BottomSheetDialog` bo góc `24dp` và hộp thoại xác nhận đồng bộ màu thương hiệu | Đã sửa |
| **BUG05** | `TaskListActivity` | Không mở được Dashboard thống kê từ giao diện ứng dụng dù Backend đã có API `/dashboard/summary` | Đã khai báo `ApiService.getSummary()` nhưng chưa nối vào nút menu và giao diện hiển thị | Thêm hộp thoại `dialog_dashboard.xml` và hàm `showDashboardDialog()` gọi trực tiếp `GET /api/v1/dashboard/summary`, mở nhanh từ menu `...` hoặc bấm vào phân số đếm tiến độ | Đã sửa |
| **BUG06** | `ReminderScheduler` | Trên Android 12+ (API 31+) có nguy cơ văng `SecurityException` khi đặt báo thức nếu người dùng tắt quyền *Alarms & reminders* | Gọi trực tiếp `setExactAndAllowWhileIdle` mà không kiểm tra quyền runtime | Kiểm tra `am.canScheduleExactAlarms()` trước khi đặt; nếu chưa cấp quyền thì tự chuyển sang `setAndAllowWhileIdle` | Đã sửa |
| **BUG07** | `VietnameseTelexHelper` | Khi gõ các từ tiếng Anh có đuôi `s`, `f`, `r`, `x`, `j` (như `tasks`, `bugs`, `spring`) dễ bị biến thành chữ có dấu tiếng Việt | Quy tắc Telex áp dụng đồng loạt không phân biệt vần tiếng Anh | Bổ sung tập ngoại lệ và kiểm tra cấu trúc âm tiết tiếng Việt, kèm test case xác nhận trong `VietnameseTelexHelperTest` | Đã sửa |
| **BUG08** | `TaskListActivity` (Dashboard) | Tiêu đề ngày trên hộp thoại Dashboard hiển thị bị lặp chuỗi *"Hôm nay (Hôm nay)"* khi xem thống kê ngày hiện tại | Hàm `TimeUtil.prettyDate()` tự trả về chuỗi `"Hôm nay"` cho ngày hiện tại, nhưng `showDashboardDialog()` lại ghép thêm tiền tố `"Hôm nay (" + pretty + ")"` | Định dạng trực tiếp `dateParam` sang `dd/MM/yyyy` trong `showDashboardDialog()` để hiển thị rõ *"Hôm nay (03/12/2026)"* và *"Ngày dd/MM/yyyy"* cho các ngày khác | Đã sửa |
