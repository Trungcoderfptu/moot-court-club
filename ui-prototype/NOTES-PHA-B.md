# Ghi chú Pha B: việc cần Lead và Dev Public xử lý

Gom các vấn đề Dev Frontend phát hiện khi dựng giao diện tĩnh (Pha A). Phát hiện mới được ghi thêm vào đúng nhóm, đánh số tiếp. Xử lý xong thì ghi **[Xong]** ở đầu cột "Vấn đề"; mới xong một phần thì ghi **[Một phần]** và nêu việc còn lại.

Cập nhật lần cuối: 01/12/2026. Đã đối chiếu với code trên `main` tại commit `ba9e50a` (đọc code, chưa chạy ứng dụng). Task 6.2 đã chốt, HTML thô đã đóng băng để bắt đầu Pha B.

## Tóm tắt cho Lead

Các mục còn mở, xếp theo ưu tiên (mục trên cần trước). Mã trong ngoặc trỏ tới dòng chi tiết ở các bảng bên dưới.

1. **Danh sách chấm** (Lead): theo code, danh sách chấm trong bài viết và trang Về chúng tôi sẽ thành danh sách số sau khi lưu (chưa chạy thử). Cần thử, rồi chốt cách lấy HTML hoặc sửa bộ lọc. (E1–E3)
2. **Xóa an toàn và gộp `main.js`** (Lead): trên `main`, JavaScript không chạy thì bấm "Xóa" là xóa ngay. Pha B gộp hộp xác nhận mới vào `main.js` (chép đè sẽ hỏng trang admin) và thêm thuộc tính vào nút xóa. Chốt thêm có khóa "Xuất bản", "Ẩn", "Chuyển nháp", "Đăng xuất" không; trạng thái đang gửi cũng nằm trong phần gộp này. (A8, P22, A1)
3. **Màu nhãn trạng thái** (Lead và Dev Public, trước Pha B): cho thêm `th:classappend` hay dùng một kiểu trung tính. (A4)
4. **Thông báo hiện hai lần** (Dev Public): trang chi tiết bài viết in thông báo ở cả header và khu bình luận. (P15)
5. **Dữ liệu còn thiếu cho giao diện** (Dev Public): `activeMenu`, `initials`, vòng lặp số trang, thành tựu nhóm theo năm, thông tin liên hệ ở footer. (P9, B4, P7, B7, P23)
6. **Trình soạn thảo cho bàn phím và trình đọc màn hình** (Lead và Dev Public): thiếu nhãn tiếng Việt, mở trang thì con trỏ nhảy vào trình soạn thảo, ảnh chèn không có `alt`; đổi cấu trúc lưới ảnh thì báo Frontend. (A9, A10, E4, A7)
7. **Thao tác dễ nhầm ở admin** (Lead): "Xem bài viết" của bình luận mở form sửa; trang đăng nhập chưa báo lỗi bỏ trống bằng tiếng Việt. (A3, A2)
8. **Trạng thái trống và câu chữ trang public** (Dev Public): trang chủ, liên hệ, danh sách tin khác bản tĩnh. (P1, P2, P6, P12, B9)
9. **Quy tắc nhóm** (Lead): ghi quyết định 29/11 vào `Rule.md` và `TeamPlan.md`; báo nhau trước khi sửa `header.html`, `footer.html`. (L2, P8)
10. **Giới hạn nhập liệu ở admin** (Dev Public): banner, ảnh thành viên, năm đạt giải. (B1, B2, B5, B7)
11. **Chữ và cột ở admin** (Lead): đề xuất đổi cho người không chuyên dễ dùng, ví dụ "Dashboard" thành "Bảng điều khiển", ẩn cột "ID". (A6)
12. **Dữ liệu mẫu** (Lead): tiêu đề trùng, đuôi "(Moot Court Club)", tên trường chưa điền, ảnh nền đậm. (D1–D5)
13. **Giải nổi bật và tác giả** (Lead): chốt có làm hay bỏ. (B6, P19)
14. **Dọn repo và mã thông báo** (Lead): file thừa ở gốc, thông báo viết cứng trong DTO. (L6, L7)

