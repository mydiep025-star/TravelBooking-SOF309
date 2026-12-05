package com.TravelBooking.dao;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;

import com.TravelBooking.entity.TourPromotion;
import com.TravelBooking.entity.TourPromotionId;
import com.TravelBooking.utils.JpaUtil;

public class TourPromotionDAOImpl
        extends AbstractDAO<TourPromotion, TourPromotionId>
        implements TourPromotionDAO {

    @Override
    protected String getIdField() {
        return "id";
    }

    @Override
    public List<TourPromotion> findByTour(Integer tourId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT tp FROM TourPromotion tp "
                  + "WHERE tp.tour.tourID = :tourId";

            return em.createQuery(jpql, TourPromotion.class)
                    .setParameter("tourId", tourId)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    @Override
    public List<TourPromotion> findByPromotion(Integer promotionId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT tp FROM TourPromotion tp "
                  + "WHERE tp.promotion.promotionID = :promotionId";

            return em.createQuery(jpql, TourPromotion.class)
                    .setParameter("promotionId", promotionId)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    @Override
    public TourPromotion find(Integer tourId,
                              Integer promotionId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT tp FROM TourPromotion tp "
                  + "WHERE tp.tour.tourID = :tourId "
                  + "AND tp.promotion.promotionID = :promotionId";

            return em.createQuery(jpql, TourPromotion.class)
                    .setParameter("tourId", tourId)
                    .setParameter("promotionId", promotionId)
                    .getSingleResult();

        } catch (NoResultException e) {

            return null;

        } finally {

            em.close();

        }

    }

}