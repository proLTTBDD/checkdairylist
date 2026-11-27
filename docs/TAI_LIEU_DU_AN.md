# DailyFlow – Tài liệu kiến trúc dự án (Nhóm 5)

> 📌 **Tài liệu kỹ thuật chính thức:** Mô tả chi tiết kiến trúc, công nghệ, cơ sở dữ liệu, API, client Android và các quyết định kỹ thuật của dự án DailyFlow.
> Hướng dẫn tính năng & câu hỏi vấn đáp: [TONG_QUAN_TINH_NANG.md](TONG_QUAN_TINH_NANG.md) · Hợp đồng API: [API.md](API.md) · Hướng dẫn cài đặt: [SETUP.md](SETUP.md)

---

## 1. Tổng quan hệ thống
DailyFlow là hệ sinh thái quản lý công việc và thời gian cá nhân toàn diện, hoạt động theo mô hình Client-Server hiện đại:
- **Client**: Ứng dụng Android viết bằng Java, tuân thủ nguyên lý thiết kế **Material 3**, tích hợp cơ chế canh giờ ngầm `AlarmManager` và thông báo chuông báo `NotificationChannel`.
- **Server**: RESTful Web Services viết bằng **Spring Boot 3.3.5 (Java 21 LTS)**, bảo mật với **Spring Security 6.3** và **JWT (JSON Web Token)**.
- **Database**: **MySQL 8.4 Server** chạy trong Docker container cô lập, quản trị dữ liệu qua JPA/Hibernate 6.

```mermaid
flowchart TD
    subgraph Client ["Android Client (Java / Material 3)"]
        UI[Material 3 UI: Login / Register / Task List / Task Edit]
        AM[AlarmManager & ReminderScheduler]
        API_CLIENT[Retrofit 2 + OkHttp 3 + Gson]
        STORE[SharedPreferences TokenStore]
    end

    subgraph Server ["Spring Boot 3.3.5 Backend (Java 21)"]
        SEC[Spring Security 6.3 + JwtAuthFilter]
        CTRL[Controllers: Auth, Task, Category, Dashboard, Health]
        SVC[Services: AuthService, TaskService, etc.]
        REPO[Spring Data JPA Repositories]
    end

    subgraph Database ["Docker Container: dailyflow-mysql"]
        DB[(MySQL 8.4: dailyflow_db)]
    end

    UI --> API_CLIENT
    UI --> AM
    API_CLIENT -- "HTTP REST / JSON + Bearer JWT" --> SEC
    SEC --> CTRL
    CTRL --> SVC
    SVC --> REPO
    REPO -- "HikariCP JDBC" --> DB
```

---

## 2. Công nghệ sử dụng & Rationale (Lý do lựa chọn)

| Thành phần | Phiên bản | Lý tưởng & Lý do lựa chọn kỹ thuật |
|---|---|---|
| **Java** | 21 LTS | Bản phát hành hỗ trợ dài hạn (LTS) mới nhất, hiệu năng cao, tương thích đầy đủ Spring Boot 3. |
| **Spring Boot** | 3.3.5 | Framework chuẩn công nghiệp, tự động cấu hình (Auto-configuration), quản lý phụ thuộc đồng nhất qua BOM. |
| **Spring Security** | 6.3 | Bảo vệ ứng dụng chặt chẽ, hỗ trợ cấu hình SecurityFilterChain theo phong cách Lambda DSL hiện đại, quản lý phiên Stateless. |
| **JJWT** | 0.12.6 | Thư viện tạo, ký số (HMAC-SHA256) và xác minh JWT gọn nhẹ, tốc độ cao. |
| **MySQL** | 8.4 LTS | Hệ quản trị CSDL quan hệ tin cậy, chạy qua Docker Compose giúp mọi thành viên trong nhóm có môi trường phát triển đồng nhất 100%. |
| **Maven Wrapper** | 3.9.9 | Đảm bảo tính nhất quán của build tool trên mọi hệ điều hành (tránh lỗi Guice phát sinh trên Maven 3.10.0). |
| **Android Client** | minSdk 25, compileSdk 36, Java 11 | Tương thích hơn 95% thiết bị Android hiện nay, tận dụng đầy đủ bộ thư viện Material Components 3 và ViewBinding. |
| **Retrofit 2 & OkHttp** | 2.11.0 / 4.12.0 | Chuẩn kết nối HTTP mạng cho Android: tự động chuyển đổi JSON sang Java Object qua Gson, hỗ trợ Interceptor tự động gắn Bearer Token. |

---

## 3. Cấu trúc mã nguồn Backend (`backend/src/main/java/com/dailyflow`)