## 1. Backend

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| B1 | CSDL và `BannerSaveRequest` cho tiêu đề 200 ký tự, phụ đề 500. Giao diện chỉ hiện tiêu đề 2 dòng trên desktop và phụ đề 4 dòng, phần thừa bị cắt "…". Trên điện thoại tiêu đề không bị cắt nên hero rất cao. | `home.html`; `admin/banner_form.html` | Dev Public giới hạn trong form và validate: tiêu đề tối đa khoảng 40 ký tự, phụ đề khoảng 130 ký tự (ước tính theo ảnh chụp ở 375px và 1280px). |
| B2 | Ảnh banner được hiển thị theo khung 16:9. Ảnh rộng hơn bị cắt hai bên; khi khối chữ cao, ảnh còn bị cắt thêm. Form banner chưa có hướng dẫn. | `home.html`; `admin/banner_form.html` | Ghi hướng dẫn ở form: ảnh tỉ lệ 16:9, nên rộng từ 1280px. |
| B3 | **[Xong]** Bảng `banners` không có trường nhãn nút. Template trên `main` viết cố định "Xem chi tiết" và chỉ hiện khi có `targetUrl`. | `public/home.html` | Không cần làm thêm. |
| B4 | Thành viên thiếu ảnh hiện 2 chữ cái đầu của họ và tên (Lê Hoàng Nam là "LN"). `ExecutiveMemberResponse` chưa có `initials`, template không in gì khi thiếu ảnh. | `public/members.html` | Dev Public thêm trường `initials`, tính ở `ClubInfoService`. |
| B5 | Ảnh thành viên hiển thị khung vuông 1:1; ảnh khác tỉ lệ bị cắt. `bio` không giới hạn độ dài ở CSDL lẫn `ExecutiveMemberSaveRequest`. | `public/members.html`; `admin/member_form.html` | Ghi hướng dẫn tải ảnh vuông, đầu người ở giữa; giới hạn mô tả khoảng 200 ký tự. |
| B6 | Giao diện có nhãn vàng "Giải nổi bật" nhưng bảng `achievements` không có cột đánh dấu. | `public/achievements.html`; `admin/achievement_form.html` | Lead thêm cột `is_featured` (thay đổi bổ sung). Chưa có cột thì Pha B không in nhãn. |
| B7 | **[Một phần]** Service đã sắp thành tựu theo `achievedYear` giảm dần. Bản tĩnh nhóm theo năm, mỗi năm một lưới thẻ ảnh 16:9 (FR-01.04, EI-02); template trên `main` in danh sách phẳng. `achievedYear` vẫn là chuỗi tự do (tối đa 50 ký tự). | `public/achievements.html`; `admin/achievement_form.html` | Thống nhất trước Pha B: Service trả dữ liệu đã nhóm theo năm, hoặc cho thêm điều kiện `th:*` để in tiêu đề năm. Form yêu cầu năm 4 chữ số và có ảnh minh họa; thẻ thiếu ảnh vẫn in `.card__media`. |
| B8 | SRS FR-01.05 yêu cầu "các liên kết mạng xã hội khác", nhưng `club_settings` chỉ có `contact_facebook`. | `public/contact.html`, footer | Nếu CLB có kênh khác, Lead thêm khóa cấu hình và ô nhập ở `/admin/settings`; chưa có thì chỉ hiện Facebook. |
| B9 | **[Một phần]** Trang liên hệ không có form gửi tin nhắn (đúng SRS FR-01.05). Mục thiếu thông tin hiện "Đang cập nhật", bản tĩnh thì ẩn cả thẻ. | `public/contact.html` | Chốt một cách. Nếu giữ "Đang cập nhật" thì Pha B thêm kiểu cho trạng thái này; nếu ẩn thẻ thì phải sửa `th:if`. |
| B10 | **[Xong]** Bốn trang `/admin/banners`, `/admin/members`, `/admin/achievements`, `/admin/settings` đã có controller và template. | `fragments/admin_layout.html` | Không cần làm thêm. |

## 2. Trình soạn thảo

