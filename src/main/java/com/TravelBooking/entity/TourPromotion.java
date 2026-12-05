package com.TravelBooking.entity;

import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "TourPromotion")
public class TourPromotion {

    @EmbeddedId
    private TourPromotionId id;

    @ManyToOne
    @MapsId("tourID")
    @JoinColumn(name = "TourID")
    private Tour tour;

    @ManyToOne
    @MapsId("promotionID")
    @JoinColumn(name = "PromotionID")
    private Promotion promotion;

}