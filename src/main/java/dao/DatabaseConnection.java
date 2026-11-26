package dao;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Mẫu thiết kế Singleton quản lý kết nối JDBC tới CSDL MySQL quanly_phongkham.
 * Tham chiếu Chương 9 (Mục 9.4.1 - Singleton) và Biểu đồ lớp thiết kế (Hình 3.18).
 */
public class DatabaseConnection implements IConnectionProvider {
    private static volatile DatabaseConnection instance;

    private String url;
    private String user;
    private String password;
    private String mode;
    private int serverPort;
    private Connection con;

    private DatabaseConnection() {
        loadConfiguration();
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Không tìm thấy MySQL JDBC Driver trong classpath: " + e.getMessage());
        }
    }

    private void loadConfiguration() {
        Properties props = new Properties();
        try (InputStream is = new FileInputStream("config/db.properties")) {
            props.load(is);
        } catch (IOException ignored) {
            // Dùng giá trị mặc định nếu không tìm thấy tệp cấu hình ngoài
        }
        this.mode = props.getProperty("db.mode", "auto").trim();
        this.url = props.getProperty(
                "db.url",
                "jdbc:mysql://localhost:3306/quanly_phongkham?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh&allowPublicKeyRetrieval=true&useSSL=false"
        ).trim();
        this.user = props.getProperty("db.user", "root").trim();
        this.password = props.getProperty("db.password", "");
        this.serverPort = Integer.parseInt(props.getProperty("server.port", "8080").trim());
    }

    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    @Override
    public synchronized Connection getConnection() throws SQLException {
        if (this.con == null || this.con.isClosed()) {
            DriverManager.setLoginTimeout(3);
            this.con = DriverManager.getConnection(this.url, this.user, this.password);
        }
        return this.con;
    }

    public boolean isMySqlAvailable() {
        try {
            Connection testCon = getConnection();
            return testCon != null && !testCon.isClosed() && testCon.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    public String getMode() {
        return mode;
    }

    public int getServerPort() {
        return serverPort;
    }
}
