# DANH SACH DAU VIEC VA LO TRINH PHAT TRIEN CHI TIET (WORKLIST)

## QUY TAC BAT BUOC CHO AI AGENT VA LAP TRINH VIEN

1. **Tuan tu nghiem ngat:** Chi thuc hien dung 01 Task tai mot thoi diem. Chi duoc chuyen sang Task ke tiep sau khi nguoi dung xac nhan hoan thanh (danh dau `[x]` va `[DONE]`) va da ghi nhan vao `.agent/Learning.md`.
2. **Tuan thu quy trinh 4 buoc:** Moi Task bat buoc chay du 4 buoc trong `.agent/Agent_workflow.md` (Nap ngu canh -> Thiet ke + toi da 3-5 cau hoi ngan gon khi can lam ro va DUNG -> Trien khai diem xa -> Cap nhat `Learning.md`).
3. **Duy tri kien truc chuan (`Rule.md`):**
   - `Controller` cam tuyet doi import `Entity` va `Repository`; cam `PrintWriter`; chi nhan/tra `DTO`.
   - Chi `Service` va `Repository` duoc phep thao tac voi `Entity`.
   - Validate 2 tang (Tang 1 tren Request DTO / `util/Validator`, Tang 2 tai `Service`).
   - Moi loi nghiep vu nem `AppException` voi ma chuan (`SXXX`, `EXXX`, `DEXXX`) trong `util/CommonConstants.java`, `util/AdminConstants.java`, `util/PortalConstants.java` va khai bao noi dung UTF-8 trong `messages.properties`, `messages_admin.properties`, `messages_portal.properties`.
   - Dung `RedirectAttributes.addFlashAttribute(...)` theo chuan PRG cho thao tac form; cam `System.out.println`; cam bien mutable `static` ngoai `util/`.
4. **Quy tac giao dien tho so (Giai doan 1 den Giai doan 6):**
   - Tat ca cac file HTML trong Giai doan 1 - 6 chi dung the HTML ngu nghia co ban (`<nav>`, `<main>`, `<table>`, `<form>`, `<ul>`, `<section>`, `<article>`) de kiem tra dung luong du lieu, duong dan, form va validation.
   - Tuyet doi chua viet CSS trang tri, chua lam hieu ung, chua chia bo cuc my thuat. Van phai tuan thu quy tac cam CSS inline va cam JS inline.
   - Toan bo cong viec trang tri UI/UX, Responsive va bo cuc my thuat duoc thuc hien tap trung tai **Giai doan 7** (hoac Pha A doc lap trong `ui-prototype/`).
5. **Quy uoc lam viec nhom 3 nguoi (chi tiet trong `.agent/TeamPlan.md`):**
   - Co lap dung vung code duoc phan cong (`admin/`, `portal/`, `ui-prototype/`), khong sua cheo file cua nhom khac.
   - Thanh vien tu danh `[x]` va `[DONE]` dung Task minh phu trach sau khi test pass, dong thoi ghi noi vao cuoi `.agent/Learning.md` kem nhan `[ADMIN]`, `[PORTAL]` hoac `[UI]`.

---

## GIAI DOAN 1: NAP QUY CHUAN, DUNG CAY THU MUC VA NEN TANG KY THUAT

Muc tieu: AI Agent nam vung luat du an, tao dung cau truc thu muc/package chuan Spring Boot, ket noi thanh cong PostgreSQL va san sang ha tang dung chung.

- [x] **Task 1.1: Doc toan bo tai lieu quy chuan & Khoi tao cay thu muc trong cua du an [DONE]**
  - **Buoc 1 (Nap tai lieu):** Doc day du noi dung `.agent/Rule.md`, `.agent/Agent_workflow.md`, `.agent/WorkList.md`, `DATABASE/DATABASE.sql`, tai lieu SRS va `pom.xml` hien tai.
  - **Buoc 2 (Khoi tao cay thu muc):** Tao day du cac thu muc va package trong theo dung Muc 5 cua `Rule.md` (dat ben duoi package goc chua `*Application.java`), dat `.gitkeep` trong cac thu muc rong va thiet lap bo file GitHub cong tac cho dev team:
    - `src/main/java/<base-package>/config/`
    - `src/main/java/<base-package>/controller/view/`
    - `src/main/java/<base-package>/controller/api/`
    - `src/main/java/<base-package>/service/`
    - `src/main/java/<base-package>/repository/`
    - `src/main/java/<base-package>/entity/`
    - `src/main/java/<base-package>/dto/request/`
    - `src/main/java/<base-package>/dto/response/`
    - `src/main/java/<base-package>/exception/`
    - `src/main/java/<base-package>/util/`
    - `src/main/resources/templates/fragments/`
    - `src/main/resources/templates/public/`
    - `src/main/resources/templates/admin/`
    - `src/main/resources/templates/error/`
    - `src/main/resources/static/css/`
    - `src/main/resources/static/js/`
    - `src/main/resources/static/images/`
  - **Buoc 3 (Kiem tra):** Xac nhan du an bien dich thanh cong (0 loi) sau khi tao cau truc thu muc.

