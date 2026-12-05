package com.TravelBooking.servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.LockModeType;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.TravelBooking.entity.Account;
import com.TravelBooking.entity.Booking;
import com.TravelBooking.entity.BookingDetail;
import com.TravelBooking.entity.Customer;
import com.TravelBooking.entity.Payment;
import com.TravelBooking.entity.Tour;
import com.TravelBooking.utils.CsrfUtil;
import com.TravelBooking.utils.JpaUtil;

@WebServlet(urlPatterns = {"/booking", "/checkout"})
public class BookingCheckoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String CHECKOUT_VIEW = "/WEB-INF/views/booking/booking.jsp";
    private static final String SUCCESS_VIEW = "/WEB-INF/views/booking/booking-successess.jsp";
    private static final String FAIL_VIEW = "/WEB-INF/views/booking/booking-fail.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Account user = signedInUser(request, response);
        if (user == null) return;
        Integer tourId = number(request.getParameter("tourId"));
        int quantity = positive(request.getParameter("quantity"), 1);
        EntityManager em = JpaUtil.getEntityManager();
        try {
            Tour tour = tourId == null ? null : em.find(Tour.class, tourId);
            if (!available(tour)) {
                showFailure(request, response, "Tour không tồn tại, đã bị ẩn hoặc hết chỗ.", null);
                return;
            }
            quantity = Math.min(quantity, tour.getAvailableSeats());
            Customer customer = customer(em, user.getAccountID());
            request.setAttribute("tour", tour);
            request.setAttribute("quantity", quantity);
            request.setAttribute("customer", customer);
            request.setAttribute("totalAmount", tour.getPrice().multiply(BigDecimal.valueOf(quantity)));
            request.setAttribute("csrfToken", CsrfUtil.token(request));
            request.getRequestDispatcher(CHECKOUT_VIEW).forward(request, response);
        } finally {
            em.close();
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        Account user = signedInUser(request, response);
        if (user == null) return;
        if (!CsrfUtil.isValid(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Phiên thanh toán không hợp lệ");
            return;
        }
        Integer tourId = number(request.getParameter("tourId"));
        int quantity = positive(request.getParameter("quantity"), 0);
        String method = text(request.getParameter("paymentMethod"));
        if (tourId == null || quantity < 1 || !method.matches("vnpay|momo|banking|cash")) {
            showFailure(request, response, "Thông tin thanh toán không hợp lệ.", null);
            return;
        }

        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Tour tour = em.find(Tour.class, tourId, LockModeType.PESSIMISTIC_WRITE);
            if (!available(tour) || tour.getAvailableSeats() < quantity) {
                throw new IllegalArgumentException("Tour không còn đủ chỗ cho số lượng bạn chọn.");
            }
            Customer customer = customer(em, user.getAccountID());
            if (customer == null) throw new IllegalArgumentException("Tài khoản chưa có hồ sơ khách hàng.");
            BigDecimal total = tour.getPrice().multiply(BigDecimal.valueOf(quantity));
            Booking booking = Booking.builder().bookingDate(new Date()).totalAmount(total)
                    .status("Confirmed").customer(customer).build();
            em.persist(booking);
            em.persist(BookingDetail.builder().booking(booking).tour(tour)
                    .quantity(quantity).unitPrice(tour.getPrice()).build());
            em.persist(Payment.builder().booking(booking).paymentDate(new Date())
                    .paymentMethod(methodName(method)).paymentStatus("Paid").build());
            tour.setAvailableSeats(tour.getAvailableSeats() - quantity);
            tx.commit();
            Receipt receipt = new Receipt(booking.getBookingID(), customer.getFullName(),
                    customer.getPhone(), user.getEmail(), tour.getTourName(),
                    tour.getDepartureDate(), quantity, methodName(method), total);
            request.setAttribute("receipt", receipt);
            request.getRequestDispatcher(SUCCESS_VIEW).forward(request, response);
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            getServletContext().log("Checkout failed", e);
            showFailure(request, response, e.getMessage() == null
                    ? "Không thể hoàn tất thanh toán." : e.getMessage(), tourId);
        } finally {
            em.close();
        }
    }

    private Account signedInUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        Object value = session == null ? null : session.getAttribute("user");
        if (!(value instanceof Account)) {
            String target = request.getContextPath() + "/login?required=booking";
            response.sendRedirect(target);
            return null;
        }
        return (Account) value;
    }

    private static Customer customer(EntityManager em, Integer accountId) {
        if (accountId == null) return null;
        return em.createQuery("SELECT c FROM Customer c WHERE c.account.accountID=:id",
                Customer.class).setParameter("id", accountId).getResultStream()
                .findFirst().orElse(null);
    }

    private void showFailure(HttpServletRequest request, HttpServletResponse response,
            String message, Integer tourId) throws ServletException, IOException {
        request.setAttribute("errorMessage", message);
        request.setAttribute("tourId", tourId);
        request.getRequestDispatcher(FAIL_VIEW).forward(request, response);
    }

    private static boolean available(Tour tour) {
        return tour != null && !Boolean.FALSE.equals(tour.getStatus())
                && tour.getAvailableSeats() != null && tour.getAvailableSeats() > 0;
    }

    private static String methodName(String method) {
        if ("momo".equals(method)) return "Ví MoMo";
        if ("banking".equals(method)) return "Chuyển khoản ngân hàng";
        if ("cash".equals(method)) return "Thanh toán tại văn phòng";
        return "VNPay";
    }

    private static String text(String value) { return value == null ? "" : value.trim(); }
    private static Integer number(String value) {
        try { return Integer.valueOf(text(value)); } catch (Exception e) { return null; }
    }
    private static int positive(String value, int fallback) {
        try { return Math.max(0, Integer.parseInt(text(value))); }
        catch (Exception e) { return fallback; }
    }

    public static final class Receipt {
        private final Integer bookingId; private final String customerName;
        private final String phone; private final String email; private final String tourName;
        private final Date departureDate; private final int quantity;
        private final String paymentMethod; private final BigDecimal totalAmount;
        Receipt(Integer bookingId,String customerName,String phone,String email,String tourName,
                Date departureDate,int quantity,String paymentMethod,BigDecimal totalAmount){this.bookingId=bookingId;this.customerName=customerName;this.phone=phone;this.email=email;this.tourName=tourName;this.departureDate=departureDate;this.quantity=quantity;this.paymentMethod=paymentMethod;this.totalAmount=totalAmount;}
        public Integer getBookingId(){return bookingId;} public String getCustomerName(){return customerName;}
        public String getPhone(){return phone;} public String getEmail(){return email;}
        public String getTourName(){return tourName;} public Date getDepartureDate(){return departureDate;}
        public int getQuantity(){return quantity;} public String getPaymentMethod(){return paymentMethod;}
        public BigDecimal getTotalAmount(){return totalAmount;}
    }
}
