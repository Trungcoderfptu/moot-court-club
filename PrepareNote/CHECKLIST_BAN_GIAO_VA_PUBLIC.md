# CHECKLIST RÀ SOÁT BÀN GIAO & CHUẨN BỊ PUBLIC — MOOT COURT CLUB

> **Ngày rà soát:** 2026-12-03 (trên nhánh `main`, commit `2dccf9b`)  
> **Kết quả kiểm thử tự động vừa chạy:** `286/286` Unit & MockMvc tests **PASS** (`.\mvnw.cmd -B test "-Dtest=!MootCourtClubApplicationTests"`).  
> **Lưu ý:** `MootCourtClubApplicationTests` (`@SpringBootTest` kiểm tra boot toàn context + `ddl-auto=validate`) cần chạy trong môi trường có PostgreSQL thật (CI hoặc máy/server có DB).

---

## PHẦN A. KẾT LUẬN TỔNG QUAN (3 CÂU HỎI RÀ SOÁT)

### 1. Mọi việc đã hoàn chỉnh để chuẩn bị bàn giao chưa?
**Đạt mức sẵn sàng bàn giao code (~98%), còn vài mục thủ tục tài liệu & vận hành cần chốt:**
- **Backend & Kiến trúc (`Rule.md`):**
  - Quét toàn bộ `src/main/java`: `0` `System.out`/`System.err`/`printStackTrace`, `0` `createNativeQuery`, `0` biến mutable `static` ngoài `util/`.
  - Quét toàn bộ `controller/`: `0` import `repository.*`, `0` `PrintWriter`. *(Chỉ còn 2 enum import từ trước ở `AdminArticleController.java` dòng 5 `ArticleStatus` và `AdminCommentController.java` dòng 4 `CommentStatus` — mục `M10` trong `NOTES-PHA-B.md`, không ảnh hưởng chạy thực tế).*
  - Bảo mật cốt lõi đạt chuẩn: phân quyền `/admin/**` và `/api/admin/**` (`ROLE_ADMIN`), CSRF bật mặc định, BCrypt cost 10, cookie `HttpOnly` & `SameSite=lax`, session 30 phút, XSS filter (`HtmlSanitizerUtil` + `th:text`), upload ảnh 4 lớp + Magic Bytes + chống Path Traversal, rate-limit bình luận 3 lần/5 phút + honeypot, tắt whitelabel/stacktrace lỗi, đủ trang `403.html`, `404.html`, `500.html`.
- **Tài liệu cần đồng bộ trước khi đóng bàn giao:**
  - `.agent/WorkList.md` (dòng 286–302): Các Task **7.1, 7.2, 7.3, 7.4** thực tế đã làm xong và merge vào `main` (xem `.agent/Learning.md` dòng 662–961), nhưng trong `WorkList.md` vẫn đang để `[ ]` chưa tick `[x] [DONE]`. Task **7.5** đã xong phần Frontend (`loading="lazy"`, responsive), chỉ còn phần Lead (đo TTFB/tốc độ thực tế, đóng gói, HTTPS).
  - Gốc dự án đang có file `cmd.txt` (nằm ngoài danh sách file hợp lệ trong `.agent/Rule.md` dòng 86) và thư mục `PrepareNote/` vừa tạo thêm — cân nhắc xóa `cmd.txt` (hoặc đưa vào `.gitignore`) trước khi bàn giao repo sạch.