- [x] **Task 1.2: Cau hinh `pom.xml`, Chuyen doi PostgreSQL & Bao mat cau hinh (`QA-12`, `EI-06`) [DONE]**
  - Chuan hoa `pom.xml` theo Spring Boot `4.1.3` (JDK 17) va bo sung du thu vien: `spring-boot-starter-webmvc`, `spring-boot-starter-thymeleaf`, `spring-boot-starter-data-jpa`, `spring-boot-starter-security`, `spring-boot-starter-validation`, PostgreSQL Driver (`org.postgresql:postgresql`), Lombok, thu vien loc XSS (`jsoup`).
  - Chuyen doi toan bo `DATABASE/DATABASE.sql` sang cu phap **PostgreSQL** chuan va doi du lieu mau sang chu de **Moot Court Club**.
  - Thiet lap `src/main/resources/application.properties`: ma hoa UTF-8 (`spring.messages.encoding=UTF-8`), gioi han upload 5MB (`spring.servlet.multipart.max-file-size=5MB`), timeout phien 30 phut (`server.servlet.session.timeout=30m`), `spring.jpa.hibernate.ddl-auto=validate`, mui gio `Asia/Ho_Chi_Minh`.
  - Tach thong tin nhay cam (DB URL, username, password, `app.storage.local-dir=${user.home}/moot-court-uploads`) sang `application-local.properties` / bien moi truong va dam bao da loai tru trong `.gitignore`.
  - Cap nhat `.github/workflows/ci.yml` de ho tro chay `mvnw test` (profile test doc lap DB).
  - **Dieu kien hoan thanh:** Khoi chay Spring Boot ket noi thanh cong toi PostgreSQL khong bao loi va `mvnw test` dat 100%.

- [x] **Task 1.3: Xay dung 11 lop Entity anh xa 1-1 voi `DATABASE/DATABASE.sql` [DONE]**
  - Tao nhom 1 trong `entity/`: `AdminUser`, `MediaFile`.
  - Tao nhom 2 trong `entity/`: `Category`, `Tag`, `Article`, `ArticleTag` (hoac quan he `@ManyToMany` chuan khop bang `article_tags`), `Comment`.
  - Tao nhom 3 trong `entity/`: `Banner`, `ExecutiveMember`, `Achievement`, `ClubSetting`.
  - Rang buoc: Chi chua thuoc tinh `private`, annotation JPA khop ten bang/cot trong `DATABASE/DATABASE.sql`, Getter/Setter/Constructor (tranh vong lap `toString`/`equals` voi quan he JPA); tuyet doi khong chua logic nghiep vu.

- [x] **Task 1.4: Xay dung 11 Interface Repository (Spring Data JPA) [DONE]**
  - Tao 11 Interface ke thua `JpaRepository` trong `repository/` tuong ung voi 11 Entity.
  - Khai bao san cac phuong thuc truy van tham so hoa co ban (Derived Query / JPQL) va ho tro phan trang `Pageable` cho `ArticleRepository` va `CommentRepository` (`QA-05`, `QA-07`).

- [x] **Task 1.5: Ha tang Ma loi, Ngoai le tap trung & Lop Tien ich loi [DONE]**
  - Tao `util/Constants.java`: phan khu ro rang theo 4 nhom (Cau hinh/Gioi han, Ma thanh cong `SXXX`, Ma loi nghiep vu/xac thuc `EXXX`, Ma loi CSDL/he thong `DEXXX`).
  - Tao `src/main/resources/messages.properties` (UTF-8): khai bao noi dung Tieng Viet khop 1-1 voi toan bo hang so trong `Constants.java`.
  - Tao `exception/AppException.java` va `exception/GlobalExceptionHandler.java` (`@ControllerAdvice` / `@RestControllerAdvice`) dung `MessageSource` tra tu dien ma loi.
  - Tao cac lop trong `util/`: `Validator.java` (Validation tang 1), `SlugUtil.java` (chuyen tieu de tieng Viet thanh slug khong dau), `HtmlSanitizerUtil.java` (loc bo the `<script>`, `onerror`, `onclick`... bang Jsoup theo `QA-08`).

- [x] **Task 1.6: Dung khung HTML tho so dung chung (Bare-bones Layout Fragments) [DONE]**
  - Tao `templates/fragments/header.html` va `footer.html` cho khu vuc Public: chi gom cac the lien ket dieu huong (`Trang chu`, `Ve chung toi`, `Ban chu nhiem`, `Thanh tuu`, `Tin tuc`, `Lien he`), o tim kiem co ban va khu vuc hien thi Flash Message (`SUCCESS_MESSAGE` / `ERROR_MESSAGE`).
  - Tao `templates/fragments/admin_layout.html` cho khu vuc Admin: gom thanh lien ket dieu huong CMS (`Dashboard`, `Bai viet`, `Danh muc`, `The`, `Thu vien anh`, `Binh luan`, `Banner`, `Ban chu nhiem`, `Thanh tuu`, `Cai dat CLB`, `Doi mat khau`, `Dang xuat`) va khu vuc hien thi Flash Message.
  - Tao san 2 file khung `static/css/global.css` va `static/js/main.js` (chi chua khung ham `initMainApp()` co co bao ve `window.__appInitialized` chong gan lap event listener), va cac anh placeholder tinh (SVG/PNG nhe) trong `static/images/` cho du lieu mau Giai doan 1 - 6.

---

## GIAI DOAN 2: BAO MAT ADMIN VA HE THONG LUU TRU ANH LINH HOAT (LOCAL & CLOUD)

Muc tieu: Khoa chat khu vuc `/admin/**` theo chuan bao mat SRS va xay dung tang luu tru anh theo mo hinh Interface (Strategy Pattern) de phat trien nhanh tren may (Local) va chuyen doi de dang sang Cloudinary khi public.

