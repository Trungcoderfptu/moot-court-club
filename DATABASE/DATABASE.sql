IF DB_ID(N'ClubWebsiteDB') IS NULL
BEGIN
    CREATE DATABASE ClubWebsiteDB;
END
GO

USE ClubWebsiteDB;
GO

-- Bang luu tru tai khoan quan tri vien dang nhap vao he thong CMS
CREATE TABLE admin_users (
    id INT IDENTITY(1,1) PRIMARY KEY, -- Khoa chinh tu tang dinh danh quan tri vien
    username NVARCHAR(50) NOT NULL UNIQUE, -- Ten dang nhap duy nhat cua quan tri vien
    email NVARCHAR(100) NOT NULL UNIQUE, -- Dia chi email duy nhat cua quan tri vien
    password_hash NVARCHAR(255) NOT NULL, -- Mat khau da bam an toan (BCrypt/Argon2)
    full_name NVARCHAR(100) NOT NULL, -- Ho va ten hien thi cua quan tri vien
    is_active BIT NOT NULL DEFAULT 1, -- Trang thai hoat dong cua tai khoan (1: hoat dong, 0: khoa)
    created_at DATETIME2 NOT NULL DEFAULT GETDATE() -- Thoi diem tao tai khoan
);
GO

-- Bang luu tru danh muc phan loai tin tuc va bai viet
CREATE TABLE categories (
    id INT IDENTITY(1,1) PRIMARY KEY, -- Khoa chinh tu tang dinh danh danh muc
    name NVARCHAR(100) NOT NULL, -- Ten hien thi cua danh muc
    slug NVARCHAR(120) NOT NULL UNIQUE, -- Chuoi duong dan than thien khong dau duy nhat
    description NVARCHAR(500) NULL, -- Mo ta ngan ve noi dung danh muc
    display_order INT NOT NULL DEFAULT 0 -- Thu tu uu tien hien thi danh muc
);
GO

-- Bang luu tru cac the (tag) gan vao bai viet de ho tro loc va tim kiem
CREATE TABLE tags (
    id INT IDENTITY(1,1) PRIMARY KEY, -- Khoa chinh tu tang dinh danh the
    name NVARCHAR(100) NOT NULL, -- Ten hien thi cua the
    slug NVARCHAR(120) NOT NULL UNIQUE -- Chuoi duong dan than thien khong dau duy nhat
);
GO

-- Bang luu tru noi dung bai viet, tin tuc, trang thai xuat ban va thong tin SEO
CREATE TABLE articles (
    id INT IDENTITY(1,1) PRIMARY KEY, -- Khoa chinh tu tang dinh danh bai viet
    title NVARCHAR(255) NOT NULL, -- Tieu de bai viet
    slug NVARCHAR(255) NOT NULL UNIQUE, -- Duong dan URL than thien khong dau duy nhat
    summary NVARCHAR(500) NULL, -- Mo ta ngan tom tat noi dung bai viet
    content NVARCHAR(MAX) NOT NULL, -- Noi dung chi tiet bai viet dinh dang HTML
    thumbnail_url NVARCHAR(500) NULL, -- Duong dan anh dai dien cua bai viet
    category_id INT NOT NULL, -- Khoa ngoai lien ket toi danh muc bai viet
    author_id INT NOT NULL, -- Khoa ngoai lien ket toi quan tri vien tao bai viet
    status NVARCHAR(20) NOT NULL DEFAULT 'DRAFT', -- Trang thai bai viet (DRAFT, PUBLISHED, HIDDEN)
    is_featured BIT NOT NULL DEFAULT 0, -- Danh dau tin noi bat hien thi o trang chu
    view_count INT NOT NULL DEFAULT 0, -- Bo dem so luot xem bai viet
    meta_description NVARCHAR(300) NULL, -- The mo ta phuc vu SEO va chia se mang xa hoi
    published_at DATETIME2 NULL, -- Thoi diem xuat ban cong khai bai viet
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(), -- Thoi diem tao ban ghi bai viet
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(), -- Thoi diem cap nhat bai viet gan nhat
    CONSTRAINT FK_articles_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE NO ACTION,
    CONSTRAINT FK_articles_author FOREIGN KEY (author_id) REFERENCES admin_users(id) ON DELETE NO ACTION,
    CONSTRAINT CK_articles_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'HIDDEN')),
    CONSTRAINT CK_articles_view_count CHECK (view_count >= 0)
);
GO

