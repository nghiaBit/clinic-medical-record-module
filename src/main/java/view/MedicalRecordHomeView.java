package view;

import model.Doctor;
import model.MedicalRecord;

import java.util.List;

/**
 * Lớp biên MedicalRecordHomeView — Trang chủ Module Quản lý Hồ sơ Bệnh án.
 */
public class MedicalRecordHomeView {

    public String openSearchView() {
        return "/records/search";
    }

    public String openCreateView() {
        return "/records/create";
    }

    public String render(Doctor currentDoctor, List<MedicalRecord> recentRecords, String flashMessage) {
        StringBuilder body = new StringBuilder();
        body.append("<div class=\"panel\">\n")
            .append("  <div class=\"page-banner\">\n")
            .append("    <h1>QUẢN LÝ HỒ SƠ BỆNH ÁN</h1>\n")
            .append("  </div>\n")
            .append("  <div class=\"panel-body\">\n")
            .append("    <div class=\"hero-actions\">\n")
            .append("      <a id=\"btnSearchRecord\" href=\"").append(openSearchView()).append("\" class=\"btn btn-blue hero-btn\">TÌM KIẾM HỒ SƠ</a>\n")
            .append("      <a id=\"btnCreateRecord\" href=\"").append(openCreateView()).append("\" class=\"btn btn-green hero-btn\">TẠO HỒ SƠ MỚI</a>\n")
            .append("    </div>\n")
            .append("    <div class=\"section-bar\">Hồ sơ bệnh án gần đây</div>\n")
            .append("    <table id=\"tblRecentRecord\" class=\"data-table\">\n")
            .append("      <thead>\n")
            .append("        <tr>\n")
            .append("          <th style=\"width:105px;\">Mã hồ sơ</th>\n")
            .append("          <th style=\"width:170px;\">Bệnh nhân</th>\n")
            .append("          <th style=\"width:185px;\">Bác sĩ</th>\n")
            .append("          <th style=\"width:140px;\">Ngày lập</th>\n")
            .append("          <th>Chẩn đoán</th>\n")
            .append("          <th style=\"width:110px; text-align:center;\">Trạng thái</th>\n")
            .append("        </tr>\n")
            .append("      </thead>\n")
            .append("      <tbody>\n");

        if (recentRecords == null || recentRecords.isEmpty()) {
            body.append("        <tr><td colspan=\"6\" style=\"text-align:center; color:#64748b; padding:20px;\">Chưa có hồ sơ bệnh án nào.</td></tr>\n");
        } else {
            for (MedicalRecord mr : recentRecords) {
                String clientName = mr.getClient() != null ? mr.getClient().getFullName() : ("BN#" + mr.getClientID());
                String doctorName = mr.getDoctor() != null ? mr.getDoctor().getFullName() : ("BS#" + mr.getDoctorID());
                body.append("        <tr class=\"clickable\" onclick=\"window.location='/records/detail?id=").append(mr.getID()).append("'\">\n")
                    .append("          <td><strong><a href=\"/records/detail?id=").append(mr.getID()).append("\" style=\"color:#1d4ed8; text-decoration:none;\">")
                    .append(ViewTemplate.escapeHtml(mr.getFormattedCode())).append("</a></strong></td>\n")
                    .append("          <td>").append(ViewTemplate.escapeHtml(clientName)).append("</td>\n")
                    .append("          <td>").append(ViewTemplate.escapeHtml(doctorName)).append("</td>\n")
                    .append("          <td>").append(ViewTemplate.formatDateTime(mr.getCheckUpDate())).append("</td>\n")
                    .append("          <td>").append(ViewTemplate.escapeHtml(mr.getDiagnosis())).append("</td>\n")
                    .append("          <td style=\"text-align:center;\">").append(ViewTemplate.statusBadge(mr.getStatus())).append("</td>\n")
                    .append("        </tr>\n");
            }
        }

        body.append("      </tbody>\n")
            .append("    </table>\n")
            .append("  </div>\n")
            .append("</div>\n");

        return ViewTemplate.renderPage("Quản lý Hồ sơ Bệnh án", "home", currentDoctor, flashMessage, null, body.toString());
    }
}