- [x] **Task 2.1: Cau hinh Spring Security & Khoi tao tai khoan Root Admin (`FR-04.01`, `QA-06`, `QA-09`) [DONE]**
  - Tao `config/SecurityConfig.java`:
    - Cho phep truy cap cong khai: `/`, `/ve-chung-toi`, `/ban-chu-nhiem`, `/thanh-tuu`, `/lien-he`, `/tin-tuc/**`, `/danh-muc/**`, `/the/**`, `/uploads/**`, `/css/**`, `/js/**`, `/images/**`, `/admin/login`.
    - Bat buoc xac thuc voi moi duong dan `/admin/**`.
    - Bat `BCryptPasswordEncoder` (cost >= 10), bat chong CSRF mac dinh cua Spring Security, cau hinh cookie phien `HttpOnly` & `SameSite=Lax`.
  - Tao `service/CustomUserDetailsService.java` doc tai khoan tu `AdminUserRepository` (ho tro dang nhap bang ca `username` hoac `email`).
  - Tao `config/DataInitializer.java` (`CommandLineRunner`): kiem tra neu `admin` mau trong CSDL chua duoc bam BCrypt thi tu dong bam va cap nhat lai vao CSDL de dang nhap an toan.

- [x] **Task 2.2: [OWNER: LEAD] Chuc nang Dang nhap, Dang xuat & Doi mat khau Admin (`FR-04.01`) [DONE]**
  - Tao DTO: `dto/admin/ChangePasswordRequest.java`.
  - Tao `service/admin/AdminAuthService.java`: xu ly doi mat khau (kiem tra mat khau cu dung, validate mat khau moi, bam BCrypt va luu; dung ma loi `AdminConstants` & `messages_admin.properties`).
  - Tao `controller/view/admin/AdminAuthController.java`: dieu phoi `/admin/login` va `/admin/change-password` (dung PRG Flash Message).
  - Tao View tho so: `templates/admin/login.html` va `templates/admin/change_password.html` (form HTML don gian co token CSRF; `change_password.html` ke thua `templates/fragments/admin_layout.html`).

- [x] **Task 2.3: [OWNER: LEAD] Kien truc Luu tru Anh linh hoat (`FileStorageService` - Local & Cloudinary - `QA-10`) [DONE]**
  - **Validation tang 1 dung chung (`util/Validator.java`):**
    - Da co kiem tra phan mo rong (`.jpg`, `.jpeg`, `.png`, `.webp`), MIME type thuc te, Magic Bytes va gioi han dung luong <= 5MB; vi pham nem `AppException` voi ma loi chuan trong `CommonConstants`.
  - **Khai bao Interface dung chung (`service/FileStorageService.java`):**
    - Dinh nghia hop dong gom 2 phuong thuc: `String upload(MultipartFile file, String subFolder)` (tra ve duong dan/URL luu CSDL) va `void delete(String filePath)`.
  - **Chien luoc 1 - Luu o dia cuc bo (`service/impl/LocalFileStorageService.java`):**
    - Kich hoat mac dinh khi `app.storage.type=local` (`@ConditionalOnProperty(name = "app.storage.type", havingValue = "local", matchIfMissing = true)`).
    - Luu tep tai thu muc doc lap nam ngoai thu muc du an (doc tu `app.storage.local-dir`), doi ten tep bang UUID (tuyet doi khong truyen ten tep goc tu nguoi dung vao `Paths.get()`), kiem tra `canonicalPath` chong Directory Traversal (`../`), tra ve duong dan dang `/uploads/...`.
    - Tao `config/WebMvcConfig.java` anh xa URL `/uploads/**` tro toi thu muc luu anh doc lap kem header `Cache-Control` (chi kich hoat khi `app.storage.type=local`).
  - **Chien luoc 2 - Luu dam may Cloudinary (`service/impl/CloudinaryStorageService.java`):**
    - Kich hoat khi `app.storage.type=cloudinary` (`@ConditionalOnProperty(name = "app.storage.type", havingValue = "cloudinary")`).
    - Bo sung SDK Cloudinary vao `pom.xml`, tao `config/CloudinaryConfig.java` doc `cloud_name`, `api_key`, `api_secret` tu `application-local.properties` / bien moi truong (khong hardcode).
    - Tai tep len Cloudinary theo `subFolder` voi `public_id` sinh bang UUID, tra ve URL `https://...` va ho tro xoa anh tren Cloudinary khi goi `delete(filePath)`.

- [x] **Task 2.4: [OWNER: LEAD] Quan ly Thu vien anh CMS (`/admin/media` - `FR-04.05`) [DONE]** *(Moc merge len `main` de Dev Public lam Dot 2: Task 4.4-4.6)*
  - Tao DTO: `dto/admin/MediaFileResponse.java`.
  - Tao `service/admin/MediaService.java`:
    - Chi tiem Interface `service/FileStorageService` (tuyet doi khong phu thuoc truc tiep vao `LocalFileStorageService` hay `CloudinaryStorageService`).
    - Cung cap: danh sach anh phan trang (`Pageable`), tai anh len (goi `Validator.validateImageFile(...)` -> `fileStorageService.upload(...)` -> luu ban ghi `MediaFile` trong `@Transactional`), xoa anh (`@Transactional`: xoa ban ghi DB va goi `fileStorageService.delete(...)`).
  - Tao `controller/view/admin/AdminMediaController.java` va `controller/api/admin/AdminMediaApiController.java` (ho tro tra JSON danh sach/ket qua upload de chen vao trinh soan thao bai viet).
  - Tao View tho so: `templates/admin/media_list.html` (ke thua `templates/fragments/admin_layout.html`, form `multipart/form-data`, bang hien thi thumbnail tuong thich ca `/uploads/...` lan `https://...`, duong dan anh va nut xoa).

  ---

