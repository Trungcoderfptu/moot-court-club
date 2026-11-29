# BÁO CÁO RÀ SOÁT KIẾN TRÚC & BẢO MẬT — ĐỢT 1 (CORE + ADMIN CMS)

- **Dự án:** Moot Court Club Website & CMS (`D:\moot-court-club`)
- **Ngày thực hiện:** 2026-11-29
- **Phạm vi Đợt 1:** Toàn bộ phần **Core Infrastructure + Admin CMS** đã triển khai bởi nhánh Lead (Tasks `1.1`–`1.6`, `2.1`–`2.4`, `4.1`–`4.3`, `4.7`, `5.2`), gồm **73 tệp Java** (`src/main/java`), **13 mẫu HTML Thymeleaf** (`src/main/resources/templates`), **2 tệp JS tĩnh** (`src/main/resources/static/js`), và **24 lớp kiểm thử Unit/MockMvc** (`86` test case).
- **Ghi chú phạm vi chưa gộp:** Các task thuộc **Dev Public** (`3.1`–`3.5`, `4.4`–`4.6`, `5.1`, `6.1`: package `controller/view/portal/`, `service/portal/`, `templates/public/`, `templates/error/`) chưa có trên nhánh hiện tại và sẽ được kiểm tra bổ sung ở **Rà soát Đợt 2** trước khi chốt `[DONE]` Task `6.2`.

---

## 1. Tóm tắt Kết quả Rà soát

| Hạng mục kiểm tra | Trạng thái | Chi tiết |
| :--- | :---: | :--- |
| Cách ly tầng Controller (0 Entity JPA, 0 Repository, 0 `PrintWriter`) | **Đạt** | `8/8` Controller không import `repository.*`, không dùng `PrintWriter`. `AdminArticleController` và `AdminCommentController` chỉ import enum `ArticleStatus` / `CommentStatus`. |
| Chuẩn `Logger` & `static` state (`Rule.md`) | **Đạt** | `0` lời gọi `System.out` / `System.err` / `printStackTrace`. `0` biến mutable `static` ngoài package `util/`. |
| Truy vấn CSDL an toàn & chống `LazyInitializationException` | **Đạt** | `0` lời gọi `createNativeQuery` / nối chuỗi SQL. `open-in-view=false`; dùng `Specification`, `@EntityGraph`, `JOIN FETCH` kèm `countQuery` riêng. |
| Phân quyền, CSRF & Quản lý phiên (`QA-06`, `QA-09`) | **Đạt** | `/admin/**` và `/api/admin/**` yêu cầu `ROLE_ADMIN`; CSRF bật mặc định (kèm `<meta name="_csrf">` cho JS `fetch`); cookie `HttpOnly`, `SameSite=Lax`, timeout `30m`, `migrateSession()`. |
| Chống XSS & Lọc HTML Rich Text (`QA-08`) | **Đạt** | `0` dùng `th:utext` trong toàn bộ `13` template hiện có; `ArticleAdminService` lọc sạch HTML bằng `HtmlSanitizerUtil.sanitize(...)` và kiểm tra nội dung thực qua `hasVisibleContent(...)`. |
| Bảo mật Upload & Path Traversal (`QA-10`) | **Đạt** | Kiểm tra 4 lớp (`Validator.validateImageFile`: empty, `<= 5MB`, extension, MIME, magic bytes); `StoragePathHelper` chặn `..`, ký tự điều khiển và kiểm tra `normalize()` trong `local-dir`. |
| Che giấu lỗi kỹ thuật (`QA-11`) | **Đạt** | `whitelabel.enabled=false`, `include-stacktrace=never`, `include-message=never`, kèm `GlobalViewExceptionHandler` & `GlobalApiExceptionHandler`. |
| HTML/JS/CSS tách rời (GĐ 1–6) | **Đạt** | `0` CSS/JS inline (`style=`, `onclick=`, `onchange=`, `onsubmit=`, `javascript:`); `0` chuỗi tiếng Việt hardcode trong `static/js/*.js`. |
| **Xác nhận thao tác tức thì (Xóa / Sửa / Chuyển trạng thái / Đổi mật khẩu / Đăng xuất)** | **Đã phát hiện & Vá 100%** | Phát hiện thiếu `data-confirm` ở một số thao tác xóa/sửa/trạng thái tức thì và thiếu guard `event.defaultPrevented` trong `main.js`. Đã bổ sung đầy đủ và kiểm thử xanh. |
| **Bổ sung chuẩn SRS (`FR-04.05`, `EI-05`)** | **Đã bổ sung & Đạt** | Thêm nút **Sao chép đường dẫn** một chạm trên `media_list.html`; bắt `AppException` giữ form + đánh dấu lỗi trường cho Danh mục/Thẻ; chống double-submit an toàn trong `main.js`. |
| Bộ kiểm thử tự động | **Đạt (`86/86`)** | Toàn bộ 24 lớp test chạy sau chỉnh sửa cuối cùng đạt `86` pass, `0` fail, `0` error, `0` skip (`BUILD SUCCESS`). |

