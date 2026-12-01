# TÀI LIỆU QUY CHUẨN KIẾN TRÚC DỰ ÁN MOOT COURT CLUB (SPRING BOOT MVC)

Tài liệu này quy định chuẩn mực lập trình, cấu trúc phân tầng và nguyên tắc bảo mật của dự án. Yêu cầu toàn bộ thành viên và AI Agent tuân thủ nghiêm ngặt để đảm bảo mã nguồn nhất quán, dễ bảo trì và dễ mở rộng.

## 1. QUY CHUẨN KIẾN TRÚC SPRING BOOT MVC VÀ VAI TRÒ CÁC TẦNG (PACKAGES)

Mọi package con bắt buộc phải nằm cùng cấp hoặc bên dưới package gốc chứa file khởi chạy chính (`*Application.java`) để Spring Boot tự động quét (Component Scan).

### VIEW (Giao diện - `src/main/resources/templates/` và `static/`)
- Chứa các file HTML (Thymeleaf) hoặc giao diện tĩnh HTML/CSS/JS.
- Chỉ xử lý hiển thị, nghiêm cấm chèn logic nghiệp vụ phức tạp vào giao diện.
- Tách biệt hoàn toàn tài nguyên tĩnh:
  - `static/css/`: Chứa toàn bộ file CSS. Các thẻ HTML phải dùng ID hoặc Class để đối chiếu. Tuyệt đối không viết CSS inline trong HTML hoặc JavaScript.
  - `static/js/`: Chứa toàn bộ file JavaScript. Tuyệt đối không viết mã JavaScript inline trong HTML.
- Các thành phần giao diện dùng chung hoặc phức tạp (Header, Footer, Sidebar, Modal, Pagination) phải được tách nhỏ vào `templates/fragments/` và nhúng lại (không khai báo lặp `<!DOCTYPE html>`, `<html>`, `<head>`, `<body>` hay nhúng lặp file `main.js` ở trang con).

### CONTROLLER (Tầng điều phối - `controller/`)
- Gồm `@Controller` (trả về trang View HTML cho MVC/SEO) và `@RestController` (trả về dữ liệu JSON cho AJAX/Frontend).
- Chỉ thực hiện: tiếp nhận Request, kích hoạt kiểm tra định dạng cơ bản (`@Valid`), xác thực quyền/phiên, ủy quyền xử lý cho `Service`, và điều hướng (`return "view"`, `redirect:/...`, hoặc `ResponseEntity`).
- Tuyệt đối không chứa logic nghiệp vụ tính toán.
- Không tự viết khối `try-catch` tràn lan ở từng hàm; mọi ngoại lệ chuẩn hóa đẩy về `GlobalExceptionHandler` xử lý tập trung.

### SERVICE (Tầng nghiệp vụ - `service/`)
- Đánh dấu `@Service`, chứa 100% logic nghiệp vụ (tính toán, tạo slug, lọc XSS nội dung HTML, giới hạn tần suất gửi bình luận, kiểm tra chuyển đổi trạng thái, validation tầng 2).
- Là tầng trung gian thực hiện chuyển đổi dữ liệu giữa `Entity` và `DTO` (tuyệt đối không để lọt `Entity` lên `Controller`).
- Mọi thao tác ghi nhiều bảng bắt buộc bọc `@Transactional` để đảm bảo toàn vẹn dữ liệu.
- Mọi lỗi nghiệp vụ phải ném ra `AppException` kèm mã lỗi chuẩn trong `Constants`.

### REPOSITORY (Tầng truy xuất dữ liệu - `repository/`)
- Thay thế hoàn toàn tầng `DAO` và `DAL/DBContext` truyền thống.
- Là các Interface kế thừa `JpaRepository` (Spring Data JPA), đảm nhiệm các thao tác CRUD, truy vấn tùy biến (`@Query`) và phân trang ở tầng CSDL (`Pageable`).
- Được phép thao tác trực tiếp với `Entity`.

### ENTITY (Tầng thực thể - `entity/`)
- Thay thế tầng `Model`, đánh dấu `@Entity`, ánh xạ 1-1 với các bảng vật lý trong CSDL.
- Chỉ chứa các thuộc tính `private`, annotation ánh xạ JPA, Constructor, Getter và Setter (có thể dùng Lombok gọn gàng, tránh sinh vòng lặp `toString`/`equals` trên các trường quan hệ).
- Tuyệt đối không chứa logic nghiệp vụ.

