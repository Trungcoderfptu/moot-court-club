# Ghi chú Pha B: việc cần Lead và Dev Public xử lý

Gom các vấn đề Dev Frontend phát hiện khi dựng giao diện tĩnh (Pha A). Phát hiện mới được ghi thêm vào đúng nhóm, đánh số tiếp. Xử lý xong thì ghi **[Xong]** ở đầu cột "Vấn đề"; mới xong một phần thì ghi **[Một phần]** và nêu việc còn lại.

Cập nhật lần cuối: 01/12/2026. Đã đối chiếu với `preparePhaseB_REPORT.md` và code trên `main` tại commit `deb92af`. Task 7.2 đến 7.5 (phần Frontend) đã làm trên nhánh `feat/ui-integration`, chưa push. Đã chạy ứng dụng trên nhánh này với cơ sở dữ liệu mẫu và mở mọi trang public, quản trị, đăng nhập, 403, 404; trang 500 và các trạng thái trống, dữ liệu dài kiểm bằng test render tạm. Header public đã làm 2 tầng với dải menu navy và 6 mục phẳng (02/12). Phần nào chưa được chạy thử thì chỉ đối chiếu bằng đọc code, trừ khi dòng đó ghi khác.

## Tóm tắt cho Lead

Các mục còn mở sau báo cáo bàn giao, xếp theo ưu tiên. Mã trong ngoặc trỏ tới dòng chi tiết ở các bảng bên dưới. Mục cần quyết định mang nhãn **[CẦN HỎI]**.

1. **Lỗi làm hỏng trang** (Dev Public, nên sửa trước khi phát hành): bài có hơn 20 bình luận đã duyệt không mở được. (Q1)
2. **Header** (Lead, BA): đã làm 2 tầng theo ý khách (tầng trên trắng có logo và ô tìm kiếm, tầng dưới là dải menu navy 6 mục phẳng, mục đầu là biểu tượng ngôi nhà) và vẫn đúng EI-01; menu thu gọn trên điện thoại. Chưa làm menu thả xuống và mũi tên ▾ vì Lead chốt không có menu con. Header sửa thêm một dòng ở `main.js` (H3, mục 7).
3. **Xóa an toàn** (Lead): nút Xóa đã khóa khi không có JavaScript; chốt có khóa thêm các nút khác không. (A8)
4. **Màu nhãn "Đã ẩn"** (Lead). (A11)
5. **Quản trị** (Lead): lỗi bỏ trống ở trang đăng nhập, link bỏ qua menu, chữ tiếng Anh trong trình soạn thảo. (A2, Q2, Q3)
6. **Câu chữ và trạng thái public** (Dev Public): mục liên hệ thiếu thông tin, câu tóm tắt kết quả lọc, nút số trang. (B9, P12, P7)
7. **Trình soạn thảo** (Lead và Dev Public): tiêu đề h1 và khối mã, `alt` của ảnh, nút chèn ảnh ở trang Cài đặt, cảnh báo xóa ảnh đang dùng. (E3, E4, E6, E7)
8. **Giới hạn nhập liệu ở admin** (Dev Public): banner (hero nay là slider, tiêu đề và ảnh ảnh hưởng trực tiếp), ảnh thành viên, năm đạt giải. (B1, B2, B5, B7, B11)
9. **Dữ liệu mẫu** (Lead): đuôi "(Moot Court Club)", tên trường chưa điền. (D2, D5)
10. **Triển khai** (Lead): đo TTFB và thời gian tải, đóng gói, HTTPS, `server.forward-headers-strategy`. (P17, Task 7.5)
11. **Tài liệu và mã thông báo** (Lead): `CONTRIBUTING.md`, tên lớp `Constants`, `cmd.txt`, thông báo viết cứng trong DTO. (L2, L3, L6, L7)