Quill 2.0.3 dùng cho form bài viết (`admin-article-form.js`) và trang Cài đặt CLB (`admin-settings-form.js`). Cả hai lấy nội dung bằng `quill.root.innerHTML`, rồi Service lọc qua `HtmlSanitizerUtil`. Phần hành vi của Quill chưa chạy thử. E1 chỉ xảy ra nếu đổi sang `getSemanticHTML()` hoặc người soạn dán nội dung có `&nbsp;`.

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| E1 | Nội dung có khoảng trắng bị đổi thành `&nbsp;` sẽ bị ngắt giữa từ (đã thấy khi thử dữ liệu xấu). Một số bản Quill 2 có thể sinh ra như vậy qua `getSemanticHTML()`. CSS chỉ ngăn được tràn trang. | `public/about.html`, `public/article_detail.html` | Kiểm HTML lấy từ trình soạn thảo; nếu có thì đổi `&nbsp;` thành khoảng trắng thường ở Service trước khi lưu. |
| E2 | Danh sách chấm sẽ thành danh sách số: cả hai thanh công cụ có danh sách chấm, Quill 2 ghi cả hai loại bằng `<ol>` kèm `data-list` trong `innerHTML`, mà `HtmlSanitizerUtil` bỏ `data-list`. Mở ra sửa cũng thành danh sách số. Chưa chạy thử. | form bài viết, form cài đặt, `public/about.html`, `public/article_detail.html` | Lead tạo thử một bài và một nội dung giới thiệu có danh sách chấm, lưu rồi mở lại. Nếu lỗi: lấy HTML bằng `getSemanticHTML()` (xem E1), hoặc cho phép `data-list` trong bộ lọc (khi đó CSS trang public và việc nạp lại vào trình soạn thảo phải xử lý theo). |
| E3 | **[Một phần]** Hai thanh công cụ đã không có màu, cỡ chữ, font, video. Còn h1 (trùng cấp với tiêu đề trang) và khối mã có thể mất định dạng sau khi lọc. | form bài viết, form cài đặt | Bỏ h1, chỉ giữ h2, h3; thử khối mã, nếu mất định dạng thì bỏ nút. |
| E4 | Ảnh chèn bằng `insertEmbed` chỉ có đường dẫn, không có `alt`, người dùng trình đọc màn hình không biết nội dung ảnh. | form bài viết | Modal chọn ảnh yêu cầu nhập mô tả và ghi vào `alt`. |
| E5 | Trang canh lề ảnh theo class `ql-align-*` trên đoạn chứa ảnh (không class: trái; giữa: ảnh được rộng hơn cột chữ; phải; đều hai bên). Thuộc tính `style` và class trên `<img>` bị bộ lọc bỏ. | `public/about.html`, `public/article_detail.html` | Giữ canh lề kiểu class mặc định của Quill, không chuyển sang kiểu `style`. |
| E6 | Xóa ảnh trong thư viện không kiểm tra ảnh đang được dùng. Ảnh hỏng nhưng còn `width`, `height` sẽ chừa khoảng trống lớn bằng cỡ ảnh. | `public/about.html`, `public/article_detail.html`; thư viện ảnh | Cảnh báo khi xóa ảnh đang được dùng trong nội dung. |
| E7 | Thanh công cụ ở trang Cài đặt CLB không có nút chèn ảnh (chỉ có liên kết), nên admin không thêm được ảnh vào trang Về chúng tôi như bản tĩnh. | `admin/settings_form.html`, `public/about.html` | Lead chốt; nếu cần ảnh thì dùng chung modal chọn ảnh của form bài viết. |

## 3. Dữ liệu mẫu

File `DATABASE/DATABASE.sql` và ảnh mẫu trong `src/` (Lead). Chưa có thay đổi nào ở các mục này.

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| D1 | `about_us_html` mở đầu bằng `<h2>Về chúng tôi</h2>`, lặp tiêu đề trang. | `public/about.html` | Bỏ dòng này; nội dung bắt đầu từ phần đầu tiên. |
| D2 | Tiêu đề banner đầu và `club_name` còn đuôi "(Moot Court Club)"; tiêu đề banner dài 3 dòng trên desktop. | `public/home.html` | Đổi thành "Câu lạc bộ Phiên tòa Giả định". |
| D3 | Ảnh trong `static/images/placeholders/` nền đậm (navy, đỏ), làm trang tối và đỏ. | `public/home.html`, các trang có ảnh | Thay bằng bản trung tính cùng tên trong `ui-prototype/images/` (đủ cả `article-*`, `achievement-*`, `banner-1`, `member-*`). |
| D4 | `media_files` ghi `mime_type` là `image/png` cho các file `.svg`. | thư viện ảnh | Sửa thành `image/svg+xml` hoặc dùng ảnh mẫu đúng định dạng. |
| D5 | Địa chỉ liên hệ còn `[Tên Trường Đại học]` (cả trong `footer.html`). | footer, `public/contact.html` | Điền tên trường thật. |

