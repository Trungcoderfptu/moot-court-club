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
