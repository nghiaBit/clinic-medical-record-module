package dao;

import model.Client;
import model.Doctor;
import model.MedicalRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Lớp truy cập dữ liệu cho thực thể MedicalRecord.
 * Áp dụng PreparedStatement chống SQL Injection và giao dịch nguyên tử (COMMIT/ROLLBACK)
 * tuân thủ Chương 6 (Mục 6.5, 6.6.1), Chương 8 (Mục 8.7) và Chương 9 (Mục 9.5).
 */
public class MedicalRecordDAO extends DAO implements IMedicalRecordDAO {

    public MedicalRecordDAO() throws SQLException {
        super();
    }

    @Override
    public List<MedicalRecord> findRecords(String keyword, Integer clientID, Integer doctorID, Date checkUpDate)
            throws SQLException {
        String sql =
                "SELECT mr.ID AS recordID, mr.checkUpDate, mr.symptoms, mr.diagnosis, " +
                "       mr.prescription, mr.conclusion, mr.note, mr.status, " +
                "       mr.tblClientID AS clientID, c.fullName AS clientName, c.CIN AS clientCIN, " +
                "       mr.doctorID, u.fullName AS doctorName, d.specialty AS doctorSpecialty " +
                "FROM tblMedicalRecord mr " +
                "INNER JOIN tblClient c ON mr.tblClientID = c.ID " +
                "INNER JOIN Doctor d ON mr.doctorID = d.tblUserID " +
                "INNER JOIN tblUser u ON d.tblUserID = u.ID " +
                "WHERE mr.status = 'Active' " +
                "  AND (? IS NULL OR ? = '' " +
                "       OR c.fullName LIKE CONCAT('%', ?, '%') " +
                "       OR mr.symptoms LIKE CONCAT('%', ?, '%') " +
                "       OR mr.diagnosis LIKE CONCAT('%', ?, '%')) " +
                "  AND (? IS NULL OR mr.tblClientID = ?) " +
                "  AND (? IS NULL OR mr.doctorID = ?) " +
                "  AND (? IS NULL OR DATE(mr.checkUpDate) = ?) " +
                "ORDER BY mr.checkUpDate DESC";

        List<MedicalRecord> results = new ArrayList<>();
        String cleanKeyword = (keyword == null) ? "" : keyword.trim();
        Connection connection = getConnection();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cleanKeyword);
            ps.setString(2, cleanKeyword);
            ps.setString(3, cleanKeyword);
            ps.setString(4, cleanKeyword);
            ps.setString(5, cleanKeyword);

            if (clientID == null) {
                ps.setNull(6, Types.INTEGER);
                ps.setNull(7, Types.INTEGER);
            } else {
                ps.setInt(6, clientID);
                ps.setInt(7, clientID);
            }

            if (doctorID == null) {
                ps.setNull(8, Types.INTEGER);
                ps.setNull(9, Types.INTEGER);
            } else {
                ps.setInt(8, doctorID);
                ps.setInt(9, doctorID);
            }

