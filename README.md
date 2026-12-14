# Đặt phòng họp

Project Maven Spring Boot dùng Java 21 để thử workflow với Aider. Mô hình dưới đây là thiết kế cho phần triển khai sau.

## Chạy trong WSL

```bash
mise exec java@21 -- ./mvnw spring-boot:run
```

Nếu Java 21 đã có trong `PATH`, chạy trực tiếp `./mvnw spring-boot:run`.

## Sơ đồ thực thể

```mermaid
erDiagram
    ROOM ||--o{ BOOKING : "được đặt"
    MEMBER ||--o{ BOOKING : "đặt"

    ROOM {
        bigint id PK
        string name
    }
    MEMBER {
        bigint id PK
        string name
    }
    BOOKING {
        bigint id PK
        bigint room_id FK
        bigint member_id FK
        instant starts_at
        instant ends_at
        string status "CONFIRMED hoặc CANCELLED"
    }
```

Mỗi lượt đặt thuộc về một phòng và một thành viên. Lưu thời điểm dưới dạng UTC và dùng khoảng nửa mở `[starts_at, ends_at)` để hai lượt có thể nối tiếp nhau.

## Nghiệp vụ cần triển khai

### 1. Đặt phòng

- Xác nhận phòng và thành viên tồn tại. Giờ bắt đầu phải ở tương lai và giờ kết thúc phải sau giờ bắt đầu.
- Từ chối nếu có lượt `CONFIRMED` cho cùng phòng với `starts_at < giờ kết thúc mới` và `ends_at > giờ bắt đầu mới`. Hai lượt sát nhau được phép. Lượt `CANCELLED` không giữ chỗ.
- Khi hợp lệ, tạo lượt ở trạng thái `CONFIRMED`. Nếu hai yêu cầu đồng thời muốn đặt cùng phòng vào các khoảng trùng nhau, chỉ một yêu cầu được xác nhận.

### 2. Hủy lượt đặt

- Chỉ thành viên đã đặt mới được hủy và phải hủy trước giờ bắt đầu.
- Chuyển lượt từ `CONFIRMED` sang `CANCELLED`, giữ bản ghi để tra cứu. Khoảng giờ được giải phóng ngay sau khi hủy thành công.
- Nếu chính người đặt gửi lại yêu cầu cho lượt đã hủy, trả về trạng thái `CANCELLED` hiện có, kể cả sau giờ bắt đầu.
