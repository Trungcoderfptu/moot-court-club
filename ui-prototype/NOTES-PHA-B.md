# Ghi chú Pha B: việc cần Lead và Dev Public xử lý

Gom các vấn đề Dev Frontend phát hiện khi dựng giao diện tĩnh (Pha A). Phát hiện mới được ghi thêm vào đúng nhóm, đánh số tiếp. Xử lý xong thì ghi **[Xong]** ở đầu cột "Vấn đề"; mới xong một phần thì ghi **[Một phần]** và nêu việc còn lại.

Cập nhật lần cuối: 01/12/2026. Đã đối chiếu với `preparePhaseB_REPORT.md` và code trên `main` tại commit `deb92af` (đọc code, chưa chạy ứng dụng). Pha B làm trên nhánh `feat/ui-integration`.

## Tóm tắt cho Lead

Các mục còn mở sau báo cáo bàn giao, xếp theo ưu tiên. Mã trong ngoặc trỏ tới dòng chi tiết ở các bảng bên dưới.

1. **Header** (Lead, BA): để làm sau. Báo cáo chốt 6 mục phẳng, chưa nhắc dải menu navy, biểu tượng ngôi nhà và breadcrumb mà khách muốn. (H3, mục 7)
2. **Xóa an toàn** (Lead): chốt có khóa "Xuất bản", "Ẩn", "Chuyển nháp", "Đăng xuất" khi không có JavaScript không. (A8)
3. **Màu nhãn "Đã ẩn"** (Lead, trước Task 7.4). (A11)
4. **Trình soạn thảo** (Lead và Dev Public): tiêu đề h1 và khối mã, `alt` của ảnh, nút chèn ảnh ở trang Cài đặt, cảnh báo xóa ảnh đang dùng. (E3, E4, E6, E7)
5. **Giới hạn nhập liệu ở admin** (Dev Public): banner, ảnh thành viên, năm đạt giải. (B1, B2, B5, B7)
6. **Câu chữ và trạng thái public** (Dev Public): trang liên hệ, tóm tắt kết quả lọc, vòng lặp số trang. (B9, P12, P7)
7. **Lỗi bỏ trống ở trang đăng nhập** (Lead). (A2)
8. **Dữ liệu mẫu** (Lead): đuôi "(Moot Court Club)", tên trường chưa điền. (D2, D5)
9. **Tài liệu và mã thông báo** (Lead): `CONTRIBUTING.md`, tên lớp `Constants`, `cmd.txt`, thông báo viết cứng trong DTO. (L2, L3, L6, L7)