## GIAI DOAN 3: CONG THONG TIN GIOI THIEU CLB VA TIN TUC CONG KHAI (HTML THO SO)

Muc tieu: Hien thi day du du lieu tu PostgreSQL cho Khach truy cap va kiem chung toan bo chuc nang doc, loc, tim kiem, phan trang, SEO.

- [x] **Task 3.1: [OWNER: PUBLIC] DTO & Service cho Trang chu va Thong tin Gioi thieu CLB (`FR-01.01` - `FR-01.05`) [DONE]**
  - Tao Response DTO trong `dto/portal/`: `BannerResponse`, `ExecutiveMemberResponse`, `AchievementResponse`, `ClubInfoResponse`, `ArticleCardResponse`.
  - Tao `service/portal/ClubInfoService.java`:
    - Lay toi da 5 banner `is_active = true` sap xep theo `display_order` (dung `PortalConstants.HOME_BANNER_LIMIT`).
    - Lay danh sach thanh vien Ban chu nhiem `is_active = true` sap xep theo `display_order`.
    - Lay danh sach Thanh tuu sap xep moi nhat truoc.
    - Doc va gom nhom cac khoa tu `ClubSetting` (`club_name`, `club_short_intro`, `about_us_html`, `contact_email`, `contact_facebook`, `contact_address`).

- [x] **Task 3.2: [OWNER: PUBLIC] Controller & View tho so cho Trang chu va 4 trang Gioi thieu (`FR-01.01` - `FR-01.05`) [DONE]**
  - Tao `controller/view/portal/PublicClubController.java`: xu ly `/`, `/ve-chung-toi`, `/ban-chu-nhiem`, `/thanh-tuu`, `/lien-he` (tuyet doi khong import Entity/Repository).
  - Tao `controller/view/portal/PortalLayoutModelAdvice.java` (`@ControllerAdvice(basePackages = "com.mootcourtclub.web.controller.view.portal")`) de tu dong do thong tin CLB vao `templates/fragments/header.html` va `footer.html`.
  - Tao cac View HTML tho so trong `templates/public/` (ke thua `templates/fragments/public_layout.html`):
    - `home.html` (danh sach banner, gioi thieu ngan, toi da 3 tin noi bat, toi da 6 tin moi nhat).
    - `about.html` (render noi dung HTML tu `ClubSetting`).
    - `members.html` (danh sach Ban chu nhiem).
    - `achievements.html` (danh sach Thanh tuu).
    - `contact.html` (hien thi Gmail dang `mailto:`, link Facebook `target="_blank"`, dia chi phong sinh hoat; KHONG co form gui tin nhan).

- [x] **Task 3.3: [OWNER: PUBLIC] DTO & Service cho Cong Tin tuc - Danh sach, Loc, Tim kiem & Phan trang (`FR-02.01` - `FR-02.03`, `QA-05`) [DONE]**
  - Tao Response DTO trong `dto/portal/`: `CategoryResponse`, `TagResponse`, `PageResponse<T>`.
  - Tao `service/portal/ArticlePublicService.java`:
    - Chi truy van bai viet trang thai `PUBLISHED`, sap xep theo `published_at` moi nhat truoc.
    - Phan trang tai tang CSDL bang `Pageable` (dung `PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE`).
    - Ho tro loc ket hop theo `categorySlug`, `tagSlug`, va tim kiem tu khoa khong phan biet hoa thuong tren `title` va `summary` qua `Specification` cua `ArticleRepository`.

- [x] **Task 3.4: [OWNER: PUBLIC] Controller & View tho so cho Danh sach Tin tuc, Danh muc, The & Tim kiem (`FR-02.01` - `FR-02.03`) [DONE]**
  - Tao `controller/view/portal/PublicArticleController.java` xu ly `/tin-tuc`, `/danh-muc/{slug}`, `/the/{slug}` (ho tro query param `keyword` va `page`).
  - Tao View tho so: `templates/public/article_list.html` (ke thua `templates/fragments/public_layout.html`; danh sach danh muc/the co danh dau trang thai dang chon, form tim kiem, danh sach bai viet, thong bao than thien khi rong, thanh phan trang so trang truoc/sau).

- [x] **Task 3.5: [OWNER: PUBLIC] Chi tiet Bai viet, Dem luot xem theo Phien, The SEO & Chia se (`FR-02.04` - `FR-02.06`, `FR-03.04`) [DONE]**
  - Tao Response DTO trong `dto/portal/`: `ArticleDetailResponse` (chua tieu de, slug, danh muc, ngay dang, luot xem, noi dung HTML, danh sach The, meta description, thumbnail, toi da 4 bai lien quan cung danh muc).
  - Bo sung vao `service/portal/ArticlePublicService.java`: lay chi tiet theo `slug` (nem `AppException` 404 voi `PortalConstants.E_PUBLIC_ARTICLE_NOT_FOUND` -> `messages_portal.properties` neu khong ton tai hoac khong phai `PUBLISHED`) va ham tang `view_count` co kiem tra danh sach ID bai da xem trong `HttpSession` (`CommonConstants.SESSION_VIEWED_ARTICLES`) de chong tang ao khi F5.
  - Bo sung endpoint `/tin-tuc/{slug}` trong `controller/view/portal/PublicArticleController.java`.
  - Tao View tho so: `templates/public/article_detail.html` (truyen `pageTitle`, `metaDescription`, `ogImage` vao `templates/fragments/public_layout.html`; Breadcrumb; noi dung bai viet; danh sach the; 4 bai lien quan; link chia se Facebook va nut Sao chep lien ket).

