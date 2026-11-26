package test;

import controller.MedicalRecordController;
import dao.demo.DemoClinicDataStore;
import exception.NotFoundException;
import exception.ValidationException;
import model.Client;
import model.Doctor;
import model.MedicalRecord;

import java.util.Date;
import java.util.List;

/**
 * Bộ kiểm thử tự động cho toàn bộ nghiệp vụ và Hợp đồng giao diện (Bảng 3.13)
 * của Module Quản lý Hồ sơ Bệnh án.
 */
public class MedicalRecordControllerTest {
    private static int passed = 0;

    private static void assertTrue(boolean condition, String name) {
        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }
        passed++;
        System.out.println("  [PASS] " + name);
    }

    public static void main(String[] args) {
        System.out.println("=== BẮT ĐẦU KIỂM THỬ MODULE QUẢN LÝ HỒ SƠ BỆNH ÁN ===");
        DemoClinicDataStore store = new DemoClinicDataStore();
        MedicalRecordController controller = new MedicalRecordController(store, store, store);

        // 1. UC-MR-00: Doctor Login
        Doctor doc = controller.authenticateDoctor("bs.tuan", "123456");
        assertTrue(doc != null && doc.getID() == 1 && "DOCTOR".equals(doc.getRole()),
                "UC-MR-00: Đăng nhập bác sĩ hợp lệ (bs.tuan)");
        assertTrue(controller.authenticateDoctor("bs.tuan", "wrong") == null,
                "UC-MR-00: Từ chối sai mật khẩu");

        // 2. UC-MR-01: Search Medical Record + Validate Date
        List<MedicalRecord> allActive = controller.searchRecord("", null, null, null);
        assertTrue(allActive.size() == 5, "UC-MR-01: Chỉ trả về 5 hồ sơ trạng thái Active (ẩn Archived/Inactive)");

        List<MedicalRecord> byKeyword = controller.searchRecord("huyết áp", null, null, null);
        assertTrue(byKeyword.size() == 1 && byKeyword.get(0).getID() == 4,
                "UC-MR-01: Tìm kiếm tiếng Việt có dấu theo từ khóa 'huyết áp'");

        Date validDate = controller.validateSearchParams("20/11/2026");
        List<MedicalRecord> byDate = controller.searchRecord("", null, null, validDate);
        assertTrue(byDate.size() == 1 && byDate.get(0).getID() == 1,
                "UC-MR-01: Lọc chính xác theo ngày lập dd/MM/yyyy");

        boolean badDateThrown = false;
        try {
            controller.validateSearchParams("2026-99-99");
        } catch (IllegalArgumentException e) {
            badDateThrown = true;
        }
        assertTrue(badDateThrown, "UC-MR-01: Ném IllegalArgumentException khi định dạng ngày sai");

        // 3. UC-MR-02: View Detail + Security Contract
        MedicalRecord detail = controller.getRecordDetail(1, doc);
        assertTrue(detail != null && detail.getClient() != null && detail.getDoctor() != null,
                "UC-MR-02: Nạp đầy đủ chi tiết MedicalRecord kèm Client và Doctor");

        boolean secThrown = false;
        try {
            Doctor nonDoctor = new Doctor();
            nonDoctor.setID(99);
            nonDoctor.setRole("RECEPTIONIST");
            controller.getRecordDetail(1, nonDoctor);
        } catch (SecurityException e) {
            secThrown = true;
        }
        assertTrue(secThrown, "UC-MR-02: Ném SecurityException khi tài khoản không phải DOCTOR");

        boolean notFoundThrown = false;
        try {
            controller.getRecordDetail(999, doc);
        } catch (NotFoundException e) {
            notFoundThrown = true;
        }
        assertTrue(notFoundThrown, "UC-MR-02: Ném NotFoundException khi không tồn tại recordID");

        // 4. UC-MR-03: Create Medical Record + OCL Invariant Validation
        Client client = controller.loadClientInfo(1);
        assertTrue(client != null && "Nguyễn Văn An".equals(client.getFullName()),
                "UC-MR-03: Kiểm tra thông tin Client thành công (loadClientInfo)");

        boolean validationThrown = false;
        try {
            MedicalRecord invalid = new MedicalRecord(1, doc.getID(), "", "Chẩn đoán mẫu", "", "", "");
            controller.createMedicalRecord(invalid, doc);
        } catch (ValidationException e) {
            validationThrown = true;
        }
        assertTrue(validationThrown, "UC-MR-03: Ném ValidationException khi bỏ trống Triệu chứng");

        MedicalRecord created = new MedicalRecord(
                2, doc.getID(),
                "Đau đầu nhẹ, chóng mặt khi thay đổi tư thế",
                "Rối loạn tiền đình ngoại biên nhẹ",
                "Betaserc 16mg x 14 viên (ngày 2 lần sau ăn)",
                "Nghỉ ngơi hợp lý, tránh thức khuya",
                "Tái khám sau 7 ngày"
        );
        boolean saved = controller.createMedicalRecord(created, doc);
        assertTrue(saved && created.getID() == 7 && MedicalRecord.STATUS_ACTIVE.equals(created.getStatus()),
                "UC-MR-03: Tạo hồ sơ mới thành công với ID tự tăng và status = Active");

        // 5. UC-MR-04: Update Medical Record
        MedicalRecord patch = new MedicalRecord();
        patch.setSymptoms("Đau đầu giảm nhẹ, còn hơi chóng mặt");
        patch.setDiagnosis("Rối loạn tiền đình ngoại biên (đáp ứng thuốc tốt)");
        patch.setPrescription("Tiếp tục duy trì Betaserc 16mg thêm 7 ngày");
        patch.setConclusion("Theo dõi ngoại trú");
        patch.setNote("Bệnh nhân ổn định");
        boolean updated = controller.updateMedicalRecord(created.getID(), patch, doc);
        MedicalRecord afterUpdate = controller.getRecordDetail(created.getID(), doc);
        assertTrue(updated && afterUpdate.getDiagnosis().contains("đáp ứng thuốc tốt"),
                "UC-MR-04: Cập nhật thông tin chuyên môn thành công, giữ nguyên ID/Client/Doctor");

        // 6. UC-MR-05: Soft Delete + Archived Guard
        boolean archivedBlocked = false;
        try {
            controller.deleteMedicalRecord(6, doc); // MR0006 đang ở trạng thái Archived
        } catch (SecurityException e) {
            archivedBlocked = true;
        }
        assertTrue(archivedBlocked, "UC-MR-05: Chặn xóa hồ sơ đang ở trạng thái Archived");

        boolean softDeleted = controller.deleteMedicalRecord(created.getID(), doc);
        MedicalRecord afterDelete = controller.getRecordDetail(created.getID(), doc);
        assertTrue(softDeleted && MedicalRecord.STATUS_INACTIVE.equals(afterDelete.getStatus()),
                "UC-MR-05: Xóa logic chuyển status = Inactive (bản ghi vẫn tồn tại trong kho dữ liệu)");
        assertTrue(controller.searchRecord("", null, null, null).size() == 5,
                "UC-MR-05: Hồ sơ Inactive bị ẩn khỏi kết quả Tìm kiếm Active");

        System.out.println("=== TỔNG KẾT: " + passed + "/" + passed + " CA KIỂM THỬ ĐẠT YÊU CẦU ===");
    }
}
