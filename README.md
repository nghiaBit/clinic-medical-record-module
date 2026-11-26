# Module Quản lý Hồ sơ Bệnh án — Hệ thống Quản lý Phòng khám (Nhóm 11)

- **Môn học:** Phân tích và Thiết kế Hệ thống Thông tin (`PTTKHTTT-11`)
- **Đề tài nhóm:** Xây dựng Hệ thống Quản lý Phòng khám trên Nền tảng Web
- **Module phụ trách:** Module C — Quản lý Hồ sơ Bệnh án
- **Sinh viên thực hiện:** Vũ Quốc Nghĩa (`B23DCAT212`)

---

## 1. Kiến trúc & Cấu trúc mã nguồn

Dự án được cài đặt bằng **Java 21** theo kiến trúc **Web 3 tầng (MVC + DAO + Singleton)**, đồng bộ 100% với tài liệu phân tích thiết kế và lược đồ CSDL `quanly_phongkham` của Nhóm 11:

```text
MedicalRecordModule/
├── config/
│   └── db.properties                    # Cấu hình kết nối MySQL JDBC & cổng HTTP (8080)
├── database/
│   └── quanly_phongkham.sql             # Script DDL 4 bảng (tblUser, Doctor, tblClient, tblMedicalRecord) + dữ liệu mẫu
├── lib/
│   └── mysql-connector-j-9.7.0.jar      # MySQL Connector/J JDBC Driver
├── src/
│   ├── main/java/
│   │   ├── app/
│   │   │   └── ClinicWebServer.java     # Web Application Container (HTTP port 8080)
│   │   ├── model/                       # Lớp thực thể (Entity)
│   │   │   ├── User.java
│   │   │   ├── Doctor.java              # Kế thừa User (ánh xạ kế thừa 1 bảng/1 lớp)
│   │   │   ├── Client.java              # Đồng bộ bảng tblClient toàn hệ thống
│   │   │   └── MedicalRecord.java       # Kiểm tra bất biến OCL & updateAttributes()
│   │   ├── exception/                   # Ngoại lệ nghiệp vụ (Design by Contract)
│   │   │   ├── ValidationException.java
│   │   │   └── NotFoundException.java
│   │   ├── dao/                         # Tầng truy cập dữ liệu (DAO Pattern + Singleton)
│   │   │   ├── IConnectionProvider.java
│   │   │   ├── IMedicalRecordDAO.java
│   │   │   ├── IClientDAO.java
│   │   │   ├── IDoctorDAO.java
│   │   │   ├── DatabaseConnection.java  # Mẫu thiết kế Singleton quản lý JDBC Connection
│   │   │   ├── DAO.java                 # Lớp cơ sở DAO
│   │   │   ├── MedicalRecordDAO.java    # PreparedStatement + Transaction COMMIT/ROLLBACK
│   │   │   ├── ClientDAO.java
│   │   │   ├── DoctorDAO.java
│   │   │   └── demo/
│   │   │       └── DemoClinicDataStore.java
│   │   ├── controller/                  # Tầng điều khiển nghiệp vụ
│   │   │   ├── IMedicalRecordController.java
│   │   │   └── MedicalRecordController.java
│   │   └── view/                        # Tầng giao diện Web (5 màn hình chính + Đăng nhập)
│   │       ├── ViewTemplate.java
│   │       ├── DoctorLoginView.java
│   │       ├── MedicalRecordHomeView.java
│   │       ├── SearchMedicalRecordView.java
│   │       ├── MedicalRecordDetailView.java
│   │       ├── CreateMedicalRecordView.java
│   │       └── UpdateMedicalRecordView.java
│   └── test/java/test/
│       └── MedicalRecordControllerTest.java  # 16 ca kiểm thử tự động toàn bộ 5 Use Case & ngoại lệ
├── run.bat                              # Khởi chạy nhanh trên Windows
└── run.ps1                              # Khởi chạy bằng PowerShell
```

---

## 2. Các chức năng nghiệp vụ đã cài đặt

1. **Đăng nhập Bác sĩ (`UC-MR-00`):** Xác thực tài khoản vai trò `DOCTOR`, quản lý phiên làm việc bằng cookie `HttpOnly`.
2. **Tìm kiếm hồ sơ bệnh án (`UC-MR-01`):** Lọc danh sách hồ sơ trạng thái `Active` theo từ khóa (tên bệnh nhân, triệu chứng, chẩn đoán), mã bệnh nhân, mã bác sĩ và ngày lập (`dd/MM/yyyy`).
3. **Xem chi tiết hồ sơ bệnh án (`UC-MR-02`):** Kiểm tra quyền `DOCTOR`, hiển thị đầy đủ thông tin `Client`, `Doctor` và 5 trường chuyên môn (`Triệu chứng`, `Chẩn đoán`, `Đơn thuốc`, `Kết luận`, `Ghi chú`).
4. **Tạo mới hồ sơ bệnh án (`UC-MR-03`):** Kiểm tra trực tuyến `Client` / `Doctor` qua API, xác thực trường bắt buộc, lưu giao dịch nguyên tử (`COMMIT`/`ROLLBACK`) ở trạng thái `Active`.
5. **Cập nhật hồ sơ bệnh án (`UC-MR-04`):** Chỉ cho phép sửa hồ sơ `Active`, khóa các trường định danh chỉ đọc, cập nhật giao dịch nguyên tử.
6. **Xóa logic hồ sơ bệnh án (`UC-MR-05`):** Xác nhận bằng hộp thoại, chuyển `status = 'Inactive'` thay vì xóa vật lý; tự động chặn sửa/xóa với hồ sơ `Archived`.

---

## 3. Hướng dẫn chạy & kiểm thử

### Yêu cầu môi trường
- **JDK 17+** (khuyến nghị JDK 21)
- **MySQL 8.0 / 9.x** *(tùy chọn — nếu dịch vụ MySQL đang tắt, ứng dụng tự động dùng dữ liệu mẫu trong bộ nhớ để chạy thử ngay)*

### Chạy ứng dụng Web
```powershell
# Trên Windows PowerShell tại thư mục gốc dự án:
.\run.ps1
# Hoặc nhấp đúp file run.bat
```
Sau đó mở trình duyệt tại **`http://localhost:8080`** và đăng nhập tài khoản bác sĩ mẫu:
- `bs.tuan` / `123456` — BS. Nguyễn Minh Tuấn (Nội tổng quát)
- `bs.huong` / `123456` — BS. Trần Thu Hương (Tai Mũi Họng)
- `bs.hung` / `123456` — BS. Lê Quang Hùng (Tim mạch)

### Chạy với MySQL thật (`quanly_phongkham`)
1. Khởi động MySQL Server và thực thi file `database/quanly_phongkham.sql`.
2. Cập nhật `db.user` và `db.password` trong `config/db.properties`.
3. Chạy lại `.\run.ps1` (hoặc `run.bat`).

### Chạy bộ kiểm thử tự động (16/16 ca đạt yêu cầu)
```powershell
javac -encoding UTF-8 -cp "out;lib/*" -d out-test src/test/java/test/MedicalRecordControllerTest.java
java -Dfile.encoding=UTF-8 -cp "out;out-test;lib/*" test.MedicalRecordControllerTest
```