### DTO (Tầng truyền tải dữ liệu - `dto/`)
- Thay thế cách dùng `Map<String, Object>` nhằm đảm bảo an toàn kiểu dữ liệu và hợp đồng rõ ràng giữa Backend và Frontend.
- Chia làm 2 nhóm:
  - `dto/request/`: Đóng gói dữ liệu đầu vào từ Client/Form, gắn kèm annotation kiểm tra định dạng tầng 1 (`@NotBlank`, `@Size`, `@Email`...).
  - `dto/response/`: Đóng gói dữ liệu đầu ra đã lọc sạch cho View/API (tuyệt đối không chứa dữ liệu nhạy cảm như `password_hash`, `client_ip`, hay email riêng tư của khách).

### CONFIG (Tầng cấu hình hệ thống - `config/`)
- Thay thế `Filter` viết tay và `web.xml`.
- Chứa các class `@Configuration`:
  - `SecurityConfig`: Cấu hình Spring Security (phân quyền `/admin/**` và public, mã hóa mật khẩu BCrypt cost >= 10, chống CSRF, bảo vệ cookie phiên `HttpOnly`/`SameSite`, hết hạn phiên sau 30 phút).
  - `WebMvcConfig`: Cấu hình ánh xạ đường dẫn tĩnh (phục vụ ảnh từ thư mục ngoài qua `/uploads/**`), cấu hình `MessageSource` UTF-8.
  - `CorsConfig`: Cấu hình CORS (khi Frontend chạy tách riêng cổng với Backend).

### EXCEPTION (Tầng xử lý ngoại lệ tập trung - `exception/`)
- `AppException`: Ngoại lệ nghiệp vụ dùng chung (chứa `errorCode` tham chiếu từ `Constants` và tham số động nếu có).
- `GlobalExceptionHandler` (`@ControllerAdvice` / `@RestControllerAdvice`): Tự động bắt `AppException`, lỗi validation và lỗi hệ thống; tra cứu nội dung từ `messages.properties` thông qua `MessageSource` và trả về thông báo/trang lỗi thân thiện (404, 500), không lộ chi tiết kỹ thuật ra trình duyệt.

### UTIL (Tầng tiện ích - `util/`)
- Chứa các công cụ dùng chung: `Constants`, `Validator` (kiểm tra tầng 1), `FileStorageUtil`, `SlugUtil`, `HtmlSanitizerUtil`, `RateLimiterUtil`.
- Các phương thức tiện ích không trạng thái được phép khai báo `public static`.
- Không tự ý nuốt lỗi bằng `try-catch` rỗng; phát hiện lỗi phải ném `AppException` kèm mã lỗi chuẩn.

## 2. NGUYÊN TẮC LẬP TRÌNH CỐT LÕI

- **Cô lập tầng Controller:** Cấm import `Repository` và `Entity` trong `Controller`. Cấm khai báo hoặc gọi `PrintWriter` để ghi trực tiếp ra response. Mọi dữ liệu vào/ra đều phải đi qua `DTO`.
- **Phạm vi truy cập Entity:** Chỉ tầng `Service` và `Repository` được phép import `Entity`.
- **Biến Static:** Nghiêm cấm khai báo biến trạng thái `static` (mutable static) ngoài package `util`.
- **Quản lý chuỗi văn bản và Mã lỗi tập trung:**
  - Không hardcode chuỗi thông báo, nhãn giao diện hoặc mã lỗi trực tiếp trong code Java và file `.js`.
  - Mọi thông báo từ Backend bắt buộc khai báo thành hằng số mã chuẩn trong 3 lớp phân vùng (`CommonConstants.java`, `AdminConstants.java`, `PortalConstants.java`) theo phân nhóm:
    - `SXXX`: Mã thông báo thành công.
    - `EXXX`: Mã lỗi định dạng dữ liệu và lỗi nghiệp vụ.
    - `DEXXX`: Mã lỗi hệ thống và truy xuất CSDL.
  - Nội dung chi tiết của từng mã được khai báo trong `src/main/resources/messages.properties`, `messages_admin.properties`, `messages_portal.properties` (lưu chuẩn mã hóa `UTF-8`, cấu hình `spring.messages.encoding=UTF-8`).
  - Đối với file JavaScript tĩnh: Tuyệt đối không hardcode chuỗi Tiếng Việt trong `.js`. Mọi thông báo cần hiển thị phía Client phải lấy từ API JSON hoặc truyền từ View HTML xuống thông qua thuộc tính `data-*`.
