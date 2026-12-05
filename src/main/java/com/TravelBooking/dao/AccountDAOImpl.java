package com.TravelBooking.dao;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;

import com.TravelBooking.entity.Account;
import com.TravelBooking.utils.JpaUtil;
import com.TravelBooking.utils.PasswordUtil;

public class AccountDAOImpl extends AbstractDAO<Account, Integer>
        implements AccountDAO {

    @Override
    protected String getIdField() {
        return "accountID";
    }

    @Override
    public Account login(String username, String password) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT a FROM Account a " +
                    "WHERE (a.username = :identity OR LOWER(a.email) = LOWER(:identity)) " +
                    "AND a.status = true";

            Account account = em.createQuery(jpql, Account.class)
                    .setParameter("identity", username)
                    .getSingleResult();
            return PasswordUtil.verify(password, account.getPassword())
                    ? account : null;

        } catch (NoResultException e) {

            return null;

        } finally {

            em.close();

        }
    }

    @Override
    public Account findByUsername(String username) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT a FROM Account a " +
                    "WHERE a.username = :username";

            return em.createQuery(jpql, Account.class)
                    .setParameter("username", username)
                    .getSingleResult();

        } catch (NoResultException e) {

            return null;

        } finally {

            em.close();

        }

    }

    @Override
    public Account findByEmail(String email) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT a FROM Account a " +
                    "WHERE a.email = :email";

            return em.createQuery(jpql, Account.class)
                    .setParameter("email", email)
                    .getSingleResult();

        } catch (NoResultException e) {

            return null;

        } finally {

            em.close();

        }

    }

}
