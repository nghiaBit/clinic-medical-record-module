package view;

import model.Client;
import model.Doctor;
import model.MedicalRecord;

/**
 * Lớp biên CreateMedicalRecordView — Giao diện tạo mới hồ sơ bệnh án.
 */
public class CreateMedicalRecordView {

    public String onConfirmUrl() {
        return "/records/create";
    }

    public String onCancelUrl() {
        return "/";
    }

    public String render(Doctor currentDoctor, MedicalRecord draft, String clientIDText, String doctorIDText,
                         Client matchedClient, Doctor matchedDoctor, String errorMessage) {
        String effectiveDoctorId = (doctorIDText != null && !doctorIDText.isEmpty())
                ? doctorIDText : String.valueOf(currentDoctor.getID());
        Doctor shownDoctor = (matchedDoctor != null) ? matchedDoctor : currentDoctor;

        String clientInfoClass = matchedClient != null ? "lookup-info lookup-ok" : "lookup-info";
        String clientInfoText = matchedClient != null
                ? (matchedClient.getFullName() + " — " + matchedClient.getGender()
                   + " — NS: " + ViewTemplate.formatDate(matchedClient.getDob())
                   + " — CCCD: " + matchedClient.getCIN())
                : "Nhập mã bệnh nhân và bấm KIỂM TRA BN để hiển thị thông tin";

        String doctorInfoText = shownDoctor.getFullName() + " — Chuyên khoa: " + shownDoctor.getSpecialty();

        StringBuilder body = new StringBuilder();
        body.append("<div class=\"panel\">\n")
            .append("  <div class=\"page-banner\">\n")
            .append("    <h1>TẠO HỒ SƠ BỆNH ÁN</h1>\n")
            .append("  </div>\n")
            .append("  <div class=\"panel-body\">\n")
            .append("    <form method=\"POST\" action=\"").append(onConfirmUrl()).append("\">\n")

            .append("      <div class=\"form-row\">\n")
            .append("        <label for=\"txtClientID\">Mã bệnh nhân <span class=\"req\">*</span></label>\n")
            .append("        <div class=\"lookup-group\">\n")
            .append("          <input id=\"txtClientID\" name=\"clientID\" class=\"input\" placeholder=\"Nhập mã bệnh nhân...\" value=\"")
            .append(ViewTemplate.escapeHtml(clientIDText == null ? "" : clientIDText)).append("\">\n")
            .append("          <button type=\"button\" class=\"btn btn-sky\" onclick=\"lookupClient()\">KIỂM TRA BN</button>\n")
            .append("          <div id=\"clientInfoBox\" class=\"").append(clientInfoClass).append("\">")
            .append(ViewTemplate.escapeHtml(clientInfoText)).append("</div>\n")
            .append("        </div>\n")
            .append("      </div>\n")

            .append("      <div class=\"form-row\">\n")
            .append("        <label for=\"txtDoctorID\">Mã bác sĩ <span class=\"req\">*</span></label>\n")
            .append("        <div class=\"lookup-group\">\n")
            .append("          <input id=\"txtDoctorID\" name=\"doctorID\" class=\"input\" readonly value=\"")
            .append(ViewTemplate.escapeHtml(effectiveDoctorId)).append("\">\n")
            .append("          <button type=\"button\" class=\"btn btn-sky\" onclick=\"lookupDoctor()\">KIỂM TRA BS</button>\n")
            .append("          <div id=\"doctorInfoBox\" class=\"lookup-info lookup-ok\">")
            .append(ViewTemplate.escapeHtml(doctorInfoText)).append("</div>\n")
            .append("        </div>\n")
            .append("      </div>\n")

            .append("      <div class=\"section-bar\">Thông tin khám và điều trị</div>\n")
            .append("      <div class=\"form-row form-row-top\">\n")
            .append("        <label for=\"txtSymptoms\">Triệu chứng <span class=\"req\">*</span></label>\n")
            .append("        <textarea id=\"txtSymptoms\" name=\"symptoms\" class=\"textarea\" placeholder=\"Nhập triệu chứng lâm sàng của bệnh nhân...\">")
            .append(ViewTemplate.escapeHtml(draft != null ? draft.getSymptoms() : "")).append("</textarea>\n")
            .append("      </div>\n")
            .append("      <div class=\"form-row form-row-top\">\n")
            .append("        <label for=\"txtDiagnosis\">Chẩn đoán <span class=\"req\">*</span></label>\n")
            .append("        <textarea id=\"txtDiagnosis\" name=\"diagnosis\" class=\"textarea\" placeholder=\"Nhập chẩn đoán chuyên môn của bác sĩ...\">")
            .append(ViewTemplate.escapeHtml(draft != null ? draft.getDiagnosis() : "")).append("</textarea>\n")
            .append("      </div>\n")
            .append("      <div class=\"form-row form-row-top\">\n")
            .append("        <label for=\"txtPrescription\">Đơn thuốc</label>\n")
            .append("        <textarea id=\"txtPrescription\" name=\"prescription\" class=\"textarea\" placeholder=\"Nhập tên thuốc, hàm lượng và liều dùng chỉ định...\">")
            .append(ViewTemplate.escapeHtml(draft != null ? draft.getPrescription() : "")).append("</textarea>\n")
            .append("      </div>\n")
            .append("      <div class=\"form-row form-row-top\">\n")
            .append("        <label for=\"txtConclusion\">Kết luận</label>\n")
            .append("        <textarea id=\"txtConclusion\" name=\"conclusion\" class=\"textarea\" placeholder=\"Nhập kết luận khám và hướng dẫn điều trị...\">")
            .append(ViewTemplate.escapeHtml(draft != null ? draft.getConclusion() : "")).append("</textarea>\n")
            .append("      </div>\n")
            .append("      <div class=\"form-row form-row-top\">\n")
            .append("        <label for=\"txtNote\">Ghi chú</label>\n")
            .append("        <textarea id=\"txtNote\" name=\"note\" class=\"textarea\" placeholder=\"Nhập ghi chú tái khám hoặc dặn dò bổ sung...\">")
            .append(ViewTemplate.escapeHtml(draft != null ? draft.getNote() : "")).append("</textarea>\n")
            .append("      </div>\n")

            .append("      <div class=\"btn-bar\">\n")
            .append("        <button id=\"btnConfirm\" type=\"submit\" class=\"btn btn-green\">TẠO HỒ SƠ</button>\n")
            .append("        <a id=\"btnCancel\" href=\"").append(onCancelUrl()).append("\" class=\"btn btn-gray\">HỦY</a>\n")
            .append("      </div>\n")
            .append("    </form>\n")
            .append("  </div>\n")
            .append("</div>\n")

            .append("<script>\n")
            .append("async function lookupClient() {\n")
            .append("  var id = document.getElementById('txtClientID').value.trim();\n")
            .append("  var box = document.getElementById('clientInfoBox');\n")
            .append("  if (!id) {\n")
            .append("    box.className = 'lookup-info lookup-err';\n")
            .append("    box.textContent = 'Bệnh nhân không tồn tại';\n")
            .append("    return;\n")
            .append("  }\n")
            .append("  var res = await fetch('/api/clients?id=' + encodeURIComponent(id));\n")
            .append("  var data = await res.json();\n")
            .append("  if (data.found) {\n")
            .append("    box.className = 'lookup-info lookup-ok';\n")
            .append("    box.textContent = data.fullName + ' — ' + data.gender + ' — NS: ' + data.dob + ' — CCCD: ' + data.cin;\n")
            .append("  } else {\n")
            .append("    box.className = 'lookup-info lookup-err';\n")
            .append("    box.textContent = 'Bệnh nhân không tồn tại';\n")
            .append("  }\n")
            .append("}\n")
            .append("async function lookupDoctor() {\n")
            .append("  var id = document.getElementById('txtDoctorID').value.trim();\n")
            .append("  var box = document.getElementById('doctorInfoBox');\n")
            .append("  var res = await fetch('/api/doctors?id=' + encodeURIComponent(id));\n")
            .append("  var data = await res.json();\n")
            .append("  if (data.found) {\n")
            .append("    box.className = 'lookup-info lookup-ok';\n")
            .append("    box.textContent = data.fullName + ' — Chuyên khoa: ' + data.specialty;\n")
            .append("  } else {\n")
            .append("    box.className = 'lookup-info lookup-err';\n")
            .append("    box.textContent = 'Bác sĩ không tồn tại';\n")
            .append("  }\n")
            .append("}\n")
            .append("</script>\n");

        return ViewTemplate.renderPage("Tạo Hồ sơ Bệnh án", "create", currentDoctor, null, errorMessage, body.toString());
    }
}
