# Ghi chú Pha B: việc cần Lead và Dev Public xử lý

Gom các vấn đề Dev Frontend phát hiện khi dựng giao diện tĩnh (Pha A). Phát hiện mới được ghi thêm vào đúng nhóm, đánh số tiếp. Xử lý xong thì ghi **[Xong]** ở đầu cột "Vấn đề".

Cập nhật lần cuối: 29/11/2026.

## Tóm tắt cho Lead

Mười mục cần quyết định sớm, xếp theo ưu tiên (mục trên cần trước). Mã trong ngoặc trỏ tới dòng chi tiết ở các bảng bên dưới.

1. **Dữ liệu cho trang public** (Dev Public, trước Task 3.1–3.2): chốt trường của card, `initials`, biến `activeMenu` và `clubInfo`. (P5, B4, P9, P10)
2. **Trình soạn thảo Quill** (Lead, trước Task 4.3): chốt phiên bản, cách lấy HTML và thanh công cụ, nếu không danh sách chấm có thể thành danh sách số (chưa thử thực tế). (E1–E3)
3. **Phân trang và lọc** (Dev Public, trước Task 3.3–3.4): chốt tên trường `PageResponse`, cách ghép lọc trên URL và giữ tham số khi chuyển trang. (P7, P11)
4. **Tác giả bài viết** (Lead, trước Task 3.5): SRS 3.2.2 có nhắc, FR-02.04 không có; giao diện đang không hiện. (P19)
5. **Form bình luận** (Dev Public, trước Task 5.1): xác nhận tên trường `authorName`, `authorEmail`, `content` và honeypot `website`. (P13)
6. **Giải nổi bật** (Lead, trước Task 4.5): duyệt thêm cột `is_featured` hay bỏ nhãn. (B6)
7. **Giới hạn banner** (Lead và Dev Public, trước Task 4.4): tiêu đề khoảng 40 ký tự, phụ đề khoảng 130, ảnh 16:9. (B1, B2)
8. **Trang lỗi** (Dev Public, trước Task 6.1): header và footer tĩnh không truy vấn CSDL, đường dẫn tài nguyên tính từ gốc. (P20, P21)
9. **Quy tắc nhóm** (Lead, trước Pha B): ghi quyết định 29/11 vào `Rule.md` và `TeamPlan.md`; mục 3.3 vẫn ghi chỉ thêm thẻ bọc và `class`. (L2)
10. **File dùng chung** (Lead và Dev Public, trước khi sửa `header.html`, `footer.html`): chốt ai sửa trước và thứ tự merge. (P8)

## 1. Backend

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| B1 | CSDL cho tiêu đề banner 200 ký tự, phụ đề 500. Giao diện chỉ hiện tiêu đề 2 dòng trên desktop và phụ đề 4 dòng, phần thừa bị cắt "…". Trên điện thoại tiêu đề không bị cắt nên hero rất cao. | `home.html`; form `/admin/banners` (Task 4.4) | Dev Public giới hạn trong form và validate: tiêu đề tối đa khoảng 40 ký tự, phụ đề khoảng 130 ký tự (ước tính theo ảnh chụp ở 375px và 1280px). |
| B2 | Ảnh banner được hiển thị theo khung 16:9. Ảnh rộng hơn bị cắt hai bên; khi khối chữ cao, ảnh còn bị cắt thêm. | `home.html`; form banner | Ghi hướng dẫn ở form: ảnh tỉ lệ 16:9, nên rộng từ 1280px. |
| B3 | Bảng `banners` không có trường nhãn nút. Giao diện viết cố định "Xem chi tiết" và chỉ hiện nút khi có `target_url`. | `home.html` | Giữ như hiện tại. Nếu muốn nhãn riêng thì Lead duyệt thêm cột mới. |
| B4 | Thành viên thiếu ảnh hiện 2 chữ cái đầu của họ và tên (Lê Hoàng Nam là "LN"). Không nên tính chuỗi này trong template. | `members.html` | Dev Public thêm trường `initials` vào `ExecutiveMemberResponse`, tính ở Service (Task 3.1). |
| B5 | Ảnh thành viên hiển thị khung vuông 1:1; ảnh khác tỉ lệ bị cắt. `bio` không giới hạn độ dài trong CSDL. | `members.html`; form `/admin/members` (Task 4.5) | Ghi hướng dẫn tải ảnh vuông, đầu người ở giữa; giới hạn mô tả khoảng 200 ký tự. |
| B6 | Giao diện có nhãn vàng "Giải nổi bật" nhưng bảng `achievements` không có cột đánh dấu. | `achievements.html`; form `/admin/achievements` (Task 4.5) | Lead thêm cột `is_featured` (thay đổi bổ sung). Chưa có cột thì Pha B không in nhãn. |
| B7 | `achieved_year` là chuỗi tự do (tối đa 50 ký tự), khó nhóm và sắp xếp "mới nhất trước". | `achievements.html` (Task 3.1) | Service nhóm theo giá trị `achieved_year`, sắp giảm dần; form nên yêu cầu nhập năm 4 chữ số. |
| B8 | SRS FR-01.05 yêu cầu "các liên kết mạng xã hội khác", nhưng `club_settings` chỉ có `contact_facebook`. | `contact.html`, footer | Nếu CLB có kênh khác, Lead thêm khóa cấu hình và ô nhập ở `/admin/settings`; chưa có thì chỉ hiện Facebook. |
| B9 | Trang liên hệ không có form gửi tin nhắn (theo SRS FR-01.05). Thiếu một thông tin nào thì không in thẻ tương ứng. | `contact.html` (Task 3.2) | Dev Public đặt `th:if` cho từng thẻ; thiếu cả ba thì in `.empty-state`. |

