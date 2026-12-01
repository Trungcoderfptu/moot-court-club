# BÁO CÁO BÀN GIAO CHUẨN BỊ PHA B (`prepareUIPhaseB` — GỬI DEV FRONTEND)

- **Ngày chốt:** `2026-12-01`
- **Nhánh gốc:** `main` (đã merge PR #3 Pha A `ui-prototype/` và hoàn tất **Task 6.2** + **Task 8.1–8.5**)
- **Trạng thái kiểm thử Backend hiện tại:** `.\mvnw.cmd -B clean test "-Dtest=!MootCourtClubApplicationTests"` đạt **`231/231` test case pass 100%** (`39` lớp test, `BUILD SUCCESS`), `0` inline CSS/JS trong `templates/`, `0` chuỗi tiếng Việt hardcode trong `static/js/*.js`.
- **Trạng thái mở khóa:** **ĐÃ SẴN SÀNG CHO PHA B (`Tasks 7.1`–`7.5`)**. Dev Frontend kéo `main` mới nhất, tạo nhánh `feat/ui-integration` và triển khai tuần tự theo hướng dẫn bên dưới.

---

## 1. Quyết định chính thức của Lead cho các câu hỏi trong `ui-prototype/NOTES-PHA-B.md`

### 1.1. Các mục Frontend hỏi trực tiếp (`B7`, `B8`, `P19`, `P23`, `Header`)
| Mã mục | Câu hỏi / Tình huống | Quyết định đã chốt | Việc Dev Frontend cần làm ở Pha B |
| :---: | :--- | :--- | :--- |
| **`B7` & `B6`** | Trang Thành tựu nhóm theo năm & nhãn vàng `"Giải nổi bật"` | **Chốt nhóm theo năm** như `ui-prototype/achievements.html`. **Bỏ nhãn `"Giải nổi bật"` (`B6`)** vì CSDL chưa có cột `is_featured`. | Dùng biến model mới `achievementGroups` (`List<AchievementYearGroupResponse>` với `group.year` và `group.items`) trong `templates/public/achievements.html` (Task `7.2`). Không render badge `"Giải nổi bật"`. |
| **`B8`** | Liên kết mạng xã hội khác ngoài Facebook (`FR-01.05`) | **Chỉ giữ Facebook** ở giai đoạn này (chưa thêm khóa CSDL mới). | Hiển thị link Facebook từ `clubInfo?.contactFacebook` trên trang Liên hệ và Footer. |
| **`P19`** | Có hiển thị Tên tác giả ở Chi tiết bài viết không | **Không hiển thị tác giả**, giữ đúng như bản tĩnh `ui-prototype/article_detail.html` và `FR-02.04`. | Không cần thêm vùng tác giả ở `article_detail.html` (Task `7.3`). |
| **`P23` & `P10`** | Footer có khối liên hệ & mạng xã hội (`FR-01.01`) | **Đồng ý bổ sung** vào `templates/fragments/footer.html` từ biến `clubInfo` đã có sẵn qua `PortalLayoutModelAdvice`. | Đọc `clubInfo?.clubShortIntro`, `clubInfo?.contactEmail`, `clubInfo?.contactFacebook`, `clubInfo?.contactAddress` với kiểm tra null-safe (`th:if="${clubInfo != null}"`). Trang lỗi `error/*.html` giữ độc lập, không nhúng fragment cần DB (`P21`). |
| **`Header` (`H1`, `H2`, `L4`)** | Menu con / Dropdown 2 tầng hay giữ 6 mục phẳng | **Chốt giữ 6 mục phẳng chuẩn `SRS EI-01`** (không làm dropdown menu con ở đợt này). Đồng ý đổi nhãn mục menu thứ 2 từ `"Về chúng tôi"` thành `"Giới thiệu"`. | Đổi text menu thành `"Giới thiệu"` trong `fragments/header.html` và `fragments/footer.html` ở Task `7.1` (giữ nguyên trang `/ve-chung-toi` mang tiêu đề `"Về chúng tôi"` theo `FR-01.02`). |

### 1.2. Các mục khác đã chốt & xử lý xong từ phía Backend
| Mã mục | Nội dung đã xử lý / chốt | Chi tiết sử dụng cho Pha B |
| :---: | :--- | :--- |
| **`B4`** | Thiếu ảnh Thành viên BCN hiển thị 2 chữ cái đầu | `ExecutiveMemberResponse` đã có thêm `initials` (VD: `"Đặng Quang Huy"` → `"ĐH"`). Trên `members.html` (Task `7.2`), dùng `th:text="${member.initials}"` khi `member.avatarUrl` rỗng. |
| **`P9`** | Đánh dấu mục menu đang mở trên Header | `PortalLayoutModelAdvice` đã tự truyền `activeMenu` (`home`, `about`, `members`, `achievements`, `articles`, `contact`) và `fragments/header.html` đã gắn sẵn `th:aria-current`. Frontend giữ nguyên logic `th:aria-current` này khi thay khung CSS header. |
| **`P15`** | Flash Message bị hiện 2 lần ở `article_detail.html` | `PublicArticleController.articleDetail(...)` đã đặt `hideHeaderFlash = true` và `fragments/header.html` đã ẩn flash khi `hideHeaderFlash == true`. Thông báo gửi bình luận chỉ hiện 1 lần ngay tại `#comments`. |
| **`P6`** | Tin nổi bật lặp ở Tin mới nhất trên Trang chủ | **Giữ nguyên** `getLatestArticles()` (chưa loại bài nổi bật) để tránh mục *"Tin mới nhất"* bị rỗng khi DB mẫu chỉ có 3 bài xuất bản đều đang đánh dấu nổi bật. |
| **`P2` & `P1`** | Trang chủ khi trống banner / trống bài viết | Giữ các thông báo trống trong `templates/public/home.html` và áp class `.empty-state`; Frontend có thể cân nhắc bổ sung hero fallback từ `clubInfo?.clubName` & `clubInfo?.clubShortIntro` khi `#lists.isEmpty(banners)` (chú ý không xóa các block `th:if` hiện có mà chỉ làm đẹp giao diện). |
| **`E1` & `E2`** | Quill 2 biến danh sách chấm thành danh sách số & `&nbsp;` | `HtmlSanitizerUtil.sanitize(...)` đã tự động chuẩn hóa `<ol><li data-list="bullet">` (kể cả danh sách trộn) về `<ul><li>` chuẩn HTML **trước khi** chạy Safelist Jsoup (không giảm bảo mật XSS), đồng thời chuẩn hóa `\u00A0` (`&nbsp;`) thành khoảng trắng thường. |
| **`A9` & `A10`** | Quill nhảy con trỏ khi mở form sửa & thiếu nhãn accessibility | `window.MootCourtClient` trong `static/js/main.js` đã bổ sung `loadQuillInitialHtml(quill, html)` (`clipboard.convert` + `setContents(..., "silent")`) và `enhanceQuillAccessibility(editorEl, quill)`; `article_form.html` & `settings_form.html` đã gắn đủ `data-labelledby` và `data-label-*`. |
| **`A3`** | Link `"Xem bài viết"` ở `/admin/comments` mở nhầm form sửa | Đã đổi nhãn thành `"Sửa bài viết"` trong `templates/admin/comment_list.html`. |
| **`A4`** | Class badge trạng thái trong Admin | Đã gắn sẵn `class="badge"` và `th:classappend` (`badge--success`, `badge--warning`, `badge--danger`, `badge--featured`) khớp 1-1 với `ui-prototype/css/components/badges.css` trên `article_list.html`, `comment_list.html`, `banner_list.html`, `member_list.html`. |
| **`A6`** | Đề xuất đổi tên cột / nhãn kỹ thuật Admin (`Dashboard`, cột `ID`, `Slug`...) | **Tạm giữ nguyên** text & cột bảng hiện tại để bảo toàn 100% test và đối chiếu nghiệm thu; chỉ bọc `.data-table-wrap` và thêm `data-label` responsive ở Task `7.4`. *(Riêng `D1`–`D5`: đã sửa `D1` và `D4` trong `DATABASE.sql`; phần `D3` thay ảnh placeholder sáng màu từ `ui-prototype/images/` sang `static/images/placeholders/` Frontend copy sang ở Task `7.2`; giữ `[Tên Trường Đại học]` chờ Lead điền tên chính thức).* |
| **`TC-AUTH-06`** | Trang báo lỗi 403 Tiếng Việt | Đã tạo mới `templates/error/403.html` đồng bộ mẫu `404.html` & `500.html`. |

---

## 2. Quy tắc kỹ thuật BẮT BUỘC khi tích hợp Pha B (`Tasks 7.1`–`7.5`)

1. **Tuyệt đối KHÔNG chép đè `src/main/resources/static/js/main.js`:**
   - Bản `static/js/main.js` trên `main` đang chứa `window.MootCourtClient` gồm:
     - `validateImageInput` & `applyFileValidationFeedback` (bảo vệ upload ảnh 2 tầng cho `form.js-image-upload-form` ở `media_list.html` và `#modal-media-file` ở `article_form.html`).
     - `hardenQuillAgainstRawImages` (chặn kéo/dán ảnh Base64 cỡ lớn vào Quill).
     - `loadQuillInitialHtml` & `enhanceQuillAccessibility`.
     - `bindConfirmAndSubmitGuard()` & `bindCopyButtons()`.
   - Khi làm Task `7.1`, Frontend phải **gộp** các hàm UI mới (`initNavToggle`, `initModal`, `initToast`, hộp `<dialog id="confirm-dialog">` của `admin.js`, `initSubmitState`) vào `main.js` hiện có, giữ nguyên cờ `window.__appInitialized`.
2. **Giữ nguyên 100% hợp đồng Backend trên HTML (`templates/`):**
   - Không sửa/xóa các thuộc tính `th:*`, `name="..."`, `th:action`, token CSRF, `data-confirm`, `.js-image-upload-form`, các thuộc tính `data-max-size-bytes` / `data-msg-*` trên `#media-file-input` và `#modal-media-file`, `<small id="media-file-error">`, `.honeypot-field` (`honeypot`), `commentFieldErrors` (`.is-invalid`, `small.field-error`), hay các ID phục vụ Quill & Modal (`#quill-editor`, `#settings-quill-editor`, `#media-picker-dialog`, `#modal-media-grid`).
   - Nút sao chép liên kết ở `article_detail.html` (`Task 7.3`): giữ nguyên bộ thuộc tính của `main` (`.js-copy-btn`, `data-copy-text`, `data-msg-copied`, `data-msg-copy-error`, `.copy-feedback`). Nếu muốn bật thêm Toast khi sao chép, gọi vào listener hiện tại mà không xóa `.copy-feedback`.
3. **Trang lỗi (`error/403.html`, `404.html`, `500.html`):**
   - Nếu đưa giao diện header/footer vào trang lỗi ở Task `7.4`, phải viết phần header/footer tĩnh ngay trong trang lỗi hoặc đảm bảo **không** phụ thuộc `clubInfo`/truy vấn CSDL khi CSDL đang lỗi (`P21`).
4. **Chuẩn chung (Kiểm tra trước khi mở PR):**
   - **0% CSS inline (`style="..."`)** và **0% JS inline (`onclick="..."`)**.
   - **0% chuỗi tiếng Việt hardcode trong `.js`** (toàn bộ chữ hiển thị đọc từ `data-*` trên HTML).
   - Bổ sung `loading="lazy"` ở Task `7.5` và kiểm thử Responsive trên Desktop (`>= 1280px`), Tablet (`768px–1024px`), Mobile (`360px–430px`) không tràn ngang.

---

## 3. Danh sách toàn bộ các file đã tác động trong Task 8 (`prepareUIPhaseB`)

### Tài liệu quy chuẩn & CSDL (`Task 8.4`–`8.5`)
- `.agent/WorkList.md` *(thêm và hoàn thành Task `8.1`–`8.5`)*
- `.agent/Learning.md` *(ghi nhật ký từng task `8.1`–`8.5`)*
- `.agent/Rule.md` *(cập nhật 3 lớp `*Constants` và danh sách file được phép commit)*
- `.agent/TeamPlan.md` *(đồng bộ quy định Pha B, gộp `main.js` và định dạng commit)*
- `DATABASE/DATABASE.sql` *(sửa `mime_type` `image/svg+xml` cho 2 bản ghi `.svg` mẫu và bỏ `<h2>Về chúng tôi</h2>` mở đầu trong `about_us_html`)*
- `preparePhaseB_REPORT.md` *(tạo mới — báo cáo này)*

### Java Backend (`Task 8.1`–`8.2`)
- `src/main/java/com/mootcourtclub/web/dto/portal/ExecutiveMemberResponse.java` *(thêm `initials`)*
- `src/main/java/com/mootcourtclub/web/dto/portal/AchievementYearGroupResponse.java` *(tạo mới — nhóm thành tựu theo năm)*
- `src/main/java/com/mootcourtclub/web/service/portal/ClubInfoService.java` *(tính `initials` theo locale `vi-VN`)*
- `src/main/java/com/mootcourtclub/web/controller/view/portal/PublicClubController.java` *(truyền thêm `achievementGroups` tại `/thanh-tuu`)*
- `src/main/java/com/mootcourtclub/web/controller/view/portal/PortalLayoutModelAdvice.java` *(tự động truyền `activeMenu`)*
- `src/main/java/com/mootcourtclub/web/controller/view/portal/PublicArticleController.java` *(gán `hideHeaderFlash = true` tại `/tin-tuc/{slug}`)*
- `src/main/java/com/mootcourtclub/web/util/HtmlSanitizerUtil.java` *(chuyển `<ol><li data-list="bullet">` sang `<ul><li>`, bỏ `span.ql-ui` rỗng, chuẩn hóa `\u00A0` trước/sau `Jsoup.clean`)*

### Templates & Static JS (`Task 8.1`–`8.3`)
- `src/main/resources/templates/fragments/header.html` *(gắn `th:aria-current` theo `activeMenu` và điều kiện `!(hideHeaderFlash == true)`)*
- `src/main/resources/templates/error/403.html` *(tạo mới — trang lỗi 403 Tiếng Việt)*
- `src/main/resources/templates/admin/article_form.html` *(gắn `id="article-content-label"` và bộ `data-label-*` cho `#quill-editor`)*
- `src/main/resources/templates/admin/settings_form.html` *(gắn `id="settings-about-us-label"` và bộ `data-label-*` cho `#settings-quill-editor`)*
- `src/main/resources/templates/admin/comment_list.html` *(đổi `"Xem bài viết"` → `"Sửa bài viết"` và gắn badge trạng thái `.badge--*`)*
- `src/main/resources/templates/admin/article_list.html`, `banner_list.html`, `member_list.html` *(gắn badge trạng thái `.badge--*`)*
- `src/main/resources/static/js/main.js` *(bổ sung `loadQuillInitialHtml` và `enhanceQuillAccessibility` vào `window.MootCourtClient`)*
- `src/main/resources/static/js/admin-article-form.js` & `admin-settings-form.js` *(sử dụng `loadQuillInitialHtml` & `enhanceQuillAccessibility`)*

### Kiểm thử tự động (`Task 8.1`–`8.3`)
- `src/test/java/com/mootcourtclub/web/service/portal/ClubInfoServiceTest.java`
- `src/test/java/com/mootcourtclub/web/controller/view/portal/PublicClubControllerTest.java`
- `src/test/java/com/mootcourtclub/web/controller/view/portal/PublicArticleControllerTest.java`
- `src/test/java/com/mootcourtclub/web/controller/view/admin/AdminCommentControllerTest.java`
- `src/test/java/com/mootcourtclub/web/template/FragmentTemplateTest.java`
- `src/test/java/com/mootcourtclub/web/util/HtmlSanitizerUtilTest.java`

---

## 4. Kết quả kiểm thử xác nhận sau cùng
- `.\mvnw.cmd -B clean test "-Dtest=!MootCourtClubApplicationTests"`: **`Tests run: 231, Failures: 0, Errors: 0, Skipped: 0`** trên **39 lớp kiểm thử** (`BUILD SUCCESS` — thời gian `18.269 s`; riêng `MootCourtClubApplicationTests` yêu cầu PostgreSQL chạy ở `localhost:5432` nên được loại trừ bằng `-Dtest=!MootCourtClubApplicationTests`).
- Quét `src/main/resources/static/js/*.js`: **0** ký tự non-ASCII / tiếng Việt hardcode.
- Quét `src/main/resources/templates/**/*.html`: **0** CSS/JS inline (`style=`, `onclick=`, `onchange=`, `onsubmit=`, `javascript:`).