-- Bang trung gian lien ket quan he nhieu-nhieu giua bai viet va the
CREATE TABLE article_tags (
    article_id INT NOT NULL, -- Khoa ngoai tro toi bai viet
    tag_id INT NOT NULL, -- Khoa ngoai tro toi the duoc gan
    CONSTRAINT PK_article_tags PRIMARY KEY (article_id, tag_id),
    CONSTRAINT FK_article_tags_article FOREIGN KEY (article_id) REFERENCES articles(id) ON DELETE CASCADE,
    CONSTRAINT FK_article_tags_tag FOREIGN KEY (tag_id) REFERENCES tags(id) ON DELETE CASCADE
);
GO

-- Bang luu tru binh luan cua khach truy cap va trang thai kiem duyet
CREATE TABLE comments (
    id INT IDENTITY(1,1) PRIMARY KEY, -- Khoa chinh tu tang dinh danh binh luan
    article_id INT NOT NULL, -- Khoa ngoai tro toi bai viet duoc binh luan
    author_name NVARCHAR(80) NOT NULL, -- Ten hien thi cua nguoi gui binh luan
    author_email NVARCHAR(100) NULL, -- Email tuy chon cua nguoi gui (chi hien thi trong CMS)
    content NVARCHAR(1000) NOT NULL, -- Noi dung van ban thuan cua binh luan
    status NVARCHAR(20) NOT NULL DEFAULT 'PENDING', -- Trang thai kiem duyet (PENDING, APPROVED, HIDDEN)
    client_ip VARCHAR(45) NULL, -- Dia chi IP nguoi gui dung de gioi han tan suat chong spam
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(), -- Thoi diem gui binh luan
    CONSTRAINT FK_comments_article FOREIGN KEY (article_id) REFERENCES articles(id) ON DELETE CASCADE,
    CONSTRAINT CK_comments_status CHECK (status IN ('PENDING', 'APPROVED', 'HIDDEN'))
);
GO

-- Bang luu tru thong tin thu vien tep hinh anh tai len he thong
CREATE TABLE media_files (
    id INT IDENTITY(1,1) PRIMARY KEY, -- Khoa chinh tu tang dinh danh tep anh
    file_name NVARCHAR(255) NOT NULL, -- Ten tep goc hoac ten hien thi cua anh
    file_path NVARCHAR(500) NOT NULL, -- Duong dan luu tru tep anh tren may chu
    mime_type VARCHAR(100) NOT NULL, -- Dinh dang MIME cua tep anh (image/jpeg, image/png, image/webp)
    file_size BIGINT NOT NULL, -- Dung luong tep tinh bang byte (toi da 5MB)
    uploaded_by INT NOT NULL, -- Khoa ngoai tro toi quan tri vien da tai tep len
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(), -- Thoi diem tai tep len
    CONSTRAINT FK_media_files_admin FOREIGN KEY (uploaded_by) REFERENCES admin_users(id) ON DELETE NO ACTION,
    CONSTRAINT CK_media_files_size CHECK (file_size > 0 AND file_size <= 5242880)
);
GO

