package com.TravelBooking.servlet;

import com.TravelBooking.dao.AccountDAOImpl;
import com.TravelBooking.entity.Account;
import com.TravelBooking.utils.PasswordUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("Unit Test - LoginServlet")
class LoginServletTest {

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("/TravelBooking");
        when(request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp")).thenReturn(dispatcher);
    }

    @AfterEach
    void tearDown() {
        // Mỗi test dùng MockedConstruction trong try-with-resources nên tự giải phóng sạch
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_LOGIN_01: doGet chuyển hướng về /home nếu người dùng đã đăng nhập")
    void shouldRedirectToHomeWhenAlreadyLoggedIn() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(new Account());

        try (MockedConstruction<AccountDAOImpl> ignored = mockConstruction(AccountDAOImpl.class)) {
            LoginServlet servlet = new LoginServlet();
            servlet.doGet(request, response);
        }

        verify(response).sendRedirect("/TravelBooking/home");
        verify(dispatcher, never()).forward(request, response);
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_LOGIN_02: doGet hiển thị thông báo thành công khi có query registered=success và cookie rememberUser")
    void shouldForwardWithRememberedUserAndSuccessBanner() throws Exception {
        when(request.getSession(false)).thenReturn(null);
        when(request.getCookies()).thenReturn(new Cookie[]{new Cookie("rememberUser", "nguyenvana")});
        when(request.getParameter("registered")).thenReturn("success");

        try (MockedConstruction<AccountDAOImpl> ignored = mockConstruction(AccountDAOImpl.class)) {
            LoginServlet servlet = new LoginServlet();
            servlet.doGet(request, response);
        }

        verify(request).setAttribute("username", "nguyenvana");
        verify(request).setAttribute("remembered", true);
        verify(request).setAttribute(eq("successMessage"), contains("Đăng ký thành công"));
        verify(dispatcher).forward(request, response);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_LOGIN_03: doPost báo lỗi khi username hoặc password rỗng")
    void shouldShowErrorWhenUsernameOrPasswordIsEmpty() throws Exception {
        when(request.getParameter("username")).thenReturn("   ");
        when(request.getParameter("password")).thenReturn("12345678");

        try (MockedConstruction<AccountDAOImpl> ignored = mockConstruction(AccountDAOImpl.class)) {
            LoginServlet servlet = new LoginServlet();
            servlet.doPost(request, response);
        }

        verify(request).setAttribute("error", "Vui lòng nhập tên đăng nhập và mật khẩu.");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_LOGIN_04: doPost báo lỗi khi sai tài khoản hoặc mật khẩu")
    void shouldShowErrorWhenCredentialsAreInvalid() throws Exception {
        when(request.getParameter("username")).thenReturn("wronguser");
        when(request.getParameter("password")).thenReturn("WrongPass1");

        try (MockedConstruction<AccountDAOImpl> mockedDao = mockConstruction(AccountDAOImpl.class,
                (dao, ctx) -> when(dao.login("wronguser", "WrongPass1")).thenReturn(null))) {
            LoginServlet servlet = new LoginServlet();
            servlet.doPost(request, response);
        }

        verify(request).setAttribute("error", "Tên đăng nhập hoặc mật khẩu không đúng.");
        verify(request).setAttribute("username", "wronguser");
        verify(dispatcher).forward(request, response);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_LOGIN_05: doPost đăng nhập thành công với remember=true tạo cookie 7 ngày và redirect /home")
    void shouldLoginSuccessfullyWithRememberCookie() throws Exception {
        String hashed = PasswordUtil.hash("ValidPass1");
        Account account = Account.builder().accountID(1).username("traveler01").password(hashed).status(true).build();

        HttpSession oldSession = mock(HttpSession.class);
        HttpSession newSession = mock(HttpSession.class);
        when(request.getParameter("username")).thenReturn(" traveler01 ");
        when(request.getParameter("password")).thenReturn("ValidPass1");
        when(request.getParameter("remember")).thenReturn("true");
        when(request.getSession(false)).thenReturn(oldSession);
        when(request.getSession(true)).thenReturn(newSession);

        try (MockedConstruction<AccountDAOImpl> mockedDao = mockConstruction(AccountDAOImpl.class,
                (dao, ctx) -> when(dao.login("traveler01", "ValidPass1")).thenReturn(account))) {
            LoginServlet servlet = new LoginServlet();
            servlet.doPost(request, response);
        }

        verify(oldSession).invalidate();
        verify(newSession).setAttribute("user", account);

        ArgumentCaptor<Cookie> cookieCaptor = ArgumentCaptor.forClass(Cookie.class);
        verify(response).addCookie(cookieCaptor.capture());
        Cookie added = cookieCaptor.getValue();
        assertAll("Kiểm tra cookie rememberUser",
                () -> assertEquals("rememberUser", added.getName()),
                () -> assertEquals("traveler01", added.getValue()),
                () -> assertEquals(7 * 24 * 60 * 60, added.getMaxAge()),
                () -> assertTrue(added.isHttpOnly())
        );
        verify(response).sendRedirect("/TravelBooking/home");
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_LOGIN_06: doPost tự động nâng cấp hash PBKDF2 khi tài khoản dùng mật khẩu plaintext cũ")
    void shouldUpgradePlaintextPasswordOnSuccessfulLogin() throws Exception {
        Account legacyAccount = Account.builder().accountID(2).username("legacy").password("plainPass1").status(true).build();
        Account updatedAccount = Account.builder().accountID(2).username("legacy").password("pbkdf2_sha256$210000$x$y").status(true).build();

        HttpSession newSession = mock(HttpSession.class);
        when(request.getParameter("username")).thenReturn("legacy");
        when(request.getParameter("password")).thenReturn("plainPass1");
        when(request.getParameter("remember")).thenReturn(null);
        when(request.getSession(false)).thenReturn(null);
        when(request.getSession(true)).thenReturn(newSession);

        try (MockedConstruction<AccountDAOImpl> mockedDao = mockConstruction(AccountDAOImpl.class,
                (dao, ctx) -> {
                    when(dao.login("legacy", "plainPass1")).thenReturn(legacyAccount);
                    when(dao.update(any(Account.class))).thenReturn(updatedAccount);
                })) {
            LoginServlet servlet = new LoginServlet();
            servlet.doPost(request, response);

            AccountDAOImpl dao = mockedDao.constructed().get(0);
            verify(dao).update(argThat(acc -> PasswordUtil.isHashed(acc.getPassword())));
        }

        verify(newSession).setAttribute("user", updatedAccount);
        verify(response).sendRedirect("/TravelBooking/home");
    }
}