## 1. Backend

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| B1 | CSDL và `BannerSaveRequest` cho tiêu đề 200 ký tự, phụ đề 500. Từ 02/12 hero là slider (B11): tiêu đề hiện tối đa 3 dòng, dài hơn thì giảm cỡ chữ qua 3 bậc, hết bậc mới cắt "…"; ở 375px bậc nhỏ nhất (20px) chứa khoảng 70 ký tự trong 3 dòng (khối chữ chỉ rộng khoảng 264px vì chừa chỗ cho dải mũi tên; số này là ước tính), nên tiêu đề 200 ký tự bị cắt. Phụ đề hiện 2 dòng trên điện thoại (khoảng 70 ký tự) và 3 dòng từ 768px, phần thừa bị cắt "…". | `home.html`; `admin/banner_form.html` | Dev Public giới hạn trong form và validate: tiêu đề tối đa khoảng 70 ký tự (nên ngắn hơn, khoảng 40-60, cho đẹp), phụ đề khoảng 130 ký tự (trên điện thoại phần sau ký tự thứ 70 bị cắt). |
| B2 | Từ 02/12 ảnh banner phủ cả bề rộng màn hình (slider, B11), chiều cao khung 28rem trên điện thoại, 32rem trên tablet và 26-36rem trên desktop (khoảng 38% bề rộng); ảnh được cắt theo khung (`object-fit: cover`, canh giữa), nên ảnh 16:9 bị cắt trên dưới ở màn rộng. Phía chữ (bên trái ở desktop, phía dưới ở điện thoại) được phủ lớp nền tối. Form banner chưa có hướng dẫn. | `home.html`; `admin/banner_form.html` | Ghi hướng dẫn ở form: ảnh ngang, rộng từ 1600px, tỉ lệ khoảng 21:9 hoặc 16:9, chủ thể nằm giữa ảnh, vùng bên trái ít chi tiết (chữ nằm ở đó). |
| B3 | **[Xong]** Bảng `banners` không có trường nhãn nút. Template trên `main` viết cố định "Xem chi tiết" và chỉ hiện khi có `targetUrl`. | `public/home.html` | Không cần làm thêm. |
| B4 | **[Xong]** Lead đã thêm trường `initials` (tính ở `ClubInfoService`). `members.html` in `member.initials` khi `avatarUrl` rỗng (Task 7.2, đã thử bằng test render tạm). | `public/members.html` | Không cần làm thêm. |
| B5 | Ảnh thành viên hiển thị khung vuông 1:1; ảnh khác tỉ lệ bị cắt. `bio` không giới hạn độ dài ở CSDL lẫn `ExecutiveMemberSaveRequest`. | `public/members.html`; `admin/member_form.html` | Ghi hướng dẫn tải ảnh vuông, đầu người ở giữa; giới hạn mô tả khoảng 200 ký tự. |
| B6 | **[Xong]** Lead chốt bỏ nhãn "Giải nổi bật" vì bảng `achievements` không có cột đánh dấu. Template trên `main` lẫn trên nhánh Pha B đều không in nhãn; bản tĩnh vẫn còn. | `public/achievements.html`; `admin/achievement_form.html` | Không cần làm thêm. |
| B7 | **[Một phần]** Lead chốt nhóm theo năm; `PublicClubController` đã đưa `achievementGroups` (`group.year`, `group.items`) vào model. `achievements.html` đã nhóm theo năm, thẻ thiếu ảnh vẫn in khung 16:9 `.card__media` (Task 7.2); template trên `main` còn in danh sách phẳng. `achievedYear` vẫn là chuỗi tự do, form chưa bắt buộc ảnh (FR-01.04). | `public/achievements.html`; `admin/achievement_form.html` | Dev Public: form yêu cầu năm 4 chữ số và có ảnh minh họa. |
| B8 | **[Xong]** SRS FR-01.05 yêu cầu "các liên kết mạng xã hội khác", nhưng `club_settings` chỉ có `contact_facebook`. Lead chốt đợt này chỉ giữ Facebook. | `public/contact.html`, footer | Footer và trang liên hệ chỉ hiện Facebook. |
| B9 | **[Một phần]** **[CẦN HỎI]** Trang liên hệ không có form gửi tin nhắn (đúng SRS FR-01.05). Task 7.2 giữ chữ "Đang cập nhật" của template cho mục thiếu thông tin (chữ nhạt), khác bản tĩnh (ẩn cả thẻ). | `public/contact.html` | Dev Public chốt giữ chữ hay ẩn thẻ; ẩn thì phải sửa `th:if`. |
| B10 | **[Xong]** Bốn trang `/admin/banners`, `/admin/members`, `/admin/achievements`, `/admin/settings` đã có controller và template. | `fragments/admin_layout.html` | Không cần làm thêm. |
| B11 | **[Xong]** Hero trang chủ đổi sang slider theo ý khách (kiểu CityUHK, FR-01.01): mỗi banner là một slide (tối đa 5), ảnh phủ cả khối, chữ trên lớp nền navy chuyển sắc; trượt ngang, tự chuyển 6 giây kèm nút Tạm dừng, mũi tên chỉ là dấu ‹ › mảnh, không ô nền, mọi cỡ màn hình đều là một dải bấm dọc ở mép trái và mép phải slide, rộng 110px từ 768px trở lên (gấp 2,5 lần bản đầu) và 44px trên điện thoại vì khối chữ chỉ còn khoảng 264px (nội dung slide chừa thêm 4px mỗi bên nên chữ, nút "Xem chi tiết" và link không bị che; từ 768px chữ bắt đầu cách mép 114px, lệch với logo ở header; hover và focus làm dấu rõ hơn, focus có viền vàng đồng; không có lớp tối riêng ở mép nên dấu chỉ dựa vào lớp nền tối chung và mờ đi trên ảnh sáng ở phía phải, chưa đo tương phản của dấu bằng số), thanh đáy còn nút Tạm dừng và chấm tròn, vuốt trên cảm ứng, phím ← → khi focus ở nút điều khiển; tắt tự chuyển khi bật giảm chuyển động; tắt JavaScript thì hiện đủ mọi banner xếp dọc. Chỉ thêm thẻ, class, `role`, `aria-*`, `data-*` và các nút điều khiển; `th:each`, `th:src`, `th:alt`, `th:text`, `th:href` và điều kiện `th:if` giữ nguyên, không thêm `th:*`. Đo trên ảnh trắng xấu nhất: tương phản chữ trên lớp nền tối từ 4,6:1 (đo bằng tính toán theo vị trí chữ và độ đậm lớp nền, không phải đo điểm ảnh). Chưa thử điện thoại thật và trình đọc màn hình. | `public/home.html`, `static/css/components/hero.css`, `static/css/base.css`, `static/js/main.js` | Dev Public xem lại `home.html`. Hai điểm nhỏ nếu muốn: `th:alt="${banner.title}"` trùng tiêu đề hiển thị cạnh ảnh nên trình đọc màn hình đọc hai lần (nên `alt=""`); ảnh đầu tiên nên có `fetchpriority="high"` cho tốc độ tải (QA-04), hiện cả 5 ảnh tải ngay vì xếp chồng trong cùng khung. |

