package com.TravelBooking.entity;

import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "BookingDetail")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "BookingDetailID")
    private Integer bookingDetailID;

    @ManyToOne
    @JoinColumn(name = "BookingID")
    private Booking booking;

    @ManyToOne
    @JoinColumn(name = "TourID")
    private Tour tour;

    @Column(name = "Quantity")
    private Integer quantity;

    @Column(name = "UnitPrice")
    private BigDecimal unitPrice;
}