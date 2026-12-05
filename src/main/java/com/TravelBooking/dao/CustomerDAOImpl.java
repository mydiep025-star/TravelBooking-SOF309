package com.TravelBooking.dao;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;

import com.TravelBooking.entity.Customer;
import com.TravelBooking.utils.JpaUtil;

public class CustomerDAOImpl
        extends AbstractDAO<Customer, Integer>
        implements CustomerDAO{

    @Override
    protected String getIdField() {
        return "customerID";
    }

    @Override
    public Customer findByAccount(Integer accountId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT c FROM Customer c "
                  + "WHERE c.account.accountID=:id";

            return em.createQuery(jpql,Customer.class)
                    .setParameter("id", accountId)
                    .getSingleResult();

        } catch (NoResultException e) {

            return null;

        } finally {

            em.close();

        }

    }

    @Override
    public List<Customer> search(String keyword) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT c FROM Customer c "
                  + "WHERE c.fullName LIKE :kw "
                  + "OR c.phone LIKE :kw";

            return em.createQuery(jpql,Customer.class)
                    .setParameter("kw","%"+keyword+"%")
                    .getResultList();

        } finally {

            em.close();

        }

    }

}