### 2. Bên Frontend đã làm OK chưa?
**Đã hoàn thiện rất tốt trên mã nguồn (`main`):**
- Đã hoàn tất cả **Giai đoạn 7 (Pha B)** lẫn **SRS 1.3 (Task 9.1–9.6)**, đổi bảng màu theo fanpage (sky + ink), làm mới bộ logo & favicon (`favicon-32.png`, `apple-touch-icon.png`, `icon-192.png`, `icon-512.png`, `logo-mark.png`).
- **Quét mã nguồn Frontend hiện tại:**
  - `0` CSS inline (`style=`) và `0` JS inline (`onclick=`, `onchange=`, `onsubmit=`, `javascript:`) trong toàn bộ thư mục `src/main/resources/templates/`.
  - `0` ký tự non-ASCII / chuỗi Tiếng Việt hardcode trong toàn bộ `src/main/resources/static/js/*.js`.
  - `th:utext` chỉ dùng đúng 2 chỗ đã được lọc XSS (`templates/public/about.html` dòng 9 và `templates/public/article_detail.html` dòng 36).
  - Đã gắn `loading="lazy"` cho toàn bộ ảnh danh sách bài viết, bài liên quan, thành viên, thành tựu và ảnh bảng CMS; giữ tải ngay cho banner trang chủ và ảnh bìa chi tiết bài viết.
  - Đã có hộp thoại xác nhận `<dialog id="confirm-dialog">` + `disabled data-needs-confirm` trên các nút **Xóa** ở tất cả 9 trang danh sách Admin (`achievement_list`, `article_list`, `banner_list`, `category_list`, `comment_list`, `media_list`, `member_list`, `menu_list`, `tag_list`).
  - Đã sửa lỗi phân trang bình luận (`#comments` trong `@{...}`) và chuyển hướng trang vượt biên trên mọi trang phân trang.
- **Điểm Frontend chưa được test thực tế (ghi nhận trong `Learning.md` & `NOTES-PHA-B.md`):**
  - Chưa test trên **điện thoại thật**, trình duyệt **Firefox**, **Safari** và **trình đọc màn hình** (mới test kỹ trên Chromium/Playwright).
  - Các nút tức thì khác trong bảng Admin (Xuất bản/Ẩn/Duyệt/Bật-Tắt) có `data-confirm`, nhưng nếu tắt JS hoàn toàn chỉ có nút Xóa bị khóa (`disabled`).
  - Màu badge trạng thái "Đã ẩn / Tạm ẩn / Đang ẩn" vẫn dùng `badge--danger` (đỏ) ở 5 trang list (`article_list.html:84`, `banner_list.html:49`, `comment_list.html:85`, `member_list.html:52`, `menu_list.html:64`) — nếu muốn dịu hơn có thể đổi sang badge trung tính.

### 3. Đã sẵn sàng chuẩn bị Public chưa?
**Code đã sẵn sàng để build & deploy, NHƯNG CHƯA THỂ PUBLIC NGAY nếu chưa làm các thiết lập thủ công dưới đây!**
Đặc biệt có **4 rủi ro nghiêm trọng** nếu deploy thẳng trạng thái hiện tại:
1. **Rủi ro lộ/dính cấu hình dev vào file `.jar`:** Hiện tại đang tồn tại file `src/main/resources/application-local.properties` trên máy. Nếu chạy `mvnw package` khi file này còn nằm trong `src/main/resources/`, Maven sẽ đóng gói luôn cấu hình dev vào bên trong `.jar` Production!
2. **Thiếu cấu hình Reverse Proxy & HTTPS Cookie trong Production:** `application.properties` chưa bật `server.forward-headers-strategy` và `server.servlet.session.cookie.secure` (vì cần chạy được local HTTP). Khi lên Production có HTTPS/Reverse Proxy bắt buộc phải truyền biến môi trường, nếu không **Rate-limit bình luận sẽ nhận nhầm IP `127.0.0.1` cho tất cả người dùng** và thẻ `og:image` / link chia sẻ Facebook sẽ ra `http://` thay vì `https://`.
3. **Tài khoản & Dữ liệu mẫu / Demo:** Tài khoản mặc định trong `DATABASE/DATABASE.sql` là `admin` / `admin`; dữ liệu SQL mẫu còn `[Tên Trường Đại học]` và nội dung giả; còn dữ liệu trên Neon dev của Frontend đang dùng ảnh minh họa và đường dẫn `/uploads/...` lưu ở ổ đĩa cục bộ máy dev (sẽ bị **ảnh hỏng 404** nếu không chuyển sang Cloudinary hoặc copy thư mục ảnh lên server).
4. **Chưa có `Dockerfile` (nếu deploy bằng Docker/PaaS):** Trong repo hiện chưa có `Dockerfile`, mới có hướng dẫn build `.jar` chạy Systemd + Nginx trên VPS trong `before startup.txt`.

