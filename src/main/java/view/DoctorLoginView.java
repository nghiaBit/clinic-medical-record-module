package view;

/**
 * Màn hình đăng nhập dành cho Bác sĩ (UC-MR-00: Doctor Login).
 */
public class DoctorLoginView {

    public String render(String errorMessage, String enteredUsername) {
        StringBuilder body = new StringBuilder();
        body.append("<div style=\"max-width: 460px; margin: 36px auto;\">\n")
            .append("  <div class=\"panel\">\n")
            .append("    <div class=\"page-banner\">\n")
            .append("      <h1>ĐĂNG NHẬP BÁC SĨ</h1>\n")
            .append("    </div>\n")
            .append("    <div class=\"panel-body\">\n")
            .append("      <form method=\"POST\" action=\"/login\">\n")
            .append("        <div style=\"margin-bottom: 14px;\">\n")
            .append("          <label style=\"display:block; font-weight:700; margin-bottom:6px;\">Tên đăng nhập</label>\n")
            .append("          <input id=\"username\" name=\"username\" class=\"input\" required placeholder=\"Nhập tên đăng nhập...\" value=\"")
            .append(ViewTemplate.escapeHtml(enteredUsername == null ? "" : enteredUsername)).append("\">\n")
            .append("        </div>\n")
            .append("        <div style=\"margin-bottom: 20px;\">\n")
            .append("          <label style=\"display:block; font-weight:700; margin-bottom:6px;\">Mật khẩu</label>\n")
            .append("          <input id=\"password\" name=\"password\" type=\"password\" class=\"input\" required placeholder=\"Nhập mật khẩu...\">\n")
            .append("        </div>\n")
            .append("        <button type=\"submit\" class=\"btn btn-blue\" style=\"width:100%;\">ĐĂNG NHẬP</button>\n")
            .append("      </form>\n")
            .append("    </div>\n")
            .append("  </div>\n")
            .append("</div>\n");

        return ViewTemplate.renderPage("Đăng nhập Bác sĩ", "", null, null, errorMessage, body.toString());
    }
}
