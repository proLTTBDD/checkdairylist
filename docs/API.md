# Hợp đồng API DailyFlow v1.0

**Base URL**: `http://localhost:8080/api/v1` (development)
**Format**: JSON
**Authentication**: Bearer Token (JWT) — trừ `/health` và `/auth/**`

---

## Quy định chung

### Request Header (các API cần xác thực)
```
Authorization: Bearer <jwt_token>
Content-Type: application/json
```

### Định dạng ngày tháng
```
ISO 8601: YYYY-MM-DD
Ví dụ: 2026-10-25
```

### Giá trị priority
```
LOW | MEDIUM | HIGH
```

### Giá trị status
```
TODO | IN_PROGRESS | DONE
```

### HTTP Status Codes
| Code | Ý nghĩa |
|---|---|
| 200 | Thành công |
| 201 | Tạo mới thành công |
| 204 | Xóa thành công (No Content) |
| 400 | Dữ liệu đầu vào sai |
| 401 | Chưa xác thực (thiếu hoặc sai token) |
| 403 | Không có quyền truy cập (thao tác dữ liệu của người dùng khác) |
| 404 | Không tìm thấy tài nguyên |
| 409 | Dữ liệu bị trùng (ví dụ email hoặc username đã tồn tại) |
| 500 | Lỗi hệ thống |

### Định dạng lỗi chuẩn
```json
{
  "status": 400,
  "message": "Du lieu khong hop le",
  "timestamp": "2026-10-25T10:00:00",
  "errors": {
    "title": "Tiêu đề không được để trống"
  }
}
```

---

## 1. Health Check (TV1)

### GET /api/v1/health
Kiểm tra Backend và database đang hoạt động.

**Response 200:**
```json
{
  "status": "UP",
  "application": "DailyFlow",
  "database": "CONNECTED"
}
```

---

## 2. Auth (TV1)

### POST /api/v1/auth/register
Đăng ký tài khoản mới.

**Request:**
```json
{
  "username": "nguyen_van_a",
  "email": "nguyenvana@email.com",
  "password": "Password@123",
  "fullName": "Nguyễn Văn A"
}
```

**Response 201:**
```json
{
  "message": "Dang ky thanh cong",
  "user": {
    "id": 1,
    "username": "nguyen_van_a",
    "email": "nguyenvana@email.com",
    "fullName": "Nguyễn Văn A",
    "createdAt": "2026-10-25T10:00:00"
  }
}
```

### POST /api/v1/auth/login
Đăng nhập và nhận JWT token.

**Request:**
```json
{
  "email": "nguyenvana@email.com",
  "password": "Password@123"
}
```

**Response 200:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "user": {
    "id": 1,
    "username": "nguyen_van_a",
    "email": "nguyenvana@email.com",
    "fullName": "Nguyễn Văn A"
  }
}
```

---

## 3. User (TV1)

### GET /api/v1/users/me
Xem hồ sơ người dùng hiện tại (cần token).

**Response 200:**
```json
{
  "id": 1,
  "username": "nguyen_van_a",
  "email": "nguyenvana@email.com",
  "fullName": "Nguyễn Văn A",
  "createdAt": "2026-10-25T10:00:00"
}
```

---

## 4. Tasks (TV3)

### GET /api/v1/tasks
Lấy danh sách công việc của người dùng hiện tại.

**Query params (tùy chọn):**
- `date`: lọc theo ngày (YYYY-MM-DD)
- `status`: lọc theo trạng thái
- `priority`: lọc theo độ ưu tiên

**Response 200:**
```json
[
  {
    "id": 1,
    "title": "Học Java Spring Boot",
    "description": "Ôn tập REST API",
    "taskDate": "2026-10-25",
    "taskTime": "14:30:00",
    "priority": "HIGH",
    "status": "TODO",
    "categoryId": 1,
    "categoryName": "Học tập",
    "createdAt": "2026-10-25T08:00:00"
  }
]
```

### GET /api/v1/tasks/{id}
Chi tiết một công việc.

### POST /api/v1/tasks
Tạo công việc mới.

**Request:**
```json
{
  "title": "Học Java Spring Boot",
  "description": "Ôn tập REST API",
  "taskDate": "2026-10-25",
  "taskTime": "14:30",
  "priority": "HIGH",
  "status": "TODO",
  "categoryId": 1
}
```
*(Ghi chú: `taskTime` định dạng `HH:mm` hoặc `HH:mm:ss`, có thể để `null` nếu là việc cả ngày; `priority` mặc định `MEDIUM`, `status` mặc định `TODO`.)*

**Response 201:** Task vừa tạo.

### PUT /api/v1/tasks/{id}
Cập nhật thông tin công việc (giữ nguyên `priority`/`status` cũ nếu không gửi lên).

### PATCH /api/v1/tasks/{id}/status
Cập nhật trạng thái nhanh.

**Request:**
```json
{ "status": "DONE" }
```

### DELETE /api/v1/tasks/{id}
Xóa công việc. **Response 204** (No Content).

---

## 5. Categories (TV5 phối hợp TV3)

### GET /api/v1/categories
Lấy danh mục của người dùng hiện tại.

**Response 200:**
```json
[
  { "id": 1, "name": "Học tập", "color": "#4CAF50" },
  { "id": 2, "name": "Công việc", "color": "#2196F3" }
]
```

### POST /api/v1/categories
Tạo danh mục mới.

**Request:**
```json
{
  "name": "Sức khỏe",
  "color": "#EC407A"
}
```
*(Ghi chú: `color` theo định dạng `#RRGGBB`, nếu bỏ trống mặc định `#846EB2`.)*

**Response 201:**
```json
{ "id": 4, "name": "Sức khỏe", "color": "#EC407A" }
```

### DELETE /api/v1/categories/{id}
Xóa danh mục của chính mình (**Response 204**). Các công việc thuộc danh mục này vẫn được giữ lại (`category_id = NULL`).

---

## 6. Dashboard (TV5 phối hợp TV3)

### GET /api/v1/dashboard/summary
Thống kê tổng quan công việc.

**Query params (tùy chọn):**
- `date`: thống kê theo ngày cụ thể (mặc định: hôm nay)

**Response 200:**
```json
{
  "total": 10,
  "todo": 4,
  "inProgress": 3,
  "done": 3,
  "completionRate": 30
}
```

---

## Ghi chú quan trọng cho nhóm

1. **Backend tự xác định userId từ JWT token** — Android không được gửi userId trong request body
2. **Mọi API Task** phải kiểm tra task thuộc về user đang đăng nhập
3. **Android** gửi token trong header: `Authorization: Bearer <token>`
4. **Khi tích hợp**: test với Postman trước khi gọi từ Android
