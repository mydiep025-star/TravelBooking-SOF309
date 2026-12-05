package com.TravelBooking.admin.servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.TravelBooking.dao.AccountDAO;
import com.TravelBooking.dao.AccountDAOImpl;
import com.TravelBooking.entity.Account;
import com.TravelBooking.utils.PasswordUtil;

@WebServlet("/admin-login")
public class AdminLoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/admin/login.jsp";
    private final AccountDAO accountDAO = new AccountDAOImpl();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && isAdmin(session.getAttribute("user"))) {
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
            return;
        }
        if ("success".equals(request.getParameter("logout"))) {
            request.setAttribute("successMessage",
                    "Quản trị viên đã đăng xuất an toàn.");
        }
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String identity = value(request.getParameter("identity"));
        String password = request.getParameter("password");
        request.setAttribute("identity", identity);

        if (identity.isBlank() || password == null || password.isBlank()) {
            showError(request, response,
                    "Vui lòng nhập tài khoản và mật khẩu quản trị.");
            return;
        }

        Account account = accountDAO.login(identity, password);
        if (account == null || !isAdmin(account)) {
            showError(request, response,
                    "Tài khoản hoặc mật khẩu quản trị không đúng.");
            return;
        }

        if (!PasswordUtil.isHashed(account.getPassword())) {
            account.setPassword(PasswordUtil.hash(password));
            account = accountDAO.update(account);
        }

        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession newSession = request.getSession(true);
        newSession.setAttribute("user", account);
        newSession.setMaxInactiveInterval(30 * 60);
        response.sendRedirect(request.getContextPath() + "/admin/dashboard");
    }

    private static boolean isAdmin(Object value) {
        if (!(value instanceof Account)) {
            return false;
        }
        Account account = (Account) value;
        return account.getRole() != null
                && "Admin".equalsIgnoreCase(account.getRole().getRoleName());
    }

    private static String value(String value) {
        return value == null ? "" : value.trim();
    }

    private void showError(HttpServletRequest request,
                           HttpServletResponse response, String message)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", message);
        request.getRequestDispatcher(VIEW).forward(request, response);
    }
}
