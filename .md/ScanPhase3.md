# BÁO CÁO RÀ SOÁT CHUYÊN SÂU — ĐỢT 3 (HẬU `prepareUIPhaseB` — CHẾ ĐỘ CHỈ ĐỌC)

- **Dự án:** Moot Court Club Website & CMS (`D:\moot-court-club`)
- **Ngày thực hiện:** `2026-12-01`
- **Phương pháp & Nguồn dữ liệu:** Chạy lệnh đóng gói từ [cmd.txt](file:///D:/moot-court-club/cmd.txt) (`repomix.cmd --ignore "ui-prototype/**,.mvn/**,mvnw*"`) tạo [repomix-output.xml](file:///D:/moot-court-club/repomix-output.xml) (`228` tệp, `235,713` tokens, `1,016,785` ký tự, security check: `0` tệp nghi vấn), kết hợp quét tĩnh toàn bộ cây mã nguồn `src/` và xác minh kết quả kiểm thử tự động (`231/231`).
- **Phạm vi mã nguồn:** **108 tệp Java** (`src/main/java`), **40 lớp kiểm thử** (`src/test/java`), **30 mẫu HTML Thymeleaf** (`templates/`), **6 tệp JS tĩnh** (`static/js/`), **1 tệp CSS khung** (`global.css`), **9 ảnh SVG mẫu**.
- **Kết luận tổng quan:** **ĐẠT CHUẨN KIẾN TRÚC & BẢO MẬT CAO** — Hệ thống sẵn sàng 100% cho Dev Frontend tích hợp **Pha B (`Tasks 7.1`–`7.5`)**; tồn tại **0 lỗi chặn** và **5 điểm nợ kỹ thuật/lưu ý vận hành mức nhẹ** được ghi nhận chi tiết tại Mục 3.

---

## 1. Bảng Kiểm toán Tổng hợp Toàn Hệ thống (Đợt 3)

| Nhóm tiêu chí | Trạng thái | Kết quả quan sát thực tế |
| :--- | :---: | :--- |
| Cách ly tầng Controller (`16` controllers) | **Đạt (100%)** | `0` import `repository.*`, `0` JPA `@Entity`, `0` `PrintWriter`. Chỉ `AdminArticleController` và `AdminCommentController` import enum `ArticleStatus` / `CommentStatus`. |
| Chuẩn `Logger` & `static` state (`108` files) | **Đạt (100%)** | `0` `System.out` / `System.err` / `printStackTrace`. `0` biến mutable `static` ngoài package `util/` (`RateLimiterUtil.REQUEST_LOGS` nằm trong `util/` dùng `ConcurrentHashMap`). |
| Từ điển hằng số & thông báo (`65 = 65`) | **Đạt (100%)** | Khớp 1-1 tuyệt đối giữa `65` mã `SXXX`/`EXXX`/`DEXXX`/`MSG_` trong `CommonConstants`, `AdminConstants`, `PortalConstants` và `65` key trong `messages.properties`, `messages_admin.properties`, `messages_portal.properties` (`0` thiếu, `0` dư, `0` trùng). |
| Truy vấn CSDL, N+1 & SQLi (`QA-07`) | **Đạt (100%)** | `0` `createNativeQuery` / nối chuỗi SQL; toàn bộ phân trang trên `ArticleRepository`, `CommentRepository`, `MediaFileRepository` dùng `@EntityGraph` hoặc `JOIN FETCH` kèm `countQuery` tách biệt; `ArticlePublicService` dùng JPA `Specification` + `Subquery` + `escapeLike`; `open-in-view=false`. |
| Xác thực, Phân quyền, CSRF & Session (`QA-06`, `QA-09`) | **Đạt (100%)** | `/admin/**` & `/api/admin/**` khóa chặt bởi `ROLE_ADMIN`; tách JSON `401`/`403` cho `/api/**` và redirect `/admin/login` cho View; `CustomUserDetailsService` ánh xạ `isActive` → `.disabled(!enabled)`; BCrypt cost 10; CSRF bật toàn bộ form/API; cookie `HttpOnly`, `SameSite=lax`, timeout `30m`. |
| Chống XSS & Chuẩn hóa Quill HTML (`QA-08`) | **Đạt (100%)** | `th:utext` chỉ xuất hiện ở `public/about.html` và `public/article_detail.html` (đều đã lọc qua `HtmlSanitizerUtil.sanitize(...)`). Đợt `8.2` chuyển `<ol><li data-list="bullet">` sang `<ul><li>` **trước** `Jsoup.clean(Safelist)` nên không suy giảm bảo mật XSS; chuẩn hóa `\u00A0`; bình luận thoát mã 100% qua `th:text`. |
| Upload ảnh 2 tầng & Path Traversal (`QA-10`) | **Đạt (100%)** | Client (`window.MootCourtClient`) chặn tức thì ảnh `> 5MB`, rỗng hoặc sai định dạng ở `media_list.html` và Modal `article_form.html`, đồng thời chặn kéo/dán `data:image/` vào Quill. Server giữ `max-file-size=5MB`, nới `max-request-size=20MB` & `server.tomcat.max-swallow-size=20MB` để trả `E009` thay vì `ERR_CONNECTION_RESET`; `Validator.validateImageFile` kiểm tra 4 lớp kèm Magic Bytes; `LocalFileStorageService` xác minh `canonicalPath`. |
| Chống Spam & Quyền riêng tư (`FR-03.03`, `BR-01`) | **Đạt (100%)** | `RateLimiterUtil` (`3` bình luận / `5` phút / IP, có auto `cleanUp` khi `> 1000` key); honeypot `.honeypot-field` (`E205`); `PublicCommentResponse` không lộ `authorEmail` / `clientIp`; `PublicCommentController` hỗ trợ `commentFieldErrors` từng trường. |
| Xử lý lỗi & Che dấu chi tiết kỹ thuật (`QA-11`) | **Đạt (100%)** | `whitelabel.enabled=false`, `include-stacktrace=never`, `include-message=never`; đủ `templates/error/403.html`, `404.html`, `500.html` độc lập null-safe; `MethodArgumentTypeMismatchException` trả `404` View / `400` JSON `E001`. |
| Tách rời HTML / CSS / JS & Bảo vệ thao tác (`30` HTML, `6` JS) | **Đạt (100%)** | `0` CSS/JS inline trong `30` file `.html`; `0` ký tự non-ASCII / tiếng Việt hardcode trong `6` file `.js`; toàn bộ hành động xóa/lưu sửa/đổi trạng thái/duyệt-ẩn/cài đặt/đổi mật khẩu/đăng xuất Admin đều có `data-confirm`. |
| Bộ kiểm thử tự động (`39/40` lớp chạy offline) | **Đạt (`231/231`)** | `.\mvnw.cmd -B clean test "-Dtest=!MootCourtClubApplicationTests"` pass `231/231` (`BUILD SUCCESS`, `18.269 s`). |

---

## 2. Xác minh các Cải tiến mới từ Task 8 (`prepareUIPhaseB`) & Bảo vệ Upload

1. **Hợp đồng dữ liệu bổ sung cho Pha B (An toàn, Additive 100%):**
   - [ExecutiveMemberResponse.java](file:///D:/moot-court-club/src/main/java/com/mootcourtclub/web/dto/portal/ExecutiveMemberResponse.java) & [ClubInfoService.java](file:///D:/moot-court-club/src/main/java/com/mootcourtclub/web/service/portal/ClubInfoService.java): Thêm `initials` hỗ trợ ký tự Unicode tiếng Việt (`Đặng Quang Huy` → `ĐH`).
   - [AchievementYearGroupResponse.java](file:///D:/moot-court-club/src/main/java/com/mootcourtclub/web/dto/portal/AchievementYearGroupResponse.java) & [PublicClubController.java](file:///D:/moot-court-club/src/main/java/com/mootcourtclub/web/controller/view/portal/PublicClubController.java#L72-L78): Truyền song song `achievementGroups` và `achievements` tại `/thanh-tuu`.
   - [PortalLayoutModelAdvice.java](file:///D:/moot-court-club/src/main/java/com/mootcourtclub/web/controller/view/portal/PortalLayoutModelAdvice.java#L37-L66) & [header.html](file:///D:/moot-court-club/src/main/resources/templates/fragments/header.html#L8-L31): Truyền `activeMenu` cho `th:aria-current="page"` và hỗ trợ `hideHeaderFlash` tránh in lặp thông báo trên trang chi tiết bài viết.
2. **Bảo vệ Upload 2 tầng & Quill Hardening:**
   - [main.js](file:///D:/moot-court-club/src/main/resources/static/js/main.js#L1-L195) (`window.MootCourtClient`): Dùng chung cho cả [media_list.html](file:///D:/moot-court-club/src/main/resources/templates/admin/media_list.html#L11-L27), [article_form.html](file:///D:/moot-court-club/src/main/resources/templates/admin/article_form.html#L161-L269), [admin-article-form.js](file:///D:/moot-court-club/src/main/resources/static/js/admin-article-form.js) và [admin-settings-form.js](file:///D:/moot-court-club/src/main/resources/static/js/admin-settings-form.js).
   - [application.properties](file:///D:/moot-court-club/src/main/resources/application.properties#L23-L26): `max-file-size=5MB`, `max-request-size=20MB`, `server.tomcat.max-swallow-size=20MB`.
3. **Đồng bộ Admin CMS & Trang 403:**
   - [403.html](file:///D:/moot-court-club/src/main/resources/templates/error/403.html) sẵn sàng cho lỗi phân quyền/CSRF; [comment_list.html](file:///D:/moot-court-club/src/main/resources/templates/admin/comment_list.html#L68-L75) sửa nhãn `"Xem bài viết"` → `"Sửa bài viết"` và gắn badge `.badge--*` đồng bộ trên `article_list.html`, `comment_list.html`, `banner_list.html`, `member_list.html`.

---

## 3. Phân tích Chuyên sâu: Nợ Kỹ thuật & Lưu ý Vận hành (Không chặn Pha B)

1. **Thông báo Validation viết cứng trong 9 Request DTO (`dto/admin/` + `CommentCreateRequest` — `L7`):**
   - **Quan sát:** Có `59` annotation `@NotBlank`, `@Size`, `@Email`, `@Min`, `@Pattern` trên 9 lớp Request DTO (`AchievementSaveRequest`, `ArticleSaveRequest`, `BannerSaveRequest`, `CategorySaveRequest`, `ChangePasswordRequest`, `ClubSettingsUpdateRequest`, `ExecutiveMemberSaveRequest`, `TagSaveRequest`, `CommentCreateRequest`) vẫn dùng chuỗi tiếng Việt trực tiếp (`message = "..."`) thay vì mã khóa `{EXXX}` từ `messages*.properties`.
   - **Đánh giá:** Không gây lỗi chức năng hay bảo mật (vì ứng dụng chỉ dùng Tiếng Việt), nhưng chưa đồng bộ hoàn toàn với quy chuẩn không hardcode thông báo trong Java của `Rule.md`. Nên giữ nguyên trong Giai đoạn 7 để không làm lệch test/template, cân nhắc chuẩn hóa ở đợt bảo trì sau nếu cần hỗ trợ đa ngôn ngữ.
2. **Xóa ảnh trong Thư viện chưa kiểm tra ảnh đang được tham chiếu (`MediaService.deleteMedia` — `E6`):**
   - **Quan sát:** [MediaService.java](file:///D:/moot-court-club/src/main/java/com/mootcourtclub/web/service/admin/MediaService.java#L72-L86) xóa thẳng bản ghi DB + tệp vật lý khi Admin xác nhận xóa, chưa kiểm tra URL ảnh đó có đang gắn làm `thumbnail_url` bài viết, `image_url` banner/thành tựu, `avatar_url` thành viên hay nằm trong HTML bài viết/giới thiệu.
   - **Đánh giá:** Đáp ứng đúng yêu cầu MVP hiện tại (có hộp thoại confirm), nhưng nếu Admin xóa nhầm ảnh đang dùng sẽ tạo ảnh hỏng trên trang công khai. Khuyến nghị cân nhắc bổ sung cảnh báo kiểm tra tham chiếu sau Giai đoạn 7.
3. **Quill CDN & Bảo mật chuỗi cung ứng (`admin_layout.html`):**
   - **Quan sát:** [admin_layout.html](file:///D:/moot-court-club/src/main/resources/templates/fragments/admin_layout.html#L11-L52) nạp `quill@2.0.3` CSS/JS từ `cdn.jsdelivr.net` chưa có thuộc tính `integrity` (Subresource Integrity — SRI) và chưa có fallback local.
   - **Đánh giá:** Chạy tốt khi có Internet; ở bước đóng gói Production (Task `7.5`) nên bổ sung `integrity="sha384-..."` + `crossorigin="anonymous"` hoặc lưu kèm file tĩnh nội bộ nếu CMS dùng trong mạng hạn chế.
4. **Cấu hình Bắt buộc khi Deploy VPS / Production (`Task 7.5`):**
   - Phải bật `SERVER_FORWARD_HEADERS_STRATEGY=native` sau Nginx/Cloudflare để `RateLimiterUtil` (`BR-01`) không gộp toàn bộ khách truy cập về cùng một IP proxy `127.0.0.1` và `ogImage`/`currentUrl` sinh đúng `https://`.
   - Chỉ bật `SERVER_SERVLET_SESSION_COOKIE_SECURE=true` khi đã cài SSL HTTPS (nếu chạy HTTP thuần để test sẽ không giữ được cookie đăng nhập Admin).
   - Đặt `client_max_body_size 20M;` trên Nginx để khớp `spring.servlet.multipart.max-request-size=20MB` và `server.tomcat.max-swallow-size=20MB`.
   - Thay `[Tên Trường Đại học]` trong DB/footer bằng tên trường chính thức và đổi mật khẩu tài khoản `admin` ngay khi đưa lên môi trường thật.
5. **Phạm vi kiểm thử tự động (`MootCourtClubApplicationTests`):**
   - `231/231` test Unit/MockMvc đều xanh sau chỉnh sửa cuối cùng; riêng [MootCourtClubApplicationTests.java](file:///D:/moot-court-club/src/test/java/com/mootcourtclub/web/MootCourtClubApplicationTests.java) (`@SpringBootTest` kiểm tra boot toàn context + `ddl-auto=validate` với PostgreSQL thật) cần chạy trong môi trường có PostgreSQL `localhost:5432/club_website_db` (GitHub Actions CI `.github/workflows/ci.yml` hoặc máy dev/VPS có DB chạy sẵn).