## 2. Trình soạn thảo

Quill chưa được tích hợp trong repo. E2, E3, E4 và nguyên nhân ở E1 dựa trên hiểu biết về Quill, cần thử lại khi làm Task 4.3 (Lead) và Task 4.6 (Dev Public).

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| E1 | Nội dung có khoảng trắng bị đổi thành `&nbsp;` sẽ bị ngắt giữa từ (đã thấy khi thử dữ liệu xấu). Một số bản Quill 2 có thể sinh ra như vậy qua `getSemanticHTML()`. CSS chỉ ngăn được tràn trang. | `about.html`, `article_detail.html` | Kiểm HTML lấy từ trình soạn thảo; nếu có thì đổi `&nbsp;` thành khoảng trắng thường ở Service trước khi lưu. |
| E2 | Danh sách chấm có thể thành danh sách số: Quill 2 ghi cả hai loại bằng `<ol>` kèm `data-list`, mà `HtmlSanitizerUtil` bỏ mọi `data-*`. | `about.html`, `article_detail.html` | Lấy HTML bằng `getSemanticHTML()` (xem E1) hoặc dùng Quill 1.3.7; cách khác là Lead cho phép `data-list` trong bộ lọc. |
| E3 | Màu, cỡ chữ, font, video bị bộ lọc bỏ; khối mã có thể mất định dạng. Admin sẽ thấy trong trình soạn thảo nhưng không thấy trên trang. | form bài viết, form giới thiệu | Thanh công cụ chỉ gồm: h2, h3, đậm, nghiêng, gạch chân, gạch bỏ, trích dẫn, danh sách, thụt lề, canh lề, link, ảnh. |
| E4 | Ảnh chèn qua Quill thường không có `alt`, người dùng trình đọc màn hình không biết nội dung ảnh. | form bài viết, form giới thiệu | Modal chọn ảnh yêu cầu nhập mô tả và ghi vào `alt`. |
| E5 | Trang canh lề ảnh theo class `ql-align-*` trên đoạn chứa ảnh (không class: trái; giữa: ảnh được rộng hơn cột chữ; phải; đều hai bên). Thuộc tính `style` và class trên `<img>` bị bộ lọc bỏ. | `about.html`, `article_detail.html` | Giữ canh lề kiểu class mặc định của Quill, không chuyển sang kiểu `style`. |
| E6 | Ảnh hỏng nhưng còn `width`, `height` sẽ chừa một khoảng trống lớn bằng cỡ ảnh. | `about.html`, `article_detail.html`; thư viện ảnh | Cảnh báo khi xóa ảnh đang được dùng trong nội dung. |

## 3. Dữ liệu mẫu