## 1. Backend

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| B1 | CSDL và `BannerSaveRequest` cho tiêu đề 200 ký tự, phụ đề 500. Giao diện chỉ hiện tiêu đề 2 dòng trên desktop và phụ đề 4 dòng, phần thừa bị cắt "…". Trên điện thoại tiêu đề không bị cắt nên hero rất cao. | `home.html`; `admin/banner_form.html` | Dev Public giới hạn trong form và validate: tiêu đề tối đa khoảng 40 ký tự, phụ đề khoảng 130 ký tự (ước tính theo ảnh chụp ở 375px và 1280px). |
| B2 | Ảnh banner được hiển thị theo khung 16:9. Ảnh rộng hơn bị cắt hai bên; khi khối chữ cao, ảnh còn bị cắt thêm. Form banner chưa có hướng dẫn. | `home.html`; `admin/banner_form.html` | Ghi hướng dẫn ở form: ảnh tỉ lệ 16:9, nên rộng từ 1280px. |
| B3 | **[Xong]** Bảng `banners` không có trường nhãn nút. Template trên `main` viết cố định "Xem chi tiết" và chỉ hiện khi có `targetUrl`. | `public/home.html` | Không cần làm thêm. |
| B4 | **[Một phần]** Lead đã thêm trường `initials` (tính ở `ClubInfoService`); template `members.html` chưa dùng. | `public/members.html` | Task 7.2: in `member.initials` khi `avatarUrl` rỗng. |
| B5 | Ảnh thành viên hiển thị khung vuông 1:1; ảnh khác tỉ lệ bị cắt. `bio` không giới hạn độ dài ở CSDL lẫn `ExecutiveMemberSaveRequest`. | `public/members.html`; `admin/member_form.html` | Ghi hướng dẫn tải ảnh vuông, đầu người ở giữa; giới hạn mô tả khoảng 200 ký tự. |
| B6 | **[Xong]** Lead chốt bỏ nhãn "Giải nổi bật" vì bảng `achievements` không có cột đánh dấu. Template trên `main` không in nhãn; bản tĩnh vẫn còn. | `public/achievements.html`; `admin/achievement_form.html` | Task 7.2 không in nhãn. |
| B7 | **[Một phần]** Lead chốt nhóm theo năm; `PublicClubController` đã đưa `achievementGroups` (`group.year`, `group.items`) vào model. Template trên `main` còn in danh sách phẳng. `achievedYear` vẫn là chuỗi tự do, form chưa bắt buộc ảnh. | `public/achievements.html`; `admin/achievement_form.html` | Task 7.2 dùng `achievementGroups`; thẻ thiếu ảnh vẫn in `.card__media`. Dev Public: form yêu cầu năm 4 chữ số và có ảnh minh họa. |
| B8 | **[Xong]** SRS FR-01.05 yêu cầu "các liên kết mạng xã hội khác", nhưng `club_settings` chỉ có `contact_facebook`. Lead chốt đợt này chỉ giữ Facebook. | `public/contact.html`, footer | Footer và trang liên hệ chỉ hiện Facebook. |
| B9 | **[Một phần]** Trang liên hệ không có form gửi tin nhắn (đúng SRS FR-01.05). Mục thiếu thông tin hiện "Đang cập nhật", bản tĩnh thì ẩn cả thẻ. | `public/contact.html` | Chốt một cách. Nếu giữ "Đang cập nhật" thì Pha B thêm kiểu cho trạng thái này; nếu ẩn thẻ thì phải sửa `th:if`. |
| B10 | **[Xong]** Bốn trang `/admin/banners`, `/admin/members`, `/admin/achievements`, `/admin/settings` đã có controller và template. | `fragments/admin_layout.html` | Không cần làm thêm. |

## 2. Trình soạn thảo

