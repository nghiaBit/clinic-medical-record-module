package dao;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Lớp cơ sở DAO cung cấp kết nối JDBC dùng chung cho MedicalRecordDAO, ClientDAO và DoctorDAO.
 * Tham chiếu Chương 9 (Mục 9.5 - Data Access Object) và Hình 3.18.
 */
public abstract class DAO {
    protected Connection con;

    public DAO() throws SQLException {
        this.con = DatabaseConnection.getInstance().getConnection();
    }

    public Connection getConnection() throws SQLException {
        if (this.con == null || this.con.isClosed()) {
            this.con = DatabaseConnection.getInstance().getConnection();
        }
        return this.con;
    }
}
