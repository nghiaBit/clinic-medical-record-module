package dao;

import model.Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp truy cập dữ liệu cho thực thể Client (bảng tblClient dùng chung toàn hệ thống).
 */
public class ClientDAO extends DAO implements IClientDAO {

    public ClientDAO() throws SQLException {
        super();
    }

    @Override
    public Client getClientById(int clientID) throws SQLException {
        String sql = "SELECT ID, fullName, dob, gender, phone, address, CIN FROM tblClient WHERE ID = ?";
        Connection connection = getConnection();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, clientID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapClient(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Client> findAllClients() throws SQLException {
        String sql = "SELECT ID, fullName, dob, gender, phone, address, CIN FROM tblClient ORDER BY ID ASC";
        List<Client> list = new ArrayList<>();
        Connection connection = getConnection();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapClient(rs));
            }
        }
        return list;
    }

    private Client mapClient(ResultSet rs) throws SQLException {
        return new Client(
                rs.getInt("ID"),
                rs.getString("fullName"),
                rs.getDate("dob"),
                rs.getString("gender"),
                rs.getString("phone"),
                rs.getString("address"),
                rs.getString("CIN")
        );
    }
}
