# NHẬT KÝ TIẾN ĐỘ VÀ BÀI HỌC KINH NGHIỆM - MOOT COURT CLUB

Tài liệu này lưu trữ lịch sử thay đổi, tiến độ triển khai các tính năng và các bài học kinh nghiệm trong quá trình phát triển dự án **Moot Court Club**.

## Nhật ký cập nhật

### 2026-11-26 — Chuẩn hóa tên dự án sang Moot Court Club
- **Thay đổi thực hiện:**
  - Cập nhật `pom.xml`: `groupId` thành `com.mootcourtclub`, `artifactId` thành `moot-court-club`, `name` thành `Moot Court Club`.
  - Cập nhật `src/main/resources/application.properties`: `spring.application.name=moot-court-club`.
  - Di chuyển và đổi tên package/class chính từ `com.finance.finance_web.FinanceWebApplication` sang `com.mootcourtclub.web.MootCourtClubApplication` (và lớp test `MootCourtClubApplicationTests`).
  - Dọn dẹp tàn dư cấu hình cũ (`finance-web`, `BOMS`/`Bingxue`, `com/clb/web`) trong `.agent/Agent_workflow.md`, `.agent/Rule.md`, `.agent/Learning.md` và thư mục `target/`.

### 2026-11-28 — Task 1.1: Chuẩn hóa `.agent/`, Cây thư mục & Bộ file GitHub
- **Quyết định kỹ thuật đã chốt cho toàn dự án:**
  - CSDL chính thức: **PostgreSQL** (`ddl-auto=validate`), tách bí mật vào `application-local.properties` (ignore Git).
  - Nền tảng: **Spring Boot 4.1.3**, **JDK 17**; ảnh lưu theo Strategy (`local` mặc định tại `${user.home}/moot-court-uploads`, sẵn sàng `cloudinary` qua env).
  - Rich Text Editor: **Quill (CDN)** + Modal chọn/upload ảnh qua `AdminMediaApiController`; ảnh mẫu GĐ 1–6 dùng placeholder tĩnh trong `static/images/`; GĐ 7 dùng bảng màu Luật (Xanh Navy, Đỏ đô, Vàng đồng, Trắng).
  - Quy trình: Cho phép đặt tối đa 3–5 câu hỏi ngắn gọn ở Bước 2 khi cần làm rõ; viết Unit/MockMvc test cho các điểm nghiệp vụ & bảo mật trọng yếu.
- **Thay đổi thực hiện:**
  - Đồng bộ tham chiếu trong `.agent/Agent_workflow.md`, `.agent/Rule.md`, `.agent/WorkList.md` và bổ sung quy tắc ignore vào `.gitignore`.
  - Tạo bộ file cộng tác GitHub: `README.md`, `CONTRIBUTING.md`, `src/main/resources/application-local.properties.example`, `.github/PULL_REQUEST_TEMPLATE.md`, `.github/ISSUE_TEMPLATE/`, `.github/workflows/ci.yml`.
  - Tạo 17 thư mục rỗng kèm `.gitkeep` dưới `src/main/java/com/mootcourtclub/web/` và `src/main/resources/`.
  - Khởi tạo Git local (`git init -b main`) và kiểm tra biên dịch sạch (`.\mvnw.cmd -B test-compile` với `JAVA_HOME=C:\Program Files\Java\jdk-17`).
