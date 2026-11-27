# DailyFlow - Ứng dụng quản lý công việc hàng ngày

## Giới thiệu
DailyFlow là ứng dụng Android giúp người dùng quản lý công việc hàng ngày với Backend Spring Boot và MySQL.

## Công nghệ
| Layer | Công nghệ |
|---|---|
| Android | Java, XML, Material 3, Retrofit 2, OkHttp 3, AlarmManager |
| Backend | Spring Boot 3.3.5, Java 21, Maven |
| Database | MySQL 8.4 (Docker) |
| Bảo mật | Spring Security 6.3, JWT (JJWT 0.12.6), BCrypt |

## Cấu trúc dự án
```
DailyFlow/
├── app/                              # Android Studio project (Java)
├── backend/                          # Spring Boot Backend (Maven)
├── database/
│   └── schema.sql                    # Schema database đã chốt
├── docs/
│   ├── API.md                        # Hợp đồng API
│   ├── SETUP.md                      # Hướng dẫn cài đặt
│   ├── TAI_LIEU_DU_AN.md             # Tài liệu kiến trúc kỹ thuật
│   ├── TONG_QUAN_TINH_NANG.md        # Tổng quan tính năng & file nguồn
│   └── HUONG_DAN_VAN_DAP_TOAN_DIEN.md# Cẩm nang vấn đáp 35 câu hỏi & Demo
├── scripts/
│   └── test-api.ps1                  # Script PowerShell kiểm thử nhanh API
├── docker-compose.yml                # Khởi chạy MySQL
├── .env.example                      # Mẫu cấu hình (KHÔNG commit .env)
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
git clone https://github.com/proLTTBDD/checkdairylist.git
cd checkdairylist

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

## Tài liệu chi tiết (`docs/`)
- [docs/TAI_LIEU_DU_AN.md](docs/TAI_LIEU_DU_AN.md) — Kiến trúc 3 tầng, sơ đồ luồng dữ liệu, thiết kế CSDL & cấu trúc code.
- [docs/TONG_QUAN_TINH_NANG.md](docs/TONG_QUAN_TINH_NANG.md) — Bảng đối chiếu chi tiết từng tính năng ↔ file nguồn Android ↔ endpoint Backend.
- [docs/HUONG_DAN_VAN_DAP_TOAN_DIEN.md](docs/HUONG_DAN_VAN_DAP_TOAN_DIEN.md) — Cẩm nang bảo vệ đồ án (35 câu hỏi vấn đáp + đáp án chuẩn + kịch bản demo 5 phút).
- [docs/API.md](docs/API.md) — Hợp đồng RESTful API (Auth, User, Tasks, Categories, Dashboard, Health).
- [docs/SETUP.md](docs/SETUP.md) — Hướng dẫn cài đặt môi trường & khắc phục lỗi thường gặp.

## Phân công thành viên
| Thành viên | Nhánh Git | Nhiệm vụ chính |
|---|---|---|
| TV1 (Trưởng nhóm) | `feature/auth` | Backend nền tảng, Spring Security, JWT, Docker MySQL |
| TV2 | `feature/android-auth` | Android Auth (`LoginActivity`, `RegisterActivity`), `TokenStore`, Material 3 UI |
| TV3 | `feature/task-api` | Backend Task CRUD, Schema SQL, `GlobalExceptionHandler`, Health Check |
| TV4 | `feature/android-task` | Android Task screens (`TaskListActivity`, `TaskEditActivity`, `TaskAdapter`) |
| TV5 | `feature/dashboard` | Nhắc việc ngầm (`AlarmManager`), Danh mục (`CategoryActivity`), Dashboard API, `VietnameseTelexHelper` |

## Quy tắc Git
- **KHÔNG** push trực tiếp vào `main`
- Tạo branch riêng → commit → Pull Request → review → merge vào `develop`
- `main`: bản ổn định để demo
- `develop`: tích hợp các chức năng

## Liên hệ
TV1 (Trưởng nhóm): phụ trách Backend nền tảng và Auth
