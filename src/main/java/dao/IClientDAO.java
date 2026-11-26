package dao;

import model.Client;

import java.sql.SQLException;
import java.util.List;

/**
 * Giao diện truy cập dữ liệu khách hàng/bệnh nhân theo Biểu đồ thành phần (Hình 3.15).
 */
public interface IClientDAO {
    Client getClientById(int clientID) throws SQLException;

    List<Client> findAllClients() throws SQLException;
}
