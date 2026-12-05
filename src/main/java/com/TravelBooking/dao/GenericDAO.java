package com.TravelBooking.dao;

import java.util.List;

public interface GenericDAO<T, ID> {

    void create(T entity);

    T update(T entity);

    void delete(ID id);

    T findById(ID id);

    List<T> findAll();

}
