# NHẬT KÝ TIẾN ĐỘ VÀ BÀI HỌC KINH NGHIỆM - MOOT COURT CLUB

Tài liệu này lưu trữ lịch sử thay đổi, tiến độ triển khai các tính năng và các bài học kinh nghiệm trong quá trình phát triển dự án **Moot Court Club**.

## Nhật ký cập nhật

### 2026-11-26 — Chuẩn hóa tên dự án sang Moot Court Club
- **Thay đổi thực hiện:**
  - Cập nhật `pom.xml`: `groupId` thành `com.mootcourtclub`, `artifactId` thành `moot-court-club`, `name` thành `Moot Court Club`.
  - Cập nhật `src/main/resources/application.properties`: `spring.application.name=moot-court-club`.
  - Di chuyển và đổi tên package/class chính từ `com.finance.finance_web.FinanceWebApplication` sang `com.mootcourtclub.web.MootCourtClubApplication` (và lớp test `MootCourtClubApplicationTests`).
  - Dọn dẹp tàn dư cấu hình cũ (`finance-web`, `BOMS`/`Bingxue`, `com/clb/web`) trong `.agent/Agent_workflow.md`, `.agent/Rule.md`, `.agent/Learning.md` và thư mục `target/`.

### 2026-11-28 — Task 1.1: Chuẩn hóa `.agent/`, Cây thư mục & Bộ file GitHub
- **Quyết định kỹ thuật đã chốt cho toàn dự án:**
  - CSDL chính thức: **PostgreSQL** (`ddl-auto=validate`), tách bí mật vào `application-local.properties` (ignore Git).
  - Nền tảng: **Spring Boot 4.1.3**, **JDK 17**; ảnh lưu theo Strategy (`local` mặc định tại `${user.home}/moot-court-uploads`, sẵn sàng `cloudinary` qua env).
  - Rich Text Editor: **Quill (CDN)** + Modal chọn/upload ảnh qua `AdminMediaApiController`; ảnh mẫu GĐ 1–6 dùng placeholder tĩnh trong `static/images/`; GĐ 7 dùng bảng màu Luật (Xanh Navy, Đỏ đô, Vàng đồng, Trắng).
  - Quy trình: Cho phép đặt tối đa 3–5 câu hỏi ngắn gọn ở Bước 2 khi cần làm rõ; viết Unit/MockMvc test cho các điểm nghiệp vụ & bảo mật trọng yếu.
- **Thay đổi thực hiện:**
  - Đồng bộ tham chiếu trong `.agent/Agent_workflow.md`, `.agent/Rule.md`, `.agent/WorkList.md` và bổ sung quy tắc ignore vào `.gitignore`.
  - Tạo bộ file cộng tác GitHub: `README.md`, `CONTRIBUTING.md`, `src/main/resources/application-local.properties.example`, `.github/PULL_REQUEST_TEMPLATE.md`, `.github/ISSUE_TEMPLATE/`, `.github/workflows/ci.yml`.
  - Tạo 17 thư mục rỗng kèm `.gitkeep` dưới `src/main/java/com/mootcourtclub/web/` và `src/main/resources/`.
  - Khởi tạo Git local (`git init -b main`) và kiểm tra biên dịch sạch (`.\mvnw.cmd -B test-compile` với `JAVA_HOME=C:\Program Files\Java\jdk-17`).

### 2026-11-28 — Task 1.2: Cấu hình `pom.xml`, PostgreSQL & Bảo mật cấu hình
- **Thay đổi thực hiện:**
  - Cập nhật `pom.xml` về Spring Boot `4.1.3` (JDK 17), bổ sung `spring-boot-starter-thymeleaf`, `spring-boot-starter-security`, `spring-boot-starter-validation`, `org.jsoup:jsoup` (`1.18.3`), `spring-boot-starter-security-test`.
  - Chuyển đổi toàn bộ `DATABASE/DATABASE.sql` sang PostgreSQL (tương thích chạy trực tiếp trên Neon SQL Editor, 11 bảng + 3 index + dữ liệu mẫu Moot Court Club dùng `/images/placeholders/*.svg`).
  - Cấu hình `application.properties` (`spring.config.import=optional:classpath:application-local.properties`, `ddl-auto=validate`, UTF-8, `Asia/Ho_Chi_Minh`, upload 5MB, session 30m `HttpOnly`/`SameSite=lax`, tắt whitelabel/stacktrace lỗi).
  - Tạo `src/test/resources/application-test.properties`, gắn `@ActiveProfiles("test")` cho `MootCourtClubApplicationTests` và cấu hình `.github/workflows/ci.yml` dùng `postgres:16` service container chạy `./mvnw -B test`.
- **Kiểm tra:** Biên dịch `clean test-compile` thành công; người dùng xác nhận nạp schema Neon và khởi chạy kết nối DB thành công.

### 2026-11-28 — Task 1.3: Xây dựng 11 lớp Entity ánh xạ 1-1 với `DATABASE/DATABASE.sql`
- **Thay đổi thực hiện:**
  - Tạo 2 enum `ArticleStatus` (`DRAFT`, `PUBLISHED`, `HIDDEN`) và `CommentStatus` (`PENDING`, `APPROVED`, `HIDDEN`) dùng `@Enumerated(EnumType.STRING)` + `@JdbcTypeCode(SqlTypes.VARCHAR)` trong `com.mootcourtclub.web.entity`.
  - Tạo 11 Entity + khóa kép `ArticleTagId` (`@EmbeddedId` + `@MapsId` cho `ArticleTag`): `AdminUser`, `MediaFile`, `Category`, `Tag`, `Article`, `ArticleTag`, `Comment`, `Banner`, `ExecutiveMember`, `Achievement`, `ClubSetting` (khóa chính `setting_key`).
  - Áp dụng `@ManyToOne(fetch = FetchType.LAZY)` 1 chiều, `@Column(columnDefinition = "TEXT")` cho cột `TEXT` của PostgreSQL, và `@ToString`/`@EqualsAndHashCode(onlyExplicitlyIncluded = true)` để chống vòng lặp.
- **Kiểm tra:** Biên dịch sạch 15 file Java (`.\mvnw.cmd -B clean test-compile`) và người dùng chạy `.\mvnw.cmd spring-boot:run` đối chiếu `ddl-auto=validate` với Neon PostgreSQL thành công 100%.

### 2026-11-28 — Task 1.4: Xây dựng 11 Interface Repository (Spring Data JPA)
- **Thay đổi thực hiện:**
  - Tạo đầy đủ 11 Repository trong `com.mootcourtclub.web.repository`: `AdminUserRepository`, `MediaFileRepository`, `CategoryRepository`, `TagRepository`, `ArticleRepository` (`JpaRepository` + `JpaSpecificationExecutor<Article>` tránh lỗi `lower(bytea)` của PostgreSQL), `ArticleTagRepository`, `CommentRepository`, `BannerRepository`, `ExecutiveMemberRepository`, `AchievementRepository`, `ClubSettingRepository`.
  - Áp dụng `@EntityGraph` và `JOIN FETCH` kèm `countQuery` tách biệt cho các truy vấn phân trang `Pageable` để tránh N+1 và `LazyInitializationException` khi `open-in-view=false`.
- **Kiểm tra:** Biên dịch sạch 26 file Java (`.\mvnw.cmd -B clean test-compile`) và người dùng xác nhận chạy ứng dụng kết nối Neon pass.

### 2026-11-28 — Task 1.5: Hạ tầng Mã lỗi, Ngoại lệ tập trung & Lớp Tiện ích lõi
- **Thay đổi thực hiện:**
  - Tách hằng số thành 3 lớp (`CommonConstants`, `AdminConstants`, `PortalConstants`) và 3 file thông báo UTF-8 (`messages.properties`, `messages_admin.properties`, `messages_portal.properties`) cấu hình qua `MessageConfig` để 3 thành viên dev có thể làm song song nhánh Admin/Portal mà không xung đột.
  - Tạo sẵn 7 package con cho nhóm (`controller/view/admin`, `controller/view/portal`, `controller/api/admin`, `service/admin`, `service/portal`, `dto/admin`, `dto/portal`).
  - Tạo `AppException`, `ApiErrorResponse`, `GlobalViewExceptionHandler` (`@ControllerAdvice` cho `controller.view`) và `GlobalApiExceptionHandler` (`@RestControllerAdvice` cho `controller.api`).
  - Tạo `Validator` (kiểm tra ảnh 4 lớp gồm Magic Bytes JPEG/PNG/WEBP), `SlugUtil` (chuyển Tiếng Việt kể cả `đ`/`Đ`) và `HtmlSanitizerUtil` (Jsoup lọc XSS, `preserveRelativeLinks(true)`, chỉ giữ `ql-align-*`/`ql-indent-*` và ép `rel="noopener noreferrer"`).
- **Kiểm tra:** `.\mvnw.cmd -B clean test "-Dtest=SlugUtilTest,HtmlSanitizerUtilTest,ValidatorTest"` pass **8/8** test (`BUILD SUCCESS`).

### 2026-11-28 — Task 1.6: Dựng khung HTML thô sơ dùng chung & Ảnh Placeholder (Hoàn tất GĐ 1)
- **Thay đổi thực hiện:**
  - Tạo các fragment Thymeleaf thô sơ tại `src/main/resources/templates/fragments/`: `header.html`, `footer.html`, `public_layout.html` (xử lý an toàn `null`/rỗng cho thẻ SEO `metaDescription`/`ogImage`) và `admin_layout.html` (kèm form `POST /admin/logout` hỗ trợ CSRF).
  - Tạo khung `static/css/global.css` (chỉ có `.sr-only`, `.honeypot-field`), `static/js/main.js` (cờ `window.__appInitialized`, không hardcode tiếng Việt) và đủ 9 file ảnh SVG placeholder trong `static/images/placeholders/` khớp 1-1 với `DATABASE/DATABASE.sql`.
  - Tạo `FragmentTemplateTest` kiểm tra parse/render thuần bằng `SpringTemplateEngine` + `WebContext`.
- **Kiểm tra:** `.\mvnw.cmd -B test "-Dtest=FragmentTemplateTest,SlugUtilTest,HtmlSanitizerUtilTest,ValidatorTest"` pass **12/12** test (`BUILD SUCCESS`).

### 2026-11-28 — Task 2.1: Cấu hình Spring Security & Khởi tạo Root Admin
- **Thay đổi thực hiện:**
  - Tạo `SecurityConfig`: `BCryptPasswordEncoder(10)`, mở công khai toàn bộ route Public & tài nguyên tĩnh, khóa chặt `/admin/**` và `/api/admin/**` (`ROLE_ADMIN`), tách riêng `AuthenticationEntryPoint` (`401` JSON cho `/api/**`, `LoginUrlAuthenticationEntryPoint("/admin/login")` cho View) và `AccessDeniedHandler` (`403` JSON cho `/api/**`), bật CSRF mặc định, `migrateSession()`, security headers.
  - Bổ sung mã `E012` trong `CommonConstants` và `messages.properties`.
  - Tạo `CustomUserDetailsService` hỗ trợ đăng nhập bằng `username` hoặc `email` và kiểm tra `isActive`.
  - Tạo `DataInitializer` chỉ chuẩn hóa BCrypt cho các tài khoản hiện có trong `admin_users` chưa ở dạng `$2a$`/`$2b$`/`$2y$` (không tự tạo tài khoản mới khi bảng rỗng).
  - Tạo `SecurityConfigTest`, `DataInitializerTest`, `CustomUserDetailsServiceTest`.
- **Bài học kỹ thuật:** Trong Spring Security 7, khi cấu hình `defaultAuthenticationEntryPointFor(...)` cho `/api/**`, bắt buộc đăng ký thêm fallback `defaultAuthenticationEntryPointFor(new LoginUrlAuthenticationEntryPoint("/admin/login"), AnyRequestMatcher.INSTANCE)` nếu không cả route View `/admin/**` cũng bị trả về `401` JSON thay vì redirect `302`.
- **Kiểm tra:** `.\mvnw.cmd -B test "-Dtest=SecurityConfigTest,DataInitializerTest,CustomUserDetailsServiceTest,FragmentTemplateTest,HtmlSanitizerUtilTest,SlugUtilTest,ValidatorTest"` pass **20/20** test (`BUILD SUCCESS`) và người dùng xác nhận chạy thực tế pass.

### 2026-11-29 — [ADMIN] Task 2.2: Đăng nhập, Đăng xuất & Đổi mật khẩu Admin
- **Thay đổi thực hiện:**
  - Tạo `dto/admin/ChangePasswordRequest` (validate 8–72 ký tự, có chữ hoa, chữ thường, chữ số), `service/admin/AdminAuthService` (kiểm tra mật khẩu cũ `E103`, khớp xác nhận `E104`, không trùng mật khẩu cũ `E105`, độ mạnh `E119`, băm BCrypt), `controller/view/admin/AdminAuthController` (`/admin/login` tự redirect `/admin` nếu đã đăng nhập, `/admin/change-password` chuẩn PRG Flash `S101`).
  - Bổ sung `S100`, `E119` trong `AdminConstants` và `messages_admin.properties`.
  - Tạo HTML thô sơ `templates/admin/login.html` và `templates/admin/change_password.html` (kế thừa `admin_layout.html`).
  - Tạo `AdminAuthServiceTest` (6/6) và `AdminAuthControllerTest` (7/7).
- **Kiểm tra:** Toàn bộ **33/33** test pass (`BUILD SUCCESS`) và người dùng xác nhận chạy thực tế pass.

### 2026-11-29 — [ADMIN] Task 2.3: Kiến trúc Lưu trữ Ảnh linh hoạt (Local & Cloudinary)
- **Thay đổi thực hiện:**
  - Thêm `com.cloudinary:cloudinary-http5` (`2.0.0`) vào `pom.xml` và các biến cấu hình `app.cloudinary.*` vào `application.properties`.
  - Tạo Interface dùng chung `service/FileStorageService` cùng 2 chiến lược tại `service/impl/`: `LocalFileStorageService` (`@ConditionalOnProperty` `local` mặc định, tên UUID, xác minh `canonicalPath` chống traversal, `delete` bỏ qua êm khi gặp `/images/placeholders/...`, URL ngoài hoặc file không tồn tại) và `CloudinaryStorageService` (`cloudinary`), kèm `StoragePathHelper` khóa `subFolder` theo `^[a-z0-9_-]+$`.
  - Tạo `config/WebMvcConfig` (ánh xạ `/uploads/**` kèm `Cache-Control` 30 ngày) và `config/CloudinaryConfig`.
  - Tạo `LocalFileStorageServiceTest` (4/4) và `CloudinaryStorageServiceTest` (2/2).
- **Kiểm tra:** Toàn bộ **39/39** test pass (`BUILD SUCCESS`).

### 2026-11-29 — [ADMIN] Task 2.4: Quản lý Thư viện ảnh CMS (Hoàn tất GĐ 2)
- **Thay đổi thực hiện:**
  - Bổ sung `MEDIA_PAGE_SIZE = 12` và `MAX_ADMIN_PAGE_SIZE = 50` vào `AdminConstants`.
  - Tạo `dto/admin/MediaFileResponse`, `AdminPageResponse`, `AdminActionResponse`.
  - Tạo `service/admin/MediaService` (chỉ tiêm Interface `FileStorageService`, kiểm tra ảnh 4 lớp, tự động dọn file đã upload nếu lưu DB thất bại, xóa bản ghi DB trước khi xóa file vật lý).
  - Tạo `controller/view/admin/AdminMediaController` (`/admin/media` chuẩn PRG), `controller/api/admin/AdminMediaApiController` (`/api/admin/media` trả JSON) và HTML thô sơ `templates/admin/media_list.html` (hỗ trợ cả `/uploads/...` lẫn `https://...`).
  - Tạo `MediaServiceTest` (5/5), `AdminMediaApiControllerTest` (5/5), `AdminMediaControllerTest` (2/2).
- **Kiểm tra:** Toàn bộ **51/51** test pass (`BUILD SUCCESS`) và người dùng xác nhận chạy thực tế pass (mốc sẵn sàng merge `main` cho Đợt 2 của Dev Public).

### 2026-11-29 — [ADMIN] Task 4.1: Quản lý Danh mục & Thẻ
- **Thay đổi thực hiện:**
  - Bổ sung `SlugUtil.resolveSlug(...)` (tự sinh từ nguồn dự phòng nếu slug trống, chuẩn hóa và ném `E001` nếu kết quả rỗng).
  - Tạo `dto/admin/CategorySaveRequest`, `CategoryAdminResponse`, `TagSaveRequest`, `TagAdminResponse`.
  - Tạo `service/admin/CategoryService` (CRUD, trùng slug `E107`, quy tắc `BR-02` chặn xóa danh mục có bài viết `E108`), `service/admin/TagService` (CRUD, trùng slug `E110`, gỡ `article_tags` trước khi xóa thẻ).
  - Tạo `controller/view/admin/AdminCategoryController`, `AdminTagController` (PRG Flash `S104`–`S107`) và HTML thô sơ `templates/admin/category_list.html`, `tag_list.html` (kế thừa `admin_layout.html`, hỗ trợ `?editId=...`).
  - Tạo `CategoryServiceTest` (3/3), `TagServiceTest` (2/2), `AdminCategoryControllerTest` (2/2), `AdminTagControllerTest` (1/1).
- **Kiểm tra:** Toàn bộ **60/60** test pass (`BUILD SUCCESS`) và người dùng xác nhận chạy thực tế pass.

### 2026-11-29 — [UI] Pha A: Design System trong `ui-prototype/`
- **Thay đổi thực hiện:**
  - Tạo `css/variables.css` (Navy, đỏ đô, vàng đồng, trắng; Be Vietnam Pro; chữ ≥ 16px; breakpoint `48em`/`64em`/`75em`) và `css/base.css` (giữ tên `.sr-only`, `.honeypot-field` của `global.css`).
  - Tạo `css/components/`: `buttons`, `badges`, `forms`, `cards` (ảnh 16:9, danh sách chữ), `pagination`, `header`, `footer`, `feedback` (flash, toast), `modal`.
  - Tạo `js/main.js` (giữ cờ `window.__appInitialized`; `initNavToggle`, `initModal`, `initToast`; chữ hiển thị đọc từ `data-*`), `images/` (placeholder, ký hiệu CLB tạm), `styleguide.html` và `css/styleguide.css` (hai file styleguide không chuyển sang `src/`).
  - Chỉnh sau khi xem: hover menu desktop dùng vạch đáy 2px nhạt; thu khoảng trống giữa mục lục và section đầu của styleguide.
- **Quyết định đã chốt:** hướng "Hồ sơ phiên tòa" (nền trắng, chữ navy, hành động đỏ đô, đường kẻ đôi ở header/footer/tiêu đề trang); logo tạm dạng chữ; đợt này chỉ làm phần public và component chung, bảng dữ liệu và sidebar admin làm sau; header không dính khi cuộn.
- **Quyết định của Lead (2026-11-29) cho Git và Pha B:**
  - Được commit `ui-prototype/` (dù danh sách trong `Rule.md` chưa có thư mục này).
  - Bỏ qua `CONTRIBUTING.md`, chỉ theo `TeamPlan.md`; nhánh tách từ `main`.
  - Pha B được thêm phần tử giao diện vào template: nút hamburger, icon, logo, toast, thuộc tính `data-*`, `aria-*`.
  - Quy định "chỉ thêm thẻ bọc và `class`" (`TeamPlan.md` 3.3) là cảnh báo không phá backend: không sửa `th:*` có sẵn, `name`, `th:action`, CSRF, Quill.
  - Phần dùng dữ liệu backend (như vòng lặp số trang) phải báo Dev Public thống nhất trước; chưa làm thì phân trang vẫn hiển thị dạng "n / tổng".
- **Chuẩn bị Pha B (đã được duyệt theo quyết định trên):**
  - `header.html`: thêm nút menu, biểu tượng nút, ảnh logo, `aria-current` cho trang hiện tại. File này Dev Public cũng sửa nên báo trước để tránh xung đột.
  - Layout: thêm phần tử `.toast`; nút sao chép link thêm `data-toast-message`.
- **Bài học kỹ thuật (lỗi tự phát hiện và cách khắc phục):**
  - `:empty` hỏng khi Thymeleaf để lại khoảng trắng trong khung ảnh → dùng `:not(:has(img))`.
  - Ô nhập trong flex cần `min-width: 0`, dòng báo lỗi cần `overflow-wrap: anywhere`, nếu không sẽ tràn ngang khi phóng chữ 200%.
  - `.site-header__panel > * { flex: none }` làm ô tìm kiếm không co được ở mốc 1200px → ghi đè riêng cho `.site-header__search`.
  - `<dialog>` có đầu và chân cao hơn `max-height` làm mất nút → cho cả dialog cuộn (`overflow-y: auto`) và đặt `min-height` cho phần thân.
  - Quy tắc chung `p { max-width }` làm lệch đoạn văn vừa là `.container` → đặt `max-width: none`.
  - `62ch` cho khoảng 80 ký tự mỗi dòng tiếng Việt → `--measure: 50ch` (tối đa khoảng 70).