-- Bang luu tru danh sach banner quang ba hien thi tai trang chu
CREATE TABLE banners (
    id INT IDENTITY(1,1) PRIMARY KEY, -- Khoa chinh tu tang dinh danh banner
    title NVARCHAR(200) NOT NULL, -- Tieu de chinh hien thi tren banner
    subtitle NVARCHAR(500) NULL, -- Tieu de phu hoac mo ta ngan tren banner
    image_url NVARCHAR(500) NOT NULL, -- Duong dan hinh anh nen cua banner
    target_url NVARCHAR(500) NULL, -- Lien ket dich khi nguoi dung nhan vao banner
    display_order INT NOT NULL DEFAULT 0, -- Thu tu sap xep hien thi banner
    is_active BIT NOT NULL DEFAULT 1 -- Trang thai bat tat hien thi banner (1: hien, 0: an)
);
GO

-- Bang luu tru danh sach thanh vien Ban chu nhiem cau lac bo
CREATE TABLE executive_members (
    id INT IDENTITY(1,1) PRIMARY KEY, -- Khoa chinh tu tang dinh danh thanh vien
    full_name NVARCHAR(100) NOT NULL, -- Ho va ten thanh vien Ban chu nhiem
    role_title NVARCHAR(100) NOT NULL, -- Chuc vu dam nhiem trong cau lac bo
    term NVARCHAR(50) NOT NULL, -- Nhiem ky hoat dong cua thanh vien
    avatar_url NVARCHAR(500) NULL, -- Duong dan anh dai dien thanh vien
    bio NVARCHAR(MAX) NULL, -- Mo ta ngan ve tieu su hoac dong gop
    display_order INT NOT NULL DEFAULT 0, -- Thu tu uu tien hien thi tren trang co cau
    is_active BIT NOT NULL DEFAULT 1 -- Trang thai hien thi thanh vien (1: hien, 0: an)
);
GO

-- Bang luu tru cac giai thuong va cot moc thanh tuu cua cau lac bo
CREATE TABLE achievements (
    id INT IDENTITY(1,1) PRIMARY KEY, -- Khoa chinh tu tang dinh danh thanh tuu
    title NVARCHAR(255) NOT NULL, -- Ten giai thuong hoac cot moc thanh tuu
    achieved_year NVARCHAR(50) NOT NULL, -- Nam hoac moc thoi gian dat duoc thanh tuu
    description NVARCHAR(MAX) NULL, -- Mo ta chi tiet ve thanh tuu
    image_url NVARCHAR(500) NULL, -- Duong dan hinh anh minh hoa thanh tuu
    display_order INT NOT NULL DEFAULT 0 -- Thu tu uu tien sap xep hien thi
);
GO

-- Bang luu tru cau hinh noi dung tinh (trang Ve chung toi va thong tin lien he)
CREATE TABLE club_settings (
    setting_key VARCHAR(100) PRIMARY KEY, -- Khoa dinh danh duy nhat cua muc cau hinh
    setting_value NVARCHAR(MAX) NULL, -- Noi dung gia tri cau hinh (van ban hoac HTML)
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE() -- Thoi diem cap nhat cau hinh gan nhat
);
GO

-- DU LIEU MAU
INSERT INTO admin_users (username, email, password_hash, full_name, is_active)
VALUES (N'admin', N'admin@clbtaichinh.edu.vn', N'admin', N'Quản trị viên hệ thống', 1);

INSERT INTO categories (name, slug, description, display_order) VALUES
(N'Phân tích thị trường', N'phan-tich-thi-truong', N'Các bài phân tích vĩ mô, chứng khoán và dòng tiền định kỳ.', 1),
(N'Kiến thức tài chính', N'kien-thuc-tai-chinh', N'Tài liệu nhập môn đầu tư, quản lý tài chính cá nhân và doanh nghiệp.', 2),
(N'Hoạt động câu lạc bộ', N'hoat-dong-cau-lac-bo', N'Tin tức hội thảo, cuộc thi học thuật và sinh hoạt chuyên môn.', 3);