---

## GIAI DOAN 4: QUAN TRI NOI DUNG CMS ADMIN (HTML THO SO)

Muc tieu: Hoan thien toan bo chuc nang them/sua/xoa cua Quan tri vien de thay doi du lieu thuc te ngay lap tuc.

- [x] **Task 4.1: [OWNER: LEAD] Quan ly Danh muc & The (`/admin/categories`, `/admin/tags` - `FR-04.04`, `BR-02`) [DONE]**
  - Tao DTO trong `dto/admin/`: `CategorySaveRequest`, `TagSaveRequest`.
  - Tao `service/admin/CategoryService.java` va `service/admin/TagService.java`:
    - CRUD day du, tu dong sinh `slug` qua `SlugUtil`, kiem tra trung `slug` (Validation tang 2).
    - Ap dung `BR-02`: Chan xoa Danh muc neu `ArticleRepository.existsByCategoryId(id)` tra ve `true`, nem `AppException` voi ma loi `AdminConstants.E_CATEGORY_HAS_ARTICLES` (`messages_admin.properties`).
  - Tao `controller/view/admin/AdminCategoryController.java` va `controller/view/admin/AdminTagController.java` (chuan PRG Flash Message).
  - Tao View tho so: `templates/admin/category_list.html`, `templates/admin/tag_list.html` (ke thua `templates/fragments/admin_layout.html`).

- [x] **Task 4.2: [OWNER: LEAD] Quan ly Bai viet - Danh sach, Loc, Chuyen trang thai & Xoa (`/admin/articles` - `FR-04.03`) [DONE]**
  - Tao Response DTO trong `dto/admin/`: `AdminArticleRowResponse`.
  - Tao `service/admin/ArticleAdminService.java`:
    - Danh sach bai viet phan trang (`Pageable`), loc theo `categoryId`, `status` (`DRAFT`, `PUBLISHED`, `HIDDEN`) va tu khoa.
    - Chuyen trang thai bai viet (`DRAFT <-> PUBLISHED <-> HIDDEN`), tu dong gan `published_at` khi xuat ban lan dau.
    - Xoa bai viet (`@Transactional`, tu dong xoa `article_tags` va `comments` theo `ON DELETE CASCADE` - `DR-02`).
  - Tao `controller/view/admin/AdminArticleController.java` (phan xem danh sach, doi trang thai, xoa).
  - Tao View tho so: `templates/admin/article_list.html` (ke thua `templates/fragments/admin_layout.html`, bo loc, bang danh sach, nut chuyen trang thai, nut xoa co xac nhan).

- [x] **Task 4.3: [OWNER: LEAD] Quan ly Bai viet - Tao moi & Chinh sua kem Rich Text Editor (`FR-04.03`, `EI-07`, `QA-08`)** [DONE]
  - Tao Request DTO trong `dto/admin/`: `ArticleSaveRequest` (kem annotation Validation tang 1).
  - Bo sung vao `service/admin/ArticleAdminService.java`:
    - `createArticle` va `updateArticle` boc `@Transactional`.
    - Tu dong sinh `slug` neu de trong hoac chuan hoa `slug` nhap tay, kiem tra trung `slug` (loai tru chinh ID bai dang sua).
    - Loc sach XSS cho truong `content` bang `HtmlSanitizerUtil` truoc khi luu CSDL.
    - Gan danh muc, gan nhieu the (`Tag`), anh dai dien, co `isFeatured`, `metaDescription`.
  - Bo sung endpoint `/admin/articles/create` va `/admin/articles/{id}/edit` trong `controller/view/admin/AdminArticleController.java`.
  - Tao View tho so: `templates/admin/article_form.html` (tich hop trinh soan thao **Quill** qua CDN, kem Modal chon nhanh anh tu Thu vien anh va ho tro upload truc tiep qua `controller/api/admin/AdminMediaApiController`).

- [x] **Task 4.4: [OWNER: PUBLIC] Quan ly Banner trang chu (`/admin/banners` - `FR-04.07`) [DONE]** *(Dot 2 - sau khi Lead merge 2.2-2.4)*
  - Tao Request/Response DTO trong `dto/admin/` (`BannerSaveRequest`, ...), `service/admin/BannerAdminService.java`, `controller/view/admin/AdminBannerController.java`.
  - Ho tro CRUD, bat/tat `is_active`, chinh `display_order` (dung ma trong `AdminConstants` & `messages_admin.properties`).
  - Tao View tho so: `templates/admin/banner_list.html` va `templates/admin/banner_form.html` (ke thua `templates/fragments/admin_layout.html`).

- [x] **Task 4.5: [OWNER: PUBLIC] Quan ly Ban chu nhiem & Thanh tuu (`/admin/members`, `/admin/achievements` - `FR-04.07`) [DONE]** *(Dot 2 - sau khi Lead merge 2.2-2.4)*
  - Tao DTO trong `dto/admin/` (`ExecutiveMemberSaveRequest`, `AchievementSaveRequest`, ...), `service/admin/ExecutiveMemberAdminService.java`, `service/admin/AchievementAdminService.java`.
  - Tao Controller trong `controller/view/admin/`: `AdminMemberController.java`, `AdminAchievementController.java`.
  - Tao View tho so (ke thua `templates/fragments/admin_layout.html`): `templates/admin/member_list.html`, `member_form.html`, `achievement_list.html`, `achievement_form.html`.