- **Kiểm tra:** Playwright ở 375/768/1280 và một lượt 320/360/390/430/1024: không tràn ngang, chữ ≥ 16px, tương phản chữ đạt, vùng bấm ≥ 44px; menu, modal, toast, giảm chuyển động, phóng chữ 200% (giả lập) và tắt JavaScript đạt. Người dùng duyệt cả 3 đợt. Chưa thử trên điện thoại thật.

### 2026-11-29 — [UI] Pha A: Trang chủ `ui-prototype/home.html`
- **Thay đổi thực hiện:**
  - Tạo `home.html` (header, footer chép từ styleguide; menu đánh dấu "Trang chủ" bằng `aria-current`): hero một banner lớn và tối đa 4 banner nhỏ, giới thiệu ngắn, tối đa 3 tin nổi bật, tối đa 6 tin mới nhất.
  - Tạo `css/components/hero.css` và `empty-state.css`; thêm `.grid--featured` vào `cards.css`. `main.js` không đổi.
  - Tạo `home-empty.html` để xem trạng thái trống (không chuyển sang `src/`).
  - Đổi 6 placeholder SVG trong `ui-prototype/images/` sang tông trung tính; `.badge--category` đổi từ đỏ sang trung tính.
- **Quyết định đã chốt:** hero dạng một banner lớn kèm hàng banner nhỏ, không dùng slider; banner nhỏ dùng lại `.card`; tiêu đề hero "Câu lạc bộ Phiên tòa Giả định", từ 1024px tối đa 2 dòng; phụ đề tối đa 4 dòng; tin nổi bật 3 card bằng nhau, ở tablet nếu số bài lẻ thì card đầu rộng cả hàng; bo góc theo thang 4/6/8px; khoảng 90% trắng và trung tính, đỏ đô dành cho hành động.
- **Chuẩn bị Pha B (thống nhất với Dev Public):**
  - Bảng `banners` không có trường nhãn nút: "Xem chi tiết" viết cố định trong HTML, chỉ hiện khi banner có link.
  - Ảnh banner nên tải tỉ lệ 16:9, ảnh rộng hơn sẽ bị cắt hai bên.
  - Dữ liệu mẫu banner trong `DATABASE.sql` còn đuôi "(Moot Court Club)", cần nhờ Lead sửa.
  - Danh sách trống: template quyết định hiển thị `<p class="empty-state">` và ẩn link "Xem tất cả tin tức".
- **Bài học kỹ thuật và góp ý đã xử lý:**
  - Ảnh hero căn giữa trong lưới 2 cột để lại hai dải trống khi khối chữ cao → cho ảnh lấp đầy (`::before` `padding-top: 56.25%`, ảnh `position: absolute`).
  - Placeholder màu đậm làm trang quá tối và đỏ, lấn át bố cục → dùng placeholder nền xám nhạt.
  - Xem thử bằng ảnh thật qua bản sao trong `_refs/` (git bỏ qua), không đổi đường dẫn ảnh trong `home.html`. Ảnh `istockphoto-*` là ảnh trả phí, không dùng.
- **Kiểm tra:** Playwright ở 375/768/1280: không tràn ngang, chữ ≥ 16px, tương phản chữ đạt, vùng bấm ≥ 44px; chữ dài và trạng thái trống đạt. Bản đầu của trang chủ còn đo ở 320/360/390/430/1024, gồm 0–4 banner nhỏ. Chưa thử trên điện thoại thật. Các trang được liên kết (`about.html`, `article_list.html`...) chưa làm.

### 2026-11-29 — [UI] Pha A: Trang "Về chúng tôi" `ui-prototype/about.html`
- **Thay đổi thực hiện:**
  - Tạo `about.html` (header, footer chép từ trang chủ; menu đánh dấu "Về chúng tôi"): tiêu đề, giới thiệu ngắn, thân bài trong `.prose`, khối "Khám phá thêm" gồm 3 card chữ dùng `.grid--featured`.
  - Tạo `css/components/prose.css` cho HTML do admin soạn, dùng lại cho `article_detail.html`. `main.js` không đổi.
  - Tạo `NOTES-PHA-B.md` gom các việc cần Lead và Dev Public xử lý (Backend, Trình soạn thảo, Dữ liệu mẫu, Cần thống nhất với Dev Public, Tài liệu và Git); phát hiện mới ghi tiếp vào file này.
- **Quyết định đã chốt:** cột đọc 34rem ở giữa (khoảng 70 ký tự), chữ và ảnh xen kẽ dọc; canh lề giống Quill: mặc định và đều hai bên thì ảnh nằm trong cột chữ, sát trái; canh giữa thì ảnh rộng tới 48rem; canh phải thì ảnh tối đa 24rem sát phải; ảnh nhỏ không phóng to. Ảnh mẫu trong `about.html` dùng `ql-align-center`.
- **Chuẩn bị Pha B:**
  - `.prose` chỉ dựa vào thẻ và class mà `HtmlSanitizerUtil` giữ lại (không có `figure`, `style`, `id`, `data-*`).
  - Nội dung từ CMS nằm giữa hai chú thích `NOI-DUNG-CMS` trong `about.html`.
- **Bài học kỹ thuật:**
  - Bộ lọc bỏ class trên `<img>` → canh lề ảnh phải đọc class của đoạn chứa ảnh.
  - Đặt `width: 100%` cho ảnh canh đều làm ảnh nhỏ bị phóng to → chỉ dùng `max-width`.
  - `sub`, `sup` mặc định nhỏ hơn 16px → đặt `1rem`.
  - Chuỗi dài dùng `overflow-wrap: anywhere`, bảng và `pre` tự cuộn ngang; riêng nội dung toàn `&nbsp;` vẫn bị ngắt giữa từ, phải xử lý ở trình soạn thảo hoặc backend.
- **Kiểm tra:** Playwright ở 375/768/1280 trên bản chính, ảnh thật, trống và dữ liệu xấu: không tràn ngang, chữ ≥ 16px, tương phản chữ và vùng bấm đạt, dòng dài nhất 68 ký tự. Sau khi đổi canh lề đo lại ở 375 và 1280. Nội dung mẫu mới đối chiếu theo danh sách thẻ trong code, chưa chạy bộ lọc Java. Người dùng xác nhận trang ổn. Chưa thử trên điện thoại thật.

### 2026-11-29 — [UI] Pha A: 7 trang public còn lại (chờ người dùng xem)
- **Thay đổi thực hiện:**
  - Tạo `members.html`, `achievements.html`, `contact.html`, `article_list.html`, `article_detail.html`, `404.html`, `500.html`.
  - Component mới trong `css/components/`: `person`, `timeline`, `contact`, `breadcrumb`, `article`, `comments`, `error-page`.
  - Sửa phần dùng chung: `base.css` (`.page-header`, `.page-body`), `cards.css` (`.grid--related`, xuống dòng chuỗi dài), `badges.css` (chip xuống dòng), `forms.css` (nhóm lọc có nhãn), `header.css` (mục đang chọn nhận mọi giá trị `aria-current`), `main.js` (`initCopyLink`, `initSubmitState`); ảnh `member-*.svg` trung tính.
- **Quyết định đã chốt:** trang Liên hệ không có form (SRS FR-01.05); nhãn "Giải nổi bật" chờ cột `is_featured`; thành viên thiếu ảnh hiện chữ cái đầu của họ và tên; bản trống và dữ liệu xấu nằm trong `_refs/`, không commit.
- **Chuẩn bị Pha B:**
  - Nút sao chép link dùng `data-copy-link`, `data-copy-success`, `data-copy-error` (thay cho `data-toast-message` ghi ở mục design system), cần phần tử `.toast` và HTTPS.
  - Form bình luận dùng `authorName`, `authorEmail`, `content`, honeypot `website`; chờ Dev Public xác nhận. Các điểm khác xem `ui-prototype/NOTES-PHA-B.md`.
- **Bài học kỹ thuật (lỗi tự phát hiện và cách khắc phục):**
  - Tiêu đề và chip không có khoảng trắng làm card vỡ khung → `overflow-wrap: anywhere` kèm `min-width: 0` ở card, `li` và chip.
  - Email bị ngắt chữ cuối khi chia 3 cột hẹp → chỉ chia 3 cột từ `75em` và dùng cỡ chữ thân bài.
- **Kiểm tra:** Playwright ở 375/768/1280 cho từng trang và bản phụ, rồi hồi quy 15 trang: không tràn ngang, chữ ≥ 16px, tương phản chữ và vùng bấm đạt, `aria-current` đúng mục, không lỗi console; 41 đường dẫn nội bộ đều mở được. Đã thử sao chép link (thành công, thất bại), trạng thái đang gửi, honeypot, menu điện thoại. Nội dung bài mẫu đối chiếu danh sách thẻ trong code, chưa chạy bộ lọc Java. Chưa thử trên điện thoại thật.

### 2026-11-29 — [ADMIN] Task 4.2: Quản lý Bài viết — Danh sách, Lọc, Chuyển trạng thái & Xóa
- **Thay đổi thực hiện:**
  - Bổ sung `CommentRepository.deleteByArticleId(...)` (`@Modifying @Query`).
  - Tạo `dto/admin/AdminArticleRowResponse` và `service/admin/ArticleAdminService` (lọc `Specification` an toàn PostgreSQL trên `title`/`summary`/`slug` + `categoryId` + `status`, gán `publishedAt` lần đầu khi `null` và giữ nguyên khi xuất bản lại, xóa tường minh `article_tags` và `comments` trước khi xóa bài viết).
  - Tạo `controller/view/admin/AdminArticleController` (`/admin/articles`, PRG `S110`/`S111` giữ nguyên bộ lọc), cập nhật `static/js/main.js` (`bindConfirmForms()` đọc `data-confirm` không hardcode tiếng Việt) và tạo `templates/admin/article_list.html`.
  - Tạo `ArticleAdminServiceTest` (6/6) và `AdminArticleControllerTest` (3/3).
- **Kiểm tra:** Toàn bộ **69/69** test pass (`BUILD SUCCESS`) và người dùng xác nhận chạy thực tế pass.

### 2026-11-29 — [ADMIN] Task 4.3: Quản lý Bài viết — Tạo mới & Chỉnh sửa kèm Quill Editor & Modal Thư viện ảnh
- **Thay đổi thực hiện:**
  - Bổ sung `HtmlSanitizerUtil.hasVisibleContent(...)` phát hiện nội dung Quill thực chất rỗng (`<p><br></p>`, `&nbsp;`) nhưng vẫn cho phép bài chỉ có thẻ `<img>`.
  - Tạo `dto/admin/ArticleSaveRequest` với validation tầng 1; mở rộng `service/admin/ArticleAdminService` (`getArticleFormById`, `createArticle`, `updateArticle` bọc `@Transactional`, sinh/chuẩn hóa slug không trùng loại trừ ID đang sửa, lọc sạch XSS `content`, gán `author` từ tài khoản đăng nhập khi tạo mới và giữ nguyên khi sửa, tự gán `publishedAt` khi chuyển `PUBLISHED` lần đầu, validate `tagIds` tồn tại và `flush()` sau khi xóa liên kết cũ trong `article_tags`).
  - Mở rộng `controller/view/admin/AdminArticleController` (`/admin/articles/create`, `/admin/articles/{id}/edit`), bắt `AppException` nghiệp vụ để ánh xạ lỗi vào đúng trường (`APP_ERROR_FIELD_MAP`) và trả thẳng về `article_form` giúp giữ nguyên 100% dữ liệu hợp lệ đã nhập thay vì redirect mất form.
  - Cập nhật `templates/fragments/admin_layout.html` (CSRF meta + tài nguyên Quill CDN/JS có điều kiện), tạo `templates/admin/article_form.html` (đánh dấu `*`, khung tóm tắt lỗi, `is-invalid`, checklist `tagIds`, Modal `<dialog>` chọn/upload nhanh ảnh), tách toàn bộ JS sang `static/js/admin-article-form.js` (kiểm tra đồng thời các trường bắt buộc kể cả Quill, xóa đánh dấu lỗi khi nhập lại, đọc `data-*` không hardcode tiếng Việt) và class `.is-hidden` / `.is-invalid` / `.field-error` / `.required-mark` trong `static/css/global.css`.
  - Mở rộng `HtmlSanitizerUtilTest` (4/4), `ArticleAdminServiceTest` (8/8), `AdminArticleControllerTest` (7/7).
- **Kiểm tra:** Toàn bộ **76/76** test pass (`BUILD SUCCESS`) và người dùng xác nhận chạy thực tế pass.

### 2026-11-29 — [ADMIN] Task 4.7: Bảng điều khiển Tổng quan CMS (`/admin` Dashboard)
- **Thay đổi thực hiện:**
  - Tạo `dto/admin/DashboardStatsResponse` (kèm `TopViewedArticleItem`) chứa thống kê tổng số bài viết, số bài theo 3 trạng thái (`PUBLISHED`, `DRAFT`, `HIDDEN`), số bình luận `PENDING`/`APPROVED` và Top 5 bài viết nhiều lượt xem nhất.
  - Tạo `service/admin/DashboardService` truy vấn thời gian thực (`@Transactional(readOnly = true)`, `DR-01`), tái sử dụng `ArticleRepository.countByStatus`, `CommentRepository.countByStatus` và `ArticleRepository.findTop5ByStatusOrderByViewCountDescPublishedAtDesc`.
  - Tạo `controller/view/admin/AdminDashboardController` (`GET /admin` -> `admin/dashboard`, `GET /admin/dashboard` -> `redirect:/admin`) và View thô sơ `templates/admin/dashboard.html` (liên kết nhanh tới viết bài mới, lọc bài viết theo trạng thái, duyệt bình luận chờ, bảng Top 5 có nút sửa và xử lý trạng thái rỗng).
  - Tạo `DashboardServiceTest` (1/1) và `AdminDashboardControllerTest` (3/3).
- **Kiểm tra:** Toàn bộ **80/80** test pass (`BUILD SUCCESS`) và người dùng xác nhận chạy thực tế pass.

### 2026-11-29 — [ADMIN] Task 5.2: Kiểm duyệt Bình luận trong CMS (`/admin/comments`)
- **Thay đổi thực hiện:**
  - Tạo `dto/admin/AdminCommentResponse` (bao gồm `authorEmail`, `clientIp`, `articleId`, `articleTitle`, `articleSlug`) và `service/admin/CommentAdminService` (`getCommentPage` tái sử dụng truy vấn `JOIN FETCH` trong `CommentRepository`, fallback an toàn về tất cả khi `status` lạ, cùng `approveComment`, `hideComment`, `deleteComment` bọc `@Transactional`).
  - Tạo `controller/view/admin/AdminCommentController` (`GET /admin/comments`, `POST /{id}/approve|hide|delete` theo chuẩn PRG Flash `S119`–`S121`, giữ nguyên bộ lọc `status` & `page`).
  - Tạo View thô sơ `templates/admin/comment_list.html` kế thừa `admin_layout.html`, dùng 100% `th:text` chống Stored XSS, nút Xóa dùng `data-confirm` qua `main.js`.
  - Tạo `CommentAdminServiceTest` (2/2) và `AdminCommentControllerTest` (2/2).
- **Kiểm tra:** Toàn bộ **84/84** test pass (`BUILD SUCCESS`) và người dùng xác nhận chạy thực tế pass.

### 2026-11-29 — [ADMIN] Rà soát Đợt 1 (Task 6.2 phần Core + Admin) & Chuẩn hóa theo SRS
- **Thay đổi thực hiện:**
  - Rà soát kiến trúc & bảo mật toàn bộ phần Core + Admin (73 file Java, 13 HTML, 2 JS, `application.properties`, `DATABASE.sql`), xuất báo cáo chi tiết tại `.md/ScanPhase1.md`.
  - Hoàn thiện xác nhận `data-confirm` cho toàn bộ thao tác tức thì (xóa ảnh/danh mục/thẻ, chuyển trạng thái bài viết, duyệt/ẩn bình luận, cập nhật danh mục/thẻ/bài viết khi sửa, đổi mật khẩu, đăng xuất) và bổ sung guard `event.defaultPrevented` + chống double-submit an toàn (`lockSubmitterTemporarily`, mở khóa qua `pageshow`) trong `static/js/main.js`.
  - Bổ sung theo đối chiếu SRS: nút **Sao chép đường dẫn** một chạm (`FR-04.05`) trên `templates/admin/media_list.html` + `bindCopyButtons()` trong `main.js`; bắt `AppException` giữ nguyên dữ liệu form + đánh dấu `.is-invalid` đúng trường (`EI-05`) tại `AdminCategoryController` / `category_list.html` và `AdminTagController` / `tag_list.html`.
  - Bổ sung test trong `AdminMediaControllerTest` (`2/2`), `AdminCategoryControllerTest` (`3/3`), `AdminTagControllerTest` (`2/2`).
- **Kiểm tra:** Toàn bộ **86/86** test pass (`BUILD SUCCESS`). *(Task `6.2` tiếp tục giữ mở chờ merge nhánh Dev Public để rà soát Đợt 2 trước khi đóng băng cho Frontend).*


### 2026-11-29 — [PORTAL] Task 3.1: DTO & Service cho Trang chủ và Thông tin Giới thiệu CLB
- **Thay đổi thực hiện:**
  - Bổ sung 6 hằng số `KEY_CLUB_*` (`club_name`, `club_short_intro`, `about_us_html`, `contact_email`, `contact_facebook`, `contact_address`) và danh sách bất biến `ALL_CLUB_SETTING_KEYS` vào `src/main/java/com/mootcourtclub/web/util/PortalConstants.java`.
  - Tạo 5 Response DTO trong `com.mootcourtclub.web.dto.portal`:
    - `BannerResponse`: `id`, `title`, `subtitle`, `imageUrl`, `targetUrl`.
    - `ExecutiveMemberResponse`: `id`, `fullName`, `roleTitle`, `term`, `avatarUrl`, `bio`.
    - `AchievementResponse`: `id`, `title`, `achievedYear`, `description`, `imageUrl`.
    - `ClubInfoResponse`: 6 trường thông tin CLB đóng gói từ `club_settings`.
    - `ArticleCardResponse`: DTO dạng thẻ phục vụ lưới bài viết (`id`, `title`, `slug`, `summary`, `thumbnailUrl`, `categoryName`, `categorySlug`, `publishedAt`, `viewCount`).
    - Tất cả DTO tuân thủ chuẩn Lombok (`@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@Builder`), hoàn toàn loại bỏ các trường nội bộ/quản trị (`displayOrder`, `isActive`, `isFeatured`).
  - Tạo `service/portal/ClubInfoService.java`:
    - Đánh dấu `@Service`, `@RequiredArgsConstructor`, `@Transactional(readOnly = true)`.
    - Tuân thủ nghiêm ngặt nguyên tắc Đơn trách nhiệm (SRP), chỉ phụ trách 4 nhóm dữ liệu giới thiệu CLB (không inject `ArticleRepository`).
    - Cung cấp đúng 4 phương thức public: `getActiveBanners()` (tối đa 5 banner active từ repository), `getActiveMembers()` (thành viên BCN active theo display_order), `getAchievements()` (toàn bộ thành tựu mới nhất trước, có Javadoc lưu ý so sánh chuỗi `achievedYear`), `getClubInfo()` (gom 6 khóa qua vòng lặp an toàn `Objects.requireNonNullElse(settings.get(key), "")`, bảo toàn HTML và fallback chuỗi rỗng khi thiếu/null).
  - Tạo bộ Unit Test cô lập `src/test/java/com/mootcourtclub/web/service/portal/ClubInfoServiceTest.java` (8/8 test case phủ 4 phương thức, kiểm tra chi tiết giá trị từng trường và thứ tự trả về).
- **Kiểm tra thực tế:**
  - `ClubInfoServiceTest`: **8/8** test pass.
  - Toàn bộ test logic dự án (`.\mvnw.cmd -B test "-Dtest=!MootCourtClubApplicationTests"`): **94/94** test pass (`BUILD SUCCESS`).