INSERT INTO tags (name, slug) VALUES
(N'Chứng khoán', N'chung-khoan'),
(N'Kinh tế vĩ mô', N'kinh-te-vi-mo'),
(N'Tài chính cá nhân', N'tai-chinh-ca-nhan'),
(N'Hội thảo', N'hoi-thao');

INSERT INTO articles (title, slug, summary, content, thumbnail_url, category_id, author_id, status, is_featured, view_count, meta_description, published_at) VALUES
(N'Tổng quan thị trường tài chính quý IV năm 2026', N'tong-quan-thi-truong-tai-chinh-quy-iv-2026', N'Điểm lại diễn biến lãi suất, tỷ giá và dòng vốn đầu tư trong quý cuối năm.', N'<p>Thị trường tài chính quý IV ghi nhận sự ổn định của mặt bằng lãi suất điều hành cùng xu hướng dịch chuyển dòng vốn vào các nhóm ngành sản xuất.</p><p>Báo cáo tổng hợp các chỉ số vĩ mô trọng yếu giúp sinh viên theo dõi sát bối cảnh kinh tế hiện tại.</p>', N'/uploads/articles/market-q4-2026.jpg', 1, 1, 'PUBLISHED', 1, 128, N'Báo cáo tổng quan thị trường tài chính và kinh tế vĩ mô quý IV năm 2026.', GETDATE()),
(N'Hướng dẫn đọc báo cáo tài chính cơ bản cho sinh viên', N'huong-dan-doc-bao-cao-tai-chinh-co-ban', N'Cách tiếp cận bảng cân đối kế toán, kết quả kinh doanh và lưu chuyển tiền tệ.', N'<p>Đọc hiểu báo cáo tài chính là kỹ năng nền tảng giúp đánh giá sức khỏe doanh nghiệp trước khi ra quyết định phân tích.</p><p>Bài viết trình bày ba báo cáo cốt lõi kèm ví dụ minh họa thực tế.</p>', N'/uploads/articles/financial-report-guide.jpg', 2, 1, 'PUBLISHED', 1, 95, N'Hướng dẫn từng bước đọc hiểu báo cáo tài chính doanh nghiệp cho người mới.', GETDATE()),
(N'Phát động cuộc thi Phân tích Đầu tư Sinh viên 2026', N'phat-dong-cuoc-thi-phan-tich-dau-tu-2026', N'Sân chơi học thuật thường niên dành cho sinh viên yêu thích lĩnh vực tài chính.', N'<p>Cuộc thi chính thức mở cổng thông tin thể lệ với ba vòng thi chuyên sâu về định giá và thuyết trình danh mục.</p>', N'/uploads/articles/investment-contest-2026.jpg', 3, 1, 'PUBLISHED', 1, 64, N'Thông tin chi tiết về cuộc thi Phân tích Đầu tư Sinh viên năm 2026.', GETDATE()),
(N'Bản nháp chuyên đề quản trị rủi ro danh mục', N'ban-nhap-chuyen-de-quan-tri-rui-ro', N'Nội dung đang được ban chuyên môn rà soát trước khi xuất bản.', N'<p>Dự thảo tài liệu hướng dẫn phân bổ tài sản và đo lường độ biến động danh mục.</p>', NULL, 2, 1, 'DRAFT', 0, 0, N'Chuyên đề quản trị rủi ro danh mục đầu tư.', NULL);

INSERT INTO article_tags (article_id, tag_id) VALUES
(1, 1),
(1, 2),
(2, 1),
(2, 3),
(3, 4);

INSERT INTO comments (article_id, author_name, author_email, content, status, client_ip) VALUES
(1, N'Nguyễn Minh Anh', N'minhanh@example.com', N'Bài tổng hợp số liệu rất rõ ràng và dễ theo dõi, cảm ơn ban chuyên môn.', 'APPROVED', '127.0.0.1'),
(2, N'Trần Quốc Bảo', NULL, N'Mong câu lạc bộ ra thêm phần hai phân tích sâu về các chỉ số dòng tiền.', 'PENDING', '127.0.0.1');

