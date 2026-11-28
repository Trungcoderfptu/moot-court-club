## Mô tả thay đổi
<!-- Mô tả ngắn gọn Task trong .agent/WorkList.md và những gì PR này thực hiện -->
- Task liên quan: `Task x.y`
- Tóm tắt thay đổi:

## Loại thay đổi
- [ ] Tính năng mới (`feat`)
- [ ] Sửa lỗi (`fix`)
- [ ] Cấu hình / CI / Tài liệu (`chore` / `docs`)
- [ ] Tái cấu trúc mã nguồn (`refactor`)

## Checklist tuân thủ kiến trúc (`.agent/Rule.md`)
- [ ] `Controller` không import `entity.*` hoặc `repository.*`, không dùng `PrintWriter`, chỉ nhận/trả `DTO`.
- [ ] Validation 2 tầng đầy đủ (Request DTO/`Validator` + `Service`).
- [ ] Mọi lỗi/thông báo backend dùng hằng số `Constants` (`SXXX`/`EXXX`/`DEXXX`) + `messages.properties` (UTF-8), ném `AppException`.
- [ ] Form HTML tuân thủ PRG (`RedirectAttributes.addFlashAttribute`) và có bảo vệ CSRF.
- [ ] Không có CSS/JS inline trong HTML; không hardcode chuỗi Tiếng Việt trong file `.js`.
- [ ] Không có `System.out.println`; không biến `mutable static` ngoài `util/`.
- [ ] Không chứa thông tin nhạy cảm (`application-local.properties`, `.env`, mật khẩu, API key).
- [ ] Đã chạy kiểm tra biên dịch / kiểm thử thành công trên máy.