## 4. Cần thống nhất với Dev Public

Tên class và thuộc tính trong cột "Đề xuất" là phần Pha B sẽ làm theo code trên `main`.

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| P1 | **[Một phần]** Template đã có câu cho trạng thái trống ("Hiện chưa có tin tức nổi bật.", "Hiện chưa có tin tức mới nhất."), khác bản tĩnh; link "Xem tất cả tin tức" luôn hiện. | `public/home.html` | Pha B thêm class `.empty-state` vào hai thẻ `<p>`. Chốt có ẩn link khi trống không (cần `th:if` mới). |
| P2 | Không có banner thì trang chủ hiện "Hiện chưa có banner hiển thị." dưới mục "Tiêu điểm hoạt động"; tiêu đề trang là "Trang chủ". Bản tĩnh dùng hero chữ với tên CLB. | `public/home.html` | Chốt cách làm: hero chữ lấy `clubInfo.clubName`, `clubInfo.clubShortIntro`. |
| P3 | **[Xong]** Template hiện "Thông tin giới thiệu đang được cập nhật." khi `aboutUsHtml` rỗng. | `public/about.html` | Pha B thêm class `.prose` cho thẻ chứa nội dung và `.empty-state` cho câu trống. |
| P4 | **[Xong]** Ảnh đại diện đã có `th:if` trên `<img>`. | các trang có card | Pha B thêm thẻ bọc `.card__media` quanh `<img>`. |
| P5 | **[Xong]** `ArticleCardResponse` có đủ `title`, `slug`, `summary`, `thumbnailUrl`, `categoryName`, `publishedAt`, `viewCount`, thêm `id`, `categorySlug`. | `public/home.html`, `public/article_list.html` | Không cần làm thêm. |
| P6 | `getLatestArticles` không loại bài nổi bật, "Tin mới nhất" có thể lặp "Tin nổi bật". | `public/home.html` | Loại bài nổi bật đang hiển thị khỏi danh sách mới nhất. |
| P7 | **[Một phần]** `PageResponse<T>` có `content`, `page` (từ 0), `currentPage` (từ 1), `totalPages`, `totalElements`, `hasNext`, `hasPrevious`. Model dùng `pageData` và `commentsPage`; URL đếm trang từ 1 (`page`, `commentPage`). Mới có trang trước, trang sau, chưa có số trang. | `public/article_list.html`, bình luận ở `public/article_detail.html` | Pha B dùng đúng các tên này. Muốn có nút số trang thì thống nhất vòng lặp với Dev Public; chưa có thì hiện "n / tổng". |
| P8 | `header.html`, `footer.html`, `public_layout.html` chưa đổi từ khi dựng khung. Pha B sẽ thêm thẻ bọc, nút menu, icon, logo (Lead đã duyệt). | mọi trang public | Báo trước khi sửa và chốt thứ tự merge. |
| P9 | Menu cần `aria-current="page"` đúng trang; chưa có biến nào cho việc này. | mọi trang public | Thống nhất một biến (ví dụ `activeMenu`) do controller hoặc advice đưa vào model. |
| P10 | **[Xong]** `PortalLayoutModelAdvice` đưa `clubInfo` vào model. Footer chưa dùng; trang lỗi và view từ trình xử lý lỗi có thể không có biến này. | footer mọi trang public | Pha B in thông tin từ `clubInfo` và luôn xử lý trường hợp `null`. |
| P11 | **[Xong]** Lọc theo `/danh-muc/{slug}`, `/the/{slug}`, thêm `?keyword=`; link phân trang giữ `keyword` qua `baseUrl`. | `public/article_list.html` | Không cần làm thêm. |
| P12 | **[Một phần]** Model có `keyword`, `currentCategory`, `currentTag`. Template chưa có câu tóm tắt "Kết quả cho từ khóa …"; thông báo không có kết quả chưa kèm link về `/tin-tuc` (link "Tất cả bài viết" nằm ở form tìm kiếm). | `public/article_list.html` | Chốt ai thêm câu tóm tắt (cần `th:text`) và link. |
| P13 | **[Xong]** Form bình luận dùng `authorName`, `authorEmail`, `content`; honeypot tên **`honeypot`**, có giá trị thì trả `E205`. Bản tĩnh đã dùng cùng tên. | `public/article_detail.html` | Pha B giữ `th:field` của template. |
| P14 | **[Xong]** Nội dung bình luận in bằng `th:text` ngay trong thẻ `<p>`. | `public/article_detail.html` | Pha B thêm class `.comment__content`, không chèn xuống dòng hay thụt lề thừa trong thẻ. |
| P15 | **[Một phần]** Lỗi từng trường đã có (`commentFieldErrors`, `.field-error`, `.is-invalid`), form giữ dữ liệu. Nhưng `SUCCESS_MESSAGE`, `ERROR_MESSAGE` được in ở cả `header.html` và khu bình luận nên hiện hai lần (suy từ template, chưa chạy thử). | `public/article_detail.html`, `fragments/header.html` | Dev Public chốt giữ một chỗ. Pha B viết kiểu cho `.field-error`, `.is-invalid`; bản tĩnh đang dùng `.field__error`. |
| P16 | **[Xong]** Nút sao chép dùng `.js-copy-btn`, `data-copy-text`, `data-msg-copied`, `data-msg-copy-error`, thông báo ở `.copy-feedback`; có cách dự phòng khi không có HTTPS. | `public/article_detail.html` | Pha B dùng bộ tên này, bỏ `data-copy-link`, `data-copy-success`, `data-copy-error` của bản tĩnh; không cần `.toast` cho nút này. |
| P17 | **[Xong]** Controller đưa `currentUrl` và `ogImage` dạng địa chỉ tuyệt đối vào model. | `public/article_detail.html` | Khi triển khai sau proxy, kiểm lại hai địa chỉ này (Task 7.5). |
| P18 | **[Xong]** Bài liên quan, thẻ, ảnh bìa đều có `th:if`. | `public/article_detail.html` | Không cần làm thêm. |
| P19 | SRS mục 3.2.2 nhắc hiển thị tác giả, nhưng FR-02.04 không có. `ArticleDetailResponse` trên `main` không có tác giả, khớp giao diện. | `public/article_detail.html` | Lead xác nhận không hiện tác giả. |
| P20 | **[Xong]** Trang lỗi dùng `th:href="@{/...}"` cho CSS và link. | `error/404.html`, `error/500.html` | Pha B giữ đường dẫn dạng này khi thêm ảnh, JS. |
| P21 | **[Xong]** Trang lỗi đứng riêng, không dùng header, footer hay truy vấn CSDL; thông báo lấy từ file messages, không in chi tiết kỹ thuật. | `error/404.html`, `error/500.html` | Bản tĩnh có header và footer: nếu đưa vào ở Pha B thì viết thẳng vào trang lỗi, không nhúng fragment cần dữ liệu. |
| P22 | `static/js/main.js` trên `main` và `ui-prototype/js/main.js` cùng dùng cờ `window.__appInitialized`. Bản `main` có `window.MootCourtClient`, hộp xác nhận, chống bấm đúp, nút sao chép, kiểm tra ảnh mà trang admin đang dùng. `global.css` có `.is-hidden`, `.is-invalid`, `.field-error`, `.required-mark`, `.honeypot-field`. | `static/js/`, `static/css/` | Pha B gộp phần của bản tĩnh vào `main.js` hiện có, không chép đè; giữ nguyên các class trên. |
| P23 | FR-01.01 yêu cầu footer có thông tin liên hệ và liên kết mạng xã hội. `fragments/footer.html` trên `main` chỉ có dòng bản quyền và 3 link điều hướng. | `fragments/footer.html` | Pha B thêm khối liên hệ như bản tĩnh, lấy từ `clubInfo` (P10). Cần thêm `th:*` dùng dữ liệu backend nên thống nhất với Dev Public trước. |

