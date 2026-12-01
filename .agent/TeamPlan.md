# KẾ HOẠCH PHÂN CÔNG & QUY ƯỚC LÀM VIỆC NHÓM — MOOT COURT CLUB

> **Trạng thái nền tảng hiện tại:** Đã hoàn tất **Task 1.1 → Task 2.1** trên nhánh `main` (Spring Boot 4.1.3, JDK 17, Neon PostgreSQL, 11 Entity, 11 Repository, 3 bộ Constants/Messages, Layout Fragment thô, `SecurityConfig` đã mở route Public & pass 20/20 test).

---

## 1. Tổng quan phân công 3 vai trò (24 Task còn lại)

| Vai trò | Nhánh Git | Danh sách mã Task trong `.agent/WorkList.md` | Thời điểm bắt đầu |
| :--- | :--- | :--- | :--- |
| **Lead (Admin & Lõi)** | `feat/admin-auth-media`<br>`feat/admin-cms` | `2.2`, `2.3`, `2.4`, `4.1`, `4.2`, `4.3`, `4.7`, `5.2`, `6.2`, `7.5` *(phần đóng gói & Deploy)* | Chạy tiếp ngay sau `2.1` |
| **Dev Public** | `feat/portal-core`<br>`feat/admin-club-info` | **Đợt 1:** `3.1`, `3.2`, `3.3`, `3.4`, `3.5`, `5.1`, `6.1`<br>**Đợt 2 (hỗ trợ CRUD):** `4.4`, `4.5`, `4.6` | **Đợt 1:** Bắt đầu ngay sau `2.1`<br>**Đợt 2:** Sau khi xong Đợt 1 & Lead merge `2.2`–`2.4` |
| **Dev Frontend** | `feat/ui-prototype`<br>`feat/ui-integration` | **Pha A (Giao diện tĩnh):** Làm ngay trong `ui-prototype/`<br>**Pha B (Ráp Thymeleaf):** `7.1`, `7.2`, `7.3`, `7.4`, `7.5` *(phần Responsive & tối ưu hiển thị)* | **Pha A:** Bắt đầu **ngay hôm nay**<br>**Pha B:** Sau khi Backend chốt `6.2` |

---

## 2. Hướng dẫn chi tiết cho DEV PUBLIC

### 2.1. Thiết lập môi trường (làm 1 lần)
1. Cài **JDK 17** (kiểm tra `JAVA_HOME`), **VS Code** (hoặc IntelliJ) và **GitHub Desktop**.
2. Clone repo từ GitHub, tạo nhánh mới từ `main`: `feat/portal-core`.
3. Tạo file `src/main/resources/application-local.properties` theo mẫu `application-local.properties.example`, dán 5 dòng cấu hình nhánh DB Neon riêng mà Lead cấp *(tuyệt đối không commit file này)*.
4. Chạy thử trong PowerShell:
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
   .\mvnw.cmd spring-boot:run
   ```
   Mở `http://localhost:8080` thấy trả về 404 (không bị đẩy sang trang đăng nhập) là môi trường đã sẵn sàng.

### 2.2. Lãnh thổ code (Chống xung đột tuyệt đối)
* **Được phép tạo/sửa (Đợt 1):**
  * Java: `controller/view/portal/`, `service/portal/`, `dto/portal/`, `util/RateLimiterUtil.java`, `util/PortalConstants.java`
  * Tài nguyên: `src/main/resources/messages_portal.properties`, `templates/public/`, `templates/error/`, `templates/fragments/header.html`, `templates/fragments/footer.html`
* **Được phép tạo/sửa thêm (Đợt 2 — Task `4.4`, `4.5`, `4.6`):**
  * Chỉ tạo mới các class/file riêng của 3 module này trong `controller/view/admin/`, `service/admin/`, `dto/admin/`, `templates/admin/` (`Banner*`, `ExecutiveMember*`/`AdminMember*`, `Achievement*`, `ClubSettings*`). Không sửa file của các module khác.
* **KHÔNG tự ý sửa:** `pom.xml`, `DATABASE/DATABASE.sql`, `entity/`, `repository/`, `config/`, `exception/`, `CommonConstants.java`, `AdminConstants.java`, `messages.properties`, `messages_admin.properties`. Nếu cần thêm truy vấn mới ở `Repository`, nhắn Lead bổ sung lên `main` trước.

### 2.3. Ánh xạ chi tiết từng Task trong `.agent/WorkList.md`

