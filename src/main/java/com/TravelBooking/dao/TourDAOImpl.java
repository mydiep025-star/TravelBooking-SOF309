package com.TravelBooking.dao;

import java.util.List;

import javax.persistence.EntityManager;

import com.TravelBooking.entity.Tour;
import com.TravelBooking.utils.JpaUtil;

public class TourDAOImpl
        extends AbstractDAO<Tour,Integer>
        implements TourDAO{

    @Override
    protected String getIdField() {
        return "tourID";
    }

    @Override
    public List<Tour> search(String keyword) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT t FROM Tour t "
                  + "WHERE t.tourName LIKE :kw "
                  + "OR t.destination LIKE :kw";

            return em.createQuery(jpql,Tour.class)
                    .setParameter("kw","%"+keyword+"%")
                    .getResultList();

        } finally {

            em.close();

        }

    }

    @Override
    public List<Tour> findByCategory(Integer categoryId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT t FROM Tour t "
                  + "WHERE t.category.categoryID=:id";

            return em.createQuery(jpql,Tour.class)
                    .setParameter("id",categoryId)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    @Override
    public List<Tour> findAvailableTours() {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT t FROM Tour t "
                  + "WHERE t.availableSeats > 0 "
                  + "AND (t.status = true OR t.status IS NULL)";

            return em.createQuery(jpql,Tour.class)
                    .getResultList();

        } finally {

            em.close();

        }

    }

}