Quill 2.0.3 dùng cho form bài viết (`admin-article-form.js`) và trang Cài đặt CLB (`admin-settings-form.js`). Cả hai lấy nội dung bằng `quill.root.innerHTML`, rồi Service lọc qua `HtmlSanitizerUtil`. Phần hành vi của Quill chưa chạy thử. E1 chỉ xảy ra nếu đổi sang `getSemanticHTML()` hoặc người soạn dán nội dung có `&nbsp;`.

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| E1 | **[Xong]** `HtmlSanitizerUtil` đã đổi `&nbsp;` thành khoảng trắng thường trước khi lưu (có unit test, chưa thử trên trình duyệt). | `public/about.html`, `public/article_detail.html` | Không cần làm thêm. |
| E2 | **[Xong]** `HtmlSanitizerUtil` đã đổi danh sách chấm của Quill (`<ol><li data-list="bullet">`) thành `<ul>` trước khi lọc (có unit test, chưa thử trên trình duyệt). | form bài viết, form cài đặt, `public/about.html`, `public/article_detail.html` | Thử trên ứng dụng thật: tạo, lưu, mở lại một danh sách chấm. |
| E3 | **[Một phần]** Hai thanh công cụ đã không có màu, cỡ chữ, font, video. Còn h1 (trùng cấp với tiêu đề trang) và khối mã có thể mất định dạng sau khi lọc. | form bài viết, form cài đặt | Bỏ h1, chỉ giữ h2, h3; thử khối mã, nếu mất định dạng thì bỏ nút. |
| E4 | Ảnh chèn bằng `insertEmbed` chỉ có đường dẫn, không có `alt`, người dùng trình đọc màn hình không biết nội dung ảnh. | form bài viết | Modal chọn ảnh yêu cầu nhập mô tả và ghi vào `alt`. |
| E5 | Trang canh lề ảnh theo class `ql-align-*` trên đoạn chứa ảnh (không class: trái; giữa: ảnh được rộng hơn cột chữ; phải; đều hai bên). Thuộc tính `style` và class trên `<img>` bị bộ lọc bỏ. | `public/about.html`, `public/article_detail.html` | Giữ canh lề kiểu class mặc định của Quill, không chuyển sang kiểu `style`. |
| E6 | Xóa ảnh trong thư viện không kiểm tra ảnh đang được dùng. Ảnh hỏng nhưng còn `width`, `height` sẽ chừa khoảng trống lớn bằng cỡ ảnh. | `public/about.html`, `public/article_detail.html`; thư viện ảnh | Cảnh báo khi xóa ảnh đang được dùng trong nội dung. |
| E7 | Thanh công cụ ở trang Cài đặt CLB không có nút chèn ảnh (chỉ có liên kết), nên admin không thêm được ảnh vào trang Về chúng tôi như bản tĩnh. | `admin/settings_form.html`, `public/about.html` | Lead chốt; nếu cần ảnh thì dùng chung modal chọn ảnh của form bài viết. |

## 3. Dữ liệu mẫu

File `DATABASE/DATABASE.sql` và ảnh mẫu trong `src/` (Lead). Sửa dữ liệu mẫu chỉ có tác dụng với cơ sở dữ liệu nạp lại.

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| D1 | **[Xong]** `about_us_html` không còn mở đầu bằng `<h2>Về chúng tôi</h2>`. | `public/about.html` | Cơ sở dữ liệu đã nạp trước đó cần chạy lại hoặc sửa trong `/admin/settings`. |
| D2 | Tiêu đề banner đầu và `club_name` còn đuôi "(Moot Court Club)"; tiêu đề banner dài 3 dòng trên desktop. | `public/home.html` | Đổi thành "Câu lạc bộ Phiên tòa Giả định". |
| D3 | **[Một phần]** Ảnh trong `static/images/placeholders/` nền đậm (navy, đỏ), làm trang tối và đỏ. | `public/home.html`, các trang có ảnh | Lead giao Frontend chép bản trung tính cùng tên từ `ui-prototype/images/` ở Task 7.2. |
| D4 | **[Xong]** `media_files` đã ghi `image/svg+xml` cho các file `.svg`. | thư viện ảnh | Không cần làm thêm. |
| D5 | Địa chỉ liên hệ còn `[Tên Trường Đại học]` (cả trong `footer.html`). | footer, `public/contact.html` | Lead điền tên trường thật. |

## 4. Cần thống nhất với Dev Public

