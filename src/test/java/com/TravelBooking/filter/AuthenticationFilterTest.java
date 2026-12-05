package com.TravelBooking.filter;

import com.TravelBooking.entity.Account;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import static org.mockito.Mockito.*;

@DisplayName("Unit Test - AuthenticationFilter")
class AuthenticationFilterTest {

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private FilterChain chain;

    @BeforeEach
    void setUp() {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        chain = mock(FilterChain.class);
        when(request.getContextPath()).thenReturn("/TravelBooking");
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_AUTHF_01: AuthenticationFilter chuyển /admin/* chưa đăng nhập về /admin-login")
    void shouldRedirectAdminRouteToAdminLoginWhenUnauthenticated() throws Exception {
        when(request.getSession(false)).thenReturn(null);
        when(request.getRequestURI()).thenReturn("/TravelBooking/admin/dashboard");

        new AuthenticationFilter().doFilter(request, response, chain);

        verify(response).sendRedirect("/TravelBooking/admin-login");
        verifyNoInteractions(chain);
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_AUTHF_02: AuthenticationFilter chuyển /customer/* chưa đăng nhập về /login")
    void shouldRedirectCustomerRouteToLoginWhenUnauthenticated() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(null);
        when(request.getRequestURI()).thenReturn("/TravelBooking/customer/orders");

        new AuthenticationFilter().doFilter(request, response, chain);

        verify(response).sendRedirect("/TravelBooking/login");
        verifyNoInteractions(chain);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_AUTHF_03: AuthenticationFilter cho qua FilterChain khi session đã có user")
    void shouldAllowRequestWhenSessionContainsUser() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(new Account());

        new AuthenticationFilter().doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
    }
}