| Đợt | Mã Task | Công việc cốt lõi & Lưu ý kỹ thuật |
| :---: | :---: | :--- |
| **1** | **Task 3.1** | Tạo Response DTO trong `dto/portal/` (`BannerResponse`, `ExecutiveMemberResponse`, `AchievementResponse`, `ClubInfoResponse`, `ArticleCardResponse`) và `service/portal/ClubInfoService.java`. Dùng sẵn các Repository hiện có. |
| **1** | **Task 3.2** | Tạo `controller/view/portal/PublicClubController.java` (`/`, `/ve-chung-toi`, `/ban-chu-nhiem`, `/thanh-tuu`, `/lien-he`) và 5 file HTML thô trong `templates/public/`. Tạo thêm 1 `@ControllerAdvice(basePackages = "com.mootcourtclub.web.controller.view.portal")` (vd: `PortalLayoutModelAdvice`) để tự đổ thông tin CLB động vào `header.html` và `footer.html` cho mọi trang Public. |
| **1** | **Task 3.3** | Tạo `CategoryResponse`, `TagResponse`, `PageResponse<T>` trong `dto/portal/` và `service/portal/ArticlePublicService.java`. Chỉ lấy bài `PUBLISHED`, dùng `Pageable` (mặc định 9–10 bài/trang) và `Specification` của `ArticleRepository` để lọc kết hợp `categorySlug`, `tagSlug`, `keyword`. |
| **1** | **Task 3.4** | Tạo `controller/view/portal/PublicArticleController.java` (`/tin-tuc`, `/danh-muc/{slug}`, `/the/{slug}`) và `templates/public/article_list.html`. |
| **1** | **Task 3.5** | Tạo `dto/portal/ArticleDetailResponse.java`, bổ sung endpoint `/tin-tuc/{slug}` và `templates/public/article_detail.html`. Tăng `view_count` có kiểm tra danh sách ID đã xem trong `HttpSession` (chống F5 tăng ảo); truyền đủ `pageTitle`, `metaDescription`, `ogImage` vào `public_layout.html`. |
| **1** | **Task 5.1** | Tạo `util/RateLimiterUtil.java` (chặn > 3 bình luận / 5 phút theo IP/session), `dto/portal/CommentCreateRequest`, `PublicCommentResponse` (tuyệt đối không trả `author_email`, `client_ip`), `service/portal/CommentPublicService.java`, `controller/view/portal/PublicCommentController.java`. Cập nhật `article_detail.html`: hiển thị bình luận `APPROVED` phân trang 20/trang (`createdAt DESC`), **bắt buộc dùng `th:text`** (cấm `th:utext`) và có trường honeypot ẩn. |
| **1** | **Task 6.1** | Tạo `templates/error/404.html` và `templates/error/500.html` (HTML thô tiếng Việt, có link về `/`) khớp với `GlobalViewExceptionHandler`. |
| **2** | **Task 4.4** | Kéo `main` (đã có `FileStorageService` của Task 2.3), tách nhánh `feat/admin-club-info`. Làm CRUD Banner (`/admin/banners`), bật/tắt `is_active`, sắp xếp `display_order`. |
| **2** | **Task 4.5** | Làm CRUD Ban chủ nhiệm (`/admin/members`) và Thành tựu (`/admin/achievements`). |
| **2** | **Task 4.6** | Làm trang cập nhật Thông tin CLB & Về chúng tôi (`/admin/settings`). Bắt buộc lọc XSS cho `about_us_html` qua `HtmlSanitizerUtil` trước khi lưu. |

### 2.4. Lưu ý bắt buộc với Dev Public
* Đọc kỹ `.agent/Rule.md`: **Controller cấm tuyệt đối import `Entity` hoặc `Repository`**, chỉ nhận/trả DTO; dùng `AppException` + mã lỗi trong `PortalConstants` & `messages_portal.properties`; cấm `System.out.println`.
* **Giai đoạn HTML thô sơ:** Chỉ dùng thẻ HTML ngữ nghĩa cơ bản (`<nav>`, `<main>`, `<section>`, `<article>`, `<form>`, `<table>`, `<ul>`) và kế thừa `public_layout.html` (hoặc `admin_layout.html` ở Đợt 2). Tuyệt đối không viết CSS trang trí, không CSS/JS inline.
* Với dữ liệu bài viết mẫu, các ảnh placeholder đã tạo sẵn trong `/images/placeholders/*.svg`.

