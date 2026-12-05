package com.TravelBooking.dao;

import java.util.List;

import com.TravelBooking.entity.Tour;

public interface TourDAO extends GenericDAO<Tour,Integer>{

    List<Tour> search(String keyword);

    List<Tour> findByCategory(Integer categoryId);

    List<Tour> findAvailableTours();

}