### 2026-11-29 — [PORTAL] Task 3.2: Controller & View thô sơ cho Trang chủ và 4 trang Giới thiệu
- **Thay đổi thực hiện:**
  - Tạo `PortalLayoutModelAdvice.java` (`@ControllerAdvice(basePackages = "com.mootcourtclub.web.controller.view.portal")`) dùng `ObjectProvider<ClubInfoService>` để nạp `@ModelAttribute("clubInfo")` cho toàn bộ View public, tự động cô lập tránh làm ảnh hưởng các test slice của admin.
  - Tạo `PublicClubController.java` (`@Controller`, `@RequiredArgsConstructor`) điều phối 5 route public:
    - `GET /` -> `public/home` (truyền `banners`, giới thiệu ngắn, placeholder tin tức chờ Task 3.3).
    - `GET /ve-chung-toi` -> `public/about` (sử dụng `clubInfo.aboutUsHtml`).
    - `GET /ban-chu-nhiem` -> `public/members` (truyền `members` ban chủ nhiệm).
    - `GET /thanh-tuu` -> `public/achievements` (truyền `achievements` thành tựu).
    - `GET /lien-he` -> `public/contact` (hiển thị email `mailto:`, Fanpage Facebook, địa chỉ CLB; 100% không có form gửi tin).
  - Không import bất kỳ `Entity` hay `Repository` nào trong Controller; không hardcode tiếng Việt trong mã Java; tiêu đề trang `pageTitle` được định nghĩa trực tiếp trên từng file HTML qua cú pháp kế thừa fragment `layout('...', ...)`.
  - Tạo 5 template HTML thô sơ trong `src/main/resources/templates/public/` (`home.html`, `about.html`, `members.html`, `achievements.html`, `contact.html`) kế thừa `public_layout.html`. Đảm bảo 0% CSS/JS inline; sử dụng `th:if="${!#strings.isEmpty(...)}"` cho email, facebook, địa chỉ và banner subtitle/targetUrl; dùng `th:utext` duy nhất cho `aboutUsHtml`; các trường còn lại dùng `th:text`.
  - Tạo bộ kiểm thử MockMvc `PublicClubControllerTest.java` (5/5 test case phủ đủ 5 route, dùng Jsoup selector kiểm tra vùng nội dung `/lien-he` tuyệt đối không chứa form).
- **Kiểm tra thực tế:**
  - `PublicClubControllerTest`: **5/5** test pass.
  - Toàn bộ test logic dự án (`.\mvnw.cmd -B test "-Dtest=!MootCourtClubApplicationTests"`): **99/99** test pass (`BUILD SUCCESS`).
  - Kiểm thử toàn diện kể cả kiểm thử tích hợp DB thực tế (`MootCourtClubApplicationTests.contextLoads`): **100/100** test pass.


### 2026-11-29 — [PORTAL] Task 3.3: DTO & Service cho Cổng Tin tức — Danh sách, Lọc, Tìm kiếm & Phân trang
- **Thay đổi thực hiện:**
  - Tạo 3 DTO trong `com.mootcourtclub.web.dto.portal`:
    - `CategoryResponse`: `id`, `name`, `slug`, `description`.
    - `TagResponse`: `id`, `name`, `slug`.
    - `PageResponse<T>`: DTO generic phân trang công khai (`content`, `page` 0-based, `size`, `totalElements`, `totalPages`, `hasNext`, `hasPrevious`, `isFirst`, `isLast`, factory `from(Page<T>)`, `from(Page<E>, mapper)`, `empty(page, size)` và bổ sung getter `getCurrentPage()` trả về `page + 1` thân thiện với Thymeleaf).
  - Tạo `ArticlePublicService.java` trong `com.mootcourtclub.web.service.portal`:
    - `@Service`, `@RequiredArgsConstructor`, `@Transactional(readOnly = true)`.
    - `getArticlePage(categorySlug, tagSlug, keyword, page, size)`: Phân trang CSDL bằng `Pageable` (kích thước mặc định `PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE = 9`), sắp xếp cố định `publishedAt DESC, id DESC`. Ràng buộc chặt chẽ trạng thái `PUBLISHED`.
    - Lọc kết hợp linh hoạt: Kiểm tra tồn tại qua `findBySlug` cho cả danh mục và thẻ (nếu không tồn tại trả về `PageResponse.empty` tức thì). Lọc thẻ thực hiện qua JPA Criteria `Subquery` trên `ArticleTag` tránh Cartesian product và N+1. Tìm kiếm từ khóa không phân biệt hoa thường trên `title` và `summary`.
    - `getFeaturedArticles(limit)` & `getFeaturedArticles()`: Lấy tin nổi bật `PUBLISHED` (mặc định tối đa 3 bài theo `PortalConstants.HOME_FEATURED_ARTICLE_LIMIT`).
    - `getLatestArticles(limit)` & `getLatestArticles()`: Lấy tin mới nhất `PUBLISHED` (mặc định tối đa 6 bài theo `PortalConstants.HOME_LATEST_ARTICLE_LIMIT`).
    - `getActiveCategories()`: Lấy toàn bộ danh mục sắp xếp `displayOrder ASC, name ASC`.
    - `getAllTags()`: Lấy toàn bộ thẻ sắp xếp `name ASC`.
    - `getCategoryBySlug(slug)` & `getTagBySlug(slug)`: Tra cứu theo slug, ném `AppException` 404 (`E_PUBLIC_CATEGORY_NOT_FOUND` / `E_PUBLIC_TAG_NOT_FOUND`) khi không tìm thấy hoặc slug rỗng, sẵn sàng phục vụ các route chuyên biệt ở Task 3.4.
  - Tạo bộ Unit Test cô lập `src/test/java/com/mootcourtclub/web/service/portal/ArticlePublicServiceTest.java` (16/16 test case phủ 100% các nhánh: lọc hợp lệ, slug không tồn tại trả về empty, chuẩn hóa page âm / size 0, tin nổi bật, tin mới nhất, danh mục, thẻ, và ngoại lệ 404).
- **Kiểm tra thực tế:**
  - `ArticlePublicServiceTest`: **16/16** test pass.
  - Toàn bộ test logic dự án (`.\mvnw.cmd -B test "-Dtest=!MootCourtClubApplicationTests"`): **115/115** test pass (`BUILD SUCCESS`).


### 2026-11-29 — [PORTAL] Task 3.4: Controller & View thô sơ cho Danh sách Tin tức, Danh mục, Thẻ, Tìm kiếm & Đấu nối Trang chủ
- **Thay đổi thực hiện:**
  - Cập nhật `PublicClubController.java`: Tiêm thêm `ArticlePublicService`, nạp `featuredArticles` và `latestArticles` vào Model khi truy cập route `/`.
  - Cập nhật `templates/public/home.html`: Thay thế 2 khối placeholder thành các thẻ `<article>` ngữ nghĩa hiển thị ảnh thumbnail, danh mục, tiêu đề (link `/tin-tuc/{slug}`), tóm tắt, ngày đăng `dd/MM/yyyy`, lượt xem, thông báo thân thiện khi rỗng và liên kết "Xem tất cả tin tức".
  - Tạo `PublicArticleController.java` (`@Controller`, `@RequiredArgsConstructor`):
    - Tuyệt đối không import Entity/Repository, chỉ phụ thuộc `ArticlePublicService`.
    - `GET /tin-tuc`: Lấy danh sách bài viết phân trang theo từ khóa tìm kiếm (`keyword`), chuyển `page` từ 1-based sang 0-based an toàn (`Math.max(0, page - 1)`), truyền `baseUrl = "/tin-tuc"`.
    - `GET /danh-muc/{slug}`: Tra cứu danh mục bằng `getCategoryBySlug` (ném 404 chuẩn `E202` khi không tồn tại), lọc bài viết theo `categorySlug`, truyền `currentCategory`, `baseUrl = "/danh-muc/" + slug`.
    - `GET /the/{slug}`: Tra cứu thẻ bằng `getTagBySlug` (ném 404 chuẩn `E203` khi không tồn tại), lọc bài viết theo `tagSlug`, truyền `currentTag`, `baseUrl = "/the/" + slug`.
    - Cả 3 route đều trả về view chung `"public/article_list"`.
  - Tạo template HTML thô sơ `templates/public/article_list.html` kế thừa `public_layout.html`:
    - 0% CSS/JS inline, 100% thẻ ngữ nghĩa (`<header>`, `<nav>`, `<form>`, `<section>`, `<article>`, `<ul>`).
    - Ô tìm kiếm ngữ cảnh: Form submit về `baseUrl` hiện tại để hỗ trợ tìm kiếm trong phạm vi danh mục/thẻ, kèm liên kết "Xóa bộ lọc / Xem tất cả bài viết".
    - Danh mục và Thẻ: Đánh dấu `aria-current="page"` trên danh mục/thẻ đang chọn.
    - Danh sách bài viết: Lặp `<article>` có link chi tiết `/tin-tuc/{slug}` và `/danh-muc/{slug}`.
    - Xử lý trạng thái rỗng: `<p role="status">Không tìm thấy bài viết nào phù hợp.</p>`.
    - Thanh phân trang: Nút "« Trang trước", text "Trang X / Y (Tổng số: N bài viết)", nút "Trang sau »", bảo toàn tham số `keyword` trong query param và chỉ sinh tham số khi có giá trị.
  - Cập nhật `PublicClubControllerTest.java` (mock `featuredArticles` và `latestArticles`, kiểm tra 200 OK và render đúng nội dung).
  - Tạo `PublicArticleControllerTest.java` (6/6 test case phủ cả 3 route `/tin-tuc`, `/danh-muc/{slug}`, `/the/{slug}`, tìm kiếm, phân trang và trạng thái rỗng).
- **Kiểm tra thực tế:**
  - `PublicArticleControllerTest`: **6/6** test pass.
  - `PublicClubControllerTest`: **5/5** test pass.
  - Toàn bộ test logic dự án (`.\mvnw.cmd -B test "-Dtest=!MootCourtClubApplicationTests"`): **121/121** test pass (`BUILD SUCCESS`).


### 2026-11-30 — [PORTAL] Task 3.5: Chi tiết Bài viết, Đếm lượt xem theo Phiên, Thẻ SEO & Chia sẻ
- **Thay đổi thực hiện:**
  - Tạo `ArticleDetailResponse.java` trong `com.mootcourtclub.web.dto.portal`:
    - Đóng gói đầy đủ dữ liệu hiển thị chi tiết: `id`, `title`, `slug`, `summary`, `content`, `thumbnailUrl`, `categoryId`, `categoryName`, `categorySlug`, `publishedAt`, `viewCount`, `metaDescription`, `tags` (`List<TagResponse>`), `relatedArticles` (`List<ArticleCardResponse>`).
    - Khởi tạo an toàn và chuẩn hóa null: `summary` và `metaDescription` mặc định `""`, `viewCount` mặc định `0`, `tags` và `relatedArticles` mặc định danh sách rỗng.
  - Cập nhật `ArticlePublicService.java`:
    - Thêm `getArticleDetail(slug)`: Chỉ lấy bài viết trạng thái `PUBLISHED`, ném `AppException` 404 (`PortalConstants.E_PUBLIC_ARTICLE_NOT_FOUND`) khi slug không tồn tại hoặc rỗng; nạp danh sách Thẻ qua `articleTagRepository.findWithTagByArticleId`; nạp tối đa 4 bài liên quan cùng chuyên mục qua `articleRepository.findTop4ByCategoryIdAndStatusAndIdNotOrderByPublishedAtDesc`.
    - Thêm `incrementViewCount(articleId)`: Bọc `@Transactional` (không `readOnly`) gọi `articleRepository.incrementViewCount(articleId)`.
  - Cập nhật `PublicArticleController.java`:
    - Endpoint `GET /tin-tuc/{slug}`.
    - Quản lý phiên chống tăng ảo lượt xem: Sử dụng `ConcurrentHashMap.newKeySet()` lưu trong `HttpSession` với khóa `CommonConstants.SESSION_VIEWED_ARTICLES`. Chỉ gọi `articlePublicService.incrementViewCount` khi `set.add(articleId)` trả về `true` (lần đầu xem trong phiên).
    - Tạo `currentUrl` (từ `request.getRequestURL()`, không query string) phục vụ chia sẻ và sao chép liên kết; xây dựng URL tuyệt đối cho `ogImage` bằng cách ghép origin từ request với đường dẫn ảnh.
  - Tạo View thô sơ `templates/public/article_detail.html`:
    - Kế thừa `public_layout.html`, truyền `title`, `metaDescription` (fallback về `summary`), `ogImage`, và vùng nội dung chính.
    - 0% CSS/JS inline; sử dụng `th:utext` duy nhất cho `article.content` (nội dung đã qua sanitization khi lưu), các trường khác dùng `th:text`.
    - Breadcrumb điều hướng `Trang chủ > Tin tức > Danh mục > Tiêu đề`.
    - Định dạng ngày giờ `dd/MM/yyyy HH:mm` qua `#temporals.format`.
    - Nút chia sẻ Facebook `https://www.facebook.com/sharer/sharer.php(u=${currentUrl})` (`target="_blank" rel="noopener noreferrer"`).
    - Nút sao chép liên kết `.js-copy-btn` với các thuộc tính `data-*` tương thích `static/js/main.js`.
    - Hiển thị danh sách thẻ bài viết và tối đa 4 bài viết liên quan cùng chuyên mục.
  - Tạo View lỗi thô sơ `templates/error/404.html` (thực hiện sớm của Task 6.1): Hiển thị thông báo thân thiện từ `GlobalViewExceptionHandler` và nút quay về Trang chủ khi truy cập bài không tồn tại.
  - Cập nhật Unit & MockMvc Tests:
    - `ArticlePublicServiceTest`: Bổ sung 5 test case kiểm tra chi tiết bài viết, ném 404 khi không tồn tại hoặc slug rỗng, tăng lượt xem, và xử lý null an toàn (21/21 pass).
    - `PublicArticleControllerTest`: `@Import(GlobalViewExceptionHandler.class)`, bổ sung 3 test case kiểm tra tăng view lần đầu trong session, F5 cùng session không tăng view (`never()`), và trả về view `error/404` khi slug không tồn tại (9/9 pass).
- **Lưu ý kiến trúc & Triển khai:**
  - `currentUrl`/`ogImage` sau reverse proxy cần Lead bật `server.forward-headers-strategy` khi deploy (trong `application.properties` để Spring nhận diện đúng giao thức HTTPS và Host header từ Nginx/Cloudflare).
- **Kiểm tra thực tế:**
  - Toàn bộ test logic dự án (`.\mvnw.cmd -B test "-Dtest=!MootCourtClubApplicationTests"`): **129/129** test pass (`BUILD SUCCESS`).


### 2026-11-30 — [PORTAL] Task 5.1: Gửi & Hiển thị Bình luận phía Khách truy cập
- **Thay đổi thực hiện:**
  - Tạo `RateLimiterUtil.java` trong `com.mootcourtclub.web.util`:
    - Bộ đếm sliding window in-memory theo `clientIp` (dùng `request.getRemoteAddr()`), giới hạn tối đa 3 bình luận / 5 phút (`COMMENT_RATE_LIMIT_MAX = 3`, `COMMENT_RATE_LIMIT_WINDOW_MINUTES = 5`).
    - An toàn đa luồng bằng `ConcurrentHashMap.compute()`; hỗ trợ `tryAcquire(key, nowMillis)` giúp unit test trượt thời gian tức thì; tự động kích hoạt `cleanUp(nowMillis)` khi map vượt ngưỡng 1.000 keys.
  - Tạo DTO trong `com.mootcourtclub.web.dto.portal`:
    - `CommentCreateRequest`: Validation tầng 1 (`authorName` 2-80 ký tự bắt buộc, `authorEmail` tùy chọn tối đa 100 ký tự đúng định dạng RFC, `content` 5-1000 ký tự bắt buộc, trường `honeypot` ẩn bẫy bot).
    - `PublicCommentResponse`: Đóng gói dữ liệu hiển thị công khai (`id`, `authorName`, `content`, `createdAt`), tuyệt đối loại bỏ `author_email` và `client_ip`.
  - Tạo `CommentPublicService.java` trong `com.mootcourtclub.web.service.portal`:
    - `getApprovedComments(articleId, pageable)`: Lấy bình luận trạng thái `APPROVED` phân trang (`Pageable`, 20 bình luận/trang, `createdAt DESC`).
    - `submitComment(slug, request, clientIp)`: Validation tầng 2 (bẫy honeypot ném `E205`, rate-limit ném `E204`, kiểm tra bài viết tồn tại `PUBLISHED` ném `E201`), gán trạng thái mặc định `PENDING`, lưu CSDL bọc `@Transactional`.
  - Tạo `PublicCommentController.java` trong `com.mootcourtclub.web.controller.view.portal`:
    - Endpoint `POST /tin-tuc/{slug}/binh-luan`.
    - Điều hướng PRG an toàn bằng mẫu `"redirect:/tin-tuc/{slug}#comments"` với `redirectAttributes.addAttribute("slug", slug)` để Spring tự mã hóa, không nối chuỗi.
    - Xử lý lỗi validation bean và `AppException` (`E204`, `E205`): Nạp `CommonConstants.FLASH_ERROR_MESSAGE`, giữ lại dữ liệu đã nhập (`authorName`, `authorEmail`, `content`) trong Flash attribute `commentForm` (loại bỏ honeypot), redirect về `#comment-form`.
    - Khi thành công: Flash `CommonConstants.FLASH_SUCCESS_MESSAGE` (mã `S201`), redirect về `#comments`.
  - Cập nhật `PublicArticleController.java`:
    - Tiêm `CommentPublicService`, nạp `commentsPage` (hỗ trợ query param `commentPage`, 20 bình luận/trang) và `commentForm` vào Model khi xem chi tiết bài viết.
  - Cập nhật View thô sơ `templates/public/article_detail.html`:
    - Bổ sung `<section id="comments">` đặt ngay trên khối "Bài viết cùng chuyên mục".
    - Biểu mẫu bình luận `#comment-form` có trường honeypot dùng class `.honeypot-field` có sẵn trong `global.css`, `th:action` tự sinh CSRF token.
    - Danh sách bình luận 100% dùng `th:text` chống XSS, định dạng ngày giờ `dd/MM/yyyy HH:mm`, thanh phân trang bình luận bảo toàn neo `#comments`.
  - Tạo mới & Cập nhật Unit/MockMvc Tests (16 test case mới):
    - `RateLimiterUtilTest` (5 test case): Kiểm tra giới hạn 3 lần / 5 phút, chặn lần 4, phục hồi sau khi hết hạn, cách ly theo IP, tự động cleanup.
    - `CommentPublicServiceTest` (6 test case): Lấy bình luận đã duyệt, gửi bình luận `PENDING` thành công, bắt lỗi spam honeypot `E205`, rate limit `E204`, bài viết không tồn tại `E201`.
    - `PublicCommentControllerTest` (5 test case): Gửi thành công redirect flash `S201`, lỗi validation giữ form, lỗi honeypot `E205`, lỗi rate limit `E204`, bắt buộc có CSRF token.
    - `PublicArticleControllerTest`: Cập nhật mock nạp bình luận trên trang chi tiết.
- **Kiểm tra thực tế:**
  - Toàn bộ test logic dự án (`.\mvnw.cmd -B test "-Dtest=!MootCourtClubApplicationTests"`): **148/148** test pass (`BUILD SUCCESS`).

#### TODO kiểm thử thủ công (hoãn do deadline)
Task 5.1 – Bình luận
- [ ] Duyệt bình luận trong /admin/comments, quay lại bài viết: bình luận hiện trong danh sách.
- [ ] Gửi nội dung <script>alert(1)</script>, duyệt: hiện nguyên chữ, không chạy script.
- [ ] Gửi tên 1 ký tự hoặc nội dung trống: có lỗi và giữ lại dữ liệu đã gõ.
- [ ] Gửi 4 lần liên tiếp trong 5 phút: lần 4 bị chặn (E204).
- [ ] Điền trường honeypot bằng DevTools rồi gửi: báo lỗi E205.
Task 3.x – Cổng tin tức
- [ ] F5 nhiều lần trên trang bài viết: lượt xem không tăng; cửa sổ ẩn danh: tăng thêm 1.
- [x] /tin-tuc?page=abc: xem trang trả về (liên quan Task 6.1 - đề xuất Lead bắt TypeMismatch trả 400).
- [ ] Tìm với từ khóa "_": ra "Không tìm thấy bài viết nào phù hợp".
Khi deploy
- [ ] Nhắc Lead bật server.forward-headers-strategy (IP thật cho rate-limit, URL chia sẻ, og:image).