```
backend/src/main/java/com/dailyflow/
├── BackendApplication.java              # Điểm khởi động ứng dụng Spring Boot
├── auth/                                # Đăng ký, Đăng nhập, Băm mật khẩu
│   ├── AuthController.java              # POST /api/v1/auth/register, POST /api/v1/auth/login
│   ├── AuthService.java                 # Logic xác thực, tạo user, tạo 3 category mặc định
│   ├── LoginRequest.java                # Record DTO đăng nhập
│   └── RegisterRequest.java             # Record DTO đăng ký
├── category/                            # Quản lý danh mục
│   ├── Category.java                    # Entity: id, name, color, user_id
│   ├── CategoryController.java          # GET, POST, DELETE /api/v1/categories
│   ├── CategoryRepository.java          # Truy vấn danh mục theo user
│   ├── CategoryRequest.java             # Record DTO tạo danh mục
│   └── CategoryResponse.java            # Record DTO trả về danh mục
├── config/                              # Cấu hình hệ thống & Health Check
│   └── HealthController.java            # GET /api/v1/health (kiểm tra kết nối DB)
├── dashboard/                           # Bảng điều khiển thống kê
│   ├── DashboardController.java         # GET /api/v1/dashboard/summary
│   └── DashboardSummary.java            # Record: total, todo, inProgress, done, completionRate
├── exception/                           # Xử lý ngoại lệ tập trung
│   ├── AccessDeniedException.java       # 403 Forbidden
│   ├── ConflictException.java           # 409 Conflict
│   ├── ResourceNotFoundException.java   # 404 Not Found
│   ├── UnauthorizedException.java       # 401 Unauthorized
│   └── GlobalExceptionHandler.java      # Chuyển đổi mọi lỗi sang JSON chuẩn (400, 401, 403, 404, 409, 500)
├── security/                            # Lớp bảo mật & JWT
│   ├── JwtAuthFilter.java               # Đọc Header Authorization: Bearer, nạp userId vào SecurityContext
│   ├── JwtService.java                  # Ký và giải mã JWT token (HS256, hạn 24h)
│   └── SecurityConfig.java              # Cấu hình Stateless, tắt CSRF, phân quyền endpoint, cấp BCryptPasswordEncoder
├── task/                                # Nghiệp vụ Quản lý công việc
│   ├── Priority.java                    # Enum: LOW, MEDIUM, HIGH
│   ├── TaskStatus.java                  # Enum: TODO, IN_PROGRESS, DONE
│   ├── Task.java                        # Entity: id, title, description, task_date, task_time, priority, status
│   ├── TaskController.java              # GET, POST, PUT, DELETE, PATCH status /api/v1/tasks
│   ├── TaskRepository.java              # Query lọc theo user, date, status, priority
│   ├── TaskService.java                 # CRUD Task, kiểm tra quyền sở hữu (task thuộc về user)
│   ├── TaskRequest.java                 # Record DTO tạo/sửa task
│   ├── TaskResponse.java                # Record DTO trả về task
│   └── StatusRequest.java               # Record DTO cập nhật trạng thái
└── user/                                # Quản lý người dùng
    ├── User.java                        # Entity: id, username, email, password (BCrypt), full_name
    ├── UserController.java              # GET /api/v1/users/me
    ├── UserRepository.java              # Truy vấn user theo email/username
    └── UserResponse.java                # Record DTO hồ sơ user (ẩn password)
```

---

## 4. Cơ sở dữ liệu (`database/schema.sql`)

Hệ cơ sở dữ liệu `dailyflow_db` được thiết kế chuẩn hóa bậc 3 (3NF) với bảng mã `utf8mb4` và collation `utf8mb4_unicode_ci`:

```mermaid
erDiagram
    users ||--o{ categories : "owns (1:N)"
    users ||--o{ tasks : "owns (1:N)"
    categories ||--o{ tasks : "classifies (1:N)"

    users {
        bigint id PK
        varchar username UK
        varchar email UK
        varchar password
        varchar full_name
        datetime created_at
        datetime updated_at
    }

    categories {
        bigint id PK
        bigint user_id FK
        varchar name
        varchar color
        datetime created_at
    }

    tasks {
        bigint id PK
        bigint user_id FK
        bigint category_id FK
        varchar title
        text description
        date task_date
        time task_time
        enum priority
        enum status
        datetime created_at
        datetime updated_at
    }
```

### Các ràng buộc quan trọng:
1. **Khóa ngoại & Hành vi Cascade:**
   - `tasks.user_id` và `categories.user_id` có `ON DELETE CASCADE`: Khi xóa tài khoản người dùng, toàn bộ công việc và danh mục liên quan sẽ bị xóa tự động để bảo toàn tính toàn vẹn dữ liệu.
   - `tasks.category_id` có `ON DELETE SET NULL`: Khi người dùng xóa một danh mục, các công việc thuộc danh mục đó không bị xóa mà chỉ gán `category_id = NULL` (trở về trạng thái "Chưa phân loại"), giúp tránh mất mát công việc quan trọng của người dùng.
