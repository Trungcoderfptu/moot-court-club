# BÁO CÁO RÀ SOÁT KIẾN TRÚC & BẢO MẬT — ĐỢT 2 (TOÀN HỆ THỐNG — CHỐT TASK 6.2)

- **Dự án:** Moot Court Club Website & CMS (`D:\moot-court-club`)
- **Ngày thực hiện:** 2026-11-30
- **Phạm vi Đợt 2:** Toàn bộ mã nguồn hợp nhất từ cả **Lead** và **Dev Public** (Giai đoạn `1`–`6`), bao gồm **107 tệp Java** (`src/main/java`), **29 mẫu HTML Thymeleaf** (`src/main/resources/templates`), **6 tệp JS tĩnh** (`src/main/resources/static/js`), và **39 lớp kiểm thử Unit/MockMvc** (`225` test case).
- **Mốc trạng thái:** **ĐẠT CHUẨN & ĐÓNG BĂNG HTML THÔ** — Mở khóa cho Dev Frontend bắt đầu **Giai đoạn 7 (Pha B — Ráp giao diện vào `templates/` và `static/`)**.

---

## 1. Tóm tắt Kết quả Rà soát Toàn hệ thống

| Hạng mục kiểm tra (`Rule.md` / `SRS`) | Trạng thái | Kết quả quan sát thực tế |
| :--- | :---: | :--- |
| Cách ly tầng Controller (`16` controllers) | **Đạt** | `0` import `repository.*`, `0` JPA `@Entity`, `0` `PrintWriter`. Chỉ `AdminArticleController` và `AdminCommentController` import enum `ArticleStatus` / `CommentStatus`. |
| Chuẩn `Logger` & `static` state (`107` files) | **Đạt** | `0` `System.out` / `System.err` / `printStackTrace`. `0` biến mutable `static` ngoài package `util/`. |
| Truy vấn CSDL an toàn & chống N+1 / SQLi (`QA-07`) | **Đạt** | `0` `createNativeQuery` / nối chuỗi SQL; phân trang DB `Pageable`; `ArticlePublicService` dùng JPA Criteria `Subquery` + `escapeLike`; `open-in-view=false`. |
| Bảo mật Auth, BCrypt, CSRF, Session (`QA-06`, `QA-09`) | **Đạt** | `/admin/**` & `/api/admin/**` yêu cầu `ROLE_ADMIN`; BCrypt cost 10; CSRF bật toàn bộ form/API POST; cookie `HttpOnly`, `SameSite=Lax`, timeout `30m`. |
| Chống XSS & Lọc HTML (`QA-08`, Quyền riêng tư) | **Đạt** | `th:utext` chỉ dùng ở `public/about.html` (`aboutUsHtml`) và `public/article_detail.html` (`article.content`), đều đã lọc sạch bằng `HtmlSanitizerUtil.sanitize(...)`. Bình luận thoát mã 100% bằng `th:text`; `PublicCommentResponse` không chứa `authorEmail` hay `clientIp`. |
| Chống Spam bình luận (`FR-03.03`, `BR-01`) | **Đạt** | `RateLimiterUtil` (`3` bình luận / `5` phút theo `clientIp` dùng `ConcurrentHashMap.compute`); honeypot ẩn `.honeypot-field` (`E205`); trạng thái mặc định `PENDING`. |
| Bảo mật Upload & Path Traversal (`QA-10`) | **Đạt** | Kiểm tra 4 lớp trong `Validator.validateImageFile` (rỗng, `<= 5MB`, phần mở rộng, MIME, magic bytes); `StoragePathHelper` chặn `..`, ký tự điều khiển và thoát khỏi `local-dir`. |
| Xử lý lỗi thân thiện & Không lộ stack trace (`QA-11`) | **Đạt & Đã bổ sung** | `whitelabel.enabled=false`, `include-stacktrace=never`, `include-message=never`; `error/404.html` & `error/500.html` độc lập null-safe. **Đợt 2 đã vá thêm** `MethodArgumentTypeMismatchException` trong cả `GlobalViewExceptionHandler` (`404`) và `GlobalApiExceptionHandler` (`400 JSON`). |
| HTML / CSS / JS tách rời (`29` HTML, `6` JS) | **Đạt** | `0` CSS/JS inline (`style=`, `onclick=`, `onchange=`, `onsubmit=`, `javascript:`); `0` ký tự Unicode tiếng Việt hardcode trong `6` file `.js`; 3 script Admin mới (`banner`, `member`, `achievement`) đều có cờ chống khởi tạo trùng `window.__*Initialized`. |
| Bảo vệ xác nhận thao tác tức thì (`data-confirm`) | **Đạt** | Toàn bộ form Xóa / Sửa / Bật-Tắt trạng thái / Duyệt-Ẩn bình luận / Cài đặt CLB / Đổi mật khẩu / Đăng xuất đều có `data-confirm`; `main.js` kiểm tra `event.defaultPrevented` trước khi confirm và chống bấm đúp an toàn. |
| Bộ kiểm thử tự động | **Đạt (`225/225`)** | Toàn bộ `39` lớp Unit/MockMvc test (`-Dtest=!MootCourtClubApplicationTests`) pass `225/225` sau chỉnh sửa cuối cùng (`BUILD SUCCESS`). |