Tên class và thuộc tính trong cột "Đề xuất" là phần Pha B sẽ làm theo code trên `main`.

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| P1 | **[Một phần]** Template đã có câu cho trạng thái trống, khác bản tĩnh; link "Xem tất cả tin tức" luôn hiện. Lead chốt giữ câu và áp class `.empty-state`. | `public/home.html` | Task 7.2 thêm class `.empty-state`. |
| P2 | **[Một phần]** Không có banner thì trang chủ hiện "Hiện chưa có banner hiển thị."; bản tĩnh dùng hero chữ. Lead cho phép thêm hero dự phòng từ `clubInfo`, giữ các khối `th:if` hiện có. | `public/home.html` | Task 7.2 quyết định có làm hero dự phòng không. |
| P3 | **[Xong]** Template hiện "Thông tin giới thiệu đang được cập nhật." khi `aboutUsHtml` rỗng. | `public/about.html` | Pha B thêm class `.prose` cho thẻ chứa nội dung và `.empty-state` cho câu trống. |
| P4 | **[Xong]** Ảnh đại diện đã có `th:if` trên `<img>`. | các trang có card | Pha B thêm thẻ bọc `.card__media` quanh `<img>`. |
| P5 | **[Xong]** `ArticleCardResponse` có đủ `title`, `slug`, `summary`, `thumbnailUrl`, `categoryName`, `publishedAt`, `viewCount`, thêm `id`, `categorySlug`. | `public/home.html`, `public/article_list.html` | Không cần làm thêm. |
| P6 | **[Xong]** Tin mới nhất có thể lặp tin nổi bật. Lead chốt giữ nguyên để mục không bị trống. | `public/home.html` | Không cần làm thêm. |
| P7 | **[Một phần]** `PageResponse<T>` có `content`, `page` (từ 0), `currentPage` (từ 1), `totalPages`, `totalElements`, `hasNext`, `hasPrevious`. Model dùng `pageData` và `commentsPage`; URL đếm trang từ 1 (`page`, `commentPage`). Mới có trang trước, trang sau, chưa có số trang. | `public/article_list.html`, bình luận ở `public/article_detail.html` | Pha B dùng đúng các tên này. Muốn có nút số trang thì thống nhất vòng lặp với Dev Public; chưa có thì hiện "n / tổng". |
| P8 | `header.html`, `footer.html`, `public_layout.html` chưa đổi từ khi dựng khung. Pha B sẽ thêm thẻ bọc, nút menu, icon, logo (Lead đã duyệt). | mọi trang public | Báo trước khi sửa và chốt thứ tự merge. |
| P9 | **[Xong]** `PortalLayoutModelAdvice` truyền `activeMenu`; `header.html` đã có `th:aria-current`. | mọi trang public | Giữ nguyên khi làm giao diện header (H3). |
| P10 | **[Xong]** `PortalLayoutModelAdvice` đưa `clubInfo` vào model. Footer chưa dùng; trang lỗi và view từ trình xử lý lỗi có thể không có biến này. | footer mọi trang public | Pha B in thông tin từ `clubInfo` và luôn xử lý trường hợp `null`. |
| P11 | **[Xong]** Lọc theo `/danh-muc/{slug}`, `/the/{slug}`, thêm `?keyword=`; link phân trang giữ `keyword` qua `baseUrl`. | `public/article_list.html` | Không cần làm thêm. |
| P12 | **[Một phần]** Model có `keyword`, `currentCategory`, `currentTag`. Template chưa có câu tóm tắt "Kết quả cho từ khóa …"; thông báo không có kết quả chưa kèm link về `/tin-tuc` (link "Tất cả bài viết" nằm ở form tìm kiếm). | `public/article_list.html` | Chốt ai thêm câu tóm tắt (cần `th:text`) và link. |
| P13 | **[Xong]** Form bình luận dùng `authorName`, `authorEmail`, `content`; honeypot tên **`honeypot`**, có giá trị thì trả `E205`. Bản tĩnh đã dùng cùng tên. | `public/article_detail.html` | Pha B giữ `th:field` của template. |
| P14 | **[Xong]** Nội dung bình luận in bằng `th:text` ngay trong thẻ `<p>`. | `public/article_detail.html` | Pha B thêm class `.comment__content`, không chèn xuống dòng hay thụt lề thừa trong thẻ. |
| P15 | **[Xong]** Trang chi tiết đặt `hideHeaderFlash = true`, header ẩn thông báo nên chỉ còn ở khu bình luận (chưa thử trên ứng dụng thật). Lỗi từng trường dùng `.field-error`, `.is-invalid`. | `public/article_detail.html`, `fragments/header.html` | Task 7.3 viết kiểu theo `.field-error` (bản tĩnh dùng `.field__error`). |
| P16 | **[Xong]** Nút sao chép dùng `.js-copy-btn`, `data-copy-text`, `data-msg-copied`, `data-msg-copy-error`, thông báo ở `.copy-feedback`; có cách dự phòng khi không có HTTPS. | `public/article_detail.html` | Pha B dùng bộ tên này, bỏ `data-copy-link`, `data-copy-success`, `data-copy-error` của bản tĩnh; không cần `.toast` cho nút này. |
| P17 | **[Xong]** Controller đưa `currentUrl` và `ogImage` dạng địa chỉ tuyệt đối vào model. | `public/article_detail.html` | Khi triển khai sau proxy, kiểm lại hai địa chỉ này (Task 7.5). |
| P18 | **[Xong]** Bài liên quan, thẻ, ảnh bìa đều có `th:if`. | `public/article_detail.html` | Không cần làm thêm. |
| P19 | **[Xong]** SRS mục 3.2.2 nhắc hiển thị tác giả, nhưng FR-02.04 không có. Lead chốt không hiển thị tác giả. | `public/article_detail.html` | Không cần làm thêm. |
| P20 | **[Xong]** Trang lỗi dùng `th:href="@{/...}"` cho CSS và link. | `error/404.html`, `error/500.html` | Pha B giữ đường dẫn dạng này khi thêm ảnh, JS. |
| P21 | **[Xong]** Trang lỗi đứng riêng, không dùng header, footer hay truy vấn CSDL; thông báo lấy từ file messages, không in chi tiết kỹ thuật. | `error/404.html`, `error/500.html` | Bản tĩnh có header và footer: nếu đưa vào ở Pha B thì viết thẳng vào trang lỗi, không nhúng fragment cần dữ liệu. |
| P22 | `static/js/main.js` trên `main` và `ui-prototype/js/main.js` cùng dùng cờ `window.__appInitialized`. Bản `main` có `window.MootCourtClient`, hộp xác nhận, chống bấm đúp, nút sao chép, kiểm tra ảnh mà trang admin đang dùng. `global.css` có `.is-hidden`, `.is-invalid`, `.field-error`, `.required-mark`, `.honeypot-field`. | `static/js/`, `static/css/` | Pha B gộp phần của bản tĩnh vào `main.js` hiện có, không chép đè; giữ nguyên các class trên. |
| P23 | FR-01.01 yêu cầu footer có thông tin liên hệ và liên kết mạng xã hội. `fragments/footer.html` trên `main` chỉ có dòng bản quyền và 3 link điều hướng. | `fragments/footer.html` | Pha B thêm khối liên hệ như bản tĩnh, lấy từ `clubInfo` (P10). Cần thêm `th:*` dùng dữ liệu backend nên thống nhất với Dev Public trước. |

