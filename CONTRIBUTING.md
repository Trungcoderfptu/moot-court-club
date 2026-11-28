# Hướng dẫn Cộng tác & Phát triển (Contributing Guide)

Cảm ơn bạn đã tham gia phát triển dự án **Moot Court Club**. Để giữ mã nguồn sạch, an toàn và thống nhất giữa các thành viên, vui lòng tuân thủ các nguyên tắc sau.

## 1. Quy ước nhánh Git (Branching Model)

- `main`: Nhánh ổn định, chỉ merge từ `develop` hoặc Pull Request đã qua review & CI pass.
- `develop`: Nhánh tích hợp chính cho các tính năng đang phát triển.
- Nhánh làm việc cá nhân tách từ `develop` (hoặc `main` ở giai đoạn khởi tạo):
  - `feat/<task-id>-<mo-ta-ngan>` (ví dụ: `feat/task-1.3-entities`)
  - `fix/<mo-ta-ngan>` (ví dụ: `fix/article-slug-duplicate`)
  - `docs/<mo-ta-ngan>` (ví dụ: `docs/update-readme`)

## 2. Quy ước Commit Message

Sử dụng cấu trúc ngắn gọn, rõ mục đích:
- `feat(article): add pagination for public article list`
- `fix(security): allow login by username or email`
- `chore(ci): configure github actions workflow`
- `docs(agent): sync WorkList references`

## 3. Quy tắc An toàn & Kiến trúc bắt buộc

Trước khi tạo Pull Request, kiểm tra kỹ các yêu cầu trong [.agent/Rule.md](.agent/Rule.md):

1. **Không commit thông tin nhạy cảm:** Tuyệt đối không đưa `application-local.properties`, `.env`, mật khẩu DB, API key Cloudinary, thư mục `target/` hay `uploads/` lên Git.
2. **Cô lập tầng Controller:** Không import `entity.*` hoặc `repository.*` trong `controller/`. Mọi dữ liệu vào/ra đều đi qua `dto/request/` và `dto/response/`.
3. **Validation 2 tầng & Mã lỗi chuẩn:** Validate định dạng ở tầng 1 (`dto/request/` / `util/Validator`) và validate nghiệp vụ/CSDL ở tầng 2 (`service/`). Mọi lỗi nghiệp vụ ném `AppException` kèm mã chuẩn `SXXX`, `EXXX`, `DEXXX` trong `Constants` và `messages.properties`.
4. **Không CSS/JS inline & Không hardcode tiếng Việt trong `.js`:** Toàn bộ CSS nằm trong `static/css/`, JS nằm trong `static/js/`; thông báo client đọc từ thuộc tính `data-*` hoặc JSON API.
5. **Không dùng `System.out.println`:** Dùng SLF4J `Logger`.

## 4. Quy trình gửi Pull Request

1. Cập nhật nhánh mới nhất và chạy kiểm tra biên dịch/test cục bộ:
   - Windows: `.\mvnw.cmd test-compile` (hoặc `.\mvnw.cmd test` khi đã cấu hình test)
   - macOS/Linux: `./mvnw test-compile`
2. Mở Pull Request và điền đầy đủ checklist trong `.github/PULL_REQUEST_TEMPLATE.md`.
3. Đảm bảo workflow GitHub Actions CI chạy xanh trước khi yêu cầu review.
