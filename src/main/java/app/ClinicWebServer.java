package app;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import controller.IMedicalRecordController;
import controller.MedicalRecordController;
import dao.ClientDAO;
import dao.DatabaseConnection;
import dao.DoctorDAO;
import dao.IClientDAO;
import dao.IDoctorDAO;
import dao.IMedicalRecordDAO;
import dao.MedicalRecordDAO;
import dao.demo.DemoClinicDataStore;
import exception.NotFoundException;
import exception.ValidationException;
import model.Client;
import model.Doctor;
import model.MedicalRecord;
import view.CreateMedicalRecordView;
import view.DoctorLoginView;
import view.MedicalRecordDetailView;
import view.MedicalRecordHomeView;
import view.SearchMedicalRecordView;
import view.UpdateMedicalRecordView;
import view.ViewTemplate;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

/**
 * Điểm khởi chạy tầng Web Application Container cho Module Quản lý Hồ sơ Bệnh án.
 * Tương ứng kiến trúc Web 3 tầng trong Biểu đồ triển khai (Hình 3.16):
 *   WebBrowser (ClientWorkstation) <-> ClinicWebServer (WebApplicationContainer) <-> MySQL (quanly_phongkham)
 */
public class ClinicWebServer {
    private static final String SESSION_COOKIE = "CLINIC_SESSION";

    private final IMedicalRecordController controller;
    private final String storageModeLabel;
    private final Map<String, Doctor> sessions = new ConcurrentHashMap<>();

    private final DoctorLoginView loginView = new DoctorLoginView();
    private final MedicalRecordHomeView homeView = new MedicalRecordHomeView();
    private final SearchMedicalRecordView searchView = new SearchMedicalRecordView();
    private final MedicalRecordDetailView detailView = new MedicalRecordDetailView();
    private final CreateMedicalRecordView createView = new CreateMedicalRecordView();
    private final UpdateMedicalRecordView updateView = new UpdateMedicalRecordView();

    public ClinicWebServer(IMedicalRecordController controller, String storageModeLabel) {
        this.controller = controller;
        this.storageModeLabel = storageModeLabel;
    }

    public static void main(String[] args) throws Exception {
        DatabaseConnection db = DatabaseConnection.getInstance();
        int port = db.getServerPort();

        IMedicalRecordDAO recordDAO;
        IClientDAO clientDAO;
        IDoctorDAO doctorDAO;
        String modeLabel;

        boolean useMySql = "mysql".equalsIgnoreCase(db.getMode()) || db.isMySqlAvailable();
        if (useMySql) {
            try {
                recordDAO = new MedicalRecordDAO();
                clientDAO = new ClientDAO();
                doctorDAO = new DoctorDAO();
                modeLabel = "MySQL JDBC";
                System.out.println("[OK] Đã kết nối CSDL MySQL quanly_phongkham qua Singleton DatabaseConnection.");
            } catch (SQLException ex) {
                if ("mysql".equalsIgnoreCase(db.getMode())) {
                    System.err.println("[LỖI] Không thể kết nối MySQL ở chế độ db.mode=mysql: " + ex.getMessage());
                    throw ex;
                }
                DemoClinicDataStore demoStore = new DemoClinicDataStore();
                recordDAO = demoStore;
                clientDAO = demoStore;
                doctorDAO = demoStore;
                modeLabel = "Chế độ Demo";
                System.out.println("[THÔNG BÁO] MySQL chưa chạy hoặc chưa nạp schema -> Tự động chuyển sang Chế độ Demo.");
            }
        } else {
            DemoClinicDataStore demoStore = new DemoClinicDataStore();
            recordDAO = demoStore;
            clientDAO = demoStore;
            doctorDAO = demoStore;
            modeLabel = "Chế độ Demo";
            System.out.println("[THÔNG BÁO] Dịch vụ MySQL đang tắt -> Hệ thống tự động khởi chạy ở Chế độ Demo.");
            System.out.println("            Để dùng MySQL thật: bật MySQL97, chạy database/quanly_phongkham.sql và cập nhật config/db.properties.");
        }

        IMedicalRecordController controller = new MedicalRecordController(recordDAO, clientDAO, doctorDAO);
        ClinicWebServer app = new ClinicWebServer(controller, modeLabel);
        app.start(port);
    }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/login", this::handleLogin);
        server.createContext("/logout", this::handleLogout);
        server.createContext("/records/search", this::handleSearch);
        server.createContext("/records/detail", this::handleDetail);
        server.createContext("/records/create", this::handleCreate);
        server.createContext("/records/update", this::handleUpdate);
        server.createContext("/records/delete", this::handleDelete);
        server.createContext("/api/clients", this::handleApiClient);
        server.createContext("/api/doctors", this::handleApiDoctor);
        server.createContext("/", this::handleHome);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();