### 2026-11-30 — [PORTAL] Task 6.1: Trang báo lỗi thân thiện 404 & 500 (HTML thô sơ - QA-11)
- **Thay đổi thực hiện:**
  - Cập nhật `src/main/resources/templates/error/404.html` và tạo mới `src/main/resources/templates/error/500.html`:
    - Thiết kế dưới dạng **HTML độc lập (Standalone)**: Tự chứa thẻ `<head>`, thẻ meta viewport, liên kết `<link rel="stylesheet" th:href="@{/css/global.css}">`, thẻ ngữ nghĩa `<main>`, `<h1>`, `<p>`, `<a>`. Không kế thừa layout fragment (`public_layout.html`) nhằm triệt tiêu 100% rủi ro lỗi lặp lồng nhau (cascading failure) khi header/footer bị thiếu dữ liệu lúc sập hệ thống hoặc thiếu context.
    - Xử lý **null-safe tuyệt đối 100%** khi request đi qua `BasicErrorController` của Spring Boot (ví dụ truy cập `/url-khong-ton-tai` ngoài Controller):
      - Mã trạng thái: Dùng toán tử Elvis `${(statusCode ?: (status ?: 404)) + ' - Không tìm thấy trang'}` và `${(statusCode ?: (status ?: 500)) + ' - Lỗi máy chủ nội bộ'}`.
      - Nội dung thông báo: `${errorMessage ?: 'Nội dung yêu cầu không tồn tại hoặc đã được di chuyển.'}` và `${errorMessage ?: 'Hệ thống đang gặp sự cố tạm thời. Vui lòng thử lại sau.'}`.
      - Tuyệt đối không phụ thuộc vào `clubInfo` (tránh `NullPointerException` khi `PortalLayoutModelAdvice` không được kích hoạt ngoài Controller portal).
    - Điều hướng thân thiện: `404.html` có liên kết quay về Trang chủ (`/`); `500.html` có đồng thời 2 liên kết quay về Trang chủ (`/`) và *"Liên hệ Ban quản trị"* (`/lien-he`).
  - Cập nhật & Bổ sung Unit / MockMvc Tests (3 test case mới, nâng tổng số test lên 151):
    - `FragmentTemplateTest.java`: Thêm 2 test case `error404_shouldRenderWithVariablesAndFallbackSafely` và `error500_shouldRenderWithVariablesAndFallbackSafely`, kiểm thử render thuần cả 2 nhánh (khi có model attributes và khi context hoàn toàn rỗng).
    - `PublicArticleControllerTest.java`: Thêm test case `articleList_whenDatabaseErrorOccurs_shouldReturn500View` giả lập ngoại lệ CSDL `DataAccessResourceFailureException` để xác nhận `GlobalViewExceptionHandler` bắt lỗi và trả về view `error/500` kèm status 500.
- **Kết quả rà soát cấu hình `application.properties` & DevTools:**
  - `server.error.whitelabel.enabled=false`: Đang có hiệu lực 100% (DevTools không can thiệp).
  - `server.error.include-stacktrace=never` và `server.error.include-message=never`: Đang có hiệu lực 100%. Mặc dù `spring-boot-devtools` có thuộc tính mặc định `ALWAYS`, nhưng do `application.properties` đã khai báo tường minh nên nó có độ ưu tiên cao hơn và ghi đè hoàn toàn giá trị của DevTools (Property Source Precedence).
- **Đề xuất gửi Lead:**
  - Đối với URL có tham số sai kiểu như `/tin-tuc?page=abc`, hiện tại Spring ném `MethodArgumentTypeMismatchException` rơi vào `@ExceptionHandler(Exception.class)` của `GlobalViewExceptionHandler` và trả về mã 500. Đề xuất Lead bổ sung `@ExceptionHandler(MethodArgumentTypeMismatchException.class)` trong `GlobalViewExceptionHandler` để chuyển hướng hoặc trả về HTTP status 400 Bad Request (hoặc 404 thân thiện) thay vì 500.
  - Tùy chọn: Lead có thể cân nhắc thêm `spring.devtools.add-properties=false` vào `application.properties` nếu muốn tắt hoàn toàn các property ngầm của DevTools.
- **Kiểm tra thực tế:**
  - `FragmentTemplateTest`: **6/6** test pass.
  - `PublicArticleControllerTest`: **10/10** test pass.
  - Toàn bộ test logic dự án (`.\mvnw.cmd -B test "-Dtest=!MootCourtClubApplicationTests"`): **151/151** test pass (`BUILD SUCCESS`).


### 2026-11-30 — [PORTAL] Task 4.4: Quản lý Banner trang chủ (/admin/banners - FR-04.07)
- **Thay đổi thực hiện:**
  - Tạo DTO trong `com.mootcourtclub.web.dto.admin`:
    - `BannerSaveRequest`: Đóng gói dữ liệu đầu vào biểu mẫu; gắn validation tầng 1 khớp chính xác độ dài cột trong `DATABASE.sql` (`title` max 200 ký tự bắt buộc, `subtitle` max 500 ký tự tùy chọn, `imageUrl` max 500 ký tự bắt buộc, `targetUrl` max 500 ký tự tùy chọn, `displayOrder` `@NotNull @Min(0)` mặc định 0, `isActive` mặc định `true`).
    - `BannerAdminResponse`: Đóng gói dữ liệu hiển thị danh sách (`id`, `title`, `subtitle`, `imageUrl`, `targetUrl`, `displayOrder`, `isActive`).
  - Tạo `service/admin/BannerAdminService.java`:
    - Đánh dấu `@Service`, `@RequiredArgsConstructor`.
    - `getAllBanners()`: Tái sử dụng `bannerRepository.findAllByOrderByDisplayOrderAscIdAsc()`, ánh xạ sang `BannerAdminResponse`.
    - `getBannerFormById(id)`: Lấy thông tin banner theo ID nạp vào form sửa, ném `AppException` 404 (`AdminConstants.E_BANNER_NOT_FOUND`) khi không tìm thấy.
    - `saveBanner(request)`: Validation tầng 2 (kiểm tra độ dài, an toàn URL bằng `Validator.validateSafeUrl` cho cả `imageUrl` và `targetUrl` ném `CommonConstants.E_INVALID_URL`, chuẩn hóa chuỗi và `displayOrder >= 0`). Lưu CSDL bọc `@Transactional`.
    - `toggleBannerStatus(id)`: Đảo ngược cờ trạng thái `is_active` (`!isActive`) bọc `@Transactional`, phục vụ bật/tắt nhanh 1-click từ bảng danh sách.
    - `deleteBanner(id)`: Xóa bản ghi banner khỏi CSDL qua `bannerRepository.delete(banner)` (tuân thủ nghiêm ngặt quy tắc không xóa file ảnh vật lý).
  - Tạo `controller/view/admin/AdminBannerController.java`:
    - Tuyệt đối không import Entity/Repository, chỉ phụ thuộc `BannerAdminService` và `MessageSource`.
    - Điều phối các route quản trị theo chuẩn PRG (Post/Redirect/Get) Flash message:
      - `GET /admin/banners`: Hiển thị danh sách banner (`admin/banner_list`).
      - `GET /admin/banners/create`: Hiển thị biểu mẫu tạo mới (`admin/banner_form`).
      - `GET /admin/banners/{id}/edit`: Hiển thị biểu mẫu chỉnh sửa (`admin/banner_form`).
      - `POST /admin/banners/save`: Lưu banner, nạp Flash `AdminConstants.S_BANNER_SAVED` ("S112"), bắt `AppException` ánh xạ lỗi vào đúng trường (`imageUrl`, `targetUrl`, `title`) để giữ nguyên dữ liệu form và trả về view khi có lỗi.
      - `POST /admin/banners/{id}/toggle-status`: Chuyển đổi trạng thái hiển thị nhanh, nạp Flash `S112`, redirect về `/admin/banners`.
      - `POST /admin/banners/{id}/delete`: Xóa banner, nạp Flash `AdminConstants.S_BANNER_DELETED` ("S113"), redirect về `/admin/banners`.
  - Tạo View thô sơ và Script phụ trợ (0% CSS/JS inline):
    - `templates/admin/banner_list.html`: Bảng danh sách banner có thumbnail ảnh nhỏ, tiêu đề, liên kết đích, thứ tự, trạng thái kèm nút form POST Bật/Tắt tức thì có `data-confirm`, nút Sửa, nút Xóa có `data-confirm`, kèm ghi chú quy tắc hiển thị tối đa 5 banner trên trang chủ.
    - `templates/admin/banner_form.html`: Biểu mẫu thêm/sửa banner có ô nhập URL, khung ảnh xem trước (Preview) tức thì, thứ tự hiển thị, checkbox kích hoạt, form POST CSRF có `data-confirm`.
    - `static/js/admin-banner-form.js`: Script độc lập lắng nghe sự kiện nhập liệu trên ô URL để cập nhật ảnh xem trước tức thì và ẩn khi URL rỗng hoặc lỗi tải (không hardcode tiếng Việt).
  - Tạo mới Unit & MockMvc Tests (19 test case mới, nâng tổng số test của dự án lên 170):
    - `BannerAdminServiceTest.java` (10/10 test case): Phủ lấy danh sách, lấy form, ném 404 khi không tìm thấy, lưu tạo mới/cập nhật, chặn URL độc hại/không an toàn (`javascript:...`, `data:...`), bắt lỗi trường rỗng/độ dài, đảo cờ `isActive`, và xóa bản ghi trong CSDL.
    - `AdminBannerControllerTest.java` (9/9 test case): Phủ truy cập danh sách, form tạo mới, form chỉnh sửa, submit lưu hợp lệ redirect PRG Flash `S112`, validate bean lỗi trả về view form, bắt `AppException` URL không an toàn map lỗi vào field, toggle status, xóa banner redirect Flash `S113`, và chuyển hướng người dùng chưa đăng nhập về `/admin/login`.
- **Kiểm tra thực tế:**
  - `BannerAdminServiceTest`: **10/10** test pass.
  - `AdminBannerControllerTest`: **9/9** test pass.
  - Toàn bộ test logic dự án (`.\mvnw.cmd -B test "-Dtest=!MootCourtClubApplicationTests"`): **170/170** test pass (`BUILD SUCCESS`).


### 2026-11-30 — [PORTAL] Task 4.5: Quản lý Ban chủ nhiệm & Thành tựu (/admin/members, /admin/achievements - FR-04.07)
- **Thay đổi thực hiện:**
  - Tạo 4 DTO trong `com.mootcourtclub.web.dto.admin`:
    - `ExecutiveMemberSaveRequest`: Đóng gói dữ liệu đầu vào thành viên BCN; validation tầng 1 khớp cấu trúc `DATABASE.sql` (`fullName` max 100 bắt buộc, `roleTitle` max 100 bắt buộc, `term` max 50 bắt buộc, `avatarUrl` max 500 tùy chọn, `bio` TEXT tùy chọn, `displayOrder` `@NotNull @Min(0)` mặc định 0, `isActive` mặc định `true`).
    - `ExecutiveMemberAdminResponse`: Đóng gói dữ liệu hiển thị danh sách thành viên BCN (`id`, `fullName`, `roleTitle`, `term`, `avatarUrl`, `bio`, `displayOrder`, `isActive`).
    - `AchievementSaveRequest`: Đóng gói dữ liệu đầu vào thành tựu CLB; validation tầng 1 khớp cấu trúc `DATABASE.sql` (`title` max 255 bắt buộc, `achievedYear` max 50 bắt buộc, `description` TEXT tùy chọn, `imageUrl` max 500 tùy chọn, `displayOrder` `@NotNull @Min(0)` mặc định 0).
    - `AchievementAdminResponse`: Đóng gói dữ liệu hiển thị danh sách thành tựu (`id`, `title`, `achievedYear`, `description`, `imageUrl`, `displayOrder`).
  - Tạo 2 Service quản trị trong `com.mootcourtclub.web.service.admin`:
    - `ExecutiveMemberAdminService.java`:
      - `@Service`, `@RequiredArgsConstructor`.
      - `getAllMembers()`: Tái sử dụng `executiveMemberRepository.findAllByOrderByDisplayOrderAscIdAsc()`, ánh xạ sang `ExecutiveMemberAdminResponse`.
      - `getMemberFormById(id)`: Lấy dữ liệu thành viên theo ID nạp vào form sửa, ném `AppException` 404 (`AdminConstants.E_MEMBER_NOT_FOUND`) khi không tìm thấy.
      - `saveMember(request)`: Validation tầng 2 (kiểm tra độ dài chuỗi, an toàn URL avatar bằng `Validator.validateSafeUrl` ném `CommonConstants.E_INVALID_URL`, chuẩn hóa chuỗi và `displayOrder >= 0`). Lưu CSDL bọc `@Transactional`.
      - `toggleMemberStatus(id)`: Đảo cờ trạng thái `is_active` (`!isActive`) bọc `@Transactional`, phục vụ bật/tắt nhanh 1-click từ danh sách.
      - `deleteMember(id)`: Xóa bản ghi thành viên khỏi CSDL qua `executiveMemberRepository.delete(member)` (tuân thủ nghiêm ngặt quy tắc không xóa file ảnh vật lý).
    - `AchievementAdminService.java`:
      - `@Service`, `@RequiredArgsConstructor`.
      - `getAllAchievements()`: Tái sử dụng `achievementRepository.findAllByOrderByAchievedYearDescDisplayOrderAscIdDesc()`, ánh xạ sang `AchievementAdminResponse`.
      - `getAchievementFormById(id)`: Lấy dữ liệu thành tựu theo ID nạp vào form sửa, ném `AppException` 404 (`AdminConstants.E_ACHIEVEMENT_NOT_FOUND`) khi không tìm thấy.
      - `saveAchievement(request)`: Validation tầng 2 (kiểm tra độ dài chuỗi, an toàn URL ảnh thành tựu bằng `Validator.validateSafeUrl` ném `CommonConstants.E_INVALID_URL`, chuẩn hóa chuỗi và `displayOrder >= 0`). Lưu CSDL bọc `@Transactional`.
      - `deleteAchievement(id)`: Xóa bản ghi thành tựu khỏi CSDL qua `achievementRepository.delete(achievement)` (không xóa file ảnh vật lý).
  - Tạo 2 Controller quản trị trong `com.mootcourtclub.web.controller.view.admin`:
    - Tuyệt đối không import Entity/Repository, chỉ phụ thuộc Service và `MessageSource`.
    - `AdminMemberController.java`:
      - `GET /admin/members`: Hiển thị danh sách thành viên BCN (`admin/member_list`).
      - `GET /admin/members/create`: Hiển thị biểu mẫu tạo mới thành viên (`admin/member_form`).
      - `GET /admin/members/{id}/edit`: Hiển thị biểu mẫu chỉnh sửa thành viên (`admin/member_form`).
      - `POST /admin/members/save`: Lưu thành viên, nạp Flash `AdminConstants.S_MEMBER_SAVED` ("S114"), bắt `AppException` ánh xạ lỗi vào đúng trường (`avatarUrl`, `fullName`, `roleTitle`, `term`) để giữ nguyên dữ liệu form và trả về view khi có lỗi.
      - `POST /admin/members/{id}/toggle-status`: Bật/tắt nhanh trạng thái hiển thị, nạp Flash `S114`, redirect về `/admin/members`.
      - `POST /admin/members/{id}/delete`: Xóa thành viên, nạp Flash `AdminConstants.S_MEMBER_DELETED` ("S115"), redirect về `/admin/members`.
    - `AdminAchievementController.java`:
      - `GET /admin/achievements`: Hiển thị danh sách thành tựu (`admin/achievement_list`).
      - `GET /admin/achievements/create`: Hiển thị biểu mẫu tạo mới thành tựu (`admin/achievement_form`).
      - `GET /admin/achievements/{id}/edit`: Hiển thị biểu mẫu chỉnh sửa thành tựu (`admin/achievement_form`).
      - `POST /admin/achievements/save`: Lưu thành tựu, nạp Flash `AdminConstants.S_ACHIEVEMENT_SAVED` ("S116"), bắt `AppException` ánh xạ lỗi vào đúng trường (`imageUrl`, `title`, `achievedYear`) để giữ nguyên dữ liệu form và trả về view khi có lỗi.
      - `POST /admin/achievements/{id}/delete`: Xóa thành tựu, nạp Flash `AdminConstants.S_ACHIEVEMENT_DELETED` ("S117"), redirect về `/admin/achievements`.
  - Tạo 4 View thô sơ và 2 Script phụ trợ (0% CSS/JS inline):
    - `templates/admin/member_list.html`: Bảng danh sách BCN có ảnh đại diện nhỏ, họ tên, chức danh, nhiệm kỳ, tóm tắt tiểu sử, thứ tự, trạng thái kèm nút form POST Bật/Tắt tức thì có `data-confirm`, nút Sửa, nút Xóa có `data-confirm`.
    - `templates/admin/member_form.html`: Biểu mẫu thêm/sửa thành viên có ô nhập URL avatar, khung xem trước (Preview) ảnh tức thì, các trường thông tin đầy đủ, thứ tự hiển thị, checkbox kích hoạt, form POST CSRF có `data-confirm`.
    - `templates/admin/achievement_list.html`: Bảng danh sách thành tựu có hình ảnh minh họa nhỏ, tên giải thưởng, năm đạt được, tóm tắt mô tả, thứ tự, nút Sửa, nút Xóa có `data-confirm`.
    - `templates/admin/achievement_form.html`: Biểu mẫu thêm/sửa thành tựu có ô nhập URL ảnh, khung xem trước (Preview) ảnh tức thì, năm đạt được, tên giải thưởng, mô tả, thứ tự hiển thị, form POST CSRF có `data-confirm`.
    - `static/js/admin-member-form.js`: Script độc lập lắng nghe sự kiện nhập liệu trên ô avatar URL để xem trước ảnh tức thì và ẩn khi URL rỗng hoặc lỗi tải ảnh.
    - `static/js/admin-achievement-form.js`: Script độc lập lắng nghe sự kiện nhập liệu trên ô ảnh thành tựu để xem trước ảnh tức thì và ẩn khi URL rỗng hoặc lỗi tải ảnh.
  - Tạo mới 4 bộ Unit & MockMvc Tests (36 test case mới, nâng tổng số test của dự án lên 206):
    - `ExecutiveMemberAdminServiceTest.java` (10/10 test case): Phủ lấy danh sách, lấy form, ném 404 khi không tìm thấy, lưu tạo mới/cập nhật, chặn URL độc hại/không an toàn (`javascript:...`, `data:...`), bắt lỗi độ dài các trường, đảo cờ `isActive`, và xóa bản ghi trong CSDL.
    - `AchievementAdminServiceTest.java` (9/9 test case): Phủ lấy danh sách, lấy form, ném 404 khi không tìm thấy, lưu tạo mới/cập nhật, chặn URL độc hại/không an toàn, bắt lỗi độ dài các trường, và xóa bản ghi trong CSDL.
    - `AdminMemberControllerTest.java` (9/9 test case): Phủ truy cập danh sách, form tạo mới, form chỉnh sửa, submit lưu hợp lệ redirect PRG Flash `S114`, validate bean lỗi trả về view form, bắt `AppException` URL avatar map lỗi vào field, toggle status, xóa thành viên redirect Flash `S115`, và chuyển hướng người dùng chưa đăng nhập về `/admin/login`.
    - `AdminAchievementControllerTest.java` (8/8 test case): Phủ truy cập danh sách, form tạo mới, form chỉnh sửa, submit lưu hợp lệ redirect PRG Flash `S116`, validate bean lỗi trả về view form, bắt `AppException` URL ảnh map lỗi vào field, xóa thành tựu redirect Flash `S117`, và chuyển hướng người dùng chưa đăng nhập về `/admin/login`.
- **Kiểm tra thực tế:**
  - `ExecutiveMemberAdminServiceTest`: **10/10** test pass.
  - `AchievementAdminServiceTest`: **9/9** test pass.
  - `AdminMemberControllerTest`: **9/9** test pass.
  - `AdminAchievementControllerTest`: **8/8** test pass.
  - Toàn bộ test logic dự án (`.\mvnw.cmd -B test "-Dtest=!MootCourtClubApplicationTests"`): **206/206** test pass (`BUILD SUCCESS`).


