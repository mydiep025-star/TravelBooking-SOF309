package com.TravelBooking.servlet;

import java.io.IOException;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.TravelBooking.dao.AccountDAO;
import com.TravelBooking.dao.AccountDAOImpl;
import com.TravelBooking.entity.Account;
import com.TravelBooking.entity.Customer;
import com.TravelBooking.entity.Role;
import com.TravelBooking.utils.JpaUtil;
import com.TravelBooking.utils.MailService;

@WebServlet("/verify-registration")
public class RegistrationVerificationServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/auth/verify-registration.jsp";
    private final AccountDAO accountDAO = new AccountDAOImpl();
    private final MailService mailService = new MailService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RegistrationChallenge challenge = challenge(request.getSession(false));
        if (challenge == null) {
            response.sendRedirect(request.getContextPath() + "/register");
            return;
        }
        if (challenge.isExpired()) {
            request.setAttribute("errorMessage", "Mã OTP đã hết hạn. Hãy gửi lại mã mới.");
        }
        show(request, response, challenge);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        RegistrationChallenge challenge = challenge(session);
        if (challenge == null) {
            response.sendRedirect(request.getContextPath() + "/register");
            return;
        }
        if ("resend".equals(request.getParameter("action"))) {
            resend(request, response, challenge);
            return;
        }
        verify(request, response, challenge);
    }

    private void verify(HttpServletRequest request, HttpServletResponse response,
            RegistrationChallenge challenge) throws ServletException, IOException {
        String otp = digits(request.getParameter("otp"));
        if (challenge.isExpired()) {
            request.setAttribute("errorMessage", "Mã OTP đã hết hạn. Hãy gửi lại mã mới.");
            show(request, response, challenge);
            return;
        }
        if (challenge.attempts >= RegistrationChallenge.MAX_ATTEMPTS) {
            request.getSession().removeAttribute(RegistrationChallenge.SESSION_KEY);
            response.sendRedirect(request.getContextPath() + "/register");
            return;
        }
        if (otp.length() != 6 || !challenge.matches(otp)) {
            challenge.attempts++;
            int remaining = RegistrationChallenge.MAX_ATTEMPTS - challenge.attempts;
            request.setAttribute("errorMessage", remaining > 0
                    ? "Mã OTP không đúng. Bạn còn " + remaining + " lần thử."
                    : "Bạn đã nhập sai quá nhiều lần. Vui lòng đăng ký lại.");
            if (remaining == 0) {
                request.getSession().removeAttribute(RegistrationChallenge.SESSION_KEY);
            }
            show(request, response, challenge);
            return;
        }
        if (accountDAO.findByUsername(challenge.username) != null
                || accountDAO.findByEmail(challenge.email) != null) {
            request.getSession().removeAttribute(RegistrationChallenge.SESSION_KEY);
            request.setAttribute("errorMessage", "Tên đăng nhập hoặc email đã được sử dụng.");
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp")
                    .forward(request, response);
            return;
        }
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Role role = em.createQuery(
                    "SELECT r FROM Role r WHERE LOWER(r.roleName)='customer'", Role.class)
                    .getResultStream().findFirst().orElse(null);
            if (role == null) {
                role = Role.builder().roleName("Customer").build();
                em.persist(role);
            }
            Account account = Account.builder().username(challenge.username)
                    .password(challenge.passwordHash).email(challenge.email)
                    .status(true).role(role).build();
            em.persist(account);
            em.persist(Customer.builder().fullName(challenge.fullName)
                    .phone(challenge.phone).account(account).build());
            tx.commit();
            request.getSession().removeAttribute(RegistrationChallenge.SESSION_KEY);
            response.sendRedirect(request.getContextPath() + "/login?registered=success");
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            getServletContext().log("Could not complete verified registration", e);
            request.setAttribute("errorMessage", "Không thể tạo tài khoản. Vui lòng thử lại.");
            show(request, response, challenge);
        } finally {
            em.close();
        }
    }

    private void resend(HttpServletRequest request, HttpServletResponse response,
            RegistrationChallenge challenge) throws ServletException, IOException {
        try {
            String otp = RegistrationChallenge.generateOtp();
            mailService.sendRegistrationOtp(challenge.email, challenge.fullName, otp);
            challenge.renew(otp);
            request.setAttribute("successMessage", "Mã OTP mới đã được gửi tới email của bạn.");
        } catch (Exception e) {
            getServletContext().log("Could not resend registration OTP", e);
            request.setAttribute("errorMessage", "Không thể gửi lại OTP. Vui lòng thử lại sau.");
        }
        show(request, response, challenge);
    }

    private void show(HttpServletRequest request, HttpServletResponse response,
            RegistrationChallenge challenge) throws ServletException, IOException {
        request.setAttribute("maskedEmail", mask(challenge.email));
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    private static RegistrationChallenge challenge(HttpSession session) {
        Object value = session == null ? null
                : session.getAttribute(RegistrationChallenge.SESSION_KEY);
        return value instanceof RegistrationChallenge ? (RegistrationChallenge) value : null;
    }

    private static String digits(String value) {
        return value == null ? "" : value.replaceAll("\\D", "");
    }

    private static String mask(String email) {
        int at = email.indexOf('@');
        if (at < 2) return "***" + email.substring(Math.max(0, at));
        return email.substring(0, 2) + "***" + email.substring(at);
    }
}