---

## 2. Chi tiết Các Lỗ hổng UX/An toàn Thao tác Phát hiện & Đã Khắc phục trong Đợt 1

Trong quá trình rà soát kỹ từng biểu mẫu `POST` trên toàn bộ `13` template HTML, hệ thống phát hiện một số thao tác tức thì (xóa, chuyển trạng thái, cập nhật, đổi mật khẩu, đăng xuất) chưa có hộp thoại xác nhận trước khi thực thi và đã được vá triệt để:

1. **Chặn hộp thoại `confirm` bật lên khi form chưa hợp lệ ([main.js](file:///D:/moot-court-club/src/main/resources/static/js/main.js#L3-L19)):**
   - **Vấn đề:** `bindConfirmForms()` lắng nghe sự kiện `submit` ở `document` nhưng chưa kiểm tra `event.defaultPrevented`, có thể gây bật `window.confirm(...)` ngay cả khi script validation riêng (như `admin-article-form.js`) đã chặn gửi form do thiếu trường bắt buộc.
   - **Khắc phục:** Bổ sung `if (event.defaultPrevented) { return; }` và hỗ trợ đọc `data-confirm` từ cả `event.submitter` lẫn thẻ `<form>`.

2. **Bổ sung xác nhận cho các thao tác Xóa tức thì còn thiếu:**
   - [media_list.html](file:///D:/moot-court-club/src/main/resources/templates/admin/media_list.html#L54-L58): Thêm `data-confirm` cho nút **Xóa** hình ảnh (`POST /admin/media/{id}/delete`).
   - [category_list.html](file:///D:/moot-court-club/src/main/resources/templates/admin/category_list.html#L72-L76): Thêm `data-confirm` cho nút **Xóa** danh mục (`POST /admin/categories/{id}/delete`).
   - [tag_list.html](file:///D:/moot-court-club/src/main/resources/templates/admin/tag_list.html#L56-L60): Thêm `data-confirm` cho nút **Xóa** thẻ (`POST /admin/tags/{id}/delete`, cảnh báo gỡ liên kết trên các bài viết).

3. **Bổ sung xác nhận cho các thao tác Chuyển trạng thái / Kiểm duyệt tức thì:**
   - [article_list.html](file:///D:/moot-court-club/src/main/resources/templates/admin/article_list.html#L86-L120): Thêm `data-confirm` riêng cho từng nút **Xuất bản**, **Ẩn**, và **Chuyển nháp** (`POST /admin/articles/{id}/status`).
   - [comment_list.html](file:///D:/moot-court-club/src/main/resources/templates/admin/comment_list.html#L74-L90): Thêm `data-confirm` riêng cho nút **Duyệt** (`/approve`) và **Ẩn** (`/hide`).

4. **Bổ sung xác nhận cho các biểu mẫu Cập nhật / Sửa dữ liệu & Thao tác nhạy cảm:**
   - [article_form.html](file:///D:/moot-court-club/src/main/resources/templates/admin/article_form.html#L14-L19): Thêm `th:attr="data-confirm=..."` khi đang ở chế độ **Cập nhật bài viết** (`articleForm.id != null`).
   - [category_list.html](file:///D:/moot-court-club/src/main/resources/templates/admin/category_list.html#L11-L14) & [tag_list.html](file:///D:/moot-court-club/src/main/resources/templates/admin/tag_list.html#L11-L14): Thêm `th:attr="data-confirm=..."` khi đang ở chế độ **Chỉnh sửa** (`id != null`).
   - [change_password.html](file:///D:/moot-court-club/src/main/resources/templates/admin/change_password.html#L9-L12): Thêm `data-confirm` trước khi gửi yêu cầu đổi mật khẩu quản trị.
   - [admin_layout.html](file:///D:/moot-court-club/src/main/resources/templates/fragments/admin_layout.html#L33-L35): Thêm `data-confirm` cho nút **Đăng xuất** để tránh mất dữ liệu đang soạn thảo khi bấm nhầm.

### Bảng tổng hợp 15 điểm bảo vệ `data-confirm` hiện có

| Tệp template | Thao tác được bảo vệ | Dòng |
| :--- | :--- | :---: |
| `admin/article_form.html` | Cập nhật bài viết hiện có (`id != null`) | 18 |
| `admin/article_list.html` | Xuất bản bài viết tức thì | 89 |
| `admin/article_list.html` | Ẩn bài viết tức thì | 101 |
| `admin/article_list.html` | Chuyển bài viết về bản nháp | 113 |
| `admin/article_list.html` | Xóa bài viết (kèm thẻ & bình luận) | 124 |
| `admin/category_list.html` | Cập nhật danh mục (`id != null`) | 14 |
| `admin/category_list.html` | Xóa danh mục | 74 |
| `admin/change_password.html` | Đổi mật khẩu quản trị | 12 |
| `admin/comment_list.html` | Duyệt hiển thị bình luận | 77 |
| `admin/comment_list.html` | Ẩn bình luận | 86 |
| `admin/comment_list.html` | Xóa vĩnh viễn bình luận | 94 |
| `admin/media_list.html` | Xóa hình ảnh khỏi thư viện & lưu trữ | 56 |
| `admin/tag_list.html` | Cập nhật thẻ (`id != null`) | 14 |
| `admin/tag_list.html` | Xóa thẻ (gỡ liên kết bài viết) | 58 |
| `fragments/admin_layout.html` | Đăng xuất khỏi CMS | 35 |

---

## 3. Kiểm tra Chi tiết theo Từng Nhóm Quy chuẩn

### 3.1. Kiến trúc phân tầng & Chuẩn Java (`src/main/java`)
- **Tổng số tệp quét:** `73` tệp Java (`8` controller, các tầng `service`, `repository`, `dto`, `entity`, `exception`, `config`, `util`).
- **Tầng Controller (`controller/view/admin/*`, `controller/api/admin/*`):**
  - Toàn bộ giao tiếp thông qua DTO (`ArticleSaveRequest`, `AdminArticleRowResponse`, `CategorySaveRequest`, `CategoryAdminResponse`, `TagSaveRequest`, `TagAdminResponse`, `MediaFileResponse`, `AdminPageResponse`, `AdminActionResponse`, `DashboardStatsResponse`, `AdminCommentResponse`, `ChangePasswordRequest`).
  - Không có `Entity` JPA hay `Repository` nào bị tiêm vào Controller; không sử dụng `PrintWriter`.
- **Logging & State:** `0` `System.out.println` / `System.err.println` / `printStackTrace`; các service dùng SLF4J `@Slf4j`; không có biến `static` có trạng thái ngoài `util/`.
- **Validation 2 tầng & Xử lý lỗi:**
  - DTO tầng 1 dùng Bean Validation (`@NotBlank`, `@NotNull`, `@Size`, `@Min`) kết hợp `Validator` (`validateLength`, `validateSafeUrl`, `validateImageFile` 4 lớp).
  - Service tầng 2 (`@Transactional`) kiểm tra trùng slug, `BR-02` (chặn xóa danh mục đang có bài viết), tồn tại `tagIds`/`categoryId`/`article`/`comment`, chuẩn hóa `slug` qua `SlugUtil.resolveSlug(...)` (ném `E001` nếu rỗng).
  - `AdminArticleController` bắt `AppException` nghiệp vụ trên form tạo/sửa để ánh xạ lỗi vào đúng trường và giữ nguyên dữ liệu hợp lệ trên màn hình thay vì redirect làm mất nội dung đã nhập.

### 3.2. Cấu hình Bảo mật & Môi trường ([application.properties](file:///D:/moot-court-club/src/main/resources/application.properties), [SecurityConfig.java](file:///D:/moot-court-club/src/main/java/com/mootcourtclub/web/config/SecurityConfig.java))
- **Spring Security:**
  - `/admin/**` và `/api/admin/**` bắt buộc `hasRole("ADMIN")`; `/admin/login` mở công khai.
  - `/api/**` trả JSON `401` (`E012`) / `403` (`E007`) qua `ApiErrorResponse`, tách biệt hoàn toàn với luồng view redirect về `/admin/login`.
  - Bật CSRF mặc định cho mọi request POST/DELETE; API upload trong Quill Modal gửi kèm token từ `<meta name="_csrf">` / `<meta name="_csrf_header">`.
  - Session fixation protection: `migrateSession()`, `HttpOnly=true`, `SameSite=Lax`, timeout `30m`.
  - Header bảo mật: `X-Frame-Options: SAMEORIGIN`, `X-Content-Type-Options: nosniff`.
- **Lưu ý cho giai đoạn Deploy Production (Task `7.5`):**
  - Khi triển khai qua HTTPS ở Production, cần bật thêm `server.servlet.session.cookie.secure=true` (qua biến môi trường hoặc profile production) và thiết lập `APP_STORAGE_TYPE=cloudinary` (hoặc volume bền vững cho `APP_STORAGE_LOCAL_DIR`).

### 3.3. Giao diện HTML thô sơ & JS tĩnh (`src/main/resources`)
- **13 tệp HTML:** `0` lỗi inline CSS/JS (`style=`, `onclick=`, `onchange=`, `onsubmit=`, `javascript:`), `0` `th:utext`.
- **2 tệp JS ([main.js](file:///D:/moot-court-club/src/main/resources/static/js/main.js), [admin-article-form.js](file:///D:/moot-court-club/src/main/resources/static/js/admin-article-form.js)):** `0` ký tự Unicode tiếng Việt hardcode trong `.js` (toàn bộ thông báo đọc qua thuộc tính `data-*` trên HTML), đều có cờ chống khởi tạo trùng (`window.__appInitialized`, `window.__articleFormInitialized`).

### 3.4. Bổ sung chuẩn hóa đối chiếu SRS (Mục `FR-04.05`, `EI-05`)
- **Nút "Sao chép đường dẫn" một chạm (`FR-04.05`):** Bổ sung nút `.js-copy-btn` kèm phản hồi trạng thái `.copy-feedback` trong [media_list.html](file:///D:/moot-court-club/src/main/resources/templates/admin/media_list.html#L46-L55) và hàm `bindCopyButtons()` (dùng `navigator.clipboard` kèm fallback tương thích HTTP cục bộ, đọc chuỗi qua `data-msg-copied` / `data-msg-copy-error`) trong [main.js](file:///D:/moot-court-club/src/main/resources/static/js/main.js#L44-L93).
- **Giữ nguyên form & đánh dấu trường lỗi tầng 2 ở Danh mục & Thẻ (`EI-05`):** [AdminCategoryController.java](file:///D:/moot-court-club/src/main/java/com/mootcourtclub/web/controller/view/admin/AdminCategoryController.java#L58-L78) và [AdminTagController.java](file:///D:/moot-court-club/src/main/java/com/mootcourtclub/web/controller/view/admin/AdminTagController.java#L58-L78) bắt `AppException` nghiệp vụ (như trùng slug `E107`/`E110`), gắn lỗi trực tiếp vào trường (`slug`/`name`) cùng `.is-invalid` trên [category_list.html](file:///D:/moot-court-club/src/main/resources/templates/admin/category_list.html#L17-L56) & [tag_list.html](file:///D:/moot-court-club/src/main/resources/templates/admin/tag_list.html#L17-L38) và trả thẳng view để không mất dữ liệu đã nhập.
- **Chống bấm đúp (double-submit) an toàn (`EI-05`):** `lockSubmitterTemporarily()` trong [main.js](file:///D:/moot-court-club/src/main/resources/static/js/main.js#L3-L41) chỉ khóa tạm thời nút gửi sau khi xác nhận hợp lệ và tự mở khóa lại qua sự kiện `pageshow`.
- **Các mục thuộc giai đoạn sau (chưa sửa trong Đợt 1):** `server.servlet.session.cookie.secure=true` cho HTTPS Production (Task `7.5`) và điền tên trường chính thức vào [footer.html](file:///D:/moot-court-club/src/main/resources/templates/fragments/footer.html#L5) (Task `7.1`).

---

## 4. Kết quả Kiểm thử Tự động (Sau lần chỉnh sửa cuối)

Lệnh chạy kiểm thử toàn bộ 24 lớp Unit & MockMvc Test (`.\mvnw.cmd -B clean test "-Dtest=..."`):
- **Tổng số test chạy:** `86`
- **Thất bại (Failures):** `0`
- **Lỗi (Errors):** `0`
- **Bỏ qua (Skipped):** `0`
- **Kết luận build:** `BUILD SUCCESS`

Chi tiết theo từng lớp kiểm thử:

| Lớp kiểm thử | Số test | Kết quả |
| :--- | :---: | :---: |
| `DataInitializerTest` | 2 | Pass (`2/2`) |
| `SecurityConfigTest` | 4 | Pass (`4/4`) |
| `AdminMediaApiControllerTest` | 5 | Pass (`5/5`) |
| `AdminArticleControllerTest` | 7 | Pass (`7/7`) |
| `AdminAuthControllerTest` | 7 | Pass (`7/7`) |
| `AdminCategoryControllerTest` | 3 | Pass (`3/3`) |
| `AdminCommentControllerTest` | 2 | Pass (`2/2`) |
| `AdminDashboardControllerTest` | 3 | Pass (`3/3`) |
| `AdminMediaControllerTest` | 2 | Pass (`2/2`) |
| `AdminTagControllerTest` | 2 | Pass (`2/2`) |
| `AdminAuthServiceTest` | 6 | Pass (`6/6`) |
| `ArticleAdminServiceTest` | 8 | Pass (`8/8`) |
| `CategoryServiceTest` | 3 | Pass (`3/3`) |
| `CommentAdminServiceTest` | 2 | Pass (`2/2`) |
| `DashboardServiceTest` | 1 | Pass (`1/1`) |
| `MediaServiceTest` | 5 | Pass (`5/5`) |
| `TagServiceTest` | 2 | Pass (`2/2`) |
| `CustomUserDetailsServiceTest` | 2 | Pass (`2/2`) |
| `CloudinaryStorageServiceTest` | 2 | Pass (`2/2`) |
| `LocalFileStorageServiceTest` | 4 | Pass (`4/4`) |
| `FragmentTemplateTest` | 4 | Pass (`4/4`) |
| `HtmlSanitizerUtilTest` | 4 | Pass (`4/4`) |
| `SlugUtilTest` | 3 | Pass (`3/3`) |
| `ValidatorTest` | 3 | Pass (`3/3`) |

---

## 5. Khuyến nghị cho Rà soát Đợt 2 (Sau khi gộp code Dev Public)

1. Kiểm tra toàn bộ package `portal/` (`PublicClubController`, `PublicArticleController`, `PublicCommentController`, `PortalLayoutModelAdvice`, `ClubInfoService`, `ArticlePublicService`, `CommentPublicService`, `RateLimiterUtil`): đảm bảo 0 import `entity.*`/`repository.*` ở Controller, chống XSS `th:text` cho bình luận, kiểm tra rate-limit 3 bình luận/5 phút (`BR-01`) và honeypot chống bot.
2. Kiểm tra `templates/public/*` và `templates/error/{404,500}.html`: đảm bảo không lộ thông tin riêng tư (`author_email`, `client_ip` không lọt ra API/HTML công khai), không có `style=`/`onclick=` inline, và mọi thao tác tức thì (nếu có) đều có xác nhận an toàn.
3. Chạy lại toàn bộ test suite (`Admin` + `Public` + `Error`) trước khi chốt `[DONE]` Task `6.2` và mở khóa Pha B cho Dev Frontend.
