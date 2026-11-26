package view;

import model.Doctor;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Khung giao diện chuẩn dùng chung cho 5 màn hình của Module Quản lý Hồ sơ Bệnh án.
 */
public final class ViewTemplate {
    private ViewTemplate() {
    }

    public static String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    public static String formatDate(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("dd/MM/yyyy").format(date);
    }

    public static String formatDateTime(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(date);
    }

    public static String statusBadge(String status) {
        if ("Active".equalsIgnoreCase(status)) {
            return "<span class=\"badge badge-active\">Active</span>";
        }
        if ("Archived".equalsIgnoreCase(status)) {
            return "<span class=\"badge badge-archived\">Archived</span>";
        }
        return "<span class=\"badge badge-inactive\">" + escapeHtml(status) + "</span>";
    }

    public static String renderPage(String pageTitle, String activeNav, Doctor currentDoctor,
                                    String flashSuccess, String errorMessage, String bodyHtml) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html>\n<html lang=\"vi\">\n<head>\n")
          .append("<meta charset=\"UTF-8\">\n")
          .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n")
          .append("<title>").append(escapeHtml(pageTitle)).append("</title>\n")
          .append("<style>\n")
          .append(BASE_CSS)
          .append("</style>\n</head>\n<body>\n");

        sb.append("<header class=\"topbar\">\n")
          .append("  <div class=\"topbar-inner\">\n")
          .append("    <a href=\"/\" class=\"brand\">\n")
          .append("      <span class=\"brand-icon\">+</span>\n")
          .append("      <span class=\"brand-title\">QUẢN LÝ HỒ SƠ BỆNH ÁN</span>\n")
          .append("    </a>\n");

        if (currentDoctor != null) {
            sb.append("    <nav class=\"nav-links\">\n")
              .append("      <a href=\"/\" class=\"nav-link ").append("home".equals(activeNav) ? "active" : "").append("\">Trang chủ</a>\n")
              .append("      <a href=\"/records/search\" class=\"nav-link ").append("search".equals(activeNav) ? "active" : "").append("\">Tìm kiếm hồ sơ</a>\n")
              .append("      <a href=\"/records/create\" class=\"nav-link ").append("create".equals(activeNav) ? "active" : "").append("\">Tạo hồ sơ mới</a>\n")
              .append("    </nav>\n")
              .append("    <div class=\"user-area\">\n")
              .append("      <div class=\"doctor-chip\">\n")
              .append("        <strong>").append(escapeHtml(currentDoctor.getFullName())).append("</strong>\n")
              .append("        <span>BS").append(String.format("%04d", currentDoctor.getID())).append(" · ").append(escapeHtml(currentDoctor.getSpecialty())).append("</span>\n")
              .append("      </div>\n")
              .append("      <a href=\"/logout\" class=\"btn-logout\">Đăng xuất</a>\n")
              .append("    </div>\n");
        }
        sb.append("  </div>\n</header>\n");

        sb.append("<main class=\"container\">\n");
        if (flashSuccess != null && !flashSuccess.trim().isEmpty()) {
            sb.append("  <div class=\"alert alert-success\">")
              .append("<strong>Thành công:</strong> ").append(escapeHtml(flashSuccess))
              .append("</div>\n");
        }
        if (errorMessage != null && !errorMessage.trim().isEmpty()) {
            sb.append("  <div class=\"alert alert-error\">")
              .append("<strong>Thông báo:</strong> ").append(escapeHtml(errorMessage))
              .append("</div>\n");
        }
        sb.append(bodyHtml);
        sb.append("</main>\n</body>\n</html>");
        return sb.toString();
    }

    private static final String BASE_CSS =
            "* { box-sizing: border-box; margin: 0; padding: 0; }\n" +
            "body { font-family: 'Segoe UI', Roboto, Arial, sans-serif; background: #f2f5fa; color: #1e293b; min-height: 100vh; display: flex; flex-direction: column; }\n" +
            ".topbar { background: linear-gradient(135deg, #1b3b6f 0%, #244e8c 100%); color: #fff; box-shadow: 0 2px 10px rgba(15, 23, 42, 0.14); position: sticky; top: 0; z-index: 50; }\n" +
            ".topbar-inner { max-width: 1180px; margin: 0 auto; padding: 12px 20px; display: flex; align-items: center; justify-content: space-between; gap: 16px; flex-wrap: wrap; }\n" +
            ".brand { display: flex; align-items: center; gap: 10px; color: #fff; text-decoration: none; }\n" +
            ".brand-icon { width: 34px; height: 34px; border-radius: 9px; background: #22c55e; color: #fff; display: flex; align-items: center; justify-content: center; font-size: 22px; font-weight: 800; }\n" +
            ".brand-title { font-size: 15px; font-weight: 700; letter-spacing: 0.4px; }\n" +
            ".nav-links { display: flex; gap: 6px; }\n" +
            ".nav-link { color: #e2e8f0; text-decoration: none; font-size: 14px; font-weight: 600; padding: 8px 14px; border-radius: 8px; transition: background 0.15s; }\n" +
            ".nav-link:hover, .nav-link.active { background: rgba(255, 255, 255, 0.18); color: #fff; }\n" +
            ".user-area { display: flex; align-items: center; gap: 10px; }\n" +
            ".doctor-chip { text-align: right; line-height: 1.25; }\n" +
            ".doctor-chip strong { display: block; font-size: 13px; color: #fff; }\n" +
            ".doctor-chip span { font-size: 11.5px; color: #cbd5e1; }\n" +
            ".btn-logout { background: rgba(239, 68, 68, 0.22); color: #fecaca; border: 1px solid rgba(254, 202, 202, 0.35); padding: 6px 12px; border-radius: 7px; text-decoration: none; font-size: 12.5px; font-weight: 600; }\n" +
            ".btn-logout:hover { background: #dc2626; color: #fff; }\n" +
            ".container { max-width: 1140px; width: 100%; margin: 24px auto 36px; padding: 0 20px; flex: 1; }\n" +
            ".panel { background: #fff; border: 1px solid #d8e1ec; border-radius: 12px; box-shadow: 0 4px 16px rgba(15, 23, 42, 0.05); overflow: hidden; }\n" +
            ".page-banner { background: #fcebd7; border-bottom: 1px solid #e4cca9; padding: 16px 24px; text-align: center; }\n" +
            ".page-banner h1 { font-size: 20px; font-weight: 800; color: #111827; letter-spacing: 0.5px; text-transform: uppercase; }\n" +
            ".page-banner .banner-sub { margin-top: 6px; font-size: 13px; color: #5b4636; }\n" +
            ".panel-body { padding: 24px; }\n" +
            ".section-bar { background: #e8edf4; border: 1px solid #cfd8e3; border-radius: 6px; padding: 9px 14px; font-size: 14px; font-weight: 700; color: #1f2937; margin: 18px 0 14px; }\n" +
            ".alert { padding: 12px 16px; border-radius: 8px; margin-bottom: 16px; font-size: 14px; line-height: 1.45; }\n" +
            ".alert-success { background: #ecfdf5; border: 1px solid #86efac; color: #166534; }\n" +
            ".alert-error { background: #fef2f2; border: 1px solid #fca5a5; color: #991b1b; }\n" +
            ".alert-info { background: #eff6ff; border: 1px solid #93c5fd; color: #1e40af; }\n" +
            ".btn { display: inline-flex; align-items: center; justify-content: center; gap: 8px; border: none; border-radius: 7px; font-size: 14px; font-weight: 700; padding: 11px 22px; cursor: pointer; text-decoration: none; transition: transform 0.08s, filter 0.15s; }\n" +
            ".btn:hover { filter: brightness(0.95); }\n" +
            ".btn:active { transform: translateY(1px); }\n" +
            ".btn:disabled { opacity: 0.45; cursor: not-allowed; }\n" +
            ".btn-blue { background: #4472c4; color: #fff; }\n" +
            ".btn-green { background: #70ad47; color: #fff; }\n" +
            ".btn-orange { background: #ed7d31; color: #fff; }\n" +
            ".btn-red { background: #c00000; color: #fff; }\n" +
            ".btn-gray { background: #7f8c8d; color: #fff; }\n" +
            ".btn-sky { background: #5b9bd5; color: #fff; padding: 9px 16px; font-size: 13px; }\n" +
            ".hero-actions { display: grid; grid-template-columns: repeat(2, minmax(220px, 320px)); justify-content: center; gap: 36px; margin: 6px 0 22px; }\n" +
            ".hero-btn { padding: 20px 24px; font-size: 16px; border-radius: 10px; box-shadow: 0 4px 12px rgba(15, 23, 42, 0.12); }\n" +
            ".data-table { width: 100%; border-collapse: collapse; font-size: 14px; background: #fff; }\n" +
            ".data-table th { background: #d9ead3; color: #14361d; font-weight: 700; text-align: left; padding: 11px 12px; border: 1px solid #b6cfb0; }\n" +
            ".data-table td { padding: 10px 12px; border: 1px solid #d8e1ec; vertical-align: middle; }\n" +
            ".data-table tbody tr { transition: background 0.12s; }\n" +
            ".data-table tbody tr:hover { background: #f1f7fe; }\n" +
            ".data-table tbody tr.clickable { cursor: pointer; }\n" +
            ".badge { display: inline-block; padding: 3px 10px; border-radius: 999px; font-size: 12px; font-weight: 700; }\n" +
            ".badge-active { background: #dcfce7; color: #166534; border: 1px solid #86efac; }\n" +
            ".badge-archived { background: #e2e8f0; color: #334155; border: 1px solid #cbd5e1; }\n" +
            ".badge-inactive { background: #fee2e2; color: #991b1b; border: 1px solid #fca5a5; }\n" +
            ".form-grid-2 { display: grid; grid-template-columns: 1fr 1fr; gap: 16px 24px; }\n" +
            ".form-row { display: grid; grid-template-columns: 145px 1fr; align-items: center; gap: 12px; margin-bottom: 14px; }\n" +
            ".form-row-top { align-items: start; }\n" +
            ".form-row label { font-size: 14px; font-weight: 700; color: #1e293b; text-align: right; }\n" +
            ".req { color: #dc2626; }\n" +
            ".input, .textarea { width: 100%; padding: 9px 12px; border: 1px solid #bfc9d6; border-radius: 6px; font-size: 14px; font-family: inherit; color: #0f172a; background: #fff; }\n" +
            ".input:focus, .textarea:focus { outline: none; border-color: #4472c4; box-shadow: 0 0 0 3px rgba(68, 114, 196, 0.16); }\n" +
            ".input[readonly], .textarea[readonly] { background: #f8fafc; color: #334155; }\n" +
            ".textarea { min-height: 78px; resize: vertical; line-height: 1.5; }\n" +
            ".lookup-group { display: grid; grid-template-columns: 170px auto 1fr; gap: 10px; align-items: center; }\n" +
            ".lookup-info { padding: 9px 12px; border: 1px solid #cbd5e1; border-radius: 6px; background: #f8fafc; font-size: 13.5px; color: #334155; min-height: 39px; display: flex; align-items: center; }\n" +
            ".lookup-ok { background: #f0fdf4; border-color: #86efac; color: #166534; font-weight: 600; }\n" +
            ".lookup-err { background: #fef2f2; border-color: #fca5a5; color: #991b1b; font-weight: 600; }\n" +
            ".btn-bar { display: flex; justify-content: center; gap: 12px; margin-top: 22px; flex-wrap: wrap; }\n" +
            ".btn-bar .btn { min-width: 170px; }\n" +
            ".modal-backdrop { position: fixed; inset: 0; background: rgba(15, 23, 42, 0.55); display: none; align-items: center; justify-content: center; z-index: 100; padding: 16px; }\n" +
            ".modal-backdrop.open { display: flex; }\n" +
            ".modal-box { background: #fff; border-radius: 12px; max-width: 450px; width: 100%; padding: 24px; box-shadow: 0 20px 40px rgba(0,0,0,0.25); }\n" +
            ".modal-box h3 { font-size: 18px; color: #991b1b; margin-bottom: 10px; }\n" +
            ".modal-box p { font-size: 14.5px; color: #334155; line-height: 1.5; margin-bottom: 20px; }\n" +
            ".modal-actions { display: flex; justify-content: flex-end; gap: 10px; }\n" +
            "@media (max-width: 820px) { .form-grid-2, .hero-actions { grid-template-columns: 1fr; } .form-row { grid-template-columns: 1fr; } .form-row label { text-align: left; } .lookup-group { grid-template-columns: 1fr; } }\n";
}
