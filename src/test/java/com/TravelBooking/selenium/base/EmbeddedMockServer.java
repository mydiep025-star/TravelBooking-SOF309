package com.TravelBooking.selenium.base;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lightweight embedded HTTP server giả lập đúng HTML DOM và quy tắc nghiệp vụ của TravelBooking
 * (/register, /verify-registration, /login, /home, /admin-login, /admin/promotions)
 * dùng khi chạy Selenium trên môi trường CI/CD không có SQL Server/Tomcat local (-DmockServer=true).
 */
public final class EmbeddedMockServer {

    private static HttpServer server;
    private static String baseUrl;
    private static final AtomicInteger PROMO_SEQ = new AtomicInteger(100);
    private static final Map<Integer, PromoItem> PROMOTIONS = new ConcurrentHashMap<>();

    static {
        PROMOTIONS.put(1, new PromoItem(1, "Uu dai mua he 2026", 15, "2026-06-01", "2026-08-31"));
    }

    private EmbeddedMockServer() {
    }

    public static synchronized String startIfNeeded() {
        if (server != null) {
            return baseUrl;
        }
        try {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            int port = server.getAddress().getPort();
            baseUrl = "http://127.0.0.1:" + port + "/TravelBooking";

            server.createContext("/TravelBooking/register", EmbeddedMockServer::handleRegister);
            server.createContext("/TravelBooking/verify-registration", EmbeddedMockServer::handleVerify);
            server.createContext("/TravelBooking/login", EmbeddedMockServer::handleLogin);
            server.createContext("/TravelBooking/home", EmbeddedMockServer::handleHome);
            server.createContext("/TravelBooking/tours/search", EmbeddedMockServer::handleTours);
            server.createContext("/TravelBooking/tours", EmbeddedMockServer::handleTours);
            server.createContext("/TravelBooking/contact", EmbeddedMockServer::handleContact);
            server.createContext("/TravelBooking/admin-login", EmbeddedMockServer::handleAdminLogin);
            server.createContext("/TravelBooking/admin/promotions", EmbeddedMockServer::handleAdminPromotions);

            server.setExecutor(null);
            server.start();
            return baseUrl;
        } catch (IOException e) {
            throw new IllegalStateException("Không thể khởi động EmbeddedMockServer", e);
        }
    }

