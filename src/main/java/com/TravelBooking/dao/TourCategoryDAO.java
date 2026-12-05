package com.TravelBooking.dao;

import com.TravelBooking.entity.TourCategory;

public interface TourCategoryDAO extends GenericDAO<TourCategory,Integer>{

    TourCategory findByName(String name);

}
