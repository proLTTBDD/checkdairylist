# DailyFlow – Tổng quan tính năng & Hướng dẫn vấn đáp (Dành cho cả nhóm 5)

> 💡 **Tài liệu chuẩn bị bảo vệ đồ án:** Đọc kỹ tài liệu này trước buổi vấn đáp. Mỗi mục ghi rõ: **tính năng gì → nằm ở file nào → hoạt động ra sao → cách trả lời câu hỏi của Giảng viên**.
> Cẩm nang vấn đáp 25 câu hỏi chi tiết: [HUONG_DAN_VAN_DAP_TOAN_DIEN.md](HUONG_DAN_VAN_DAP_TOAN_DIEN.md) · Tài liệu kiến trúc kỹ thuật: [TAI_LIEU_DU_AN.md](TAI_LIEU_DU_AN.md) · Hợp đồng API: [API.md](API.md) · Hướng dẫn cài đặt: [SETUP.md](SETUP.md)

---

## 1. DailyFlow là gì?
**DailyFlow** là ứng dụng Android quản lý công việc và thời gian cá nhân thông minh theo chuẩn thiết kế **Material 3 & Modern Aesthetic UI**. 
Người dùng đăng ký/đăng nhập tài khoản, tạo công việc có **ngày + giờ tự chọn trực tiếp**, thêm nhanh công việc với thanh **Quick Add** 1 giây, đánh dấu việc quan trọng 1 chạm bằng **Ngôi sao tím (Star Priority)**, quản lý trạng thái bằng **Checkbox tròn tím thanh lịch**, chuyển đổi linh hoạt giữa **2 phong cách giao diện (Mộng mơ Pastel Gradient & Tối giản Minimalist Light)**, được **nhắc nhở bằng chuông báo + rung** đúng giờ, **thông báo cảnh báo ngay khi vào app nếu có việc trễ hạn**, **BottomSheet thao tác nhanh 1 chạm (Hoàn thành / Chưa xong / Xóa việc)**, và **tự động hỏi lại "Bạn đã hoàn thành chưa?"** sau 15 phút. Toàn bộ dữ liệu được đồng bộ hóa tức thì với Backend **Spring Boot 3.3.5 (Java 21)** và lưu trữ trên **MySQL 8.4 (Docker)**.

```
[Android Client - Java / Material 3 / Modern Aesthetic]
       │
       ▼  RESTful JSON API + JWT Bearer Token (Retrofit + OkHttp)
[Spring Boot 3.3.5 Backend (Java 21 / Spring Security 6.3)]
       │
       ▼  JPA / Hibernate 6 + HikariCP
[MySQL 8.4 Server (Docker Container `dailyflow-mysql`)]
```

---

## 2. Toàn bộ tính năng trong ứng dụng & File nguồn tương ứng