## 2. Trình soạn thảo

Quill 2.0.3 dùng cho form bài viết (`admin-article-form.js`) và trang Cài đặt CLB (`admin-settings-form.js`). Cả hai lấy nội dung bằng `quill.root.innerHTML`, rồi Service lọc qua `HtmlSanitizerUtil`. Phần hành vi của Quill chưa chạy thử. E1 chỉ xảy ra nếu đổi sang `getSemanticHTML()` hoặc người soạn dán nội dung có `&nbsp;`.

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| E1 | **[Xong]** `HtmlSanitizerUtil` đã đổi `&nbsp;` thành khoảng trắng thường trước khi lưu (có unit test, chưa thử trên trình duyệt). | `public/about.html`, `public/article_detail.html` | Không cần làm thêm. |
| E2 | **[Xong]** `HtmlSanitizerUtil` đổi danh sách chấm của Quill (`<ol><li data-list="bullet">`) thành `<ul>` trước khi lọc (có unit test). Task 7.4 đã thử trên ứng dụng thật: tạo, lưu, mở lại và xem trang công khai đều đúng danh sách chấm. | form bài viết, form cài đặt, `public/about.html`, `public/article_detail.html` | Không cần làm thêm. |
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
| D3 | **[Xong]** Ảnh cũ trong `static/images/placeholders/` nền đậm (navy, đỏ), làm trang tối và đỏ. Lead giao Frontend thay; đã chép 9 ảnh trung tính cùng tên từ `ui-prototype/images/` sang `static/images/placeholders/` (Task 7.2). | `public/home.html`, các trang có ảnh | Không cần làm thêm. |
| D4 | **[Xong]** `media_files` đã ghi `image/svg+xml` cho các file `.svg`. | thư viện ảnh | Không cần làm thêm. |
| D5 | Địa chỉ liên hệ còn `[Tên Trường Đại học]` (cả trong `footer.html`). | footer, `public/contact.html` | Lead điền tên trường thật. |

## 4. Cần thống nhất với Dev Public

