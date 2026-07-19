# GEARSHOP - Website bán phụ kiện gaming

GEARSHOP là website bán phụ kiện gaming được xây dựng bằng **Spring Boot**, **Thymeleaf**, **MySQL** và **JavaScript**. Dự án có các chức năng cơ bản như đăng ký, đăng nhập, xem sản phẩm, xem chi tiết sản phẩm, giỏ hàng, thanh toán, lịch sử đơn hàng và trang quản lý cho admin.

## 1. Công nghệ sử dụng

- Java 17 hoặc cao hơn
- Spring Boot
- Spring Data JPA
- Spring Security
- Thymeleaf
- MySQL
- Maven
- HTML, CSS, JavaScript
- Bootstrap hoặc CSS custom

## 2. Cấu trúc thư mục chính

```text
src/main/java/vn/gearshop/backend/
├── config/              # Cấu hình Security, CORS, PasswordEncoder
├── controller/          # Controller điều hướng web và API
├── dto/                 # Request/Response DTO
├── entity/              # Entity ánh xạ database
├── repository/          # Repository thao tác database
├── service/             # Xử lý nghiệp vụ
├── utils/               # JWT utils hoặc tiện ích khác
└── BackendApplication.java

src/main/resources/
├── templates/           # Giao diện Thymeleaf
│   ├── fragments/       # navbar.html, footer nếu có
│   ├── admin/           # Trang quản lý admin
│   ├── index.html
│   ├── login.html
│   ├── register.html
│   ├── cart.html
│   ├── checkout.html
│   └── order-history.html
├── static/              # CSS, JS, hình ảnh
└── application.properties
```

## 3. Chức năng chính

### Người dùng

- Đăng ký tài khoản
- Đăng nhập tài khoản
- Xem danh sách sản phẩm
- Xem chi tiết sản phẩm
- Thêm sản phẩm vào giỏ hàng
- Xem giỏ hàng
- Thanh toán đơn hàng
- Xem lịch sử đơn hàng
- Đăng xuất

### Admin

- Quản lý sản phẩm
- Quản lý danh mục
- Quản lý đơn hàng
- Quản lý người dùng
- Quản lý voucher
- Xem dashboard tổng quan

## 4. Cấu hình database

Tạo database trong MySQL:

```sql
CREATE DATABASE gearshop_db;
```

Sau đó mở file:

```text
src/main/resources/application.properties
```

Cấu hình ví dụ:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/gearshop_db
spring.datasource.username=root
spring.datasource.password=

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

server.port=8080
```

Nếu MySQL của bạn có mật khẩu, sửa dòng:

```properties
spring.datasource.password=mat_khau_mysql_cua_ban
```

## 5. Cách chạy project

### Cách 1: Chạy bằng IDE

1. Mở project bằng IntelliJ IDEA hoặc VS Code.
2. Mở file `BackendApplication.java`.
3. Bấm nút **Run**.
4. Mở trình duyệt và truy cập:

```text
http://localhost:8080/login
```

### Cách 2: Chạy bằng terminal

Mở terminal tại thư mục gốc có file `pom.xml`, sau đó chạy:

```bash
.\mvnw spring-boot:run
```

Nếu dùng Maven Wrapper trên Windows:

```bash
mvnw.cmd spring-boot:run
```

## 6. Tài khoản admin

Nếu chưa có tài khoản admin, đăng ký tài khoản bình thường trước tại:

```text
http://localhost:8080/register
```

Sau đó vào MySQL và đổi role tài khoản đó thành `ADMIN`:

```sql
UPDATE users
SET role = 'ADMIN', active = 1
WHERE username = 'admin';
```

Kiểm tra danh sách tài khoản:

```sql
SELECT id, username, email, phone, role, active
FROM users;
```

Lưu ý: mật khẩu trong database được mã hóa BCrypt nên không xem được mật khẩu thật.

## 7. Các đường dẫn chính

### Trang người dùng

```text
/login              # Đăng nhập
/register           # Đăng ký
/index              # Trang chủ sản phẩm
/detail/{id}        # Chi tiết sản phẩm
/cart               # Giỏ hàng
/checkout           # Thanh toán
/order-history      # Lịch sử đơn hàng
```

### Trang admin

```text
/admin/dashboard    # Dashboard admin
/admin/products     # Quản lý sản phẩm
/admin/categories   # Quản lý danh mục
/admin/orders       # Quản lý đơn hàng
/admin/users        # Quản lý người dùng
/admin/vouchers     # Quản lý voucher
/admin/reviews      # Quản lý đánh giá
```

## 8. Một số API chính

### User

```text
POST /api/users/register
POST /api/users/login
```

Ví dụ request đăng nhập:

```json
{
  "username": "admin",
  "password": "admin123"
}
```

### Product

```text
GET    /api/products
POST   /api/products
PUT    /api/products/{id}
DELETE /api/products/{id}
```

### Category

```text
GET    /api/categories
POST   /api/categories
PUT    /api/categories/{id}
DELETE /api/categories/{id}
```

### Cart

```text
POST   /api/cart/add
GET    /api/cart/{userId}
PUT    /api/cart/items/{productId}
DELETE /api/cart/items/{productId}
```

Ví dụ request thêm giỏ hàng:

```json
{
  "userId": 1,
  "productId": 1,
  "quantity": 1
}
```

### Order

```text
POST /api/orders/checkout
PUT  /api/orders/{orderId}/status
PUT  /api/orders/{orderId}/cancel
```

Ví dụ request thanh toán:

```json
{
  "userId": 1,
  "shippingAddress": "TP. Hồ Chí Minh",
  "voucherCode": "SALE10"
}
```

## 9. Lỗi thường gặp

### Lỗi 403 khi load file JS/CSS

Kiểm tra `SecurityConfig.java` và đảm bảo đã cho phép static resource:

```java
.requestMatchers("/js/**", "/css/**", "/images/**", "/style.css").permitAll()
```

Hoặc dùng `WebSecurityCustomizer` để bỏ qua security cho file static.

### Lỗi `saveLoginData is not defined`

Nguyên nhân thường là trang `login.html` chưa load được file:

```text
/static/js/api-client.js
```

Kiểm tra thử bằng trình duyệt:

```text
http://localhost:8080/js/api-client.js
```

Nếu bị 403 hoặc 404 thì kiểm tra lại `SecurityConfig.java` hoặc vị trí file JS.

### Lỗi `Failed to fetch`

Kiểm tra backend còn chạy không bằng cách mở:

```text
http://localhost:8080/api/products
```

Nếu không mở được, backend đang bị lỗi hoặc chưa chạy.

### Lỗi ảnh sản phẩm không hiện

Kiểm tra cột `image_url` hoặc `imageUrl` trong bảng `products`. Nên dùng link ảnh hợp lệ, ví dụ:

```text
https://via.placeholder.com/300
```

## 10. Ghi chú

- Sau khi sửa HTML/CSS/JS, nên bấm `Ctrl + F5` để trình duyệt tải lại file mới.
- Sau khi sửa Java hoặc cấu hình backend, cần stop rồi run lại Spring Boot.
- Nếu thêm field mới trong entity, kiểm tra lại database và DTO tương ứng.

## 11. Tác giả

Dự án được thực hiện cho môn học lập trình web/backend với mục tiêu xây dựng website bán phụ kiện gaming sử dụng Spring Boot và Thymeleaf.