### 2026-11-30 — [PORTAL] Task 4.6: Quản lý Trang Về chúng tôi & Thông tin Liên hệ (/admin/settings - FR-04.07)
- **Thay đổi thực hiện:**
  - Tạo DTO trong `com.mootcourtclub.web.dto.admin`:
    - `ClubSettingsUpdateRequest`: Đóng gói biểu mẫu cập nhật thông tin CLB; validation tầng 1 khớp cấu trúc `DATABASE.sql` (`clubName` max 200 ký tự bắt buộc, `clubShortIntro` max 1000 tùy chọn, `aboutUsHtml` tùy chọn, `contactEmail` max 100 đúng định dạng email, `contactFacebook` max 500 tùy chọn, `contactAddress` max 500 tùy chọn).
  - Tạo Service trong `com.mootcourtclub.web.service.admin`:
    - `ClubSettingsAdminService.java`:
      - `@Service`, `@RequiredArgsConstructor`.
      - `getSettingsForm()`: Tái sử dụng `clubSettingRepository.findBySettingKeyIn(PortalConstants.ALL_CLUB_SETTING_KEYS)`, gom 6 khóa vào Map, fallback an toàn về chuỗi rỗng `""` khi thiếu hoặc null.
      - `updateSettings(request)`:
        - Validation tầng 2: kiểm tra độ dài `clubName` (1–200 ký tự ném `E_INVALID_LENGTH`), độ dài `clubShortIntro` (max 1000), `contactEmail` (max 100 và validate email qua `Validator.validateRequiredEmail` ném `E_INVALID_EMAIL`), `contactFacebook` (max 500 và validate an toàn qua `Validator.validateSafeUrl` ném `E_INVALID_URL`), `contactAddress` (max 500).
        - Lọc sạch mã độc XSS trong `aboutUsHtml` bằng `HtmlSanitizerUtil.sanitize(...)`.
        - Cơ chế Upsert bọc `@Transactional`: đối chiếu từng khóa trong `PortalConstants.ALL_CLUB_SETTING_KEYS`, tạo mới entity nếu chưa tồn tại, cập nhật entity nếu đã có, và lưu hàng loạt bằng `clubSettingRepository.saveAll(toSave)`.
  - Tạo Controller trong `com.mootcourtclub.web.controller.view.admin`:
    - `AdminSettingsController.java`:
      - Tuyệt đối không import Entity/Repository, chỉ phụ thuộc Service và `MessageSource`.
      - `GET /admin/settings`: Hiển thị biểu mẫu cài đặt CLB (`admin/settings_form`), kích hoạt cờ `useQuillEditor = true`.
      - `POST /admin/settings`: Tiếp nhận biểu mẫu, xử lý validation bean lỗi giữ nguyên form; bắt `AppException` ánh xạ lỗi vào đúng trường (`contactEmail`, `contactFacebook`, `clubName`) để hiển thị thông báo lỗi ngay dưới trường; khi thành công nạp Flash `AdminConstants.S_SETTINGS_UPDATED` ("S118") và chuyển hướng theo chuẩn PRG về `redirect:/admin/settings`.
  - Tạo View thô sơ và Script phụ trợ (0% CSS/JS inline):
    - `templates/admin/settings_form.html`: Giao diện HTML ngữ nghĩa kế thừa `admin_layout.html`, các trường nhập liệu có đánh dấu bắt buộc, khung editor Quill `#settings-quill-editor`, textarea ẩn `#settings-about-us-input`, nút submit có cảnh báo `data-confirm`.
    - `static/js/admin-settings-form.js`: Script độc lập khởi tạo Quill editor chuẩn (theme snow, toolbar header/format/list/link/clean), đọc placeholder từ `data-placeholder` (tuyệt đối không hardcode chuỗi tiếng Việt trong JS), tự động đồng bộ nội dung từ Quill vào textarea ẩn khi gõ và trước khi submit form.
  - Tạo mới 2 bộ Unit & MockMvc Tests (16 test case mới, nâng tổng số test của dự án lên 222):
    - `ClubSettingsAdminServiceTest.java` (9/9 test case): Phủ đọc form khi đủ 6 khóa, đọc khi DB rỗng/thiếu khóa (fallback rỗng), cập nhật thành công và lọc XSS qua Jsoup, bắt lỗi tên CLB rỗng/quá dài, bắt lỗi email sai định dạng, bắt lỗi URL Facebook không an toàn (`javascript:...`), bắt lỗi null request, lưu an toàn các trường tùy chọn khi null.
    - `AdminSettingsControllerTest.java` (7/7 test case): Phủ truy cập form khi đăng nhập admin (200 OK, view name, model attributes), chuyển hướng login khi chưa đăng nhập, submit hợp lệ redirect PRG Flash `S118`, submit lỗi validation bean giữ form, submit lỗi `AppException` map vào field, chuyển hướng login khi POST chưa xác thực, và chặn 403 Forbidden khi thiếu CSRF token.
- **Kiểm tra thực tế:**
  - `ClubSettingsAdminServiceTest`: **9/9** test pass.
  - `AdminSettingsControllerTest`: **7/7** test pass.
  - Toàn bộ test logic dự án (`.\mvnw.cmd -B test "-Dtest=!MootCourtClubApplicationTests"`): **222/222** test pass (`BUILD SUCCESS`).


### 2026-11-30 — [LEAD] Task 6.2: Rà soát Đợt 2 Toàn hệ thống & Đóng băng HTML thô cho Giai đoạn 7
- **Thay đổi thực hiện:**
  - Thực hiện kiểm toán kiến trúc, bảo mật và quy chuẩn `Rule.md` trên toàn bộ mã nguồn hợp nhất (`107` file Java gồm `16` controller, `29` template HTML, `6` file JS): 0 vi phạm phân tầng Controller, 0 `System.out`/nối chuỗi SQL, 0 mutable `static` ngoài `util/`, 0 CSS/JS inline, 0 chuỗi tiếng Việt hardcode trong Java và `.js`, 100% nút thao tác tức thì/xóa/sửa Admin đều có `data-confirm`.
  - Xử lý triệt để `MethodArgumentTypeMismatchException` trong `GlobalViewExceptionHandler` (trả HTTP `404` + view `error/404` cho URL sai kiểu như `/tin-tuc?page=abc` thay vì `500`) và `GlobalApiExceptionHandler` (trả JSON `400` với `E001`).
  - Xử lý dứt điểm 3 cảnh báo cuối cùng:
    1. Chuyển 2 chuỗi tiêu đề tiếng Việt trong `PublicArticleController` (`portal.article.list.title`, `portal.article.tag.title`) sang `PortalConstants` và `messages_portal.properties`, nạp qua `MessageSource`.
    2. Bổ sung cờ chống khởi tạo trùng (`window.__bannerFormInitialized`, `window.__memberFormInitialized`, `window.__achievementFormInitialized`) cho `admin-banner-form.js`, `admin-member-form.js`, `admin-achievement-form.js`.
    3. Bổ sung thông báo lỗi Tiếng Việt tường minh trên `CommentCreateRequest`, truyền lỗi từng trường `commentFieldErrors` (`Map<String, String>`) qua FlashAttribute trong `PublicCommentController`, và gắn `.is-invalid`, `th:aria-invalid`, `<small class="field-error">` cho `authorName`, `authorEmail`, `content` trên `templates/public/article_detail.html` (sẵn sàng cho Task `7.3`).
  - Bổ sung test trong `PublicArticleControllerTest` (`12/12`), `AdminMediaApiControllerTest` (`6/6`), `PublicCommentControllerTest` (`5/5`); xuất báo cáo kiểm toán đầy đủ tại `.md/ScanPhase2.md` và chốt `[DONE]` Task `6.2`.
- **Kiểm tra thực tế:**
  - Toàn bộ **39 lớp test (`225/225` test case)** chạy sạch với `clean test -Dtest=!MootCourtClubApplicationTests` pass 100% (`BUILD SUCCESS`).
  - Chính thức đóng băng HTML thô để Dev Frontend triển khai Giai đoạn 7 (Pha B).


### 2026-11-30 — [LEAD] Khắc phục lỗi Connection Reset khi upload ảnh lớn (9–10MB+) & Thiết lập Bảo vệ 2 tầng + Tài liệu `before startup.txt`
- **Vấn đề / Nguyên nhân phát hiện:**
  - Khi tải ảnh > `5MB` một chút (`5.x MB` – `7MB`), Spring kịp ném `MaxUploadSizeExceededException` và trả lỗi `E009` bình thường. Nhưng khi tải ảnh `9MB`–`10MB+`, trình duyệt treo vài giây rồi gặp `ERR_CONNECTION_RESET`.
  - Nguyên nhân gốc: Tomcat nhúng có ngưỡng mặc định `server.tomcat.max-swallow-size = 2MB` và `application.properties` trước đó đặt `spring.servlet.multipart.max-request-size=10MB`. Khi file vượt `5MB` và Spring dừng xử lý để trả response lỗi sớm, phần byte trình duyệt còn đang đẩy dở vượt quá `2MB` nên Tomcat chủ động cắt ngang socket TCP (`RST`) trước khi trình duyệt kịp nhận phản hồi `E009`. Đồng thời cả 2 form upload (`media_list.html` và Modal ở `article_form.html`) chưa kiểm tra dung lượng ở trình duyệt, và Quill Editor có thể nhận ảnh kéo-thả/dán dạng `data:image/` Base64 làm phình payload form.
- **Thay đổi thực hiện:**
  - **Tầng 1 (Client-side):**
    - `static/js/main.js`: Thêm tiện ích dùng chung `window.MootCourtClient` (`validateImageInput`, `applyFileValidationFeedback`, `hardenQuillAgainstRawImages`), tự động gắn cho `form.js-image-upload-form` kiểm tra file rỗng, `> 5MB` (`data-max-size-bytes="5242880"`), đuôi & MIME (`.jpg`, `.jpeg`, `.png`, `.webp`) ngay ở sự kiện `change` và `submit` (đọc thông báo từ `data-msg-*`, 0 chuỗi tiếng Việt hardcode trong JS).
    - `templates/admin/media_list.html`: Gắn `class="js-image-upload-form"`, thuộc tính `data-*` và `<small id="media-file-error" class="field-error is-hidden">`.
    - `templates/admin/article_form.html` & `static/js/admin-article-form.js`: Áp dụng cùng bộ `data-*` cho `#modal-media-file` và chặn ngay trong `handleQuickUpload()` + `change` trước khi gọi `fetch("/api/admin/media/upload")`.
    - `static/js/admin-article-form.js` & `static/js/admin-settings-form.js`: Kích hoạt `hardenQuillAgainstRawImages(quill)` chặn kéo-thả file ảnh thô và loại bỏ `<img src="data:...">` khi dán vào Quill Editor.
  - **Tầng 2 (Server-side):**
    - `src/main/resources/application.properties`: Giữ nguyên `spring.servlet.multipart.max-file-size=5MB`, nới `spring.servlet.multipart.max-request-size=20MB` và bổ sung `server.tomcat.max-swallow-size=20MB` để các request `5MB`–`20MB` lọt qua client vẫn được Tomcat nuốt trọn stream và `GlobalViewExceptionHandler` / `GlobalApiExceptionHandler` trả về thông báo `E009` tử tế thay vì ngắt kết nối.
  - **Vận hành & Tài liệu:**
    - Đưa `repomix-output.*` vào `.gitignore` và gỡ theo dõi `repomix-output.xml` khỏi Git index (`git rm --cached`).
    - Soạn tài liệu `before startup.txt` gồm 5 mục (Cài đặt & kết nối DB, Deploy VPS Nginx/Systemd/HTTPS, Lưu ý VPS & upload ảnh với `client_max_body_size 20M;`, Hướng dẫn sử dụng Public/Admin, Ma trận Test Case `[DEV ONLY]`).
- **Kiểm tra thực tế:**
  - Bổ sung test `MaxUploadSizeExceededException` (`E009`) và kiểm tra `data-max-size-bytes="5242880"` trong `AdminMediaControllerTest` (`3/3`) và `AdminMediaApiControllerTest` (`7/7`).
  - Quét toàn bộ `static/js/*.js`: **0** ký tự non-ASCII / tiếng Việt hardcode.
  - Chạy sạch toàn bộ suite `.\mvnw.cmd -B clean test "-Dtest=!MootCourtClubApplicationTests"`: **39 lớp / 227/227 test case pass 100%** (`BUILD SUCCESS`).

### 2026-12-01 — [UI] Pha A lượt 2: 5 màn hình quản trị `ui-prototype/admin/`
- **Thay đổi thực hiện:**
  - Trước đó đã merge `origin/main` (`71bc2bf`) vào `feat/ui-prototype` và đồng bộ `NOTES-PHA-B.md` với code trên `main`.
  - Tạo `admin/admin_layout.html`, `login.html`, `dashboard.html`, `article_list.html`, `article_form.html`; tên trường, `id`, action và chữ theo template trong `templates/admin/`.
  - Component mới trong `css/components/`: `admin-shell`, `confirm-dialog`, `auth`, `stat-card`, `data-table`, `toolbar`, `editor`, `media-picker`.
  - Sửa phần dùng chung: `buttons.css` (`.btn--danger`, `.btn--compact`), `forms.css` (`.field-error`, `.is-invalid`, `.is-hidden`, `.required-mark`, `.form-error-summary`, `.check`).
  - `js/admin.js` (menu thu gọn, hộp xác nhận) chuyển được sang Pha B; `js/admin-prototype.js` (chặn gửi form, dựng Quill và modal ảnh) chỉ dùng cho bản tĩnh.
  - Bổ sung mục "Khu vực quản trị" (A1–A10) trong `NOTES-PHA-B.md`.
- **Quyết định đã chốt:** hộp xác nhận tự dựng bằng `<dialog>`, dự phòng bằng `confirm` của trình duyệt, tuyệt đối không xóa khi chưa hỏi; bảng trên khung hẹp xếp thành thẻ; nhãn trạng thái tô màu (chờ đồng ý `th:classappend`); giữ chữ và cột theo template, đề xuất đổi để Lead quyết; chỉ làm 5 màn hình, component đủ dùng cho các trang admin còn lại.
- **Chuẩn bị Pha B:**
  - Gộp `admin.js` vào `main.js` hiện có, không chép đè; thay phần gọi `window.confirm` (P22, A8). Bản tĩnh tải `admin.js` trước `main.js` để hỏi xác nhận chạy trước trạng thái đang gửi.
  - Nút xóa cần `disabled data-needs-confirm`; layout cần `<dialog id="confirm-dialog">` và dòng `.confirm-notice`. "Xuất bản", "Ẩn", "Chuyển nháp", "Đăng xuất" chưa bị khóa khi không có JavaScript (chờ Lead).
  - Bảng cần `.data-table-wrap`, `data-label` cho từng `<td>` và `role` cho bảng, nhóm hàng, hàng, ô.
  - Danh sách bài viết khi đủ rộng đặt hàng nút dưới từng bài (`.data-table--actions-below`).
  - Lưới ảnh trong modal được tạo bằng JS, không có class: CSS bám theo `article > img, p, button` (A7).
  - Các trang admin tĩnh được ghép từ khung `admin_layout.html` bằng script trong `_refs/tools/` (không commit): sửa khung thì phải sửa cả các trang còn lại.
- **Bài học kỹ thuật (lỗi tự phát hiện và cách khắc phục):**
  - Khi JavaScript không chạy thì `confirm` cũng không chạy → khóa nút xóa sẵn trong HTML, chỉ mở sau khi đã gắn xong hộp xác nhận.
  - Gọi `requestSubmit` ngay trong sự kiện `submit` bị trình duyệt bỏ qua (đường dự phòng khi `showModal` lỗi) → hoãn bằng `setTimeout`.
  - `confirm` ném lỗi thì form vẫn gửi → đặt `preventDefault` trong `finally` khi chưa được đồng ý.
  - Sự kiện `close` của lần hủy trước đến muộn (tab chưa vẽ khung hình) làm mất yêu cầu mới, nút đồng ý vô tác dụng → bỏ qua khi `dialog.open`.
  - `th:class` ghi đè toàn bộ class (`#thumbnail-preview`) → viết kiểu qua thẻ bọc.
  - Quy tắc chung `p { max-width }` làm `.btn-row` và đoạn văn trong Quill bị bó hẹp → đặt `max-width: none`.
  - Bảng 9 cột với nút xếp chồng làm dòng quá cao → đưa ô thao tác xuống hàng riêng.
  - Playwright treo khi tab nằm nền (không có khung hình), ảnh chụp modal bị mờ → gọi `page.bringToFront()` và đặt thời gian chờ mặc định.
- **Kiểm tra:** Playwright (Chromium, server tĩnh cục bộ) ở 375/768/1280 cho 5 trang chính và 8 bản phụ: tràn ngang, chữ ≥ 16px, vùng bấm ≥ 44px, tương phản, lỗi console, CSS/JS inline đạt, trừ bản dữ liệu xấu của trang soạn bài (ảnh hỏng cố ý, hai thẻ `h1` do nội dung bài). Hộp xác nhận đã thử Hủy, Esc, bấm nền, Enter, đồng ý, ba đường dự phòng, tắt JavaScript và chặn `admin.js` (không có yêu cầu POST). 11 trang public kiểm lại, chỉ báo nhầm ô honeypot ẩn. Người dùng xác nhận kết quả ổn. Chưa thử điện thoại thật, trình duyệt khác, trình đọc màn hình, backend và mở bằng `file://`.

### 2026-12-01 — [UI] Đối chiếu trang public với SRS và sửa chỗ lệch
- **Thay đổi thực hiện:**
  - Trước đó: thêm `ui-prototype/index.html` (mục lục bản mẫu), ghi mục "Header chờ BA chốt" (H1, H2) trong `NOTES-PHA-B.md`, mở PR #3 vào `main`.
  - Menu header và footer ghi "Giới thiệu" thay cho "Về chúng tôi" (EI-01); tên trang giữ "Về chúng tôi" (FR-01.02).
  - Mục Facebook ở footer thành link mở tab mới (FR-01.01), trước đó trỏ về trang liên hệ.
  - `achievements.html`: nhóm theo năm, mỗi năm một lưới thẻ ảnh 16:9 dùng lại `.card`; mọi mục có ảnh (FR-01.04, EI-02). `timeline.css` bỏ kiểu `.achievement`.
  - `article_detail.html`: 4 bài liên quan cùng danh mục (FR-02.04); honeypot đổi tên thành `honeypot`.
  - `home.html`: đồng bộ ngày của 2 bài mẫu.
- **Quyết định đã chốt:** trang Thành tựu giữ nhóm theo năm (TeamPlan yêu cầu dòng thời gian) và dùng lưới thẻ (EI-02). Chưa thêm mạng xã hội khác (B8) và tên tác giả (P19) vì chưa có dữ liệu, chờ Lead.
- **Chuẩn bị Pha B:** thành tựu nhóm theo năm cần Dev Public đồng ý (B7); `footer.html` trên `main` chưa có liên hệ và mạng xã hội (P23).
- **Bài học kỹ thuật (lỗi tự phát hiện và cách khắc phục):**
  - Dựng trang theo câu lệnh mà không đối chiếu SRS làm sót yêu cầu (nhãn menu, link mạng xã hội, ảnh thành tựu, bài liên quan cùng danh mục) → đối chiếu từng FR trước khi dựng trang.
  - Dữ liệu mẫu cũng phải đúng quy tắc nghiệp vụ (cùng danh mục, ngày giống nhau giữa các trang).
  - Bash trong công cụ làm mất một dấu `\` trong heredoc → viết script bằng công cụ ghi file.
- **Kiểm tra:** Playwright (Chromium, server tĩnh cục bộ) ở 375 và 1280 cho 13 trang (mục lục, 11 trang public, bản dữ liệu xấu của trang thành tựu): không tràn ngang, chữ ≥ 16px, vùng bấm, tương phản, console và link đạt (bỏ qua ô honeypot ẩn). Đã kiểm menu 6 mục, link Facebook, 5 thẻ thành tựu 16:9, bài liên quan, giới hạn form bình luận, thông báo "Đã sao chép liên kết". Chưa thử điện thoại thật, trình duyệt khác và backend.


### 2026-12-01 — [LEAD] Task 8.1 (`prepareUIPhaseB`): Bổ sung Model & Hiển thị Portal Public cho Pha B (`B4`, `B7`, `P9`, `P15`)
- **Thay đổi thực hiện (Additive 100%, không phá hợp đồng/test cũ):**
  - `src/main/java/com/mootcourtclub/web/dto/portal/ExecutiveMemberResponse.java` & `src/main/java/com/mootcourtclub/web/service/portal/ClubInfoService.java`: Bổ sung trường `initials` (`B4` — lấy chữ cái đầu của từ đầu và từ cuối theo locale `vi-VN`, ví dụ `"Đặng Quang Huy"` → `"ĐH"`).
  - `src/main/java/com/mootcourtclub/web/dto/portal/AchievementYearGroupResponse.java` *(tạo mới)* & `src/main/java/com/mootcourtclub/web/controller/view/portal/PublicClubController.java`: Nhóm thành tựu theo năm giữ nguyên thứ tự giảm dần qua `achievementGroups` (`B7`), vẫn truyền song song `achievements` phẳng cũ để 100% test/template hiện tại tương thích.
  - `src/main/java/com/mootcourtclub/web/controller/view/portal/PortalLayoutModelAdvice.java` & `src/main/resources/templates/fragments/header.html`: Tự động xác định `activeMenu` (`home`, `about`, `members`, `achievements`, `articles`, `contact`) để gắn `aria-current="page"` (`P9`).
  - `src/main/java/com/mootcourtclub/web/controller/view/portal/PublicArticleController.java` & `src/main/resources/templates/fragments/header.html`: Thêm cờ `hideHeaderFlash = true` tại trang chi tiết bài viết để tránh hiển thị lặp thông báo `SUCCESS_MESSAGE` / `ERROR_MESSAGE` ở cả header lẫn khu vực `#comments` (`P15`).
  - Cập nhật & bổ sung test tại `ClubInfoServiceTest.java`, `PublicClubControllerTest.java`, `PublicArticleControllerTest.java`, `FragmentTemplateTest.java`.
- **Kiểm tra thực tế:**
  - Chạy sạch toàn bộ suite `.\mvnw.cmd -B clean test "-Dtest=!MootCourtClubApplicationTests"`: **39 lớp / 229/229 test case pass 100%** (`BUILD SUCCESS`, `19.358 s`).


