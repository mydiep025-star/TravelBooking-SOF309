package com.TravelBooking.servlet;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/contact")
public class ContactServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/public/contact.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String fullName = trim(request.getParameter("fullName"));
        String email = trim(request.getParameter("email"));
        String phone = trim(request.getParameter("phone"));
        String message = trim(request.getParameter("message"));

        if (fullName.isEmpty() || email.isEmpty() || message.isEmpty()) {
            request.setAttribute("errorMessage", "Vui lòng điền đầy đủ họ tên, email và nội dung cần hỗ trợ.");
            request.setAttribute("fullName", fullName);
            request.setAttribute("email", email);
            request.setAttribute("phone", phone);
            request.setAttribute("message", message);
        } else {
            request.setAttribute("successMessage",
                    "Cảm ơn " + fullName + "! Yêu cầu tư vấn của bạn đã được ghi nhận, chúng tôi sẽ liên hệ lại sớm nhất.");
        }
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
