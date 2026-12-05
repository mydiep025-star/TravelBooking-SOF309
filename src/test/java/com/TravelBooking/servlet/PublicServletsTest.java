package com.TravelBooking.servlet;

import com.TravelBooking.entity.Promotion;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("Unit Test - HomeServlet, PromotionsServlet & ContactServlet")
class PublicServletsTest {

    private HttpServletRequest request;
    private HttpServletResponse response;

    @BeforeEach
    void setUp() {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        when(request.getContextPath()).thenReturn("/TravelBooking");
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_PUB_01: HomeServlet tải tối đa 3 tour nổi bật và danh mục sang /home.jsp")
    void shouldLoadFeaturedToursAndCategoriesOnHome() throws Exception {
        EntityManager em = mock(EntityManager.class);
        RequestDispatcher homeDispatcher = mock(RequestDispatcher.class);
        when(request.getRequestDispatcher("/home.jsp")).thenReturn(homeDispatcher);

        @SuppressWarnings("unchecked")
        TypedQuery<Tour> tourQ = mock(TypedQuery.class);
        @SuppressWarnings("unchecked")
        TypedQuery<TourCategory> catQ = mock(TypedQuery.class);
        List<Tour> featured = List.of(Tour.builder().tourID(1).tourName("Đà Lạt").build());
        List<TourCategory> categories = List.of(new TourCategory());

        when(em.createQuery(startsWith("SELECT t FROM Tour"), eq(Tour.class))).thenReturn(tourQ);
        when(tourQ.setMaxResults(3)).thenReturn(tourQ);
        when(tourQ.getResultList()).thenReturn(featured);
        when(em.createQuery(startsWith("SELECT c FROM TourCategory"), eq(TourCategory.class))).thenReturn(catQ);
        when(catQ.getResultList()).thenReturn(categories);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            new HomeServlet().doGet(request, response);
        }

        verify(request).setAttribute("featuredTours", featured);
        verify(request).setAttribute("categories", categories);
        verify(request).setAttribute("homeDataLoaded", Boolean.TRUE);
        verify(homeDispatcher).forward(request, response);
        verify(em).close();
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_PUB_02: PromotionsServlet tải danh sách khuyến mãi sang promotions.jsp")
    void shouldLoadPromotionsList() throws Exception {
        EntityManager em = mock(EntityManager.class);
        RequestDispatcher promoDispatcher = mock(RequestDispatcher.class);
        when(request.getRequestDispatcher("/WEB-INF/views/public/promotions.jsp")).thenReturn(promoDispatcher);

        @SuppressWarnings("unchecked")
        TypedQuery<Promotion> promoQ = mock(TypedQuery.class);
        List<Promotion> list = List.of(Promotion.builder().promotionID(1).promotionName("Hè 2026").build());
        when(em.createQuery(startsWith("SELECT p FROM Promotion"), eq(Promotion.class))).thenReturn(promoQ);
        when(promoQ.getResultList()).thenReturn(list);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            new PromotionsServlet().doGet(request, response);
        }

        verify(request).setAttribute("promotions", list);
        verify(promoDispatcher).forward(request, response);
        verify(em).close();
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_PUB_03: ContactServlet báo lỗi khi thiếu họ tên, email hoặc nội dung")
    void shouldValidateRequiredFieldsOnContactPost() throws Exception {
        RequestDispatcher contactDispatcher = mock(RequestDispatcher.class);
        when(request.getRequestDispatcher("/WEB-INF/views/public/contact.jsp")).thenReturn(contactDispatcher);
        when(request.getParameter("fullName")).thenReturn(" ");
        when(request.getParameter("email")).thenReturn("guest@mail.com");
        when(request.getParameter("message")).thenReturn("Cần tư vấn tour");

        new ContactServlet().doPost(request, response);

        verify(request).setAttribute(eq("errorMessage"), contains("điền đầy đủ"));
        verify(contactDispatcher).forward(request, response);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_PUB_04: ContactServlet ghi nhận yêu cầu tư vấn hợp lệ và giữ thông báo thành công")
    void shouldAcceptValidContactSubmission() throws Exception {
        RequestDispatcher contactDispatcher = mock(RequestDispatcher.class);
        when(request.getRequestDispatcher("/WEB-INF/views/public/contact.jsp")).thenReturn(contactDispatcher);
        when(request.getParameter("fullName")).thenReturn("Lê Minh Tuấn");
        when(request.getParameter("email")).thenReturn("tuan@mail.com");
        when(request.getParameter("phone")).thenReturn("0909123456");
        when(request.getParameter("message")).thenReturn("Tôi muốn hỏi lịch trình Đà Nẵng.");

        new ContactServlet().doPost(request, response);

        verify(request).setAttribute(eq("successMessage"), contains("Lê Minh Tuấn"));
        verify(contactDispatcher).forward(request, response);
    }
}
