package com.TravelBooking.servlet;

import com.TravelBooking.dao.AccountDAOImpl;
import com.TravelBooking.entity.Account;
import com.TravelBooking.entity.Customer;
import com.TravelBooking.entity.Role;
import com.TravelBooking.utils.JpaUtil;
import com.TravelBooking.utils.MailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.TypedQuery;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("Unit Test - RegistrationVerificationServlet (OTP)")
class RegistrationVerificationServletTest {

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher verifyDispatcher;
    private RequestDispatcher registerDispatcher;
    private ServletConfig servletConfig;
    private EntityManager em;
    private EntityTransaction tx;

    @BeforeEach
    void setUp() {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        verifyDispatcher = mock(RequestDispatcher.class);
        registerDispatcher = mock(RequestDispatcher.class);
        servletConfig = mock(ServletConfig.class);
        em = mock(EntityManager.class);
        tx = mock(EntityTransaction.class);

        ServletContext context = mock(ServletContext.class);
        when(servletConfig.getServletContext()).thenReturn(context);
        when(request.getContextPath()).thenReturn("/TravelBooking");
        when(request.getRequestDispatcher("/WEB-INF/views/auth/verify-registration.jsp")).thenReturn(verifyDispatcher);
        when(request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp")).thenReturn(registerDispatcher);
        when(em.getTransaction()).thenReturn(tx);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_OTP_01: doGet chưa có RegistrationChallenge sẽ redirect về /register")
    void shouldRedirectToRegisterWhenNoChallengeInSession() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class);
             MockedConstruction<MailService> ignoredMail = mockConstruction(MailService.class)) {
            RegistrationVerificationServlet servlet = new RegistrationVerificationServlet();
            servlet.init(servletConfig);
            servlet.doGet(request, response);
        }