Tên class và thuộc tính trong cột "Đề xuất" là phần Pha B sẽ làm theo code trên `main`.

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| P1 | **[Xong]** Template có câu riêng cho trạng thái trống, khác bản tĩnh. Lead chốt giữ câu và áp class `.empty-state`; đã áp ở Task 7.2. Link "Xem tất cả tin tức" luôn hiện như template. | `public/home.html` | Không cần làm thêm. |
| P2 | **[Xong]** Trước đây không có banner thì trang chủ chỉ hiện "Hiện chưa có banner hiển thị."; bản tĩnh dùng hero chữ. Lead đã cho phép Frontend thêm hero dự phòng từ `clubInfo`, giữ các khối `th:if` hiện có. Task 7.2 chưa làm vì cần thêm `th:*` và nội dung mới; đã làm bổ sung ngày 01/12: không có banner đang bật và có `clubName` thì hiện hero chữ nền navy gồm tên và giới thiệu ngắn; `clubInfo` rỗng (null) hoặc thiếu tên thì vẫn hiện câu báo trống. Đã thử trên ứng dụng thật bằng cách tắt hết banner rồi bật lại; các nhánh null kiểm bằng test render tạm. | `public/home.html`, `static/css/components/hero.css` | Không cần làm thêm. Hero hiện nguyên `club_name`, kể cả đuôi "(Moot Court Club)" của dữ liệu mẫu (D2). |
| P3 | **[Xong]** Template hiện "Thông tin giới thiệu đang được cập nhật." khi `aboutUsHtml` rỗng. Thẻ chứa nội dung có `.prose`, câu báo trống có `.empty-state` (Task 7.2). | `public/about.html` | Không cần làm thêm. |
| P4 | **[Xong]** Ảnh đại diện đã có `th:if` trên `<img>`. Ảnh trong card đã có khung `.card__media`; khung vẫn giữ tỉ lệ khi bài thiếu ảnh. | các trang có card | Không cần làm thêm. |
| P5 | **[Xong]** `ArticleCardResponse` có đủ `title`, `slug`, `summary`, `thumbnailUrl`, `categoryName`, `publishedAt`, `viewCount`, thêm `id`, `categorySlug`. | `public/home.html`, `public/article_list.html` | Không cần làm thêm. |
| P6 | **[Xong]** Tin mới nhất có thể lặp tin nổi bật. Lead chốt giữ nguyên để mục không bị trống. | `public/home.html` | Không cần làm thêm. |
| P7 | **[Một phần]** `PageResponse<T>` có `content`, `page` (từ 0), `currentPage` (từ 1), `totalPages`, `totalElements`, `hasNext`, `hasPrevious`. Model dùng `pageData` và `commentsPage`; URL đếm trang từ 1 (`page`, `commentPage`). Task 7.3 đã làm giao diện cho trang trước, trang sau kèm "Trang n / tổng"; chưa có nút số trang. **[CẦN HỎI]** | `public/article_list.html`, bình luận ở `public/article_detail.html` | Muốn có nút số trang thì thống nhất vòng lặp với Dev Public. |
| P8 | **[Một phần]** Task 7.1 đã sửa `footer.html` và `public_layout.html`; Task 7.2 đến 7.5 sửa các template public, quản trị và trang lỗi (đều trên `feat/ui-integration`); `header.html` đã sửa thành header 2 tầng với 6 mục phẳng (H3). | mọi trang | Báo Lead và Dev Public trước khi mở PR; nhờ Lead duyệt kiểu header 2 tầng (H3). |
| P9 | **[Xong]** `PortalLayoutModelAdvice` truyền `activeMenu`; `header.html` đã có `th:aria-current`; header 2 tầng giữ nguyên biểu thức này (trang `/danh-muc/...`, `/the/...`, chi tiết bài đều đánh dấu "Tin tức" bằng `"page"`). | mọi trang public | Giữ nguyên khi sửa header (H3). |
| P10 | **[Xong]** `PortalLayoutModelAdvice` đưa `clubInfo` vào model; footer đã dùng và xử lý trường hợp `null`. Trang lỗi và view từ trình xử lý lỗi có thể không có biến này. | footer mọi trang public | Trang lỗi giữ đứng riêng (P21). |
| P11 | **[Xong]** Lọc theo `/danh-muc/{slug}`, `/the/{slug}`, thêm `?keyword=`; link phân trang giữ `keyword` qua `baseUrl`. | `public/article_list.html` | Không cần làm thêm. |
| P12 | **[Một phần]** **[CẦN HỎI]** Model có `keyword`, `currentCategory`, `currentTag`. Task 7.3 đã thêm link "Quay lại danh sách tin tức" (về `/tin-tuc`) khi không có kết quả (FR-02.03; thêm một `th:href` và một `th:if`, người dùng đồng ý). Chưa có câu tóm tắt "Kết quả cho từ khóa …" (SRS không bắt buộc, cần thêm `th:text`). Link "Tất cả bài viết" vẫn nằm ở form tìm kiếm. | `public/article_list.html` | Dev Public rà lại link mới và quyết định câu tóm tắt. |
| P13 | **[Xong]** Form bình luận dùng `authorName`, `authorEmail`, `content`; honeypot tên **`honeypot`**, có giá trị thì trả `E205`. Bản tĩnh đã dùng cùng tên. | `public/article_detail.html` | Pha B giữ `th:field` của template. |
| P14 | **[Xong]** Nội dung bình luận có lớp `.comment__content`, vẫn in bằng `th:text` ngay trong thẻ `<p>`, giữ xuống dòng. | `public/article_detail.html` | Khi sửa tiếp: không chèn xuống dòng hay thụt lề thừa trong thẻ. |
| P15 | **[Xong]** Trang chi tiết đặt `hideHeaderFlash = true`, header ẩn thông báo nên chỉ còn một lần ở khu bình luận. Lỗi từng trường dùng `.field-error`, `.is-invalid` (bản tĩnh dùng `.field__error`) và hiện dưới ô nhập (đã thử trên ứng dụng thật). | `public/article_detail.html`, `fragments/header.html` | Không cần làm thêm. |
| P16 | **[Xong]** Nút sao chép giữ `.js-copy-btn`, `data-copy-text`, `data-msg-copied`, `data-msg-copy-error` của `main`, có cách dự phòng khi không có HTTPS; không dùng `data-copy-link`, `data-copy-success`, `data-copy-error` của bản tĩnh. Task 7.3: sao chép thành công thì hiện `.toast`, thất bại thì ghi vào `.copy-feedback` cạnh nút; trang không có `.toast` (thư viện ảnh) vẫn ghi cạnh nút. | `public/article_detail.html`, `static/js/main.js` | Không cần làm thêm. |
| P17 | **[Xong]** Controller đưa `currentUrl` và `ogImage` dạng địa chỉ tuyệt đối vào model. | `public/article_detail.html` | Khi triển khai sau proxy, kiểm lại hai địa chỉ này (Task 7.5). |
| P18 | **[Xong]** Bài liên quan, thẻ, ảnh bìa đều có `th:if`. | `public/article_detail.html` | Không cần làm thêm. |
| P19 | **[Xong]** SRS mục 3.2.2 nhắc hiển thị tác giả, nhưng FR-02.04 không có. Lead chốt không hiển thị tác giả. | `public/article_detail.html` | Không cần làm thêm. |
| P20 | **[Xong]** Trang lỗi dùng `th:href="@{/...}"` cho CSS và link. | `error/404.html`, `error/500.html` | Pha B giữ đường dẫn dạng này khi thêm ảnh, JS. |
| P21 | **[Xong]** Trang lỗi đứng riêng, không dùng header, footer hay truy vấn CSDL; thông báo từ trình xử lý lỗi lấy từ file messages, không in chi tiết kỹ thuật. Task 7.4 thêm logo tĩnh và CSS tĩnh; không thêm ô tìm kiếm như bản tĩnh. | `error/403.html`, `error/404.html`, `error/500.html` | Nếu sau này đưa header, footer vào trang lỗi thì viết thẳng vào trang, không nhúng fragment cần dữ liệu. |
| P22 | **[Xong]** Task 7.1 đã gộp phần của bản tĩnh vào `static/js/main.js`, giữ `window.MootCourtClient`, chống bấm đúp, nút sao chép, kiểm tra ảnh; `global.css` giữ nguyên. | `static/js/`, `static/css/` | Không cần làm thêm. |
| P23 | **[Xong]** Footer đã có giới thiệu ngắn, email, Facebook, địa chỉ lấy từ `clubInfo`, ẩn mục trống (đã thử trên ứng dụng thật với dữ liệu mẫu). | `fragments/footer.html` | Không cần làm thêm. |

