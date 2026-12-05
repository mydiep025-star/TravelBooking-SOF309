package com.TravelBooking.servlet;

import com.TravelBooking.entity.Account;
import com.TravelBooking.entity.Booking;
import com.TravelBooking.entity.BookingDetail;
import com.TravelBooking.entity.Customer;
import com.TravelBooking.entity.Payment;
import com.TravelBooking.entity.Tour;
import com.TravelBooking.utils.CsrfUtil;
import com.TravelBooking.utils.JpaUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.LockModeType;
import javax.persistence.TypedQuery;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.Date;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("Unit Test - BookingCheckoutServlet")
class BookingCheckoutServletTest {

    private BookingCheckoutServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private EntityManager em;
    private EntityTransaction tx;
    private RequestDispatcher checkoutDispatcher;
    private RequestDispatcher successDispatcher;
    private RequestDispatcher failDispatcher;

    @BeforeEach
    void setUp() throws Exception {
        servlet = new BookingCheckoutServlet();
        ServletConfig config = mock(ServletConfig.class);
        ServletContext context = mock(ServletContext.class);
        when(config.getServletContext()).thenReturn(context);
        servlet.init(config);

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        em = mock(EntityManager.class);
        tx = mock(EntityTransaction.class);
        checkoutDispatcher = mock(RequestDispatcher.class);
        successDispatcher = mock(RequestDispatcher.class);
        failDispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("/TravelBooking");
        when(request.getRequestDispatcher("/WEB-INF/views/booking/booking.jsp")).thenReturn(checkoutDispatcher);
        when(request.getRequestDispatcher("/WEB-INF/views/booking/booking-successess.jsp")).thenReturn(successDispatcher);
        when(request.getRequestDispatcher("/WEB-INF/views/booking/booking-fail.jsp")).thenReturn(failDispatcher);
        when(em.getTransaction()).thenReturn(tx);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_BOOK_01: doGet chưa đăng nhập chuyển hướng về /login?required=booking")
    void shouldRedirectToLoginWhenNotSignedIn() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        servlet.doGet(request, response);

        verify(response).sendRedirect("/TravelBooking/login?required=booking");
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_BOOK_02: doGet tour hợp lệ tính đúng tổng tiền và giới hạn quantity <= availableSeats")
    void shouldCalculateTotalAmountAndCapQuantityOnDoGet() throws Exception {
        Account user = Account.builder().accountID(1).email("cus@mail.com").build();
        Customer customer = Customer.builder().customerID(10).fullName("Le Minh").phone("0901234567").account(user).build();
        Tour tour = Tour.builder().tourID(5).tourName("Da Nang 3N2D").price(new BigDecimal("2500000"))
                .availableSeats(3).status(true).build();

        when(request.getSession(false)).thenReturn(session);
        when(request.getSession(true)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(user);
        when(request.getParameter("tourId")).thenReturn("5");
        when(request.getParameter("quantity")).thenReturn("10"); // vượt quá 3 chỗ

        @SuppressWarnings("unchecked")
        TypedQuery<Customer> query = mock(TypedQuery.class);
        when(em.find(Tour.class, 5)).thenReturn(tour);
        when(em.createQuery(anyString(), eq(Customer.class))).thenReturn(query);
        when(query.setParameter("id", 1)).thenReturn(query);
        when(query.getResultStream()).thenReturn(Stream.of(customer));

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doGet(request, response);
        }

        verify(request).setAttribute("quantity", 3);
        verify(request).setAttribute("totalAmount", new BigDecimal("7500000"));
        verify(checkoutDispatcher).forward(request, response);
        verify(em).close();
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_BOOK_03: doPost sai CSRF token trả về HTTP 403")
    void shouldReturn403WhenCsrfInvalid() throws Exception {
        Account user = Account.builder().accountID(1).build();
        when(request.getSession(false)).thenReturn(session);
        when(request.getSession(true)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(user);
        when(session.getAttribute("adminCsrfToken")).thenReturn("real-token");
        when(request.getParameter("csrfToken")).thenReturn("fake-token");

        servlet.doPost(request, response);

        verify(response).sendError(eq(HttpServletResponse.SC_FORBIDDEN), anyString());
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_BOOK_04: doPost không đủ chỗ sẽ rollback transaction và forward trang thất bại")
    void shouldRollbackWhenSeatsInsufficient() throws Exception {
        Account user = Account.builder().accountID(1).build();
        Tour tour = Tour.builder().tourID(5).availableSeats(1).status(true).price(new BigDecimal("1000000")).build();

        when(request.getSession(false)).thenReturn(session);
        when(request.getSession(true)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(user);
        when(session.getAttribute("adminCsrfToken")).thenReturn("valid-token");
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(request.getParameter("tourId")).thenReturn("5");
        when(request.getParameter("quantity")).thenReturn("4");
        when(request.getParameter("paymentMethod")).thenReturn("vnpay");

        when(em.find(Tour.class, 5, LockModeType.PESSIMISTIC_WRITE)).thenReturn(tour);
        when(tx.isActive()).thenReturn(true);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doPost(request, response);
        }

        verify(tx).rollback();
        verify(request).setAttribute(eq("errorMessage"), contains("không còn đủ chỗ"));
        verify(failDispatcher).forward(request, response);
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_BOOK_05: doPost thanh toán thành công trừ số chỗ, persist Booking/Payment và hiển thị hóa đơn")
    void shouldCompleteBookingAndDeductSeats() throws Exception {
        Account user = Account.builder().accountID(1).email("traveler@mail.com").build();
        Customer customer = Customer.builder().customerID(10).fullName("Tran Binh").phone("0911223344").account(user).build();
        Tour tour = Tour.builder().tourID(5).tourName("Phu Quoc 4N3D").departureDate(new Date())
                .price(new BigDecimal("3000000")).availableSeats(5).status(true).build();

        when(request.getSession(false)).thenReturn(session);
        when(request.getSession(true)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(user);
        when(session.getAttribute("adminCsrfToken")).thenReturn("valid-token");
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(request.getParameter("tourId")).thenReturn("5");
        when(request.getParameter("quantity")).thenReturn("2");
        when(request.getParameter("paymentMethod")).thenReturn("momo");

        @SuppressWarnings("unchecked")
        TypedQuery<Customer> query = mock(TypedQuery.class);
        when(em.find(Tour.class, 5, LockModeType.PESSIMISTIC_WRITE)).thenReturn(tour);
        when(em.createQuery(anyString(), eq(Customer.class))).thenReturn(query);
        when(query.setParameter("id", 1)).thenReturn(query);
        when(query.getResultStream()).thenReturn(Stream.of(customer));

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doPost(request, response);
        }

        assertEquals(3, tour.getAvailableSeats());
        verify(em).persist(any(Booking.class));
        verify(em).persist(any(BookingDetail.class));
        verify(em).persist(any(Payment.class));
        verify(tx).commit();
        verify(request).setAttribute(eq("receipt"), any(BookingCheckoutServlet.Receipt.class));
        verify(successDispatcher).forward(request, response);
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_BOOK_06: doGet tour không tồn tại hoặc hết chỗ chuyển sang trang booking-fail.jsp")
    void shouldForwardToFailViewWhenTourUnavailableOnDoGet() throws Exception {
        Account user = Account.builder().accountID(1).build();
        Tour soldOutTour = Tour.builder().tourID(9).availableSeats(0).status(true).build();

        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(user);
        when(request.getParameter("tourId")).thenReturn("9");
        when(em.find(Tour.class, 9)).thenReturn(soldOutTour);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doGet(request, response);
        }

        verify(request).setAttribute(eq("errorMessage"), contains("hết chỗ"));
        verify(failDispatcher).forward(request, response);
        verify(em).close();
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_BOOK_07: doPost phương thức thanh toán không hợp lệ bị từ chối trước khi mở transaction")
    void shouldRejectInvalidPaymentMethodOnDoPost() throws Exception {
        Account user = Account.builder().accountID(1).build();
        when(request.getSession(false)).thenReturn(session);
        when(request.getSession(true)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(user);
        when(session.getAttribute("adminCsrfToken")).thenReturn("valid-token");
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(request.getParameter("tourId")).thenReturn("5");
        when(request.getParameter("quantity")).thenReturn("2");
        when(request.getParameter("paymentMethod")).thenReturn("crypto");

        servlet.doPost(request, response);

        verify(request).setAttribute("errorMessage", "Thông tin thanh toán không hợp lệ.");
        verify(failDispatcher).forward(request, response);
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_BOOK_08: doPost tài khoản chưa có hồ sơ Customer sẽ rollback transaction")
    void shouldRollbackWhenCustomerProfileMissing() throws Exception {
        Account user = Account.builder().accountID(99).build();
        Tour tour = Tour.builder().tourID(5).availableSeats(5).status(true).price(new BigDecimal("1500000")).build();

        when(request.getSession(false)).thenReturn(session);
        when(request.getSession(true)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(user);
        when(session.getAttribute("adminCsrfToken")).thenReturn("valid-token");
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(request.getParameter("tourId")).thenReturn("5");
        when(request.getParameter("quantity")).thenReturn("1");
        when(request.getParameter("paymentMethod")).thenReturn("vnpay");

        @SuppressWarnings("unchecked")
        TypedQuery<Customer> query = mock(TypedQuery.class);
        when(em.find(Tour.class, 5, LockModeType.PESSIMISTIC_WRITE)).thenReturn(tour);
        when(em.createQuery(anyString(), eq(Customer.class))).thenReturn(query);
        when(query.setParameter("id", 99)).thenReturn(query);
        when(query.getResultStream()).thenReturn(Stream.empty());
        when(tx.isActive()).thenReturn(true);

        try (MockedStatic<JpaUtil> jpa = mockStatic(JpaUtil.class)) {
            jpa.when(JpaUtil::getEntityManager).thenReturn(em);
            servlet.doPost(request, response);
        }

        verify(tx).rollback();
        verify(request).setAttribute(eq("errorMessage"), contains("hồ sơ khách hàng"));
        verify(failDispatcher).forward(request, response);
    }

    @Test
    @Tag("regression")
    @DisplayName("TC_BOOK_09: doPost khi quantity=0 hoặc âm bị từ chối thông tin không hợp lệ")
    void shouldRejectZeroOrNegativeQuantityOnDoPost() throws Exception {
        Account user = Account.builder().accountID(1).build();
        when(request.getSession(false)).thenReturn(session);
        when(request.getSession(true)).thenReturn(session);
        when(session.getAttribute("user")).thenReturn(user);
        when(session.getAttribute("adminCsrfToken")).thenReturn("valid-token");
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(request.getParameter("tourId")).thenReturn("5");
        when(request.getParameter("quantity")).thenReturn("-2");
        when(request.getParameter("paymentMethod")).thenReturn("cash");

        servlet.doPost(request, response);

        verify(request).setAttribute("errorMessage", "Thông tin thanh toán không hợp lệ.");
        verify(failDispatcher).forward(request, response);
    }
}
