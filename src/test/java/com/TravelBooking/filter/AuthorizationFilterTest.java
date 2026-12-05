package com.TravelBooking.filter;

import com.TravelBooking.entity.Account;
import com.TravelBooking.entity.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import static org.mockito.Mockito.*;

@DisplayName("Unit Test - AuthorizationFilter")
class AuthorizationFilterTest {

    private AuthorizationFilter filter;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private FilterChain chain;
    private HttpSession session;

    @BeforeEach
    void setUp() {
        filter = new AuthorizationFilter();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        chain = mock(FilterChain.class);
        session = mock(HttpSession.class);
        when(request.getContextPath()).thenReturn("/TravelBooking");
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_AUTHZ_01: Chưa đăng nhập truy cập /admin/tours bị redirect về /admin-login")
    void shouldRedirectUnauthenticatedAdminRequestToAdminLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);
        when(request.getRequestURI()).thenReturn("/TravelBooking/admin/tours");

        filter.doFilter(request, response, chain);

        verify(response).sendRedirect("/TravelBooking/admin-login");
        verifyNoInteractions(chain);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_AUTHZ_02: Chưa đăng nhập truy cập /customer/profile bị redirect về /login")
    void shouldRedirectUnauthenticatedCustomerRequestToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(null);
        when(request.getRequestURI()).thenReturn("/TravelBooking/customer/profile");

        filter.doFilter(request, response, chain);

        verify(response).sendRedirect("/TravelBooking/login");
        verifyNoInteractions(chain);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_AUTHZ_03: Customer truy cập /admin/promotions bị trả lỗi 403 Forbidden")
    void shouldReturn403WhenCustomerAccessesAdminRoute() throws Exception {
        Account customer = Account.builder()
                .username("khachhang")
                .role(Role.builder().roleName("Customer").build())
                .build();
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(customer);
        when(request.getRequestURI()).thenReturn("/TravelBooking/admin/promotions");

        filter.doFilter(request, response, chain);

        verify(response).sendError(403);
        verifyNoInteractions(chain);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_AUTHZ_04: Admin hợp lệ truy cập /admin/promotions được cho qua FilterChain")
    void shouldAllowAdminAccessToAdminRoute() throws Exception {
        Account admin = Account.builder()
                .username("admin")
                .role(Role.builder().roleName("Admin").build())
                .build();
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(admin);
        when(request.getRequestURI()).thenReturn("/TravelBooking/admin/promotions");

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        verify(response, never()).sendError(anyInt());
    }
}