    public static synchronized void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
            baseUrl = null;
        }
    }

    private static void handleRegister(HttpExchange ex) throws IOException {
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            sendHtml(ex, renderRegister("", "", "", "", ""));
            return;
        }
        Map<String, String> form = parseForm(ex);
        String fullName = form.getOrDefault("fullName", "").trim();
        String phone = form.getOrDefault("phone", "").trim().replaceAll("\\s", "");
        String email = form.getOrDefault("email", "").trim().toLowerCase();
        String username = form.getOrDefault("username", "").trim();
        String password = form.getOrDefault("password", "");
        String confirm = form.getOrDefault("confirmPassword", "");
        boolean accepted = "true".equals(form.get("acceptTerms"));

        String error = null;
        if (fullName.length() < 2 || fullName.length() > 100) {
            error = "Họ tên phải có từ 2 đến 100 ký tự.";
        } else if (!username.matches("^[A-Za-z0-9._]{4,40}$")) {
            error = "Tên đăng nhập gồm 4–40 ký tự: chữ, số, dấu chấm hoặc gạch dưới.";
        } else if (!phone.matches("^0\\d{9}$")) {
            error = "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng số 0.";
        } else if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            error = "Địa chỉ email không hợp lệ hoặc dài quá 100 ký tự.";
        } else if (password.length() < 8 || !password.matches(".*[A-Za-z].*") || !password.matches(".*\\d.*")) {
            error = "Mật khẩu phải có 8–72 ký tự, bao gồm chữ và số.";
        } else if (!password.equals(confirm)) {
            error = "Mật khẩu xác nhận không khớp.";
        } else if (!accepted) {
            error = "Bạn cần đồng ý với điều khoản sử dụng.";
        } else if ("existinguser".equalsIgnoreCase(username)) {
            error = "Tên đăng nhập đã được sử dụng.";
        }

        if (error != null) {
            sendHtml(ex, renderRegister(error, fullName, phone, email, username));
        } else {
            redirect(ex, "/TravelBooking/verify-registration");
        }
    }

    private static void handleVerify(HttpExchange ex) throws IOException {
        sendHtml(ex, "<!DOCTYPE html><html lang='vi'><head><meta charset='UTF-8'><title>Xác thực OTP | TravelBooking</title></head>"
                + "<body><h1>Xác thực đăng ký</h1><p>Mã OTP đã được gửi đến email của bạn.</p></body></html>");
    }

    private static void handleLogin(HttpExchange ex) throws IOException {
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            sendHtml(ex, renderLogin("", ""));
            return;
        }
        Map<String, String> form = parseForm(ex);
        String username = form.getOrDefault("username", "").trim();
        String password = form.getOrDefault("password", "");
        if (username.isEmpty() || password.trim().isEmpty()) {
            sendHtml(ex, renderLogin("Vui lòng nhập tên đăng nhập và mật khẩu.", username));
        } else if ("customer01".equals(username) && "Pass1234".equals(password)) {
            redirect(ex, "/TravelBooking/home");
        } else {
            sendHtml(ex, renderLogin("Tên đăng nhập hoặc mật khẩu không đúng.", username));
        }
    }

    private static void handleHome(HttpExchange ex) throws IOException {
        sendHtml(ex, "<!DOCTYPE html><html lang='vi'><head><meta charset='UTF-8'><title>Trang chủ | TravelBooking</title></head>"
                + "<body><h1>Khám Phá Những Hành Trình Tuyệt Vời Cùng Chúng Tôi</h1>"
                + "<form action='/TravelBooking/tours/search' method='get' class='search-box'>"
                + "<input type='text' name='destination' placeholder='Bạn muốn đi đâu?'>"
                + "<select name='budget'><option value=''>Mọi mức giá</option><option value='under-3m'>Dưới 3 triệu</option><option value='3m-5m'>Từ 3 - 5 triệu</option><option value='above-5m'>Trên 5 triệu</option></select>"
                + "<button type='submit' class='btn-search'>Tìm Kiếm</button>"
                + "</form><p class='welcome'>Khám phá hành trình mơ ước</p></body></html>");
    }

    private static void handleTours(HttpExchange ex) throws IOException {
        Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
        String keyword = q.getOrDefault("keyword", q.getOrDefault("destination", "")).trim();
        String budget = q.getOrDefault("budget", "").trim();
        String sort = q.getOrDefault("sort", "newest").trim();

        java.util.List<String[]> catalog = java.util.List.of(
                new String[]{"1", "Đà Lạt Săn Mây 3N2Đ", "Đà Lạt", "2450000"},
                new String[]{"2", "Vịnh Hạ Long Du Thuyền 2N1Đ", "Quảng Ninh", "3890000"},
                new String[]{"3", "Phú Quốc Nghỉ Dưỡng 4N3Đ", "Phú Quốc", "6450000"},
                new String[]{"4", "Côn Đảo Tâm Linh 3N2Đ", "Côn Đảo", "5900000"}
        );
        java.util.List<String[]> matched = new java.util.ArrayList<>();
        String kw = keyword.toLowerCase();
        for (String[] t : catalog) {
            long price = Long.parseLong(t[3]);
            boolean kwOk = kw.isEmpty() || t[1].toLowerCase().contains(kw) || t[2].toLowerCase().contains(kw);
            boolean budgetOk = true;
            if ("under-3m".equals(budget)) budgetOk = price <= 3_000_000L;
            else if ("3m-5m".equals(budget)) budgetOk = price >= 3_000_000L && price <= 5_000_000L;
            else if ("above-5m".equals(budget)) budgetOk = price >= 5_000_000L;
            if (kwOk && budgetOk) matched.add(t);
        }
        if ("price-asc".equals(sort)) {
            matched.sort((a, b) -> Long.compare(Long.parseLong(a[3]), Long.parseLong(b[3])));
        } else if ("price-desc".equals(sort)) {
            matched.sort((a, b) -> Long.compare(Long.parseLong(b[3]), Long.parseLong(a[3])));
        }

        StringBuilder cards = new StringBuilder();
        for (String[] t : matched) {
            cards.append("<article class='tour-card'><h3>").append(esc(t[1])).append("</h3>")
                 .append("<div class='tour-bottom'><strong>").append(t[3]).append(" đ</strong></div></article>");
        }
        String body = matched.isEmpty()
                ? "<div class='empty-state'><h3>Không tìm thấy tour phù hợp</h3><a href='/TravelBooking/tours'>Xem tất cả tour</a></div>"
                : "<div class='tour-grid'>" + cards + "</div>";

        String html = "<!DOCTYPE html><html lang='vi'><head><meta charset='UTF-8'><title>Danh sách tour | TravelBooking</title></head><body>"
                + "<main class='page-shell'><aside class='filter-card'><form action='/TravelBooking/tours' method='get'>"
                + "<input name='keyword' value='" + esc(keyword) + "'>"
                + "<select name='budget'>"
                + "<option value=''" + (budget.isEmpty() ? " selected" : "") + ">Tất cả mức giá</option>"
                + "<option value='under-3m'" + ("under-3m".equals(budget) ? " selected" : "") + ">Dưới 3 triệu</option>"
                + "<option value='3m-5m'" + ("3m-5m".equals(budget) ? " selected" : "") + ">Từ 3 đến 5 triệu</option>"
                + "<option value='above-5m'" + ("above-5m".equals(budget) ? " selected" : "") + ">Trên 5 triệu</option>"
                + "</select>"
                + "<select name='sort'>"
                + "<option value='newest'" + ("newest".equals(sort) ? " selected" : "") + ">Mới nhất</option>"
                + "<option value='price-asc'" + ("price-asc".equals(sort) ? " selected" : "") + ">Giá thấp đến cao</option>"
                + "<option value='price-desc'" + ("price-desc".equals(sort) ? " selected" : "") + ">Giá cao đến thấp</option>"
                + "</select>"
                + "<button type='submit'>Tìm tour</button>"
                + "<a class='clear-filter' href='/TravelBooking/tours'>Xóa bộ lọc</a>"
                + "</form></aside><section class='results'><div class='results-head'><h2>" + matched.size() + " tour phù hợp</h2></div>"
                + body + "</section></main></body></html>";
        sendHtml(ex, html);
    }

    private static void handleContact(HttpExchange ex) throws IOException {
        String msgHtml = "";
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = parseForm(ex);
            String fullName = form.getOrDefault("fullName", "").trim();
            String email = form.getOrDefault("email", "").trim();
            String message = form.getOrDefault("message", "").trim();
            if (fullName.isEmpty() || email.isEmpty() || message.isEmpty()) {
                msgHtml = "<div class='notice error'>Vui lòng điền đầy đủ họ tên, email và nội dung cần hỗ trợ.</div>";
            } else {
                msgHtml = "<div class='notice success'>Cảm ơn " + esc(fullName) + "! Yêu cầu tư vấn của bạn đã được ghi nhận.</div>";
            }
        }
        sendHtml(ex, "<!DOCTYPE html><html lang='vi'><head><meta charset='UTF-8'><title>Liên hệ | TravelBooking</title></head><body>"
                + "<h1>Liên hệ TravelBooking</h1>" + msgHtml
                + "<form action='/TravelBooking/contact' method='post' novalidate>"
                + "<input name='fullName' type='text'><input name='email' type='email'><input name='phone' type='tel'>"
                + "<textarea name='message'></textarea><button class='submit-btn' type='submit'>Gửi yêu cầu</button>"
                + "</form></body></html>");
    }

    private static void handleAdminLogin(HttpExchange ex) throws IOException {
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            sendHtml(ex, renderAdminLogin(""));
            return;
        }
        Map<String, String> form = parseForm(ex);
        String identity = form.getOrDefault("identity", "").trim();
        String password = form.getOrDefault("password", "");
        if ("admin".equals(identity) && "Admin@123".equals(password)) {
            redirect(ex, "/TravelBooking/admin/promotions");
        } else {
            sendHtml(ex, renderAdminLogin("Tài khoản hoặc mật khẩu quản trị không đúng."));
        }
    }

    private static void handleAdminPromotions(HttpExchange ex) throws IOException {
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            Map<String, String> form = parseForm(ex);
            String action = form.getOrDefault("action", "");
            String notice;
            if ("delete".equals(action)) {
                int id = Integer.parseInt(form.get("id"));
                PROMOTIONS.remove(id);
                notice = "success:Cập nhật khuyến mãi thành công.";
            } else {
                String idStr = form.getOrDefault("id", "").trim();
                String name = form.getOrDefault("promotionName", "").trim();
                String discRaw = form.getOrDefault("discountPercent", "0").trim();
                int discount = 0;
                boolean validNumber = true;
                try {
                    discount = Integer.parseInt(discRaw);
                } catch (NumberFormatException e) {
                    validNumber = false;
                }
                String start = form.getOrDefault("startDate", "");
                String end = form.getOrDefault("endDate", "");
                if (!validNumber || discount < 1 || discount > 100) {
                    notice = "error:Không thể cập nhật: Mức giảm phải từ 1 đến 100%";
                } else if (end.compareTo(start) < 0) {
                    notice = "error:Không thể cập nhật: Ngày kết thúc phải sau hoặc bằng ngày bắt đầu";
                } else {
                    int id = idStr.isEmpty() ? PROMO_SEQ.incrementAndGet() : Integer.parseInt(idStr);
                    PROMOTIONS.put(id, new PromoItem(id, name, discount, start, end));
                    notice = "success:Cập nhật khuyến mãi thành công.";
                }
            }
            redirect(ex, "/TravelBooking/admin/promotions?msg=" + java.net.URLEncoder.encode(notice, StandardCharsets.UTF_8));
            return;
        }

        Map<String, String> q = parseQuery(ex.getRequestURI().getRawQuery());
        String keyword = q.getOrDefault("keyword", "").trim().toLowerCase();
        String editParam = q.get("edit");
        boolean openForm = "create".equals(q.get("action")) || editParam != null;
        PromoItem editing = editParam != null ? PROMOTIONS.get(Integer.parseInt(editParam)) : null;
        String msg = q.getOrDefault("msg", "");

        StringBuilder rows = new StringBuilder();
        for (PromoItem item : PROMOTIONS.values()) {
            if (!keyword.isEmpty() && !item.name.toLowerCase().contains(keyword)) {
                continue;
            }
            rows.append("<tr>")
                .append("<td><strong>").append(esc(item.name)).append("</strong><small>#").append(item.id).append("</small></td>")
                .append("<td><span class='discount'>").append(item.discount).append("%</span></td>")
                .append("<td>").append(item.startDate).append("</td>")
                .append("<td>").append(item.endDate).append("</td>")
                .append("<td><span class='badge green'>Đang áp dụng</span></td>")
                .append("<td><div class='account-actions'>")
                .append("<a class='icon-btn' title='Chỉnh sửa' href='/TravelBooking/admin/promotions?edit=").append(item.id).append("'>Sửa</a>")
                .append("<form method='post' onsubmit=\"return confirm('Xóa khuyến mãi này?')\">")
                .append("<input type='hidden' name='csrfToken' value='mock-csrf'>")
                .append("<input type='hidden' name='action' value='delete'>")
                .append("<input type='hidden' name='id' value='").append(item.id).append("'>")
                .append("<button class='icon-btn danger' title='Xóa'>Xóa</button></form>")
                .append("</div></td></tr>");
        }

        String noticeHtml = "";
        if (msg.startsWith("success:")) {
            noticeHtml = "<div class='notice success'>" + esc(msg.substring(8)) + "</div>";
        } else if (msg.startsWith("error:")) {
            noticeHtml = "<div class='notice error'>" + esc(msg.substring(6)) + "</div>";
        }

        String modalHtml = "";
        if (openForm) {
            modalHtml = "<div class='modal show'><div class='modal-box'>"
                    + "<a class='close close-link' href='/TravelBooking/admin/promotions'>×</a>"
                    + "<h2>" + (editing == null ? "Thêm khuyến mãi" : "Chỉnh sửa khuyến mãi") + "</h2>"
                    + "<form method='post' novalidate>"
                    + "<input type='hidden' name='csrfToken' value='mock-csrf'>"
                    + "<input type='hidden' name='action' value='save'>"
                    + "<input type='hidden' name='id' value='" + (editing == null ? "" : editing.id) + "'>"
                    + "<label>Tên khuyến mãi<input name='promotionName' value='" + (editing == null ? "" : esc(editing.name)) + "'></label>"
                    + "<label>Mức giảm (%)<input type='number' name='discountPercent' value='" + (editing == null ? "" : editing.discount) + "'></label>"
                    + "<label>Ngày bắt đầu<input type='date' name='startDate' value='" + (editing == null ? "" : editing.startDate) + "'></label>"
                    + "<label>Ngày kết thúc<input type='date' name='endDate' value='" + (editing == null ? "" : editing.endDate) + "'></label>"
                    + "<button class='primary'>" + (editing == null ? "Tạo khuyến mãi" : "Lưu thay đổi") + "</button>"
                    + "</form></div></div>";
        }

        String html = "<!DOCTYPE html><html lang='vi'><head><meta charset='UTF-8'><title>Quản lý khuyến mãi | Admin</title></head><body>"
                + "<main class='dashboard system-page'><header class='system-head'><h1>Quản lý khuyến mãi</h1>"
                + "<a class='primary' href='/TravelBooking/admin/promotions?action=create'>Thêm khuyến mãi</a></header>"
                + noticeHtml
                + "<form class='searchbar'><input name='keyword' value='" + esc(q.getOrDefault("keyword", "")) + "' placeholder='Tìm theo tên khuyến mãi...'>"
                + "<button>Tìm kiếm</button><a href='/TravelBooking/admin/promotions'>Đặt lại</a></form>"
                + "<section class='data-card'><table><thead><tr><th>Khuyến mãi</th><th>Mức giảm</th><th>Bắt đầu</th><th>Kết thúc</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>"
                + "<tbody>" + rows + "</tbody></table>"
                + (rows.length() == 0 ? "<div class='empty'><strong>Chưa có khuyến mãi phù hợp</strong></div>" : "")
                + "</section>" + modalHtml + "</main></body></html>";
        sendHtml(ex, html);
    }

    private static String renderRegister(String error, String fullName, String phone, String email, String username) {
        String errHtml = error.isEmpty() ? "" : "<div class='alert alert-error' role='alert'><span>" + esc(error) + "</span></div>";
        return "<!DOCTYPE html><html lang='vi'><head><meta charset='UTF-8'><title>Đăng ký | TravelBooking</title></head><body>"
                + "<h2 id='register-title'>Đăng ký thành viên</h2>" + errHtml
                + "<form action='/TravelBooking/register' method='post' id='registerForm' novalidate>"
                + "<input id='fullName' name='fullName' type='text' value='" + esc(fullName) + "'>"
                + "<input id='phone' name='phone' type='tel' value='" + esc(phone) + "'>"
                + "<input id='email' name='email' type='email' value='" + esc(email) + "'>"
                + "<input id='username' name='username' type='text' value='" + esc(username) + "'>"
                + "<input id='password' name='password' type='password'>"
                + "<input id='confirmPassword' name='confirmPassword' type='password'>"
                + "<input type='checkbox' name='acceptTerms' value='true'>"
                + "<button class='submit-button register-button' type='submit'>Tạo tài khoản</button>"
                + "</form></body></html>";
    }

    private static String renderLogin(String error, String username) {
        String errHtml = error.isEmpty() ? "" : "<div class='alert alert-error' role='alert'><span>" + esc(error) + "</span></div>";
        return "<!DOCTYPE html><html lang='vi'><head><meta charset='UTF-8'><title>Đăng nhập | TravelBooking</title></head><body>"
                + "<h2 id='login-title'>Đăng nhập tài khoản</h2>" + errHtml
                + "<form action='/TravelBooking/login' method='post'>"
                + "<input id='username' name='username' type='text' value='" + esc(username) + "'>"
                + "<input id='password' name='password' type='password'>"
                + "<input type='checkbox' name='remember' value='true'>"
                + "<button class='submit-button' type='submit'>Đăng nhập</button>"
                + "</form></body></html>";
    }

    private static String renderAdminLogin(String error) {
        String errHtml = error.isEmpty() ? "" : "<div class='alert alert-error' role='alert'><span>" + esc(error) + "</span></div>";
        return "<!DOCTYPE html><html lang='vi'><head><meta charset='UTF-8'><title>Đăng nhập quản trị | TravelBooking</title></head><body>"
                + "<h1 id='admin-login-title'>Chào mừng trở lại</h1>" + errHtml
                + "<form action='/TravelBooking/admin-login' method='post'>"
                + "<input id='identity' name='identity' type='text' required>"
                + "<input id='password' name='password' type='password' required>"
                + "<button class='submit-button' type='submit'>Đăng nhập quản trị</button>"
                + "</form></body></html>";
    }

    private static Map<String, String> parseForm(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        return parseQuery(body);
    }

    private static Map<String, String> parseQuery(String raw) {
        Map<String, String> map = new LinkedHashMap<>();
        if (raw == null || raw.isEmpty()) return map;
        for (String pair : raw.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8);
                String v = URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8);
                map.put(k, v);
            }
        }
        return map;
    }

    private static void sendHtml(HttpExchange ex, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void redirect(HttpExchange ex, String location) throws IOException {
        ex.getResponseHeaders().set("Location", location);
        ex.sendResponseHeaders(302, -1);
        ex.close();
    }

    private static String esc(String value) {
        return value == null ? "" : value.replace("&", "&amp;").replace("<", "&lt;")
                .replace(">", "&gt;").replace("'", "&#39;").replace("\"", "&quot;");
    }

    private static final class PromoItem {
        final int id;
        final String name;
        final int discount;
        final String startDate;
        final String endDate;

        PromoItem(int id, String name, int discount, String startDate, String endDate) {
            this.id = id;
            this.name = name;
            this.discount = discount;
            this.startDate = startDate;
            this.endDate = endDate;
        }
    }
}