- **Nguyên tắc đơn trách nhiệm (SRP):** Bóc tách hàm nhỏ nhất có thể; mỗi phương thức chỉ đảm nhiệm duy nhất một nhiệm vụ rõ ràng.
- **Cơ chế Flash Message (Chuẩn PRG - Post/Redirect/Get):**
  - Với mọi luồng xử lý biểu mẫu (Create/Update/Delete) trả về trang HTML, bắt buộc dùng `RedirectAttributes.addFlashAttribute(...)` kết hợp `return "redirect:/..."`.
  - Không lưu thông báo thủ công vào `HttpSession` để tránh tồn đọng rác session hoặc lặp thông báo khi người dùng tải lại trang (F5).
- **Quản lý tải tệp và lưu trữ ảnh độc lập:**
  - Lưu tệp tải lên tại thư mục độc lập nằm ngoài mã nguồn và thư mục build (cấu hình đường dẫn qua `application.properties` hoặc biến môi trường) để không mất dữ liệu khi build/deploy lại.
  - Bắt buộc kiểm tra đồng thời 3 yếu tố: phần mở rộng (`.jpg`, `.jpeg`, `.png`, `.webp`), MIME type và giới hạn dung lượng (tối đa 5MB/ảnh).
  - Đổi tên tệp bằng `UUID`, tuyệt đối không truyền trực tiếp tên tệp gốc từ người dùng vào `Paths.get()`, và kiểm tra `canonicalPath` để chống tấn công Directory Traversal (`../`).
- **Chống XSS và Bảo mật dữ liệu:**
  - Mọi dữ liệu người dùng nhập (bình luận, từ khóa tìm kiếm) phải được thoát mã HTML (Output Encoding) khi hiển thị.
  - Nội dung bài viết HTML từ trình soạn thảo Rich Text phải được lọc sạch thẻ/thuộc tính nguy hiểm (`<script>`, `onerror`, `onclick`...) tại tầng `Service` trước khi lưu CSDL.
- **Quản lý phiên bản (Git):**
  - Chỉ commit các file hợp lệ trong `src/`, `DATABASE/`, `.agent/`, `.github/`, `ui-prototype/`, `.md/`, `pom.xml`, `README.md`, `CONTRIBUTING.md`, `before startup.txt`, `preparePhaseB_REPORT.md`, `.gitignore`, `.gitattributes`, `.mvn/`, `mvnw*`.
  - Tuyệt đối không commit thư mục `target/`, thư mục lưu ảnh upload (`uploads/`, `moot-court-uploads/`), hoặc các file cấu hình chứa mật khẩu/khóa bí mật (`application-local.properties`, `.env`, `.env.*`).

## 3. QUY CHUẨN VALIDATION (2 TẦNG)

- **Tầng 1 (Request DTO / `util/Validator`):** Kiểm tra dữ liệu thô đầu vào (rỗng, khoảng trắng, độ dài tối thiểu/tối đa, định dạng email, định dạng và dung lượng tệp tải lên).
- **Tầng 2 (`Service`):** Kiểm tra tính hợp lệ theo quy tắc nghiệp vụ và dữ liệu thực tế trong CSDL (kiểm tra trùng `slug`/tài khoản, cấm xóa danh mục đang chứa bài viết, kiểm tra vòng đời trạng thái bài viết/bình luận, kiểm tra giới hạn tần suất bình luận). Tầng 2 được phép gọi lại hàm của Tầng 1.

## 4. QUY CHUẨN CƠ SỞ DỮ LIỆU (SPRING DATA JPA)

- **Triển khai và Bảo mật kết nối:**
  - Cấu trúc bảng chuẩn hóa trong `DATABASE/DATABASE.sql` (PostgreSQL).
  - Tách toàn bộ thông số nhạy cảm (URL CSDL, tài khoản, mật khẩu, đường dẫn thư mục ảnh) ra biến môi trường hoặc file `application-local.properties` (không hardcode thông tin đăng nhập CSDL vào mã nguồn).
- **Quy tắc thay đổi Schema:**
  - Cấm tự ý sửa/xóa bảng hoặc cột trong CSDL khi chưa thống nhất; ưu tiên thay đổi bổ sung (Additive changes).
  - Không thay đổi cấu trúc bảng CSDL cho các trạng thái tạm thời ở runtime (như bộ đếm giới hạn tần suất trong bộ nhớ); xử lý các logic này tại tầng `Service`/`util`.
  - Đảm bảo toàn vẹn tham chiếu bằng khóa ngoại và ràng buộc ở tầng CSDL.