---

## PHẦN B. CHECKLIST THỦ CÔNG BẠN CẦN TỰ LÀM TRƯỚC KHI PUBLIC

### BƯỚC 1: Xử lý file cấu hình & Chuẩn bị đóng gói (TRƯỚC KHI BUILD `.jar`)

- [ ] **1.1. Di chuyển hoặc tạm cất file cấu hình local trước khi chạy `package`**
  - **File:** `src/main/resources/application-local.properties`
  - **Lý do:** `src/main/resources/application.properties` (dòng 4) có `spring.config.import=optional:classpath:application-local.properties`. Maven sẽ copy mọi file trong `src/main/resources/` vào `target/classes/` và nhúng thẳng vào file `.jar` khi đóng gói.
  - **Việc cần làm:** Di chuyển/xóa `src/main/resources/application-local.properties` ra chỗ khác (hoặc đổi tên/backup ngoài thư mục `src/`) trước khi chạy lệnh build production `.\mvnw.cmd -B clean package "-Dtest=!MootCourtClubApplicationTests"`, sau khi build xong mới copy lại nếu cần dev tiếp. (Hoặc trên CI/CD như GitHub Actions thì file này không có trong Git nên build sẽ sạch).

- [ ] **1.2. Kiểm tra `pom.xml` khi build Production**
  - **File:** `pom.xml` (dòng 64–69) có `spring-boot-devtools` (`optional=true`). Khi build bằng `spring-boot-maven-plugin` (`mvnw package`), DevTools mặc định được loại bỏ khỏi fat JAR.
  - **Việc cần làm:** Đảm bảo deploy bằng file `target/moot-court-club-0.0.1-SNAPSHOT.jar` sinh từ `mvnw package`, **không** chạy bằng `mvnw spring-boot:run` trên server Production.

- [ ] **1.3. (Tùy chọn bảo mật chuỗi cung ứng) Kiểm tra Quill CDN**
  - **File:** `src/main/resources/templates/fragments/admin_layout.html`
  - **Dòng:** Dòng `18` (`quill.snow.css`) và dòng `105` (`quill.js` bản `2.0.3` từ `cdn.jsdelivr.net`).
  - **Việc cần làm:** Nếu muốn chặt chẽ hơn cho Production, có thể thêm thuộc tính `integrity="sha384-..."` và `crossorigin="anonymous"` cho 2 thẻ CDN này (hoặc tải 2 file về `static/`). Đảm bảo máy admin sử dụng CMS có kết nối Internet ra `cdn.jsdelivr.net` và `fonts.googleapis.com`.

---

### BƯỚC 2: Chuẩn bị Cơ sở dữ liệu PostgreSQL Production & Dữ liệu thật

- [ ] **2.1. Tạo Database PostgreSQL Production mới (khuyên tách riêng khỏi Neon dev)**
  - Tạo DB mới trên VPS PostgreSQL 15+ hoặc Neon/Supabase (project Production riêng).