2. **Tối ưu hóa hiệu năng (Indexes):**
   - `idx_tasks_user_date (user_id, task_date)`: Tối ưu cho màn hình chính khi tải công việc theo ngày hẹn.
   - `idx_tasks_user_status (user_id, status)`: Tối ưu cho việc đếm thống kê Dashboard (Cần làm, Đang làm, Hoàn thành).

---

## 5. Kiến trúc Client Android (`app/src/main/java/vn/edu/baicuoikynhom5`)

### Các màn hình và Module chính:
- **`LoginActivity` & `RegisterActivity`**: Giao diện đăng nhập/đăng ký thẻ nổi (Card badge), các ô nhập bo góc 16dp với biểu tượng trực quan, kiểm tra tính hợp lệ dữ liệu ngay tại client trước khi gọi API.
- **`TaskListActivity` (Màn hình trung tâm với Giao diện Modern Aesthetic)**: 
  - **Modern Top Bar**: Menu hamburger, tiêu đề trung tâm, tìm kiếm thời gian thực theo từ khóa.
  - **Live Fraction Counter**: Bộ đếm tỉ lệ hoàn thành nhiệm vụ dạng `0/9`, `2/3`, `3/3` nhảy động theo thời gian thực.
  - **Quick Add Bar**: Thêm nhanh công việc ngay trong 1 giây qua khung bo tròn pill (`Thêm nhanh công việc...`).
  - **Dual Theme Switcher**: Hỗ trợ chuyển đổi song song 2 phong cách giao diện: **Mộng mơ (Pastel Gradient tím hồng glassmorphism)** và **Tối giản (Minimalist Light trắng phớt lavender)**. Lựa chọn được lưu bền vững qua `TokenStore`.
  - **Filter Chips Bar**: Dải chip cuộn ngang bo tròn 16dp: *Tất cả, Hôm nay, ⭐ Quan trọng, Chưa xong, Đã hoàn thành*.
- **`TaskEditActivity` & Smart Date/Time Picker**:
  - Thẻ chọn ngày trực quan (`cardPickDate`) mở `MaterialDatePicker` (mặc định là ngày hôm nay hoặc ngày/danh mục đang lọc).
  - Thẻ chọn giờ tương tác (`cardPickTime`) mở `MaterialTimePicker` kiểu 24h, kèm nút `btnClearTime` ("Cả ngày") để xóa giờ hẹn chỉ với 1 chạm.
  - Chọn mức độ ưu tiên (`LOW`, `MEDIUM`, `HIGH`), trạng thái (`TODO`, `IN_PROGRESS`, `DONE`) và danh mục dạng Chip cuộn ngang có chấm màu.
- **`VietnameseTelexHelper` (Bộ gõ Tiếng Việt tích hợp)**:
  - Tự động bắt sự kiện gõ Telex (`aa->â`, `aw->ă`, `ee->ê`, `oo->ô`, `ow->ơ`, `uw->ư`, `dd->đ`; `s/f/r/x/j/z` thêm/xóa dấu thanh) và hỗ trợ VNI (`1..5, 0`), đồng thời bảo toàn các từ tiếng Anh có cấu trúc âm tiết khác tiếng Việt (như `tasks`, `notes`, `apps`, `bugs`).
  - Gắn vào các trường nhập liệu (`etTitle`, `etDescription`, `etFullName`, dialog thêm danh mục), giúp người dùng gõ có dấu mượt mà ngay trên máy ảo mà không cần cài thêm bàn phím bên ngoài.
- **`TaskAdapter` (Thẻ công việc cao cấp bo góc 18dp)**:
  - Checkbox tròn màu tím (viền rỗng khi chưa xong, tím đặc có tích trắng khi xong), đổi trạng thái 1 chạm.
  - Nút Ngôi sao (Star Priority) 1 chạm để đánh dấu việc quan trọng (`HIGH Priority`).
  - Dòng thông tin phụ hiển thị danh mục, ngày/giờ hẹn và trạng thái đếm ngược thời gian thực (`Còn ...` / `Quá hạn ...` tô màu đỏ hoặc vàng cam), tự cập nhật mỗi 30 giây.
  - Thuật toán sắp xếp thông minh: Việc chưa xong lên trước, việc có sao lên trên cùng, sắp xếp theo ngày/giờ, việc đã xong xếp cuối.
