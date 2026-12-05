package com.TravelBooking.servlet;

import com.TravelBooking.dao.AccountDAOImpl;
import com.TravelBooking.entity.Account;
import com.TravelBooking.utils.MailService;
import com.TravelBooking.utils.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("Unit Test - ForgotPasswordServlet")
class ForgotPasswordServletTest {

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;
    private ServletConfig servletConfig;
    private Map<String, Object> sessionAttrs;

    @BeforeEach
    void setUp() {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        servletConfig = mock(ServletConfig.class);
        sessionAttrs = new HashMap<>();

        ServletContext context = mock(ServletContext.class);
        when(servletConfig.getServletContext()).thenReturn(context);
        when(request.getContextPath()).thenReturn("/TravelBooking");
        when(request.getRequestDispatcher("/WEB-INF/views/auth/forgot-password.jsp")).thenReturn(dispatcher);

        doAnswer(inv -> sessionAttrs.get(inv.getArgument(0, String.class))).when(session).getAttribute(anyString());
        doAnswer(inv -> {
            sessionAttrs.put(inv.getArgument(0, String.class), inv.getArgument(1));
            return null;
        }).when(session).setAttribute(anyString(), any());
        doAnswer(inv -> {
            sessionAttrs.remove(inv.getArgument(0, String.class));
            return null;
        }).when(session).removeAttribute(anyString());
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_FP_01: doGet hiển thị form email ban đầu khi chưa có phiên OTP")
    void shouldForwardInitialViewOnDoGet() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class);
             MockedConstruction<MailService> ignoredMail = mockConstruction(MailService.class)) {
            ForgotPasswordServlet servlet = new ForgotPasswordServlet();
            servlet.init(servletConfig);
            servlet.doGet(request, response);
        }

        verify(dispatcher).forward(request, response);
        verify(request, never()).setAttribute(eq("otpStep"), any());
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_FP_02: doPost action không hợp lệ trả về HTTP 400 Bad Request")
    void shouldReturn400WhenActionInvalid() throws Exception {
        when(request.getParameter("action")).thenReturn("unknown-action");

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class);
             MockedConstruction<MailService> ignoredMail = mockConstruction(MailService.class)) {
            ForgotPasswordServlet servlet = new ForgotPasswordServlet();
            servlet.init(servletConfig);
            servlet.doPost(request, response);
        }

        verify(response).sendError(HttpServletResponse.SC_BAD_REQUEST);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_FP_03: send-otp báo lỗi khi định dạng email không hợp lệ")
    void shouldRejectInvalidEmailFormatOnSendOtp() throws Exception {
        when(request.getParameter("action")).thenReturn("send-otp");
        when(request.getParameter("email")).thenReturn("not-an-email");

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class);
             MockedConstruction<MailService> ignoredMail = mockConstruction(MailService.class)) {
            ForgotPasswordServlet servlet = new ForgotPasswordServlet();
            servlet.init(servletConfig);
            servlet.doPost(request, response);
        }

        verify(request).setAttribute("errorMessage", "Vui lòng nhập địa chỉ email hợp lệ.");
        verify(dispatcher).forward(request, response);
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_FP_04: send-otp báo lỗi khi hệ thống email chưa được cấu hình")
    void shouldRejectWhenMailNotConfigured() throws Exception {
        when(request.getParameter("action")).thenReturn("send-otp");
        when(request.getParameter("email")).thenReturn("customer@example.com");
        when(request.getSession(true)).thenReturn(session);

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class);
             MockedConstruction<MailService> ignoredMail = mockConstruction(MailService.class,
                     (mail, ctx) -> when(mail.isConfigured()).thenReturn(false))) {
            ForgotPasswordServlet servlet = new ForgotPasswordServlet();
            servlet.init(servletConfig);
            servlet.doPost(request, response);
        }

        verify(request).setAttribute(eq("errorMessage"), contains("chưa được cấu hình"));
        verify(dispatcher).forward(request, response);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_FP_05: send-otp thành công gửi mã 6 chữ số và bật bước nhập OTP")
    void shouldSendOtpAndEnterOtpStep() throws Exception {
        Account account = Account.builder().accountID(7).email("minh@example.com").build();
        when(request.getParameter("action")).thenReturn("send-otp");
        when(request.getParameter("email")).thenReturn("Minh@Example.com");
        when(request.getSession(true)).thenReturn(session);

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class,
                (dao, ctx) -> when(dao.findByEmail("minh@example.com")).thenReturn(account));
             MockedConstruction<MailService> mockedMail = mockConstruction(MailService.class,
                     (mail, ctx) -> when(mail.isConfigured()).thenReturn(true))) {
            ForgotPasswordServlet servlet = new ForgotPasswordServlet();
            servlet.init(servletConfig);
            servlet.doPost(request, response);

            MailService mail = mockedMail.constructed().get(0);
            verify(mail).sendPasswordResetOtp(eq("minh@example.com"), argThat(otp -> otp.matches("\\d{6}")));
        }

        assertNotNull(sessionAttrs.get("passwordResetChallenge"));
        verify(request).setAttribute("otpStep", true);
        verify(request).setAttribute("maskedEmail", "mi***@example.com");
        verify(dispatcher).forward(request, response);
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_FP_06: send-otp liên tiếp trong 60 giây bị chặn chống spam")
    void shouldEnforceResendCooldownWithin60Seconds() throws Exception {
        Account account = Account.builder().accountID(7).email("minh@example.com").build();
        when(request.getSession(true)).thenReturn(session);

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class,
                (dao, ctx) -> when(dao.findByEmail("minh@example.com")).thenReturn(account));
             MockedConstruction<MailService> mockedMail = mockConstruction(MailService.class,
                     (mail, ctx) -> when(mail.isConfigured()).thenReturn(true))) {
            ForgotPasswordServlet servlet = new ForgotPasswordServlet();
            servlet.init(servletConfig);

            when(request.getParameter("action")).thenReturn("send-otp");
            when(request.getParameter("email")).thenReturn("minh@example.com");
            servlet.doPost(request, response);

            // Gửi lại ngay lập tức
            servlet.doPost(request, response);

            verify(request).setAttribute(eq("errorMessage"), contains("Vui lòng chờ"));
            verify(mockedMail.constructed().get(0), times(1)).sendPasswordResetOtp(anyString(), anyString());
        }
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_FP_07: reset-password báo lỗi khi chưa có OTP hoặc OTP hết hạn")
    void shouldRejectResetWhenChallengeMissing() throws Exception {
        when(request.getParameter("action")).thenReturn("reset-password");
        when(request.getSession(false)).thenReturn(null);

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class);
             MockedConstruction<MailService> ignoredMail = mockConstruction(MailService.class)) {
            ForgotPasswordServlet servlet = new ForgotPasswordServlet();
            servlet.init(servletConfig);
            servlet.doPost(request, response);
        }

        verify(request).setAttribute(eq("errorMessage"), contains("hết hạn"));
        verify(dispatcher).forward(request, response);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_FP_08: Luồng end-to-end send-otp -> reset-password đúng OTP cập nhật mật khẩu PBKDF2")
    void shouldResetPasswordWhenValidOtpProvided() throws Exception {
        Account account = Account.builder().accountID(15).email("an@example.com").password("old").build();
        final String[] capturedOtp = new String[1];

        when(request.getSession(true)).thenReturn(session);
        when(request.getSession(false)).thenReturn(session);

        try (MockedConstruction<AccountDAOImpl> mockedDao = mockConstruction(AccountDAOImpl.class,
                (dao, ctx) -> {
                    when(dao.findByEmail("an@example.com")).thenReturn(account);
                    when(dao.findById(15)).thenReturn(account);
                });
             MockedConstruction<MailService> mockedMail = mockConstruction(MailService.class,
                     (mail, ctx) -> {
                         when(mail.isConfigured()).thenReturn(true);
                         doAnswer(inv -> {
                             capturedOtp[0] = inv.getArgument(1, String.class);
                             return null;
                         }).when(mail).sendPasswordResetOtp(anyString(), anyString());
                     })) {
            ForgotPasswordServlet servlet = new ForgotPasswordServlet();
            servlet.init(servletConfig);

            when(request.getParameter("action")).thenReturn("send-otp");
            when(request.getParameter("email")).thenReturn("an@example.com");
            servlet.doPost(request, response);

            when(request.getParameter("action")).thenReturn("reset-password");
            when(request.getParameter("otp")).thenReturn(capturedOtp[0]);
            when(request.getParameter("newPassword")).thenReturn("NewPass@123");
            when(request.getParameter("confirmPassword")).thenReturn("NewPass@123");
            servlet.doPost(request, response);

            AccountDAOImpl dao = mockedDao.constructed().get(0);
            ArgumentCaptor<Account> saved = ArgumentCaptor.forClass(Account.class);
            verify(dao).update(saved.capture());
            assertTrue(PasswordUtil.isHashed(saved.getValue().getPassword()));
            assertTrue(PasswordUtil.verify("NewPass@123", saved.getValue().getPassword()));
            assertNull(sessionAttrs.get("passwordResetChallenge"));
            verify(response).sendRedirect("/TravelBooking/login?reset=success");
        }
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_FP_09: Nhập sai OTP 5 lần liên tiếp sẽ hủy phiên OTP và bắt yêu cầu mã mới")
    void shouldLockOtpChallengeAfterFiveFailedAttempts() throws Exception {
        Account account = Account.builder().accountID(15).email("an@example.com").build();
        when(request.getSession(true)).thenReturn(session);
        when(request.getSession(false)).thenReturn(session);

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class,
                (dao, ctx) -> when(dao.findByEmail("an@example.com")).thenReturn(account));
             MockedConstruction<MailService> ignoredMail = mockConstruction(MailService.class,
                     (mail, ctx) -> when(mail.isConfigured()).thenReturn(true))) {
            ForgotPasswordServlet servlet = new ForgotPasswordServlet();
            servlet.init(servletConfig);

            when(request.getParameter("action")).thenReturn("send-otp");
            when(request.getParameter("email")).thenReturn("an@example.com");
            servlet.doPost(request, response);

            when(request.getParameter("action")).thenReturn("reset-password");
            when(request.getParameter("otp")).thenReturn("999999");
            when(request.getParameter("newPassword")).thenReturn("NewPass@123");
            when(request.getParameter("confirmPassword")).thenReturn("NewPass@123");

            for (int i = 0; i < 5; i++) {
                servlet.doPost(request, response);
            }
        }

        assertNull(sessionAttrs.get("passwordResetChallenge"));
        verify(request).setAttribute(eq("errorMessage"), contains("nhập sai quá nhiều lần"));
    }
}