- [ ] **2.2. Nạp Schema (và xử lý dữ liệu mẫu trước khi nạp)**
  - **File:** `DATABASE/DATABASE.sql` (dòng 1–262) — BẮT BUỘC chạy trước khi khởi động app lần đầu vì `src/main/resources/application.properties` (dòng 14) đặt `spring.jpa.hibernate.ddl-auto=validate`.
  - **Lưu ý nếu dùng lại DB cũ có sẵn từ trước SRS 1.3:** Chạy `DATABASE/upgrade_menu_items.sql` (dòng 1–67) để bổ sung bảng `menu_items`.
  - **Các dòng trong `DATABASE/DATABASE.sql` cần chú ý / sửa trước hoặc sau khi nạp:**
    - **Dòng 162–163 (`admin_users`):** Tài khoản mặc định `username = 'admin'`, `email = 'admin@mootcourtclub.edu.vn'`, `password_hash = 'admin'`.
      - *Cách an toàn:* Đổi email admin thật ngay trong SQL hoặc giữ nguyên để app khởi động lần đầu (`DataInitializer.java` dòng 27–35 tự băm BCrypt), rồi **đăng nhập `/admin/login` và đổi mật khẩu ngay lập tức tại `/admin/change-password`** trước khi mở DNS/public cho người ngoài!
    - **Dòng 211–217 (`club_settings`):**
      - Dòng 212: `club_name` = `'Câu lạc bộ Phiên tòa Giả định (Moot Court Club)'`
      - Dòng 215: `contact_email` = `'contact@mootcourtclub.edu.vn'` -> đổi sang email thật của CLB
      - Dòng 216: `contact_facebook` = `'https://www.facebook.com/mootcourtclub'` -> đổi sang link fanpage thật
      - Dòng 217: `contact_address` còn chữ mẫu **`[Tên Trường Đại học]`** -> BẮT BUỘC sửa thành địa chỉ thật!
      - *Lưu ý:* 2 khóa `club_school_name` và `club_slogan` chưa có sẵn trong `DATABASE.sql`, nhưng chỉ cần vào `/admin/settings` bấm Lưu một lần là hệ thống tự tạo (`ClubSettingsAdminService`).
    - **Dòng 165–210 (`categories`, `tags`, `articles`, `comments`, `media_files`, `banners`, `executive_members`, `achievements`):** Đây đều là dữ liệu mẫu dùng ảnh `/images/placeholders/*.svg` (`Lê Hoàng Nam`, `Phạm Thu Hà`, `Đặng Quang Huy`, v.v.).
      - Cần đăng nhập CMS (`/admin`) để **xóa/thay toàn bộ nội dung mẫu** bằng bài viết, banner (nên dùng ảnh ngang rộng >= 1600px, tỉ lệ ~16:9 hoặc 21:9, vùng trái thoáng để chữ dễ đọc), thành viên Ban chủ nhiệm, thành tựu và ảnh thật của CLB.
    - **Dòng 220–262 (`menu_items`):** Kiểm tra cây menu tại `/admin/menus`; các mục đang trỏ tạm như `'Sứ mệnh & Tầm nhìn'` (dòng 231) và `'Các ban chuyên môn'` (dòng 242) nên bật/tắt hoặc sửa lại đích cho đúng nội dung CLB có.

---

### BƯỚC 3: Chọn & Thiết lập Lưu trữ Ảnh cho Production

> Kiểm tra cấu hình mặc định tại `src/main/resources/application.properties` (dòng 39–43).

- [ ] **Lựa chọn A (Khuyên dùng nếu deploy PaaS như Render/Railway/Fly.io/Docker hoặc nhiều máy): Dùng Cloudinary**
  - Tạo tài khoản Cloudinary (Free tier đủ dùng cho web CLB) và lấy `Cloud Name`, `API Key`, `API Secret`.
  - Thiết lập biến môi trường khi chạy app:
    ```env
    APP_STORAGE_TYPE=cloudinary
    APP_CLOUDINARY_CLOUD_NAME=<cloud_name_cua_ban>
    APP_CLOUDINARY_API_KEY=<api_key_cua_ban>
    APP_CLOUDINARY_API_SECRET=<api_secret_cua_ban>
    ```
  - *Cảnh báo (`CloudinaryConfig.java` dòng 24–26):* Nếu bật `APP_STORAGE_TYPE=cloudinary` mà để trống 1 trong 3 biến trên, app sẽ **không khởi động được** (lỗi `DE002`).
  - *Lưu ý ảnh cũ:* Ảnh từng upload kiểu `local` (`/uploads/...`) sẽ không tự chuyển sang Cloudinary; cần upload lại ảnh qua CMS `/admin/media` sau khi bật Cloudinary.