## 5. Tài liệu và Git (Lead)

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| L1 | **[Xong]** Push `feat/ui-prototype` bị từ chối (403) với tài khoản `duongduong4192-tech`. | Git | Đã được cấp quyền và push ngày 29/11. |
| L2 | `Rule.md` và `TeamPlan.md` chưa ghi các quyết định ngày 29/11 (được commit `ui-prototype/`, bỏ qua `CONTRIBUTING.md`, phạm vi sửa template ở Pha B). `CONTRIBUTING.md` mới chỉ cho phép ảnh mẫu trong `ui-prototype/`. | `.agent/` | Cập nhật hai file để cả nhóm cùng theo. |
| L3 | `Rule.md` còn nhắc một lớp `Constants`, code dùng `CommonConstants`, `AdminConstants`, `PortalConstants`. | `.agent/Rule.md` | Sửa cho khớp code. |
| L4 | **[Một phần]** SRS (EI-01) gọi mục menu thứ hai là "Giới thiệu". Bản tĩnh đã đổi ở menu header và footer; `header.html`, `footer.html` trên `main` còn "Về chúng tôi". | menu public | Pha B đổi chữ menu (báo trước, xem P8). Tên trang giữ "Về chúng tôi" theo FR-01.02. |
| L5 | `TeamPlan.md` không quy định định dạng commit (`CONTRIBUTING.md` có, nhưng đang được bỏ qua). | Git | Ghi rõ trong `TeamPlan.md`; nhánh UI đang dùng `type(scope): mô tả`. |
| L6 | **[Một phần]** `repomix-output.xml` đã gỡ và thêm vào `.gitignore`. Còn `cmd.txt`, `before startup.txt` và thư mục `.md/` trên `main`, ngoài danh sách được commit trong `Rule.md`. | Git | Chuyển hoặc xóa, hoặc bổ sung vào danh sách trong `Rule.md`. |
| L7 | Thông báo validate viết cứng trong 9 request DTO (8 trong `dto/admin/`, thêm `CommentCreateRequest`), trái `Rule.md` (mã thông báo tập trung). | `dto/admin/`, `dto/portal/` | Chuyển sang mã trong các lớp hằng số và nội dung trong file messages. |