### 2026-12-01 — [LEAD] Task 8.2 (`prepareUIPhaseB`): Sửa lỗi Quill Editor & Nhãn tiếp cận (`E1`, `E2`, `A9`, `A10`)
- **Thay đổi thực hiện:**
  - `src/main/java/com/mootcourtclub/web/util/HtmlSanitizerUtil.java`:
    - Trước khi chạy `Jsoup.clean(...)` qua `QUILL_SAFELIST`, bổ sung `normalizeQuillRawHtml(...)` chuyển đổi danh sách chấm Quill 2 (`<ol><li data-list="bullet">`) và danh sách trộn về `<ul>`/`<ol>` chuẩn HTML, bỏ `<span class="ql-ui">` rỗng (`E2`) mà **vẫn giữ nguyên 100% lớp lọc XSS `Jsoup` phía sau**.
    - Chuẩn hóa khoảng trắng không ngắt `\u00A0` (`&nbsp;`) thành khoảng trắng thường trong các `TextNode` để tránh lỗi ngắt từ trên giao diện (`E1`).
  - `src/main/resources/static/js/main.js`, `admin-article-form.js`, `admin-settings-form.js`:
    - Mở rộng `window.MootCourtClient` với `loadQuillInitialHtml(quill, html)` dùng `quill.clipboard.convert(...)` + `quill.setContents(delta, "silent")` tránh nhảy con trỏ khi mở trang sửa (`A10`), và `enhanceQuillAccessibility(editorEl, quill)` gắn `role="textbox"`, `aria-multiline="true"`, `aria-labelledby`, `aria-label`/`title` cho thanh công cụ đọc từ `data-label-*` (0 chuỗi tiếng Việt hardcode trong `.js` — `A9`).
  - `src/main/resources/templates/admin/article_form.html` & `settings_form.html`: Thêm `id` nhãn liên kết (`article-content-label`, `settings-about-us-label`) và bộ thuộc tính `data-labelledby`, `data-label-*` trên `#quill-editor` và `#settings-quill-editor`.
  - Bổ sung test trong `src/test/java/com/mootcourtclub/web/util/HtmlSanitizerUtilTest.java`.
- **Kiểm tra thực tế:**
  - Quét toàn bộ `static/js/*.js`: **0** ký tự non-ASCII / tiếng Việt hardcode.
  - `HtmlSanitizerUtilTest`: **5/5** test pass.
  - Chạy sạch toàn bộ suite `.\mvnw.cmd -B clean test "-Dtest=!MootCourtClubApplicationTests"`: **39 lớp / 230/230 test case pass 100%** (`BUILD SUCCESS`, `19.692 s`).


### 2026-12-01 — [LEAD] Task 8.3 (`prepareUIPhaseB`): Chuẩn hóa nhanh khu vực Admin CMS & Trang 403 (`A3`, `A4`, `TC-AUTH-06`)
- **Thay đổi thực hiện:**
  - `src/main/resources/templates/error/403.html` *(tạo mới)*: Bổ sung trang lỗi `403 - Truy cập bị từ chối` bằng Tiếng Việt, độc lập null-safe tương tự `404.html`/`500.html` để xử lý thân thiện lỗi phân quyền hoặc hết hạn CSRF (`TC-AUTH-06`).
  - `src/main/resources/templates/admin/comment_list.html`: Đổi nhãn liên kết trỏ tới `/admin/articles/{id}/edit` từ `"Xem bài viết"` sang `"Sửa bài viết"` để tránh hiểu nhầm sang trang công khai (`A3`).
  - `src/main/resources/templates/admin/article_list.html`, `comment_list.html`, `banner_list.html`, `member_list.html`: Bổ sung `class="badge"` + `th:classappend` (`badge--success`, `badge--warning`, `badge--danger`, `badge--featured`) khớp 1-1 với `ui-prototype/css/components/badges.css` cho Pha B (`A4`) mà không làm thay đổi text hay cột bảng hiện tại.
  - Bổ sung assertion và test tại `AdminCommentControllerTest.java` và `FragmentTemplateTest.java` (`error403_shouldRenderWithVariablesAndFallbackSafely`).
- **Kiểm tra thực tế:**
  - `FragmentTemplateTest`: **7/7** test pass.
  - Chạy sạch toàn bộ suite `.\mvnw.cmd -B clean test "-Dtest=!MootCourtClubApplicationTests"`: **39 lớp / 231/231 test case pass 100%** (`BUILD SUCCESS`, `18.264 s`).


### 2026-12-01 — [LEAD] Task 8.4 (`prepareUIPhaseB`): Đồng bộ Quy ước nhóm & Dữ liệu mẫu (`D1`, `D4`, `L2`, `L3`, `L5`, `L6`)
- **Thay đổi thực hiện:**
  - `.agent/Rule.md`: Cập nhật tên 3 lớp hằng số phân vùng (`CommonConstants.java`, `AdminConstants.java`, `PortalConstants.java`) + 3 file `messages*.properties` (`L3`), và mở rộng danh sách file hợp lệ cho phép commit gồm `ui-prototype/`, `.md/`, `before startup.txt`, `preparePhaseB_REPORT.md` (`L2`, `L6`).
  - `.agent/TeamPlan.md`: Đồng bộ quy tắc Pha B cho Dev Frontend (được phép thêm thẻ bọc/icon/`data-*`/`aria-*`, **bắt buộc gộp** vào `static/js/main.js` hiện có để giữ `window.MootCourtClient`, giữ nguyên `th:*`/`name`/`th:action`/CSRF/Quill/upload guards, chuẩn hóa định dạng commit `type(scope): mô tả` — `L2`, `L5`).
  - `DATABASE/DATABASE.sql`: Sửa `mime_type` của 2 tệp mẫu `.svg` trong `media_files` từ `'image/png'` sang `'image/svg+xml'` (`D4`) và loại bỏ thẻ `<h2>Về chúng tôi</h2>` mở đầu trong `about_us_html` để tránh lặp tiêu đề trang `<h1>` (`D1`). Giữ nguyên toàn bộ schema bảng và giữ `[Tên Trường Đại học]` chờ điền tên trường chính thức (`D5`).
- **Kiểm tra thực tế:**
  - Không thay đổi mã Java/HTML/JS ở bước này; bộ kiểm thử giữ nguyên trạng thái sạch **231/231** pass (`task-1492`), sẽ chạy kiểm chứng sạch toàn hệ thống ở **Task 8.5**.


### 2026-12-01 — [LEAD] Task 8.5 (`prepareUIPhaseB`): Kiểm thử tổng thể, Xuất `preparePhaseB_REPORT.md` & Chốt sẵn sàng Pha B
- **Thay đổi thực hiện:**
  - Tạo mới báo cáo bàn giao chi tiết `preparePhaseB_REPORT.md` tại gốc dự án để gửi Dev Frontend (chốt `B4`, `B6`, `B7`, `B8`, `P6`, `P9`, `P15`, `P19`, `P23`, `Header`, `E1/E2`, `A3/A4/A6/A9/A10`, `D1–D5` và hướng dẫn giữ nguyên `window.MootCourtClient` khi gộp `main.js`).
  - Đánh dấu `[x] [DONE]` cho toàn bộ **Task `8.1`–`8.5`** trong `.agent/WorkList.md`.
- **Tổng hợp toàn bộ các file đã tác động trong Task 8 (`8.1`–`8.5`):**
  - *Tài liệu & CSDL:* `.agent/WorkList.md`, `.agent/Learning.md`, `.agent/Rule.md`, `.agent/TeamPlan.md`, `DATABASE/DATABASE.sql`, `preparePhaseB_REPORT.md`.
  - *Java Backend:* `ExecutiveMemberResponse.java`, `AchievementYearGroupResponse.java` *(mới)*, `ClubInfoService.java`, `PublicClubController.java`, `PortalLayoutModelAdvice.java`, `PublicArticleController.java`, `HtmlSanitizerUtil.java`.
  - *Templates & Static JS:* `templates/fragments/header.html`, `templates/error/403.html` *(mới)*, `templates/admin/article_form.html`, `settings_form.html`, `comment_list.html`, `article_list.html`, `banner_list.html`, `member_list.html`, `static/js/main.js`, `admin-article-form.js`, `admin-settings-form.js`.
  - *Tests:* `ClubInfoServiceTest.java`, `PublicClubControllerTest.java`, `PublicArticleControllerTest.java`, `AdminCommentControllerTest.java`, `FragmentTemplateTest.java`, `HtmlSanitizerUtilTest.java`.
- **Kiểm tra thực tế:**
  - Quét toàn bộ `static/js/*.js`: **0** ký tự non-ASCII / tiếng Việt hardcode.
  - Quét toàn bộ `templates/**/*.html`: **0** CSS/JS inline (`style=`, `onclick=`, `onchange=`, `onsubmit=`, `javascript:`).
  - Chạy sạch toàn bộ suite `.\mvnw.cmd -B clean test "-Dtest=!MootCourtClubApplicationTests"`: **39 lớp / 231/231 test case pass 100%** (`BUILD SUCCESS`, `18.269 s`).


### 2026-12-01 — [UI] Pha B, Task 7.1 (trừ header): Design system, `main.js`, Layout & Footer public
- **Thay đổi thực hiện** (nhánh `feat/ui-integration`, tách từ `main` tại `deb92af`):
  - Chép `variables.css`, `base.css`, 27 component và `logo-mark.svg` từ `ui-prototype/` sang `static/`; giữ nguyên `global.css`.
  - Thêm `static/css/transition.css` (tạm): lề trái phải cho header cũ và trang chưa có khung; xóa khi xong header, Task 7.2 và 7.3.
  - Gộp `static/js/main.js`, không chép đè: giữ kiểm tra ảnh, các hàm Quill, `window.MootCourtClient`, chống bấm đúp, `.js-copy-btn`; thêm menu thu gọn (public và admin), modal, toast, trạng thái đang gửi, hộp xác nhận `<dialog>` dự phòng bằng `confirm`; chỉ thay phần thân `bindConfirmAndSubmitGuard`.
  - `public_layout.html`: font Be Vietnam Pro, biểu tượng tab, 18 component public, link bỏ qua, phần tử `.toast`.
  - `footer.html`: khối nhận diện và liên hệ lấy từ `clubInfo` (an toàn khi `null`, ẩn mục trống), chỉ Facebook, đổi chữ "Giới thiệu".
  - Cập nhật `ui-prototype/NOTES-PHA-B.md` theo `preparePhaseB_REPORT.md` và code.
- **Quyết định đã chốt:** header làm sau theo Lead nên Task 7.1 chưa đánh `[DONE]`; admin và trang lỗi chưa nạp CSS mới (Task 7.4); nối nút sao chép với toast ở Task 7.3.
- **Chạy ứng dụng trên máy:**
  - Dự án Neon riêng `moot-court-dev` (Singapore, PostgreSQL 18), đã nạp `DATABASE/DATABASE.sql`; cấu hình ở `application-local.properties` (Git bỏ qua), dùng pooler host kèm `sslmode=require`.
  - Java trên PATH là 1.8, cần đặt `JAVA_HOME` trước: `$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"; .\mvnw.cmd spring-boot:run`.
- **Bài học kỹ thuật (lỗi tự phát hiện và cách khắc phục):**
  - Báo cáo bàn giao ghi đã xử lý nhưng code mới xong một phần (`B4`, `L2`, `L3`, `L6`) → đối chiếu code rồi mới ghi [Xong].
  - Hộp xác nhận: lần gửi đã đồng ý bỏ qua câu hỏi nhưng vẫn phải đi tiếp tới phần khóa nút; đăng ký hỏi xác nhận trước trạng thái đang gửi.
  - Khóa nút ngay trong sự kiện `submit` có thể làm mất `name`/`value` của nút gửi → khóa trễ bằng `setTimeout`.
  - CSS tạm chỉ dùng `--gutter` thì lệch mép footer trên màn rộng → `max(var(--gutter), calc((100% - var(--container-max)) / 2))`.
  - Dùng `body > main:not(:has(.container))` để CSS tạm tự hết tác dụng khi trang đã có khung.
  - Muốn xem template thật khi chưa có cơ sở dữ liệu: viết test `@WebMvcTest` tạm, giả lập Service, ghi HTML ra `target/`, xóa test sau khi kiểm.
  - Ảnh chụp toàn trang của Playwright bị cắt đúng phần thanh cuộn, nhìn như mất lề phải → đo bằng DOM, không kết luận từ ảnh.
  - Ghi thông tin kết nối: kiểm `git check-ignore` trước khi ghi mật khẩu, không in ra màn hình, xóa file tạm.
- **Kiểm tra:**
  - `.\mvnw.cmd -B clean test "-Dtest=!MootCourtClubApplicationTests"`: **231/231** test pass.
  - Template render với dữ liệu mẫu (10 bản ở 375/768/1280): không tràn ngang, chữ ≥ 16px, tương phản đạt, không lỗi console; `main.js` đạt 27 tình huống. Header cũ và trang chưa làm giao diện còn vùng bấm nhỏ hơn 44px.
  - Ứng dụng thật với Neon: trang chủ, giới thiệu, tin tức, liên hệ ở 375 và 1280 trả về 200, không lỗi console, log máy chủ không có cảnh báo. Người dùng xác nhận ổn.
  - Chưa thử: khu vực admin trên ứng dụng thật, điện thoại thật, trình duyệt khác.


### 2026-12-01 — [UI] Pha B, Task 7.2: Trang chủ và 4 trang giới thiệu
- **Thay đổi thực hiện:**
  - `public/home.html`, `about.html`, `members.html`, `achievements.html`, `contact.html`: thêm khung, class và component; giữ nguyên `th:*` có sẵn.
  - `achievements.html` đổi vòng lặp phẳng sang `achievementGroups`; `members.html` in `initials` khi thiếu ảnh.
  - CSS: viết lại `hero.css` cho một danh sách banner (banner đầu hiển thị lớn), `base.css` (token nền tối cho banner đầu), `cards.css`, `contact.css`, `empty-state.css`.
  - Chép 9 ảnh trung tính sang `static/images/placeholders/` (D3).
- **Bài học kỹ thuật (lỗi tự phát hiện và cách khắc phục):**
  - Template in một danh sách banner còn bản tĩnh tách hai khối → chọn banner lớn bằng `:first-child` trong CSS, không sửa `th:each`.
  - Chỉ có một banner nhỏ thì ở desktop chỉ chiếm 1/4 hàng, nhìn như vỡ → cho nằm ngang cả hàng bằng `:nth-child(2):last-child`.
  - Card của template có thêm link danh mục ngoài link tiêu đề → link danh mục cần `position: relative; z-index: 1` và vùng bấm 44px để không bị lớp phủ của card che.
  - Chạy app riêng ở cổng 8081 với `--spring.thymeleaf.cache=false`, trỏ templates và static vào `src/`: sửa giao diện thấy ngay, không đụng bản đang chạy ở 8080. Không chạy `mvnw clean` khi bản kia còn chạy.
  - Trạng thái trống và dữ liệu dài: test `@WebMvcTest` tạm ghi HTML ra `target/render/`, Playwright dùng `page.route` để mở kèm CSS thật; không phải ghi vào cơ sở dữ liệu.
  - Render dữ liệu hai trang bình luận lộ lỗi có sẵn ở `article_detail.html` (`NOTES-PHA-B.md` mục Q1, chưa sửa).
- **Kiểm tra:** Playwright ở 375 và 1280 trên ứng dụng thật (Neon) cho 5 trang, thêm 768 cho trang chủ, và 10 bản trống/dữ liệu dài: không tràn ngang, chữ ≥ 16px, vùng bấm ≥ 44px, tương phản đạt, không lỗi console (không tính header cũ). `.\mvnw.cmd -B test "-Dtest=!MootCourtClubApplicationTests"`: **231/231** pass. Chưa thử điện thoại thật và trình duyệt khác.

### 2026-12-01 — [UI] Pha B, Task 7.3: Tin tức, chi tiết bài viết, bình luận
- **Thay đổi thực hiện:**
  - `public/article_list.html`, `article_detail.html`: thanh lọc, chip, lưới thẻ, phân trang, cột đọc, chia sẻ, bình luận, bài liên quan.
  - Thêm link "Quay lại danh sách tin tức" khi không có kết quả (FR-02.03).
  - `static/js/main.js`: sao chép thành công thì hiện toast, thất bại thì báo cạnh nút.
  - `transition.css` chỉ còn lề cho header cũ.
- **Bài học kỹ thuật (lỗi tự phát hiện và cách khắc phục):**
  - Test đòi đúng `class="is-invalid"` nên ô nhập bình luận không gắn lớp tĩnh → tạo kiểu bằng `.comment-form .field > input, textarea`.
  - `global.css` còn viền ngoài cho `.is-invalid`, chồng lên viền của `forms.css` → bỏ viền ngoài khi không focus.
  - Breadcrumb của template dùng `<ul>` và có mục rỗng khi bài thiếu danh mục → kiểu cho cả `ol`, `ul`, ẩn mục không có phần tử con.
  - Dấu "·" giữa ngày và lượt xem đứng đầu dòng khi xuống dòng → gắn vào sau ngày.
  - Chặn request trong Playwright để xem trạng thái "đang gửi": trả `204` thì trang đứng yên; `abort` làm chuyển sang trang lỗi.
- **Kiểm tra:** Playwright ở 375 và 1280 trên ứng dụng thật cho danh sách, danh mục, thẻ, không có kết quả, hai bài viết, và 5 bản trống/dữ liệu dài: đạt các phép đo (không tính header cũ). Đã thử sao chép (thành công, thất bại, đóng toast), lỗi từng trường từ máy chủ, trạng thái đang gửi, gửi một bình luận `[TEST]` thành công (xóa ở Task 7.4). **231/231** test pass.

### 2026-12-01 — [UI] Pha B, Task 7.4: Khu vực quản trị và trang lỗi
- **Thay đổi thực hiện:**
  - `fragments/admin_layout.html`: khung có thanh trên, menu bên, flash, hộp xác nhận, dòng nhắc; nạp design system sau `quill.snow.css`.
  - 15 template trong `templates/admin/` và `error/403.html`, `404.html`, `500.html`: thêm khung, class, `data-label`, `role`, `data-submit-state`; nút Xóa có `disabled data-needs-confirm`.
  - `static/js/main.js`: thêm `initAdminCurrentPage` đánh dấu mục menu đang mở.
  - CSS: `data-table.css`, `forms.css`, `editor.css`, `toolbar.css`, `media-picker.css`, `error-page.css`.
