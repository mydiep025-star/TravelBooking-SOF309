package com.TravelBooking.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class TourPromotionId implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "TourID")
    private Integer tourID;

    @Column(name = "PromotionID")
    private Integer promotionID;

}