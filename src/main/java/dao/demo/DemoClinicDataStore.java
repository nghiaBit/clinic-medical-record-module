package dao.demo;

import dao.IClientDAO;
import dao.IDoctorDAO;
import dao.IMedicalRecordDAO;
import model.Client;
import model.Doctor;
import model.MedicalRecord;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Kho dữ liệu bộ nhớ tạm cho chế độ chạy thử nhanh (khi dịch vụ MySQL chưa bật).
 * Sử dụng đúng dữ liệu mẫu và ngữ nghĩa truy vấn giống hệt database/quanly_phongkham.sql.
 */
public class DemoClinicDataStore implements IMedicalRecordDAO, IClientDAO, IDoctorDAO {
    private final Map<Integer, Doctor> doctors = new LinkedHashMap<>();
    private final Map<Integer, Client> clients = new LinkedHashMap<>();
    private final Map<Integer, MedicalRecord> records = new LinkedHashMap<>();
    private int nextRecordId = 7;

    public DemoClinicDataStore() {
        seedData();
    }

    private Date parseDate(String value) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(value);
        } catch (ParseException e) {
            return new Date();
        }
    }

    private Date parseDateTime(String value) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(value);
        } catch (ParseException e) {
            return new Date();
        }
    }

    private String formatDay(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd").format(date);
    }

    private void seedData() {
        doctors.put(1, new Doctor(1, "bs.tuan", "123456", "BS. Nguyễn Minh Tuấn",
                parseDate("1982-04-15"), "0912345678", "tuan.nm@clinic.vn", "DOCTOR", 1, "Nội tổng quát"));
        doctors.put(2, new Doctor(2, "bs.huong", "123456", "BS. Trần Thu Hương",
                parseDate("1986-09-22"), "0913456789", "huong.tt@clinic.vn", "DOCTOR", 1, "Tai Mũi Họng"));
        doctors.put(3, new Doctor(3, "bs.hung", "123456", "BS. Lê Quang Hùng",
                parseDate("1979-11-05"), "0914567890", "hung.lq@clinic.vn", "DOCTOR", 1, "Tim mạch"));

        clients.put(1, new Client(1, "Nguyễn Văn An", parseDate("1995-03-12"), "Nam",
                "0987111222", "120 Nguyễn Trãi, Thanh Xuân, Hà Nội", "001095012345"));
        clients.put(2, new Client(2, "Trần Thị Bích", parseDate("1989-07-24"), "Nữ",
                "0987222333", "45 Cầu Giấy, Cầu Giấy, Hà Nội", "001189023456"));
        clients.put(3, new Client(3, "Lê Hoàng Nam", parseDate("2001-11-08"), "Nam",
                "0987333444", "88 Trần Phú, Hà Đông, Hà Nội", "001201034567"));
        clients.put(4, new Client(4, "Phạm Mai Linh", parseDate("1992-05-19"), "Nữ",
                "0987444555", "15 Láng Hạ, Đống Đa, Hà Nội", "001192045678"));
        clients.put(5, new Client(5, "Đỗ Quốc Khánh", parseDate("1975-01-30"), "Nam",
                "0987555666", "210 Giải Phóng, Hai Bà Trưng, Hà Nội", "001075056789"));

        addSeedRecord(1, 1, 1, "2026-11-20 08:30:00",
                "Đau vùng thượng vị âm ỉ sau ăn, ợ chua, buồn nôn nhẹ về đêm",
                "Viêm loét dạ dày - tá tràng cấp mức độ nhẹ",
                "Omeprazole 20mg x 14 viên (sáng 1 viên trước ăn 30 phút); Phosphalugel x 20 gói (uống khi đau)",
                "Điều trị nội khoa ngoại trú 14 ngày, hạn chế đồ cay nóng và cà phê",
                "Hẹn tái khám sau 2 tuần để đánh giá đáp ứng thuốc",
                MedicalRecord.STATUS_ACTIVE);

        addSeedRecord(2, 2, 2, "2026-11-21 09:45:00",
                "Đau rát họng, ho khan kéo dài 4 ngày, sốt nhẹ 38 độ C, khàn tiếng",
                "Viêm họng cấp kèm viêm thanh quản nhẹ",
                "Augmentin 625mg x 10 viên (ngày 2 lần sau ăn); Alphachymotrypsin x 20 viên; Nước muối sinh lý súc họng",
                "Nghỉ ngơi, uống đủ nước ấm, hạn chế nói nhiều trong 5 ngày",
                "Nếu sốt trên 39 độ C cần quay lại kiểm tra sớm",
                MedicalRecord.STATUS_ACTIVE);

        addSeedRecord(3, 3, 1, "2026-11-22 14:15:00",
                "Mệt mỏi, đau đầu vùng trán, hắt hơi, chảy nước mũi trong liên tục buổi sáng",
                "Viêm mũi dị ứng theo mùa",
                "Cetirizine 10mg x 10 viên (tối 1 viên); Xịt mũi Fluticasone ngày 1 lần mỗi bên",
                "Tránh phấn hoa, bụi mịn và thay đổi nhiệt độ đột ngột",
                "Theo dõi triệu chứng trong 10 ngày",
                MedicalRecord.STATUS_ACTIVE);

        addSeedRecord(4, 4, 3, "2026-11-24 10:20:00",
                "Hồi hộp đánh trống ngực khi gắng sức, chóng mặt nhẹ, huyết áp đo 145/90 mmHg",
                "Tăng huyết áp độ 1 chưa biến chứng",
                "Amlodipine 5mg x 30 viên (sáng 1 viên sau ăn); Đo huyết áp tại nhà sáng - tối",
                "Chế độ ăn giảm muối dưới 5g/ngày, đi bộ nhẹ nhàng 30 phút mỗi ngày",
                "Tái khám chuyên khoa Tim mạch sau 1 tháng mang theo sổ theo dõi huyết áp",
                MedicalRecord.STATUS_ACTIVE);

        addSeedRecord(5, 5, 3, "2026-11-25 15:40:00",
                "Đau tức ngực nhẹ thoáng qua khi leo cầu thang, tiền sử rối loạn mỡ máu",
                "Rối loạn lipid máu hỗn hợp, theo dõi thiếu máu cơ tim thoáng qua",
                "Atorvastatin 20mg x 30 viên (uống buổi tối); Aspirin 81mg x 30 viên (sau ăn sáng)",
                "Cần làm thêm xét nghiệm lipid máu và điện tâm đồ gắng sức ở lần tái khám",
                "Ngưng thuốc lá hoàn toàn, tái khám sau 14 ngày",
                MedicalRecord.STATUS_ACTIVE);

        addSeedRecord(6, 1, 2, "2026-10-10 11:00:00",
                "Ngạt mũi hai bên, đau nhức vùng xoang hàm, dịch mũi đặc vàng",
                "Viêm xoang hàm cấp tính",
                "Cefuroxime 500mg x 14 viên; Xịt rửa mũi ưu trương ngày 3 lần",
                "Đã hoàn thành đợt điều trị và hồi phục hoàn toàn",
                "Hồ sơ đã đóng lưu trữ theo quy chế y tế",
                MedicalRecord.STATUS_ARCHIVED);
    }

    private void addSeedRecord(int id, int clientID, int doctorID, String dateTime,
                               String symptoms, String diagnosis, String prescription,
                               String conclusion, String note, String status) {
        MedicalRecord mr = new MedicalRecord();
        mr.setID(id);
        mr.setClientID(clientID);
        mr.setDoctorID(doctorID);
        mr.setCheckUpDate(parseDateTime(dateTime));
        mr.setSymptoms(symptoms);
        mr.setDiagnosis(diagnosis);
        mr.setPrescription(prescription);
        mr.setConclusion(conclusion);
        mr.setNote(note);
        mr.setStatus(status);
        records.put(id, mr);
    }

    private MedicalRecord copyWithRelations(MedicalRecord src) {
        if (src == null) {
            return null;
        }
        MedicalRecord copy = new MedicalRecord();
        copy.setID(src.getID());
        copy.setClientID(src.getClientID());
        copy.setDoctorID(src.getDoctorID());
        copy.setCheckUpDate(src.getCheckUpDate());
        copy.setSymptoms(src.getSymptoms());
        copy.setDiagnosis(src.getDiagnosis());
        copy.setPrescription(src.getPrescription());
        copy.setConclusion(src.getConclusion());
        copy.setNote(src.getNote());
        copy.setStatus(src.getStatus());
        copy.setClient(clients.get(src.getClientID()));
        copy.setDoctor(doctors.get(src.getDoctorID()));
        return copy;
    }

    @Override
    public synchronized List<MedicalRecord> findRecords(String keyword, Integer clientID, Integer doctorID, Date checkUpDate) {
        String kw = (keyword == null) ? "" : keyword.trim().toLowerCase();
        String targetDay = (checkUpDate == null) ? null : formatDay(checkUpDate);
        List<MedicalRecord> out = new ArrayList<>();

        for (MedicalRecord mr : records.values()) {
            if (!MedicalRecord.STATUS_ACTIVE.equals(mr.getStatus())) {
                continue;
            }
            if (clientID != null && mr.getClientID() != clientID) {
                continue;
            }
            if (doctorID != null && mr.getDoctorID() != doctorID) {
                continue;
            }
            if (targetDay != null && !targetDay.equals(formatDay(mr.getCheckUpDate()))) {
                continue;
            }
            Client c = clients.get(mr.getClientID());
            if (!kw.isEmpty()) {
                boolean matchName = c != null && c.getFullName().toLowerCase().contains(kw);
                boolean matchSymptoms = mr.getSymptoms() != null && mr.getSymptoms().toLowerCase().contains(kw);
                boolean matchDiagnosis = mr.getDiagnosis() != null && mr.getDiagnosis().toLowerCase().contains(kw);
                boolean matchCode = mr.getFormattedCode().toLowerCase().contains(kw);
                if (!matchName && !matchSymptoms && !matchDiagnosis && !matchCode) {
                    continue;
                }
            }
            out.add(copyWithRelations(mr));
        }
        out.sort(Comparator.comparing(MedicalRecord::getCheckUpDate).reversed());
        return out;
    }

    @Override
    public synchronized List<MedicalRecord> findRecentRecords(int limit) {
        List<MedicalRecord> out = new ArrayList<>();
        for (MedicalRecord mr : records.values()) {
            if (!MedicalRecord.STATUS_INACTIVE.equals(mr.getStatus())) {
                out.add(copyWithRelations(mr));
            }
        }
        out.sort(Comparator.comparing(MedicalRecord::getCheckUpDate).reversed());
        if (out.size() > limit) {
            return new ArrayList<>(out.subList(0, limit));
        }
        return out;
    }

    @Override
    public synchronized MedicalRecord getDetail(int recordID) {
        return copyWithRelations(records.get(recordID));
    }

    @Override
    public synchronized boolean save(MedicalRecord record) {
        int id = nextRecordId++;
        record.setID(id);
        if (record.getCheckUpDate() == null) {
            record.setCheckUpDate(new Date());
        }
        record.setStatus(MedicalRecord.STATUS_ACTIVE);
        records.put(id, copyWithRelations(record));
        return true;
    }

    @Override
    public synchronized boolean update(MedicalRecord record) {
        MedicalRecord existing = records.get(record.getID());
        if (existing == null || !MedicalRecord.STATUS_ACTIVE.equals(existing.getStatus())) {
            return false;
        }
        existing.updateAttributes(record);
        return true;
    }

    @Override
    public synchronized boolean updateStatusInDB(int recordID, String status) {
        MedicalRecord existing = records.get(recordID);
        if (existing == null || !MedicalRecord.STATUS_ACTIVE.equals(existing.getStatus())) {
            return false;
        }
        existing.setStatus(status);
        return true;
    }

    @Override
    public synchronized Client getClientById(int clientID) {
        return clients.get(clientID);
    }

    @Override
    public synchronized List<Client> findAllClients() {
        return new ArrayList<>(clients.values());
    }

    @Override
    public synchronized Doctor getDoctorById(int doctorID) {
        return doctors.get(doctorID);
    }

    @Override
    public synchronized Doctor authenticate(String username, String password) {
        for (Doctor d : doctors.values()) {
            if (d.getUsername().equalsIgnoreCase(username) && d.getPassword().equals(password)) {
                return d;
            }
        }
        return null;
    }

    @Override
    public synchronized List<Doctor> findAllDoctors() {
        return new ArrayList<>(doctors.values());
    }
}
