package com.TravelBooking.admin.servlet;

import com.TravelBooking.entity.Booking;
import com.TravelBooking.entity.BookingDetail;
import com.TravelBooking.entity.Promotion;
import com.TravelBooking.entity.Tour;
import com.TravelBooking.entity.TourCategory;
import com.TravelBooking.utils.JpaUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.TypedQuery;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("Unit Test - AdminPromotionServlet & AdminOperationsServlet")
class AdminPromotionAndOperationsServletTest {

    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private EntityManager em;
    private EntityTransaction tx;

    @BeforeEach
    void setUp() {
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        em = mock(EntityManager.class);
        tx = mock(EntityTransaction.class);

        when(request.getContextPath()).thenReturn("/TravelBooking");
        when(request.getSession()).thenReturn(session);
        when(request.getSession(true)).thenReturn(session);
        when(session.getAttribute("adminCsrfToken")).thenReturn("csrf-ok");
        when(request.getParameter("csrfToken")).thenReturn("csrf-ok");
        when(em.getTransaction()).thenReturn(tx);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_PROMO_01: Từ chối tạo khuyến mãi khi mức giảm ngoài khoảng 1..100%")
    void shouldRejectInvalidDiscountPercent() throws Exception {
        AdminPromotionServlet servlet = new AdminPromotionServlet();
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("promotionName")).thenReturn("Sale He 2026");
        when(request.getParameter("discountPercent")).thenReturn("150");
        when(tx.isActive()).thenReturn(true);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doPost(request, response);
        }

        verify(tx).rollback();
        verify(session).setAttribute(eq("promotionError"), contains("Mức giảm phải từ 1 đến 100%"));
        verify(response).sendRedirect("/TravelBooking/admin/promotions");
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_PROMO_02: Tạo mới khuyến mãi hợp lệ thành công")
    void shouldCreateValidPromotion() throws Exception {
        AdminPromotionServlet servlet = new AdminPromotionServlet();
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("promotionName")).thenReturn("Uu dai thu");
        when(request.getParameter("discountPercent")).thenReturn("20");
        when(request.getParameter("startDate")).thenReturn("2026-09-01");
        when(request.getParameter("endDate")).thenReturn("2026-09-30");