---

## 2. Các Điểm Đã Xử lý Bổ sung trong Rà soát Đợt 2

1. **Xử lý lỗi sai kiểu tham số trên URL (`/tin-tuc?page=abc`, `/admin/*/abc/edit`, `/api/admin/media?page=abc`):**
   - **Vấn đề phát hiện:** Trước đây `GlobalViewExceptionHandler` và `GlobalApiExceptionHandler` chưa bắt `MethodArgumentTypeMismatchException`, khiến request như `/tin-tuc?page=abc` rơi vào `@ExceptionHandler(Exception.class)` và trả về HTTP `500` kèm log stack trace `DE999`.
   - **Khắc phục:**
     - [GlobalViewExceptionHandler.java](file:///D:/moot-court-club/src/main/java/com/mootcourtclub/web/exception/GlobalViewExceptionHandler.java#L81-L93): Gộp `MethodArgumentTypeMismatchException` vào handler `404` (`error/404`), ghi log `WARN` gọn nhẹ và trả về HTTP `404` thân thiện.
     - [GlobalApiExceptionHandler.java](file:///D:/moot-court-club/src/main/java/com/mootcourtclub/web/exception/GlobalApiExceptionHandler.java#L62-L76): Bắt `MethodArgumentTypeMismatchException` và trả JSON `400 BAD_REQUEST` với mã `CommonConstants.E_VALIDATION_FAILED` (`E001`).

2. **Chuẩn hóa thông báo Validation Tiếng Việt & lỗi từng trường cho Bình luận (`EI-05`, sẵn sàng Task `7.3`):**
   - [CommentCreateRequest.java](file:///D:/moot-court-club/src/main/java/com/mootcourtclub/web/dto/portal/CommentCreateRequest.java#L22-L35): Bổ sung thông báo Tiếng Việt tường minh cho `@NotBlank`, `@Size`, `@Email` (tránh phụ thuộc locale mặc định của Hibernate Validator).
   - [PublicCommentController.java](file:///D:/moot-court-club/src/main/java/com/mootcourtclub/web/controller/view/portal/PublicCommentController.java#L58-L116): Khi validation tầng 1 (`BindingResult`) lỗi, vẫn dùng PRG redirect về `#comment-form` giữ `commentForm` (xóa sạch `honeypot`) và truyền thêm `commentFieldErrors` (`Map<String, String>`) qua FlashAttribute; lỗi nghiệp vụ tầng 2 (`AppException`) giữ nguyên hiển thị banner chung `ERROR_MESSAGE`.
   - [article_detail.html](file:///D:/moot-court-club/src/main/resources/templates/public/article_detail.html#L82-L142): Hiển thị `SUCCESS_MESSAGE` và `ERROR_MESSAGE` (`.form-error-summary`) bên trong `<section id="comments">`, đồng thời gắn `th:classappend="'is-invalid'"`, `th:aria-invalid`, `aria-describedby` và `<small class="field-error" role="alert">` dưới từng ô `authorName`, `authorEmail`, `content`.

3. **Dọn sạch chuỗi hardcode & chống khởi tạo JS trùng (3 cảnh báo cuối):**
   - [PortalConstants.java](file:///D:/moot-court-club/src/main/java/com/mootcourtclub/web/util/PortalConstants.java#L32-L34), [messages_portal.properties](file:///D:/moot-court-club/src/main/resources/messages_portal.properties#L11-L12) & [PublicArticleController.java](file:///D:/moot-court-club/src/main/java/com/mootcourtclub/web/controller/view/portal/PublicArticleController.java#L74-L151): Đưa 2 chuỗi tiếng Việt (`portal.article.list.title` và `portal.article.tag.title`) sang file messages, lấy qua `MessageSource.resolveMessage(...)` (`0` chuỗi tiếng Việt hardcode trong Java).
   - [admin-banner-form.js](file:///D:/moot-court-club/src/main/resources/static/js/admin-banner-form.js#L1-L11), [admin-member-form.js](file:///D:/moot-court-club/src/main/resources/static/js/admin-member-form.js#L1-L11) & [admin-achievement-form.js](file:///D:/moot-court-club/src/main/resources/static/js/admin-achievement-form.js#L1-L11): Bổ sung cờ chống khởi tạo trùng `window.__bannerFormInitialized`, `window.__memberFormInitialized`, `window.__achievementFormInitialized`.

4. **Kiểm thử bổ sung Đợt 2:**
   - [PublicArticleControllerTest.java](file:///D:/moot-court-club/src/test/java/com/mootcourtclub/web/controller/view/portal/PublicArticleControllerTest.java): Xác nhận `GET /tin-tuc?page=abc` trả HTTP `404` với view `error/404`, đồng thời kiểm tra render `.is-invalid` và `<small class="field-error">` khi flash `commentFieldErrors`.
   - [AdminMediaApiControllerTest.java](file:///D:/moot-court-club/src/test/java/com/mootcourtclub/web/controller/api/admin/AdminMediaApiControllerTest.java#L135-L142): Xác nhận `GET /api/admin/media?page=abc` trả JSON `400` với `E001`.
   - [PublicCommentControllerTest.java](file:///D:/moot-court-club/src/test/java/com/mootcourtclub/web/controller/view/portal/PublicCommentControllerTest.java): Xác nhận thông báo lỗi validation Tiếng Việt và `commentFieldErrors` chứa đủ key `authorName`, `authorEmail`, `content`.

---

## 3. Kết quả Kiểm thử Tự động Toàn Hệ thống (Sau lần sửa cuối)

Lệnh chạy: `.\mvnw.cmd -B clean test "-Dtest=!MootCourtClubApplicationTests"`
- **Tổng số lớp test chạy:** `39` lớp (`225` test case)
- **Thất bại (Failures):** `0`
- **Lỗi (Errors):** `0`
- **Bỏ qua (Skipped):** `0`
- **Kết quả:** **`BUILD SUCCESS`**

| Nhóm kiểm thử | Số lớp | Tổng số test | Kết quả |
| :--- | :---: | :---: | :---: |
| `config/` (`DataInitializerTest`, `SecurityConfigTest`) | 2 | 6 | Pass (`6/6`) |
| `controller/api/admin/` (`AdminMediaApiControllerTest`) | 1 | 6 | Pass (`6/6`) |
| `controller/view/admin/` (11 controller Admin CMS) | 11 | 57 | Pass (`57/57`) |
| `controller/view/portal/` (`PublicArticle`, `PublicClub`, `PublicComment`) | 3 | 22 | Pass (`22/22`) |
| `service/admin/` & `service/impl/` & `CustomUserDetailsServiceTest` | 14 | 71 | Pass (`71/71`) |
| `service/portal/` (`ArticlePublic`, `ClubInfo`, `CommentPublic`) | 3 | 38 | Pass (`38/38`) |
| `template/` (`FragmentTemplateTest`) | 1 | 6 | Pass (`6/6`) |
| `util/` (`HtmlSanitizerUtil`, `RateLimiterUtil`, `SlugUtil`, `Validator`) | 4 | 19 | Pass (`19/19`) |
| **Tổng cộng** | **39** | **225** | **Pass (`225/225`)** |

---

## 4. Hướng dẫn Chuyển giao cho Giai đoạn 7 (Frontend Pha B & Deploy Lead)

1. **Đối với Dev Frontend (Bắt đầu Giai đoạn 7 — Tasks `7.1`–`7.5`):**
   - Toàn bộ 29 template HTML thô trong `src/main/resources/templates/` đã được đóng băng cấu trúc backend (`th:*`, `name`, `th:action`, CSRF, `data-confirm`, `.js-copy-btn`, `.honeypot-field`, Quill IDs).
   - Khi áp giao diện (Pha B): giữ nguyên 100% các thuộc tính backend trên, **0% CSS/JS inline**, không hardcode chuỗi tiếng Việt trong `.js`, cập nhật tên trường chính thức thay cho `[Tên Trường Đại học]` ở `fragments/footer.html` (Task `7.1`), và bổ sung `loading="lazy"` cho các lưới ảnh công khai ở Task `7.5`.
2. **Đối với Lead khi Deploy Production (Task `7.5`):**
   - Bật `server.forward-headers-strategy=native` (hoặc `framework` tùy reverse proxy Nginx/Cloudflare/Render) để `request.getRemoteAddr()` lấy đúng IP thật cho rate-limit và `currentUrl`/`ogImage` sinh đúng `https://`.
   - Bật `server.servlet.session.cookie.secure=true` trên môi trường HTTPS Production (`QA-09`) và cấu hình `APP_STORAGE_TYPE=cloudinary` (hoặc volume bền vững cho `APP_STORAGE_LOCAL_DIR`).