## 5. Tài liệu và Git (Lead)

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| L1 | **[Xong]** Push `feat/ui-prototype` bị từ chối (403) với tài khoản `duongduong4192-tech`. | Git | Đã được cấp quyền và push ngày 29/11. |
| L2 | **[Một phần]** `Rule.md`, `TeamPlan.md` đã ghi được commit `ui-prototype/` và phạm vi sửa template ở Pha B; chưa ghi quyết định bỏ qua `CONTRIBUTING.md`. | `.agent/` | Lead ghi thêm hoặc cập nhật `CONTRIBUTING.md`. |
| L3 | **[Một phần]** `Rule.md` đã nêu 3 lớp hằng số ở mục mã thông báo, nhưng một số dòng khác vẫn ghi `Constants`. | `.agent/Rule.md` | Sửa nốt cho khớp code. |
| L4 | **[Một phần]** SRS (EI-01) gọi mục menu thứ hai là "Giới thiệu". Bản tĩnh đã đổi ở menu header và footer; `header.html`, `footer.html` trên `main` còn "Về chúng tôi". | menu public | Pha B đổi chữ menu (báo trước, xem P8). Tên trang giữ "Về chúng tôi" theo FR-01.02. |
| L5 | **[Xong]** `TeamPlan.md` đã ghi định dạng commit `type(scope): mô tả`. | Git | Không cần làm thêm. |
| L6 | **[Một phần]** `Rule.md` đã cho phép `.md/`, `before startup.txt`, `preparePhaseB_REPORT.md`. Còn `cmd.txt` ở gốc, ngoài danh sách. | Git | Xóa hoặc chuyển `cmd.txt`. |
| L7 | Thông báo validate viết cứng trong 9 request DTO (8 trong `dto/admin/`, thêm `CommentCreateRequest`), trái `Rule.md` (mã thông báo tập trung). | `dto/admin/`, `dto/portal/` | Chuyển sang mã trong các lớp hằng số và nội dung trong file messages. |

