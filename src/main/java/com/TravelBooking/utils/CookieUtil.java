package com.TravelBooking.utils;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class CookieUtil {

    /**
     * Tạo Cookie
     */
    public static void addCookie(HttpServletResponse response,
                                 String name,
                                 String value,
                                 int maxAge) {

        Cookie cookie = new Cookie(name, value);

        cookie.setMaxAge(maxAge);

        cookie.setPath("/");

        cookie.setHttpOnly(true);

        response.addCookie(cookie);

    }

    /**
     * Lấy Cookie theo tên
     */
    public static Cookie getCookie(HttpServletRequest request,
                                   String name) {

        Cookie[] cookies = request.getCookies();

        if (cookies != null) {

            for (Cookie cookie : cookies) {

                if (cookie.getName().equals(name)) {

                    return cookie;

                }

            }

        }

        return null;

    }

    /**
     * Lấy giá trị Cookie
     */
    public static String getCookieValue(HttpServletRequest request,
                                        String name) {

        Cookie cookie = getCookie(request, name);

        if (cookie != null) {

            return cookie.getValue();

        }

        return null;

    }

    /**
     * Kiểm tra Cookie có tồn tại không
     */
    public static boolean exists(HttpServletRequest request,
                                 String name) {

        return getCookie(request, name) != null;

    }

    /**
     * Xóa Cookie
     */
    public static void removeCookie(HttpServletResponse response,
                                    String name) {

        Cookie cookie = new Cookie(name, "");

        cookie.setMaxAge(0);

        cookie.setPath("/");

        response.addCookie(cookie);

    }

}
