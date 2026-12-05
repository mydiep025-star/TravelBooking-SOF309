package com.TravelBooking.servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.TravelBooking.dao.AccountDAO;
import com.TravelBooking.dao.AccountDAOImpl;
import com.TravelBooking.utils.MailService;
import com.TravelBooking.utils.PasswordUtil;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/auth/register.jsp";
    private final AccountDAO accountDAO = new AccountDAOImpl();
    private final MailService mailService = new MailService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            response.sendRedirect(request.getContextPath() + "/home");
            return;
        }
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String fullName = value(request, "fullName");
        String username = value(request, "username");
        String phone = value(request, "phone").replaceAll("\\s", "");
        String email = value(request, "email").toLowerCase();
        String password = request.getParameter("password");
        String confirmation = request.getParameter("confirmPassword");
        boolean acceptedTerms = "true".equals(request.getParameter("acceptTerms"));

        preserveInput(request, fullName, username, phone, email);
        String validationError = validate(fullName, username, phone, email,
                password, confirmation, acceptedTerms);
        if (validationError != null) {
            showError(request, response, validationError);
            return;
        }
        if (accountDAO.findByUsername(username) != null) {
            showError(request, response, "Tên đăng nhập đã được sử dụng.");
            return;
        }
        if (accountDAO.findByEmail(email) != null) {
            showError(request, response, "Email đã được đăng ký.");
            return;
        }

        try {
            String otp = RegistrationChallenge.generateOtp();
            RegistrationChallenge challenge = RegistrationChallenge.create(
                    fullName, username, phone, email, PasswordUtil.hash(password), otp);
            mailService.sendRegistrationOtp(email, fullName, otp);
            HttpSession session = request.getSession(true);
            session.setAttribute(RegistrationChallenge.SESSION_KEY, challenge);
            response.sendRedirect(request.getContextPath() + "/verify-registration");
        } catch (Exception e) {
            getServletContext().log("Could not send registration OTP", e);
            showError(request, response,
                    "Không thể gửi mã OTP. Vui lòng kiểm tra cấu hình email và thử lại.");
        }
    }

    private static String validate(String fullName, String username, String phone,
                                   String email, String password,
                                   String confirmation, boolean acceptedTerms) {
        if (fullName.length() < 2 || fullName.length() > 100) {
            return "Họ tên phải có từ 2 đến 100 ký tự.";
        }
        if (!username.matches("^[A-Za-z0-9._]{4,40}$")) {
            return "Tên đăng nhập gồm 4–40 ký tự: chữ, số, dấu chấm hoặc gạch dưới.";
        }
        if (!phone.matches("^0\\d{9}$")) {
            return "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng số 0.";
        }
        if (email.length() > 100
                || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            return "Địa chỉ email không hợp lệ hoặc dài quá 100 ký tự.";
        }
        if (password == null || password.length() < 8 || password.length() > 72
                || !password.matches(".*[A-Za-z].*")
                || !password.matches(".*\\d.*")) {
            return "Mật khẩu phải có 8–72 ký tự, bao gồm chữ và số.";
        }
        if (!password.equals(confirmation)) {
            return "Mật khẩu xác nhận không khớp.";
        }
        if (!acceptedTerms) {
            return "Bạn cần đồng ý với điều khoản sử dụng.";
        }
        return null;
    }

    private static String value(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.trim();
    }

    private static void preserveInput(HttpServletRequest request, String fullName,
                                      String username, String phone, String email) {
        request.setAttribute("fullName", fullName);
        request.setAttribute("username", username);
        request.setAttribute("phone", phone);
        request.setAttribute("email", email);
    }

    private void showError(HttpServletRequest request, HttpServletResponse response,
                           String error) throws ServletException, IOException {
        request.setAttribute("errorMessage", error);
        request.getRequestDispatcher(VIEW).forward(request, response);
    }
}
