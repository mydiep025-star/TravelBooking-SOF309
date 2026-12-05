package com.TravelBooking.dao;

import java.lang.reflect.ParameterizedType;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;

import com.TravelBooking.utils.JpaUtil;

public abstract class AbstractDAO<T, ID> implements GenericDAO<T, ID> {

    protected Class<T> entityClass;

    @SuppressWarnings("unchecked")
    public AbstractDAO() {
        ParameterizedType type =
                (ParameterizedType) getClass().getGenericSuperclass();
        entityClass = (Class<T>) type.getActualTypeArguments()[0];
    }

    @Override
    public void create(T entity) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            em.persist(entity);

            em.getTransaction().commit();

        } finally {

            em.close();

        }

    }

    @Override
    public T update(T entity) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            T result = em.merge(entity);

            em.getTransaction().commit();

            return result;

        } finally {

            em.close();

        }

    }

    @Override
    public void delete(ID id) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            em.getTransaction().begin();

            String jpql = "SELECT e FROM "
                    + entityClass.getSimpleName()
                    + " e WHERE e."
                    + getIdField()
                    + " = :id";

            TypedQuery<T> query =
                    em.createQuery(jpql, entityClass);

            query.setParameter("id", id);

            T entity = query.getSingleResult();

            em.remove(entity);

            em.getTransaction().commit();

        } finally {

            em.close();

        }

    }

    @Override
    public T findById(ID id) {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql = "SELECT e FROM "
                    + entityClass.getSimpleName()
                    + " e WHERE e."
                    + getIdField()
                    + " = :id";

            return em.createQuery(jpql, entityClass)
                    .setParameter("id", id)
                    .getSingleResult();

        } finally {

            em.close();

        }

    }

    @Override
    public List<T> findAll() {

        EntityManager em = JpaUtil.getEntityManager();

        try {

            String jpql =
                    "SELECT e FROM "
                    + entityClass.getSimpleName()
                    + " e";

            return em.createQuery(jpql, entityClass)
                    .getResultList();

        } finally {

            em.close();

        }

    }

    protected abstract String getIdField();

}