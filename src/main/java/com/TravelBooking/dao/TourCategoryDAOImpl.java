package com.TravelBooking.dao;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;

import com.TravelBooking.entity.TourCategory;
import com.TravelBooking.utils.JpaUtil;

public class TourCategoryDAOImpl
        extends AbstractDAO<TourCategory,Integer>
        implements TourCategoryDAO{

    @Override
    protected String getIdField() {
        return "categoryID";
    }

    @Override
    public TourCategory findByName(String name) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT t FROM TourCategory t "
                  + "WHERE t.categoryName=:name";

            return em.createQuery(jpql,TourCategory.class)
                    .setParameter("name",name)
                    .getSingleResult();

        } catch (NoResultException e) {

            return null;

        } finally {

            em.close();

        }

    }

}
