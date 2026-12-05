package com.TravelBooking.admin.servlet;

import com.TravelBooking.dao.AccountDAOImpl;
import com.TravelBooking.entity.Account;
import com.TravelBooking.entity.Role;
import com.TravelBooking.utils.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import static org.mockito.Mockito.*;

@DisplayName("Unit Test - AdminLoginServlet")
class AdminLoginServletTest {

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher adminDispatcher;

    @BeforeEach
    void setUp() {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        adminDispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("/TravelBooking");
        when(request.getRequestDispatcher("/WEB-INF/views/admin/login.jsp")).thenReturn(adminDispatcher);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_ALOGIN_01: AdminLoginServlet doGet đã đăng nhập quyền Admin chuyển tới /admin/dashboard")
    void shouldRedirectToDashboardIfAlreadyAdmin() throws Exception {
        Account admin = Account.builder().username("admin")
                .role(Role.builder().roleName("Admin").build()).build();
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(admin);

        try (MockedConstruction<AccountDAOImpl> ignored = mockConstruction(AccountDAOImpl.class)) {
            new AdminLoginServlet().doGet(request, response);
        }

        verify(response).sendRedirect("/TravelBooking/admin/dashboard");
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_ALOGIN_02: AdminLoginServlet từ chối tài khoản Customer đăng nhập vào trang quản trị")
    void shouldRejectNonAdminAccountOnAdminLogin() throws Exception {
        Account customer = Account.builder().username("cus01").password("hashed")
                .role(Role.builder().roleName("Customer").build()).build();
        when(request.getParameter("identity")).thenReturn("cus01");
        when(request.getParameter("password")).thenReturn("Pass1234");

        try (MockedConstruction<AccountDAOImpl> ignored = mockConstruction(AccountDAOImpl.class,
                (dao, ctx) -> when(dao.login("cus01", "Pass1234")).thenReturn(customer))) {
            new AdminLoginServlet().doPost(request, response);
        }

        verify(request).setAttribute("errorMessage", "Tài khoản hoặc mật khẩu quản trị không đúng.");
        verify(adminDispatcher).forward(request, response);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_ALOGIN_03: AdminLoginServlet đăng nhập Admin thành công tạo session 30 phút và vào /admin/dashboard")
    void shouldLoginAdminAndRedirectToDashboard() throws Exception {
        Account admin = Account.builder().username("admin").password(PasswordUtil.hash("Admin@123"))
                .role(Role.builder().roleName("Admin").build()).build();
        HttpSession newSession = mock(HttpSession.class);
        when(request.getParameter("identity")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin@123");
        when(request.getSession(false)).thenReturn(session);
        when(request.getSession(true)).thenReturn(newSession);

        try (MockedConstruction<AccountDAOImpl> ignored = mockConstruction(AccountDAOImpl.class,
                (dao, ctx) -> when(dao.login("admin", "Admin@123")).thenReturn(admin))) {
            new AdminLoginServlet().doPost(request, response);
        }

        verify(session).invalidate();
        verify(newSession).setAttribute("user", admin);
        verify(newSession).setMaxInactiveInterval(30 * 60);
        verify(response).sendRedirect("/TravelBooking/admin/dashboard");
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_ALOGIN_04: AdminLoginServlet báo lỗi khi bỏ trống tài khoản hoặc mật khẩu")
    void shouldRejectBlankAdminCredentials() throws Exception {
        when(request.getParameter("identity")).thenReturn("  ");
        when(request.getParameter("password")).thenReturn("");

        try (MockedConstruction<AccountDAOImpl> ignored = mockConstruction(AccountDAOImpl.class)) {
            new AdminLoginServlet().doPost(request, response);
        }

        verify(request).setAttribute("errorMessage", "Vui lòng nhập tài khoản và mật khẩu quản trị.");
        verify(adminDispatcher).forward(request, response);
    }
}
