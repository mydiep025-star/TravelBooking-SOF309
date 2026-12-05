package com.TravelBooking.servlet;

import com.TravelBooking.dao.AccountDAOImpl;
import com.TravelBooking.entity.Account;
import com.TravelBooking.utils.MailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedConstruction;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("Unit Test - RegisterServlet")
class RegisterServletTest {

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;
    private ServletConfig servletConfig;
    private ServletContext servletContext;

    @BeforeEach
    void setUp() {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        servletConfig = mock(ServletConfig.class);
        servletContext = mock(ServletContext.class);

        when(servletConfig.getServletContext()).thenReturn(servletContext);
        when(request.getContextPath()).thenReturn("/TravelBooking");
        when(request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp")).thenReturn(dispatcher);
    }

    private void stubValidRegistrationParams() {
        when(request.getParameter("fullName")).thenReturn("Nguyen Van A");
        when(request.getParameter("username")).thenReturn("nguyenvana.01");
        when(request.getParameter("phone")).thenReturn("0909123456");
        when(request.getParameter("email")).thenReturn("vana@example.com");
        when(request.getParameter("password")).thenReturn("Pass1234");
        when(request.getParameter("confirmPassword")).thenReturn("Pass1234");
        when(request.getParameter("acceptTerms")).thenReturn("true");
    }

    @ParameterizedTest
    @CsvSource({
            "A, nguyenvana, 0909123456, vana@example.com, Pass1234, Pass1234, true, 'Họ tên phải có từ 2 đến 100 ký tự.'",
            "Nguyen Van A, abc, 0909123456, vana@example.com, Pass1234, Pass1234, true, 'Tên đăng nhập gồm 4–40 ký tự: chữ, số, dấu chấm hoặc gạch dưới.'",
            "Nguyen Van A, nguyenvana, 1234567890, vana@example.com, Pass1234, Pass1234, true, 'Số điện thoại phải gồm 10 chữ số và bắt đầu bằng số 0.'",
            "Nguyen Van A, nguyenvana, 0909123456, invalid-email, Pass1234, Pass1234, true, 'Địa chỉ email không hợp lệ hoặc dài quá 100 ký tự.'",
            "Nguyen Van A, nguyenvana, 0909123456, vana@example.com, OnlyLetters, OnlyLetters, true, 'Mật khẩu phải có 8–72 ký tự, bao gồm chữ và số.'",
            "Nguyen Van A, nguyenvana, 0909123456, vana@example.com, Pass1234, KhacMatKhau1, true, 'Mật khẩu xác nhận không khớp.'",
            "Nguyen Van A, nguyenvana, 0909123456, vana@example.com, Pass1234, Pass1234, false, 'Bạn cần đồng ý với điều khoản sử dụng.'"
    })
    @Tag("regression")
    @DisplayName("TC_REG_01..07: Kiểm tra toàn bộ validation rule khi đăng ký")
    void shouldRejectInvalidRegistrationInputs(String fullName, String username, String phone,
                                               String email, String password, String confirm,
                                               String acceptTerms, String expectedError) throws Exception {
        when(request.getParameter("fullName")).thenReturn(fullName);
        when(request.getParameter("username")).thenReturn(username);
        when(request.getParameter("phone")).thenReturn(phone);
        when(request.getParameter("email")).thenReturn(email);
        when(request.getParameter("password")).thenReturn(password);
        when(request.getParameter("confirmPassword")).thenReturn(confirm);
        when(request.getParameter("acceptTerms")).thenReturn(acceptTerms);

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class);
             MockedConstruction<MailService> ignoredMail = mockConstruction(MailService.class)) {
            RegisterServlet servlet = new RegisterServlet();
            servlet.init(servletConfig);
            servlet.doPost(request, response);
        }

        verify(request).setAttribute("errorMessage", expectedError);
        verify(dispatcher).forward(request, response);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_REG_08: Báo lỗi khi tên đăng nhập đã tồn tại")
    void shouldRejectDuplicateUsername() throws Exception {
        stubValidRegistrationParams();

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class,
                (dao, ctx) -> when(dao.findByUsername("nguyenvana.01")).thenReturn(new Account()));
             MockedConstruction<MailService> ignoredMail = mockConstruction(MailService.class)) {
            RegisterServlet servlet = new RegisterServlet();
            servlet.init(servletConfig);
            servlet.doPost(request, response);
        }

        verify(request).setAttribute("errorMessage", "Tên đăng nhập đã được sử dụng.");
        verify(dispatcher).forward(request, response);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_REG_09: Đăng ký hợp lệ gửi OTP và chuyển hướng sang /verify-registration")
    void shouldSendOtpAndRedirectOnValidRegistration() throws Exception {
        stubValidRegistrationParams();
        when(request.getSession(true)).thenReturn(session);

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class,
                (dao, ctx) -> {
                    when(dao.findByUsername(anyString())).thenReturn(null);
                    when(dao.findByEmail(anyString())).thenReturn(null);
                });
             MockedConstruction<MailService> mockedMail = mockConstruction(MailService.class)) {
            RegisterServlet servlet = new RegisterServlet();
            servlet.init(servletConfig);
            servlet.doPost(request, response);

            MailService mailService = mockedMail.constructed().get(0);
            verify(mailService).sendRegistrationOtp(eq("vana@example.com"), eq("Nguyen Van A"), argThat(otp -> otp.matches("\\d{6}")));
        }

        verify(session).setAttribute(eq(RegistrationChallenge.SESSION_KEY), any(RegistrationChallenge.class));
        verify(response).sendRedirect("/TravelBooking/verify-registration");
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_REG_10: Xử lý lỗi khi MailService gửi OTP thất bại")
    void shouldShowFriendlyErrorWhenMailFails() throws Exception {
        stubValidRegistrationParams();

        try (MockedConstruction<AccountDAOImpl> ignoredDao = mockConstruction(AccountDAOImpl.class);
             MockedConstruction<MailService> ignoredMail = mockConstruction(MailService.class,
                     (mail, ctx) -> doThrow(new RuntimeException("SMTP down"))
                             .when(mail).sendRegistrationOtp(anyString(), anyString(), anyString()))) {
            RegisterServlet servlet = new RegisterServlet();
            servlet.init(servletConfig);
            servlet.doPost(request, response);
        }

        verify(request).setAttribute(eq("errorMessage"), contains("Không thể gửi mã OTP"));
        verify(dispatcher).forward(request, response);
    }
}
