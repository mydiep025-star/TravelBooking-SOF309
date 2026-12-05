package com.TravelBooking.servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.TravelBooking.dao.AccountDAO;
import com.TravelBooking.dao.AccountDAOImpl;
import com.TravelBooking.entity.Account;
import com.TravelBooking.utils.CookieUtil;
import com.TravelBooking.utils.PasswordUtil;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String LOGIN_VIEW = "/WEB-INF/views/auth/login.jsp";
    private final AccountDAO accountDAO = new AccountDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }

        String username = CookieUtil.getCookieValue(request, "rememberUser");
        if (username != null && !username.trim().isEmpty()) {
            request.setAttribute("username", username);
            request.setAttribute("remembered", true);
        }
        if ("success".equals(request.getParameter("reset"))) {
            request.setAttribute("successMessage",
                    "Đổi mật khẩu thành công. Bạn có thể đăng nhập bằng mật khẩu mới.");
        }
        if ("success".equals(request.getParameter("logout"))) {
            request.setAttribute("successMessage",
                    "Bạn đã đăng xuất khỏi tài khoản an toàn.");
        }
        if ("success".equals(request.getParameter("registered"))) {
            request.setAttribute("successMessage",
                    "Đăng ký thành công. Hãy đăng nhập để bắt đầu hành trình.");
        }
        if ("sent".equals(request.getParameter("googleVerification"))) {
            request.setAttribute("successMessage",
                    "Đã gửi liên kết xác nhận tới Gmail. Vui lòng kiểm tra hộp thư và spam.");
        }
        if ("invalid".equals(request.getParameter("googleVerification"))) {
            request.setAttribute("error",
                    "Liên kết xác nhận không hợp lệ hoặc đã hết hạn. Hãy đăng nhập Google lại để nhận liên kết mới.");
        }
        request.getRequestDispatcher(LOGIN_VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        boolean remember = "true".equals(request.getParameter("remember"));
        username = username == null ? "" : username.trim();

        if (username.isEmpty() || password == null || password.trim().isEmpty()) {
            showError(request, response, "Vui lòng nhập tên đăng nhập và mật khẩu.", username);
            return;
        }

        Account account = accountDAO.login(username, password);
        if (account == null) {
            showError(request, response, "Tên đăng nhập hoặc mật khẩu không đúng.", username);
            return;
        }
        if (!PasswordUtil.isHashed(account.getPassword())) {
            account.setPassword(PasswordUtil.hash(password));
            account = accountDAO.update(account);
        }

        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) oldSession.invalidate();
        request.getSession(true).setAttribute("user", account);

        if (remember) {
            Cookie cookie = new Cookie("rememberUser", username);
            cookie.setMaxAge(7 * 24 * 60 * 60);
            cookie.setPath(request.getContextPath().isEmpty() ? "/" : request.getContextPath());
            cookie.setHttpOnly(true);
            response.addCookie(cookie);
        } else {
            CookieUtil.removeCookie(response, "rememberUser");
        }

        response.sendRedirect(request.getContextPath() + "/home");
    }

    private void showError(HttpServletRequest request, HttpServletResponse response,
                           String error, String username) throws ServletException, IOException {
        request.setAttribute("error", error);
        request.setAttribute("username", username);
        request.getRequestDispatcher(LOGIN_VIEW).forward(request, response);
    }
}