            if (checkUpDate == null) {
                ps.setNull(10, Types.DATE);
                ps.setNull(11, Types.DATE);
            } else {
                java.sql.Date sqlDate = new java.sql.Date(checkUpDate.getTime());
                ps.setDate(10, sqlDate);
                ps.setDate(11, sqlDate);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapSummaryRow(rs));
                }
            }
        }
        return results;
    }

    @Override
    public List<MedicalRecord> findRecentRecords(int limit) throws SQLException {
        String sql =
                "SELECT mr.ID AS recordID, mr.checkUpDate, mr.symptoms, mr.diagnosis, " +
                "       mr.prescription, mr.conclusion, mr.note, mr.status, " +
                "       mr.tblClientID AS clientID, c.fullName AS clientName, c.CIN AS clientCIN, " +
                "       mr.doctorID, u.fullName AS doctorName, d.specialty AS doctorSpecialty " +
                "FROM tblMedicalRecord mr " +
                "INNER JOIN tblClient c ON mr.tblClientID = c.ID " +
                "INNER JOIN Doctor d ON mr.doctorID = d.tblUserID " +
                "INNER JOIN tblUser u ON d.tblUserID = u.ID " +
                "WHERE mr.status <> 'Inactive' " +
                "ORDER BY mr.checkUpDate DESC " +
                "LIMIT ?";

        List<MedicalRecord> results = new ArrayList<>();
        Connection connection = getConnection();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, limit));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapSummaryRow(rs));
                }
            }
        }
        return results;
    }

    @Override
    public MedicalRecord getDetail(int recordID) throws SQLException {
        String sql =
                "SELECT mr.ID AS recordID, mr.checkUpDate, mr.symptoms, mr.diagnosis, " +
                "       mr.prescription, mr.conclusion, mr.note, mr.status, " +
                "       c.ID AS clientID, c.fullName AS clientName, c.dob AS clientDob, " +
                "       c.gender AS clientGender, c.phone AS clientPhone, " +
                "       c.address AS clientAddress, c.CIN AS clientCIN, " +
                "       d.tblUserID AS doctorID, u.fullName AS doctorName, " +
                "       u.phone AS doctorPhone, u.email AS doctorEmail, d.specialty AS doctorSpecialty " +
                "FROM tblMedicalRecord mr " +
                "INNER JOIN tblClient c ON mr.tblClientID = c.ID " +
                "INNER JOIN Doctor d ON mr.doctorID = d.tblUserID " +
                "INNER JOIN tblUser u ON d.tblUserID = u.ID " +
                "WHERE mr.ID = ?";

        Connection connection = getConnection();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, recordID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    MedicalRecord record = new MedicalRecord();
                    record.setID(rs.getInt("recordID"));
                    record.setCheckUpDate(rs.getTimestamp("checkUpDate"));
                    record.setSymptoms(rs.getString("symptoms"));
                    record.setDiagnosis(rs.getString("diagnosis"));
                    record.setPrescription(rs.getString("prescription"));
                    record.setConclusion(rs.getString("conclusion"));
                    record.setNote(rs.getString("note"));
                    record.setStatus(rs.getString("status"));

                    Client client = new Client();
                    client.setID(rs.getInt("clientID"));
                    client.setFullName(rs.getString("clientName"));
                    client.setDob(rs.getDate("clientDob"));
                    client.setGender(rs.getString("clientGender"));
                    client.setPhone(rs.getString("clientPhone"));
                    client.setAddress(rs.getString("clientAddress"));
                    client.setCIN(rs.getString("clientCIN"));
                    record.setClientID(client.getID());
                    record.setClient(client);

                    Doctor doctor = new Doctor();
                    doctor.setID(rs.getInt("doctorID"));
                    doctor.setFullName(rs.getString("doctorName"));
                    doctor.setPhone(rs.getString("doctorPhone"));
                    doctor.setEmail(rs.getString("doctorEmail"));
                    doctor.setSpecialty(rs.getString("doctorSpecialty"));
                    doctor.setRole("DOCTOR");
                    record.setDoctorID(doctor.getID());
                    record.setDoctor(doctor);

                    return record;
                }
            }
        }
        return null;
    }

    @Override
    public boolean save(MedicalRecord record) throws SQLException {
        String sql =
                "INSERT INTO tblMedicalRecord " +
                "    (tblClientID, doctorID, checkUpDate, symptoms, diagnosis, prescription, conclusion, note, status) " +
                "VALUES (?, ?, NOW(), ?, ?, ?, ?, ?, 'Active')";

        Connection connection = getConnection();
        boolean previousAutoCommit = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, record.getClientID());
                ps.setInt(2, record.getDoctorID());
                ps.setString(3, record.getSymptoms());
                ps.setString(4, record.getDiagnosis());
                ps.setString(5, record.getPrescription());
                ps.setString(6, record.getConclusion());
                ps.setString(7, record.getNote());

                int affected = ps.executeUpdate();
                if (affected == 1) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            record.setID(keys.getInt(1));
                        }
                    }
                    record.setStatus(MedicalRecord.STATUS_ACTIVE);
                    connection.commit();
                    return true;
                }
                connection.rollback();
                return false;
            }
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        } finally {
            connection.setAutoCommit(previousAutoCommit);
        }
    }

    @Override
    public boolean update(MedicalRecord record) throws SQLException {
        String sql =
                "UPDATE tblMedicalRecord " +
                "SET symptoms = ?, diagnosis = ?, prescription = ?, conclusion = ?, note = ? " +
                "WHERE ID = ? AND status = 'Active'";

        Connection connection = getConnection();
        boolean previousAutoCommit = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, record.getSymptoms());
                ps.setString(2, record.getDiagnosis());
                ps.setString(3, record.getPrescription());
                ps.setString(4, record.getConclusion());
                ps.setString(5, record.getNote());
                ps.setInt(6, record.getID());

                int affected = ps.executeUpdate();
                if (affected == 1) {
                    connection.commit();
                    return true;
                }
                connection.rollback();
                return false;
            }
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        } finally {
            connection.setAutoCommit(previousAutoCommit);
        }
    }

    @Override
    public boolean updateStatusInDB(int recordID, String status) throws SQLException {
        String sql =
                "UPDATE tblMedicalRecord " +
                "SET status = ? " +
                "WHERE ID = ? AND status = 'Active'";

        Connection connection = getConnection();
        boolean previousAutoCommit = connection.getAutoCommit();
        try {
            connection.setAutoCommit(false);
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, status);
                ps.setInt(2, recordID);

                int affected = ps.executeUpdate();
                if (affected == 1) {
                    connection.commit();
                    return true;
                }
                connection.rollback();
                return false;
            }
        } catch (SQLException ex) {
            connection.rollback();
            throw ex;
        } finally {
            connection.setAutoCommit(previousAutoCommit);
        }
    }

    private MedicalRecord mapSummaryRow(ResultSet rs) throws SQLException {
        MedicalRecord record = new MedicalRecord();
        record.setID(rs.getInt("recordID"));
        record.setCheckUpDate(rs.getTimestamp("checkUpDate"));
        record.setSymptoms(rs.getString("symptoms"));
        record.setDiagnosis(rs.getString("diagnosis"));
        record.setPrescription(rs.getString("prescription"));
        record.setConclusion(rs.getString("conclusion"));
        record.setNote(rs.getString("note"));
        record.setStatus(rs.getString("status"));

        Client client = new Client();
        client.setID(rs.getInt("clientID"));
        client.setFullName(rs.getString("clientName"));
        client.setCIN(rs.getString("clientCIN"));
        record.setClientID(client.getID());
        record.setClient(client);

        Doctor doctor = new Doctor();
        doctor.setID(rs.getInt("doctorID"));
        doctor.setFullName(rs.getString("doctorName"));
        doctor.setSpecialty(rs.getString("doctorSpecialty"));
        record.setDoctorID(doctor.getID());
        record.setDoctor(doctor);

        return record;
    }
}
