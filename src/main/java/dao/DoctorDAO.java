package dao;

import model.Doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp truy cập dữ liệu cho thực thể Doctor kế thừa User (JOIN bảng Doctor và tblUser).
 */
public class DoctorDAO extends DAO implements IDoctorDAO {

    public DoctorDAO() throws SQLException {
        super();
    }

    @Override
    public Doctor getDoctorById(int doctorID) throws SQLException {
        String sql =
                "SELECT u.ID, u.username, u.password, u.fullName, u.dob, u.phone, u.email, " +
                "       u.role, u.tblClinicID, d.specialty " +
                "FROM Doctor d " +
                "INNER JOIN tblUser u ON d.tblUserID = u.ID " +
                "WHERE d.tblUserID = ?";
        Connection connection = getConnection();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, doctorID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapDoctor(rs);
                }
            }
        }
        return null;
    }

    @Override
    public Doctor authenticate(String username, String password) throws SQLException {
        String sql =
                "SELECT u.ID, u.username, u.password, u.fullName, u.dob, u.phone, u.email, " +
                "       u.role, u.tblClinicID, d.specialty " +
                "FROM Doctor d " +
                "INNER JOIN tblUser u ON d.tblUserID = u.ID " +
                "WHERE u.username = ? AND u.password = ? AND u.role = 'DOCTOR'";
        Connection connection = getConnection();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapDoctor(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Doctor> findAllDoctors() throws SQLException {
        String sql =
                "SELECT u.ID, u.username, u.password, u.fullName, u.dob, u.phone, u.email, " +
                "       u.role, u.tblClinicID, d.specialty " +
                "FROM Doctor d " +
                "INNER JOIN tblUser u ON d.tblUserID = u.ID " +
                "ORDER BY u.ID ASC";
        List<Doctor> list = new ArrayList<>();
        Connection connection = getConnection();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapDoctor(rs));
            }
        }
        return list;
    }

    private Doctor mapDoctor(ResultSet rs) throws SQLException {
        return new Doctor(
                rs.getInt("ID"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("fullName"),
                rs.getDate("dob"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getString("role"),
                rs.getInt("tblClinicID"),
                rs.getString("specialty")
        );
    }
}
