package view;

import model.Client;
import model.Doctor;
import model.MedicalRecord;

/**
 * Lớp biên MedicalRecordDetailView — Giao diện xem chi tiết hồ sơ bệnh án.
 */
public class MedicalRecordDetailView {

    public String onUpdateUrl(int recordID) {
        return "/records/update?id=" + recordID;
    }

    public String onDeleteUrl() {
        return "/records/delete";
    }

    public String onBackUrl() {
        return "/records/search";
    }

    public String displayRecord(Doctor currentDoctor, MedicalRecord record,
                                String flashMessage, String errorMessage) {
        Client client = record.getClient();
        Doctor doctor = record.getDoctor();
        boolean isActive = MedicalRecord.STATUS_ACTIVE.equalsIgnoreCase(record.getStatus());

        StringBuilder body = new StringBuilder();
        body.append("<div class=\"panel\">\n")
            .append("  <div class=\"page-banner\">\n")
            .append("    <h1>CHI TIẾT HỒ SƠ BỆNH ÁN</h1>\n")
            .append("    <div class=\"banner-sub\">Trạng thái hồ sơ: ").append(ViewTemplate.statusBadge(record.getStatus())).append("</div>\n")
            .append("  </div>\n")
            .append("  <div class=\"panel-body\">\n")
            .append("    <div class=\"form-grid-2\">\n")
            .append("      <div class=\"form-row\">\n")
            .append("        <label>Mã hồ sơ</label>\n")
            .append("        <input class=\"input\" readonly value=\"").append(ViewTemplate.escapeHtml(record.getFormattedCode())).append("\">\n")
            .append("      </div>\n")
            .append("      <div class=\"form-row\">\n")
            .append("        <label>Ngày lập</label>\n")
            .append("        <input class=\"input\" readonly value=\"").append(ViewTemplate.formatDateTime(record.getCheckUpDate())).append("\">\n")
            .append("      </div>\n")
            .append("    </div>\n")

            .append("    <div class=\"section-bar\">Thông tin bệnh nhân</div>\n")
            .append("    <div class=\"form-grid-2\">\n")
            .append("      <div class=\"form-row\">\n")
            .append("        <label>Mã bệnh nhân</label>\n")
            .append("        <input class=\"input\" readonly value=\"").append(String.format("BN%04d", record.getClientID())).append("\">\n")
            .append("      </div>\n")
            .append("      <div class=\"form-row\">\n")
            .append("        <label>Họ tên</label>\n")
            .append("        <input class=\"input\" readonly value=\"").append(ViewTemplate.escapeHtml(client != null ? client.getFullName() : "")).append("\">\n")
            .append("      </div>\n")
            .append("      <div class=\"form-row\">\n")
            .append("        <label>Ngày sinh / Giới tính</label>\n")
            .append("        <input class=\"input\" readonly value=\"").append(client != null ? ViewTemplate.formatDate(client.getDob()) + " — " + ViewTemplate.escapeHtml(client.getGender()) : "").append("\">\n")
            .append("      </div>\n")
            .append("      <div class=\"form-row\">\n")
            .append("        <label>CCCD / Điện thoại</label>\n")
            .append("        <input class=\"input\" readonly value=\"").append(client != null ? ViewTemplate.escapeHtml(client.getCIN()) + " — " + ViewTemplate.escapeHtml(client.getPhone()) : "").append("\">\n")
            .append("      </div>\n")
            .append("    </div>\n")

            .append("    <div class=\"section-bar\">Thông tin bác sĩ</div>\n")
            .append("    <div class=\"form-grid-2\">\n")
            .append("      <div class=\"form-row\">\n")
            .append("        <label>Mã bác sĩ</label>\n")
            .append("        <input class=\"input\" readonly value=\"").append(String.format("BS%04d", record.getDoctorID())).append("\">\n")
            .append("      </div>\n")
            .append("      <div class=\"form-row\">\n")
            .append("        <label>Bác sĩ phụ trách</label>\n")
            .append("        <input class=\"input\" readonly value=\"").append(doctor != null ? ViewTemplate.escapeHtml(doctor.getFullName() + " — " + doctor.getSpecialty()) : "").append("\">\n")
            .append("      </div>\n")
            .append("    </div>\n")

            .append("    <div class=\"section-bar\">Nội dung chuyên môn</div>\n")
            .append("    <div class=\"form-row form-row-top\">\n")
            .append("      <label>Triệu chứng</label>\n")
            .append("      <textarea class=\"textarea\" readonly>").append(ViewTemplate.escapeHtml(record.getSymptoms())).append("</textarea>\n")
            .append("    </div>\n")
            .append("    <div class=\"form-row form-row-top\">\n")
            .append("      <label>Chẩn đoán</label>\n")
            .append("      <textarea class=\"textarea\" readonly>").append(ViewTemplate.escapeHtml(record.getDiagnosis())).append("</textarea>\n")
            .append("    </div>\n")
            .append("    <div class=\"form-row form-row-top\">\n")
            .append("      <label>Đơn thuốc</label>\n")
            .append("      <textarea class=\"textarea\" readonly>").append(ViewTemplate.escapeHtml(record.getPrescription())).append("</textarea>\n")
            .append("    </div>\n")
            .append("    <div class=\"form-row form-row-top\">\n")
            .append("      <label>Kết luận</label>\n")
            .append("      <textarea class=\"textarea\" readonly>").append(ViewTemplate.escapeHtml(record.getConclusion())).append("</textarea>\n")
            .append("    </div>\n")
            .append("    <div class=\"form-row form-row-top\">\n")
            .append("      <label>Ghi chú</label>\n")
            .append("      <textarea class=\"textarea\" readonly>").append(ViewTemplate.escapeHtml(record.getNote())).append("</textarea>\n")
            .append("    </div>\n");

        if (!isActive) {
            body.append("    <div class=\"alert alert-info\">Hồ sơ này đang ở trạng thái <strong>")
                .append(ViewTemplate.escapeHtml(record.getStatus()))
                .append("</strong> nên chỉ được phép xem lại, không cho phép cập nhật hoặc xóa.</div>\n");
        }

        body.append("    <div class=\"btn-bar\">\n");
        if (isActive) {
            body.append("      <a id=\"btnUpdate\" href=\"").append(onUpdateUrl(record.getID())).append("\" class=\"btn btn-orange\">CẬP NHẬT</a>\n")
                .append("      <button id=\"btnDelete\" type=\"button\" class=\"btn btn-red\" onclick=\"openDeleteModal()\">XÓA HỒ SƠ</button>\n");
        } else {
            body.append("      <button type=\"button\" class=\"btn btn-orange\" disabled>CẬP NHẬT</button>\n")
                .append("      <button type=\"button\" class=\"btn btn-red\" disabled>XÓA HỒ SƠ</button>\n");
        }
        body.append("      <a id=\"btnBack\" href=\"").append(onBackUrl()).append("\" class=\"btn btn-gray\">QUAY LẠI</a>\n")
            .append("    </div>\n")
            .append("  </div>\n")
            .append("</div>\n")

            .append("<div id=\"deleteModal\" class=\"modal-backdrop\">\n")
            .append("  <div class=\"modal-box\">\n")
            .append("    <h3>Xác nhận xóa hồ sơ bệnh án</h3>\n")
            .append("    <p>Bạn có chắc chắn muốn xóa hồ sơ này? Hệ thống sẽ chuyển trạng thái hồ sơ <strong>")
            .append(ViewTemplate.escapeHtml(record.getFormattedCode()))
            .append("</strong> sang <strong>Inactive</strong> nhằm bảo toàn chứng từ y khoa.</p>\n")
            .append("    <form method=\"POST\" action=\"").append(onDeleteUrl()).append("\" class=\"modal-actions\">\n")
            .append("      <input type=\"hidden\" name=\"recordID\" value=\"").append(record.getID()).append("\">\n")
            .append("      <button type=\"button\" class=\"btn btn-gray\" onclick=\"closeDeleteModal()\">Cancel</button>\n")
            .append("      <button type=\"submit\" class=\"btn btn-red\">Confirm</button>\n")
            .append("    </form>\n")
            .append("  </div>\n")
            .append("</div>\n")
            .append("<script>\n")
            .append("function openDeleteModal() { document.getElementById('deleteModal').classList.add('open'); }\n")
            .append("function closeDeleteModal() { document.getElementById('deleteModal').classList.remove('open'); }\n")
            .append("</script>\n");

        return ViewTemplate.renderPage("Chi tiết Hồ sơ " + record.getFormattedCode(), "search", currentDoctor, flashMessage, errorMessage, body.toString());
    }
}
