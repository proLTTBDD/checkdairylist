# Hướng dẫn cài đặt DailyFlow

## Yêu cầu phần mềm

| Phần mềm | Phiên bản | Link tải |
|---|---|---|
| Java JDK | 21 LTS | https://adoptium.net/ |
| Docker Desktop | Mới nhất | https://www.docker.com/products/docker-desktop |
| Android Studio | Iguana+ | https://developer.android.com/studio |
| IntelliJ IDEA | Community/Ultimate | https://www.jetbrains.com/idea/ |
| Git | Mới nhất | https://git-scm.com/ |
| Postman | Mới nhất | https://www.postman.com/ |

## Bước 1 - Cấu hình môi trường

```bash
# Sao chép file .env.example thành .env
copy .env.example .env   # Windows
cp .env.example .env     # macOS/Linux
```

Mở file `.env` và thay các giá trị mẫu:
```
DB_PASSWORD=<mật khẩu bạn tự đặt, ví dụ DailyFlow2026>
MYSQL_ROOT_PASSWORD=<mật khẩu root, ví dụ DailyFlowRoot2026>
DB_URL=jdbc:mysql://localhost:3306/dailyflow_db
DB_USERNAME=dailyflow_user
```

> ⚠️ KHÔNG commit file .env lên GitHub!

## Bước 2 - Khởi động MySQL

```bash
docker compose up -d mysql
```

Kiểm tra:
```bash
docker compose ps
# Phải thấy: dailyflow-mysql   Up (healthy)
```

Nếu lần đầu chạy, MySQL sẽ tự động tạo database từ `database/schema.sql`.

## Bước 3 - Mở Backend trong IntelliJ

1. Mở IntelliJ IDEA
2. File → Open → chọn thư mục `backend/`
3. Chọn "Open as Maven Project" nếu được hỏi
4. Chờ Maven tải dependencies (có thể mất 2-5 phút lần đầu)
5. Kiểm tra Project SDK: File → Project Structure → SDK = Java 21

### Cấu hình biến môi trường trong IntelliJ

1. Mở Run → Edit Configurations...
2. Chọn cấu hình `BackendApplication`
3. Vào mục "Environment variables" → thêm:
```
DB_URL=jdbc:mysql://localhost:3306/dailyflow_db
DB_USERNAME=dailyflow_user
DB_PASSWORD=<mật khẩu DB_PASSWORD trong .env của bạn>
```

### Chạy Backend

Nhấn nút Run (▶) cạnh class `BackendApplication.java`

Hoặc mở Terminal tại thư mục `backend/`:
```bash
# Windows
.\mvnw.cmd spring-boot:run -Dspring-boot.run.jvmArguments="-DDB_PASSWORD=your_password -DDB_USERNAME=dailyflow_user"
```

## Bước 4 - Kiểm tra hệ thống

Mở Postman hoặc trình duyệt:
```
GET http://localhost:8080/api/v1/health
```

Kết quả đạt yêu cầu:
```json
{
  "status": "UP",
  "application": "DailyFlow",
  "database": "CONNECTED"
}
```

## Bước 5 - Mở Android project

1. Mở Android Studio
2. File → Open → chọn thư mục gốc `BaiCuoiKyNhom5/`
3. Chờ Gradle sync hoàn tất
4. Chạy trên Emulator (API 25+)

## Xử lý lỗi thường gặp

### Backend lỗi "Access denied"
- Kiểm tra `DB_USERNAME` và `DB_PASSWORD` trong IntelliJ Run Configuration
- Đảm bảo khớp với giá trị trong `.env`

### Backend lỗi "Communications link failure"
- Kiểm tra Docker Desktop đang chạy
- Chạy `docker compose ps` để kiểm tra container
- Đảm bảo cổng 3306 không bị chương trình khác chiếm

### Backend lỗi schema validation
- Không đổi `ddl-auto: validate` thành `create` hoặc `create-drop`
- Kiểm tra Entity Java có khớp với bảng trong `schema.sql` không
- Gửi lỗi đỏ trong console cho TV1 xử lý

### Docker: MySQL không khởi động được
```bash
docker compose logs mysql    # Xem log chi tiết
docker compose down          # Dừng container
docker compose up -d mysql   # Khởi động lại
```

> ⚠️ Chỉ xóa volume khi được TV1 đồng ý và đã backup dữ liệu