---

## 3. Hướng dẫn chi tiết cho DEV FRONTEND

Để bạn bắt tay vào việc ngay hôm nay mà không bị đè code Thymeleaf của Backend, công việc chia thành **2 Pha rõ ràng**:

### 3.1. Pha A — Dựng bộ giao diện tĩnh độc lập (Bắt đầu NGAY HÔM NAY)
* **Nhánh Git:** `feat/ui-prototype` (tách từ `main`).
* **Vùng làm việc duy nhất:** Thư mục `ui-prototype/` ở gốc dự án *(tuyệt đối chưa sửa bất kỳ file nào trong `src/`)*. Không cần cài Java hay kết nối Neon — chỉ cần mở trực tiếp bằng trình duyệt hoặc extension Live Server trong VS Code.
* **Phong cách & Yêu cầu thiết kế:**
  * Cảm hứng học thuật: **CityUHK School of Law** (`https://www.cityu.edu.hk/en/slw/`).
  * Bảng màu Luật (định nghĩa bằng CSS Variables trong `variables.css`): **Xanh Navy, Đỏ đô, Vàng đồng, Trắng**.
  * Font hỗ trợ Tiếng Việt tốt (`Inter` / `Be Vietnam Pro`), cỡ chữ nội dung `>= 16px`, độ tương phản đạt chuẩn **WCAG 2.1 AA**.
  * Ảnh thẻ bài viết (Card) đồng nhất tỷ lệ **`16:9`**, khoảng trắng thoáng, dễ quét mắt.
* **Danh sách màn hình cần hoàn thiện ở Pha A (khớp 1-1 với Giai đoạn 7):**
  1. **Design System:** `variables.css`, `base.css`, các component chuẩn: Button, Card 16:9, Badge/Tag, Pagination, Flash/Toast Message, Form Input + hiển thị lỗi theo từng trường, Modal.
  2. **Nhóm Public (8 màn hình):**
     * `header` (logo, menu ngang, ô tìm kiếm, Hamburger menu Mobile) & `footer`.
     * `home.html`: Hero Banner/Slider lớn sắc nét + Giới thiệu ngắn + 3 Tin nổi bật + 6 Tin mới nhất.
     * `about.html`, `members.html` (thẻ thành viên phong cách Our People), `achievements.html` (bố cục mốc thời gian timeline), `contact.html` (email, Facebook, địa chỉ — không có form liên hệ).
     * `article_list.html`: Bộ lọc danh mục/thẻ nổi bật trạng thái đang chọn, thanh tìm kiếm, lưới bài viết, phân trang.
     * `article_detail.html`: Cột đọc văn bản tối ưu chiều rộng & khoảng cách dòng, ảnh tự co giãn, Breadcrumb, bài liên quan, nút chia sẻ Facebook, nút sao chép link hiện Toast, khu vực danh sách & form bình luận.
     * `404.html` & `500.html`: Trang báo lỗi đồng bộ nhận diện CLB.
  3. **Nhóm Admin CMS (5 mẫu màn hình):**
     * `login.html`: Màn hình đăng nhập gọn, chuyên nghiệp.
     * `admin_layout`: Sidebar điều hướng + Topbar + nút Đăng xuất + vùng Flash Message.
     * `dashboard.html`: Các thẻ thống kê số liệu + bảng Top 5 bài nhiều lượt xem.
     * Mẫu bảng danh sách CRUD (bộ lọc trên đầu, bảng dữ liệu, nút Sửa/Đổi trạng thái/Xóa, phân trang).
     * Mẫu form soạn thảo bài viết (vùng nhúng Quill Editor) + **Modal Thư viện ảnh** dạng lưới chọn ảnh/upload.

### 3.2. Pha B — Ráp giao diện vào Spring Boot / Thymeleaf (Sau khi Backend xong Task `6.2`)
Khi Lead thông báo đã đóng băng toàn bộ file HTML thô trong `templates/`, bạn kéo `main` mới, tạo nhánh `feat/ui-integration` và triển khai lần lượt **5 Task Giai đoạn 7** trong `.agent/WorkList.md`:

