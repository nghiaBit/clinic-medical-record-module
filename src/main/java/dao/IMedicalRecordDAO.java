package dao;

import model.MedicalRecord;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * Giao diện truy cập dữ liệu hồ sơ bệnh án theo Biểu đồ thành phần (Hình 3.15).
 */
public interface IMedicalRecordDAO {
    List<MedicalRecord> findRecords(String keyword, Integer clientID, Integer doctorID, Date checkUpDate) throws SQLException;

    List<MedicalRecord> findRecentRecords(int limit) throws SQLException;

    MedicalRecord getDetail(int recordID) throws SQLException;

    boolean save(MedicalRecord record) throws SQLException;

    boolean update(MedicalRecord record) throws SQLException;

    boolean updateStatusInDB(int recordID, String status) throws SQLException;
}