## 5. Tài liệu và Git (Lead)

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| L1 | **[Xong]** Push `feat/ui-prototype` bị từ chối (403) với tài khoản `duongduong4192-tech`. | Git | Đã được cấp quyền và push ngày 29/11. |
| L2 | **[Một phần]** `Rule.md`, `TeamPlan.md` đã ghi được commit `ui-prototype/` và phạm vi sửa template ở Pha B; chưa ghi quyết định bỏ qua `CONTRIBUTING.md`. | `.agent/` | Lead ghi thêm hoặc cập nhật `CONTRIBUTING.md`. |
| L3 | **[Một phần]** `Rule.md` đã nêu 3 lớp hằng số ở mục mã thông báo, nhưng một số dòng khác vẫn ghi `Constants`. | `.agent/Rule.md` | Sửa nốt cho khớp code. |
| L4 | **[Xong]** SRS (EI-01) gọi mục menu thứ hai là "Giới thiệu". Footer đã đổi; `header.html` trước đó còn "Về chúng tôi", nay đã đổi trong header tạm. Ngày 02/12 người dùng chốt thống nhất tên trang là "Giới thiệu" ở mọi nơi trên web (SRS FR-01.02 vẫn ghi "Về chúng tôi"): `public/about.html` đổi thẻ `<title>`, breadcrumb và `<h1>`; `admin/settings_form.html` đổi mô tả và nhãn "Nội dung trang Giới thiệu". Không có chữ này trong file messages, JavaScript hay dữ liệu hiển thị. Đường dẫn `/ve-chung-toi` giữ nguyên (không đổi route). Nút ở trang chủ "Tìm hiểu thêm về chúng tôi" là câu tự nhiên nên giữ. | menu, `public/about.html`, `admin/settings_form.html` | Còn nhắc tên cũ ở `before startup.txt` (dòng mô tả trang Cài đặt), comment trong `DATABASE.sql`, tên biến trong test và `.agent/` (SRS): chờ Lead quyết có đổi không. |
| L5 | **[Xong]** `TeamPlan.md` đã ghi định dạng commit `type(scope): mô tả`. | Git | Không cần làm thêm. |
| L6 | **[Một phần]** `Rule.md` đã cho phép `.md/`, `before startup.txt`, `preparePhaseB_REPORT.md`. Còn `cmd.txt` ở gốc, ngoài danh sách. | Git | Xóa hoặc chuyển `cmd.txt`. |
| L7 | Thông báo validate viết cứng trong 9 request DTO (8 trong `dto/admin/`, thêm `CommentCreateRequest`), trái `Rule.md` (mã thông báo tập trung). | `dto/admin/`, `dto/portal/` | Chuyển sang mã trong các lớp hằng số và nội dung trong file messages. |

## 6. Khu vực quản trị