        @SuppressWarnings("unchecked")
        TypedQuery<Long> dupQuery = mock(TypedQuery.class);
        when(em.createQuery(contains("SELECT COUNT(x) FROM Promotion"), eq(Long.class))).thenReturn(dupQuery);
        when(dupQuery.setParameter(anyString(), any())).thenReturn(dupQuery);
        when(dupQuery.getSingleResult()).thenReturn(0L);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doPost(request, response);
        }

        verify(em).persist(any(Promotion.class));
        verify(tx).commit();
        verify(session).setAttribute("promotionSuccess", "Cập nhật khuyến mãi thành công.");
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_PROMO_03: Không cho xóa khuyến mãi đang được áp dụng cho tour")
    void shouldPreventDeletingUsedPromotion() throws Exception {
        AdminPromotionServlet servlet = new AdminPromotionServlet();
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("12");
        when(em.find(Promotion.class, 12)).thenReturn(Promotion.builder().promotionID(12).build());

        @SuppressWarnings("unchecked")
        TypedQuery<Long> usedQuery = mock(TypedQuery.class);
        when(em.createQuery(contains("TourPromotion"), eq(Long.class))).thenReturn(usedQuery);
        when(usedQuery.setParameter("id", 12)).thenReturn(usedQuery);
        when(usedQuery.getSingleResult()).thenReturn(2L);
        when(tx.isActive()).thenReturn(true);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doPost(request, response);
        }

        verify(tx).rollback();
        verify(em, never()).remove(any());
        verify(session).setAttribute(eq("promotionError"), contains("đang được áp dụng"));
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_ADMIN_TOUR_01: AdminOperationsServlet từ chối lưu tour khi ngày về trước ngày khởi hành")
    void shouldRejectTourWhenReturnDateBeforeDepartureDate() throws Exception {
        AdminOperationsServlet servlet = new AdminOperationsServlet();
        when(request.getServletPath()).thenReturn("/admin/tours");
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("tourName")).thenReturn("Tour Ha Long");
        when(request.getParameter("departureLocation")).thenReturn("Ha Noi");
        when(request.getParameter("destination")).thenReturn("Quang Ninh");
        when(request.getParameter("duration")).thenReturn("2");
        when(request.getParameter("price")).thenReturn("1990000");
        when(request.getParameter("availableSeats")).thenReturn("20");
        when(request.getParameter("departureDate")).thenReturn("2026-10-15");
        when(request.getParameter("returnDate")).thenReturn("2026-10-10");
        when(request.getParameter("categoryId")).thenReturn("1");
        when(em.find(TourCategory.class, 1)).thenReturn(new TourCategory());
        when(tx.isActive()).thenReturn(true);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doPost(request, response);
        }

        verify(tx).rollback();
        verify(em, never()).persist(any(Tour.class));
        verify(session).setAttribute(eq("operationError"), contains("Ngày về phải sau ngày khởi hành"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "101", "200"})
    @Tag("regression")
    @DisplayName("TC_PROMO_04: BVA từ chối mức giảm ngoài biên [1..100]")
    void shouldRejectOutOfRangeDiscountBoundaries(String invalidDiscount) throws Exception {
        AdminPromotionServlet servlet = new AdminPromotionServlet();
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("promotionName")).thenReturn("Bien Gia");
        when(request.getParameter("discountPercent")).thenReturn(invalidDiscount);
        when(tx.isActive()).thenReturn(true);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doPost(request, response);
        }

        verify(tx).rollback();
        verify(session).setAttribute(eq("promotionError"), contains("Mức giảm phải từ 1 đến 100%"));
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_PROMO_05: Từ chối tạo khuyến mãi trùng tên")
    void shouldRejectDuplicatePromotionName() throws Exception {
        AdminPromotionServlet servlet = new AdminPromotionServlet();
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("promotionName")).thenReturn("Uu dai he");
        when(request.getParameter("discountPercent")).thenReturn("25");
        when(tx.isActive()).thenReturn(true);

        @SuppressWarnings("unchecked")
        TypedQuery<Long> dupQuery = mock(TypedQuery.class);
        when(em.createQuery(contains("SELECT COUNT(x) FROM Promotion"), eq(Long.class))).thenReturn(dupQuery);
        when(dupQuery.setParameter(anyString(), any())).thenReturn(dupQuery);
        when(dupQuery.getSingleResult()).thenReturn(1L);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doPost(request, response);
        }

        verify(tx).rollback();
        verify(session).setAttribute(eq("promotionError"), contains("Tên khuyến mãi đã tồn tại"));
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_PROMO_06: Từ chối khuyến mãi khi ngày kết thúc trước ngày bắt đầu")
    void shouldRejectPromotionWhenEndDateBeforeStartDate() throws Exception {
        AdminPromotionServlet servlet = new AdminPromotionServlet();
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("promotionName")).thenReturn("Uu dai tet");
        when(request.getParameter("discountPercent")).thenReturn("15");
        when(request.getParameter("startDate")).thenReturn("2026-12-20");
        when(request.getParameter("endDate")).thenReturn("2026-12-10");
        when(tx.isActive()).thenReturn(true);

        @SuppressWarnings("unchecked")
        TypedQuery<Long> dupQuery = mock(TypedQuery.class);
        when(em.createQuery(contains("SELECT COUNT(x) FROM Promotion"), eq(Long.class))).thenReturn(dupQuery);
        when(dupQuery.setParameter(anyString(), any())).thenReturn(dupQuery);
        when(dupQuery.getSingleResult()).thenReturn(0L);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doPost(request, response);
        }

        verify(tx).rollback();
        verify(session).setAttribute(eq("promotionError"), contains("Ngày kết thúc phải sau hoặc bằng ngày bắt đầu"));
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_PROMO_07: Xóa khuyến mãi chưa gắn tour thành công và trả 403 khi sai CSRF")
    void shouldDeleteUnusedPromotionAndRejectBadCsrf() throws Exception {
        AdminPromotionServlet servlet = new AdminPromotionServlet();
        Promotion unused = Promotion.builder().promotionID(20).promotionName("Temp Promo").build();
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("20");
        when(em.find(Promotion.class, 20)).thenReturn(unused);

        @SuppressWarnings("unchecked")
        TypedQuery<Long> usedQuery = mock(TypedQuery.class);
        when(em.createQuery(contains("TourPromotion"), eq(Long.class))).thenReturn(usedQuery);
        when(usedQuery.setParameter("id", 20)).thenReturn(usedQuery);
        when(usedQuery.getSingleResult()).thenReturn(0L);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doPost(request, response);
        }

        verify(em).remove(unused);
        verify(tx).commit();
        verify(session).setAttribute("promotionSuccess", "Cập nhật khuyến mãi thành công.");

        when(request.getParameter("csrfToken")).thenReturn("tampered");
        servlet.doPost(request, response);
        verify(response).sendError(403, "Phiên làm việc không hợp lệ");
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_ADMIN_TOUR_02: AdminOperationsServlet tạo tour hợp lệ thành công")
    void shouldCreateValidTour() throws Exception {
        AdminOperationsServlet servlet = new AdminOperationsServlet();
        TourCategory category = new TourCategory();
        category.setCategoryID(1);
        category.setCategoryName("Biển Đảo");

        when(request.getServletPath()).thenReturn("/admin/tours");
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("tourName")).thenReturn("Tour Phu Quoc 4N3D");
        when(request.getParameter("departureLocation")).thenReturn("TP.HCM");
        when(request.getParameter("destination")).thenReturn("Phú Quốc");
        when(request.getParameter("duration")).thenReturn("4");
        when(request.getParameter("price")).thenReturn("4500000");
        when(request.getParameter("availableSeats")).thenReturn("25");
        when(request.getParameter("departureDate")).thenReturn("2026-10-10");
        when(request.getParameter("returnDate")).thenReturn("2026-10-13");
        when(request.getParameter("categoryId")).thenReturn("1");
        when(request.getParameter("status")).thenReturn("on");
        when(em.find(TourCategory.class, 1)).thenReturn(category);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doPost(request, response);
        }

        verify(em).persist(any(Tour.class));
        verify(tx).commit();
        verify(session).setAttribute("operationSuccess", "Cập nhật dữ liệu thành công.");
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_ADMIN_TOUR_03: Không cho xóa tour đã có booking và kiểm tra trạng thái booking")
    void shouldPreventDeletingBookedTourAndValidateBookingStatus() throws Exception {
        AdminOperationsServlet servlet = new AdminOperationsServlet();
        Tour bookedTour = Tour.builder().tourID(3).tourName("Tour Da Dat")
                .bookingDetails(List.of(new BookingDetail())).build();

        when(request.getServletPath()).thenReturn("/admin/tours");
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("3");
        when(em.find(Tour.class, 3)).thenReturn(bookedTour);
        when(tx.isActive()).thenReturn(true);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doPost(request, response);
        }

        verify(tx).rollback();
        verify(em, never()).remove(any());
        verify(session).setAttribute(eq("operationError"), contains("Tour đã có booking"));

        // Kiểm tra cập nhật trạng thái booking hợp lệ
        Booking booking = Booking.builder().bookingID(8).status("Pending").build();
        when(request.getServletPath()).thenReturn("/admin/bookings");
        when(request.getParameter("id")).thenReturn("8");
        when(request.getParameter("status")).thenReturn("Confirmed");
        when(em.find(Booking.class, 8)).thenReturn(booking);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doPost(request, response);
        }

        assertEquals("Confirmed", booking.getStatus());
        verify(tx).commit();
    }
}
