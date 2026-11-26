package dao;

import model.Doctor;

import java.sql.SQLException;
import java.util.List;

/**
 * Giao diện truy cập dữ liệu bác sĩ theo Biểu đồ thành phần (Hình 3.15).
 */
public interface IDoctorDAO {
    Doctor getDoctorById(int doctorID) throws SQLException;

    Doctor authenticate(String username, String password) throws SQLException;

    List<Doctor> findAllDoctors() throws SQLException;
}