## 6. Khu vực quản trị

Đối chiếu SRS (FR-04.x, EI-03, EI-05, QA-03) với template trong `templates/admin/` khi lập kế hoạch Pha A lượt 2 (đọc code, chưa chạy ứng dụng). Xóa ảnh đang dùng (FR-04.05) và chèn ảnh ở trang giới thiệu đã ghi ở E6, E7.

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| A1 | EI-05 yêu cầu trạng thái đang tải khi gửi biểu mẫu. Bản `main.js` trên `main` chỉ khóa nút, không đổi chữ hay hiện dấu hiệu đang xử lý. | `admin/login.html`, `admin/article_form.html`, các form admin | Pha B thêm `data-loading-text` vào nút và gộp phần xử lý vào `main.js` (xem P22). Báo Lead vì là file dùng chung. |
| A2 | EI-05 yêu cầu lỗi tiếng Việt ngay tại trường. Trang đăng nhập chỉ có thông báo chung từ server và `required` của trình duyệt (chữ theo ngôn ngữ trình duyệt). | `admin/login.html` | Giữ thông báo chung khi sai tài khoản (không tiết lộ trường nào sai). Pha B thêm lỗi bỏ trống bằng `data-*`; Lead xác nhận. |
| A3 | **[Xong]** Link ở danh sách bình luận đã đổi nhãn thành "Sửa bài viết". | `admin/comment_list.html` | Không cần làm thêm. |
| A4 | **[Xong]** Lead đã gắn `class="badge"` và `th:classappend` ở 4 trang danh sách. `static/css` chưa có kiểu cho admin. | `admin/article_list.html`, `comment_list.html`, `banner_list.html`, `member_list.html` | Task 7.4 nạp `badges.css` cho admin. |
| A5 | Menu admin không có biến đánh dấu trang đang mở. | `fragments/admin_layout.html` | Frontend đặt `aria-current` bằng JS theo đường dẫn, không cần sửa backend (khác P9). |
| A6 | **[Một phần]** Một số chữ và cột khó hiểu với người không chuyên (QA-03). Lead chốt tạm giữ nguyên chữ và cột. | `admin/*` | Task 7.4 chỉ thêm `.data-table-wrap` và `data-label`. |
| A7 | Lưới ảnh trong modal do `admin-article-form.js` tạo bằng JS, phần tử không có class. Kiểu dáng Pha B phải bám theo cấu trúc `article > img, p, button`. | `admin/article_form.html`, `static/js/admin-article-form.js` | Đổi cấu trúc này thì báo Frontend. |
| A8 | Trên `main`, nếu JavaScript không chạy thì bấm "Xóa" là xóa ngay (suy từ code). Pha A đổi hộp `confirm` sang `<dialog>`: không dùng được `<dialog>` thì hỏi bằng `confirm` của trình duyệt; JavaScript không chạy thì nút xóa bị khóa (`disabled`, chỉ mở khi script đã sẵn sàng), vì lúc đó `confirm` cũng không chạy được. | `fragments/admin_layout.html`, các trang danh sách, `static/js/main.js` | Pha B **gộp** `ui-prototype/js/admin.js` vào `main.js` hiện có, thay phần gọi `window.confirm` trong `bindConfirmAndSubmitGuard`, không chép đè (liên quan P22). Template thêm `disabled data-needs-confirm` vào nút xóa, một `<dialog>` và dòng nhắc trong layout. Báo Lead và Dev Public trước khi sửa. Lead quyết thêm: "Xuất bản", "Ẩn", "Chuyển nháp", "Đăng xuất" hiện chưa bị khóa, không có JavaScript thì vẫn gửi thẳng. |
| A9 | **[Xong]** `main.js` có `enhanceQuillAccessibility`, hai trang soạn thảo đã gắn `data-label-*` (chưa thử trên trình duyệt). | `static/js/admin-article-form.js`, `static/js/admin-settings-form.js` | Không cần làm thêm. |
| A10 | **[Xong]** Nội dung được nạp bằng `loadQuillInitialHtml`, không còn làm nhảy con trỏ (chưa thử trên trình duyệt). | `static/js/admin-article-form.js`, `static/js/admin-settings-form.js` | Không cần làm thêm. |
| A11 | Template mới trên `main` tô nhãn "Đã ẩn" và trạng thái đang tắt bằng `badge--danger` (đỏ); bản tĩnh dùng nhãn trung tính cho "Đã ẩn" vì đỏ đô dành cho hành động và lỗi. | `admin/article_list.html`, `comment_list.html`, `banner_list.html`, `member_list.html` | Lead chốt trước Task 7.4: theo template hoặc đổi sang nhãn trung tính. |