- [x] **Task 4.6: [OWNER: PUBLIC] Quan ly Trang Ve chung toi & Thong tin Lien he (`/admin/settings` - `FR-04.07`) [DONE]** *(Dot 2 - sau khi Lead merge 2.2-2.4)*
  - Tao Request DTO trong `dto/admin/`: `ClubSettingsUpdateRequest`.
  - Tao `service/admin/ClubSettingsAdminService.java`: cap nhat cac khoa `club_name`, `club_short_intro`, `about_us_html` (bat buoc loc XSS qua `HtmlSanitizerUtil` truoc khi luu), `contact_email`, `contact_facebook`, `contact_address`.
  - Tao `controller/view/admin/AdminSettingsController.java` va View tho so `templates/admin/settings_form.html` (ke thua `templates/fragments/admin_layout.html`).

- [x] **Task 4.7: [OWNER: LEAD] Bang dieu khien Tong quan CMS (`/admin` Dashboard - `FR-04.02`, `DR-01`)** [DONE]
  - Tao Response DTO trong `dto/admin/`: `DashboardStatsResponse`.
  - Tao `service/admin/DashboardService.java`: truy van thoi gian thuc tong so bai viet (theo trang thai `PUBLISHED`, `DRAFT`, `HIDDEN`), so binh luan `PENDING`, va Top 5 bai viet `PUBLISHED` co `view_count` cao nhat.
  - Tao `controller/view/admin/AdminDashboardController.java` va View tho so `templates/admin/dashboard.html` (ke thua `templates/fragments/admin_layout.html`).

---

## GIAI DOAN 5: TUONG TAC BINH LUAN KHACH VA KIEM DUYET (HTML THO SO)

Muc tieu: Hoan thien tinh nang binh luan co chong spam va quy trinh kiem duyet khep kin.

- [x] **Task 5.1: [OWNER: PUBLIC] Gui & Hien thi Binh luan phia Khach truy cap (`FR-03.01` - `FR-03.03`, `BR-01`) [DONE]**
  - Tao `util/RateLimiterUtil.java`: luu moc thoi gian gui binh luan theo `clientIp` / `sessionId` trong bo nho (khong sua schema CSDL), chan neu vuot qua **3 binh luan / 5 phut** (theo `PortalConstants`).
  - Tao DTO trong `dto/portal/`: `CommentCreateRequest` (Ten 2-80 ky tu bat buoc; Email tuy chon kiem tra dinh dang; Noi dung 5-1000 ky tu bat buoc; truong honeypot an chong bot), `PublicCommentResponse` (tuyet doi KHONG chua `author_email` va `client_ip`).
  - Tao `service/portal/CommentPublicService.java`: lay danh sach binh luan `APPROVED` phan trang (`Pageable`, 20 binh luan/trang, `createdAt DESC`); luu binh luan moi mac dinh `PENDING` sau khi kiem tra honeypot + rate-limit + ton tai bai viet `PUBLISHED` (dung ma `PortalConstants` & `messages_portal.properties`).
  - Tao `controller/view/portal/PublicCommentController.java` (endpoint POST gui binh luan kem PRG Flash Message).
  - Cap nhat View tho so `templates/public/article_detail.html`: hien thi danh sach binh luan da duyet (thoat ma HTML chong XSS bang `th:text`, tuyet doi khong dung `th:utext`) va bieu mau gui binh luan (honeypot dung class `.honeypot-field` trong `static/css/global.css`).

- [x] **Task 5.2: [OWNER: LEAD] Kiem duyet Binh luan trong CMS (`/admin/comments` - `FR-04.06`)** [DONE]
  - Tao Response DTO trong `dto/admin/`: `AdminCommentResponse` (co hien thi `author_email` rieng tu cho Admin va tieu de/duong dan bai viet tuong ung).
  - Tao `service/admin/CommentAdminService.java`: danh sach binh luan phan trang (`Pageable`) loc theo trang thai (`PENDING`, `APPROVED`, `HIDDEN`); cac thao tac `approve`, `hide`, `delete`.
  - Tao `controller/view/admin/AdminCommentController.java` va View tho so `templates/admin/comment_list.html` (ke thua `templates/fragments/admin_layout.html`).
  - Kiem thu dong bo tuc thi: khi Admin duyet/an binh luan, giao dien cong khai va so dem tren Dashboard cap nhat ngay lap tuc.

---

## GIAI DOAN 6: TRANG BAO LOI VA RA SOAT KIEN TRUC, BAO MAT BACKEND

Muc tieu: Dam bao toan bo he thong chay dung 100% nghiep vu va tuan thu tuyet doi `Rule.md` truoc khi chuyen sang lam dep giao dien.

- [x] **Task 6.1: [OWNER: PUBLIC] Trang bao loi than thien 404 & 500 (HTML tho so - `QA-11`) [DONE]**
  - Tao `templates/error/404.html` va `templates/error/500.html` bang Tieng Viet kem lien ket quay ve Trang chu `/` (khop view name `error/404`, `error/500` trong `exception/GlobalViewExceptionHandler.java`).
  - Xac nhan `application.properties` da tat hien thi stack trace/whitelabel error page de khong lo thong tin ky thuat ra trinh duyet.

