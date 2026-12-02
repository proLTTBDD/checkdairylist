# CẨM NANG TOÀN DIỆN DỰ ÁN DAILYFLOW & BỘ CÂU HỎI VẤN ĐÁP BẢO VỆ ĐỒ ÁN (NHÓM 5)

> 🎓 **Tài liệu học tập & bảo vệ đồ án:** Dành riêng cho 5 thành viên Nhóm 5. Tài liệu phân tích chuyên sâu từng dòng code, kiến trúc hệ thống, nguyên lý hoạt động và tổng hợp **35 câu hỏi vấn đáp giảng viên hay hỏi nhất** kèm câu trả lời chuẩn 10 điểm.

---

## MỤC LỤC
1. [Bức tranh toàn cảnh kiến trúc hệ thống (System Architecture)](#1-bức-tranh-toàn-cảnh-kiến-trúc-hệ-thống)
2. [Phân chia nhiệm vụ đề xuất cho 5 thành viên](#2-phân-chia-nhiệm-vụ-đề-xuất-cho-5-thành-viên)
3. [Phân tích chi tiết Tầng Android Client](#3-phân-tích-chi-tiết-tầng-android-client)
4. [Phân tích chi tiết Tầng Backend Spring Boot](#4-phân-tích-chi-tiết-tầng-backend-spring-boot)
5. [Phân tích chi tiết Tầng Cơ sở dữ liệu & Docker](#5-phân-tích-chi-tiết-tầng-cơ-sở-dữ-liệu--docker)
6. [Bộ 35 câu hỏi vấn đáp của Giảng viên & Cách trả lời đạt điểm tối đa](#6-bộ-35-câu-hỏi-vấn-đáp-của-giảng-viên)
7. [Kịch bản Demo chuẩn 5 phút cho buổi chấm điểm](#7-kịch-bản-demo-chuẩn-5-phút)

---

## 1. BỨC TRANH TOÀN CẢNH KIẾN TRÚC HỆ THỐNG

Dự án **DailyFlow** được xây dựng theo mô hình **Client - Server (3-Tier Architecture)** chuẩn mực của các ứng dụng công nghiệp:

```
[1. Android Client (Java / Material 3)]
       │
       │  HTTP RESTful API (JSON) + JWT Bearer Token qua Retrofit 2 & OkHttp 3
       ▼
[2. Backend Server (Spring Boot 3.3.5 / Java 21 LTS)]
       │  - Security: Spring Security 6.3 + JJWT (Stateless)
       │  - Presentation: REST Controllers (@RestController)
       │  - Business: Service Layer (@Service)
       │  - Data Access: Spring Data JPA / Hibernate 6 (@Repository)
       │
       │  HikariCP Connection Pool (JDBC Driver: mysql-connector-j)
       ▼
[3. Database Server (MySQL 8.4 LTS trong Docker Container)]
       - Database: dailyflow_db (UTF-8 mb4)
       - Tables: users, categories, tasks
```

### Luồng xử lý một yêu cầu (Request Lifecycle) từ A -> Z:
1. Người dùng thao tác trên màn hình Android (Ví dụ: Thêm việc mới `"Manuka honey"` ở thanh **Quick Add**).
2. `TaskListActivity` bắt sự kiện, đóng gói dữ liệu vào `Models.TaskRequest` và gọi `api.createTask(req)`.
3. `Retrofit 2` kết hợp `OkHttp Interceptor` tự động lấy chuỗi **JWT Token** từ `TokenStore` (lưu trong `SharedPreferences`), gán vào HTTP Header `Authorization: Bearer <token>` và gửi qua cổng `8080`.
4. `Spring Boot Backend` tiếp nhận request:
   - Request đi qua `JwtAuthFilter`: giải mã token bằng secret key, trích xuất `userId`, nạp quyền vào `SecurityContext`.
   - `TaskController` tiếp nhận `@Valid @RequestBody TaskRequest`, kiểm tra tính hợp lệ dữ liệu.
   - `TaskService` xử lý nghiệp vụ: liên kết công việc với `userId` hiện tại, gán trạng thái `TODO`.
   - `TaskRepository` lưu dữ liệu xuống MySQL thông qua JPA/Hibernate ORM.
5. `MySQL 8.4` ghi nhận dòng dữ liệu vào bảng `tasks`, trả về khóa chính `id` mới.
6. Server trả mã HTTP `201 CREATED` cùng đối tượng `TaskResponse` (JSON).
7. Android Client nhận kết quả thành công, đưa item mới lên đầu danh sách, cập nhật bộ đếm phân số `2/3`, phát chuông hoặc hiển thị Toast chúc mừng `"✨ Đã thêm việc mới!"`.

---

## 2. PHÂN CHIA NHIỆM VỤ ĐỀ XUẤT CHO 5 THÀNH VIÊN

Để cả nhóm cùng tự tin bảo vệ và mỗi người nắm chắc một phần thế mạnh:

| Thành viên | Phụ trách chính | Các file mã nguồn cần nắm vững | Nhiệm vụ chính khi giảng viên hỏi |
|---|---|---|---|
| **Thành viên 1 (Nhóm trưởng)** | Backend nền tảng, Auth & Bảo mật (Spring Security + JWT) | `SecurityConfig.java`, `JwtAuthFilter.java`, `JwtService.java`, `AuthService.java`, `AuthController.java`, `docker-compose.yml` | Giải thích cơ chế băm mật khẩu BCrypt, quy trình cấp phát - xác minh JWT, lý do tắt CSRF, kiến trúc Stateless, cấu hình Docker. |
| **Thành viên 2** | Android Auth, UI Design System & Dual Theme | `LoginActivity.java`, `RegisterActivity.java`, `TokenStore.java`, `ApiClient.java`, `colors.xml`, `themes.xml` | Trình bày luồng đăng nhập/đăng ký, lưu token SharedPreferences, OkHttp Interceptor gắn Bearer Token, bảng màu Material 3. |
| **Thành viên 3** | Backend Task API, Database Schema & Exception | `TaskController.java`, `TaskService.java`, `TaskRepository.java`, `Task.java`, `schema.sql`, `GlobalExceptionHandler.java` | Giải thích luồng CRUD Task, kiểm tra quyền sở hữu (403 Forbidden), cấu trúc bảng, khóa ngoại (`CASCADE`/`SET NULL`), Composite Index, xử lý lỗi tập trung. |
| **Thành viên 4** | Android Task Management, Quick Add & Smart Picker | `TaskListActivity.java`, `TaskEditActivity.java`, `TaskAdapter.java`, `activity_task_list.xml`, `activity_task_edit.xml` | Trình bày luồng thêm/sửa/lọc/tìm kiếm task, Quick Add, Checkbox tròn & Star priority, bộ chọn `MaterialDatePicker`/`MaterialTimePicker`, đổi giao diện Dual Theme. |
| **Thành viên 5** | Nhắc việc ngầm, Danh mục, Dashboard & Telex | `ReminderScheduler.java`, `ReminderReceiver.java`, `NotificationHelper.java`, `TimeUtil.java`, `VietnameseTelexHelper.java`, `CategoryActivity.java`, `DashboardController.java` | Trình bày cơ chế `AlarmManager.setExactAndAllowWhileIdle()`, NotificationChannel, thông báo hỏi lại sau 15p, quản lý danh mục, thống kê Dashboard, bộ gõ Telex. |

---

## 3. PHÂN TÍCH CHI TIẾT TẦNG ANDROID CLIENT

### 3.1. Các Màn hình (Activities) & Điều hướng
- **[LoginActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/LoginActivity.java)**: Màn hình khởi động mặc định (Launcher). Kiểm tra đăng nhập với email & password. Lưu token và tên người dùng vào `TokenStore`.
- **[RegisterActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/RegisterActivity.java)**: Màn hình đăng ký tài khoản với validation đầy đủ (email hợp lệ, username 3-50 ký tự, mật khẩu ≥ 6 ký tự).
- **[TaskListActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskListActivity.java)**: **Màn hình trung tâm của ứng dụng**:
  - Tích hợp thanh **Quick Add** (`Thêm nhanh công việc...`): Thêm việc ngay trong 1 giây mà không cần rời màn hình.
  - Phân số đếm thời gian thực: Hiển thị dạng `0/9`, `2/3` theo đúng thiết kế mẫu.
  - Bộ lọc chip ngang: `Tất cả`, `Hôm nay`, `⭐ Quan trọng`, `Chưa xong`, `Đã hoàn thành`.
  - Thanh tìm kiếm từ khóa trực tiếp (`layoutSearchBox`) xuất hiện khi bấm icon kính lúp.
  - Hỗ trợ **Dual Theme**: Cho phép người dùng chuyển đổi tức thì giữa phong cách **Mộng mơ (Pastel Gradient)** và **Tối giản (Minimalist Light)** qua menu `...`. Lựa chọn được lưu bền vững qua `store.isGradientTheme()`.
- **[TaskEditActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskEditActivity.java)**: Màn hình thêm / sửa công việc nâng cao (chọn giờ chi tiết bằng `MaterialTimePicker`, chọn ngày bằng `MaterialDatePicker`, gán danh mục, chọn mức ưu tiên).
- **[CategoryActivity.java](../app/src/main/java/vn/edu/baicuoikynhom5/CategoryActivity.java)**: Màn hình quản lý danh mục (tạo mới với mã màu, xóa danh mục).

### 3.2. Thẻ Công việc ([item_task.xml](../app/src/main/res/layout/item_task.xml)) & [TaskAdapter.java](../app/src/main/java/vn/edu/baicuoikynhom5/TaskAdapter.java)
- **Checkbox tròn màu tím (`btnToggle`)**:
  - Trạng thái chưa xong: Hiển thị vòng tròn rỗng viền tím (`bg_circle_outline.xml`).
  - Trạng thái hoàn thành: Vòng tròn tím đặc (`bg_circle_checked.xml`) có icon tích trắng (`ic_check.xml`), tiêu đề được gạch ngang (`STRIKE_THRU_TEXT_FLAG`) và mờ màu chữ.
  - Thao tác 1 chạm: Bấm vào là cập nhật ngay `TODO <-> DONE`, tự động đồng bộ API lên server.
- **Nút Sao ưu tiên (`btnStar`)**:
  - Cho phép người dùng gắn sao việc quan trọng (tương đương mức ưu tiên `HIGH`).
  - Sao chưa gắn: icon viền mờ (`ic_star_outline.xml`). Sao đã gắn: icon sao tím đặc (`ic_star_filled.xml`).
  - Bấm 1 chạm: Đổi qua lại giữa `HIGH` và `MEDIUM`, tự động đẩy việc quan trọng lên đầu danh sách.
- **Thuật toán sắp xếp trong `TaskAdapter.java`**:
  1. Việc chưa hoàn thành luôn đứng trước việc đã xong.
  2. Trong nhóm việc chưa xong, việc có gắn sao (`HIGH`) được đưa lên trên cùng.
  3. Tiếp theo sắp xếp theo thứ tự ngày tăng dần, sau đó đến giờ hẹn.
  4. Các việc đã hoàn thành (`DONE`) xếp xuống cuối cùng.

### 3.3. Cơ chế Canh giờ & Chuông báo thức
- **File phụ trách**: [ReminderScheduler.java](../app/src/main/java/vn/edu/baicuoikynhom5/reminder/ReminderScheduler.java), [ReminderReceiver.java](../app/src/main/java/vn/edu/baicuoikynhom5/reminder/ReminderReceiver.java), [NotificationHelper.java](../app/src/main/java/vn/edu/baicuoikynhom5/reminder/NotificationHelper.java).
- **Nguyên lý hoạt động**:
  - Dùng `AlarmManager.setExactAndAllowWhileIdle()` để đặt lịch với hệ điều hành Android. Phương thức này đảm bảo thiết bị dù đang ở chế độ ngủ sâu tiết kiệm pin (Doze Mode) vẫn được đánh thức chính xác từng mili-giây.
  - Khi đến giờ hẹn, Android kích hoạt `ReminderReceiver` (kế thừa `BroadcastReceiver`). Receiver gọi `NotificationHelper` bắn thông báo lên màn hình với kênh thông báo có độ ưu tiên cao (`IMPORTANCE_HIGH`), phát nhạc chuông và rung.
  - **Cơ chế hỏi lại sau 15 phút**: Khi hẹn giờ, hệ thống đồng thời đặt một báo thức thứ hai sau 15 phút. Thông báo thứ hai sẽ hiển thị câu hỏi: *"Bạn đã hoàn thành công việc chưa?"* cùng nút bấm **[Đã xong]** (bấm vào sẽ tự động gọi API cập nhật server mà không cần mở app).

---

## 4. PHÂN TÍCH CHI TIẾT TẦNG BACKEND SPRING BOOT

### 4.1. Kiến trúc phân lớp chuẩn (3-Tier Layered Architecture)
1. **Controller Layer (`com.dailyflow.*.Controller`)**:
   - Tiếp nhận HTTP Request, mapping URL (`@GetMapping`, `@PostMapping`, `@PutMapping`, `@PatchMapping`, `@DeleteMapping`).
   - Validate DTO thông qua annotation `@Valid` (`@NotBlank`, `@Email`, `@Size`).
   - Trích xuất thông tin người dùng đã xác thực thông qua `@AuthenticationPrincipal Long userId`.
2. **Service Layer (`com.dailyflow.*.Service`)**:
   - Thực thi toàn bộ quy tắc nghiệp vụ (Business Logic).
   - Kiểm tra quyền sở hữu dữ liệu: Người dùng chỉ được sửa/xóa task hoặc category do chính mình tạo ra (`task.getUser().getId().equals(userId)`), nếu vi phạm bắn ngoại lệ `AccessDeniedException` (HTTP 403).
3. **Repository Layer (`com.dailyflow.*.Repository`)**:
   - Kế thừa `JpaRepository<T, ID>` của Spring Data JPA.
   - Định nghĩa các Derived Query Methods: `findByUserIdOrderByIdAsc`, `countByUserIdAndTaskDateAndStatus`,... và JPQL `@Query` lọc động trong `TaskRepository.search(...)`.

### 4.2. Bảo mật Spring Security & JWT
- **Lớp bảo vệ [SecurityConfig.java](../backend/src/main/java/com/dailyflow/security/SecurityConfig.java)**:
  - Cấu hình `SessionCreationPolicy.STATELESS`: Server không lưu trữ session trong RAM, giúp hệ thống chịu tải cao và mở rộng dễ dàng (Scalable).
  - Tắt CSRF (`csrf.disable()`): Vì Mobile App giao tiếp qua Token trong HTTP Header, không dùng Cookie nên miễn nhiễm với tấn công CSRF.
  - Phân quyền endpoint:
    - `/api/v1/health`: `permitAll()` (cho phép kiểm tra sức khỏe hệ thống).
    - `/api/v1/auth/**`: `permitAll()` (cho phép người dùng đăng ký, đăng nhập).
    - Mọi endpoint khác: Bắt buộc phải có token hợp lệ (`authenticated()`).
- **Bộ lọc [JwtAuthFilter.java](../backend/src/main/java/com/dailyflow/security/JwtAuthFilter.java)**:
  - Chặn mọi request trước khi vào Controller (`addFilterBefore(..., UsernamePasswordAuthenticationFilter.class)`).
  - Đọc Header `Authorization`, tách lấy chuỗi Token sau tiền tố `Bearer `.
  - Dùng `JwtService` để kiểm tra chữ ký HMAC-SHA256 và thời hạn sử dụng (24 giờ).
  - Nạp trực tiếp `Long userId` làm principal vào `UsernamePasswordAuthenticationToken` trong `SecurityContextHolder`.

### 4.3. Xử lý ngoại lệ tập trung ([GlobalExceptionHandler.java](../backend/src/main/java/com/dailyflow/exception/GlobalExceptionHandler.java))
Thay vì để lộ stacktrace lỗi kỹ thuật thô ra phía client, toàn bộ Exception được chuyển đổi thành cấu trúc JSON chuẩn (`status`, `message`, `timestamp`, và `errors` nếu có lỗi từng field):
- `MethodArgumentNotValidException` ➔ Trả HTTP `400 Bad Request` kèm thông báo lỗi từng trường.
- `UnauthorizedException` ➔ Trả HTTP `401 Unauthorized` khi sai email hoặc mật khẩu.
- `AccessDeniedException` ➔ Trả HTTP `403 Forbidden` khi cố tình thao tác dữ liệu của tài khoản khác.
- `ResourceNotFoundException` ➔ Trả HTTP `404 Not Found` khi không tìm thấy Task hoặc Category.
- `ConflictException` / `DataIntegrityViolationException` ➔ Trả HTTP `409 Conflict` khi trùng email/username hoặc vi phạm ràng buộc DB.

---

## 5. PHÂN TÍCH CHI TIẾT TẦNG CƠ SỞ DỮ LIỆU & DOCKER

### 5.1. Thiết kế Cơ sở dữ liệu ([schema.sql](../database/schema.sql))
Bao gồm 3 bảng quan hệ chuẩn hóa 3NF:
1. **Bảng `users`**:
   - `id` (BIGINT, PK, Auto Increment).
   - `username` (VARCHAR 50, UNIQUE, NOT NULL).
   - `email` (VARCHAR 100, UNIQUE, NOT NULL).
   - `password` (VARCHAR 255, NOT NULL - lưu chuỗi băm BCrypt dài 60 ký tự).
   - `full_name` (VARCHAR 100).
2. **Bảng `categories`**:
   - `id` (BIGINT, PK, Auto Increment).
   - `user_id` (BIGINT, FK liên kết `users.id` với `ON DELETE CASCADE`).
   - `name` (VARCHAR 100, NOT NULL).
   - `color` (VARCHAR 7 - mã màu Hex dạng `#846EB2`).
3. **Bảng `tasks`**:
   - `id` (BIGINT, PK, Auto Increment).
   - `user_id` (BIGINT, FK liên kết `users.id` với `ON DELETE CASCADE`).
   - `category_id` (BIGINT, FK liên kết `categories.id` với `ON DELETE SET NULL`).
   - `title` (VARCHAR 200, NOT NULL).
   - `description` (TEXT).
   - `task_date` (DATE, NOT NULL).
   - `task_time` (TIME, NULL - giờ hẹn chuông báo thức).
   - `priority` (ENUM `'LOW'`, `'MEDIUM'`, `'HIGH'`, Default `'MEDIUM'`).
   - `status` (ENUM `'TODO'`, `'IN_PROGRESS'`, `'DONE'`, Default `'TODO'`).

### 5.2. Các Ràng buộc & Tối ưu hóa Database đáng giá 10 điểm
- **Ràng buộc `ON DELETE CASCADE` ở `tasks.user_id`**: Khi tài khoản bị xóa, toàn bộ công việc và danh mục của tài khoản đó tự động bị dọn dẹp sạch sẽ, không để lại rác trong cơ sở dữ liệu.
- **Ràng buộc `ON DELETE SET NULL` ở `tasks.category_id`**: Khi người dùng xóa một danh mục, các công việc thuộc danh mục đó không bị mất dữ liệu mà chỉ chuyển về trạng thái *"Chưa phân loại"*.
- **Tối ưu hóa với 2 Composite Index**:
  - `INDEX idx_tasks_user_date (user_id, task_date)`: Tối ưu cực nhanh câu lệnh lọc công việc theo ngày của từng người dùng (`SELECT * FROM tasks WHERE user_id = ? AND task_date = ?`).
  - `INDEX idx_tasks_user_status (user_id, status)`: Tối ưu cho thanh thống kê Dashboard đếm số việc cần làm và đã xong.

### 5.3. Docker Compose ([docker-compose.yml](../docker-compose.yml))
- Sử dụng Image chính thức `mysql:8.4` (LTS mới nhất).
- Cơ chế Volume bền vững (`dailyflow_data:/var/lib/mysql`): Đảm bảo khi tắt máy tính hoặc khởi động lại container thì dữ liệu người dùng không bị mất.
- Healthcheck tự động: Kiểm tra `mysqladmin ping -h localhost` định kỳ 5 giây một lần.

---

## 6. BỘ 35 CÂU HỎI VẤN ĐÁP CỦA GIẢNG VIÊN & ĐÁP ÁN CHUẨN 10 ĐIỂM

### 📌 NHÓM 1: KIẾN TRÚC TỔNG THỂ & MÔ HÌNH MẠNG (CÂU 1 - 5)

#### **Câu 1: Hãy trình bày mô hình kiến trúc của dự án DailyFlow và giải thích vai trò của từng tầng?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra xem sinh viên có nắm được kiến trúc tổng thể và ranh giới trách nhiệm giữa các thành phần không.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ thưa Thầy/Cô, dự án của nhóm em áp dụng mô hình kiến trúc Client-Server 3 tầng chuẩn công nghiệp:
  1. **Tầng Client:** Ứng dụng Android viết bằng Java, giao diện Material 3 với bảng màu Pastel hiện đại, hỗ trợ chuyển đổi Dual Theme (Pastel Gradient vs Minimalist Light), kết nối mạng qua Retrofit 2 & OkHttp 3.
  2. **Tầng Backend:** Dịch vụ RESTful API xây dựng trên nền tảng Spring Boot 3.3.5 và Java 21 LTS, chia thành 3 lớp rõ ràng (Controller -> Service -> Repository), bảo mật phi trạng thái (Stateless) với JWT.
  3. **Tầng Cơ sở dữ liệu:** Hệ quản trị CSDL quan hệ MySQL 8.4 LTS chạy độc lập trong Docker container để đảm bảo môi trường triển khai đồng nhất, cô lập dữ liệu bằng Docker Volume.
  Việc phân tầng nghiêm ngặt giúp từng thành phần có thể bảo trì, nâng cấp và kiểm thử độc lập mà không ảnh hưởng lẫn nhau.

#### **Câu 2: Tại sao nhóm lại chọn giao tiếp qua RESTful API bằng JSON thay vì SOAP hay GraphQL?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra hiểu biết về giao thức mạng và lý do đưa ra quyết định công nghệ.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, RESTful API sử dụng định dạng JSON là tiêu chuẩn tối ưu nhất cho ứng dụng di động:
  - Cấu trúc JSON rất gọn nhẹ, tiết kiệm băng thông mạng 3G/4G trên thiết bị di động so với XML cồng kềnh của SOAP.
  - Tốc độ parse dữ liệu cực nhanh qua thư viện Gson của Retrofit.
  - Dễ dàng kiểm thử độc lập bằng Postman hoặc curl trước khi tích hợp vào Android Client.
  - So với GraphQL, RESTful API đơn giản hơn, dễ cấu hình bộ nhớ đệm (Caching) ở tầng HTTP và hoàn toàn đáp ứng tốt toàn bộ nghiệp vụ của ứng dụng mà không cần thiết lập schema phức tạp.

#### **Câu 3: Làm thế nào ứng dụng Android có thể gọi được API chạy trên localhost của máy tính khi dùng Emulator?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức mạng máy ảo Android Emulator.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, máy ảo Android Emulator chạy trong một mạng ảo riêng biệt (Virtual Network). Địa chỉ `localhost` hay `127.0.0.1` trên máy ảo trỏ về chính máy ảo đó. Do đó, Android quy ước sử dụng địa chỉ IP đặc biệt **`10.0.2.2`** để ánh xạ thẳng tới địa chỉ `127.0.0.1` của máy tính host. Vì vậy trong file `ApiClient.java`, nhóm em cấu hình Base URL là `http://10.0.2.2:8080/api/v1/`.

#### **Câu 4: Nếu ứng dụng chạy trên điện thoại thật thì phải cấu hình Base URL như thế nào?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra khả năng triển khai thực tế trên thiết bị vật lý.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, khi chạy trên điện thoại thật, điện thoại và máy tính chạy backend phải kết nối chung một mạng Wi-Fi (LAN). Khi đó Base URL sẽ được đổi thành địa chỉ IP mạng nội bộ của máy tính (ví dụ: `http://192.168.1.15:8080/api/v1/`). Đồng thời cần cấu hình Inbound Rules mở cổng `8080` trên Windows Firewall để máy tính cho phép điện thoại kết nối vào.

#### **Câu 5: Tại sao từ Android 9 (API 28) trở lên cần cấu hình `usesCleartextTraffic` khi kết nối HTTP cục bộ?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức về chính sách bảo mật mạng của Android (Cleartext Traffic).
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, từ Android 9 trở lên, Google mặc định chặn toàn bộ lưu lượng HTTP không mã hóa (Cleartext Traffic) để bắt buộc ứng dụng dùng HTTPS nhằm chống tấn công nghe lén (Man-in-the-middle). Tuy nhiên, trong môi trường phát triển cục bộ, Backend chạy qua HTTP thường (`http://10.0.2.2:8080`). Do đó, nhóm khai báo thuộc tính `android:usesCleartextTraffic="true"` trong thẻ `<application>` của file `AndroidManifest.xml` để app kết nối được backend dev mà không bị lỗi mạng. Khi đưa lên môi trường Production thực tế sẽ chuyển sang HTTPS và bỏ cờ này (hoặc dùng `network_security_config.xml` giới hạn domain cụ thể).

---

### 📌 NHÓM 2: BẢO MẬT, SPRING SECURITY & JWT (CÂU 6 - 11)

#### **Câu 6: Cơ chế bảo mật và xác thực người dùng trong ứng dụng hoạt động ra sao?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức bảo mật cốt lõi, quy trình sinh và xác thực token.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, hệ thống áp dụng cơ chế xác thực phi trạng thái (**Stateless Authentication**) với **JSON Web Token (JWT)**:
  1. Khi người dùng đăng nhập bằng email/password, `AuthService` kiểm tra mật khẩu bằng `BCryptPasswordEncoder`.
  2. Nếu hợp lệ, `JwtService` sinh chuỗi JWT ký bằng thuật toán HMAC-SHA256 chứa `userId` và hạn dùng 24 giờ.
  3. Client lưu token vào `SharedPreferences` (`TokenStore`) và tự động gắn vào Header `Authorization: Bearer <token>` ở mỗi request tiếp theo thông qua OkHttp Interceptor.
  4. Bộ lọc `JwtAuthFilter` ở backend chặn request trước khi vào Controller, giải mã token, lấy `userId` và nạp đối tượng `Authentication` vào `SecurityContextHolder`.

#### **Câu 7: Tại sao mật khẩu không được lưu dưới dạng văn bản thường (plain text) hoặc MD5 mà phải dùng BCrypt?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức về thuật toán mật mã học và bảo vệ thông tin người dùng.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ:
  - Lưu plain text nếu bị lộ CSDL thì kẻ tấn công sẽ biết toàn bộ mật khẩu người dùng.
  - MD5 hay SHA-256 thuần túy có tốc độ tính toán quá nhanh và không có muối (Salt), dễ bị giải mã bằng từ điển băm sẵn (Rainbow Table).
  - Thuật toán **BCrypt** tự động sinh chuỗi Salt ngẫu nhiên cho từng mật khẩu và có hệ số chi phí (Work Factor). Kể cả 2 người dùng đặt mật khẩu giống hệt nhau thì chuỗi băm trong DB vẫn khác nhau hoàn toàn. Ngoài ra, độ trễ tính toán có chủ đích của BCrypt giúp triệt tiêu hoàn toàn nguy cơ bị tấn công vét cạn (Brute-force).

#### **Câu 8: Tại sao nhóm lại tắt CSRF (`csrf.disable()`) trong Spring Security? Tắt đi có bị mất an toàn không?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra xem sinh viên có hiểu bản chất của lỗ hổng CSRF hay chỉ copy code trên mạng.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ thưa Thầy/Cô, tắt CSRF trong dự án này là **hoàn toàn an toàn và đúng chuẩn kỹ thuật**:
  - Tấn công CSRF (Cross-Site Request Forgery) chỉ xảy ra trên trình duyệt Web khi trình duyệt tự động đính kèm Cookie của nạn nhân vào form giả mạo.
  - Ứng dụng của nhóm em là Android Native App, xác thực thông qua JWT lưu trong bộ nhớ máy và gửi thủ công qua Header `Authorization`, không sử dụng Cookie trình duyệt nên lỗ hổng CSRF không thể xảy ra. Do đó tắt CSRF giúp giảm bớt tài nguyên xử lý thừa cho server.

#### **Câu 9: Kiến trúc Stateless Session trong Spring Security mang lại ưu điểm gì?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức về khả năng mở rộng hệ thống (Scalability).
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, với `SessionCreationPolicy.STATELESS`, server không cấp phát bất kỳ bộ nhớ RAM nào để lưu Session người dùng. Mọi thông tin danh tính đều nằm gọn trong token do client gửi lên. Nhờ đó, backend có thể dễ dàng mở rộng theo chiều ngang (Horizontal Scaling) bằng cách nhân bản thêm nhiều server chạy phía sau Load Balancer mà không cần cấu hình chia sẻ session (Session Clustering).

#### **Câu 10: Nếu một người dùng cố tình đổi id trên URL để xem hoặc sửa công việc của người khác thì hệ thống xử lý thế nào?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra cơ chế phòng chống lỗ hổng phân quyền dữ liệu (IDOR - Insecure Direct Object References).
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, hệ thống được bảo vệ chặt chẽ ở tầng `TaskService`:
  - `userId` được trích xuất từ token đã qua kiểm tra chữ ký điện tử HMAC của server nên không thể bị giả mạo.
  - Khi thực hiện sửa hoặc xóa task, Service luôn truy vấn bản ghi và kiểm tra: `if (!task.getUser().getId().equals(currentUserId))`.
  - Nếu không trùng khớp, hệ thống ngay lập tức ném ra ngoại lệ `AccessDeniedException` và `GlobalExceptionHandler` sẽ trả về mã lỗi HTTP **403 Forbidden**. Vì vậy dữ liệu của từng người dùng được cô lập tuyệt đối.

#### **Câu 11: Token JWT có nhược điểm gì và làm thế nào để thu hồi (revoke) token nếu bị lộ?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức nâng cao về nhược điểm của JWT và giải pháp khắc phục.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, nhược điểm của JWT là khi đã cấp phát thì token có hiệu lực cho đến khi hết hạn (ví dụ 24h), server không thể hủy ngay nếu không có cơ chế phụ trợ. Để giải quyết triệt để trong môi trường thực tế, có 2 cách:
  1. Sử dụng kết hợp **Access Token** (hạn ngắn 15 phút) và **Refresh Token** (hạn 7 ngày lưu trong DB).
  2. Khi người dùng đăng xuất hoặc đổi mật khẩu, server lưu mã token vào **Blacklist trong Redis** (với thời gian TTL bằng thời gian sống còn lại của token). Khi `JwtAuthFilter` kiểm tra, nếu token nằm trong Redis Blacklist sẽ từ chối truy cập ngay lập tức.

---

### 📌 NHÓM 3: CƠ SỞ DỮ LIỆU, JPA/HIBERNATE & DOCKER (CÂU 12 - 17)

#### **Câu 12: Hãy giải thích ý nghĩa của các mối quan hệ và ràng buộc khóa ngoại trong Database của nhóm?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức thiết kế CSDL và tính toàn vẹn dữ liệu.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, hệ thống có 2 ràng buộc khóa ngoại quan trọng:
  1. `users` -> `tasks` và `users` -> `categories`: Có ràng buộc `ON DELETE CASCADE`. Khi một tài khoản bị xóa, toàn bộ công việc và danh mục của tài khoản đó sẽ tự động bị xóa theo, đảm bảo tính toàn vẹn dữ liệu và không để lại bản ghi rác.
  2. `categories` -> `tasks`: Có ràng buộc `ON DELETE SET NULL`. Khi người dùng xóa một danh mục (ví dụ xóa danh mục "Mua sắm"), các công việc bên trong không bị xóa mất dữ liệu mà cột `category_id` chuyển thành `NULL` (trở thành việc chưa phân loại).

#### **Câu 13: Cơ sở dữ liệu của nhóm đã được tối ưu hóa (Index) ở những bảng nào và vì sao?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức tối ưu hóa hiệu năng truy vấn CSDL.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, trong bảng `tasks`, nhóm em đã đánh 2 chỉ mục tổng hợp (Composite Index):
  - `idx_tasks_user_date (user_id, task_date)`: Tối ưu cho câu lệnh truy vấn công việc theo ngày của một user, giúp hệ quản trị cơ sở dữ liệu tìm kiếm theo cây B-Tree thay vì phải quét toàn bộ bảng (Full Table Scan).
  - `idx_tasks_user_status (user_id, status)`: Tối ưu cho API Dashboard đếm số việc đang làm, đã xong để hiển thị thanh tiến độ hoàn thành.

#### **Câu 14: Docker Compose mang lại lợi ích gì cho dự án này so với cài đặt MySQL thủ công trực tiếp trên máy?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra tư duy DevOps và quản lý môi trường phát triển nhóm.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ:
  - Giúp cả 5 thành viên trong nhóm có cùng một phiên bản MySQL (8.4 LTS), cùng cấu hình port, mật khẩu và encoding UTF-8 mà không bị xung đột môi trường hay lỗi hệ điều hành.
  - Dễ dàng khởi động toàn bộ môi trường cơ sở dữ liệu chỉ bằng một lệnh duy nhất: `docker-compose up -d`.
  - Có sẵn cơ chế Volume cô lập (`dailyflow_data`) để bảo toàn dữ liệu và script `schema.sql` tự động chạy khởi tạo bảng ngay lần đầu khởi động.

#### **Câu 15: Connection Pool là gì và Spring Boot sử dụng thư viện Connection Pool nào?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức kết nối CSDL và quản lý tài nguyên hệ thống.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, Connection Pool là một tập hợp các kết nối CSDL được tạo sẵn và duy trì trong bộ nhớ. Thay vì mỗi request phải tốn chi phí bắt tay TCP và xác thực với MySQL, ứng dụng chỉ cần mượn một connection có sẵn từ pool và trả lại sau khi hoàn thành truy vấn. Spring Boot 3 mặc định sử dụng **HikariCP** - thư viện Connection Pool có tốc độ nhanh nhất và nhẹ nhất hiện nay trong hệ sinh thái Java.

#### **Câu 16: Tầng Service và Tầng Repository trong Spring Boot khác nhau ở điểm nào?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức phân lớp kiến trúc Clean Architecture.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ:
  - **Repository** (Data Access Layer): Chỉ đảm nhiệm việc giao tiếp trực tiếp với cơ sở dữ liệu (các lệnh CRUD, câu lệnh SELECT/INSERT/UPDATE).
  - **Service** (Business Logic Layer): Là nơi xử lý nghiệp vụ, kiểm tra quyền sở hữu, tính toán logic (ví dụ: tính tỷ lệ hoàn thành %, gán giá trị mặc định, kiểm tra điều kiện công việc quá hạn) trước khi quyết định gọi xuống Repository. Việc tách rời giúp mã nguồn dễ bảo trì, dễ viết Unit Test và tuân thủ nguyên lý Single Responsibility.

#### **Câu 17: Giao dịch (Transaction) trong Spring Boot được áp dụng như thế nào?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức về tính toàn vẹn dữ liệu ACID.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, trong các phương thức của `TaskService` và `AuthService`, nhóm sử dụng annotation `@Transactional`. Điều này đảm bảo tính nguyên tử (Atomicity): nếu trong quá trình ghi dữ liệu xảy ra bất kỳ ngoại lệ nào, toàn bộ thao tác trước đó sẽ được tự động Rollback về trạng thái ban đầu, ngăn chặn tình trạng dữ liệu bị sai lệch dở dang.

---

### 📌 NHÓM 4: ANDROID, MATERIAL 3 & GIAO DIỆN MỚI (CÂU 18 - 23)

#### **Câu 18: Nhóm đã cải tiến giao diện màn hình chính như thế nào để đạt tính thẩm mỹ cao?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra khả năng thiết kế UI/UX hiện đại theo chuẩn Material 3.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ thưa Thầy/Cô, nhóm em đã thiết kế lại giao diện To Do List theo phong cách hiện đại với 5 điểm nhấn nổi bật:
  1. **Thanh Header phong cách hiện đại**: Có icon Menu hamburger, tiêu đề trung tâm và icon Tìm kiếm nhanh theo từ khóa.
  2. **Bộ đếm tỷ lệ hoàn thành dạng phân số**: Hiển thị số việc hoàn thành/tổng số việc dạng `0/9`, `2/3` nhảy động theo thời gian thực ngay cạnh tiêu đề danh mục.
  3. **Thanh Quick Add (`+ Add a task...`)**: Cho phép gõ tên công việc và nhấn Enter để thêm ngay vào danh sách trong 1 giây mà không cần chuyển màn hình.
  4. **Thẻ công việc bo góc 18dp**: Tích hợp Checkbox tròn màu tím (chưa xong là viền tròn thanh lịch, xong là vòng tròn tím đặc có dấu tích trắng) và nút Ngôi sao 1 chạm để đánh dấu việc quan trọng (`HIGH Priority`).
  5. **Tính năng Dual Theme**: Hỗ trợ chuyển đổi song song giữa giao diện **Mộng mơ (Pastel Gradient tím hồng)** và giao diện **Tối giản (Minimalist Light trắng phớt lavender)**.

#### **Câu 19: Cơ chế chuyển đổi 6 chủ đề giao diện trong app hoạt động như thế nào?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kỹ thuật Dynamic Theme, WindowInsetsController và lưu trữ cấu hình SharedPreferences trong Android.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, trong `TaskListActivity.java`:
  - Trạng thái giao diện được lưu trong `TokenStore` (SharedPreferences) dưới dạng mã chuỗi (`KEY_THEME_ID`), hỗ trợ 6 chủ đề phong phú: *Mộng mơ (Pastel Lavender), Tối giản (Minimalist Light), Đại dương (Ocean Breeze), Hoàng hôn (Sunset Glow), Thiên nhiên (Emerald Mint), Đêm huyền bí (Midnight Dark)*.
  - Khi người dùng bấm Menu ➔ chọn *"🎨 Đổi giao diện (6 chủ đề)"*, hộp thoại `showThemePickerDialog()` mở ra. Khi chọn 1 chủ đề, hàm `applyTheme(String themeId)` được kích hoạt:
    - Đổi background tương ứng (`bg_gradient_pastel`, `bg_minimal_light`, `bg_gradient_ocean`, `bg_gradient_sunset`, `bg_gradient_emerald`, `bg_gradient_midnight`).
    - Đổi màu thanh trạng thái (StatusBar) hòa theo dải màu của chủ đề và chỉnh màu icon pin/wifi tự động qua `WindowInsetsControllerCompat`.
    - Đổi nền và màu chữ của thanh Quick Add, Search Box và các nút hành động đồng bộ.
  Toàn bộ quá trình đổi màu diễn ra tức thì trong 16ms mà không cần khởi động lại Activity.
#### **Câu 20: Tại sao `RecyclerView` lại tốt hơn `ListView` truyền thống trong Android?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức tối ưu bộ nhớ và kiến trúc ViewHolder trong Android.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, `RecyclerView` bắt buộc sử dụng mẫu thiết kế **ViewHolder**:
  - Nó tái sử dụng các View đã cuộn ra khỏi màn hình thay vì liên tục gọi `findViewById()` tốn tài nguyên CPU và bộ nhớ.
  - Hỗ trợ linh hoạt các kiểu bố cục qua `LayoutManager` (dạng danh sách, lưới, hoặc so le).
  - Tích hợp sẵn cơ chế hoạt họa thêm/xóa/đổi vị trí item rất mượt mà.

#### **Câu 21: Nút Ngôi sao (Star Priority) hoạt động ra sao và danh sách được sắp xếp theo thứ tự nào?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kỹ thuật tương tác 1 chạm và thuật toán Comparator trong Adapter.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ:
  - Khi người dùng bấm vào icon ngôi sao ở bên phải thẻ công việc, hàm `onStarClick()` trong Adapter kích hoạt. Mức ưu tiên sẽ được đổi tức thì giữa `HIGH` và `MEDIUM`, đồng thời gửi API cập nhật xuống server.
  - Thuật toán sắp xếp trong `TaskAdapter.java` sẽ ưu tiên: Việc chưa làm xong lên trước việc đã xong -> Trong các việc chưa làm, việc có gắn sao (`HIGH`) được ưu tiên đưa lên vị trí đầu tiên -> Tiếp tục xếp theo ngày và giờ hẹn.

#### **Câu 22: Bộ gõ Tiếng Việt Telex tích hợp sẵn trong ứng dụng giải quyết vấn đề gì?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra khả năng phát hiện vấn đề thực tế và tự xây dựng giải pháp.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, khi chạy máy ảo Android Emulator, bàn phím máy tính thường không truyền được ký tự tiếng Việt có dấu từ Unikey/EVKey vào ô nhập liệu của Android. Nhóm em đã tự xây dựng bộ xử lý băm ký tự Telex trực tiếp bằng `TextWatcher` trong file [VietnameseTelexHelper.java](../app/src/main/java/vn/edu/baicuoikynhom5/VietnameseTelexHelper.java). Nhờ đó, người dùng gõ phím từ bàn phím máy tính (ví dụ `hocj` -> `học`, `ddi` -> `đi`) trên máy ảo vẫn hiển thị tiếng Việt có dấu 100% mượt mà.

#### **Câu 23: Làm thế nào để tránh tình trạng rò rỉ bộ nhớ (Memory Leak) khi sử dụng Context trong Android?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức quản lý vòng đời ứng dụng Android (Memory Management).
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, để tránh Memory Leak:
  - Trong các lớp trợ giúp dùng chung hoặc Singleton (như `ApiClient`, `TokenStore`), nhóm chỉ lưu Application Context (`context.getApplicationContext()`) thay vì lưu Activity Context. Bởi vì nếu lưu Activity Context, khi Activity bị hủy (`onDestroy`), Bộ thu dọn rác (Garbage Collector) không thể giải phóng Activity khỏi bộ nhớ RAM do vẫn còn tham chiếu mạnh (Strong Reference) giữ lại.

---

### 📌 NHÓM 5: THÔNG BÁO, CANH GIỜ & XỬ LÝ NỀN (CÂU 24 - 28)

#### **Câu 24: Làm sao ứng dụng có thể phát chuông báo nhắc việc đúng giờ kể cả khi người dùng đã tắt hẳn app?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra cơ chế hoạt động của AlarmManager và Doze Mode trong Android.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ thưa Thầy/Cô, nhóm em sử dụng cơ chế **`AlarmManager`** của hệ điều hành Android kết hợp với **`BroadcastReceiver`**:
  - `AlarmManager` là dịch vụ cấp hệ điều hành (OS-level service). Khi người dùng lên lịch, app đăng ký một báo thức với phương thức `setExactAndAllowWhileIdle()`.
  - Kể cả khi ứng dụng bị tắt khỏi màn hình đa nhiệm (Task Manager) hoặc điện thoại rơi vào trạng thái ngủ sâu tiết kiệm pin (Doze Mode), hệ điều hành Android vẫn kích hoạt báo thức đúng giờ.
  - Khi báo thức reo, hệ điều hành gửi tín hiệu đến `ReminderReceiver` để gọi `NotificationHelper` phát nhạc chuông thông báo và rung điện thoại.

#### **Câu 25: Tính năng tự động hỏi lại "Bạn đã hoàn thành chưa?" sau 15 phút hoạt động như thế nào?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kỹ thuật xử lý PendingIntent và Background Action trên thanh thông báo.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ:
  - Khi người dùng tạo hoặc sửa một công việc có giờ hẹn, `ReminderScheduler` không chỉ đặt 1 báo thức đúng giờ mà còn đặt thêm một báo thức thứ hai tại thời điểm `Giờ_hẹn + 15 phút`.
  - Đến giờ, thông báo thứ hai xuất hiện kèm nút hành động nhanh (`Action Button`): **[Đã xong]**.
  - Nếu người dùng bấm **[Đã xong]** ngay trên thanh thông báo của điện thoại, `ReminderReceiver` sẽ chạy một luồng ngầm gửi request `PATCH /api/v1/tasks/{id}/status` lên backend để chuyển trạng thái thành `DONE` mà người dùng không cần phải mở ứng dụng.

#### **Câu 26: NotificationChannel trong Android từ phiên bản 8.0 (API 26) trở lên có vai trò gì?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra sự hiểu biết về chính sách quản lý thông báo của Android.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, từ Android 8.0, mọi thông báo bắt buộc phải thuộc về một `NotificationChannel` (Kênh thông báo). Điều này cho phép:
  - Người dùng có thể tùy chỉnh độc lập âm thanh, độ rung hoặc tắt thông báo của từng kênh mà không ảnh hưởng đến các thông báo khác của app.
  - Nhóm em tạo kênh thông báo với ID `dailyflow_reminder`, đặt độ ưu tiên `IMPORTANCE_HIGH` để thông báo xuất hiện dạng biểu ngữ nổi trên cùng màn hình (Heads-up notification) kèm nhạc chuông và rung.

#### **Câu 27: Khi người dùng khởi động lại điện thoại (Reboot), các lịch hẹn báo thức có bị mất không? Cách giải quyết?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức xử lý sự kiện `BOOT_COMPLETED` trong Android.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, mặc định của hệ điều hành Android là khi thiết bị tắt nguồn hoặc khởi động lại, toàn bộ các lịch hẹn trong `AlarmManager` sẽ bị hệ điều hành xóa sạch.
  - Trong phiên bản hiện tại, khi người dùng mở lại app, `TaskListActivity.onResume()` sẽ tải lại danh sách task và gọi `ReminderScheduler.scheduleAll()` để đặt lại các báo thức.
  - Để tự động đặt lại ngay cả khi người dùng chưa mở app sau khi reboot (hướng nâng cấp tiếp theo), ta đăng ký thêm quyền `RECEIVE_BOOT_COMPLETED` và một `BroadcastReceiver` lắng nghe `android.intent.action.BOOT_COMPLETED` để gọi API lấy các việc chưa xong và nạp lại vào `AlarmManager`.

#### **Câu 28: Làm thế nào để ứng dụng cảnh báo công việc quá hạn ngay khi người dùng vừa mở app?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra cách tận dụng vòng đời Activity (Lifecycle onResume).
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, trong vòng đời Activity, nhóm đặt logic kiểm tra trong hàm `onResume()` của `TaskListActivity.java`:
  - Mỗi khi màn hình chính xuất hiện trở lại, hệ thống duyệt qua danh sách công việc, so sánh ngày giờ hẹn của các task chưa hoàn thành với thời gian thực của hệ thống (`System.currentTimeMillis()`).
  - Nếu phát hiện có công việc đã qua giờ mà chưa hoàn thành, app tự động đếm số lượng và bắn một Notification cảnh báo khẩn cấp màu đỏ lên thanh trạng thái: *"⚠️ Bạn có X công việc đã quá hạn!"*.

---

### 📌 NHÓM 6: XỬ LÝ LỖI, GỠ LỖI, HIỆU NĂNG & HƯỚNG PHÁT TRIỂN (CÂU 29 - 35)

#### **Câu 29: Khi server backend bị tắt hoặc mất mạng, ứng dụng Android phản hồi như thế nào?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kỹ thuật xử lý ngoại lệ mạng và trải nghiệm người dùng (UX).
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, trong các callback của Retrofit (`onFailure`), app bắt sự kiện `IOException` / lỗi kết nối và hiển thị thông báo Toast tiếng Việt thân thiện: *"Không kết nối được server. Hãy kiểm tra Backend đã chạy chưa."*, tránh để ứng dụng bị crash đột ngột (Force Close).

#### **Câu 30: Nhóm đã từng gặp lỗi kết nối cơ sở dữ liệu nào trong quá trình phát triển và đã xử lý ra sao?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kinh nghiệm gỡ lỗi (Debugging) thực tế của nhóm.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, nhóm từng gặp lỗi MySQL trả về `Access denied for user 'dailyflow_user'@'172.26.0.1' (using password: YES)`:
  - *Nguyên nhân:* Mật khẩu trong cấu hình biến môi trường của IDE bị dính một dấu cách thừa ở cuối (`"DailyFlow@2026 "`) khiến mật khẩu gửi đi không khớp với mật khẩu trong MySQL container. Đồng thời MySQL 8.4 sử dụng plugin `caching_sha2_password` cần cấp quyền truy cập từ gateway mạng của Docker (`%`).
  - *Cách xử lý:* Nhóm đã chạy lệnh `ALTER USER 'dailyflow_user'@'%' IDENTIFIED BY 'DailyFlow@2026'; GRANT ALL PRIVILEGES ON dailyflow_db.* TO 'dailyflow_user'@'%'; FLUSH PRIVILEGES;` và xóa bỏ khoảng trắng thừa trong cấu hình môi trường. Hệ thống sau đó đã kết nối thành công 100%.

#### **Câu 31: Retrofit Interceptor hoạt động như thế nào trong dự án?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức về kiến trúc Middleware mạng trong Android.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, trong [ApiClient.java](../app/src/main/java/vn/edu/baicuoikynhom5/api/ApiClient.java), nhóm cấu hình một `Interceptor` cho OkHttpClient:
  - Trước khi bất kỳ request nào được gửi đi, Interceptor sẽ can thiệp vào request, lấy token hiện tại từ `TokenStore`.
  - Nếu token tồn tại, Interceptor tự động thêm header `Authorization: Bearer <token>` vào request. Nhờ đó, lập trình viên không cần phải gán token thủ công ở từng phương thức API.

#### **Câu 32: Khi người dùng bấm Đăng xuất thì hệ thống xử lý những gì?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra tính an toàn thông tin và dọn dẹp tài nguyên khi logout.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, trong hàm `logout()` của `TaskListActivity`:
  1. Duyệt qua `allTasks` để hủy toàn bộ các lịch hẹn báo thức đang chờ trong hệ điều hành (`ReminderScheduler.cancel(this, t.id)`) và hủy thông báo quá hạn (`NotificationHelper.cancel(this, 8888)`) để tránh việc tài khoản cũ đổ chuông khi đã đăng xuất.
  2. Xóa sạch dữ liệu phiên và JWT token trong `TokenStore` (`store.clear()`).
  3. Điều hướng người dùng quay trở lại màn hình `LoginActivity` và kết thúc Activity hiện tại (`finish()`).

#### **Câu 33: Tầng GlobalExceptionHandler ở backend mang lại lợi ích gì so với try-catch thủ công?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức Clean Code và xử lý lỗi tập trung theo mô hình AOP.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, việc dùng `@RestControllerAdvice` mang lại 3 lợi ích lớn:
  1. Tách biệt hoàn toàn mã xử lý lỗi ra khỏi mã nghiệp vụ, giúp Controller sạch sẽ và ngắn gọn (Clean Code).
  2. Chuẩn hóa tất cả phản hồi lỗi theo một cấu trúc JSON duy nhất (`ErrorResponse`) cho toàn bộ ứng dụng.
  3. Tránh việc để lộ Stacktrace kỹ thuật nội bộ ra ngoài, ngăn ngừa rò rỉ thông tin hệ thống cho kẻ tấn công.

#### **Câu 34: Tại sao nhóm sử dụng DTO riêng biệt thay vì dùng trực tiếp JPA Entity ở Controller?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức về tính đóng gói và an toàn dữ liệu trong kiến trúc phần mềm.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, việc tách riêng DTO (như `TaskRequest`, `TaskResponse`) mang lại các ưu điểm:
  1. Bảo mật: Tránh lỗi Over-posting (người dùng gửi thêm các trường nguy hiểm như `id` hoặc `role` mà server không mong muốn cập nhật).
  2. Tránh vòng lặp vô tận (Infinite Recursion) khi tuần tự hóa JSON giữa các Entity có quan hệ hai chiều (`@OneToMany` và `@ManyToOne`).
  3. Tối ưu dữ liệu truyền qua mạng: Chỉ gửi những trường mà client thực sự cần hiển thị.

#### **Câu 35: Nếu mở rộng dự án này trong tương lai, nhóm dự định phát triển thêm những tính năng gì?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra tầm nhìn phát triển sản phẩm và định hướng học tập tiếp theo của sinh viên.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ thưa Thầy/Cô, nhóm có kế hoạch nâng cấp 3 tính năng lớn:
  1. Tích hợp tính năng lặp lại công việc (Recurring Tasks): Lặp lại hàng ngày, hàng tuần hoặc hàng tháng.
  2. Bổ sung chế độ Offline-First bằng thư viện **Room Database**: Cho phép người dùng xem và tạo việc khi không có mạng, khi có mạng trở lại hệ thống sẽ tự động đồng bộ (Sync) lên Cloud Server.
  3. Bổ sung tính năng chia sẻ danh sách công việc theo nhóm (Shared Workspace) và thông báo đẩy thời gian thực qua **Firebase Cloud Messaging (FCM)**.

#### **Câu 36: Cơ chế tìm kiếm công việc theo tiêu đề hoạt động như thế nào? Tại sao gõ không dấu vẫn tìm được có dấu?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức xử lý chuỗi Unicode tiếng Việt, thuật toán tìm kiếm đa từ khóa và tối ưu trải nghiệm người dùng (UX) trên di động.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ thưa Thầy/Cô, hệ thống tìm kiếm của nhóm được tối ưu toàn diện qua 3 cơ chế:
  1. **Khử dấu tiếng Việt (VietnameseTelexHelper.stripAccents):** Sử dụng java.text.Normalizer.Form.NFD để tách biệt ký tự gốc và các dấu thanh (combining diacritical marks), sau đó loại bỏ toàn bộ dấu và chuẩn hóa đ/Đ thành d. Khi đó, chuỗi Học lập trình và hoc lap trinh đều trở thành hoc lap trinh. Nhờ đó, người dùng gõ hoc hay học đều tìm thấy kết quả chính xác 100%.
  2. **Tìm kiếm đa từ khóa (Multi-token Search):** Tách từ khóa tìm kiếm thành các token đơn lẻ. Mỗi token đều được so khớp linh hoạt trong cả Tiêu đề và Mô tả chi tiết của công việc. Nhờ vậy, người dùng gõ hoc android vẫn tìm được Học lập trình môn Android dù hai từ không đứng liền nhau.
  3. **Phạm vi tìm kiếm toàn cục (Global Scope):** Khi người dùng kích hoạt tìm kiếm, hệ thống tự động tìm kiếm trên toàn bộ công việc trong hệ thống (không bị giới hạn bởi tab ngày hay danh mục đang chọn). Khi đóng ô tìm kiếm, app tự động khôi phục lại bộ lọc ngày ban đầu mà người dùng đang xem.

#### **Câu 37: Làm thế nào để ứng dụng hỗ trợ 6 chủ đề giao diện khác nhau và đổi giao diện ngay lập tức mà không cần khởi động lại Activity?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kỹ thuật Dynamic Theme, lưu trữ cấu hình SharedPreferences và quản lý WindowInsetsController trong Android.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ, ứng dụng hỗ trợ 6 chủ đề: *Mộng mơ (Pastel Lavender), Tối giản (Minimalist Light), Đại dương (Ocean Breeze), Hoàng hôn (Sunset Glow), Thiên nhiên (Emerald Mint), và Đêm huyền bí (Midnight Dark)*:
  1. **Lưu trữ bền vững:** Chủ đề được lưu trong TokenStore (SharedPreferences) dưới dạng chuỗi mã định danh (TokenStore.THEME_*).
  2. **Cập nhật tức thời (pplyTheme):** Khi người dùng chọn chủ đề từ hộp thoại showThemePickerDialog(), phương thức pplyTheme(themeId) sẽ trực tiếp cập nhật:
     - ootLayout.setBackgroundResource() tương ứng với các drawable gradient hoặc solid.
     - Đổi màu thanh trạng thái window.setStatusBarColor() hòa hợp với dải màu của chủ đề.
     - Dùng WindowInsetsControllerCompat.setAppearanceLightStatusBars() để tự động đổi màu biểu tượng pin/wifi/sóng thành màu đen (trên nền sáng) hoặc màu trắng (trên nền tối/gradient).
     - Cập nhật lại màu chữ, màu nút bấm và nền hộp nhập liệu Quick Add (g_quick_add_glass, g_quick_add_light, hoặc g_quick_add_dark).
  Toàn bộ quá trình diễn ra mượt mà trong chưa đầy 16ms, không cần gọi ecreate() giúp tránh hiện tượng giật/chớp màn hình.

#### **Câu 38: Tại sao nhóm lại đưa nút Làm mới (Refresh) ra ngoài thanh tiêu đề mà không để trong menu? Kỹ thuật xoay biểu tượng được cài đặt ra sao?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra tư duy thiết kế trải nghiệm người dùng (UX) và kỹ thuật Animation trong Android.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ:
  1. **Về mặt trải nghiệm người dùng (UX):** Làm mới dữ liệu là một trong những thao tác thường xuyên nhất khi sử dụng ứng dụng To Do List (đặc biệt khi người dùng vừa chỉnh sửa ở thiết bị khác hoặc muốn kiểm tra đồng bộ với Backend). Việc đưa nút tnRefresh trực tiếp ra thanh tiêu đề bên cạnh nút Tìm kiếm giúp người dùng thực hiện thao tác chỉ với **1 chạm** (1-tap action) thay vì phải mở menu 2 bước.
  2. **Về mặt hiệu ứng phản hồi trực quan:** Khi người dùng bấm nút, hệ thống kích hoạt RotateAnimation từ 0° đến 360° với tâm quay tại chính giữa icon (RELATIVE_TO_SELF, 0.5f), thời lượng 500ms. Hiệu ứng này tạo cảm giác chuyên nghiệp, cho người dùng biết dữ liệu đang được đồng bộ ngay tức thì.

#### **Câu 39: Tại sao khi hiển thị màu danh mục, nhóm lại dùng GradientDrawable trong mã Java thay vì dùng ackgroundTintList trong XML?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra kiến thức xử lý đồ họa động (Drawable programmatic manipulation) và giải quyết lỗi phân mảnh Android.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ thưa Thầy/Cô:
  - Trước đây nhóm dùng ndroid:background="@drawable/bg_dot" kết hợp setBackgroundTintList(). Tuy nhiên, trên một số phiên bản Android và ROM tùy biến (như MIUI, OneUI), việc áp dụng Tint lên một ShapeDrawable tĩnh có sẵn màu #FFFFFF thường bị lỗi pha màu (color blending) hoặc tint không có hiệu lực, dẫn đến chấm danh mục bị hiển thị thành màu trắng vô hình.
  - Nhóm đã tối ưu dứt điểm bằng cách khởi tạo đối tượng GradientDrawable trực tiếp trong mã Java (circle.setShape(GradientDrawable.OVAL); circle.setColor(colorInt);), sau đó gán trực tiếp làm background cho ImageView. Cách làm này đảm bảo 100% hình tròn mang đúng mã màu hex của danh mục trên mọi thiết bị và mọi phiên bản hệ điều hành.

#### **Câu 40: Tại sao icon thông báo trên thanh trạng thái Android (setSmallIcon) bắt buộc phải là vector đặc (solid silhouette) mà không dùng viền nét (stroke)?**
- **🎯 Trọng tâm kiểm tra:** Kiểm tra sự am hiểu sâu sắc về Material Design Notification Guidelines của Google Android.
- **💡 Câu trả lời chuẩn 10 điểm:**
  Dạ thưa Thầy/Cô:
  - Theo tài liệu chính thức của Google Android về Notification Bar: Biểu tượng nhỏ (setSmallIcon) trên thanh trạng thái (Status Bar) được hệ điều hành tự động thu nhỏ về kích thước chỉ khoảng 18dp – 24dp và áp dụng mặt nạ màu đơn sắc (Alpha Channel Mask).
  - Nếu ta sử dụng icon dạng viền mảnh (stroke-based), khi bị thu nhỏ xuống 18dp, hệ điều hành Android sẽ làm mờ các nét viền, dẫn đến icon bị hiển thị thành một khối vuông đen/xám mờ (blob tối) rất khó nhìn.
  - Do đó, nhóm đã tạo riêng file ic_notification.xml với hình chuông đặc hoàn toàn (illColor="#FFFFFFFF"). Khi hiển thị trên Status Bar, hệ thống sẽ render ra hình dáng chuông rõ ràng, sắc nét và chuyên nghiệp chuẩn Material Design.

---

## 7. KỊCH BẢN DEMO CHUẨN 5 PHÚT CHO BUỔI CHẤM ĐIỂM

Để buổi báo cáo trôi chảy, nhóm nên chuẩn bị sẵn:
1. Docker container `dailyflow-mysql` đã bật và đang chạy (`docker ps`).
2. Backend Spring Boot đã bật trên cổng `8080`.
3. Máy ảo Android Emulator đã mở sẵn ứng dụng.

### ⏱️ Trình tự 5 phút demo thuyết phục chuẩn 10 điểm:

- **Phút 01 (Kiểm tra hệ thống Backend & Database):**
  - Mở trình duyệt gõ `http://localhost:8080/api/v1/health`.
  - Giảng viên thấy ngay: `{"status":"UP","database":"CONNECTED","application":"DailyFlow"}`. Chứng minh hệ thống Backend và CSDL đã sẵn sàng hoạt động.

- **Phút 02 (Đăng nhập & Trải nghiệm UI Mới & Nút Làm Mới 360°):**
  - Mở app Android, bấm đăng nhập tài khoản.
  - Show màn hình To Do List mới với nền **Pastel Gradient** tím hồng mộng mơ, thanh Quick Add bo tròn hiệu ứng kính mờ, thẻ công việc bo góc 18dp thanh lịch.
  - Chỉ cho giảng viên thấy phân số đếm công việc thời gian thực (ví dụ `2/3`).
  - **Biểu diễn nút Làm mới (`btnRefresh`)**: Bấm vào biểu tượng Làm mới trên thanh tiêu đề, icon xoay 360° mượt mà và app thông báo *"Đang làm mới dữ liệu..."*.

<<<<<<< Updated upstream
- **Phút 03 (Thử tính năng Thêm nhanh & Gắn sao 1 chạm):**
  - Nhập vào ô `Thêm nhanh công việc...` chữ *"Nộp đồ án Nhóm 5"*, bấm `Enter` trên bàn phím. Thẻ mới xuất hiện ngay trong danh sách với vòng tròn rỗng tím, phân số tổng tăng lên 1.
  - Bấm vào biểu tượng Ngôi sao của việc vừa tạo: Ngôi sao sáng màu tím đặc (High Priority) và thẻ công việc tự động được ưu tiên đẩy lên đầu danh sách.
=======
- **Phút 03 (Thử tính năng Thêm nhanh, Gắn sao & Tìm kiếm thông minh):**
  - Nhập vào ô `+ Add a task...` chữ *"Nộp đồ án Nhóm 5"*, bấm `Enter` trên bàn phím. Thẻ mới xuất hiện ngay trên đầu với vòng tròn rỗng tím, phân số nhảy lên `2/4`.
  - Bấm vào biểu tượng Ngôi sao của việc vừa tạo: Ngôi sao sáng màu tím đặc (High Priority) cực kỳ ấn tượng và công việc được ghim lên đầu danh sách.
  - **Biểu diễn Tìm kiếm thông minh:** Bấm icon Kính lúp, gõ không dấu chữ *"do an"* hoặc *"nop"* ➔ Kết quả lọc ra ngay lập tức công việc *"Nộp đồ án Nhóm 5"* chuẩn xác dù gõ không dấu.
>>>>>>> Stashed changes

- **Phút 04 (Hoàn thành việc & Đổi qua lại 6 phong cách Giao diện):**
  - Bấm vào vòng tròn của việc vừa tạo: Vòng tròn lập tức chuyển thành tím đặc có dấu tích trắng, chữ tự động gạch ngang và phân số cập nhật thành `3/4`.
  - Bấm vào nút Menu góc trái ➔ Chọn *"🎨 Đổi giao diện (6 chủ đề)"* ➔ Thử đổi sang giao diện **Đại dương (Ocean Breeze)**, sau đó đổi sang **Đêm huyền bí (Midnight Dark)** và **Tối giản (Minimalist Light)** để chứng minh app đổi màu toàn diện, mượt mà và không giật lag.

- **Phút 05 (Demo Chuông báo thức & Đóng kết luận):**
  - Mở màn hình Thêm việc chi tiết, tạo 1 việc có giờ hẹn sau thời điểm hiện tại 1 phút.
  - Khi chuông báo reo, kéo thanh thông báo của Android xuống để giảng viên nghe âm thanh chuông báo và nhìn thấy nút **[Đã xong]** và icon chuông sắc nét.
  - Kết thúc buổi báo cáo và mời Thầy/Cô đặt câu hỏi.

---
*Chúc cả Nhóm 5 tự tin, phối hợp nhịp nhàng và đạt điểm tối đa trong buổi bảo vệ đồ án!*
