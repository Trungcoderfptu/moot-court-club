# NHẬT KÝ TIẾN ĐỘ VÀ BÀI HỌC KINH NGHIỆM - MOOT COURT CLUB

Tài liệu này lưu trữ lịch sử thay đổi, tiến độ triển khai các tính năng và các bài học kinh nghiệm trong quá trình phát triển dự án **Moot Court Club**.

## Nhật ký cập nhật

### 2026-11-26 — Chuẩn hóa tên dự án sang Moot Court Club
- **Thay đổi thực hiện:**
  - Cập nhật `pom.xml`: `groupId` thành `com.mootcourtclub`, `artifactId` thành `moot-court-club`, `name` thành `Moot Court Club`.
  - Cập nhật `src/main/resources/application.properties`: `spring.application.name=moot-court-club`.
  - Di chuyển và đổi tên package/class chính từ `com.finance.finance_web.FinanceWebApplication` sang `com.mootcourtclub.web.MootCourtClubApplication` (và lớp test `MootCourtClubApplicationTests`).
  - Dọn dẹp tàn dư cấu hình cũ (`finance-web`, `BOMS`/`Bingxue`, `com/clb/web`) trong `.agent/Agent_workflow.md`, `.agent/Rule.md`, `.agent/Learning.md` và thư mục `target/`.