- [x] **Task 6.2: [OWNER: LEAD] Ra soat toan dien Kien truc & Bao mat (Code Audit - `QA-06` - `QA-12`) [DONE]** *(Moc dong bang HTML tho de Frontend bat dau Pha B)*
  - Quet toan bo package `controller/`: dam bao 0 import `entity.*` hoac `repository.*`, 0 `PrintWriter`.
  - Quet toan bo `src/main/java/`: dam bao 0 `System.out.println`, 0 bien mutable `static` ngoai `util/`, 0 cau truy van noi chuoi SQL.
  - Kiem thu cheo tat ca luong nghiep vu tren giao dien tho so va bo sung Unit/MockMvc Test cho cac diem trong yeu (Validation 2 tang, quy tac `BR-02` chan xoa danh muc co bai viet, rate-limit binh luan 3 lan/5 phut, chan Path Traversal, phan quyen `/admin/**`).

---

## TASK 8: [OWNER: LEAD] CHUAN BI BACKEND & TAI LIEU CHO PHA B (`prepareUIPhaseB`)

Muc tieu: Xu ly cac diem sua nhe va van de ky thuat Backend phat hien tu `ui-prototype/NOTES-PHA-B.md` de mo khoa cho Dev Frontend trien khai Giai doan 7 (`Tasks 7.1`–`7.5`) muot ma, khong vo hop dong du lieu hay test.

- [x] **Task 8.1: [OWNER: LEAD] Bo sung Model & Hien thi Portal Public cho Pha B (`B4`, `B7`, `P2`, `P9`, `P15`) [DONE]**
  - `dto/portal/ExecutiveMemberResponse.java` & `service/portal/ClubInfoService.java`: bo sung truong `initials` (2 chu cai dau ho ten khi thieu anh - `B4`).
  - `dto/portal/AchievementYearGroupResponse.java` (hoac Map theo nam), `ClubInfoService.java` & `PublicClubController.java`: nhom thanh tuu theo nam giam dan (`achievementGroups` cho giao dien `B7`), van giu `achievements` phang cu de bao toan test.
  - `PortalLayoutModelAdvice.java` / Portal Controllers & `templates/fragments/header.html`: bo sung `activeMenu` cho `aria-current="page"` (`P9`) va co an flash message o header tren trang chi tiet bai viet tranh in 2 lan (`P15`).
  - Kiem tra/cap nhat `PublicClubControllerTest`, `ClubInfoServiceTest`, `PublicArticleControllerTest`, `FragmentTemplateTest` dam bao 100% pass.

- [x] **Task 8.2: [OWNER: LEAD] Sua loi Quill Editor & Nhan tiep can (`E1`, `E2`, `A9`, `A10`) [DONE]**
  - Xu ly loi Quill 2.0.3 xuat danh sach cham dang `<ol><li data-list="bullet">` bi `HtmlSanitizerUtil` chuyen thanh danh sach so khi luu/sua lai (`E2`) va chuan hoa khoang trang `&nbsp;` (`E1`), giu nguyen 100% safelist chong XSS.
  - Cap nhat `static/js/admin-article-form.js` & `static/js/admin-settings-form.js`: nap HTML bang `setContents(clipboard.convert({ html, text: "" }), "silent")` tranh nhay con tro vao editor (`A10`), gan `aria-label`/`title` cho nut cong cu tu thuoc tinh `data-*` (`A9`) tren `article_form.html` & `settings_form.html` (0 chuoi tieng Viet trong `.js`).
  - Bo sung test kiem chung trong `HtmlSanitizerUtilTest` / service tests.

- [x] **Task 8.3: [OWNER: LEAD] Chuan hoa nhanh khu vuc Admin CMS & Trang 403 (`A3`, `A4`, `A6`, `TC-AUTH-06`) [DONE]**
  - `templates/admin/comment_list.html`: doi nhan lien ket `"Xem bai viet"` thanh `"Sua bai viet"` (hoac mo `/tin-tuc/{slug}` khi bai da `PUBLISHED` theo `A3`).
  - Ra soat & bo sung `templates/error/403.html` tieng Viet cho trang tu choi truy cap/het CSRF (`TC-AUTH-06`).
  - Thong nhat cac diem Admin nhe neu Lead duyet (nhu class/trang thai badge `A4`, hoac chuan bi cho `<dialog>` xac nhan `A8`).
  - Cap nhat/bo sung MockMvc tests (`AdminCommentControllerTest`, `SecurityConfigTest`).

- [x] **Task 8.4: [OWNER: LEAD] Dong bo Quy uoc nhom & Du lieu mau (`D1`–`D5`, `L2`, `L3`, `L6`) [DONE]**
  - Cap nhat `.agent/Rule.md` & `.agent/TeamPlan.md`: ghi nhan cac quyet dinh cong tac Pha A/Pha B (`ui-prototype/`, pham vi sua template Pha B, ten 3 lop `CommonConstants`/`AdminConstants`/`PortalConstants` - `L2`, `L3`, `L6`).
  - Ra soat du lieu mau trong `DATABASE/DATABASE.sql` (`D1` bo `<h2>Ve chung toi</h2>` trung tieu de, `D4` sua `mime_type` cho `.svg`, `D2`/`D5` neu chot) va anh placeholder (`D3`).