| Mã Task | Công việc tích hợp cụ thể |
| :---: | :--- |
| **Task 7.1** | Copy CSS/JS từ `ui-prototype/` vào `src/main/resources/static/css/` và `static/js/`. Hoàn thiện `public_layout.html`, `header.html`, `footer.html`, `main.js` (giữ cờ bảo vệ `window.__appInitialized`, xử lý Hamburger menu & Toast). |
| **Task 7.2** | Áp giao diện cho Trang chủ & 4 trang Giới thiệu: `home.html`, `about.html`, `members.html`, `achievements.html`, `contact.html`. |
| **Task 7.3** | Áp giao diện cho Cổng Tin tức & Bình luận: `article_list.html`, `article_detail.html` (nút sao chép link hiện Toast, hiển thị lỗi từng trường form bình luận). |
| **Task 7.4** | Áp giao diện cho toàn bộ khu vực Admin (`admin_layout.html`, `login.html`, `dashboard.html`, các trang danh sách/form, `media_list.html` + Modal chọn ảnh) và trang lỗi `error/404.html`, `error/500.html`. |
| **Task 7.5** *(phần Frontend)* | Bổ sung `loading="lazy"` cho ảnh trong lưới tin tức, thành tựu, thư viện ảnh; kiểm thử không vỡ khung / không tràn ngang trên 3 kích thước: **Desktop (`>= 1280px`)**, **Tablet (`768px–1024px`)**, **Mobile (`360px–430px`)**. *(Phần đóng gói `.jar`/Dockerfile/Deploy HTTPS do Lead xử lý).* |

### 3.3. Quy tắc sống còn cho Dev Frontend (Áp dụng cả Pha A & Pha B)
* **0% CSS inline (`style="..."`)** và **0% JS inline (`onclick="..."`)**.
* **Không hardcode chữ tiếng Việt trong file `.js`** (ví dụ thông báo "Đã sao chép liên kết"): phải đặt ở thuộc tính `data-*` trên HTML rồi JS đọc ra.
* **Khi sang Pha B (ráp vào `templates/` & `static/`):**
  * Được phép thêm phần tử/thẻ bọc giao diện (`<div>`, `<section>`, nút hamburger, icon, logo, toast, `data-*`, `aria-*`, `class="..."`) theo quyết định Lead ngày 29/11.
  * **Tuyệt đối không xóa, không đổi tên** bất kỳ thuộc tính `th:*`, thuộc tính `name="..."` của `<input>`/`<select>`/`<textarea>`, đường dẫn `th:action`, thẻ `<form>` đăng xuất CSRF, lớp `.js-image-upload-form` / `.js-copy-btn`, hay cấu trúc Quill (`#quill-editor`, `#settings-quill-editor`, Modal thư viện ảnh).
  * **Bắt buộc GỘP vào `static/js/main.js` hiện có (không chép đè)** để bảo toàn `window.MootCourtClient` (bảo vệ upload ảnh 2 tầng, Quill accessibility/chống nhảy con trỏ), xác nhận form và nút copy.

---

## 4. Quy tắc Git, Pull Request & Cập nhật `WorkList.md` / `Learning.md`

1. **Không push trực tiếp lên `main`:** Luôn code trên nhánh tính năng riêng (định dạng commit chuẩn: `type(scope): mô tả ngắn gọn`, ví dụ `feat(ui): ...`, `fix(ui): ...`). Làm xong từng cụm 1–3 task thì mở **Pull Request** về `main` (chờ GitHub Actions chạy `mvnw test` xanh để Lead duyệt và Merge).
2. **Kéo code mới mỗi ngày:** Trước khi bắt đầu phiên làm việc, bấm **Fetch origin → Merge `main` into current branch** trên GitHub Desktop.
3. **Tự cập nhật `WorkList.md`:** Khi hoàn thành Task của mình và kiểm tra chạy ổn, bạn được đánh dấu `[x]` và thêm `[DONE]` vào đúng dòng Task đó (không tự sửa phần Quy tắc chung hoặc Task của người khác).
4. **Tự cập nhật `Learning.md`:** Chỉ viết nối thêm vào **cuối file** và gắn nhãn vai trò ngay ở tiêu đề mục để dễ đọc khi gộp nhánh:
   * Ví dụ: `### 2026-11-30 — [PORTAL] Task 3.1: DTO & ClubInfoService`
   * Hoặc: `### 2026-11-30 — [UI] Pha A: Hoàn thiện Design System & Public Prototype`
   * *(Nếu GitHub báo conflict ở cuối file `Learning.md` lúc tạo PR, chỉ cần giữ lại cả 2 đoạn nhật ký là xong).*