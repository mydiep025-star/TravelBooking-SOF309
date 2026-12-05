package com.TravelBooking.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("Unit Test - CookieUtil & VerificationTokenUtil")
class CookieAndVerificationTokenUtilTest {

    @Test
    @Tag("smoke")
    @DisplayName("TC_UTIL_01: CookieUtil.addCookie thiết lập HttpOnly=true, Path='/' và đúng MaxAge")
    void shouldAddHttpOnlyCookieWithProperAttributes() {
        HttpServletResponse response = mock(HttpServletResponse.class);

        CookieUtil.addCookie(response, "rememberUser", "nguyenvana", 604800);

        ArgumentCaptor<Cookie> captor = ArgumentCaptor.forClass(Cookie.class);
        verify(response).addCookie(captor.capture());
        Cookie c = captor.getValue();
        assertAll(
                () -> assertEquals("rememberUser", c.getName()),
                () -> assertEquals("nguyenvana", c.getValue()),
                () -> assertEquals(604800, c.getMaxAge()),
                () -> assertEquals("/", c.getPath()),
                () -> assertTrue(c.isHttpOnly())
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_UTIL_02: CookieUtil.getCookieValue và exists xử lý đúng khi có hoặc không có cookie")
    void shouldReadAndCheckExistenceOfCookies() {
        HttpServletRequest reqWithCookies = mock(HttpServletRequest.class);
        when(reqWithCookies.getCookies()).thenReturn(new Cookie[]{
                new Cookie("theme", "light"),
                new Cookie("rememberUser", "traveler01")
        });

        HttpServletRequest reqEmpty = mock(HttpServletRequest.class);
        when(reqEmpty.getCookies()).thenReturn(null);

        assertEquals("traveler01", CookieUtil.getCookieValue(reqWithCookies, "rememberUser"));
        assertTrue(CookieUtil.exists(reqWithCookies, "theme"));
        assertFalse(CookieUtil.exists(reqWithCookies, "missing"));
        assertNull(CookieUtil.getCookieValue(reqEmpty, "rememberUser"));
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_UTIL_03: CookieUtil.removeCookie đặt MaxAge=0 để xóa cookie")
    void shouldExpireCookieOnRemove() {
        HttpServletResponse response = mock(HttpServletResponse.class);

        CookieUtil.removeCookie(response, "rememberUser");

        ArgumentCaptor<Cookie> captor = ArgumentCaptor.forClass(Cookie.class);
        verify(response).addCookie(captor.capture());
        assertEquals(0, captor.getValue().getMaxAge());
        assertEquals("", captor.getValue().getValue());
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_UTIL_04: VerificationTokenUtil.generate tạo token Base64 URL-safe ngẫu nhiên khác nhau")
    void shouldGenerateUniqueUrlSafeTokens() {
        String t1 = VerificationTokenUtil.generate();
        String t2 = VerificationTokenUtil.generate();

        assertAll(
                () -> assertNotNull(t1),
                () -> assertTrue(t1.length() >= 40),
                () -> assertFalse(t1.contains("+") || t1.contains("/") || t1.contains("=")),
                () -> assertNotEquals(t1, t2)
        );
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_UTIL_05: VerificationTokenUtil.hash sinh chuỗi hex SHA-256 đúng 64 ký tự và xác thực khớp")
    void shouldHashAndMatchValidToken() {
        String raw = VerificationTokenUtil.generate();
        String hashed = VerificationTokenUtil.hash(raw);

        assertEquals(64, hashed.length());
        assertTrue(hashed.matches("^[0-9a-f]{64}$"));
        assertTrue(VerificationTokenUtil.matches(raw, hashed));
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_UTIL_06: VerificationTokenUtil.matches từ chối token null hoặc sai lệch")
    void shouldRejectNullOrMismatchedToken() {
        String hashed = VerificationTokenUtil.hash("secret-token-123");

        assertFalse(VerificationTokenUtil.matches(null, hashed));
        assertFalse(VerificationTokenUtil.matches("secret-token-123", null));
        assertFalse(VerificationTokenUtil.matches("tampered-token", hashed));
    }
}