- [ ] **Lựa chọn B (Nếu deploy trên 1 VPS Linux riêng có ổ đĩa cố định): Dùng Local Disk**
  - Tạo thư mục lưu ảnh nằm ngoài thư mục chứa `.jar` (tuyệt đối không để trong `/tmp` hay thư mục code):
    ```bash
    sudo mkdir -p /var/lib/moot-court-club/uploads
    sudo chown -R mootcourt:mootcourt /var/lib/moot-court-club/uploads
    ```
  - Thiết lập biến môi trường:
    ```env
    APP_STORAGE_TYPE=local
    APP_STORAGE_LOCAL_DIR=/var/lib/moot-court-club/uploads
    ```
  - Đảm bảo user chạy Java có quyền ghi (`rw`) vào thư mục này (`LocalFileStorageService.java` dòng 37–41 sẽ ném `DE002` nếu không tạo/ghi được thư mục) và thiết lập cron backup định kỳ thư mục này cùng DB.

---

### BƯỚC 4: Thiết lập Biến môi trường Production (File `.env` / `/etc/moot-court-club/app.env` hoặc Config trên PaaS)

Tham chiếu các biến được đọc trong `src/main/resources/application.properties` (dòng 7–43) và hướng dẫn chi tiết trong `before startup.txt` (dòng 131–163):

- [ ] **4.1. Kết nối Database (`application.properties` dòng 7–9)**
  ```env
  SPRING_DATASOURCE_URL=jdbc:postgresql://<host>:<port>/<db_name>?sslmode=require
  SPRING_DATASOURCE_USERNAME=<db_user>
  SPRING_DATASOURCE_PASSWORD=<db_password_manh>
  ```
  *(Nếu PostgreSQL cài ngay trên cùng VPS không bật SSL nội bộ thì bỏ `?sslmode=require`; nếu dùng Neon/Supabase bắt buộc giữ `?sslmode=require`).*

- [ ] **4.2. Cấu hình Reverse Proxy, HTTPS & Bảo mật Session (BẮT BUỘC khi có HTTPS)**
  ```env
  SERVER_ADDRESS=127.0.0.1
  SERVER_PORT=8080
  SERVER_FORWARD_HEADERS_STRATEGY=native
  SERVER_SERVLET_SESSION_COOKIE_SECURE=true
  ```
  - **Tại sao bắt buộc có `SERVER_FORWARD_HEADERS_STRATEGY=native`?**
    - Để `PublicCommentController.java` (dòng 65: `request.getRemoteAddr()`) đọc đúng IP thật của khách thay vì IP proxy `127.0.0.1` (tránh Rate-limit `BR-01` khóa nhầm toàn bộ người dùng web).
    - Để `PublicArticleController.java` (dòng 228–230, 254–261) sinh `currentUrl` và `og:image` đúng giao thức `https://` và đúng tên miền khi chia sẻ bài viết lên Facebook.
  - **Tại sao lưu ý `SERVER_SERVLET_SESSION_COOKIE_SECURE=true`?**
    - Bắt buộc `true` khi chạy HTTPS thật; nếu bạn test tạm qua IP `http://` (chưa gắn SSL) thì tạm đặt `false`, nếu không trình duyệt sẽ không giữ cookie đăng nhập Admin.

