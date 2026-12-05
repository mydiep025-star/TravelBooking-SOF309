package com.TravelBooking.servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }

        javax.servlet.http.Cookie rememberCookie =
                new javax.servlet.http.Cookie("rememberUser", "");
        rememberCookie.setMaxAge(0);
        rememberCookie.setHttpOnly(true);
        rememberCookie.setPath(
                request.getContextPath().isEmpty()
                        ? "/" : request.getContextPath());
        response.addCookie(rememberCookie);

        String destination = "admin".equals(request.getParameter("destination"))
                ? "/admin-login?logout=success"
                : "/login?logout=success";
        response.sendRedirect(request.getContextPath() + destination);
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/home");
    }
}
