package controller;

import dao.IClientDAO;
import dao.IDoctorDAO;
import dao.IMedicalRecordDAO;
import exception.NotFoundException;
import exception.ValidationException;
import model.Client;
import model.Doctor;
import model.MedicalRecord;

import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Lớp điều khiển trung tâm của Module Quản lý Hồ sơ Bệnh án.
 * Cài đặt đầy đủ Hợp đồng giao diện (Design by Contract - Bảng 3.13, Chương 10):
 * Tiền điều kiện, Hậu điều kiện, Bất biến OCL và Xử lý ngoại lệ.
 */
public class MedicalRecordController implements IMedicalRecordController {
    private final IMedicalRecordDAO recordDAO;
    private final IClientDAO clientDAO;
    private final IDoctorDAO doctorDAO;

    public MedicalRecordController(IMedicalRecordDAO recordDAO, IClientDAO clientDAO, IDoctorDAO doctorDAO) {
        this.recordDAO = recordDAO;
        this.clientDAO = clientDAO;
        this.doctorDAO = doctorDAO;
    }

    @Override
    public Doctor authenticateDoctor(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new ValidationException("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu");
        }
        try {
            return doctorDAO.authenticate(username.trim(), password);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xác thực tài khoản bác sĩ: " + e.getMessage(), e);
        }
    }

    @Override
    public List<MedicalRecord> getRecentRecords(int limit) {
        try {
            return recordDAO.findRecentRecords(limit);
        } catch (SQLException e) {
            throw new RuntimeException("Không thể tải danh sách hồ sơ gần đây: " + e.getMessage(), e);
        }
    }

    @Override
    public Date validateSearchParams(String dateText) {
        if (dateText == null || dateText.trim().isEmpty()) {
            return null;
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setLenient(false);
        try {
            return sdf.parse(dateText.trim());
        } catch (ParseException e) {
            throw new IllegalArgumentException("Ngày tìm kiếm không hợp lệ");
        }
    }

    @Override
    public List<MedicalRecord> searchRecord(String keyword, Integer clientID, Integer doctorID, Date checkUpDate) {
        try {
            return recordDAO.findRecords(keyword, clientID, doctorID, checkUpDate);
        } catch (SQLException e) {
            throw new RuntimeException("Tìm kiếm hồ sơ thất bại, vui lòng thử lại", e);
        }
    }

    @Override
    public MedicalRecord getRecordDetail(int recordID, Doctor currentDoctor) {
        if (!checkDoctorPermission(currentDoctor)) {
            throw new SecurityException("Bạn không có quyền xem hồ sơ này");
        }
        if (recordID <= 0) {
            throw new NotFoundException("Hồ sơ bệnh án không tồn tại");
        }
        try {
            MedicalRecord detail = recordDAO.getDetail(recordID);
            if (detail == null) {
                throw new NotFoundException("Hồ sơ bệnh án không tồn tại");
            }
            return detail;
        } catch (SQLException e) {
            throw new RuntimeException("Không thể tải chi tiết hồ sơ bệnh án: " + e.getMessage(), e);
        }
    }

    @Override
    public Client loadClientInfo(int clientID) {
        if (clientID <= 0) {
            return null;
        }
        try {
            return clientDAO.getClientById(clientID);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi kiểm tra thông tin bệnh nhân: " + e.getMessage(), e);
        }
    }

    @Override
    public Doctor loadDoctorInfo(int doctorID) {
        if (doctorID <= 0) {
            return null;
        }
        try {
            return doctorDAO.getDoctorById(doctorID);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi kiểm tra thông tin bác sĩ: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Client> getAllClients() {
        try {
            return clientDAO.findAllClients();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tải danh sách bệnh nhân: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Doctor> getAllDoctors() {
        try {
            return doctorDAO.findAllDoctors();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tải danh sách bác sĩ: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean createMedicalRecord(MedicalRecord record, Doctor currentDoctor) {
        if (!checkDoctorPermission(currentDoctor)) {
            throw new SecurityException("Bạn không có quyền tạo hồ sơ bệnh án");
        }
        if (record == null) {
            throw new ValidationException("Dữ liệu không hợp lệ, vui lòng kiểm tra lại!");
        }
        if (record.getDoctorID() <= 0) {
            record.setDoctorID(currentDoctor.getID());
        }
        Client client = loadClientInfo(record.getClientID());
        if (client == null) {
            throw new ValidationException("Bệnh nhân không tồn tại");
        }
        Doctor doctor = loadDoctorInfo(record.getDoctorID());
        if (doctor == null) {
            throw new ValidationException("Bác sĩ phụ trách không tồn tại");
        }
        record.setStatus(MedicalRecord.STATUS_ACTIVE);
        record.setCheckUpDate(new Date());

        if (!validateRecordData(record)) {
            throw new ValidationException("Dữ liệu không hợp lệ, vui lòng kiểm tra lại!");
        }
        try {
            return recordDAO.save(record);
        } catch (SQLException e) {
            throw new RuntimeException("Tạo hồ sơ bệnh án thất bại", e);
        }
    }

    @Override
    public boolean updateMedicalRecord(int recordID, MedicalRecord updatedData, Doctor currentDoctor) {
        if (!checkDoctorPermission(currentDoctor)) {
            throw new SecurityException("Bạn không có quyền cập nhật hồ sơ này");
        }
        MedicalRecord existing = getRecordDetail(recordID, currentDoctor);
        if (!MedicalRecord.STATUS_ACTIVE.equals(existing.getStatus())) {
            throw new ValidationException("Hồ sơ không còn ở trạng thái hiệu lực để cập nhật");
        }
        if (updatedData == null) {
            throw new ValidationException("Thông tin cập nhật không hợp lệ");
        }
        updatedData.setClientID(existing.getClientID());
        updatedData.setDoctorID(existing.getDoctorID());
        updatedData.setStatus(existing.getStatus());

        if (!validateRecordData(updatedData)) {
            throw new ValidationException("Thông tin cập nhật không hợp lệ");
        }
        existing.updateAttributes(updatedData);
        try {
            return recordDAO.update(existing);
        } catch (SQLException e) {
            throw new RuntimeException("Cập nhật hồ sơ thất bại", e);
        }
    }

    @Override
    public boolean deleteMedicalRecord(int recordID, Doctor currentDoctor) {
        if (!checkDoctorPermission(currentDoctor)) {
            throw new SecurityException("Không có quyền thực hiện thao tác xóa");
        }
        MedicalRecord existing = getRecordDetail(recordID, currentDoctor);
        if (!MedicalRecord.STATUS_ACTIVE.equals(existing.getStatus())) {
            throw new SecurityException("Không có quyền thực hiện thao tác xóa");
        }
        existing.setStatus(MedicalRecord.STATUS_INACTIVE);
        try {
            return recordDAO.updateStatusInDB(recordID, MedicalRecord.STATUS_INACTIVE);
        } catch (SQLException e) {
            throw new RuntimeException("Xóa hồ sơ bệnh án thất bại", e);
        }
    }

    @Override
    public boolean validateRecordData(MedicalRecord record) {
        return record != null && record.checkInvariants();
    }

    @Override
    public boolean checkDoctorPermission(Doctor currentDoctor) {
        return currentDoctor != null
                && currentDoctor.getID() > 0
                && "DOCTOR".equalsIgnoreCase(currentDoctor.getRole());
    }
}
