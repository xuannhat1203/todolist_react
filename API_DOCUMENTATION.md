# TodoList API Documentation

## Authentication Endpoints

### 1. Đăng ký tài khoản
**POST** `/api/auth/register`

**Request Body:**
```json
{
    "username": "testuser",
    "password": "password123",
    "email": "test@example.com"
}
```

**Response (Success - 200):**
```json
{
    "id": 1,
    "username": "testuser",
    "email": "test@example.com",
    "message": "Đăng ký thành công"
}
```

**Response (Error - 409):**
```json
{
    "success": false,
    "message": "User already exists",
    "errors": {
        "message": "Username đã tồn tại"
    },
    "status": "CONFLICT",
    "statusCode": 409,
    "path": "/api/auth/register",
    "timestamp": "2024-01-01T10:00:00"
}
```

### 2. Đăng nhập
**POST** `/api/auth/login`

**Request Body:**
```json
{
    "username": "testuser",
    "password": "password123"
}
```

**Response (Success - 200):**
```json
{
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "type": "Bearer",
    "username": "testuser",
    "message": "Đăng nhập thành công"
}
```

**Response (Error - 401):**
```json
{
    "success": false,
    "message": "Invalid credentials",
    "errors": {
        "message": "Tên đăng nhập hoặc mật khẩu không đúng"
    },
    "status": "UNAUTHORIZED",
    "statusCode": 401,
    "path": "/api/auth/login",
    "timestamp": "2024-01-01T10:00:00"
}
```

### 3. Lấy thông tin user hiện tại
**GET** `/api/auth/me`

**Headers:**
```
Authorization: Bearer <token>
```

## Validation Rules

### UserRequestRegister
- `username`: Bắt buộc, 3-20 ký tự
- `password`: Bắt buộc, ít nhất 6 ký tự
- `email`: Bắt buộc, định dạng email hợp lệ

### UserRequestLogin
- `username`: Bắt buộc
- `password`: Bắt buộc

## Error Codes

- **400**: Bad Request - Dữ liệu không hợp lệ
- **401**: Unauthorized - Thông tin đăng nhập không đúng
- **409**: Conflict - Username hoặc email đã tồn tại
- **500**: Internal Server Error - Lỗi server

## Cấu hình JWT

Trong `application.properties`:
```properties
jwt.secret=yourSecretKey12345
jwt.expire=3600000     # 1 giờ (milliseconds)
jwt.refresh=86400000   # 24 giờ (milliseconds)
```

## Database Schema

### User Table
```sql
CREATE TABLE user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

## Security Features

1. **Password Encryption**: Sử dụng BCrypt để mã hóa mật khẩu
2. **JWT Authentication**: Token-based authentication
3. **Input Validation**: Validation cho tất cả input
4. **Exception Handling**: Xử lý lỗi toàn diện
5. **CORS Support**: Hỗ trợ Cross-Origin requests

## Testing với Postman/curl

### Đăng ký:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123",
    "email": "test@example.com"
  }'
```

### Đăng nhập:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'
```

### Sử dụng token:
```bash
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer <your-token>"
```