Đối chiếu SRS (FR-04.x, EI-03, EI-05, QA-03) với template trong `templates/admin/` khi lập kế hoạch Pha A lượt 2 (đọc code, chưa chạy ứng dụng). Xóa ảnh đang dùng (FR-04.05) và chèn ảnh ở trang giới thiệu đã ghi ở E6, E7.

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| A1 | **[Xong]** `main.js` xử lý form có `data-submit-state` và nút có `data-loading-text`. Các form quản trị và form đăng nhập đã có `data-submit-state`, nút có `data-loading-text` (đã thử ở đăng nhập, sửa bài viết). | `admin/login.html`, `admin/article_form.html`, các form admin | Nút Xuất bản, Ẩn, Xóa trong bảng không đổi chữ khi gửi, chỉ bị khóa chống bấm đúp. |
| A2 | **[CẦN HỎI]** EI-05 yêu cầu lỗi tiếng Việt ngay tại trường. Trang đăng nhập chỉ có thông báo chung từ server và `required` của trình duyệt (chữ theo ngôn ngữ trình duyệt). Task 7.4 chưa thêm vì chờ Lead xác nhận. | `admin/login.html` | Giữ thông báo chung khi sai tài khoản (không tiết lộ trường nào sai); thêm lỗi bỏ trống bằng `data-*` nếu Lead đồng ý. |
| A3 | **[Xong]** Link ở danh sách bình luận đã đổi nhãn thành "Sửa bài viết". | `admin/comment_list.html` | Không cần làm thêm. |
| A4 | **[Xong]** Lead đã gắn `class="badge"` và `th:classappend` ở 4 trang danh sách. Layout quản trị đã nạp `badges.css`; nhãn trạng thái hiển thị đúng màu. | `admin/article_list.html`, `comment_list.html`, `banner_list.html`, `member_list.html` | Không cần làm thêm (màu "Đã ẩn" xem A11). |
| A5 | **[Xong]** Menu admin không có biến đánh dấu trang đang mở, nên `main.js` gắn `aria-current` theo đường dẫn, trang con đánh dấu mục cha. Không sửa backend (khác P9). | `fragments/admin_layout.html`, `static/js/main.js` | Không cần làm thêm. |
| A6 | **[Một phần]** Một số chữ và cột khó hiểu với người không chuyên (QA-03). Task 7.4 chỉ thêm `.data-table-wrap`, `data-label` và kiểu dáng; chữ và cột giữ như template theo Lead. | `admin/*` | Lead quyết nếu muốn đổi chữ ở đợt sau. |
| A7 | **[Xong]** Kiểu của lưới ảnh bám theo cấu trúc `article > img, p, button` do JS tạo (đã thử trên ứng dụng thật). | `admin/article_form.html`, `static/js/admin-article-form.js` | Đổi cấu trúc này thì báo Frontend. |
| A8 | **[Một phần]** **[CẦN HỎI]** Layout có `<dialog id="confirm-dialog">` và dòng nhắc; mọi nút **Xóa** có `disabled data-needs-confirm` nên không có JavaScript thì không xóa được (đã thử). Khi không dùng được `<dialog>`, `main.js` hỏi bằng `confirm` của trình duyệt. "Xuất bản", "Ẩn", "Chuyển nháp", "Duyệt", "Bật/Tắt", "Đăng xuất" và các nút lưu vẫn gửi ngay khi không có JavaScript. `main.js` chỉ mở khóa `[data-needs-confirm]` sau khi đã gắn xong phản hồi xác nhận. | `fragments/admin_layout.html`, các trang danh sách, `static/js/main.js` | Lead quyết có khóa thêm các nút còn lại không. Báo Dev Public về thuộc tính mới ở banner, thành viên, thành tựu. |
| A9 | **[Xong]** `main.js` có `enhanceQuillAccessibility`, hai trang soạn thảo đã gắn `data-label-*` (đã thử trên trình duyệt). | `static/js/admin-article-form.js`, `static/js/admin-settings-form.js` | Không cần làm thêm. |
| A10 | **[Xong]** Nội dung được nạp bằng `loadQuillInitialHtml`, mở trang sửa không nhảy con trỏ (đã thử trên trình duyệt). | `static/js/admin-article-form.js`, `static/js/admin-settings-form.js` | Không cần làm thêm. |
| A11 | **[CẦN HỎI]** Template trên `main` tô nhãn "Đã ẩn", "Đang ẩn", "Tạm ẩn" bằng `badge--danger` (đỏ). Task 7.4 giữ như template. Bản tĩnh dùng nhãn trung tính cho "Đã ẩn" vì đỏ đô dành cho hành động và lỗi; nhãn đỏ dễ bị đọc là có sự cố. | `admin/article_list.html`, `comment_list.html`, `banner_list.html`, `member_list.html` | Đề xuất đổi sang nhãn trung tính (`badge` không kèm `badge--danger`), sửa trong `th:classappend`; Lead chốt. Test `AdminCommentControllerTest` chỉ kiểm nhãn chờ duyệt. |

## 7. Header (2 tầng, 6 mục phẳng)

Lead đã chốt 6 mục phẳng theo EI-01 trong `preparePhaseB_REPORT.md` và bảo làm header sau. Ngày 02/12 `header.html` được làm tạm theo bản tĩnh (menu một tầng), sau đó đổi sang kiểu 2 tầng theo ý khách: tầng trên nền trắng (logo trái, ô tìm kiếm phải), tầng dưới là dải menu navy kéo hết chiều ngang gồm biểu tượng ngôi nhà (nhãn ẩn "Trang chủ"), Giới thiệu, Ban chủ nhiệm, Thành tựu, Tin tức, Liên hệ. Mục đang chọn có nền đậm hơn (navy-950) và chữ đậm, không còn vạch vàng đồng; hover đổi nền. Từ 1024px dùng 2 tầng (trước là 1200px); dưới 1024px giữ nút menu. Phần khách muốn nhưng chưa làm: mũi tên ▾ và menu thả xuống (Lead chốt không menu con). Đề nghị Lead duyệt kiểu này.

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
| H1 | **[Xong]** Lead chốt giữ 6 mục phẳng theo EI-01, không làm menu con ở đợt này; mục thứ hai đổi thành "Giới thiệu" (đã đổi trong header tạm). Từ 03/12 SRS 1.3 và Lead yêu cầu menu động nhiều cấp, thay quyết định này (M7). | mọi trang public, `fragments/header.html` | Không cần làm thêm. |
| H2 | **[Xong]** Không gom nhóm menu. Từ 03/12 menu lấy từ CSDL và được gom nhóm theo SRS 1.3 (M5, M7). | mọi trang public, SRS | Không cần làm thêm. |
| H3 | **[Xong, chờ Lead duyệt]** Header (Lead bảo làm sau) đã làm ngày 02/12 theo kiểu 2 tầng của khách: dải menu navy hết chiều ngang, 6 mục phẳng, mục đầu là biểu tượng ngôi nhà (nhãn ẩn "Trang chủ"), logo, ô tìm kiếm (`role="search"`, `name="keyword"`) ở tầng trên, nút menu trên điện thoại (`aria-expanded`, `aria-controls`), `aria-current`, thông báo có kiểu; mục thứ hai ghi "Giới thiệu", trước đó menu trên `main` còn ghi "Về chúng tôi" (L4). Đã ẩn đường kẻ đôi cũ ở desktop vì lặp với dải navy. Mốc chuyển sang 2 tầng hạ từ 1200px xuống 1024px (đã đo 6 mục vừa một hàng). Sửa thêm `static/js/main.js`: hằng `PUBLIC_DESKTOP_QUERY` đổi sang `(min-width: 64em)`, và `placeSearch` luôn đặt ô tìm kiếm trước menu để thứ tự Tab khớp thứ tự nhìn (logo, ô tìm kiếm, nút Tìm, 6 mục). Trước đó chưa có khung `.site-header` nên trên điện thoại menu không thu gọn và link, nút của header nhỏ hơn 44px (EI-01, EI-03); nay đã đạt. Đã xóa `static/css/transition.css` cùng dòng link trong `public_layout.html`. Chưa làm: mũi tên ▾ và menu thả xuống (không có menu con theo H1); breadcrumb vẫn nằm trong nội dung từng trang, không thuộc header. | `fragments/header.html`, `fragments/public_layout.html`, `static/js/main.js` | Lead duyệt kiểu 2 tầng và hai thay đổi ở `main.js`. Khi sửa tiếp: giữ `th:href`, `th:aria-current`, `th:action`, `name="keyword"`, `th:value`, hai khối thông báo với `hideHeaderFlash`; chạy `FragmentTemplateTest`. |

