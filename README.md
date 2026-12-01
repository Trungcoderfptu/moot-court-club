# Moot Court Club Website & CMS

Hệ thống quản trị nội dung (CMS) và nền tảng web cho **Moot Court Club**, xây dựng trên kiến trúc phân tầng Spring Boot MVC kết hợp PostgreSQL.

## Công nghệ sử dụng

- **Backend:** Java 17, Spring Boot 4.1.3 (Spring Web MVC, Spring Data JPA, Spring Security, Bean Validation)
- **View & Client:** Thymeleaf, HTML5, CSS3, Vanilla JS, Quill Editor (CDN)
- **Database:** PostgreSQL (`DATABASE/DATABASE.sql`)
- **Bảo mật & Tiện ích:** BCrypt, Jsoup (`HtmlSanitizerUtil`), CSRF Protection, SLF4J
- **Lưu trữ tệp ảnh:** Strategy Pattern hỗ trợ Local Disk (`/uploads/...`) và Cloudinary (`cloudinary-http5`)

## Các tính năng đã hoàn thiện

- **Xác thực & Tài khoản quản trị (`/admin/login`, `/admin/change-password`, `/admin/logout`):**
  - Đăng nhập bằng tên đăng nhập hoặc email, băm mật khẩu BCrypt, bảo vệ toàn bộ `/admin/**` và `/api/admin/**`, bảo vệ CSRF, cookie `HttpOnly` / `SameSite=Lax`, tự động hết phiên sau 30 phút.
  - Đổi mật khẩu quản trị yêu cầu xác thực mật khẩu cũ và kiểm tra độ mạnh (8–72 ký tự, gồm chữ hoa, chữ thường và chữ số).
- **Bảng điều khiển Tổng quan (`/admin`):**
  - Thống kê thời gian thực tổng số bài viết theo trạng thái (`PUBLISHED`, `DRAFT`, `HIDDEN`), số bình luận chờ duyệt (`PENDING`) & đã duyệt (`APPROVED`), Top 5 bài viết xuất bản nhiều lượt xem nhất và các liên kết điều hướng nhanh.
- **Quản lý Bài viết (`/admin/articles`, `/admin/articles/create`, `/admin/articles/{id}/edit`):**
  - Tìm kiếm theo từ khóa (`title`, `summary`, `slug`), lọc theo danh mục và trạng thái, phân trang tại tầng CSDL.
  - Tạo mới & chỉnh sửa với trình soạn thảo Rich Text **Quill**, tự sinh/chuẩn hóa và kiểm tra trùng slug, lọc sạch XSS bằng `Jsoup`, gắn nhiều thẻ (`Tag`), chọn hoặc tải ảnh nhanh qua Modal Thư viện ảnh, hỗ trợ `isFeatured` và `metaDescription`, giữ nguyên dữ liệu đã nhập và đánh dấu rõ trường lỗi khi validation thất bại.
  - Chuyển đổi trạng thái nhanh và xóa bài viết có hộp thoại xác nhận, chống bấm đúp khi gửi biểu mẫu.
- **Quản lý Danh mục & Thẻ (`/admin/categories`, `/admin/tags`):**
  - Thêm, sửa, xóa Danh mục và Thẻ; tự sinh/chuẩn hóa và kiểm tra trùng slug; giữ nguyên dữ liệu đang nhập khi có lỗi; chặn xóa Danh mục đang chứa bài viết.
- **Quản lý Thư viện ảnh (`/admin/media`, `/api/admin/media`):**
  - Tải ảnh lên qua giao diện CMS hoặc JSON API (kiểm tra định dạng `.jpg`, `.jpeg`, `.png`, `.webp`, dung lượng `<= 5MB`, MIME type và magic bytes; đổi tên UUID và chống Path Traversal).
  - Xem danh sách phân trang (12 ảnh/trang), sao chép nhanh đường dẫn ảnh một chạm và xóa ảnh (kèm dọn tệp vật lý) có hộp thoại xác nhận.
- **Kiểm duyệt Bình luận (`/admin/comments`):**
  - Xem danh sách bình luận phân trang (mới nhất trước), lọc theo trạng thái (`PENDING`, `APPROVED`, `HIDDEN`), hiển thị email & IP người gửi phục vụ kiểm soát spam, thoát mã HTML chống XSS, thao tác Duyệt / Ẩn / Xóa có xác nhận và giữ nguyên bộ lọc sau khi xử lý.

## Cấu trúc thư mục chính

```text
moot-court-club/
├── DATABASE/
│   └── DATABASE.sql                    # Script khởi tạo schema và dữ liệu mẫu PostgreSQL
└── src/
    ├── main/
    │   ├── java/com/mootcourtclub/web/
    │   │   ├── config/                 # SecurityConfig, WebMvcConfig, CloudinaryConfig, DataInitializer
    │   │   ├── controller/
    │   │   │   ├── view/admin/         # Controller giao diện quản trị CMS (/admin/**)
    │   │   │   └── api/admin/          # REST API phục vụ thư viện ảnh (/api/admin/**)
    │   │   ├── dto/                    # DTO request/response (Validation tầng 1)
    │   │   ├── entity/                 # JPA Entity ánh xạ với DATABASE.sql
    │   │   ├── exception/              # AppException & Global Exception Handlers
    │   │   ├── repository/             # Spring Data JPA Repositories
    │   │   ├── service/                # Tầng nghiệp vụ, lưu trữ tệp & Validation tầng 2
    │   │   └── util/                   # Constants, Validator, SlugUtil, HtmlSanitizerUtil
    │   └── resources/
    │       ├── application.properties
    │       ├── application-local.properties.example
    │       ├── messages*.properties    # Thông báo Tiếng Việt tập trung
    │       ├── templates/              # Thymeleaf views (admin/, fragments/)
    │       └── static/                 # CSS, JS tách rời và ảnh placeholder
    └── test/                           # Unit test & MockMvc integration test
```

## Thiết lập và chạy cục bộ (Local Setup)

1. **Yêu cầu môi trường:**
   - JDK 17 (`JAVA_HOME` trỏ tới thư mục JDK 17)
   - PostgreSQL 15+ (local hoặc cloud như Neon / Supabase)

2. **Khởi tạo cơ sở dữ liệu:**
   - Tạo database PostgreSQL mới (ví dụ `club_website_db`).
   - Chạy kịch bản trong [DATABASE/DATABASE.sql](DATABASE/DATABASE.sql).

3. **Cấu hình cục bộ:**
   - Sao chép file mẫu cấu hình:
     ```bash
     cp src/main/resources/application-local.properties.example src/main/resources/application-local.properties
     ```
   - Cập nhật thông tin kết nối PostgreSQL (`spring.datasource.url`, `spring.datasource.username`, `spring.datasource.password`) và thư mục lưu ảnh (`app.storage.local-dir`).

4. **Chạy ứng dụng:**
   - Trên Windows:
     ```powershell
     .\mvnw.cmd spring-boot:run
     ```
   - Trên macOS/Linux:
     ```bash
     ./mvnw spring-boot:run
     ```
   - Truy cập khu vực quản trị tại `/admin/login` (tài khoản mẫu khởi tạo từ script SQL: `admin` / `admin`; ứng dụng tự động chuyển sang mã băm BCrypt trong lần khởi động đầu tiên).

5. **Chạy kiểm thử tự động:**
   ```powershell
   .\mvnw.cmd test
   ```
