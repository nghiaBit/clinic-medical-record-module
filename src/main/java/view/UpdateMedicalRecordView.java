package view;

import model.Client;
import model.Doctor;
import model.MedicalRecord;

/**
 * Lớp biên UpdateMedicalRecordView — Giao diện cập nhật thông tin chuyên môn hồ sơ bệnh án.
 */
public class UpdateMedicalRecordView {

    public String onConfirmUrl() {
        return "/records/update";
    }

    public String onCancelUrl(int recordID) {
        return "/records/detail?id=" + recordID;
    }

    public String populateForm(Doctor currentDoctor, MedicalRecord record, String errorMessage) {
        Client client = record.getClient();
        Doctor doctor = record.getDoctor();

        String clientDisplay = String.format("BN%04d", record.getClientID())
                + (client != null ? " — " + client.getFullName() : "");
        String doctorDisplay = String.format("BS%04d", record.getDoctorID())
                + (doctor != null ? " — " + doctor.getFullName() : "");

        StringBuilder body = new StringBuilder();
        body.append("<div class=\"panel\">\n")
            .append("  <div class=\"page-banner\">\n")
            .append("    <h1>CẬP NHẬT HỒ SƠ BỆNH ÁN</h1>\n")
            .append("  </div>\n")
            .append("  <div class=\"panel-body\">\n")
            .append("    <form method=\"POST\" action=\"").append(onConfirmUrl()).append("\">\n")
            .append("      <input type=\"hidden\" name=\"recordID\" value=\"").append(record.getID()).append("\">\n")

            .append("      <div class=\"form-grid-2\">\n")
            .append("        <div class=\"form-row\">\n")
            .append("          <label>Mã hồ sơ</label>\n")
            .append("          <input class=\"input\" readonly value=\"").append(ViewTemplate.escapeHtml(record.getFormattedCode())).append("\">\n")
            .append("        </div>\n")
            .append("        <div class=\"form-row\">\n")
            .append("          <label>Ngày lập</label>\n")
            .append("          <input class=\"input\" readonly value=\"").append(ViewTemplate.formatDateTime(record.getCheckUpDate())).append("\">\n")
            .append("        </div>\n")
            .append("      </div>\n")

            .append("      <div class=\"section-bar\">Bệnh nhân và bác sĩ</div>\n")
            .append("      <div class=\"form-grid-2\">\n")
            .append("        <div class=\"form-row\">\n")
            .append("          <label>Bệnh nhân</label>\n")
            .append("          <input class=\"input\" readonly value=\"").append(ViewTemplate.escapeHtml(clientDisplay)).append("\">\n")
            .append("        </div>\n")
            .append("        <div class=\"form-row\">\n")
            .append("          <label>Bác sĩ</label>\n")
            .append("          <input class=\"input\" readonly value=\"").append(ViewTemplate.escapeHtml(doctorDisplay)).append("\">\n")
            .append("        </div>\n")
            .append("      </div>\n")

            .append("      <div class=\"section-bar\">Thông tin chuyên môn cập nhật</div>\n")
            .append("      <div class=\"form-row form-row-top\">\n")
            .append("        <label for=\"txtSymptoms\">Triệu chứng <span class=\"req\">*</span></label>\n")
            .append("        <textarea id=\"txtSymptoms\" name=\"symptoms\" class=\"textarea\">")
            .append(ViewTemplate.escapeHtml(record.getSymptoms())).append("</textarea>\n")
            .append("      </div>\n")
            .append("      <div class=\"form-row form-row-top\">\n")
            .append("        <label for=\"txtDiagnosis\">Chẩn đoán <span class=\"req\">*</span></label>\n")
            .append("        <textarea id=\"txtDiagnosis\" name=\"diagnosis\" class=\"textarea\">")
            .append(ViewTemplate.escapeHtml(record.getDiagnosis())).append("</textarea>\n")
            .append("      </div>\n")
            .append("      <div class=\"form-row form-row-top\">\n")
            .append("        <label for=\"txtPrescription\">Đơn thuốc</label>\n")
            .append("        <textarea id=\"txtPrescription\" name=\"prescription\" class=\"textarea\">")
            .append(ViewTemplate.escapeHtml(record.getPrescription())).append("</textarea>\n")
            .append("      </div>\n")
            .append("      <div class=\"form-row form-row-top\">\n")
            .append("        <label for=\"txtConclusion\">Kết luận</label>\n")
            .append("        <textarea id=\"txtConclusion\" name=\"conclusion\" class=\"textarea\">")
            .append(ViewTemplate.escapeHtml(record.getConclusion())).append("</textarea>\n")
            .append("      </div>\n")
            .append("      <div class=\"form-row form-row-top\">\n")
            .append("        <label for=\"txtNote\">Ghi chú</label>\n")
            .append("        <textarea id=\"txtNote\" name=\"note\" class=\"textarea\">")
            .append(ViewTemplate.escapeHtml(record.getNote())).append("</textarea>\n")
            .append("      </div>\n")

            .append("      <div class=\"btn-bar\">\n")
            .append("        <button id=\"btnConfirm\" type=\"submit\" class=\"btn btn-orange\">LƯU THAY ĐỔI</button>\n")
            .append("        <a id=\"btnCancel\" href=\"").append(onCancelUrl(record.getID())).append("\" class=\"btn btn-gray\">HỦY</a>\n")
            .append("      </div>\n")
            .append("    </form>\n")
            .append("  </div>\n")
            .append("</div>\n");

        return ViewTemplate.renderPage("Cập nhật Hồ sơ " + record.getFormattedCode(), "search", currentDoctor, null, errorMessage, body.toString());
    }
}