        System.out.println("==========================================================================");
        System.out.println("  HỆ THỐNG QUẢN LÝ PHÒNG KHÁM — MODULE QUẢN LÝ HỒ SƠ BỆNH ÁN");
        System.out.println("  Địa chỉ truy cập: http://localhost:" + port);
        System.out.println("  Nguồn dữ liệu   : " + storageModeLabel);
        System.out.println("  Tài khoản mẫu   : bs.tuan / 123456 | bs.huong / 123456 | bs.hung / 123456");
        System.out.println("==========================================================================");
    }

    private void handleLogin(HttpExchange ex) throws IOException {
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            String html = loginView.render(null, "");
            sendHtml(ex, 200, html);
            return;
        }
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = parseFormBody(ex);
            String username = form.getOrDefault("username", "");
            String password = form.getOrDefault("password", "");
            try {
                Doctor doctor = controller.authenticateDoctor(username, password);
                if (doctor == null) {
                    String html = loginView.render("Sai tên đăng nhập hoặc mật khẩu bác sĩ", username);
                    sendHtml(ex, 401, html);
                    return;
                }
                String token = UUID.randomUUID().toString();
                sessions.put(token, doctor);
                ex.getResponseHeaders().add("Set-Cookie", SESSION_COOKIE + "=" + token + "; Path=/; HttpOnly");
                redirect(ex, "/");
            } catch (ValidationException ve) {
                String html = loginView.render(ve.getMessage(), username);
                sendHtml(ex, 400, html);
            }
            return;
        }
        redirect(ex, "/login");
    }

    private void handleLogout(HttpExchange ex) throws IOException {
        String token = extractCookie(ex, SESSION_COOKIE);
        if (token != null) {
            sessions.remove(token);
        }
        ex.getResponseHeaders().add("Set-Cookie", SESSION_COOKIE + "=; Path=/; Max-Age=0; HttpOnly");
        redirect(ex, "/login");
    }

    private void handleHome(HttpExchange ex) throws IOException {
        if (!"/".equals(ex.getRequestURI().getPath())) {
            redirect(ex, "/");
            return;
        }
        Doctor doctor = requireLogin(ex);
        if (doctor == null) {
            return;
        }
        Map<String, String> query = parseQuery(ex.getRequestURI().getRawQuery());
        String flash = query.get("msg");
        List<MedicalRecord> recent = controller.getRecentRecords(10);
        String html = homeView.render(doctor, recent, flash);
        sendHtml(ex, 200, html);
    }

    private void handleSearch(HttpExchange ex) throws IOException {
        Doctor doctor = requireLogin(ex);
        if (doctor == null) {
            return;
        }
        Map<String, String> query = parseQuery(ex.getRequestURI().getRawQuery());
        String keyword = query.getOrDefault("keyword", "");
        String clientIdStr = query.getOrDefault("clientID", "");
        String doctorIdStr = query.getOrDefault("doctorID", "");
        String dateCreated = query.getOrDefault("dateCreated", "");
        String flash = query.get("msg");
        boolean searched = "1".equals(query.get("searched"));

        String error = null;
        List<MedicalRecord> records = List.of();
        try {
            Integer clientID = parseOptionalPositiveInt(clientIdStr, "Mã bệnh nhân không hợp lệ");
            Integer doctorID = parseOptionalPositiveInt(doctorIdStr, "Mã bác sĩ không hợp lệ");
            Date filterDate = controller.validateSearchParams(dateCreated);
            records = controller.searchRecord(keyword, clientID, doctorID, filterDate);
        } catch (IllegalArgumentException iae) {
            error = iae.getMessage();
        } catch (RuntimeException re) {
            error = re.getMessage();
        }

        String html = searchView.displayRecords(
                doctor, records, keyword, clientIdStr, doctorIdStr, dateCreated,
                flash, error, searched);
        sendHtml(ex, 200, html);
    }

    private void handleDetail(HttpExchange ex) throws IOException {
        Doctor doctor = requireLogin(ex);
        if (doctor == null) {
            return;
        }
        Map<String, String> query = parseQuery(ex.getRequestURI().getRawQuery());
        int recordID = parseIntOrZero(query.get("id"));
        String flash = query.get("msg");
        String error = query.get("err");
        try {
            MedicalRecord detail = controller.getRecordDetail(recordID, doctor);
            String html = detailView.displayRecord(doctor, detail, flash, error);
            sendHtml(ex, 200, html);
        } catch (NotFoundException | SecurityException e) {
            redirect(ex, "/records/search?msg=" + encodeUrl(e.getMessage()));
        }
    }

    private void handleCreate(HttpExchange ex) throws IOException {
        Doctor doctor = requireLogin(ex);
        if (doctor == null) {
            return;
        }
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            String html = createView.render(
                    doctor, new MedicalRecord(), "", String.valueOf(doctor.getID()),
                    null, doctor, null);
            sendHtml(ex, 200, html);
            return;
        }
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = parseFormBody(ex);
            String clientIdStr = form.getOrDefault("clientID", "").trim();
            String doctorIdStr = form.getOrDefault("doctorID", String.valueOf(doctor.getID())).trim();

            MedicalRecord draft = new MedicalRecord();
            draft.setClientID(parseIntOrZero(clientIdStr));
            draft.setDoctorID(doctor.getID());
            draft.setSymptoms(form.getOrDefault("symptoms", "").trim());
            draft.setDiagnosis(form.getOrDefault("diagnosis", "").trim());
            draft.setPrescription(form.getOrDefault("prescription", "").trim());
            draft.setConclusion(form.getOrDefault("conclusion", "").trim());
            draft.setNote(form.getOrDefault("note", "").trim());

            Client matchedClient = draft.getClientID() > 0 ? controller.loadClientInfo(draft.getClientID()) : null;
            try {
                boolean saved = controller.createMedicalRecord(draft, doctor);
                if (saved) {
                    redirect(ex, "/records/detail?id=" + draft.getID() + "&msg=" + encodeUrl("Tạo hồ sơ bệnh án thành công"));
                    return;
                }
                String html = createView.render(
                        doctor, draft, clientIdStr, doctorIdStr, matchedClient, doctor,
                        "Tạo hồ sơ bệnh án thất bại");
                sendHtml(ex, 500, html);
            } catch (ValidationException | SecurityException e) {
                String html = createView.render(
                        doctor, draft, clientIdStr, doctorIdStr, matchedClient, doctor,
                        e.getMessage());
                sendHtml(ex, 400, html);
            }
            return;
        }
        redirect(ex, "/records/create");
    }

    private void handleUpdate(HttpExchange ex) throws IOException {
        Doctor doctor = requireLogin(ex);
        if (doctor == null) {
            return;
        }
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> query = parseQuery(ex.getRequestURI().getRawQuery());
            int recordID = parseIntOrZero(query.get("id"));
            try {
                MedicalRecord existing = controller.getRecordDetail(recordID, doctor);
                if (!MedicalRecord.STATUS_ACTIVE.equalsIgnoreCase(existing.getStatus())) {
                    redirect(ex, "/records/detail?id=" + recordID + "&err=" + encodeUrl("Hồ sơ không còn ở trạng thái hiệu lực để cập nhật"));
                    return;
                }
                String html = updateView.populateForm(doctor, existing, null);
                sendHtml(ex, 200, html);
            } catch (NotFoundException | SecurityException e) {
                redirect(ex, "/records/search?msg=" + encodeUrl(e.getMessage()));
            }
            return;
        }
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = parseFormBody(ex);
            int recordID = parseIntOrZero(form.get("recordID"));
            MedicalRecord existing;
            try {
                existing = controller.getRecordDetail(recordID, doctor);
            } catch (NotFoundException | SecurityException e) {
                redirect(ex, "/records/search?msg=" + encodeUrl(e.getMessage()));
                return;
            }

            MedicalRecord updated = new MedicalRecord();
            updated.setSymptoms(form.getOrDefault("symptoms", "").trim());
            updated.setDiagnosis(form.getOrDefault("diagnosis", "").trim());
            updated.setPrescription(form.getOrDefault("prescription", "").trim());
            updated.setConclusion(form.getOrDefault("conclusion", "").trim());
            updated.setNote(form.getOrDefault("note", "").trim());

            try {
                boolean ok = controller.updateMedicalRecord(recordID, updated, doctor);
                if (ok) {
                    redirect(ex, "/records/detail?id=" + recordID + "&msg=" + encodeUrl("Cập nhật bệnh án thành công"));
                    return;
                }
                existing.updateAttributes(updated);
                String html = updateView.populateForm(doctor, existing, "Cập nhật hồ sơ thất bại");
                sendHtml(ex, 500, html);
            } catch (ValidationException | SecurityException e) {
                existing.updateAttributes(updated);
                String html = updateView.populateForm(doctor, existing, e.getMessage());
                sendHtml(ex, 400, html);
            }
            return;
        }
        redirect(ex, "/records/search");
    }

    private void handleDelete(HttpExchange ex) throws IOException {
        Doctor doctor = requireLogin(ex);
        if (doctor == null) {
            return;
        }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            redirect(ex, "/records/search");
            return;
        }
        Map<String, String> form = parseFormBody(ex);
        int recordID = parseIntOrZero(form.get("recordID"));
        try {
            boolean deleted = controller.deleteMedicalRecord(recordID, doctor);
            if (deleted) {
                redirect(ex, "/records/search?msg=" + encodeUrl("Xóa hồ sơ bệnh án thành công"));
            } else {
                redirect(ex, "/records/detail?id=" + recordID + "&err=" + encodeUrl("Xóa hồ sơ bệnh án thất bại"));
            }
        } catch (SecurityException | NotFoundException e) {
            redirect(ex, "/records/detail?id=" + recordID + "&err=" + encodeUrl(e.getMessage()));
        }
    }

    private void handleApiClient(HttpExchange ex) throws IOException {
        Doctor doctor = getAuthenticatedDoctor(ex);
        if (doctor == null) {
            sendJson(ex, 401, "{\"found\":false,\"message\":\"Unauthorized\"}");
            return;
        }
        Map<String, String> query = parseQuery(ex.getRequestURI().getRawQuery());
        int id = parseIntOrZero(query.get("id"));
        Client client = controller.loadClientInfo(id);
        if (client == null) {
            sendJson(ex, 200, "{\"found\":false}");
            return;
        }
        String json = "{"
                + "\"found\":true,"
                + "\"id\":" + client.getID() + ","
                + "\"fullName\":\"" + escapeJson(client.getFullName()) + "\","
                + "\"dob\":\"" + escapeJson(ViewTemplate.formatDate(client.getDob())) + "\","
                + "\"gender\":\"" + escapeJson(client.getGender()) + "\","
                + "\"phone\":\"" + escapeJson(client.getPhone()) + "\","
                + "\"cin\":\"" + escapeJson(client.getCIN()) + "\""
                + "}";
        sendJson(ex, 200, json);
    }

    private void handleApiDoctor(HttpExchange ex) throws IOException {
        Doctor doctor = getAuthenticatedDoctor(ex);
        if (doctor == null) {
            sendJson(ex, 401, "{\"found\":false,\"message\":\"Unauthorized\"}");
            return;
        }
        Map<String, String> query = parseQuery(ex.getRequestURI().getRawQuery());
        int id = parseIntOrZero(query.get("id"));
        Doctor found = controller.loadDoctorInfo(id);
        if (found == null) {
            sendJson(ex, 200, "{\"found\":false}");
            return;
        }
        String json = "{"
                + "\"found\":true,"
                + "\"id\":" + found.getID() + ","
                + "\"fullName\":\"" + escapeJson(found.getFullName()) + "\","
                + "\"specialty\":\"" + escapeJson(found.getSpecialty()) + "\""
                + "}";
        sendJson(ex, 200, json);
    }

    private Doctor requireLogin(HttpExchange ex) throws IOException {
        Doctor doctor = getAuthenticatedDoctor(ex);
        if (doctor == null) {
            redirect(ex, "/login");
            return null;
        }
        return doctor;
    }

    private Doctor getAuthenticatedDoctor(HttpExchange ex) {
        String token = extractCookie(ex, SESSION_COOKIE);
        if (token == null) {
            return null;
        }
        return sessions.get(token);
    }

    private String extractCookie(HttpExchange ex, String name) {
        List<String> cookieHeaders = ex.getRequestHeaders().get("Cookie");
        if (cookieHeaders == null) {
            return null;
        }
        for (String header : cookieHeaders) {
            for (String part : header.split(";")) {
                String[] kv = part.trim().split("=", 2);
                if (kv.length == 2 && name.equals(kv[0].trim())) {
                    return kv[1].trim();
                }
            }
        }
        return null;
    }

    private Map<String, String> parseQuery(String raw) {
        Map<String, String> map = new HashMap<>();
        if (raw == null || raw.isEmpty()) {
            return map;
        }
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String val = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(key, val);
        }
        return map;
    }

    private Map<String, String> parseFormBody(HttpExchange ex) throws IOException {
        try (InputStream is = ex.getRequestBody()) {
            String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
            return parseQuery(body);
        }
    }

    private Integer parseOptionalPositiveInt(String text, String errorMsg) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        String digits = text.trim().replaceAll("^(?i)(BN|BS|MR)", "");
        try {
            int val = Integer.parseInt(digits);
            if (val <= 0) {
                throw new IllegalArgumentException(errorMsg);
            }
            return val;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMsg);
        }
    }

    private int parseIntOrZero(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        String digits = text.trim().replaceAll("^(?i)(BN|BS|MR)", "");
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String encodeUrl(String text) {
        return URLEncoder.encode(text, StandardCharsets.UTF_8);
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private void sendHtml(HttpExchange ex, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendJson(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void redirect(HttpExchange ex, String location) throws IOException {
        ex.getResponseHeaders().set("Location", location);
        ex.sendResponseHeaders(302, -1);
        ex.close();
    }
}