- **Quyết định đã chốt:** chỉ khóa nút Xóa khi chưa có JavaScript; chữ, cột và màu nhãn giữ như template.
- **Bài học kỹ thuật (lỗi tự phát hiện và cách khắc phục):**
  - Bảng 8–9 cột ở 1280 làm nhãn trạng thái và email bị bẻ giữa chữ → nhãn `white-space: nowrap`, bảng bình luận và thành viên đưa nút xuống hàng riêng với bề rộng cột riêng.
  - Ô có nhiều phần tử trong bảng dạng thẻ bị lưới xếp sang cột nhãn → bọc `.cell-stack`.
  - Hàng chuyển trang của modal ảnh bị xuống dòng trên điện thoại → thu khe và đệm.
  - Script `node -e` trong Bash làm mất dấu `\` khiến regex chèn nhầm đầu file `NOTES-PHA-B.md` → viết script ra file rồi chạy, kiểm lại diff trước khi commit.
  - `page.route` giữ request bằng một lời hứa rồi gọi `evaluate` thì treo → trả `204` hoặc theo dõi bằng `MutationObserver`.
  - Kiểm mọi `th:*`, `name`, `data-*` còn nguyên bằng script so với bản gốc trong git.
- **Kiểm tra:**
  - Playwright ở 375 và 1280 trên ứng dụng thật (Neon) cho mọi trang quản trị, đăng nhập, 403, 404; 500 và trạng thái trống, dữ liệu dài, phân trang bằng test render tạm: đạt các phép đo.
  - Đã thử: menu điện thoại, hộp xác nhận (Hủy, Esc, bấm nền, Enter, đồng ý), tắt JavaScript, lỗi từng trường (bài viết, danh mục, banner, mật khẩu), tải ảnh (sai loại, quá 5MB, hợp lệ), sao chép đường dẫn, Quill danh sách chấm lưu rồi mở lại, duyệt bình luận, đăng xuất.
  - Dữ liệu thử có tiền tố `[TEST]` đã xóa hết (bình luận, bài viết, danh mục, thẻ, thành viên, thành tựu, 2 ảnh); không lưu trang Cài đặt, không đổi mật khẩu.
  - **231/231** test pass. Chưa thử điện thoại thật, trình duyệt khác, trình đọc màn hình.

### 2026-12-01 — [UI] Pha B, Task 7.5 (phần Frontend): Lazy loading và hồi quy responsive
- **Thay đổi thực hiện:** thêm `loading="lazy"` cho ảnh trong lưới tin, thành tựu, thành viên và ảnh trong bảng quản trị (thư viện ảnh và modal đã có sẵn); banner và ảnh bìa vẫn tải ngay (QA-05).
- **Kiểm tra:**
  - Playwright (Chromium) ở 360, 390, 430, 768, 1024, 1280: 11 trang public, 17 trang quản trị, 2 trạng thái đăng nhập, 404, 23 bản render trống/dữ liệu dài; menu, hộp xác nhận, modal ảnh ở 360, 430, 768, 1023. Không tràn ngang, chữ ≥ 16px, vùng bấm ≥ 44px, tương phản đạt (không tính header public chưa làm). Lỗi console chỉ có mã 404 của chính trang 404 và ảnh hỏng cố ý trong dữ liệu thử.
  - Cuộn trang ở 375 và 1280: ảnh lazy tải đủ.
  - `.\mvnw.cmd -B test "-Dtest=!MootCourtClubApplicationTests"`: **231/231** test pass.
  - Phần của Lead (TTFB, thời gian tải, đóng gói, HTTPS) chưa làm nên Task 7.5 chưa đánh `[DONE]`.
  - Chưa thử điện thoại thật, Firefox, Safari.

### 2026-12-01 — [UI] Pha B: Hero dự phòng trang chủ (P2) và sửa ghi chú
- **Thay đổi thực hiện:**
  - `public/home.html`, `hero.css`: không có banner đang bật thì hiện hero chữ từ `clubInfo` (tên và giới thiệu ngắn); `clubInfo` null hoặc thiếu tên thì giữ câu báo trống. Khối `th:if` cũ giữ nguyên, chỉ bọc thêm điều kiện ở thẻ ngoài.
  - `footer.css`: đoạn giới thiệu trong footer xuống dòng được với chuỗi dài không khoảng trắng.
  - `NOTES-PHA-B.md`: bổ sung các chi tiết bị rơi khi viết lại và sửa P2 (Lead đã cho phép làm hero dự phòng).
- **Bài học kỹ thuật (lỗi tự phát hiện và cách khắc phục):**
  - Viết lại một dòng ghi chú theo trạng thái mới đã làm rơi quyết định cũ, khiến P2 thành câu hỏi sai gửi Lead → đối chiếu dòng cũ trước khi viết lại; sửa `.md` bằng công cụ Edit rồi kiểm mã không mất, không lặp.
  - Phần tử lưới có `justify-items: start` không co theo `overflow-wrap: break-word` → dùng `overflow-wrap: anywhere`.
  - Bộ dữ liệu thử trước đó chưa đưa chuỗi dài vào giới thiệu ngắn nên lỗi footer lọt qua → mỗi trường đều cần thử chuỗi dài không khoảng trắng.
  - Đổi dữ liệu dùng chung để kiểm tra (tắt banner): ghi trạng thái trước, bật lại trong `finally`, chỉ bấm khi trạng thái khác mong muốn, rồi so lại toàn bộ bảng.
  - `pom.xml` có `spring-boot-devtools`: bản đang chạy có thể tự khởi động lại khi `target/classes` thay đổi, nên tránh chạy `mvnw` trong lúc đang đo trên ứng dụng thật.
- **Kiểm tra:** tắt cả 2 banner trên Neon dev, trang chủ hiện hero dự phòng, đạt các phép đo ở 360, 375, 768, 1024, 1280; bật lại, bảng banner giống hệt trước khi thử. Các nhánh `clubInfo` null, tên trống, thiếu giới thiệu, dữ liệu dài kiểm bằng test render tạm (đã xóa). **231/231** test pass.

### 2026-12-02 — [UI] Pha B: Header tạm 6 mục phẳng (Task 7.1 phần header)
- **Thay đổi thực hiện:**
  - `fragments/header.html`: thêm `.site-header`, logo, nút menu (`aria-expanded`, `aria-controls="site-menu"`), khung `.site-header__panel`, `.site-nav`, ô tìm kiếm kiểu `.search-form` (nhãn `.sr-only`), kiểu cho khối thông báo; đổi nhãn "Về chúng tôi" thành "Giới thiệu" (EI-01). Mọi `th:*`, `th:action`, `name="keyword"`, `role="search"` giữ nguyên.
  - `header.css`: ô tìm kiếm ở desktop rộng 14rem (đủ cho chữ gợi ý của template, vẫn co lại sát mốc 1200px).
  - Xóa `static/css/transition.css` và dòng link trong `public_layout.html`: file chỉ còn quy tắc cho header cũ.
  - Bản 2 tầng có dải menu navy theo ý khách để sau, chờ Lead (`NOTES-PHA-B.md` H3).
- **Quyết định đã chốt:** header tạm theo bản tĩnh, 6 mục phẳng, không menu con; `th:aria-current` giữ biểu thức cũ nên các trang con của Tin tức cũng đánh dấu "Tin tức".
- **Bài học kỹ thuật:**
  - `main.js` đã có sẵn `initNavToggle` và `placeSearch` từ Task 7.1 nên chỉ cần đúng tên class và `id` ở HTML, không sửa JS.
  - Chữ gợi ý của template ("Nhập từ khóa bài viết") dài hơn chữ của bản tĩnh nên bị cắt ở ô 11rem → nới ô thay vì đổi chữ.
  - Phép đo ở các task trước loại header cũ; sau khi làm header phải đo lại để vùng bấm của link và nút header cũng được tính.
- **Kiểm tra:** Playwright ở 375, 768, 1280 cho 11 trang public (đo cả header), thêm 360, 430, 1024, 1199, 1200. Menu: mở/đóng bằng nút, Esc trả focus về nút, bấm link thì đóng, nền `inert` và không cuộn khi mở, thứ tự Tab (ô tìm kiếm rồi 6 link), kéo qua 1200px tự đóng. Desktop: 6 mục một hàng, không nút menu. `aria-current` đúng cho 9 đường dẫn. Tìm kiếm từ header về `/tin-tuc?keyword=...` và giữ từ khóa. Tắt JavaScript: menu hiện sẵn dạng danh sách. Thông báo trong header (success, error, dài) kiểm bằng test render tạm (đã xóa). `FragmentTemplateTest` đạt. **231/231** test pass.

### 2026-12-02 — [UI] Pha B: Header 2 tầng với dải menu navy (Task 7.1 phần header)
- **Thay đổi thực hiện:**
  - `fragments/header.html`: mục Trang chủ thêm biểu tượng ngôi nhà (`<svg aria-hidden="true">`) và nhãn `.site-nav__label`. Mọi `th:*`, `th:aria-current`, `th:action`, `name="keyword"`, `role="search"` giữ nguyên.
  - `header.css`: từ 1024px, `.site-header__panel` thành `display: contents` để logo, ô tìm kiếm và menu cùng là phần tử của lưới `.site-header__inner`: hàng 1 logo và ô tìm kiếm, hàng 2 là dải menu navy-900 hết chiều ngang. Mục đang chọn nền navy-950 và vạch vàng 3px; hover nền navy-950; focus viền trắng nằm trong mục. Đường kẻ đôi cũ ẩn ở desktop. Dưới 1024px giữ hamburger.
  - `main.js`: `PUBLIC_DESKTOP_QUERY` đổi sang `64em`; `placeSearch` luôn đặt ô tìm kiếm trước menu để thứ tự Tab khớp thứ tự nhìn thấy.
  - `variables.css`: sửa chú thích mốc `75em`.
- **Quyết định đã chốt:** hạ mốc 2 tầng xuống 1024px vì dải menu có trọn chiều ngang; đã đo 6 mục vừa một hàng. Nút tìm kiếm giữ chữ "Tìm". Màu phẳng, không gradient, không menu con.
- **Bài học kỹ thuật:**
  - Dải nền hết chiều ngang trong `.container`: dùng `box-shadow: 0 0 0 100vmax` kèm `clip-path: inset(0 -100vmax)`, không dùng `100vw` (gây thanh cuộn ngang khi có thanh cuộn dọc).
  - Focus mặc định (`navy-700`) chìm trên nền navy → dùng viền trắng với `outline-offset` âm để dải không cắt mất.
  - Nhãn ẩn của mục chỉ có biểu tượng vẫn phải là chữ thật trong DOM (tên truy cập "Trang chủ"), và vẫn hiện chữ trong menu dọc trên điện thoại.
  - Khi đo thứ tự Tab, không bấm vào trang trước (tiêu điểm bắt đầu từ chỗ bấm) → tải trang rồi nhấn Tab từ đầu.
- **Kiểm tra:** Playwright trên ứng dụng thật (cổng 8081) cho 10 trang public ở 375, 768, 1023, 1024, 1280: đạt phép đo. 6 mục một hàng ở 1024, 1100, 1280, không tràn ngang. Thứ tự Tab, focus, hover, `aria-current`, tìm kiếm, menu điện thoại (mở, Esc, trả focus), kéo cỡ qua 1024px khi menu mở, tắt JavaScript đạt. **231/231** test pass. Chưa thử điện thoại thật, Firefox, Safari.

### 2026-12-02 — [UI] Pha B: Bỏ đường kẻ đôi phía trên tiêu đề trang
- **Thay đổi thực hiện:** xóa quy tắc `.page-title::before` trong `base.css` (đường kẻ đôi navy và vàng đồng trên tiêu đề). Quy tắc này dùng chung nên cũng bỏ ở các trang quản trị và trang lỗi 403, 404, 500. Breadcrumb giữ nguyên. Đường kẻ đôi ở footer và ở header trên điện thoại giữ nguyên.
- **Kiểm tra:** Playwright ở 375 và 1280 cho 8 trang public và trang 404 trên ứng dụng thật: `::before` của tiêu đề là `none`, breadcrumb còn, các phép đo đạt. **231/231** test pass.

### 2026-12-02 — [UI] Pha B: Bỏ vạch vàng đồng dưới mục menu đang chọn
- **Thay đổi thực hiện:** xóa quy tắc `.site-nav a[aria-current]::after` trong `header.css`. Mục đang chọn trên dải navy chỉ còn nền navy-950 và chữ đậm (mục mô tả "vạch vàng 3px" ở mục header 2 tầng phía trên là trạng thái trước thay đổi này). `position: relative` của `.site-nav a` giữ lại vì nhãn ẩn của mục Trang chủ cần.
- **Lưu ý:** navy-950 trên navy-900 chênh nhẹ (khoảng 1,1:1), nên dấu hiệu "trang hiện tại" chủ yếu dựa vào chữ đậm và `aria-current`; nếu khách thấy khó nhận ra thì cân nhắc thêm dấu hiệu khác.
- **Kiểm tra:** Playwright ở 375, 1024, 1280 cho 6 trang public: đạt các phép đo, mục đang chọn không còn `::after`. **231/231** test pass.

### 2026-12-02 — [UI] Pha B: Hero trang chủ dạng slider (FR-01.01)
- **Thay đổi thực hiện:**
  - `public/home.html`: danh sách banner chuyển thành `div.hero__slider` > `ul.hero__track` > `li.hero__slide[th:each]` kèm thanh điều khiển (nút Tạm dừng, chấm tròn, mũi tên trước/sau). Giữ nguyên `th:each`, `th:src`, `th:alt`, `th:text`, `th:href` và các `th:if`; không thêm `th:*`. Nhãn nút và chữ "Banner n / tổng" nằm ở `data-*` và `aria-label`.
  - `hero.css`: viết lại phần banner (bỏ banner đầu to và hàng banner nhỏ), giữ hero dự phòng. Ảnh phủ cả khối, lớp nền navy chuyển sắc (ngang trên desktop, dọc trên điện thoại), trượt ngang bằng `translateX` theo `data-index`, mũi tên tròn hai bên giữa ảnh từ 1024px, tắt JS thì hiện đủ banner xếp dọc.
  - `base.css`: token nền tối của banner đầu cũ (`.hero__list > li:first-child`) đổi thành `.hero__slider`.
  - `main.js`: thêm `initHeroSlider` (tự chuyển 6 giây, Tạm dừng, dừng khi hover hoặc focus, tắt khi giảm chuyển động, vuốt, phím ← →, `inert` ở slide ẩn, `aria-live` đổi `off`/`polite`, khớp cỡ tiêu đề). Mọi chữ đọc từ `data-*`.
- **Quyết định đã chốt:** tự chuyển 6 giây kèm nút Tạm dừng (WCAG 2.2.2); trượt ngang; lớp nền chuyển sắc (không phải nền phẳng); mũi tên tròn hai bên giữa ảnh trên desktop, thanh đáy trên điện thoại và tablet; tiêu đề tối đa 3 dòng, dài hơn thì giảm cỡ chữ qua 3 bậc rồi mới cắt.
- **Bài học kỹ thuật:**
  - Không viết CSS inline kể cả bằng JS: slide hiện tại đặt bằng `data-index` và CSS chọn theo thuộc tính (tối đa 5 slide), không gán `style` từ JS.
  - `.container` ở dự án này dùng `width: min(100% - 2 * var(--gutter), …)`, không có `padding`; đặt `width: 100%` đè lên làm chữ sát mép trái → chỉnh bề rộng bằng `width: min(100% - 8rem, …)` khi cần chừa chỗ cho mũi tên.
  - Slide ẩn vẫn phải nằm trong layout (không `display: none`) để đo số dòng tiêu đề; chặn focus và trình đọc màn hình bằng `inert`.
  - Khối đo tương phản tự động bỏ sót chữ trên ảnh/gradient; tính theo vị trí chữ và độ đậm lớp nền (ảnh trắng xấu nhất) cho tương phản tối thiểu 4,6:1.
  - Công cụ đo báo "wide" cho các slide ngoài khung nhìn; đó không phải lỗi.
  - (Bản đầu dùng nút mũi tên tròn trắng; đã thay bằng dải bấm ở mép, xem mục "Mũi tên slider" bên dưới.)
- **Kiểm tra:** Playwright ở 375, 768, 1024, 1280 (1600 cho vị trí): không tràn ngang; trang thật (2 banner) và test render tạm (1, 5 banner ảnh trắng với tiêu đề 60/120/200 ký tự và chuỗi dài không khoảng trắng, thiếu ảnh/phụ đề/liên kết, 0 banner, không tên CLB). Đã thử: tự chuyển đúng 6 giây, Trước/Sau và vòng lại, chấm tròn, nút Tạm dừng, dừng khi hover, phím ← →, vuốt (giả lập cảm ứng), giảm chuyển động, tắt JavaScript, `inert` và Tab chỉ qua slide hiện tại, đổi cỡ cửa sổ. **231/231** test pass. Chưa thử điện thoại thật, Firefox, Safari, trình đọc màn hình.

### 2026-12-02 — [UI] Pha B: Đổi tên trang about thành "Giới thiệu"
- **Thay đổi thực hiện:** `public/about.html` đổi tham số tiêu đề của `th:replace` (thẻ `<title>`), breadcrumb và `<h1>` thành "Giới thiệu"; `admin/settings_form.html` đổi mô tả và nhãn "Nội dung trang Giới thiệu"; sửa chú thích trong `prose.css` và các trang mẫu `ui-prototype/about.html`, `index.html`. Route `/ve-chung-toi` và mọi `th:*` khác giữ nguyên.
- **Quyết định đã chốt:** thống nhất "Giới thiệu" ở mọi nơi trên web (menu, footer, breadcrumb, tiêu đề). Nút ở trang chủ "Tìm hiểu thêm về chúng tôi" giữ vì là câu tự nhiên.
- **Bài học kỹ thuật:** trước khi đổi chữ hiển thị, tìm cả trong file messages, JavaScript và dữ liệu mẫu; lần này chữ chỉ nằm trong template và chú thích nên không phải báo Lead sửa Java hoặc SQL. `attrs.js` báo `th:replace` đổi vì chuỗi tiêu đề là tham số của nó, đúng chủ ý.
- **Kiểm tra:** `/ve-chung-toi` trả về `<title>Giới thiệu | Moot Court Club</title>`, breadcrumb và `<h1>` "Giới thiệu", mục menu đúng `aria-current`. Tìm lại "Về chúng tôi" trong `src/main/resources`: không còn. **231/231** test pass.

### 2026-12-02 — [UI] Pha B: Mũi tên slider thành dấu mảnh với dải bấm ở mép
- **Thay đổi thực hiện:**
  - `hero.css`: mũi tên chỉ còn dấu ‹ › mảnh (nét 1,5px, trắng mờ 80%), không ô nền. Vùng bấm là nút cao gần hết slide, rộng 44px, đặt sát mép trái và mép phải (chừa 4rem ở đáy cho thanh Tạm dừng và chấm tròn). Lớp tối mỏng ở mép (mờ dần lên và xuống) giữ dấu đủ tương phản trên ảnh sáng.
  - Hover hoặc focus: dấu rõ hơn (đậm và opaque); focus bàn phím có viền vàng đồng 3px nằm trong dải. Giữ `aria-label` "Banner trước"/"Banner sau".
  - Nội dung slide có từ 2 slide chừa 48px mỗi bên (`--hero-edge`), nên chữ, nút "Xem chi tiết" và link không nằm dưới dải; bỏ quy tắc chừa chỗ theo khoảng 1024-1320px.
  - `main.js`: vuốt nghe trên cả khung slider (không chỉ đường trượt) để vuốt được cả khi bắt đầu từ dải bấm; `touch-action: pan-y` đặt ở khung.
- **Quyết định đã chốt:** cùng một kiểu dải bấm ở mọi cỡ màn hình (bỏ mũi tên ở thanh đáy trên điện thoại và tablet).
- **Bài học kỹ thuật:**
  - Dấu mỏng không ô nền trên ảnh sáng dễ mất; thêm lớp tối mỏng ở mép (có mặt nạ mờ hai đầu để không lộ vạch cắt) thay vì tăng độ đậm cả lớp nền.
  - `touch-action` có hiệu lực cộng dồn từ các phần tử cha, nên đặt ở khung slider là đủ cho cả nút ở mép.
- **Kiểm tra:** Playwright ở 375, 768, 1024, 1280 (ảnh trắng xấu nhất): dải 44px, không đè chữ, nút hay thanh đáy, không tràn ngang; bấm ở đầu, giữa, cuối dải đều chuyển slide; hover và focus đổi độ rõ; `elementFromPoint` ở nút "Xem chi tiết" trả về chính nút; vuốt bắt đầu từ dải chuyển slide. Chưa đo lại tương phản dấu mũi tên bằng số, chưa thử điện thoại thật. **231/231** test pass.

### 2026-12-02 — [UI] Pha B: Mở rộng dải bấm của mũi tên slider gấp 2,5 lần
- **Thay đổi thực hiện:** `hero.css`: từ 768px dải bấm rộng 6,875rem (110px, gấp 2,5 lần 44px), nội dung slide chừa 7,125rem mỗi bên (`--hero-strip`, `--hero-edge`). Trên điện thoại giữ 44px vì nếu chừa 110px mỗi bên thì khối chữ chỉ còn khoảng 155px. Dấu mũi tên dịch sát mép (đệm 0,8rem) và lớp tối mỏng ở mép giữ nguyên rộng 44px, để dấu vẫn nằm trên chỗ tối nhất.
- **Hệ quả:** từ 768px chữ bắt đầu cách mép 114px (trước là 48px), lệch với logo ở header cho tới khi màn hình rộng khoảng 1430px; chữ vẫn nằm trong vùng đậm của lớp nền.
- **Bài học kỹ thuật:** khi mở rộng vùng bấm, lớp trang trí (lớp tối, vị trí dấu) phải tách khỏi bề rộng vùng bấm, nếu không dấu trôi vào giữa dải nơi lớp tối đã nhạt.
- **Kiểm tra:** Playwright ở 375, 768, 1024, 1280, 1600 (ảnh trắng xấu nhất): dải đúng 44px/110px, không đè chữ, nút hay thanh đáy, không tràn ngang; bấm mép trong và mép ngoài dải đều chuyển slide; nút "Xem chi tiết" vẫn bấm được. **231/231** test pass. Chưa thử điện thoại thật.

### 2026-12-02 — [UI] Pha B: Bỏ lớp tối mờ ở hai mép slide
- **Thay đổi thực hiện:** `hero.css`: xóa `.hero__nav::before` (lớp tối mỏng, mờ dần ở mép dải bấm). Dải bấm, dấu mũi tên và nội dung slide giữ nguyên.
- **Hệ quả đã biết:** dấu ‹ › chỉ còn dựa vào lớp nền tối chung của slide, nên mờ đi trên ảnh sáng ở phía phải (lớp nền chuyển sắc nhạt dần về phía đó); ở ảnh mẫu trắng xám dấu bên phải khó thấy. Chưa đo tương phản của dấu bằng số. Có thể bù bằng cách tăng độ đậm đầu phải của lớp nền chung hoặc cho dấu có bóng chữ nếu khách thấy khó nhìn.
- **Kiểm tra:** Playwright ở 375 và 1280: `::before` là `none`, dải vẫn 44px/110px, bấm vào dải vẫn chuyển slide, không tràn ngang. **231/231** test pass.

### 2026-12-03 — [UI] Task 9.1: Bảng màu theo logo và logo thật (SRS 1.3)
- **Thay đổi thực hiện** (nhánh `feat/menu-cms`, tách từ `feat/ui-integration` vì PR #4 chưa merge):
  - `variables.css`: thay token gốc navy/đỏ đô/vàng đồng bằng bảng teal và than rút từ logo (`--teal-950…50`, `--ink-950/900`), thêm `--gradient-brand`; giữ tên token ngữ nghĩa. Đổi token trong các component và SVG placeholder.
  - Logo: tách nền file JPG thành `static/images/logo/logo-mark.png`, `favicon-32.png`, `apple-touch-icon.png`; bỏ `logo-mark.svg`; footer đặt logo trên ô tròn trắng.
  - `buttons.css`: `.btn--danger` dùng màu đỏ cảnh báo riêng, không theo màu hành động.
- **Bài học kỹ thuật:**
  - Khi màu thương hiệu thay đỏ, mọi chỗ "mượn" màu hành động làm màu cảnh báo (nút Xóa) bị đổi theo → tách token cảnh báo.
  - Màu logo `#009ca0` chỉ đạt khoảng 3,3:1 trên trắng nên không dùng cho chữ thường; chữ và nút dùng `#007378` (khoảng 5,6:1).
  - Tách nền logo: giữ điểm ảnh bão hòa hoặc tối, làm mờ dần vùng xám, trừ lại màu nền khỏi điểm ảnh bán trong suốt để mép không viền xám.
