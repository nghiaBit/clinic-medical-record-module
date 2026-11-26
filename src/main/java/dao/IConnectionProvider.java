package dao;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Giao diện cung cấp kết nối JDBC theo Biểu đồ thành phần (Hình 3.15).
 */
public interface IConnectionProvider {
    Connection getConnection() throws SQLException;
}