## 8. Cần hỏi (phát hiện khi ráp Pha B)

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| Q1 | **[CẦN HỎI] Lỗi làm hỏng trang.** Hai link phân trang bình luận viết `@{...(...)}#comments` (phần `#comments` nằm ngoài `@{}`), Thymeleaf không đọc được biểu thức. Bài có hơn 20 bình luận đã duyệt (từ lúc xuất hiện "Trang sau") sẽ không mở được trang chi tiết. Đã tái hiện bằng test render tạm trên template gốc, trước khi làm giao diện trang này. Chưa sửa vì là `th:href` có sẵn. | `public/article_detail.html` | Dev Public sửa thành `@{/tin-tuc/{slug}#comments(slug=${article.slug}, commentPage=...)}` (cú pháp chuẩn, chưa chạy thử) và thêm test có hai trang bình luận. |
| Q2 | **[CẦN HỎI]** Khu quản trị chưa có link "Bỏ qua đến nội dung chính" như bản tĩnh và trang public, vì đây là phần tử mới ngoài danh sách được duyệt. Người dùng bàn phím phải Tab qua hết menu ở mỗi trang. | `fragments/admin_layout.html` | Đồng ý thì Frontend thêm một thẻ `<a class="skip-link">`. |
| Q3 | **[CẦN HỎI]** Ô chọn kiểu đoạn của Quill hiện chữ tiếng Anh ("Normal", "Heading 1"…) từ CSS của thư viện, trong khi SRS yêu cầu giao diện chỉ tiếng Việt. | `admin/article_form.html`, `admin/settings_form.html` | Cho phép ghi đè chữ trong CSS (đọc từ `data-*` bằng `attr()`), làm cùng việc bỏ h1 ở E3. |

