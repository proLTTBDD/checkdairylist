# DailyFlow - Ứng dụng quản lý công việc hàng ngày

## Giới thiệu
DailyFlow là ứng dụng Android giúp người dùng quản lý công việc hàng ngày với Backend Spring Boot và MySQL.

## Công nghệ
| Layer | Công nghệ |
|---|---|
| Android | Java, XML, Retrofit, Navigation Component |
| Backend | Spring Boot 4.1.2, Java 21, Maven |
| Database | MySQL 8.4 (Docker) |
| Bảo mật | Spring Security, JWT |

## Cấu trúc dự án
```
DailyFlow/
├── app/                   # Android Studio project (Java)
├── backend/               # Spring Boot Backend (Maven)
├── database/
│   └── schema.sql         # Schema database đã chốt
├── docs/
│   ├── API.md             # Hợp đồng API
│   └── SETUP.md           # Hướng dẫn cài đặt
├── docker-compose.yml     # Khởi chạy MySQL
├── .env.example           # Mẫu cấu hình (KHÔNG commit .env)
└── README.md
```

## Yêu cầu hệ thống
- Java JDK 21
- Docker Desktop
- Android Studio (Iguana trở lên)
- IntelliJ IDEA (khuyến nghị cho Backend)

## Cách chạy dự án

### 1. Clone và cấu hình
```bash
git clone <URL_REPO>
cd BaiCuoiKyNhom5

# Tạo file .env từ mẫu
copy .env.example .env
# Mở .env và thay mật khẩu thật của bạn
```

### 2. Khởi động MySQL
```bash
docker compose up -d mysql
docker compose ps           # Kiểm tra container đang chạy
docker compose logs mysql   # Xem log nếu có lỗi
```

### 3. Chạy Backend
Mở IntelliJ IDEA → File → Open → chọn thư mục `backend/`

Thêm biến môi trường trong Run Configurations:
```
DB_URL=jdbc:mysql://localhost:3306/dailyflow_db
DB_USERNAME=dailyflow_user
DB_PASSWORD=<mật khẩu trong .env của bạn>
```

Chạy `BackendApplication.java` → kiểm tra:
```
http://localhost:8080/api/v1/health
```
Kết quả: `{"status":"UP","application":"DailyFlow","database":"CONNECTED"}`

### 4. Mở Android project
Mở Android Studio → chọn thư mục gốc `BaiCuoiKyNhom5/`

## Phân công thành viên
| Thành viên | Nhánh Git | Nhiệm vụ |
|---|---|---|
| TV1 (Trưởng nhóm) | `feature/auth` | Backend Auth, JWT, nền tảng |
| TV2 | `feature/android-auth` | Android UI, màn hình Auth |
| TV3 | `feature/task-api` | Backend Task CRUD |
| TV4 | `feature/android-task` | Android Task screens |
| TV5 | `feature/dashboard` | Dashboard, Categories, QA |

## Quy tắc Git
- **KHÔNG** push trực tiếp vào `main`
- Tạo branch riêng → commit → Pull Request → review → merge vào `develop`
- `main`: bản ổn định để demo
- `develop`: tích hợp các chức năng

## Liên hệ
TV1 (Trưởng nhóm): phụ trách Backend nền tảng và Auth
