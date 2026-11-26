package view;

import model.Doctor;
import model.MedicalRecord;

import java.util.List;

/**
 * Lớp biên SearchMedicalRecordView — Giao diện tìm kiếm hồ sơ bệnh án.
 */
public class SearchMedicalRecordView {

    public String onViewDetailUrl(int recordID) {
        return "/records/detail?id=" + recordID;
    }

    public String onCancelUrl() {
        return "/";
    }

    public String displayRecords(Doctor currentDoctor, List<MedicalRecord> records,
                                 String keyword, String clientID, String doctorID, String dateCreated,
                                 String flashMessage, String errorMessage, boolean searched) {
        StringBuilder body = new StringBuilder();
        body.append("<div class=\"panel\">\n")
            .append("  <div class=\"page-banner\">\n")
            .append("    <h1>TÌM KIẾM HỒ SƠ BỆNH ÁN</h1>\n")
            .append("  </div>\n")
            .append("  <div class=\"panel-body\">\n")
            .append("    <div id=\"clientAlert\" class=\"alert alert-error\" style=\"display:none;\"></div>\n")
            .append("    <form id=\"searchForm\" method=\"GET\" action=\"/records/search\">\n")
            .append("      <input type=\"hidden\" name=\"searched\" value=\"1\">\n")
            .append("      <div class=\"form-grid-2\">\n")
            .append("        <div class=\"form-row\">\n")
            .append("          <label for=\"txtKeyword\">Từ khóa</label>\n")
            .append("          <input id=\"txtKeyword\" name=\"keyword\" class=\"input\" placeholder=\"Nhập tên bệnh nhân, triệu chứng, chẩn đoán...\" value=\"")
            .append(ViewTemplate.escapeHtml(keyword == null ? "" : keyword)).append("\">\n")
            .append("        </div>\n")
            .append("        <div class=\"form-row\">\n")
            .append("          <label for=\"dateCreated\">Ngày lập</label>\n")
            .append("          <input id=\"dateCreated\" name=\"dateCreated\" class=\"input\" placeholder=\"dd/MM/yyyy\" value=\"")
            .append(ViewTemplate.escapeHtml(dateCreated == null ? "" : dateCreated)).append("\">\n")
            .append("        </div>\n")
            .append("        <div class=\"form-row\">\n")
            .append("          <label for=\"txtClientID\">Mã bệnh nhân</label>\n")
            .append("          <input id=\"txtClientID\" name=\"clientID\" class=\"input\" placeholder=\"Nhập mã bệnh nhân...\" value=\"")
            .append(ViewTemplate.escapeHtml(clientID == null ? "" : clientID)).append("\">\n")
            .append("        </div>\n")
            .append("        <div class=\"form-row\">\n")
            .append("          <label for=\"txtDoctorID\">Mã bác sĩ</label>\n")
            .append("          <input id=\"txtDoctorID\" name=\"doctorID\" class=\"input\" placeholder=\"Nhập mã bác sĩ...\" value=\"")
            .append(ViewTemplate.escapeHtml(doctorID == null ? "" : doctorID)).append("\">\n")
            .append("        </div>\n")
            .append("      </div>\n")
            .append("      <div class=\"btn-bar\">\n")
            .append("        <button id=\"btnSearch\" type=\"submit\" class=\"btn btn-blue\">TÌM KIẾM</button>\n")
            .append("        <button id=\"btnViewDetail\" type=\"button\" class=\"btn btn-green\" onclick=\"openSelectedDetail()\">XEM CHI TIẾT</button>\n")
            .append("        <a id=\"btnCancel\" href=\"").append(onCancelUrl()).append("\" class=\"btn btn-gray\">QUAY LẠI</a>\n")
            .append("      </div>\n")
            .append("    </form>\n")
            .append("    <div class=\"section-bar\">Kết quả tìm kiếm</div>\n");

        if (searched && errorMessage == null && (records == null || records.isEmpty())) {
            body.append("    <div class=\"alert alert-info\">Không tìm thấy hồ sơ bệnh án phù hợp</div>\n");
        }

        body.append("    <table id=\"tblRecord\" class=\"data-table\">\n")
            .append("      <thead>\n")
            .append("        <tr>\n")
            .append("          <th style=\"width:70px; text-align:center;\">Chọn</th>\n")
            .append("          <th style=\"width:105px;\">Mã hồ sơ</th>\n")
            .append("          <th style=\"width:170px;\">Bệnh nhân</th>\n")
            .append("          <th style=\"width:185px;\">Bác sĩ</th>\n")
            .append("          <th style=\"width:140px;\">Ngày lập</th>\n")
            .append("          <th>Chẩn đoán</th>\n")
            .append("        </tr>\n")
            .append("      </thead>\n")
            .append("      <tbody>\n");

        if (records == null || records.isEmpty()) {
            body.append("        <tr><td colspan=\"6\" style=\"text-align:center; color:#64748b; padding:22px;\">Không có bản ghi hiển thị.</td></tr>\n");
        } else {
            for (MedicalRecord mr : records) {
                String clientName = mr.getClient() != null ? mr.getClient().getFullName() : ("BN#" + mr.getClientID());
                String doctorName = mr.getDoctor() != null ? mr.getDoctor().getFullName() : ("BS#" + mr.getDoctorID());
                body.append("        <tr class=\"clickable\" onclick=\"selectRecordRow(").append(mr.getID()).append(")\" ondblclick=\"window.location='/records/detail?id=").append(mr.getID()).append("'\">\n")
                    .append("          <td style=\"text-align:center;\"><input type=\"radio\" name=\"selectedRecordID\" id=\"rad_").append(mr.getID()).append("\" value=\"").append(mr.getID()).append("\"></td>\n")
                    .append("          <td><strong>").append(ViewTemplate.escapeHtml(mr.getFormattedCode())).append("</strong></td>\n")
                    .append("          <td>").append(ViewTemplate.escapeHtml(clientName)).append("</td>\n")
                    .append("          <td>").append(ViewTemplate.escapeHtml(doctorName)).append("</td>\n")
                    .append("          <td>").append(ViewTemplate.formatDateTime(mr.getCheckUpDate())).append("</td>\n")
                    .append("          <td>").append(ViewTemplate.escapeHtml(mr.getDiagnosis())).append("</td>\n")
                    .append("        </tr>\n");
            }
        }

        body.append("      </tbody>\n")
            .append("    </table>\n")
            .append("  </div>\n")
            .append("</div>\n")
            .append("<script>\n")
            .append("function selectRecordRow(id) {\n")
            .append("  var r = document.getElementById('rad_' + id);\n")
            .append("  if (r) r.checked = true;\n")
            .append("  var alertBox = document.getElementById('clientAlert');\n")
            .append("  if (alertBox) alertBox.style.display = 'none';\n")
            .append("}\n")
            .append("function openSelectedDetail() {\n")
            .append("  var sel = document.querySelector('input[name=\"selectedRecordID\"]:checked');\n")
            .append("  if (!sel) {\n")
            .append("    var box = document.getElementById('clientAlert');\n")
            .append("    box.innerHTML = '<strong>Thông báo:</strong> Vui lòng chọn một hồ sơ bệnh án để xem chi tiết';\n")
            .append("    box.style.display = 'block';\n")
            .append("    return;\n")
            .append("  }\n")
            .append("  window.location = '/records/detail?id=' + encodeURIComponent(sel.value);\n")
            .append("}\n")
            .append("</script>\n");

        return ViewTemplate.renderPage("Tìm kiếm Hồ sơ Bệnh án", "search", currentDoctor, flashMessage, errorMessage, body.toString());
    }
}
