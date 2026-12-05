package com.TravelBooking.servlet;

import java.io.IOException;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.TravelBooking.dao.AccountDAO;
import com.TravelBooking.dao.AccountDAOImpl;
import com.TravelBooking.entity.Account;
import com.TravelBooking.utils.MailService;
import com.TravelBooking.utils.PasswordUtil;

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/auth/forgot-password.jsp";
    private static final String CHALLENGE_KEY = "passwordResetChallenge";
    private static final long OTP_VALID_SECONDS = 10 * 60;
    private static final long RESEND_WAIT_SECONDS = 60;
    private static final int MAX_ATTEMPTS = 5;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountDAO accountDAO = new AccountDAOImpl();
    private final MailService mailService = new MailService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        PasswordResetChallenge challenge = getChallenge(request.getSession(false));
        if (challenge != null && !challenge.isExpired()) {
            request.setAttribute("otpStep", true);
            request.setAttribute("maskedEmail", maskEmail(challenge.email));
        } else if (challenge != null) {
            request.getSession(false).removeAttribute(CHALLENGE_KEY);
        }
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        if ("send-otp".equals(action)) {
            sendOtp(request, response);
        } else if ("reset-password".equals(action)) {
            resetPassword(request, response);
        } else if ("start-over".equals(action)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.removeAttribute(CHALLENGE_KEY);
            }
            response.sendRedirect(request.getContextPath() + "/forgot-password");
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private void sendOtp(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = normalizeEmail(request.getParameter("email"));
        request.setAttribute("email", email);
        if (!isValidEmail(email)) {
            showError(request, response, "Vui lòng nhập địa chỉ email hợp lệ.", false);
            return;
        }

        HttpSession session = request.getSession(true);
        PasswordResetChallenge oldChallenge = getChallenge(session);
        if (oldChallenge != null && oldChallenge.email.equalsIgnoreCase(email)
                && oldChallenge.secondsUntilResend() > 0) {
            request.setAttribute("maskedEmail", maskEmail(email));
            request.setAttribute("resendSeconds", oldChallenge.secondsUntilResend());
            showError(request, response,
                    "Vui lòng chờ trước khi yêu cầu gửi mã mới.", true);
            return;
        }

        if (!mailService.isConfigured()) {
            showError(request, response,
                    "Hệ thống gửi email chưa được cấu hình. Vui lòng liên hệ quản trị viên.",
                    false);
            return;
        }

        Account account = accountDAO.findByEmail(email);
        String otp = String.format("%06d", RANDOM.nextInt(1_000_000));
        PasswordResetChallenge challenge = PasswordResetChallenge.create(
                email, account == null ? null : account.getAccountID(), otp);
        session.setAttribute(CHALLENGE_KEY, challenge);
        session.setMaxInactiveInterval((int) OTP_VALID_SECONDS);

        try {
            if (account != null) {
                mailService.sendPasswordResetOtp(email, otp);
            }
        } catch (Exception e) {
            session.removeAttribute(CHALLENGE_KEY);
            getServletContext().log("Could not send password reset email", e);
            showError(request, response,
                    "Không thể gửi email lúc này. Vui lòng thử lại sau.", false);
            return;
        }

        request.setAttribute("otpStep", true);
        request.setAttribute("maskedEmail", maskEmail(email));
        request.setAttribute("resendSeconds", RESEND_WAIT_SECONDS);
        request.setAttribute("successMessage",
                "Nếu email đã đăng ký, mã OTP đã được gửi. Vui lòng kiểm tra cả thư mục spam.");
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    private void resetPassword(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        PasswordResetChallenge challenge = getChallenge(session);
        if (challenge == null || challenge.isExpired()) {
            if (session != null) {
                session.removeAttribute(CHALLENGE_KEY);
            }
            showError(request, response,
                    "Mã OTP đã hết hạn. Vui lòng yêu cầu mã mới.", false);
            return;
        }

        request.setAttribute("maskedEmail", maskEmail(challenge.email));
        String otp = digitsOnly(request.getParameter("otp"));
        String password = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (challenge.attempts >= MAX_ATTEMPTS) {
            session.removeAttribute(CHALLENGE_KEY);
            showError(request, response,
                    "Bạn đã nhập sai quá nhiều lần. Vui lòng yêu cầu mã mới.", false);
            return;
        }
        if (otp.length() != 6) {
            showError(request, response, "Mã OTP phải gồm đúng 6 chữ số.", true);
            return;
        }
        if (!challenge.matches(otp)) {
            challenge.attempts++;
            if (challenge.attempts >= MAX_ATTEMPTS) {
                session.removeAttribute(CHALLENGE_KEY);
                showError(request, response,
                        "Bạn đã nhập sai quá nhiều lần. Vui lòng yêu cầu mã mới.", false);
            } else {
                showError(request, response,
                        "Mã OTP không đúng. Bạn còn "
                                + (MAX_ATTEMPTS - challenge.attempts) + " lần thử.",
                        true);
            }
            return;
        }
        if (password == null || password.length() < 6 || password.length() > 72) {
            showError(request, response,
                    "Mật khẩu phải có từ 6 đến 72 ký tự.", true);
            return;
        }
        if (!password.equals(confirmPassword)) {
            showError(request, response,
                    "Mật khẩu xác nhận không khớp.", true);
            return;
        }
        if (challenge.accountId == null) {
            session.removeAttribute(CHALLENGE_KEY);
            showError(request, response,
                    "Không thể xác minh yêu cầu. Vui lòng thử lại.", false);
            return;
        }

        Account account = accountDAO.findById(challenge.accountId);
        account.setPassword(PasswordUtil.hash(password));
        accountDAO.update(account);
        session.removeAttribute(CHALLENGE_KEY);
        response.sendRedirect(request.getContextPath() + "/login?reset=success");
    }

    private void showError(HttpServletRequest request, HttpServletResponse response,
                           String message, boolean otpStep)
            throws ServletException, IOException {
        request.setAttribute("errorMessage", message);
        request.setAttribute("otpStep", otpStep);
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    private static PasswordResetChallenge getChallenge(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object challenge = session.getAttribute(CHALLENGE_KEY);
        return challenge instanceof PasswordResetChallenge
                ? (PasswordResetChallenge) challenge : null;
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private static boolean isValidEmail(String email) {
        return email.length() <= 254
                && email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    private static String digitsOnly(String value) {
        return value == null ? "" : value.replaceAll("\\D", "");
    }

    private static String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 1) {
            return "***" + email.substring(Math.max(0, at));
        }
        return email.substring(0, 2) + "***" + email.substring(at);
    }

    private static final class PasswordResetChallenge implements Serializable {
        private static final long serialVersionUID = 1L;
        private String email;
        private Integer accountId;
        private byte[] salt;
        private byte[] otpHash;
        private long createdAt;
        private int attempts;

        static PasswordResetChallenge create(
                String email, Integer accountId, String otp) {
            PasswordResetChallenge challenge = new PasswordResetChallenge();
            challenge.email = email;
            challenge.accountId = accountId;
            challenge.salt = new byte[24];
            RANDOM.nextBytes(challenge.salt);
            challenge.otpHash = hash(challenge.salt, otp);
            challenge.createdAt = Instant.now().getEpochSecond();
            return challenge;
        }

        boolean matches(String otp) {
            return MessageDigest.isEqual(otpHash, hash(salt, otp));
        }

        boolean isExpired() {
            return Instant.now().getEpochSecond() - createdAt > OTP_VALID_SECONDS;
        }

        long secondsUntilResend() {
            return Math.max(0,
                    RESEND_WAIT_SECONDS
                            - (Instant.now().getEpochSecond() - createdAt));
        }

        private static byte[] hash(byte[] salt, String otp) {
            try {
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                digest.update(salt);
                return digest.digest(otp.getBytes(StandardCharsets.UTF_8));
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException(e);
            }
        }
    }
}
