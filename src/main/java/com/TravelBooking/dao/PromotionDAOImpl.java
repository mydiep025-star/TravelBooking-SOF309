package com.TravelBooking.dao;

import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;

import com.TravelBooking.entity.Promotion;
import com.TravelBooking.utils.JpaUtil;

public class PromotionDAOImpl
        extends AbstractDAO<Promotion, Integer>
        implements PromotionDAO {

    @Override
    protected String getIdField() {
        return "promotionID";
    }

    @Override
    public Promotion findByName(String name) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT p FROM Promotion p "
                  + "WHERE p.promotionName=:name";

            return em.createQuery(jpql, Promotion.class)
                    .setParameter("name", name)
                    .getSingleResult();

        } catch (NoResultException e) {

            return null;

        } finally {

            em.close();

        }

    }

    @Override
    public List<Promotion> findActivePromotion() {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT p FROM Promotion p "
                  + "WHERE CURRENT_DATE BETWEEN p.startDate AND p.endDate";

            return em.createQuery(jpql, Promotion.class)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    @Override
    public List<Promotion> findExpiredPromotion() {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT p FROM Promotion p "
                  + "WHERE p.endDate < CURRENT_DATE";

            return em.createQuery(jpql, Promotion.class)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    @Override
    public List<Promotion> findBetweenDate(Date startDate,
                                           Date endDate) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT p FROM Promotion p "
                  + "WHERE p.startDate>=:start "
                  + "AND p.endDate<=:end";

            return em.createQuery(jpql, Promotion.class)
                    .setParameter("start", startDate)
                    .setParameter("end", endDate)
                    .getResultList();

        } finally {

            em.close();

        }

    }

}
