package com.TravelBooking.servlet;

import java.io.IOException;
import java.util.List;

import javax.persistence.EntityManager;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.TravelBooking.entity.Promotion;
import com.TravelBooking.utils.JpaUtil;

@WebServlet("/promotions")
public class PromotionsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/public/promotions.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Promotion> promotions = em.createQuery(
                    "SELECT p FROM Promotion p ORDER BY p.endDate DESC", Promotion.class)
                    .getResultList();
            request.setAttribute("promotions", promotions);
            request.getRequestDispatcher(VIEW).forward(request, response);
        } finally {
            em.close();
        }
    }
}
