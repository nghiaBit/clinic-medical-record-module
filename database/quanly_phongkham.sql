-- =============================================================================
-- CƠ SỞ DỮ LIỆU: quanly_phongkham
-- Đề tài: Xây dựng Hệ thống Quản lý Phòng khám trên Nền tảng Web (Nhóm 11)
-- Module C: Quản lý Hồ sơ Bệnh án — Vũ Quốc Nghĩa (B23DCAT212)
-- Ánh xạ kế thừa User -> Doctor theo Cách 3 (1 bảng / 1 lớp, Chương 8 tr. 170)
-- =============================================================================

CREATE DATABASE IF NOT EXISTS quanly_phongkham
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE quanly_phongkham;

-- 1. Bảng tblUser (Đồng bộ Phần I Toàn hệ thống)
CREATE TABLE IF NOT EXISTS tblUser (
    ID          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    fullName    VARCHAR(100) NOT NULL,
    dob         DATE         NULL,
    phone       VARCHAR(20)  NULL,
    email       VARCHAR(100) NULL,
    role        VARCHAR(30)  NOT NULL,
    tblClinicID INT          NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Bảng Doctor (PK kiêm FK trỏ tới tblUser.ID)
CREATE TABLE IF NOT EXISTS Doctor (
    tblUserID INT          PRIMARY KEY,
    specialty VARCHAR(100) NOT NULL,
    CONSTRAINT fk_doctor_user
        FOREIGN KEY (tblUserID) REFERENCES tblUser(ID)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Bảng tblClient (Khách hàng/Bệnh nhân dùng chung toàn hệ thống)
CREATE TABLE IF NOT EXISTS tblClient (
    ID       INT AUTO_INCREMENT PRIMARY KEY,
    fullName VARCHAR(100) NOT NULL,
    dob      DATE         NOT NULL,
    gender   VARCHAR(16)  NULL,
    phone    VARCHAR(20)  NULL,
    address  VARCHAR(255) NULL,
    CIN      VARCHAR(20)  NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Bảng tblMedicalRecord (Hồ sơ bệnh án — xóa logic qua cột status)
CREATE TABLE IF NOT EXISTS tblMedicalRecord (
    ID           INT AUTO_INCREMENT PRIMARY KEY,
    tblClientID  INT         NOT NULL,
    doctorID     INT         NOT NULL,
    checkUpDate  DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    symptoms     TEXT        NOT NULL,
    diagnosis    TEXT        NOT NULL,
    prescription TEXT        NULL,
    conclusion   TEXT        NULL,
    note         TEXT        NULL,
    status       VARCHAR(20) NOT NULL DEFAULT 'Active',
    CONSTRAINT fk_mr_client
        FOREIGN KEY (tblClientID) REFERENCES tblClient(ID)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_mr_doctor
        FOREIGN KEY (doctorID) REFERENCES Doctor(tblUserID)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_mr_status
        CHECK (status IN ('Active', 'Inactive', 'Archived'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- =============================================================================
-- DỮ LIỆU MẪU KHỞI TẠO (SEED DATA)
-- =============================================================================

INSERT IGNORE INTO tblUser (ID, username, password, fullName, dob, phone, email, role, tblClinicID) VALUES
(1, 'bs.tuan',  '123456', 'BS. Nguyễn Minh Tuấn', '1982-04-15', '0912345678', 'tuan.nm@clinic.vn',  'DOCTOR', 1),
(2, 'bs.huong', '123456', 'BS. Trần Thu Hương',   '1986-09-22', '0913456789', 'huong.tt@clinic.vn', 'DOCTOR', 1),
(3, 'bs.hung',  '123456', 'BS. Lê Quang Hùng',    '1979-11-05', '0914567890', 'hung.lq@clinic.vn',  'DOCTOR', 1);

INSERT IGNORE INTO Doctor (tblUserID, specialty) VALUES
(1, 'Nội tổng quát'),
(2, 'Tai Mũi Họng'),
(3, 'Tim mạch');

INSERT IGNORE INTO tblClient (ID, fullName, dob, gender, phone, address, CIN) VALUES
(1, 'Nguyễn Văn An',  '1995-03-12', 'Nam', '0987111222', '120 Nguyễn Trãi, Thanh Xuân, Hà Nội', '001095012345'),
(2, 'Trần Thị Bích',  '1989-07-24', 'Nữ',  '0987222333', '45 Cầu Giấy, Cầu Giấy, Hà Nội',       '001189023456'),
(3, 'Lê Hoàng Nam',   '2001-11-08', 'Nam', '0987333444', '88 Trần Phú, Hà Đông, Hà Nội',        '001201034567'),
(4, 'Phạm Mai Linh',  '1992-05-19', 'Nữ',  '0987444555', '15 Láng Hạ, Đống Đa, Hà Nội',         '001192045678'),
(5, 'Đỗ Quốc Khánh',  '1975-01-30', 'Nam', '0987555666', '210 Giải Phóng, Hai Bà Trưng, Hà Nội','001075056789');

INSERT IGNORE INTO tblMedicalRecord (ID, tblClientID, doctorID, checkUpDate, symptoms, diagnosis, prescription, conclusion, note, status) VALUES
(1, 1, 1, '2026-11-20 08:30:00',
 'Đau vùng thượng vị âm ỉ sau ăn, ợ chua, buồn nôn nhẹ về đêm',
 'Viêm loét dạ dày - tá tràng cấp mức độ nhẹ',
 'Omeprazole 20mg x 14 viên (sáng 1 viên trước ăn 30 phút); Phosphalugel x 20 gói (uống khi đau)',
 'Điều trị nội khoa ngoại trú 14 ngày, hạn chế đồ cay nóng và cà phê',
 'Hẹn tái khám sau 2 tuần để đánh giá đáp ứng thuốc',
 'Active'),

(2, 2, 2, '2026-11-21 09:45:00',
 'Đau rát họng, ho khan kéo dài 4 ngày, sốt nhẹ 38 độ C, khàn tiếng',
 'Viêm họng cấp kèm viêm thanh quản nhẹ',
 'Augmentin 625mg x 10 viên (ngày 2 lần sau ăn); Alphachymotrypsin x 20 viên; Nước muối sinh lý súc họng',
 'Nghỉ ngơi, uống đủ nước ấm, hạn chế nói nhiều trong 5 ngày',
 'Nếu sốt trên 39 độ C cần quay lại kiểm tra sớm',
 'Active'),

(3, 3, 1, '2026-11-22 14:15:00',
 'Mệt mỏi, đau đầu vùng trán, hắt hơi, chảy nước mũi trong liên tục buổi sáng',
 'Viêm mũi dị ứng theo mùa',
 'Cetirizine 10mg x 10 viên (tối 1 viên); Xịt mũi Fluticasone ngày 1 lần mỗi bên',
 'Tránh phấn hoa, bụi mịn và thay đổi nhiệt độ đột ngột',
 'Theo dõi triệu chứng trong 10 ngày',
 'Active'),

(4, 4, 3, '2026-11-24 10:20:00',
 'Hồi hộp đánh trống ngực khi gắng sức, chóng mặt nhẹ, huyết áp đo 145/90 mmHg',
 'Tăng huyết áp độ 1 chưa biến chứng',
 'Amlodipine 5mg x 30 viên (sáng 1 viên sau ăn); Đo huyết áp tại nhà sáng - tối',
 'Chế độ ăn giảm muối dưới 5g/ngày, đi bộ nhẹ nhàng 30 phút mỗi ngày',
 'Tái khám chuyên khoa Tim mạch sau 1 tháng mang theo sổ theo dõi huyết áp',
 'Active'),

(5, 5, 3, '2026-11-25 15:40:00',
 'Đau tức ngực nhẹ thoáng qua khi leo cầu thang, tiền sử rối loạn mỡ máu',
 'Rối loạn lipid máu hỗn hợp, theo dõi thiếu máu cơ tim thoáng qua',
 'Atorvastatin 20mg x 30 viên (uống buổi tối); Aspirin 81mg x 30 viên (sau ăn sáng)',
 'Cần làm thêm xét nghiệm lipid máu và điện tâm đồ gắng sức ở lần tái khám',
 'Ngưng thuốc lá hoàn toàn, tái khám sau 14 ngày',
 'Active'),

(6, 1, 2, '2026-10-10 11:00:00',
 'Ngạt mũi hai bên, đau nhức vùng xoang hàm, dịch mũi đặc vàng',
 'Viêm xoang hàm cấp tính',
 'Cefuroxime 500mg x 14 viên; Xịt rửa mũi ưu trương ngày 3 lần',
 'Đã hoàn thành đợt điều trị và hồi phục hoàn toàn',
 'Hồ sơ đã đóng lưu trữ theo quy chế y tế',
 'Archived');