INSERT INTO media_files (file_name, file_path, mime_type, file_size, uploaded_by) VALUES
(N'market-q4-2026.jpg', N'/uploads/articles/market-q4-2026.jpg', 'image/jpeg', 245760, 1),
(N'banner-home-1.jpg', N'/uploads/banners/banner-home-1.jpg', 'image/jpeg', 512000, 1);

INSERT INTO banners (title, subtitle, image_url, target_url, display_order, is_active) VALUES
(N'Câu lạc bộ Tài chính Sinh viên', N'Kết nối tri thức tài chính hiện đại và thực tiễn thị trường.', N'/uploads/banners/banner-home-1.jpg', N'/ve-chung-toi', 1, 1),
(N'Báo cáo Tiêu điểm Quý IV/2026', N'Cập nhật góc nhìn phân tích chuyên sâu từ Ban Chuyên môn.', N'/uploads/articles/market-q4-2026.jpg', N'/tin-tuc/tong-quan-thi-truong-tai-chinh-quy-iv-2026', 2, 1);

INSERT INTO executive_members (full_name, role_title, term, avatar_url, bio, display_order, is_active) VALUES
(N'Lê Hoàng Nam', N'Chủ nhiệm Câu lạc bộ', N'2025 - 2026', N'/uploads/members/nam.jpg', N'Phụ trách định hướng chiến lược và điều phối hoạt động chung của câu lạc bộ.', 1, 1),
(N'Phạm Thu Hà', N'Phó Chủ nhiệm Chuyên môn', N'2025 - 2026', N'/uploads/members/ha.jpg', N'Quản lý chất lượng nội dung bài viết phân tích và các buổi sinh hoạt học thuật.', 2, 1),
(N'Đặng Quang Huy', N'Trưởng ban Truyền thông', N'2025 - 2026', N'/uploads/members/huy.jpg', N'Phụ trách vận hành cổng thông tin và kết nối sinh viên trên các kênh truyền thông.', 3, 1);

INSERT INTO achievements (title, achieved_year, description, image_url, display_order) VALUES
(N'Giải Nhất Cuộc thi Phân tích Tài chính Sinh viên cấp Thành phố', N'2026', N'Đội tuyển đại diện câu lạc bộ xuất sắc giành ngôi vị cao nhất với báo cáo định giá doanh nghiệp sản xuất.', N'/uploads/achievements/award-2026.jpg', 1),
(N'Câu lạc bộ Học thuật Tiêu biểu cấp Trường', N'2025', N'Ghi nhận đóng góp nổi bật trong việc tổ chức 12 hội thảo chuyên đề tài chính cho hơn 1.500 lượt sinh viên.', N'/uploads/achievements/award-2025.jpg', 2);

INSERT INTO club_settings (setting_key, setting_value) VALUES
('club_name', N'Câu lạc bộ Tài chính'),
('club_short_intro', N'Cổng thông tin học thuật chia sẻ kiến thức tài chính, phân tích thị trường và hoạt động sinh viên.'),
('about_us_html', N'<h2>Về chúng tôi</h2><p>Câu lạc bộ Tài chính là môi trường học thuật giúp sinh viên rèn luyện tư duy phân tích, cập nhật biến động kinh tế và tiếp cận thực tiễn nghề nghiệp.</p><h3>Tầm nhìn và Sứ mệnh</h3><p>Xây dựng cộng đồng sinh viên tài chính chủ động, minh bạch thông tin và ứng dụng công nghệ vào phân tích dữ liệu.</p>'),
('contact_email', N'lienhe@clbtaichinh.edu.vn'),
('contact_facebook', N'https://www.facebook.com/clbtaichinh'),
('contact_address', N'Phòng sinh hoạt CLB - Khu giảng đường, Trường Đại học');
GO