- **Kiểm tra:** Playwright ở 375 và 1280 cho 9 trang public và 5 trang quản trị trên ứng dụng thật: tương phản, chữ ≥ 16px, vùng bấm đạt (chỉ có lỗi 404 đúng ý của trang thử và báo "wide" của slide ngoài khung). **231/231** test pass.

### 2026-12-03 — [ADMIN] Task 9.2: Backend menu điều hướng động (FR-04.08, BR-03, QA-08)
- **Thay đổi thực hiện:**
  - Bảng `menu_items` (thêm vào `DATABASE.sql`, kèm `DATABASE/upgrade_menu_items.sql` cho CSDL đang chạy) và dữ liệu mẫu theo sơ đồ B.4; đã chạy file nâng cấp lên Neon dev (15 mục).
  - `entity/MenuItem`, `MenuLinkType`; `repository/MenuItemRepository` (một truy vấn `LEFT JOIN FETCH parent`); `ArticleRepository.findByIdInAndStatus`.
  - `service/MenuTreeSupport` (cây, cấp, chiều cao, con cháu, chặn vòng lặp), `service/MenuLinkResolver` (link theo slug hiện tại), `service/MenuChangedEvent`, `service/admin/MenuAdminService`, `service/portal/MenuPublicService` (cache trong bean, TTL 10 phút, làm mới sau commit).
  - `Validator.isSafeMenuUrl`/`validateMenuUrl`; mã `S122–S124`, `E120–E126`; thông báo form dùng khóa messages. `CategoryService`, `ArticleAdminService` phát sự kiện khi sửa.
- **Quyết định đã chốt:** thêm cột `ref_id`; xóa nhánh xóa từ lá lên (không `ON DELETE CASCADE`); đẩy con lên đứng đúng vị trí mục bị xóa; chuyển nhóm mà không đổi số thứ tự thì xếp cuối nhóm mới.
- **Bài học kỹ thuật:**
  - Thêm một phụ thuộc vào service cũ làm test `@InjectMocks` nhận `null` → khai báo thêm `@Mock ApplicationEventPublisher`.
  - Lệnh Bash `cat > file` không kèm dữ liệu sẽ chờ đầu vào và treo; sửa file bằng công cụ Edit.
  - Chạy SQL lên CSDL dùng chung: chương trình kiểm lệnh chỉ-thêm-mới, kiểm bảng chưa tồn tại, chạy trong một giao dịch, không in thông tin kết nối.
- **Kiểm tra:** `.\mvnw.cmd -B test "-Dtest=!MootCourtClubApplicationTests"` **249/249** pass (thêm 18 test: cây, BR-03, URL, xóa, đổi thứ tự, lọc, cache, breadcrumb). Ứng dụng khởi động với `ddl-auto=validate` trên Neon dev thành công.

### 2026-12-03 — [UI] Task 9.1: Dùng file logo PNG nền trong suốt
- **Thay đổi thực hiện:** tạo lại `logo-mark.png`, `favicon-32.png`, `apple-touch-icon.png` từ file PNG nền trong suốt vừa được thêm vào `ui-prototype/logo/` (chỉ cắt và thu nhỏ, không phải tách nền); commit file nguồn đó.
- **Bài học kỹ thuật:** kiểm độ trong suốt bằng giá trị alpha ở góc ảnh trước khi dùng; thư mục logo có thể được cập nhật giữa chừng nên xem lại trước khi commit.

### 2026-12-03 — [PORTAL] Task 9.3: Menu và breadcrumb vào mọi trang public (FR-01.06)
- **Thay đổi thực hiện:** `PortalLayoutModelAdvice` thêm `menu` (`MenuViewResponse`) qua `ObjectProvider<MenuPublicService>`; tạo `fragments/breadcrumb.html` nhúng đầu `<main>` trong `public_layout.html` (không ở trang chủ); bỏ breadcrumb riêng ở 5 template; thêm `PortalMenuRenderingTest`.
- **Bài học kỹ thuật:** `ObjectProvider` giúp các test `@WebMvcTest` cũ không cần biết service mới; `th:insert` vào `th:block` cho phép thêm phần tử trước nội dung trang mà không đổi fragment của trang.
- **Kiểm tra:** **252/252** test pass.

### 2026-12-03 — [UI] Task 9.4: Header SRS 1.3 với dropdown 3 cấp và menu dạng cây (EI-01)
- **Thay đổi thực hiện:**
  - `fragments/header.html` viết lại: logo, kính lúp mở ô tìm kiếm (`details`), nút menu; dải menu lấy từ `menu`; giữ `th:action`, `name="keyword"`, `th:value`, flash và `hideHeaderFlash`.
  - `fragments/menu.html`: fragment đệ quy cho một mục (link, nút mở nhánh, mục nhóm là nút); tên mục dùng `th:text`.
  - `header.css` viết lại; `main.js`: `initSiteMenu` (đóng/mở nhánh, rê chuột bằng chuột thật, Esc, focus rời, bấm ra ngoài, lật trái khi sát mép), `initHeaderSearch`; bỏ `placeSearch`.
  - Cập nhật `FragmentTemplateTest`, thêm kiểm thoát HTML và `rel` trong `PortalMenuRenderingTest`.
- **Bài học kỹ thuật:**
  - `th:each` có độ ưu tiên thấp hơn `th:replace`, nên đệ quy phải bọc `th:block th:each` ngoài phần tử có `th:replace`.
  - Phần tử vừa là `.container` vừa đặt `margin: 0` làm mất canh giữa (menu sát mép trái) → chỉ đặt `margin-block: 0`.
  - Mở nhánh bằng rê chuột rồi bấm vào nút thì lần bấm đầu phải giữ mở, không đóng.
  - Công cụ đo tương phản không đọc được nền gradient và nội dung ẩn trong `details`; tính tay hai đầu gradient (đều ≥ 5,6:1 với chữ trắng).
- **Kiểm tra:** Playwright trên ứng dụng thật (Neon dev) ở 360, 375, 430, 768, 1024, 1280, 1600: không tràn ngang; dropdown 3 cấp bằng rê chuột, bấm, bàn phím; lật sang trái khi sát mép; ô tìm kiếm mở, Esc, gửi; menu điện thoại dạng cây (vùng bấm ≥ 56px), Esc; tắt JavaScript. Breadcrumb đúng ở 9 trang. **253/253** test pass.

### 2026-12-03 — [ADMIN] Task 9.5: Trang quản trị menu `/admin/menus` (FR-04.08, EI-05)
- **Thay đổi thực hiện:**
  - `AdminMenuController` (danh sách, thêm, sửa, lưu, bật/tắt, lên/xuống, xóa) theo mẫu PRG, lỗi nghiệp vụ gắn đúng trường; `templates/admin/menu_list.html`, `menu_form.html`; `static/js/admin-menu.js` (hiện ô theo loại liên kết, hộp thoại xóa 2 lựa chọn).
  - `admin_layout.html`: mục "Menu", toast cho thông báo thành công (`data-autotoast`, `main.js showResultToast`); `data-table.css`: cột và thụt cấp cho cây menu. `CommonConstants.MENU_LINK_TYPES`, nhãn trong `messages_admin.properties`.
  - `AdminMenuControllerTest` 9 test.
- **Bài học kỹ thuật:**
  - `.data-table--actions-below` đặt sẵn lưới 8 cột của trang bài viết; bảng khác dùng lại phải khai báo `grid-template-columns` riêng, nếu không cột đầu bị bóp còn một ký tự.
  - Kiểm thông báo validation dạng khóa `{admin.menu.*}` trong test để chắc đã phân giải qua `MessageSource`.
  - Khi thử trên CSDL dùng chung, so cả số thứ tự trước và sau; xóa mục không đánh lại thứ tự nên phải chỉnh lại mục bị đổi số.
- **Kiểm tra:** **262/262** test pass. Playwright trên ứng dụng thật với dữ liệu `[TEST]` trên Neon dev: tạo nhóm, mục con, mục cấp 3; chặn `javascript:`; mục cha không gồm chính nó và con cháu; trang công khai cập nhật ngay; lên/xuống; tắt qua hộp xác nhận; xóa đẩy con lên và xóa cả nhánh; cây menu trả về đúng 15 mục như trước. Bố cục 375, 768, 1024, 1280 đạt; tắt JavaScript nút Xóa khóa.

### 2026-12-03 — [UI] Task 9.6: Kiểm thử tổng thể SRS 1.3
- **Kiểm tra:**
  - `.\mvnw.cmd -B test "-Dtest=!MootCourtClubApplicationTests"`: **262/262** test pass (231 cũ và 31 mới).
  - Playwright (Chromium) trên ứng dụng thật nối Neon dev: 11 trang public ở 375, 768, 1280 và 14 trang quản trị ở 375, 1280 (61 lượt đo) đạt, chỉ còn lỗi 404 đúng ý của trang thử.
  - Tương phản tính tay: dải menu 5,6:1 đến 10,5:1 với chữ trắng; nút và link teal 5,6:1 trên trắng; chữ phụ 7,3:1.
  - Quét: 0 CSS/JS inline, 0 chuỗi tiếng Việt trong `.js`, không `System.out`; controller mới không import entity hay repository (hai controller cũ còn import enum entity, ghi NOTES M10).
- **Chưa thử:** điện thoại thật, Firefox, Safari, trình đọc màn hình, chạy `DATABASE.sql` trên CSDL trống, `MootCourtClubApplicationTests` (cần PostgreSQL cục bộ; ứng dụng đã khởi động với `ddl-auto=validate` trên Neon dev).

### 2026-12-03 — [UI] Đổi màu theo fanpage (xanh sky) và làm lại logo, favicon
- **Thay đổi thực hiện:**
  - `variables.css`: bảng sky và ink, chữ tối trên mọi nền sky; thêm `--color-link`, `--color-link-hover`, `--color-subheading`, `--color-selected-border` vì `--color-action` nay chỉ là nền nút. Giữ phông Be Vietnam Pro.
  - Dải menu gradient sky chữ ink, nút chính sky-400, badge sky-100, footer nền ink; ảnh placeholder đổi tông; `public/home.html` bỏ `on-dark` ở hero dự phòng.
  - Favicon 32, 180, 192, 512 chỉ có chữ M (tách mảng liên thông để bỏ vòng tròn); thêm link icon ở 6 template; xóa logo tạm SVG.
  - `ui-prototype/` và `styleguide.html` đổi theo.
  - Sửa lỗi slider: chấm tròn và nút Tạm dừng không bấm được ở slide đầu.
- **Quyết định đã chốt:** footer nền ink chữ trắng; giữ nguyên màu logo; nút chính không viền.
- **Bài học kỹ thuật:**
  - Một token vừa làm nền nút vừa làm màu chữ link sẽ vỡ khi màu thương hiệu sáng → tách token theo vai trò.
  - Phần tử có `z-index` trong đường trượt chỉ bị giữ trong đường trượt khi nó có `transform`; ở slide đầu nó thoát ra và đè lên thanh điều khiển. Đã bỏ sót vì không bấm thử bằng chuột thật ở slide đầu → kiểm `elementFromPoint` cho mọi nút điều khiển.
  - Lớp nền chuyển sắc đổi sang màu sáng hơn thì phải đo lại trên ảnh trắng ở nhiều bề rộng: mốc 1024px và 360px từng tụt dưới 4,5:1.
  - Công cụ đo chỉ đọc `background-color` sẽ bỏ qua gradient → đo theo từng điểm màu của gradient.
- **Kiểm tra:** **262/262** test pass. Playwright (Chromium) trên ứng dụng thật: trang chủ, Giới thiệu, chi tiết bài, đăng nhập, danh sách bài viết ở 375 và 1280 (ảnh trong `_refs/mau-moi/`), thêm 14 trang đo cặp màu, các trạng thái rê chuột, dropdown, menu điện thoại, toast, hộp xác nhận, lỗi trường; slider trên ảnh trắng ở 360 đến 1600. Chưa thử điện thoại thật, Firefox, Safari.

### 2026-12-03 — [PORTAL] Nhập nội dung thật từ fanpage và thêm cài đặt Tên trường, Khẩu hiệu
- **Thay đổi thực hiện:**
  - Thêm khóa `club_school_name`, `club_slogan` (constants, DTO, 2 service, form quản trị, messages); header hiện tên trường từ 768px, footer hiện khẩu hiệu và dòng bản quyền theo tên trường; thay chữ mẫu ở `footer.html`, `contact.html`.
  - Neon dev riêng: nhập qua form quản trị 4 danh mục, 8 thẻ, 4 bài, 3 banner, 1 thành viên, cài đặt CLB, menu danh mục mới; xóa toàn bộ dữ liệu mẫu cũ (người dùng chọn). Chỉ dùng SQL `UPDATE` cho `published_at` của 4 bài. Không đổi schema.
- **Quyết định đã chốt:** thêm 2 ô cài đặt; xóa hẳn dữ liệu mẫu cũ; `DATABASE.sql` chỉ đề xuất, chưa sửa (NOTES N11).
- **Bài học kỹ thuật:**
  - Form quản trị không cho chọn ngày đăng → bài nhập lùi ngày phải cập nhật `published_at` riêng.
  - Ghi thẳng vào CSDL: chốt host dev trong chương trình, chạy trong giao dịch, kiểm mỗi lệnh đúng một dòng, không in thông tin kết nối.
  - Xóa danh mục cũ phải làm sau khi xóa bài và trỏ menu sang danh mục mới.
- **Kiểm tra:** **264/264** test pass. Playwright: trang chủ, Giới thiệu, Tin tức, Liên hệ ở 1280 và 375 (ảnh trong `_refs/noi-dung-that/`), thêm Ban chủ nhiệm, Thành tựu, danh mục, thẻ, trang chủ 768 và 1024: 200, không tràn ngang, không còn chữ mẫu; mọi link trên menu trả 200.

### 2026-12-03 — [PORTAL] Hoàn thiện bản demo trên Neon dev
- **Thay đổi thực hiện:**
  - Nhiệm kỳ thành viên thành tùy chọn (lưu chuỗi rỗng), trang công khai ẩn dòng nhiệm kỳ khi trống; bộ lọc danh mục công khai chỉ còn danh mục có bài đã xuất bản.
  - CSS: lưới thẻ chia theo số thẻ (1, 2, 4) và thẻ ngang khi chỉ có một mục hay một thành viên.
  - Neon dev: tải 6 ảnh minh họa qua API thư viện ảnh, gắn cho 3 banner, 4 bài, 2 cột mốc 2019 và 2026; nhiệm kỳ để trống; tắt 3 mục menu (Sứ mệnh & Tầm nhìn, Các ban chuyên môn, Học thuật).
- **Quyết định đã chốt:** bản demo không chờ CLB; thiếu thông tin thì ẩn, không bịa. Phải thay ảnh minh họa và bản nháp trước khi chạy thật (NOTES mục 11). Code nhiệm kỳ tùy chọn, ẩn danh mục rỗng và lưới thẻ được người dùng xác nhận là cần cho cả nhóm và đã commit; dữ liệu và file phục vụ demo (`_refs/`) không đưa vào git.
- **Bài học kỹ thuật:**
  - Thẻ ngang cho lưới một mục đã làm bài liên quan (lưới flex chia 4) bóp còn 23% bề ngang → thử mọi nơi dùng chung class khi thêm quy tắc theo số lượng.
  - Ảnh trong thẻ ngang đặt `aspect-ratio` cố định để lại khoảng trắng dưới ảnh → cho ảnh lấp đầy chiều cao thẻ.
  - Trình tải ảnh chỉ nhận JPG, PNG, WEBP → đổi AVIF sang JPG bằng canvas trước khi tải.
- **Kiểm tra:** **265/265** test pass. Playwright: 53 lượt trang public (trang chính ở 375, 768, 1280; còn lại 375, 1280): không tràn ngang, ảnh hỏng, ảnh placeholder hay chữ mẫu; ảnh chụp trong `_refs/demo/`.

### 2026-12-03 — [PORTAL] Sửa lỗi phân trang bình luận (Q1)
- **Nguyên nhân:** hai `th:href` trong `public/article_detail.html` viết `@{...(...)}#comments`; phần neo nằm ngoài `@{}` nên Thymeleaf không đọc được biểu thức. Link chỉ được dựng khi có trang trước hoặc sau, nên chỉ bài hơn 20 bình luận đã duyệt mới lỗi.
- **Thay đổi thực hiện:** viết lại thành `@{/tin-tuc/{slug}#comments(slug=..., commentPage=...)}`; thêm 3 test trong `PublicArticleControllerTest` (commit `25837fd`).
- **Bài học kỹ thuật:** neo `#...` của link Thymeleaf phải nằm trong `@{}`, trước danh sách tham số; trang có phân trang phải có test render với dữ liệu từ hai trang trở lên.
- **Kiểm tra:** test mới đỏ trên template cũ (`Could not parse as expression`), xanh sau khi sửa; **268/268** pass trên thư mục làm việc, **265/265** pass trên riêng commit này. Chưa thử trên ứng dụng thật với hơn 20 bình luận (không ghi thêm dữ liệu vào Neon dev).

### 2026-12-03 — [PORTAL] Số trang bình luận quá lớn chuyển về trang cuối
- **Thay đổi thực hiện:** `PublicArticleController.articleDetail` chuyển hướng `?commentPage` vượt trang cuối về trang cuối hợp lệ (bài chưa có bình luận thì giữ trang và câu báo trống); chặn trên chỉ số trang để offset không vượt kiểu `int`; thêm 4 test.
- **Bài học kỹ thuật:** tham số số trang rất lớn làm offset truy vấn tràn `int` và trả 500 → chặn trên trước khi gọi `PageRequest`. Trên ứng dụng thật `/tin-tuc?page=2147483647` vẫn trả 500 (danh sách tin, chưa sửa).
- **Kiểm tra:** **272/272** test pass; trên ứng dụng thật `?commentPage=99` và `?commentPage=2147483647` của bài chưa có bình luận trả 200.

### 2026-12-03 — [PORTAL] Số trang không hợp lệ ở mọi trang có phân trang
- **Thay đổi thực hiện:** thêm `util/PageIndexUtil` (chặn trên chỉ số trang, tìm trang hợp lệ gần nhất) và `util/FlashMessageUtil`; áp dụng cho `/tin-tuc`, danh mục, thẻ, bình luận, `/admin/articles`, `/admin/comments`, `/admin/media`; API `/api/admin/media` trả luôn trang cuối; 4 service chặn offset. Số âm hoặc quá trang cuối thì chuyển hướng, giữ bộ lọc, từ khóa và thông báo flash; danh sách không có dữ liệu thì giữ số trang và hiện trạng thái trống.
- **Nguyên nhân lỗi 500:** offset = chỉ số trang x cỡ trang vượt kiểu `int`.
- **Bài học kỹ thuật:** chuyển hướng thêm một lần sau thao tác xóa làm mất flash → mang flash theo; tính `page - 1` phải dùng `long` vì `Integer.MIN_VALUE - 1` tràn thành số dương lớn.
- **Chưa xử lý:** số vượt phạm vi `int` (ví dụ `?page=99999999999`) vẫn đi theo trình xử lý lỗi sai kiểu có sẵn (404).
- **Kiểm tra:** 12 test mới đỏ trước khi sửa; sau khi sửa **286/286** test pass; thử trên ứng dụng thật các trang public, quản trị và API với số âm, `99`, `2147483647` đều trả 200.
