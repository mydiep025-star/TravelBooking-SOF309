package com.TravelBooking.servlet;

import com.TravelBooking.entity.Tour;
import com.TravelBooking.entity.TourCategory;
import com.TravelBooking.utils.JpaUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("Unit Test - TourSearchServlet & TourDetailServlet")
class TourSearchAndDetailServletTest {

    private HttpServletRequest request;
    private HttpServletResponse response;
    private EntityManager em;
    private RequestDispatcher listDispatcher;
    private RequestDispatcher detailDispatcher;

    @BeforeEach
    void setUp() {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        em = mock(EntityManager.class);
        listDispatcher = mock(RequestDispatcher.class);
        detailDispatcher = mock(RequestDispatcher.class);

        when(request.getRequestDispatcher("/WEB-INF/views/tours/tour-list.jsp")).thenReturn(listDispatcher);
        when(request.getRequestDispatcher("/WEB-INF/views/tours/tour-detail.jsp")).thenReturn(detailDispatcher);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_TOUR_01: TourSearchServlet lọc ngân sách under-3m và phân trang chuẩn")
    void shouldFilterByBudgetAndPaginateInTourSearch() throws Exception {
        TourSearchServlet servlet = new TourSearchServlet();
        when(request.getParameter("keyword")).thenReturn("Đà Lạt");
        when(request.getParameter("budget")).thenReturn("under-3m");
        when(request.getParameter("sort")).thenReturn("price-asc");
        when(request.getParameter("page")).thenReturn("5"); // lớn hơn totalPages=1 -> clamp về 1

        @SuppressWarnings("unchecked")
        TypedQuery<Long> countQuery = mock(TypedQuery.class);
        @SuppressWarnings("unchecked")
        TypedQuery<Tour> tourQuery = mock(TypedQuery.class);
        @SuppressWarnings("unchecked")
        TypedQuery<TourCategory> catQuery = mock(TypedQuery.class);

        when(em.createQuery(startsWith("SELECT COUNT(t)"), eq(Long.class))).thenReturn(countQuery);
        when(countQuery.setParameter(anyString(), any())).thenReturn(countQuery);
        when(countQuery.getSingleResult()).thenReturn(2L);

        when(em.createQuery(startsWith("SELECT t FROM Tour t"), eq(Tour.class))).thenReturn(tourQuery);
        when(tourQuery.setParameter(anyString(), any())).thenReturn(tourQuery);
        when(tourQuery.setFirstResult(anyInt())).thenReturn(tourQuery);
        when(tourQuery.setMaxResults(anyInt())).thenReturn(tourQuery);
        when(tourQuery.getResultList()).thenReturn(List.of(Tour.builder().tourID(1).tourName("Da Lat").build()));

        when(em.createQuery(startsWith("SELECT c FROM TourCategory"), eq(TourCategory.class))).thenReturn(catQuery);
        when(catQuery.getResultList()).thenReturn(Collections.emptyList());

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doGet(request, response);
        }

        verify(countQuery).setParameter("maxPrice", new BigDecimal("3000000"));
        verify(request).setAttribute("currentPage", 1);
        verify(request).setAttribute("totalPages", 1);
        verify(listDispatcher).forward(request, response);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_TOUR_02: TourDetailServlet trả 400 Bad Request khi id không hợp lệ")
    void shouldReturn400WhenTourIdInvalid() throws Exception {
        TourDetailServlet servlet = new TourDetailServlet();
        when(request.getParameter("id")).thenReturn("-5");

        servlet.doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_BAD_REQUEST, "Mã tour không hợp lệ");
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_TOUR_03: TourDetailServlet trả 404 Not Found khi tour không tồn tại")
    void shouldReturn404WhenTourNotFound() throws Exception {
        TourDetailServlet servlet = new TourDetailServlet();
        when(request.getParameter("id")).thenReturn("999");

        @SuppressWarnings("unchecked")
        TypedQuery<Tour> tourQuery = mock(TypedQuery.class);
        when(em.createQuery(contains("WHERE t.tourID=:id"), eq(Tour.class))).thenReturn(tourQuery);
        when(tourQuery.setParameter("id", 999)).thenReturn(tourQuery);
        when(tourQuery.setMaxResults(1)).thenReturn(tourQuery);
        when(tourQuery.getResultList()).thenReturn(Collections.emptyList());

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doGet(request, response);
        }

        verify(response).sendError(HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy tour");
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_TOUR_04: TourSearchServlet lọc ngân sách 3m-5m đặt đúng minPrice và maxPrice")
    void shouldFilterByMiddleBudgetRange() throws Exception {
        TourSearchServlet servlet = new TourSearchServlet();
        when(request.getParameter("budget")).thenReturn("3m-5m");
        when(request.getParameter("sort")).thenReturn("price-desc");

        @SuppressWarnings("unchecked")
        TypedQuery<Long> countQuery = mock(TypedQuery.class);
        @SuppressWarnings("unchecked")
        TypedQuery<Tour> tourQuery = mock(TypedQuery.class);
        @SuppressWarnings("unchecked")
        TypedQuery<TourCategory> catQuery = mock(TypedQuery.class);

        when(em.createQuery(startsWith("SELECT COUNT(t)"), eq(Long.class))).thenReturn(countQuery);
        when(countQuery.setParameter(anyString(), any())).thenReturn(countQuery);
        when(countQuery.getSingleResult()).thenReturn(0L);

        when(em.createQuery(startsWith("SELECT t FROM Tour t"), eq(Tour.class))).thenReturn(tourQuery);
        when(tourQuery.setParameter(anyString(), any())).thenReturn(tourQuery);
        when(tourQuery.setFirstResult(anyInt())).thenReturn(tourQuery);
        when(tourQuery.setMaxResults(anyInt())).thenReturn(tourQuery);
        when(tourQuery.getResultList()).thenReturn(Collections.emptyList());

        when(em.createQuery(startsWith("SELECT c FROM TourCategory"), eq(TourCategory.class))).thenReturn(catQuery);
        when(catQuery.getResultList()).thenReturn(Collections.emptyList());

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doGet(request, response);
        }

        verify(countQuery).setParameter("minPrice", new BigDecimal("3000000"));
        verify(countQuery).setParameter("maxPrice", new BigDecimal("5000000"));
        verify(request).setAttribute("selectedSort", "price-desc");
        verify(listDispatcher).forward(request, response);
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_TOUR_05: TourSearchServlet lọc ngân sách above-5m với từ khóa destination")
    void shouldFilterAboveFiveMillionWithDestinationParam() throws Exception {
        TourSearchServlet servlet = new TourSearchServlet();
        when(request.getParameter("destination")).thenReturn("Phú Quốc");
        when(request.getParameter("budget")).thenReturn("above-5m");
        when(request.getParameter("category")).thenReturn("2");

        @SuppressWarnings("unchecked")
        TypedQuery<Long> countQuery = mock(TypedQuery.class);
        @SuppressWarnings("unchecked")
        TypedQuery<Tour> tourQuery = mock(TypedQuery.class);
        @SuppressWarnings("unchecked")
        TypedQuery<TourCategory> catQuery = mock(TypedQuery.class);

        when(em.createQuery(startsWith("SELECT COUNT(t)"), eq(Long.class))).thenReturn(countQuery);
        when(countQuery.setParameter(anyString(), any())).thenReturn(countQuery);
        when(countQuery.getSingleResult()).thenReturn(12L);

        when(em.createQuery(startsWith("SELECT t FROM Tour t"), eq(Tour.class))).thenReturn(tourQuery);
        when(tourQuery.setParameter(anyString(), any())).thenReturn(tourQuery);
        when(tourQuery.setFirstResult(anyInt())).thenReturn(tourQuery);
        when(tourQuery.setMaxResults(anyInt())).thenReturn(tourQuery);
        when(tourQuery.getResultList()).thenReturn(Collections.emptyList());

        when(em.createQuery(startsWith("SELECT c FROM TourCategory"), eq(TourCategory.class))).thenReturn(catQuery);
        when(catQuery.getResultList()).thenReturn(Collections.emptyList());

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doGet(request, response);
        }

        verify(countQuery).setParameter("minPrice", new BigDecimal("5000000"));
        verify(countQuery).setParameter("categoryId", 2);
        verify(request).setAttribute("totalPages", 2);
        verify(request).setAttribute("keyword", "Phú Quốc");
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_TOUR_06: TourDetailServlet trả 400 Bad Request khi id không phải số")
    void shouldReturn400WhenTourIdNonNumeric() throws Exception {
        TourDetailServlet servlet = new TourDetailServlet();
        when(request.getParameter("id")).thenReturn("abc");

        servlet.doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_BAD_REQUEST, "Mã tour không hợp lệ");
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_TOUR_07: TourDetailServlet tải thành công chi tiết tour và tour liên quan")
    void shouldForwardValidTourAndRelatedTours() throws Exception {
        TourDetailServlet servlet = new TourDetailServlet();
        TourCategory cat = new TourCategory();
        cat.setCategoryID(3);
        cat.setCategoryName("Biển Đảo");
        Tour tour = Tour.builder().tourID(7).tourName("Côn Đảo 3N2Đ").category(cat).status(true).build();
        Tour related = Tour.builder().tourID(8).tourName("Phú Quốc 4N3Đ").category(cat).status(true).build();

        when(request.getParameter("id")).thenReturn("7");

        @SuppressWarnings("unchecked")
        TypedQuery<Tour> mainQuery = mock(TypedQuery.class);
        @SuppressWarnings("unchecked")
        TypedQuery<Tour> relatedQuery = mock(TypedQuery.class);

        when(em.createQuery(contains("WHERE t.tourID=:id"), eq(Tour.class))).thenReturn(mainQuery);
        when(mainQuery.setParameter("id", 7)).thenReturn(mainQuery);
        when(mainQuery.setMaxResults(1)).thenReturn(mainQuery);
        when(mainQuery.getResultList()).thenReturn(List.of(tour));

        when(em.createQuery(contains("t.category.categoryID=:categoryId"), eq(Tour.class))).thenReturn(relatedQuery);
        when(relatedQuery.setParameter("categoryId", 3)).thenReturn(relatedQuery);
        when(relatedQuery.setParameter("id", 7)).thenReturn(relatedQuery);
        when(relatedQuery.setMaxResults(3)).thenReturn(relatedQuery);
        when(relatedQuery.getResultList()).thenReturn(List.of(related));

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doGet(request, response);
        }

        verify(request).setAttribute("tour", tour);
        verify(request).setAttribute("relatedTours", List.of(related));
        verify(detailDispatcher).forward(request, response);
    }
}