## 6. Khu vực quản trị

Đối chiếu SRS (FR-04.x, EI-03, EI-05, QA-03) với template trong `templates/admin/` khi lập kế hoạch Pha A lượt 2 (đọc code, chưa chạy ứng dụng). Xóa ảnh đang dùng (FR-04.05) và chèn ảnh ở trang giới thiệu đã ghi ở E6, E7.

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| A1 | EI-05 yêu cầu trạng thái đang tải khi gửi biểu mẫu. Bản `main.js` trên `main` chỉ khóa nút, không đổi chữ hay hiện dấu hiệu đang xử lý. | `admin/login.html`, `admin/article_form.html`, các form admin | Pha B thêm `data-loading-text` vào nút và gộp phần xử lý vào `main.js` (xem P22). Báo Lead vì là file dùng chung. |
| A2 | EI-05 yêu cầu lỗi tiếng Việt ngay tại trường. Trang đăng nhập chỉ có thông báo chung từ server và `required` của trình duyệt (chữ theo ngôn ngữ trình duyệt). | `admin/login.html` | Giữ thông báo chung khi sai tài khoản (không tiết lộ trường nào sai). Pha B thêm lỗi bỏ trống bằng `data-*`; Lead xác nhận. |
| A3 | FR-04.06 yêu cầu xem được bài viết tương ứng của bình luận. Link "Xem bài viết" mở form sửa bài, dễ sửa nhầm. | `admin/comment_list.html` | Lead chốt: trỏ sang trang công khai `/tin-tuc/{slug}` khi bài đã xuất bản, hoặc đổi chữ thành "Sửa bài viết". |
| A4 | Nhãn trạng thái muốn tô màu theo giá trị thì phải thêm `th:classappend` mới (dùng dữ liệu backend). | `admin/article_list.html`, `comment_list.html`, `banner_list.html`, `member_list.html` | Thống nhất với Lead và Dev Public trước Pha B; chưa đồng ý thì nhãn dùng một kiểu trung tính. |
| A5 | Menu admin không có biến đánh dấu trang đang mở. | `fragments/admin_layout.html` | Frontend đặt `aria-current` bằng JS theo đường dẫn, không cần sửa backend (khác P9). |
| A6 | Một số chữ và cột khó hiểu với người không chuyên (QA-03). Giao diện Pha A giữ nguyên chữ và cột theo template. | `admin/*` | Lead quyết từng mục: (1) "Dashboard" thành "Bảng điều khiển"; (2) ẩn cột "ID" ở các bảng; (3) "Slug" thành "Đường dẫn"; (4) "Thẻ (Tags)" thành "Thẻ"; (5) "Mô tả SEO (Meta Description)" thành "Mô tả cho công cụ tìm kiếm"; (6) "Thống kê thời gian thực" thành "Tổng quan"; (7) Việt hóa chữ sẵn có của Quill ("Normal", "Heading", "Enter link:", "Save"). |
| A7 | Lưới ảnh trong modal do `admin-article-form.js` tạo bằng JS, phần tử không có class. Kiểu dáng Pha B phải bám theo cấu trúc `article > img, p, button`. | `admin/article_form.html`, `static/js/admin-article-form.js` | Đổi cấu trúc này thì báo Frontend. |
| A8 | Trên `main`, nếu JavaScript không chạy thì bấm "Xóa" là xóa ngay (suy từ code). Pha A đổi hộp `confirm` sang `<dialog>`: không dùng được `<dialog>` thì hỏi bằng `confirm` của trình duyệt; JavaScript không chạy thì nút xóa bị khóa (`disabled`, chỉ mở khi script đã sẵn sàng), vì lúc đó `confirm` cũng không chạy được. | `fragments/admin_layout.html`, các trang danh sách, `static/js/main.js` | Pha B **gộp** `ui-prototype/js/admin.js` vào `main.js` hiện có, thay phần gọi `window.confirm` trong `bindConfirmAndSubmitGuard`, không chép đè (liên quan P22). Template thêm `disabled data-needs-confirm` vào nút xóa, một `<dialog>` và dòng nhắc trong layout. Báo Lead và Dev Public trước khi sửa. Lead quyết thêm: "Xuất bản", "Ẩn", "Chuyển nháp", "Đăng xuất" hiện chưa bị khóa, không có JavaScript thì vẫn gửi thẳng. |
| A9 | Trình soạn thảo Quill 2.0.3: vùng soạn thảo không có tên, hai menu thả không có nhãn, các nút có nhãn tiếng Anh (đã thử trên trình duyệt). | `static/js/admin-article-form.js`, `static/js/admin-settings-form.js` | Gắn `aria-label`, `aria-labelledby` từ thuộc tính `data-*` như hàm `nameEditor` trong `ui-prototype/js/admin-prototype.js`. |
| A10 | Nạp nội dung bằng `quill.clipboard.dangerouslyPasteHTML` làm con trỏ nhảy vào trình soạn thảo ngay khi mở trang (đã thử trên Quill 2.0.3), người dùng bàn phím bị bỏ qua các trường phía trên. | `static/js/admin-article-form.js`, `static/js/admin-settings-form.js` | Dùng `quill.setContents(quill.clipboard.convert({ html: ..., text: "" }), "silent")`. |

## 7. Header chờ BA chốt

Chưa sửa header cho đến khi BA chốt. Bản tĩnh hiện dùng menu một tầng, đủ 6 mục, chưa có menu thả xuống.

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
| H1 | Phương án đúng SRS: giữ 6 mục như EI-01, chỉ "Tin tức" có menu con. Menu bản tĩnh đã ghi "Giới thiệu" (L4). | mọi trang public, `fragments/header.html` | BA chốt theo phương án này nếu không đổi yêu cầu. |
| H2 | Gom nhóm menu (làm khác 6 mục của EI-01) là thay đổi yêu cầu. | mọi trang public, SRS | Chỉ làm khi khách đồng ý và SRS được cập nhật. |
