package com.TravelBooking.admin.servlet;

import java.io.IOException;

import javax.persistence.EntityManager;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.TravelBooking.utils.JpaUtil;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            request.setAttribute("accountCount", count(em, "Account"));
            request.setAttribute("customerCount", count(em, "Customer"));
            request.setAttribute("tourCount", count(em, "Tour"));
            request.setAttribute("bookingCount", count(em, "Booking"));
        } finally {
            em.close();
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp")
                .forward(request, response);
    }

    private static long count(EntityManager em, String entityName) {
        return em.createQuery("SELECT COUNT(e) FROM " + entityName + " e", Long.class)
                .getSingleResult();
    }
}