- **`reminder/` (Hệ thống canh giờ & Báo thức)**:
  - `ReminderScheduler`: Quản lý lập lịch với `AlarmManager` (`setExactAndAllowWhileIdle()` đánh thức máy kể cả trong Doze Mode).
  - `ReminderReceiver`: BroadcastReceiver tiếp nhận sự kiện khi đến giờ hẹn.
  - `NotificationHelper`: Khởi tạo và phát thông báo mức độ ưu tiên cao (`IMPORTANCE_HIGH`) kèm âm thanh chuông báo và nút hành động nhanh.

---

> 📖 **Cẩm nang bảo vệ đồ án toàn diện:** Xem chi tiết 35 câu hỏi vấn đáp chuẩn bị cho buổi bảo vệ tại [HUONG_DAN_VAN_DAP_TOAN_DIEN.md](HUONG_DAN_VAN_DAP_TOAN_DIEN.md).


---

## 6. Phân công công việc theo thành viên (Bảo vệ đồ án)

| Thành viên | Phụ trách chính | Sản phẩm bàn giao | Tình trạng |
|---|---|---|---|
| **Thành viên 1** | **Backend Lead & Auth/Security** | Kiến trúc Spring Boot, Spring Security 6.3, JWT Filter, Docker MySQL, Service băm BCrypt. | Hoàn thành 100%, Đã kiểm thử |
| **Thành viên 2** | **Android Auth & UI Design System** | Giao diện Material 3, LoginActivity, RegisterActivity, TokenStore SharedPreferences, Theme/Color palette. | Hoàn thành 100%, Build thành công |
| **Thành viên 3** | **Backend Task API & Database Design** | CRUD Task, PATCH status, Schema SQL, Indexing, GlobalExceptionHandler, Health Check. | Hoàn thành 100%, Đã kiểm thử |
| **Thành viên 4** | **Android Task Management & Smart Picker** | TaskEditActivity, 1-touch cardPickDate (MaterialDatePicker) & cardPickTime (MaterialTimePicker), TaskAdapter với 1-touch status toggle & countdown. | Hoàn thành 100%, Build thành công |
| **Thành viên 5** | **Canh giờ ngầm, Notification, Danh mục & Telex** | AlarmManager, ReminderScheduler, chuông báo + rung, thông báo hỏi hoàn thành sau 15p, CategoryActivity, Dashboard API, VietnameseTelexHelper. | Hoàn thành 100%, Build thành công |

---

## 7. Lịch sử xử lý lỗi kỹ thuật (Troubleshooting Log)

1. **Lỗi `release version 5 not supported` khi compile Java:**
   - *Nguyên nhân:* Maven mặc định dùng target Java 5 cổ xưa khi thiếu plugin compiler.
   - *Giải pháp:* Cấu hình `maven-compiler-plugin` với `<release>21</release>`.
2. **Lỗi `Access denied for user 'root'@'...'` khi chạy IntelliJ:**
   - *Nguyên nhân:* IntelliJ không tự nạp biến từ file `.env` cục bộ.
   - *Giải pháp:* Thiết lập giá trị mật khẩu mặc định an toàn trong `application.yml` khớp với docker-compose.
3. **Lỗi `Port 8080 was already in use`:**
   - *Nguyên nhân:* Tiến trình backend chạy ngầm trước đó chưa được dừng giải phóng socket.
   - *Giải pháp:* Dùng lệnh PowerShell tìm và dừng tiến trình chiếm cổng (`Stop-Process -Force`).
4. **Cải tiến UX Date/Time Picker (Tối giản 1 chạm):**
   - *Vấn đề:* Khung chọn giờ quay số truyền thống hoặc các thanh cuộn ngang nhiều nút gây rối mắt.
   - *Giải pháp:* Tinh giản thành 2 thẻ tương tác trực tiếp `cardPickDate` (`MaterialDatePicker`) và `cardPickTime` (`MaterialTimePicker` 24h) kèm nút `Cả ngày` 1 chạm, gọn gàng và dễ thao tác.
5. **Khắc phục lỗi không gõ được tiếng Việt có dấu trên Máy ảo (Android Emulator):**
   - *Nguyên nhân:* Máy ảo Android Studio mặc định xem bàn phím PC là bàn phím cứng tiếng Anh, không tiếp nhận phím băm từ Unikey/EVKey trên Windows.
   - *Giải pháp:* Nhúng bộ gõ `VietnameseTelexHelper` trực tiếp vào `EditText` để chuyển đổi ký tự Telex tức thì theo thời gian thực (gõ `hocj` → `học`, `tieengs` → `tiếng`), đồng thời cấu hình kết nối JDBC MySQL nhận trọn vẹn UTF-8 (`useUnicode=true&characterEncoding=UTF-8`).
