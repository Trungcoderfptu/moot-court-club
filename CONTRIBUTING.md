# Hướng dẫn Cộng tác & Phát triển (Contributing Guide)

Cảm ơn bạn đã tham gia phát triển dự án **Moot Court Club**. Để giữ mã nguồn sạch, an toàn và thống nhất giữa 3 thành viên, vui lòng tuân thủ quy ước dưới đây cùng 3 tài liệu gốc:
- Phân công chi tiết & vùng code từng vai trò: **[.agent/TeamPlan.md](.agent/TeamPlan.md)**
- Danh sách Task & trạng thái tiến độ: **[.agent/WorkList.md](.agent/WorkList.md)**
- Chuẩn kiến trúc & bảo mật bắt buộc: **[.agent/Rule.md](.agent/Rule.md)**

---

## 1. Quy ước nhánh Git (Tách trực tiếp từ `main`)

Dự án áp dụng mô hình rút gọn (không dùng nhánh `develop`):
- `main`: Nhánh ổn định duy nhất, chỉ nhận code qua Pull Request đã pass CI và được Lead duyệt. Không push trực tiếp lên `main`.
- Nhánh tính năng tách trực tiếp từ `main` theo từng vai trò:
  - **Lead (Admin & Lõi):** `feat/admin-auth-media`, `feat/admin-cms` (hoặc `feat/admin-*`)
  - **Dev Public:** `feat/portal-core` (Đợt 1), `feat/admin-club-info` (Đợt 2)
  - **Dev Frontend:** `feat/ui-prototype` (Pha A), `feat/ui-integration` (Pha B)
  - **Sửa lỗi / Tài liệu:** `fix/<mo-ta-ngan>`, `docs/<mo-ta-ngan>`

## 2. Quy ước Commit Message

Sử dụng cấu trúc ngắn gọn, rõ phạm vi và mục đích:
- `feat(portal): add pagination and filters for public article list`
- `feat(ui): build static prototype for home and article detail`
- `fix(admin): preserve filter params after PRG redirect`
- `docs(team): sync CONTRIBUTING and TeamPlan with WorkList`

## 3. Quy tắc An toàn & Kiến trúc bắt buộc

Trước khi mở Pull Request, kiểm tra đầy đủ các quy tắc trong [.agent/Rule.md](.agent/Rule.md):

1. **Không commit thông tin nhạy cảm & file sinh tự động:** Tuyệt đối không đưa `application-local.properties`, `.env`, mật khẩu DB, API key Cloudinary, thư mục `target/`, `uploads/` hay file tạm như `repomix-output.xml` lên Git. *(Ngoại lệ: ảnh mẫu dung lượng nhẹ phục vụ Pha A trong `ui-prototype/` được phép commit bình thường và sẽ dọn sau Giai đoạn 7).*
2. **Cô lập vùng code theo vai trò:** Chỉ chỉnh sửa đúng phạm vi đã phân công (`admin/`, `portal/`, `ui-prototype/`) ghi trong [.agent/TeamPlan.md](.agent/TeamPlan.md), không sửa chéo file của thành viên khác.
3. **Cô lập tầng Controller:** Tuyệt đối không import lớp **Entity JPA** trong `entity.*` (chỉ được phép dùng enum trạng thái như `ArticleStatus`, `CommentStatus`), không import `repository.*` hoặc `PrintWriter` trong `controller/view/admin/`, `controller/api/admin/`, `controller/view/portal/`. Mọi dữ liệu vào/ra phải đi qua DTO trong `dto/admin/` hoặc `dto/portal/`.
4. **Validation 2 tầng & Mã lỗi chuẩn:** Validate định dạng ở tầng 1 (Request DTO / `util/Validator`) và validate nghiệp vụ/CSDL ở tầng 2 (`service/`). Mọi lỗi nghiệp vụ ném `AppException` kèm mã chuẩn (`SXXX`, `EXXX`, `DEXXX`) khai báo trong `util/CommonConstants.java`, `util/AdminConstants.java`, `util/PortalConstants.java` và nội dung UTF-8 trong `messages.properties`, `messages_admin.properties`, `messages_portal.properties`.
5. **Quy tắc HTML, CSS, JS & UX an toàn (`EI-05`):**
   - **0% CSS inline (`style="..."`)** và **0% JS inline (`onclick="..."`)**. Toàn bộ CSS nằm trong `static/css/`, JS nằm trong `static/js/`.
   - Chữ giao diện tĩnh được viết thẳng tiếng Việt trong `.html`; **cấm hardcode tiếng Việt trong Java và `.js`** (mọi thông báo/xác nhận phía client đọc từ thuộc tính `data-*` hoặc JSON API).
   - Mọi thao tác `POST` tức thì hoặc nhạy cảm (xóa, đổi trạng thái, duyệt/ẩn, cập nhật bản ghi hiện có, đổi mật khẩu, đăng xuất) gắn thuộc tính `data-confirm="..."` để dùng chung cơ chế xác nhận + chống bấm đúp (`main.js`); các nút sao chép dùng chung `.js-copy-btn` (`bindCopyButtons()`).
   - Với form tạo/sửa gặp lỗi nghiệp vụ tầng 2 (`AppException`), bắt lỗi tại Controller để gắn vào đúng trường (`.is-invalid`) và trả lại view nhằm giữ nguyên dữ liệu người dùng đã nhập.
   - Luôn dùng `th:text` (cấm `th:utext`) cho dữ liệu người dùng nhập như bình luận để chống XSS.
6. **Không dùng `System.out.println`:** Bắt buộc dùng SLF4J `Logger`.

## 4. Quy trình gửi Pull Request & Cập nhật tiến độ

1. Kéo code mới nhất từ `main` vào nhánh hiện tại trước khi hoàn tất.
2. Chạy kiểm tra biên dịch & test cục bộ (với các nhánh có thay đổi Backend):
   - Windows (PowerShell): `.\mvnw.cmd -B test`
   - macOS / Linux: `./mvnw -B test`
3. Cập nhật tiến độ ngay trong nhánh của mình:
   - Đánh dấu `[x]` và `[DONE]` đúng dòng Task bạn phụ trách trong `.agent/WorkList.md`.
   - Ghi nối nhật ký vào **cuối file** `.agent/Learning.md` kèm nhãn vai trò `[ADMIN]`, `[PORTAL]` hoặc `[UI]`.
4. Mở Pull Request về `main`, điền đầy đủ checklist trong `.github/PULL_REQUEST_TEMPLATE.md` và chờ GitHub Actions CI chạy xanh để Lead duyệt Merge.