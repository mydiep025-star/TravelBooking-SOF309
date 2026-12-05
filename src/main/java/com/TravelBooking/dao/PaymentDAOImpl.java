package com.TravelBooking.dao;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;

import com.TravelBooking.entity.Payment;
import com.TravelBooking.utils.JpaUtil;

public class PaymentDAOImpl
        extends AbstractDAO<Payment, Integer>
        implements PaymentDAO {

    @Override
    protected String getIdField() {
        return "paymentID";
    }

    @Override
    public Payment findByBooking(Integer bookingId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT p FROM Payment p "
                  + "WHERE p.booking.bookingID = :bookingId";

            return em.createQuery(jpql, Payment.class)
                    .setParameter("bookingId", bookingId)
                    .getSingleResult();

        } catch (NoResultException e) {

            return null;

        } finally {

            em.close();

        }

    }

    @Override
    public List<Payment> findByStatus(String status) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT p FROM Payment p "
                  + "WHERE p.paymentStatus = :status "
                  + "ORDER BY p.paymentDate DESC";

            return em.createQuery(jpql, Payment.class)
                    .setParameter("status", status)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    @Override
    public List<Payment> findByMethod(String method) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT p FROM Payment p "
                  + "WHERE p.paymentMethod = :method "
                  + "ORDER BY p.paymentDate DESC";

            return em.createQuery(jpql, Payment.class)
                    .setParameter("method", method)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    @Override
    public List<Payment> findPaid() {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT p FROM Payment p "
                  + "WHERE p.paymentStatus = N'Đã thanh toán' "
                  + "ORDER BY p.paymentDate DESC";

            return em.createQuery(jpql, Payment.class)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    @Override
    public List<Payment> findUnpaid() {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT p FROM Payment p "
                  + "WHERE p.paymentStatus <> N'Đã thanh toán' "
                  + "ORDER BY p.paymentDate DESC";

            return em.createQuery(jpql, Payment.class)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    /**
     * Tổng số giao dịch
     */
    public Long countPayment() {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT COUNT(p) FROM Payment p";

            return em.createQuery(jpql, Long.class)
                    .getSingleResult();

        } finally {

            em.close();

        }

    }

    /**
     * Tổng doanh thu
     */
    public Double totalRevenue() {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT SUM(p.booking.totalAmount) "
                  + "FROM Payment p "
                  + "WHERE p.paymentStatus = N'Đã thanh toán'";

            Double total = em.createQuery(jpql, Double.class)
                    .getSingleResult();

            return total == null ? 0.0 : total;

        } finally {

            em.close();

        }

    }

    /**
     * Thanh toán theo khoảng thời gian
     */
    public List<Payment> findBetweenDate(java.util.Date from,
                                         java.util.Date to) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT p FROM Payment p "
                  + "WHERE p.paymentDate BETWEEN :from AND :to "
                  + "ORDER BY p.paymentDate DESC";

            return em.createQuery(jpql, Payment.class)
                    .setParameter("from", from)
                    .setParameter("to", to)
                    .getResultList();

        } finally {

            em.close();

        }

    }

}