## 7. Header (để làm sau)

Lead đã chốt 6 mục phẳng theo EI-01 trong `preparePhaseB_REPORT.md` và bảo làm header sau. Chưa sửa `header.html`. Bản tĩnh dùng menu một tầng, đủ 6 mục.

**Khách muốn:** header 2 tầng kiểu CityUHK School of Law, gồm:
- dải menu nền navy, chữ trắng;
- biểu tượng ngôi nhà;
- mũi tên ▾ ở mục có menu con;
- menu thả xuống;
- breadcrumb.

**SRS (`.agent/SRS_Website_CauLacBo.docx`):**
- Mục 5.1, đoạn mở đầu: "Thiết kế UI/UX cần tham khảo trực tiếp phong cách và bố cục từ website mẫu CityUHK School of Law (`https://www.cityu.edu.hk/en/slw/`) với các nguyên tắc sau:"
- EI-01: "Thanh đầu trang (Header) rõ ràng gồm khu vực nhận diện logo/tên [Tên Câu lạc bộ], thanh menu ngang phân mục mạch lạc (Trang chủ, Giới thiệu, Ban chủ nhiệm, Thành tựu, Tin tức, Liên hệ) và ô tìm kiếm nhanh tiện lợi."
- EI-01: "Trên thiết bị di động, menu tự động thu gọn thành menu ngăn kéo (Hamburger menu) dễ chạm bằng một tay."

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| H1 | **[Xong]** Lead chốt giữ 6 mục phẳng theo EI-01, không làm menu con ở đợt này; mục thứ hai đổi thành "Giới thiệu". | mọi trang public, `fragments/header.html` | Làm cùng header (H3). |
| H2 | **[Xong]** Không gom nhóm menu. | mọi trang public, SRS | Không cần làm thêm. |
| H3 | Header chưa làm giao diện (Lead bảo làm sau Task 7.1 phần còn lại). Menu trên `main` còn ghi "Về chúng tôi" (L4). | `fragments/header.html`, `static/css/transition.css` | Khi làm: thêm khung `.site-header`, nút menu, logo, đổi chữ "Giới thiệu"; giữ `th:href`, `th:aria-current`, `th:action`, `name="keyword"`, `th:value`, hai khối thông báo với `hideHeaderFlash`; chạy `FragmentTemplateTest`; bỏ phần header trong `transition.css`. |