- [ ] **4.3. Kiểm tra lại `application.properties` xem có cần bật thêm gì không**
  - **File:** `src/main/resources/application.properties`
  - **Dòng 10–11:** `hikari.maximum-pool-size=5`, `minimum-idle=1` (phù hợp Neon Free/VPS nhỏ; nếu traffic cao hơn có thể chỉnh qua env `SPRING_DATASOURCE_HIKARI_MAXIMUM_POOL_SIZE`).
  - **Dòng 24–26:** `max-file-size=5MB`, `max-request-size=20MB`, `max-swallow-size=20MB` (đã tối ưu sẵn để trả lỗi `E009` mượt mà, không ngắt kết nối).
  - **Dòng 34–36:** `whitelabel.enabled=false`, `include-stacktrace=never`, `include-message=never` (đã khóa sẵn, không lộ lỗi kỹ thuật).

---

### BƯỚC 5: Cấu hình Web Server (Nginx + SSL HTTPS) & Firewall trên VPS

*(Nếu bạn deploy lên PaaS có sẵn HTTPS như Render/Railway, chỉ cần trỏ domain + cấu hình Bước 4; nếu tự dựng VPS Ubuntu/Debian thì làm đủ các mục sau — xem chi tiết lệnh tại `before startup.txt` dòng 99–231).*

- [ ] **5.1. Cấu hình Nginx Reverse Proxy (`/etc/nginx/sites-available/moot-court-club`)**
  - **BẮT BUỘC** thêm dòng sau trong block `server { ... }` (nếu không Nginx mặc định chặn upload > 1MB bằng lỗi `413 Request Entity Too Large`):
    ```nginx
    client_max_body_size 20M;
    ```
  - Truyền đủ header cho Spring Boot (`SERVER_FORWARD_HEADERS_STRATEGY=native`):
    ```nginx
    proxy_set_header Host $host;
    proxy_set_header X-Real-IP $remote_addr;
    proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto $scheme;
    ```
  - Không cấu hình rule chặn các đường dẫn `/uploads/**`, `/css/**`, `/js/**`, `/images/**`.