File `DATABASE/DATABASE.sql` và ảnh mẫu trong `src/` (Lead).

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| D1 | `about_us_html` mở đầu bằng `<h2>Về chúng tôi</h2>`, lặp tiêu đề trang. | `about.html` | Bỏ dòng này; nội dung bắt đầu từ phần đầu tiên. |
| D2 | Tiêu đề banner đầu còn đuôi "(Moot Court Club)", dài 3 dòng trên desktop. | `home.html` | Đổi thành "Câu lạc bộ Phiên tòa Giả định". |
| D3 | Ảnh trong `static/images/placeholders/` nền đậm (navy, đỏ), làm trang tối và đỏ. | `home.html`, các trang có ảnh | Thay bằng bản trung tính cùng tên trong `ui-prototype/images/` (đã có `article-*`, `achievement-*`, `banner-1`; chưa có `member-*`). |
| D4 | `media_files` ghi `mime_type` là `image/png` cho các file `.svg`. | thư viện ảnh | Sửa thành `image/svg+xml` hoặc dùng ảnh mẫu đúng định dạng. |
| D5 | Địa chỉ liên hệ còn `[Tên Trường Đại học]`. | footer, `contact.html` | Điền tên trường thật. |

## 4. Cần thống nhất với Dev Public

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| P1 | Trạng thái trống của trang chủ do template quyết định. | `home.html` (mẫu: `home-empty.html`) | Không có tin nổi bật: `<p class="empty-state">Hiện chưa có tin nổi bật.</p>`. Không có tin mới: `<p class="empty-state">Chưa có tin mới. Mời bạn quay lại sau.</p>` và ẩn link "Xem tất cả tin tức". |
| P2 | Không có banner nào đang bật. | `home.html` | Hero chỉ còn khối chữ với tên CLB và giới thiệu ngắn; bỏ `.hero__media`, nút và hàng banner nhỏ. |
| P3 | `about_us_html` rỗng. | `about.html` | Hiện `<p class="empty-state">Nội dung giới thiệu đang được cập nhật.</p>` trong `.prose`. |
| P4 | Bài không có ảnh đại diện. | các trang có card | Luôn in `<div class="card__media">`, đặt `th:if` trên `<img>` bên trong. |
| P5 | Card cần đủ dữ liệu. | `home.html`, `article_list.html` | `ArticleCardResponse` có: `title`, `slug`, `summary`, `thumbnailUrl`, `categoryName`, `publishedAt`, `viewCount`. |
| P6 | "Tin mới nhất" có thể lặp bài đã ở "Tin nổi bật". | `home.html` | Loại bài nổi bật đang hiển thị khỏi danh sách mới nhất. |
| P7 | Nút số trang cần vòng lặp Thymeleaf; cần thống nhất tên biến. | `article_list.html`, bình luận ở `article_detail.html` | `PageResponse<T>` dùng cùng tên trường như `AdminPageResponse`: `content`, `page` (từ 0), `totalPages`, `hasNext`, `hasPrevious`. Tên trong model: `articlePage`, `commentPage`. |
| P8 | `header.html` và `footer.html` cả hai người đều sửa. Pha B thêm thẻ bọc, nút menu, icon, logo (Lead đã duyệt). | mọi trang public | Báo trước khi sửa và chốt thứ tự merge. |
| P9 | Menu cần `aria-current="page"` đúng trang. | mọi trang public | Thống nhất một biến (ví dụ `activeMenu`) do controller hoặc advice đưa vào model. |
| P10 | Footer cần thông tin CLB động. | footer mọi trang public | Chốt tên biến do `PortalLayoutModelAdvice` (Task 3.2) đưa vào, ví dụ `clubInfo`. |
| P11 | Bộ lọc có đường dẫn riêng (`/danh-muc/{slug}`, `/the/{slug}`, `?keyword=`), trong khi Service hỗ trợ lọc kết hợp. | `article_list.html` (Task 3.3, 3.4) | Chốt cách ghép lọc trên URL; link phân trang phải giữ nguyên `keyword`, danh mục, thẻ. |
| P12 | Khi đang lọc, trang hiện một câu tóm tắt ("Kết quả cho từ khóa …"); không có kết quả thì hiện thông báo kèm link về `/tin-tuc` (FR-02.03). | `article_list.html` | Controller đưa `keyword`, tên danh mục, tên thẻ vào model; in bằng `th:text`. |
| P13 | Tên trường của form bình luận chưa chốt vì `CommentCreateRequest` chưa có. Giao diện dùng `authorName`, `authorEmail`, `content`; honeypot tên `website`. | `article_detail.html` (Task 5.1) | Dev Public dùng đúng các tên này hoặc báo tên khác trước Pha B. Honeypot có giá trị thì từ chối (`E205`). |
| P14 | Nội dung bình luận giữ xuống dòng bằng CSS `white-space: pre-line`. | `article_detail.html` | In bằng `th:text` ngay trong thẻ `.comment__content`, không chèn xuống dòng hay thụt lề thừa trong template. |
| P15 | Thông báo `S201`, `E204` hiển thị ở vùng flash trong header; lỗi từng trường nằm trong form. | `article_detail.html` | Dùng flash PRG có sẵn; lỗi trường in `<span class="field__error">` ngay sau ô nhập, form cần giữ lại dữ liệu đã nhập. |
| P16 | Nút sao chép link dùng `data-copy-link`, `data-copy-success`, `data-copy-error` (không dùng `data-toast-message`); trang cần phần tử `.toast`. Trình duyệt chỉ cho sao chép trên HTTPS hoặc localhost. | `article_detail.html` | Thêm ba thuộc tính và `.toast` vào template; triển khai thật phải dùng HTTPS (Task 7.5). |
| P17 | Link chia sẻ Facebook và `og:image` cần địa chỉ tuyệt đối của bài viết. | `article_detail.html` (Task 3.5) | Controller đưa URL đầy đủ của bài và ảnh vào model. |
| P18 | Không có bài liên quan, không có thẻ hoặc không có ảnh bìa. | `article_detail.html` | Dùng `th:if` để ẩn cả khối "Bài liên quan", khối "Thẻ" và `.article-cover`. |
| P19 | SRS mục 3.2.2 nhắc hiển thị tác giả, nhưng FR-02.04 và `ArticleDetailResponse` (Task 3.5) không có. Giao diện đang không hiện tác giả. | `article_detail.html` | Lead chốt; nếu hiện thì thêm trường tên tác giả vào DTO. |
| P20 | Trang lỗi hiện ở mọi đường dẫn, kể cả đường dẫn nhiều cấp, nên CSS, JS, ảnh và link phải là đường dẫn từ gốc. | `error/404.html`, `error/500.html` (Task 6.1) | Dùng `th:href="@{/...}"`, `th:src="@{/...}"`, `th:action="@{/tin-tuc}"`. |
| P21 | Trang 500 đang có footer với thông tin CLB. Nếu footer lấy dữ liệu từ CSDL và lỗi do CSDL, trang lỗi cũng hỏng theo. | `error/500.html` (Task 6.1) | Trang 500 dùng header và footer tĩnh, không gọi `PortalLayoutModelAdvice` hay truy vấn nào; không in chi tiết lỗi (QA-11). |

## 5. Tài liệu và Git (Lead)

| # | Vấn đề | Trang liên quan | Đề xuất |
|---|---|---|---|
| L1 | **[Xong]** Push `feat/ui-prototype` bị từ chối (403) với tài khoản `duongduong4192-tech`. | Git | Đã được cấp quyền và push ngày 29/11. |
| L2 | `Rule.md` và `TeamPlan.md` chưa ghi các quyết định ngày 29/11 (được commit `ui-prototype/`, bỏ qua `CONTRIBUTING.md`, phạm vi sửa template ở Pha B). | `.agent/` | Cập nhật hai file để cả nhóm cùng theo. |
| L3 | `Rule.md` còn nhắc một lớp `Constants`, code dùng `CommonConstants`, `AdminConstants`, `PortalConstants`. | `.agent/Rule.md` | Sửa cho khớp code. |
| L4 | SRS (EI-01) gọi mục menu là "Giới thiệu", template đang dùng "Về chúng tôi". | menu public | Chốt một tên; giao diện hiện dùng "Về chúng tôi". |
| L5 | `TeamPlan.md` không quy định định dạng commit. | Git | Ghi rõ; nhánh UI đang dùng `type(scope): mô tả`. |