- [x] **Task 8.5: [OWNER: LEAD] Chay Full Test, Xuat `preparePhaseB_REPORT.md` & Ghi `Learning.md` [DONE]**
  - Chay kiem thu toan du an `.\mvnw.cmd -B clean test "-Dtest=!MootCourtClubApplicationTests"`, quet kiem tra 0 inline CSS/JS, 0 chuoi tieng Viet hardcode trong `.js`.
  - Xuat bao cao chi tiet `preparePhaseB_REPORT.md` o goc du an de gui Dev Frontend (chot ro `B6`, `B7`, `B8`, `P19`, `P23`, `Header`, cac bien model & `data-*` moi bo sung, va luu y gop `main.js`).
  - Danh dau `[DONE]` toan bo Task `8.1`–`8.5` va ghi nhat ki day du cac file da tac dong vao `.agent/Learning.md`.

---

## GIAI DOAN 7: THIET KE GIAO DIEN (UI/UX), TRANG TRI VA TRIEN KHAI PUBLIC (BUOC CUOI CUNG)

Muc tieu: Khoac ao giao dien chuyen nghiep lay cam hung tu CityUHK School of Law (`https://www.cityu.edu.hk/en/slw/`), dat chuan Responsive va toi uu hieu nang. *(Dev Frontend dung Pha A doc lap trong `ui-prototype/` song song tu sau Task 2.1, sau Task 6.2 moi rap vao `templates/` & `static/`).*

- [ ] **Task 7.1: [OWNER: FRONTEND] Xay dung Design System & Layout Public (`EI-01`, `EI-03`, `EI-04`)**
  - Pha A trong `ui-prototype/`: hoan thien he thong CSS (bang mau hoc thuat Luat: Xanh Navy, Do do, Vang dong, Trang dinh nghia bang CSS variables; font ho tro Tieng Viet nhu Inter / Be Vietnam Pro, co chu noi dung >= 16px, do tuong phan dat chuan WCAG 2.1 AA).
  - Pha B (sau Task 6.2): dua CSS/JS vao `static/css/` & `static/js/main.js` (giu co `window.__appInitialized`, mo/dong Hamburger menu, Toast; tuyet doi khong hardcode text Tieng Viet trong `.js`, doc tu thuoc tinh `data-*`), hoan thien `templates/fragments/public_layout.html`, `header.html` va `footer.html`.

- [ ] **Task 7.2: [OWNER: FRONTEND] Trang tri Trang chu & Cac trang Gioi thieu CLB (`EI-02`, `EI-03`)**
  - Dung mau o Pha A trong `ui-prototype/` roi rap vao `templates/public/`: `home.html` (Hero Banner/Slider sac net, gioi thieu CLB, Card Grid ty le 16:9 cho Tin noi bat & Tin moi nhat), `about.html`, `members.html` (phong cach Our People), `achievements.html` (moc thoi gian), `contact.html`.

- [ ] **Task 7.3: [OWNER: FRONTEND] Trang tri Cong Tin tuc, Chi tiet bai viet & Khu vuc Binh luan (`QA-01`, `QA-02`, `EI-05`)**
  - Dung mau o Pha A trong `ui-prototype/` roi rap vao `templates/public/`: `article_list.html` (luoi the, nhan danh muc, bo loc dang chon, phan trang) va `article_detail.html` (cot doc toi uu, anh tu co gian, nut chia se Facebook, nut sao chep lien ket hien Toast qua `data-*`, khu vuc binh luan va loi theo tung truong).

- [ ] **Task 7.4: [OWNER: FRONTEND] Trang tri Khu vuc Quan tri CMS Admin & Trang loi 404/500 (`QA-03`, `EI-05`)**
  - Dung mau o Pha A trong `ui-prototype/` roi rap vao `templates/admin/` & `templates/error/`: `admin_layout.html`, `login.html`, `dashboard.html`, cac trang danh sach/form (giu nguyen toan bo `th:*`, `name`, `th:action`, CSRF, Quill CDN), `media_list.html` + Modal chon anh, `error/404.html` va `error/500.html`.

- [ ] **Task 7.5: [OWNER: FRONTEND + LEAD] Toi uu Hieu nang, Kiem thu Responsive & Dong goi Public (`QA-04`, `QA-05`, `EI-03`, `EI-08`)**
  - **[FRONTEND]:** Bo sung `loading="lazy"` cho anh trong luoi tin tuc, thanh tuu va thu vien anh; kiem thu hien thi khong vo bo cuc, khong tran ngang tren 3 kich thuoc: Desktop (>= 1280px), Tablet (768px-1024px), Mobile (360px-430px).
  - **[LEAD]:** Do kiem hieu nang TTFB <= 1.5s va tong thoi gian tai trang < 3s; dong goi file `.jar` / tao `Dockerfile`, cau hinh bien moi truong Production va trien khai public qua HTTPS.

---

## TASK 9: [OWNER: FRONTEND - LEAD GIAO] SRS 1.3 - MENU DONG, HEADER KIEU CITYUHK & MAU THEO LOGO (nhanh `feat/menu-cms`)

- [x] **Task 9.1: Doi bang mau theo logo & dua logo that vao header, footer, favicon (`EI-04`) [DONE]**
- [x] **Task 9.2: Backend `MenuItem` - schema `menu_items`, entity, repository, service, validation, cache (`FR-04.08`, `BR-03`, `QA-08`) [DONE]**
- [x] **Task 9.3: Dua cay menu va breadcrumb vao moi trang public (`FR-01.06`) [DONE]**
- [x] **Task 9.4: Giao dien header, dropdown 3 cap, menu dien thoai dang cay (`EI-01`, `EI-03`) [DONE]**
- [x] **Task 9.5: Trang quan tri menu `/admin/menus` (`FR-04.08`, `EI-05`) [DONE]**
- [x] **Task 9.6: Kiem thu tong the (unit, controller, Playwright) [DONE]**