| # | Nhóm tính năng | Mô tả chi tiết & Điểm nổi bật | File Client (Android) | API Backend tương ứng |
|---|---|---|---|---|
| **1** | **Xác thực & Bảo mật (Auth)** | Đăng ký tài khoản (validate email, username, pass ≥ 6 ký tự; báo lỗi tiếng Việt nếu trùng). Đăng nhập cấp JWT 24h, tự động lưu token SharedPreferences để duy trì đăng nhập. | [LoginActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/LoginActivity.java)<br>[RegisterActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/RegisterActivity.java)<br>[TokenStore.java](../app/src/main/java/vn/edu/baicuoikynhom5/api/TokenStore.java) | `POST /api/v1/auth/register`<br>`POST /api/v1/auth/login`<br>`GET /api/v1/users/me` |
| **2** | **Giao diện Modern Aesthetic & Dual Theme** | Hỗ trợ song song 2 phong cách thẩm mỹ: **Mộng mơ (Pastel Gradient tím hồng glassmorphism)** và **Tối giản (Minimalist Light trắng phớt tím lavender)**. Chuyển đổi mượt mà qua menu `...` và lưu lại tự động. | [activity_task_list.xml](../app/src/main/res/layout/activity_task_list.xml)<br>[TaskListActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskListActivity.java)<br>[colors.xml](../app/src/main/res/values/colors.xml) | – (Client Theme Switcher) |
| **3** | **Thanh Thêm Nhanh (Quick Add Task)** | Khung nhập bo tròn pill (`Thêm nhanh công việc...`): Người dùng chỉ cần gõ tên việc và bấm Enter trên bàn phím hoặc nút `+` để tạo việc ngay lập tức trong 1 giây mà không cần rời màn hình chính. | [activity_task_list.xml](../app/src/main/res/layout/activity_task_list.xml)<br>[TaskListActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskListActivity.java) | `POST /api/v1/tasks` |
| **4** | **Phân số Đếm Hoàn thành Thời gian thực** | Hiển thị cạnh tiêu đề danh mục (ví dụ `0/9`, `2/3`, `3/3`), tự động nhảy số theo thời gian thực khi người dùng hoàn thành hoặc thêm bớt công việc. | [activity_task_list.xml](../app/src/main/res/layout/activity_task_list.xml)<br>[TaskListActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskListActivity.java) | – (Client calculation) |
| **5** | **Thẻ công việc (Task Card) Bo góc 18dp** | Checkbox tròn tím (viền rỗng khi chưa xong, tím đặc có tích trắng khi xong), tiêu đề gạch ngang khi hoàn thành, dòng phụ hiển thị danh mục, ngày giờ hẹn và đếm ngược/quá hạn thời gian thực. | [item_task.xml](../app/src/main/res/layout/item_task.xml)<br>[TaskAdapter.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskAdapter.java) | `GET /api/v1/tasks` |
| **6** | **Gắn sao việc quan trọng 1 chạm (Star Priority)** | Nút sao ở bên phải mỗi thẻ: bấm 1 chạm đổi mức ưu tiên giữa `HIGH` (sao tím đặc) và `MEDIUM` (sao viền), tự động đẩy việc quan trọng lên đầu danh sách. | [TaskAdapter.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskAdapter.java)<br>[TaskListActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskListActivity.java) | `PUT /api/v1/tasks/{id}` |
| **7** | **Đổi trạng thái 1 chạm & Xóa nhanh** | Bấm vào vòng tròn checkbox để đổi trạng thái `TODO <-> DONE`. Giữ lâu vào thẻ công việc (Long-click) hiển thị hộp thoại xác nhận xóa việc. | [TaskAdapter.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskAdapter.java)<br>[TaskListActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskListActivity.java) | `PATCH /api/v1/tasks/{id}/status`<br>`DELETE /api/v1/tasks/{id}` |
| **8** | **Tìm kiếm Từ khóa Thời gian thực** | Bấm icon kính lúp góc phải mở thanh tìm kiếm trực tiếp, lọc kết quả tức thì theo tiêu đề và nội dung công việc khi người dùng đang gõ. | [activity_task_list.xml](../app/src/main/res/layout/activity_task_list.xml)<br>[TaskListActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskListActivity.java) | – (Local TextWatcher filter) |
| **9** | **Bộ lọc thông minh (Horizontal Filter Chips)** | Dải chip cuộn ngang bo tròn 16dp: *Tất cả, Hôm nay, ⭐ Quan trọng, Chưa xong, Đã hoàn thành* giúp lọc tức thì không cần tải lại toàn trang. | [TaskListActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskListActivity.java) | – (tối ưu filter local) |
| **10** | **Khung ngày giờ tự chọn trực quan (1 chạm)** | Thẻ chọn ngày `cardPickDate` mở `MaterialDatePicker` và thẻ chọn giờ `cardPickTime` mở `MaterialTimePicker` kiểu 24h. Có nút chuyển về `[Cả ngày]` 1 chạm. | [activity_task_edit.xml](../app/src/main/res/layout/activity_task_edit.xml)<br>[TaskEditActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskEditActivity.java) | `POST /api/v1/tasks`<br>`PUT /api/v1/tasks/{id}` |
| **11** | **Cảnh báo công việc Quá hạn ngay khi vào App** | Khi người dùng mở app (`onResume`), hệ thống tự động quét và đếm số lượng việc chưa xong đã qua giờ hẹn để phát thông báo chuông + rung cảnh báo. | [NotificationHelper.java](../app/src/main/java/vn/edu/baicuoikynhom5/reminder/NotificationHelper.java)<br>[TaskListActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskListActivity.java) | – (Client calculation) |
| **12** | **BottomSheet Thao tác nhanh chi tiết** | Bấm vào thân thẻ công việc mở BottomSheet trượt từ dưới lên hiển thị chi tiết, nút [✓ Đánh dấu HOÀN THÀNH], [✏️ Chỉnh sửa chi tiết] và [🗑️ Xóa việc]. | [dialog_task_action.xml](../app/src/main/res/layout/dialog_task_action.xml)<br>[TaskListActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskListActivity.java) | `PATCH /api/v1/tasks/{id}/status`<br>`DELETE /api/v1/tasks/{id}` |
| **13** | **Bộ gõ Tiếng Việt Telex hoàn thiện** | Xử lý đầy đủ quy tắc Telex (`aa->â`, `aw->ă`, `ee->ê`, `oo->ô`, `ow->ơ`, `uw->ư`, `dd->đ`, dấu thanh `s, f, r, x, j`). Hỗ trợ gõ dấu tiếng Việt mượt mà từ bàn phím PC trên máy ảo Android Emulator. | [VietnameseTelexHelper.java](../app/src/main/java/vn/edu/baicuoikynhom5/VietnameseTelexHelper.java) | – (Chuẩn hóa UTF-8) |
| **14** | **Nhắc việc chuông báo + rung (Alarm & Sound)** | Đúng giờ hẹn, hệ thống phát thông báo khẩn cấp có âm thanh chuông báo mặc định của Android và rung điện thoại kể cả khi tắt app qua `AlarmManager`. | [ReminderScheduler.java](../app/src/main/java/vn/edu/baicuoikynhom5/reminder/ReminderScheduler.java)<br>[ReminderReceiver.java](../app/src/main/java/vn/edu/baicuoikynhom5/reminder/ReminderReceiver.java) | – (Android AlarmManager) |
| **15** | **Tự động hỏi "Bạn đã hoàn thành chưa?"** | 15 phút sau giờ hẹn, gửi thông báo hỏi tiến độ kèm 2 nút bấm: **[Đã xong]** (tự động gọi API cập nhật lên DONE) và **[Nhắc lại 15p]**. | [ReminderReceiver.java](../app/src/main/java/vn/edu/baicuoikynhom5/reminder/ReminderReceiver.java)<br>[NotificationHelper.java](../app/src/main/java/vn/edu/baicuoikynhom5/reminder/NotificationHelper.java) | `PATCH /api/v1/tasks/{id}/status` |
| **16** | **Quản lý danh mục cá nhân** | Tự động tạo 3 danh mục mặc định khi đăng ký (*Học tập, Công việc, Cá nhân*). Hỗ trợ xem, tạo mới với mã màu hex và xóa danh mục. | [CategoryActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/CategoryActivity.java)<br>[item_category.xml](../app/src/main/res/layout/item_category.xml) | `GET/POST/DELETE /api/v1/categories` |
| **17** | **Đăng xuất & An toàn dữ liệu** | Hộp thoại xác nhận đăng xuất. Xóa sạch token, hủy toàn bộ lịch báo thức đang chờ trong hệ điều hành và điều hướng về Login. | [TaskListActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskListActivity.java) | – |

