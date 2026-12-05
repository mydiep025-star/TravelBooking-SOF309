package com.TravelBooking.servlet;

import java.io.IOException;
import java.util.List;

import javax.persistence.EntityManager;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.TravelBooking.entity.Tour;
import com.TravelBooking.entity.TourCategory;
import com.TravelBooking.utils.JpaUtil;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/home.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Tour> featuredTours = em.createQuery(
                    "SELECT t FROM Tour t LEFT JOIN FETCH t.category "
                    + "WHERE (t.status = true OR t.status IS NULL) "
                    + "ORDER BY t.tourID DESC", Tour.class)
                    .setMaxResults(3)
                    .getResultList();

            List<TourCategory> categories = em.createQuery(
                    "SELECT c FROM TourCategory c ORDER BY c.categoryName",
                    TourCategory.class)
                    .getResultList();

            request.setAttribute("featuredTours", featuredTours);
            request.setAttribute("categories", categories);
            request.setAttribute("homeDataLoaded", Boolean.TRUE);
            request.getRequestDispatcher(VIEW).forward(request, response);
        } finally {
            em.close();
        }
    }
}
