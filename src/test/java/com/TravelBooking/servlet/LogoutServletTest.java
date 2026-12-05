package com.TravelBooking.servlet;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@DisplayName("Unit Test - LogoutServlet")
class LogoutServletTest {

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;

    @BeforeEach
    void setUp() {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        when(request.getContextPath()).thenReturn("/TravelBooking");
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_LOGOUT_01: LogoutServlet hủy session, xóa cookie rememberUser và chuyển về /login?logout=success")
    void shouldInvalidateSessionAndRedirectToCustomerLogin() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(request.getParameter("destination")).thenReturn(null);

        new LogoutServlet().doPost(request, response);

        verify(session).invalidate();
        ArgumentCaptor<Cookie> cookieCaptor = ArgumentCaptor.forClass(Cookie.class);
        verify(response).addCookie(cookieCaptor.capture());
        assertEquals("rememberUser", cookieCaptor.getValue().getName());
        assertEquals(0, cookieCaptor.getValue().getMaxAge());
        verify(response).sendRedirect("/TravelBooking/login?logout=success");
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_LOGOUT_02: LogoutServlet với destination=admin chuyển hướng về /admin-login?logout=success")
    void shouldRedirectToAdminLoginWhenDestinationIsAdmin() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(request.getParameter("destination")).thenReturn("admin");

        new LogoutServlet().doPost(request, response);

        verify(session).invalidate();
        verify(response).sendRedirect("/TravelBooking/admin-login?logout=success");
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_LOGOUT_03: LogoutServlet doGet điều hướng an toàn về /home")
    void shouldRedirectLogoutDoGetToHome() throws Exception {
        new LogoutServlet().doGet(request, response);
        verify(response).sendRedirect("/TravelBooking/home");
    }
}
