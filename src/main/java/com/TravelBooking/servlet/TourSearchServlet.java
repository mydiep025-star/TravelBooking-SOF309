package com.TravelBooking.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.TravelBooking.entity.Tour;
import com.TravelBooking.entity.TourCategory;
import com.TravelBooking.utils.JpaUtil;

@WebServlet(urlPatterns = {"/tours", "/tours/search"})
public class TourSearchServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int PAGE_SIZE = 9;
    private static final String VIEW = "/WEB-INF/views/tours/tour-list.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = text(first(request, "keyword", "destination"));
        String budget = text(first(request, "budget", "price"));
        String sort = text(request.getParameter("sort"));
        Integer categoryId = number(request.getParameter("category"));
        int page = positive(request.getParameter("page"));

        BigDecimal minPrice = null;
        BigDecimal maxPrice = null;
        if ("under-3m".equals(budget)) {
            maxPrice = new BigDecimal("3000000");
        } else if ("3m-5m".equals(budget)) {
            minPrice = new BigDecimal("3000000");
            maxPrice = new BigDecimal("5000000");
        } else if ("above-5m".equals(budget)) {
            minPrice = new BigDecimal("5000000");
        }

        String where = " WHERE (t.status=true OR t.status IS NULL) "
                + "AND (:keyword='' OR LOWER(t.destination) LIKE :query "
                + "OR LOWER(t.tourName) LIKE :query "
                + "OR LOWER(t.departureLocation) LIKE :query) "
                + "AND (:categoryId IS NULL OR c.categoryID=:categoryId) "
                + "AND (:minPrice IS NULL OR t.price>=:minPrice) "
                + "AND (:maxPrice IS NULL OR t.price<=:maxPrice)";
        String orderBy;
        if ("price-asc".equals(sort)) {
            orderBy = " ORDER BY t.price ASC, t.departureDate ASC";
        } else if ("price-desc".equals(sort)) {
            orderBy = " ORDER BY t.price DESC, t.departureDate ASC";
        } else if ("departure".equals(sort)) {
            orderBy = " ORDER BY t.departureDate ASC, t.tourID DESC";
        } else {
            sort = "newest";
            orderBy = " ORDER BY t.tourID DESC";
        }

        EntityManager em = JpaUtil.getEntityManager();
        try {
            long totalItems = parameters(em.createQuery(
                    "SELECT COUNT(t) FROM Tour t LEFT JOIN t.category c" + where,
                    Long.class), keyword, categoryId, minPrice, maxPrice)
                    .getSingleResult();
            int totalPages = Math.max(1,
                    (int) Math.ceil(totalItems / (double) PAGE_SIZE));
            page = Math.min(page, totalPages);

            List<Tour> tours = parameters(em.createQuery(
                    "SELECT t FROM Tour t LEFT JOIN FETCH t.category c"
                            + where + orderBy, Tour.class),
                    keyword, categoryId, minPrice, maxPrice)
                    .setFirstResult((page - 1) * PAGE_SIZE)
                    .setMaxResults(PAGE_SIZE)
                    .getResultList();
            List<TourCategory> categories = em.createQuery(
                    "SELECT c FROM TourCategory c ORDER BY c.categoryName",
                    TourCategory.class).getResultList();

            request.setAttribute("tours", tours);
            request.setAttribute("categories", categories);
            request.setAttribute("keyword", keyword);
            request.setAttribute("selectedCategory", categoryId);
            request.setAttribute("selectedBudget", budget);
            request.setAttribute("selectedSort", sort);
            request.setAttribute("currentPage", page);
            request.setAttribute("totalPages", totalPages);
            request.setAttribute("totalItems", totalItems);
            request.setAttribute("pageSize", PAGE_SIZE);
            request.getRequestDispatcher(VIEW).forward(request, response);
        } finally {
            em.close();
        }
    }

    private static <T> TypedQuery<T> parameters(TypedQuery<T> query,
            String keyword, Integer categoryId, BigDecimal minPrice,
            BigDecimal maxPrice) {
        return query.setParameter("keyword", keyword)
                .setParameter("query", "%" + keyword.toLowerCase() + "%")
                .setParameter("categoryId", categoryId)
                .setParameter("minPrice", minPrice)
                .setParameter("maxPrice", maxPrice);
    }

    private static String first(HttpServletRequest request, String a, String b) {
        String value = request.getParameter(a);
        return value == null ? request.getParameter(b) : value;
    }

    private static String text(String value) {
        return value == null ? "" : value.trim();
    }

    private static Integer number(String value) {
        try {
            return text(value).isEmpty() ? null : Integer.valueOf(value);
        } catch (Exception e) {
            return null;
        }
    }

    private static int positive(String value) {
        try {
            return Math.max(1, Integer.parseInt(text(value)));
        } catch (Exception e) {
            return 1;
        }
    }
}
