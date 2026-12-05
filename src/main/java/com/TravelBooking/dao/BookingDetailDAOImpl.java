package com.TravelBooking.dao;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;

import com.TravelBooking.entity.BookingDetail;
import com.TravelBooking.utils.JpaUtil;

public class BookingDetailDAOImpl
        extends AbstractDAO<BookingDetail, Integer>
        implements BookingDetailDAO {

    @Override
    protected String getIdField() {
        return "bookingDetailID";
    }

    @Override
    public List<BookingDetail> findByBooking(Integer bookingId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT bd FROM BookingDetail bd "
                  + "WHERE bd.booking.bookingID = :bookingId "
                  + "ORDER BY bd.bookingDetailID";

            return em.createQuery(jpql, BookingDetail.class)
                    .setParameter("bookingId", bookingId)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    @Override
    public List<BookingDetail> findByTour(Integer tourId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT bd FROM BookingDetail bd "
                  + "WHERE bd.tour.tourID = :tourId "
                  + "ORDER BY bd.bookingDetailID";

            return em.createQuery(jpql, BookingDetail.class)
                    .setParameter("tourId", tourId)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    @Override
    public BookingDetail findByBookingAndTour(Integer bookingId,
                                              Integer tourId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT bd FROM BookingDetail bd "
                  + "WHERE bd.booking.bookingID = :bookingId "
                  + "AND bd.tour.tourID = :tourId";

            return em.createQuery(jpql, BookingDetail.class)
                    .setParameter("bookingId", bookingId)
                    .setParameter("tourId", tourId)
                    .getSingleResult();

        } catch (NoResultException e) {

            return null;

        } finally {

            em.close();

        }

    }

    /**
     * Tổng số vé của một Booking
     */
    public Integer totalQuantity(Integer bookingId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT SUM(bd.quantity) "
                  + "FROM BookingDetail bd "
                  + "WHERE bd.booking.bookingID = :bookingId";

            Integer total = em.createQuery(jpql, Integer.class)
                    .setParameter("bookingId", bookingId)
                    .getSingleResult();

            return total == null ? 0 : total;

        } finally {

            em.close();

        }

    }

    /**
     * Tổng tiền của một Booking
     */
    public Double totalAmount(Integer bookingId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT SUM(bd.quantity * bd.unitPrice) "
                  + "FROM BookingDetail bd "
                  + "WHERE bd.booking.bookingID = :bookingId";

            Double total = em.createQuery(jpql, Double.class)
                    .setParameter("bookingId", bookingId)
                    .getSingleResult();

            return total == null ? 0.0 : total;

        } finally {

            em.close();

        }

    }

    /**
     * Kiểm tra Tour đã có trong Booking chưa
     */
    public boolean exists(Integer bookingId, Integer tourId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT COUNT(bd) "
                  + "FROM BookingDetail bd "
                  + "WHERE bd.booking.bookingID = :bookingId "
                  + "AND bd.tour.tourID = :tourId";

            Long count = em.createQuery(jpql, Long.class)
                    .setParameter("bookingId", bookingId)
                    .setParameter("tourId", tourId)
                    .getSingleResult();

            return count > 0;

        } finally {

            em.close();

        }

    }

}