## 9. Menu động và màu theo logo (SRS 1.3, nhánh `feat/menu-cms`)

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| M1 | **[Xong]** Bảng màu đổi từ navy, đỏ đô, vàng đồng sang bảng rút từ logo (xanh ngọc `#009ca0` và than `#282424`): hành động dùng `#007378`, tiêu đề và nền tối dùng than, `#009ca0` chỉ trang trí. Màu lỗi, thành công, cảnh báo và nút Xóa giữ đỏ, xanh lá, vàng như cũ. Logo thật (cắt từ file PNG nền trong suốt thêm ngày 03/12 vào `ui-prototype/logo/`; trước đó tạm tách nền từ file JPG) thay `logo-mark.svg` ở header, footer (trên ô tròn trắng), quản trị, đăng nhập, trang lỗi; favicon mới. Ảnh mẫu (placeholder) đổi màu theo. | `static/css/**`, `static/images/logo/`, các layout | Nếu khách có file logo vector (SVG) thì thay vào `static/images/logo/`. Thư mục `ui-prototype/` (bản mẫu tĩnh) giữ màu cũ. |
| M2 | **[CẦN HỎI]** Yêu cầu giao việc ghi "toast (QA-05)", nhưng trong SRS 1.3 phản hồi tức thì là EI-05, còn QA-05 là phân trang. Làm theo EI-05. | trang quản trị menu | Lead xác nhận. |
| M3 | **[CẦN HỎI]** EI-01 nhắc hiển thị tên trường cạnh logo ("kèm tên trường nếu có"); dữ liệu chưa có trường này nên header chưa hiện. | `fragments/header.html`, `club_settings` | Lead cho biết tên trường, hoặc thêm khóa cấu hình. |
| M4 | **[Xong]** Backend menu: bảng mới `menu_items` (tên số nhiều như các bảng khác), thêm cột `ref_id` ngoài danh sách của SRS để link danh mục và bài viết đi theo slug mới. `DATABASE/DATABASE.sql` đã có bảng và dữ liệu mẫu; CSDL đang chạy dùng `DATABASE/upgrade_menu_items.sql` (đã chạy trên Neon dev ngày 03/12, 15 mục). | `DATABASE/`, `entity/MenuItem` | Khi triển khai CSDL cũ phải chạy file nâng cấp trước khi khởi động bản mới (`ddl-auto=validate`). |
| M8 | **[Xong]** Trang quản trị `/admin/menus`: cây menu thụt cấp, thêm, sửa, bật/tắt, lên/xuống, thêm mục con; mục cha trong form không gồm chính nó, con cháu và vị trí làm quá 3 cấp; xóa mục có con qua hộp thoại 2 lựa chọn (đẩy con lên cấp trên hoặc xóa cả nhánh); lỗi tiếng Việt tại trường; thêm toast cho thông báo thành công ở khu quản trị (giữ khung flash). Đã thử trên Neon dev bằng dữ liệu `[TEST]` rồi trả cây menu về như cũ. Xóa mục không đánh lại số thứ tự các mục còn lại; đổi thứ tự bằng nút lên/xuống thì cả nhóm được đánh lại 1, 2, 3… Chưa làm kéo-thả (EI-09, tùy chọn); không JavaScript thì nút Xóa khóa, mọi ô đích đều hiện. | `admin/menu_list.html`, `admin/menu_form.html`, `static/js/admin-menu.js`, `controller/view/admin/AdminMenuController`, `fragments/admin_layout.html` | Lead duyệt. |
| M9 | **[CẦN HỎI]** Mục menu trỏ tới bài viết bị gỡ hoặc ẩn thì tự ẩn trên trang công khai và hiện nhãn "Link không còn dùng được" trong quản trị. Cache menu hết hạn sau 10 phút, nên sửa trực tiếp trong CSDL có thể chậm tới 10 phút mới thấy. | menu | Chấp nhận được thì không cần làm thêm. |
| M10 | **[CẦN HỎI]** Quét cuối thấy hai controller có sẵn vẫn import entity (`AdminArticleController` dùng `ArticleStatus`, `AdminCommentController` dùng `CommentStatus`), trái `Rule.md`. Có từ trước, chưa sửa. Phần menu mới không import entity hay repository ở controller. Toàn bộ `DATABASE/DATABASE.sql` chưa chạy lại trên một CSDL trống (máy không có `psql`); khối menu trong đó giống file nâng cấp đã chạy trên Neon dev, CI sẽ kiểm khi mở PR. | `controller/view/admin`, `DATABASE/DATABASE.sql` | Lead quyết có sửa hai controller không. |
| M7 | **[Xong]** Header theo EI-01 của SRS 1.3: tầng trên logo và kính lúp mở ô tìm kiếm (`details`, chạy cả khi tắt JavaScript); dải menu gradient teal với biểu tượng ngôi nhà và mục lấy từ CSDL; dropdown trắng, ⌄ ở cấp 1, › ở cấp 2, cấp 3 mở sang bên (sát mép phải thì mở sang trái); điện thoại và tablet dưới 1024px là ngăn kéo dạng cây, nhánh chứa trang hiện tại mở sẵn; rê chuột, bấm, bàn phím (Enter, Tab, Esc); không JavaScript thì dropdown mở bằng rê chuột hoặc focus, điện thoại hiện cả cây. Trạng thái `aria-current` theo mục menu khớp đường dẫn (thay biểu thức `activeMenu` cũ trong header). Footer vẫn là link viết cứng. Đã đo Chromium, chưa thử điện thoại thật, Firefox, Safari. | `fragments/header.html`, `fragments/menu.html`, `static/css/components/header.css`, `static/js/main.js` | Dev Public xem lại header; nhờ Lead duyệt giao diện. |
| M6 | **[Xong]** Breadcrumb chuyển sang một fragment chung dưới thanh menu cho mọi trang con (`fragments/breadcrumb.html`), theo cây menu; bỏ breadcrumb riêng trong `about`, `members`, `achievements`, `contact`, `article_detail`. Danh sách tin, danh mục, thẻ nay cũng có breadcrumb. `PortalLayoutModelAdvice` truyền thêm `menu`; `activeMenu` giữ nguyên. | `public/*.html`, `fragments/public_layout.html`, `controller/view/portal/PortalLayoutModelAdvice` | Dev Public xem lại các template và advice đã sửa. |
| M5 | **[CẦN HỎI]** Dữ liệu mẫu theo sơ đồ B.4 của SRS: mục "Về chúng tôi" trong sơ đồ được đặt tên "Giới thiệu chung" vì web đã thống nhất chữ "Giới thiệu"; "Sứ mệnh & Tầm nhìn" và "Các ban chuyên môn" tạm trỏ về trang Giới thiệu và Ban chủ nhiệm vì chưa có trang riêng. Phần "Thành tựu" có một mục con "Bảng thành tích". | bảng `menu_items` | Lead hoặc khách chốt tên và đích; sửa được ngay trong trang quản trị menu. |