---

## 3. Kiến trúc Bộ chọn Ngày & Giờ trực quan (1 chạm)
Người dùng không bị ép buộc vào các khung giờ mẫu mà hoàn toàn chủ động:
1. **Thẻ chọn ngày (`cardPickDate`):**
   - Mặc định hiển thị ngày hôm nay (`Hôm nay (dd/MM/yyyy)`) hoặc ngày đang lọc từ màn hình danh sách.
   - Bấm 1 chạm vào thẻ để mở `MaterialDatePicker` chọn ngày bất kỳ.
2. **Thẻ chọn giờ (`cardPickTime`) & nút `[Cả ngày]`:**
   - **Thẻ giờ tương tác (`cardPickTime`)**: Bấm vào là mở trực tiếp hộp thoại `MaterialTimePicker` kiểu 24h để người dùng tự chọn/nhập giờ và phút chính xác.
   - **Nút `[Cả ngày]` (`btnClearTime`)**: Xuất hiện bên cạnh thẻ giờ khi đã chọn giờ; người dùng bấm vào là xóa giờ đã chọn (chuyển về việc cả ngày không hẹn chuông).
3. **Hiển thị đếm ngược thời gian thực trên Danh sách (`TaskAdapter`):**
   - Ở danh sách công việc, mỗi thẻ tự động tính toán và hiển thị đếm ngược (`Còn ...`, `Quá hạn ...`) qua `TimeUtil.countdown(task)`, đồng thời được làm mới tự động mỗi 30 giây.

