package com.TravelBooking.dao;

import java.util.Date;
import java.util.List;

import com.TravelBooking.entity.Promotion;

public interface PromotionDAO extends GenericDAO<Promotion, Integer>{

    Promotion findByName(String name);

    List<Promotion> findActivePromotion();

    List<Promotion> findExpiredPromotion();

    List<Promotion> findBetweenDate(Date startDate, Date endDate);

}