- [ ] **5.2. Cài đặt chứng chỉ SSL HTTPS (Let's Encrypt / Cloudflare)**
  - Cấp SSL với `certbot --nginx -d <domain> -d www.<domain>`.
  - Kiểm tra truy cập `http://` tự chuyển hướng sang `https://`.
  - *(Lưu ý tính năng nút "Sao chép liên kết" ở `article_detail.html` sử dụng Clipboard API ưu tiên HTTPS, có fallback khi không có HTTPS).*

- [ ] **5.3. Firewall & Systemd**
  - Chỉ mở cổng `22` (SSH), `80` (HTTP), `443` (HTTPS); **đóng cổng `8080` (Spring Boot) và `5432` (PostgreSQL)** không cho truy cập trực tiếp từ Internet.
  - Chạy ứng dụng bằng user riêng không phải `root` (ví dụ `mootcourt`), bật `systemctl enable --now moot-court-club`.

---

### BƯỚC 6: Kiểm thử xác minh trước và ngay sau khi Public

- [ ] **6.1. Chạy Full Test kể cả `MootCourtClubApplicationTests` với PostgreSQL thật**
  - Lệnh: `.\mvnw.cmd -B test` (hoặc `./mvnw -B test` trên Linux/CI) với biến môi trường trỏ tới DB đã nạp `DATABASE.sql`.
  - Xác nhận cả `287/287` test (286 Unit/MockMvc + 1 `contextLoads`) đều PASS.

- [ ] **6.2. Đăng nhập & Đổi mật khẩu Admin ngay khi vừa khởi chạy Production**
  - Vào `https://<domain>/admin/login` đăng nhập tài khoản khởi tạo (`admin` / `admin`).
  - Vào ngay `/admin/change-password` đổi sang mật khẩu mạnh (8–72 ký tự, có chữ hoa, chữ thường, chữ số).
  - Kiểm tra đăng xuất (`POST /admin/logout`) hoạt động bình thường (xác minh session cookie `Secure` chạy đúng qua HTTPS).

- [ ] **6.3. Xác minh cấu hình & nội dung thật trên trang công khai**
  - Vào `/admin/settings`: điền đầy đủ Tên CLB, **Tên trường**, **Khẩu hiệu**, Giới thiệu ngắn, Nội dung trang Giới thiệu, Email, link Facebook, Địa chỉ thật.
  - Vào `/admin/media`: tải thử 1 ảnh thật (`<= 5MB`) và thử 1 ảnh `> 5MB` (xác nhận báo lỗi `E009` chứ không bị Nginx 413 hay reset kết nối). Mở ảnh vừa tải xem có hiển thị đúng không.
  - Mở 1 bài viết bất kỳ (`/tin-tuc/{slug}`), dùng "Xem nguồn trang" (Ctrl+U) kiểm tra thẻ `<meta property="og:image" content="https://...">` xem đã là `https://` đúng tên miền chưa.
  - Thử gửi 4 bình luận liên tiếp từ cùng 1 mạng: xác nhận lần 4 bị chặn Rate-limit (`E204`) — chứng tỏ đọc đúng IP thật qua proxy; sau đó vào `/admin/comments` xóa bình luận thử nghiệm.
  - Thử mở trang lỗi giả `/khong-ton-tai-123` -> xác nhận ra giao diện `404` Tiếng Việt sạch sẽ, không lộ stack trace.

- [ ] **6.4. Kiểm tra thực tế đa thiết bị & Hiệu năng (`Task 7.5` phần Lead)**
  - Mở website trên **điện thoại thật** (iOS Safari + Android Chrome) và **Firefox / Safari Desktop**: kiểm tra header 2 tầng, dropdown menu 3 cấp, menu cây điện thoại, slider hero, nút "Sao chép liên kết", bảng quản trị CMS.
  - Đo tốc độ tải trang (DevTools Network / Lighthouse): xác nhận **TTFB <= 1.5s** và **tổng thời gian tải trang < 3s**.

---

### BƯỚC 7: Hoàn tất Bàn giao (Git & Tài liệu)

- [ ] **7.1. Cập nhật trạng thái hoàn thành trong `.agent/WorkList.md`**
  - Đánh dấu `[x]` và `[DONE]` cho các Task `7.1`, `7.2`, `7.3`, `7.4` (và `7.5` sau khi bạn hoàn thành Bước 4–6 trên).
- [ ] **7.2. Dọn dẹp file ngoài chuẩn Git**
  - Kiểm tra `cmd.txt` ở gốc dự án (xóa nếu không cần).
  - Kiểm tra `git status` để chắc chắn **không** có `application-local.properties`, `.env`, `target/`, `moot-court-uploads/`, `_refs/` bị commit nhầm.
  - Quyết định giữ `PrepareNote/` ở local (hoặc thêm `PrepareNote/` vào `.gitignore` nếu không muốn đẩy ghi chú cá nhân lên GitHub).
- [ ] **7.3. (Không bắt buộc — Nợ kỹ thuật mức nhẹ để bàn giao biết)**
  - Ghi nhận cho người bảo trì sau:
    1. `AdminArticleController.java` (dòng 5) & `AdminCommentController.java` (dòng 4) còn import enum `ArticleStatus`/`CommentStatus` từ `entity` (`M10`).
    2. 8 DTO trong `dto/admin/` + `CommentCreateRequest.java` còn message tiếng Việt trực tiếp trong annotation (`L7`).
    3. `MediaService.deleteMedia` (dòng 74–87) chưa cảnh báo khi xóa ảnh đang được bài viết/banner/thành viên sử dụng (`E6`).
    4. Trang chủ (`templates/public/home.html` dòng 3) chưa đặt `ogImage` mặc định (hiện đang truyền `null`); nếu muốn chia sẻ link trang chủ lên Facebook có ảnh preview thì có thể truyền đường dẫn ảnh tĩnh/logo hoặc ảnh banner đầu.
