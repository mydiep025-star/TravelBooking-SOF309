package com.TravelBooking.dao;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.NoResultException;

import com.TravelBooking.entity.Employee;
import com.TravelBooking.utils.JpaUtil;

public class EmployeeDAOImpl
        extends AbstractDAO<Employee,Integer>
        implements EmployeeDAO{

    @Override
    protected String getIdField() {
        return "employeeID";
    }

    @Override
    public Employee findByAccount(Integer accountId) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT e FROM Employee e "
                  + "WHERE e.account.accountID=:id";

            return em.createQuery(jpql,Employee.class)
                    .setParameter("id",accountId)
                    .getSingleResult();

        } catch (NoResultException ex) {

            return null;

        } finally {

            em.close();

        }

    }

    @Override
    public List<Employee> search(String keyword) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT e FROM Employee e "
                  + "WHERE e.fullName LIKE :kw "
                  + "OR e.phone LIKE :kw";

            return em.createQuery(jpql,Employee.class)
                    .setParameter("kw","%"+keyword+"%")
                    .getResultList();

        } finally {

            em.close();

        }

    }

}