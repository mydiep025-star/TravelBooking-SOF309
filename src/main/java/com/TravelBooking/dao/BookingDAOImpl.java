package com.TravelBooking.dao;

import java.util.List;

import javax.persistence.EntityManager;

import com.TravelBooking.entity.Booking;
import com.TravelBooking.utils.JpaUtil;

public class BookingDAOImpl
        extends AbstractDAO<Booking, Integer>
        implements BookingDAO {

    @Override
    protected String getIdField() {
        return "bookingID";
    }

    @Override
    public List<Booking> findByCustomer(Integer customerId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT b FROM Booking b "
                  + "WHERE b.customer.customerID = :customerId "
                  + "ORDER BY b.bookingDate DESC";

            return em.createQuery(jpql, Booking.class)
                    .setParameter("customerId", customerId)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    @Override
    public List<Booking> findByStatus(String status) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT b FROM Booking b "
                  + "WHERE b.status = :status "
                  + "ORDER BY b.bookingDate DESC";

            return em.createQuery(jpql, Booking.class)
                    .setParameter("status", status)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    @Override
    public List<Booking> findByBookingDate() {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT b FROM Booking b "
                  + "ORDER BY b.bookingDate DESC";

            return em.createQuery(jpql, Booking.class)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    /**
     * Danh sách booking của khách hàng theo trạng thái.
     */
    public List<Booking> findByCustomerAndStatus(Integer customerId, String status) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT b FROM Booking b "
                  + "WHERE b.customer.customerID = :customerId "
                  + "AND b.status = :status "
                  + "ORDER BY b.bookingDate DESC";

            return em.createQuery(jpql, Booking.class)
                    .setParameter("customerId", customerId)
                    .setParameter("status", status)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    /**
     * Booking mới nhất.
     */
    public Booking findLatestBooking() {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT b FROM Booking b "
                  + "ORDER BY b.bookingID DESC";

            List<Booking> list = em.createQuery(jpql, Booking.class)
                    .setMaxResults(1)
                    .getResultList();

            return list.isEmpty() ? null : list.get(0);

        } finally {

            em.close();

        }

    }

    /**
     * Tổng số booking.
     */
    public Long countBooking() {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT COUNT(b) FROM Booking b";

            return em.createQuery(jpql, Long.class)
                    .getSingleResult();

        } finally {

            em.close();

        }

    }

    /**
     * Booking theo khoảng ngày.
     */
    public List<Booking> findBetweenDate(java.util.Date from,
                                         java.util.Date to) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT b FROM Booking b "
                  + "WHERE b.bookingDate BETWEEN :from AND :to "
                  + "ORDER BY b.bookingDate DESC";

            return em.createQuery(jpql, Booking.class)
                    .setParameter("from", from)
                    .setParameter("to", to)
                    .getResultList();

        } finally {

            em.close();

        }

    }

}
