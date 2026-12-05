package com.TravelBooking.entity;

import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "Tour")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tour {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TourID")
    private Integer tourID;

    @Column(name = "TourName")
    private String tourName;

    @Column(name = "Destination")
    private String destination;

    @Column(name = "DepartureLocation")
    private String departureLocation;

    @Column(name = "Duration")
    private Integer duration;

    @Column(name = "Price")
    private BigDecimal price;

    @Column(name = "AvailableSeats")
    private Integer availableSeats;

    @Temporal(TemporalType.DATE)
    @Column(name = "DepartureDate")
    private Date departureDate;

    @Temporal(TemporalType.DATE)
    @Column(name = "ReturnDate")
    private Date returnDate;

    @Column(name = "Image")
    private String image;

    @Column(name = "Description")
    private String description;

    @Column(name = "Status")
    private Boolean status;

    @ManyToOne
    @JoinColumn(name = "CategoryID")
    private TourCategory category;

    @OneToMany(mappedBy = "tour")
    private List<BookingDetail> bookingDetails;

    @OneToMany(mappedBy = "tour")
    private List<TourPromotion> tourPromotions;
}
