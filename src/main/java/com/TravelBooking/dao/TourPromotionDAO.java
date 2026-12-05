package com.TravelBooking.dao;

import java.util.List;

import com.TravelBooking.entity.TourPromotion;
import com.TravelBooking.entity.TourPromotionId;

public interface TourPromotionDAO
        extends GenericDAO<TourPromotion, TourPromotionId>{

    List<TourPromotion> findByTour(Integer tourId);

    List<TourPromotion> findByPromotion(Integer promotionId);

    TourPromotion find(Integer tourId,Integer promotionId);

}