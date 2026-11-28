# Moot Court Club Website & CMS

Website giới thiệu thông tin, cơ cấu tổ chức, thành tựu và cổng chia sẻ tin tức chuyên môn của **Moot Court Club**, đi kèm hệ thống quản trị nội dung (CMS) bảo mật.

## Công nghệ sử dụng

- **Backend:** Java 17, Spring Boot 4.1.3 (Spring Web MVC, Spring Data JPA, Spring Security, Bean Validation)
- **View & Frontend:** Thymeleaf, HTML5/CSS3/Vanilla JS thuần (tách biệt hoàn toàn khỏi HTML), Quill Editor (CDN)
- **Database:** PostgreSQL
- **Bảo mật & Tiện ích:** BCrypt (cost >= 10), Jsoup (lọc XSS Rich Text), Lombok
- **Lưu trữ ảnh:** Strategy Pattern hỗ trợ Local Disk (dev) và Cloudinary (production)

## Cấu trúc thư mục chính

```text
moot-court-club/
├── .agent/                          # Quy chuẩn kiến trúc, quy trình AI Agent và WorkList
├── .github/                         # Issue templates, PR template và GitHub Actions CI
├── DATABASE/
│   └── DATABASE.sql                 # Script khởi tạo schema và dữ liệu mẫu PostgreSQL
└── src/
    ├── main/
    │   ├── java/com/mootcourtclub/web/
    │   │   ├── config/              # Cấu hình Security, WebMvc, Cloudinary, DataInitializer
    │   │   ├── controller/
    │   │   │   ├── view/            # @Controller trả về Thymeleaf View
    │   │   │   └── api/             # @RestController trả về JSON
    │   │   ├── service/             # Tầng nghiệp vụ, Validation tầng 2, mapping DTO
    │   │   ├── repository/          # Spring Data JPA Repository
    │   │   ├── entity/              # JPA Entity ánh xạ 1-1 với DATABASE.sql
    │   │   ├── dto/
    │   │   │   ├── request/         # Dữ liệu đầu vào (Validation tầng 1)
    │   │   │   └── response/        # Dữ liệu đầu ra đã lọc sạch
    │   │   ├── exception/           # AppException, GlobalExceptionHandler
    │   │   └── util/                # Constants, Validator, SlugUtil, HtmlSanitizerUtil...
    │   └── resources/
    │       ├── application.properties
    │       ├── application-local.properties.example
    │       ├── templates/           # Thymeleaf views (fragments, public, admin, error)
    │       └── static/              # css/, js/, images/
    └── test/                        # Unit test & MockMvc integration test
```

## Thiết lập môi trường phát triển (Local Setup)

1. **Yêu cầu cài đặt:**
   - JDK 17 (`JAVA_HOME` trỏ tới thư mục JDK 17)
   - PostgreSQL (local hoặc dịch vụ cloud như Neon / Supabase)
   - Git

2. **Khởi tạo cơ sở dữ liệu:**
   - Tạo database PostgreSQL mới (ví dụ `club_website_db`).
   - Chạy kịch bản trong [DATABASE/DATABASE.sql](DATABASE/DATABASE.sql).

3. **Cấu hình bí mật cục bộ (không commit lên Git):**
   - Sao chép file mẫu:
     ```bash
     cp src/main/resources/application-local.properties.example src/main/resources/application-local.properties
     ```
   - Điền thông tin kết nối PostgreSQL (`spring.datasource.url`, `username`, `password`) và đường dẫn lưu ảnh cục bộ (`app.storage.local-dir`).

4. **Biên dịch và chạy ứng dụng:** (`application.properties` tự động nạp `application-local.properties` nếu có)
   - Trên Windows:
     ```powershell
     .\mvnw.cmd spring-boot:run
     ```
   - Trên macOS/Linux:
     ```bash
     ./mvnw spring-boot:run
     ```

## Tài liệu dự án & Quy chuẩn

- Quy chuẩn kiến trúc & bảo mật: [.agent/Rule.md](.agent/Rule.md)
- Quy trình làm việc 4 bước: [.agent/Agent_workflow.md](.agent/Agent_workflow.md)
- Lộ trình phát triển chi tiết: [.agent/WorkList.md](.agent/WorkList.md)
- Hướng dẫn cộng tác Git: [CONTRIBUTING.md](CONTRIBUTING.md)