- **Hiệu năng và Truy vấn an toàn:**
  - 100% truy vấn có tham số từ người dùng phải dùng truy vấn tham số hóa (Derived Query / JPQL có bind parameter), tuyệt đối không nối chuỗi SQL.
  - Danh sách hiển thị nhiều bản ghi (bài viết, bình luận) bắt buộc áp dụng phân trang tại tầng CSDL bằng `Pageable`, không tải toàn bộ bảng vào RAM rồi mới cắt.
- **Xử lý lỗi và Ghi log:**
  - Mọi ngoại lệ truy xuất CSDL phải được bắt và chuyển thành `AppException` kèm mã lỗi `DEXXX`.
  - Nghiêm cấm sử dụng `System.out.println` trong toàn bộ dự án (đặc biệt là `Repository` và `Service`); sử dụng SLF4J `Logger` khi cần ghi nhật ký hệ thống.

## 5. CẤU TRÚC THƯ MỤC VÀ CHIA PACKAGE CHUẨN SPRING BOOT

(Package gốc tương ứng với `groupId` khai báo trong `pom.xml`: `com.mootcourtclub.web`).

```text
moot-court-club/
├── .agent/                               // Quy trình và tài liệu điều khiển AI Agent
│   ├── Agent_workflow.md                 // Quy trình làm việc 4 bước
│   ├── Rule.md                           // Tài liệu quy chuẩn kiến trúc này
│   ├── WorkList.md                       // Danh sách đầu việc chia theo SRS
│   └── Learning.md                       // Nhật ký tiến độ và bài học kinh nghiệm
├── DATABASE/                             // Kịch bản khởi tạo và dữ liệu mẫu CSDL
│   └── DATABASE.sql
├── src/
│   ├── main/
│   │   ├── java/com/mootcourtclub/web/
│   │   │   ├── MootCourtClubApplication.java // Class khởi chạy chính (bắt buộc ở gốc package)
│   │   │   ├── config/                   // SecurityConfig, WebMvcConfig, CorsConfig
│   │   │   ├── controller/               // Tầng điều phối (cấm import Entity, Repository)
│   │   │   │   ├── view/                 // @Controller trả về trang HTML (Thymeleaf/SEO)
│   │   │   │   └── api/                  // @RestController trả về JSON (Public & Admin API)
│   │   │   ├── service/                  // Tầng xử lý nghiệp vụ, Validation tầng 2, mapping DTO
│   │   │   ├── repository/               // Interface kế thừa JpaRepository
│   │   │   ├── entity/                   // Lớp thực thể ánh xạ 1-1 với bảng CSDL
│   │   │   ├── dto/                      // Đối tượng trao đổi dữ liệu với Controller/Client
│   │   │   │   ├── request/              // Dữ liệu đầu vào (kèm Validation tầng 1)
│   │   │   │   └── response/             // Dữ liệu đầu ra đã lọc sạch
│   │   │   ├── exception/                // AppException, GlobalExceptionHandler
│   │   │   └── util/                     // Constants, Validator, FileStorageUtil, SlugUtil...
│   │   └── resources/
│   │       ├── application.properties    // Cấu hình chung (port, upload 5MB, session 30m, UTF-8)
│   │       ├── messages.properties       // Từ điển mã thông báo SXXX, EXXX, DEXXX (UTF-8)
│   │       ├── templates/                // Giao diện HTML (Thymeleaf)
│   │       │   ├── fragments/            // Thành phần dùng chung (header, footer, modal...)
│   │       │   ├── public/               // Trang người đọc (home, articles, detail, about...)
│   │       │   └── admin/                // Trang quản trị CMS (dashboard, articles, comments...)
│   │       └── static/                   // Tài nguyên tĩnh (hoặc giao diện HTML/CSS/JS tách rời)
│   │           ├── css/                  // Toàn bộ stylesheet (cấm CSS inline)
│   │           ├── js/                   // Toàn bộ script client (cấm JS inline, cấm hardcode text)
│   │           └── images/               // Tài nguyên ảnh tĩnh giao diện (logo, icon mặc định)
│   └── test/                             // Mã nguồn kiểm thử (Unit Test / Integration Test)
├── pom.xml                               // Quản lý thư viện Maven (thay cho thư mục lib/)
├── .gitignore                            // Loại trừ target/, uploads/, application-local.properties
└── README.md                             // Hướng dẫn chạy dự án và nhật ký phiên bản