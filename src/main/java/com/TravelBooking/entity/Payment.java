package com.TravelBooking.entity;

import lombok.*;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "Payment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PaymentID")
    private Integer paymentID;

    @OneToOne
    @JoinColumn(name = "BookingID")
    private Booking booking;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "PaymentDate")
    private Date paymentDate;

    @Column(name = "PaymentMethod")
    private String paymentMethod;

    @Column(name = "PaymentStatus")
    private String paymentStatus;
}