        verify(response).sendRedirect("/TravelBooking/register");
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_OTP_02: doGet có challenge hợp lệ hiển thị email đã che và trang nhập OTP")
    void shouldShowMaskedEmailWhenChallengeExists() throws Exception {
        RegistrationChallenge challenge = RegistrationChallenge.create(
                "Nguyen An", "nguyenvana", "0909123456", "an.nguyen@example.com", "hashed", "123456");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute(RegistrationChallenge.SESSION_KEY)).thenReturn(challenge);

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class);
             MockedConstruction<MailService> ignoredMail = mockConstruction(MailService.class)) {
            RegistrationVerificationServlet servlet = new RegistrationVerificationServlet();
            servlet.init(servletConfig);
            servlet.doGet(request, response);
        }

        verify(request).setAttribute("maskedEmail", "an***@example.com");
        verify(verifyDispatcher).forward(request, response);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_OTP_03: doPost nhập đúng OTP 6 số tạo Account + Customer và redirect /login?registered=success")
    void shouldCreateAccountAndCustomerOnValidOtp() throws Exception {
        RegistrationChallenge challenge = RegistrationChallenge.create(
                "Nguyen An", "nguyenvana", "0909123456", "an@example.com", "hashedPwd", "654321");
        when(request.getSession(false)).thenReturn(session);
        when(request.getSession()).thenReturn(session);
        when(session.getAttribute(RegistrationChallenge.SESSION_KEY)).thenReturn(challenge);
        when(request.getParameter("otp")).thenReturn("654321");

        Role customerRole = Role.builder().roleID(2).roleName("Customer").build();
        @SuppressWarnings("unchecked")
        TypedQuery<Role> roleQuery = mock(TypedQuery.class);
        when(em.createQuery(contains("FROM Role r"), eq(Role.class))).thenReturn(roleQuery);
        when(roleQuery.getResultStream()).thenReturn(Stream.of(customerRole));

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class,
                (dao, ctx) -> {
                    when(dao.findByUsername("nguyenvana")).thenReturn(null);
                    when(dao.findByEmail("an@example.com")).thenReturn(null);
                });
             MockedConstruction<MailService> ignoredMail = mockConstruction(MailService.class);
             MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            RegistrationVerificationServlet servlet = new RegistrationVerificationServlet();
            servlet.init(servletConfig);
            servlet.doPost(request, response);
        }

        verify(em).persist(any(Account.class));
        verify(em).persist(any(Customer.class));
        verify(tx).commit();
        verify(session).removeAttribute(RegistrationChallenge.SESSION_KEY);
        verify(response).sendRedirect("/TravelBooking/login?registered=success");
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_OTP_04: doPost nhập sai OTP giảm số lần thử còn lại")
    void shouldDecrementAttemptsOnWrongOtp() throws Exception {
        RegistrationChallenge challenge = RegistrationChallenge.create(
                "Nguyen An", "nguyenvana", "0909123456", "an@example.com", "hashedPwd", "654321");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute(RegistrationChallenge.SESSION_KEY)).thenReturn(challenge);
        when(request.getParameter("otp")).thenReturn("111111");

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class);
             MockedConstruction<MailService> ignoredMail = mockConstruction(MailService.class)) {
            RegistrationVerificationServlet servlet = new RegistrationVerificationServlet();
            servlet.init(servletConfig);
            servlet.doPost(request, response);
        }

        assertEquals(1, challenge.attempts);
        verify(request).setAttribute(eq("errorMessage"), contains("còn 4 lần thử"));
        verify(verifyDispatcher).forward(request, response);
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_OTP_05: doPost vượt quá 5 lần sai OTP xóa challenge khỏi session")
    void shouldClearChallengeAfterMaxOtpAttempts() throws Exception {
        RegistrationChallenge challenge = RegistrationChallenge.create(
                "Nguyen An", "nguyenvana", "0909123456", "an@example.com", "hashedPwd", "654321");
        challenge.attempts = 4;
        when(request.getSession(false)).thenReturn(session);
        when(request.getSession()).thenReturn(session);
        when(session.getAttribute(RegistrationChallenge.SESSION_KEY)).thenReturn(challenge);
        when(request.getParameter("otp")).thenReturn("000000");

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class);
             MockedConstruction<MailService> ignoredMail = mockConstruction(MailService.class)) {
            RegistrationVerificationServlet servlet = new RegistrationVerificationServlet();
            servlet.init(servletConfig);
            servlet.doPost(request, response);
        }

        verify(session).removeAttribute(RegistrationChallenge.SESSION_KEY);
        verify(request).setAttribute(eq("errorMessage"), contains("nhập sai quá nhiều lần"));
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_OTP_06: doPost từ chối nếu username đã bị người khác đăng ký trước khi xác thực OTP")
    void shouldRejectIfUsernameTakenBeforeVerificationCompletes() throws Exception {
        RegistrationChallenge challenge = RegistrationChallenge.create(
                "Nguyen An", "nguyenvana", "0909123456", "an@example.com", "hashedPwd", "654321");
        when(request.getSession(false)).thenReturn(session);
        when(request.getSession()).thenReturn(session);
        when(session.getAttribute(RegistrationChallenge.SESSION_KEY)).thenReturn(challenge);
        when(request.getParameter("otp")).thenReturn("654321");

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class,
                (dao, ctx) -> when(dao.findByUsername("nguyenvana")).thenReturn(new Account()));
             MockedConstruction<MailService> ignoredMail = mockConstruction(MailService.class)) {
            RegistrationVerificationServlet servlet = new RegistrationVerificationServlet();
            servlet.init(servletConfig);
            servlet.doPost(request, response);
        }

        verify(session).removeAttribute(RegistrationChallenge.SESSION_KEY);
        verify(request).setAttribute("errorMessage", "Tên đăng nhập hoặc email đã được sử dụng.");
        verify(registerDispatcher).forward(request, response);
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_OTP_07: doPost action=resend gửi lại OTP mới và thông báo thành công")
    void shouldResendOtpSuccessfully() throws Exception {
        RegistrationChallenge challenge = RegistrationChallenge.create(
                "Nguyen An", "nguyenvana", "0909123456", "an@example.com", "hashedPwd", "111111");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute(RegistrationChallenge.SESSION_KEY)).thenReturn(challenge);
        when(request.getParameter("action")).thenReturn("resend");

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class);
             MockedConstruction<MailService> mockedMail = mockConstruction(MailService.class)) {
            RegistrationVerificationServlet servlet = new RegistrationVerificationServlet();
            servlet.init(servletConfig);
            servlet.doPost(request, response);

            MailService mail = mockedMail.constructed().get(0);
            verify(mail).sendRegistrationOtp(eq("an@example.com"), eq("Nguyen An"), argThat(o -> o.matches("\\d{6}")));
        }

        verify(request).setAttribute(eq("successMessage"), contains("Mã OTP mới đã được gửi"));
        verify(verifyDispatcher).forward(request, response);
    }
}