---

## 4. Cơ chế Canh giờ & Chuông báo thức (AlarmManager + Notification)
1. **Đặt lịch hẹn:** Khi tạo/sửa task có ngày + giờ trong tương lai, `ReminderScheduler.schedule(task)` được gọi:
   - Sử dụng `AlarmManager.setExactAndAllowWhileIdle()` để đánh thức CPU đúng mili-giây kể cả trong Doze Mode (tự động fallback về `setAndAllowWhileIdle()` nếu thiết bị Android 12+ chưa cấp quyền exact alarm).
   - Đặt **Báo thức 1 (Đúng giờ)**: `requestCode = task.id * 10 + 5` (`TYPE_START = 0`) → Phát chuông báo "⏰ Đến giờ làm việc rồi!".
   - Đặt **Báo thức 2 (Sau 15 phút)**: `requestCode = task.id * 10 + 6` (`TYPE_CHECK = 1`) → Phát thông báo "✅ Bạn đã hoàn thành chưa?" kèm 2 Action Buttons (`salt = 1` cho nút Đã xong, `salt = 2` cho nút Nhắc lại).
2. **Kênh thông báo (Notification Channel):**
   - Channel ID: `dailyflow_reminder`, Tên: `Nhắc việc DailyFlow`.
   - Mức độ ưu tiên: `NotificationManager.IMPORTANCE_HIGH`.
   - Bật rung: `enableVibration(true)` và gắn chuông mặc định: `RingtoneManager.TYPE_NOTIFICATION`.
3. **Xử lý ngầm (BroadcastReceiver):**
   - `ReminderReceiver` chạy khi AlarmManager kích hoạt, gọi `NotificationHelper` tạo giao diện thông báo.
   - Nếu người dùng bấm **[Đã xong]** ngay trên thanh thông báo: `ReminderReceiver` dùng `goAsync()` chạy luồng nền gọi API `PATCH /tasks/{id}/status` với giá trị `DONE`, sau đó đóng thông báo và hủy báo thức nhắc lại.

---

## 5. Hướng dẫn ôn luyện vấn đáp bảo vệ đồ án
Nhóm vui lòng mở tài liệu chi tiết [HUONG_DAN_VAN_DAP_TOAN_DIEN.md](HUONG_DAN_VAN_DAP_TOAN_DIEN.md) để học kỹ:
- Bức tranh kiến trúc hệ thống 3 tầng.
- Phân chia vai trò 5 bạn khi đứng trước hội đồng chấm thi.
- 35 câu hỏi trúng tủ giảng viên thường hỏi nhất kèm câu trả lời chuẩn 10 điểm.
- Kịch bản demo 5 phút thuyết phục giảng viên chấm điểm tối đa.
