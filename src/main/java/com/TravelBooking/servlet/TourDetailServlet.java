package com.TravelBooking.servlet;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import javax.persistence.EntityManager;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.TravelBooking.entity.Tour;
import com.TravelBooking.utils.JpaUtil;

@WebServlet("/tour-detail")
public class TourDetailServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String VIEW = "/WEB-INF/views/tours/tour-detail.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Integer id = parseId(request.getParameter("id"));
        if (id == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Mã tour không hợp lệ");
            return;
        }

        EntityManager em = JpaUtil.getEntityManager();
        try {
            List<Tour> found = em.createQuery(
                    "SELECT t FROM Tour t LEFT JOIN FETCH t.category "
                    + "WHERE t.tourID=:id AND (t.status=true OR t.status IS NULL)",
                    Tour.class)
                    .setParameter("id", id)
                    .setMaxResults(1)
                    .getResultList();
            if (found.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy tour");
                return;
            }

            Tour tour = found.get(0);
            List<Tour> relatedTours = tour.getCategory() == null
                    ? Collections.emptyList()
                    : em.createQuery(
                            "SELECT t FROM Tour t LEFT JOIN FETCH t.category "
                            + "WHERE t.category.categoryID=:categoryId "
                            + "AND t.tourID<>:id "
                            + "AND (t.status=true OR t.status IS NULL) "
                            + "ORDER BY t.departureDate", Tour.class)
                            .setParameter("categoryId",
                                    tour.getCategory().getCategoryID())
                            .setParameter("id", id)
                            .setMaxResults(3)
                            .getResultList();

            request.setAttribute("tour", tour);
            request.setAttribute("relatedTours", relatedTours);
            request.getRequestDispatcher(VIEW).forward(request, response);
        } finally {
            em.close();
        }
    }

    private static Integer parseId(String value) {
        try {
            int id = Integer.parseInt(value);
            return id > 0 ? id : null;
        } catch (Exception e) {
            return null;
        }
    }
}
