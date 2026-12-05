package com.TravelBooking.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("Unit Test - CsrfUtil")
class CsrfUtilTest {

    private HttpServletRequest request;
    private HttpSession session;
    private Map<String, Object> sessionAttrs;

    @BeforeEach
    void setUp() {
        request = mock(HttpServletRequest.class);
        session = mock(HttpSession.class);
        sessionAttrs = new HashMap<>();

        when(request.getSession(true)).thenReturn(session);
        when(session.getAttribute(anyString())).thenAnswer(inv -> sessionAttrs.get(inv.getArgument(0)));
        doAnswer(inv -> {
            sessionAttrs.put(inv.getArgument(0), inv.getArgument(1));
            return null;
        }).when(session).setAttribute(anyString(), any());
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_CSRF_01: Sinh mới CSRF token và tái sử dụng cùng token trong 1 session")
    void shouldGenerateAndReuseCsrfTokenPerSession() {
        String token1 = CsrfUtil.token(request);
        String token2 = CsrfUtil.token(request);

        assertNotNull(token1);
        assertFalse(token1.isBlank());
        assertEquals(token1, token2);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_CSRF_02: Xác thực thành công khi csrfToken khớp với session")
    void shouldValidateMatchingToken() {
        String token = CsrfUtil.token(request);
        when(request.getParameter("csrfToken")).thenReturn(token);

        assertTrue(CsrfUtil.isValid(request));
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_CSRF_03: Từ chối khi thiếu token, sai token hoặc session chưa có token")
    void shouldRejectMissingOrMismatchedToken() {
        // Session chưa có token
        when(request.getParameter("csrfToken")).thenReturn("any-token");
        assertFalse(CsrfUtil.isValid(request));

        // Session có token nhưng parameter null hoặc sai
        CsrfUtil.token(request);
        when(request.getParameter("csrfToken")).thenReturn(null);
        assertFalse(CsrfUtil.isValid(request));

        when(request.getParameter("csrfToken")).thenReturn("tampered-token");
        assertFalse(CsrfUtil.isValid(request));
    }
}
