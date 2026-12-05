package com.TravelBooking.entity;

import lombok.*;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "Customer")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CustomerID")
    private Integer customerID;

    @Column(name = "FullName")
    private String fullName;

    @Column(name = "Gender")
    private Boolean gender;

    @Column(name = "Phone")
    private String phone;

    @Column(name = "Address")
    private String address;

    @Temporal(TemporalType.DATE)
    @Column(name = "DateOfBirth")
    private Date dateOfBirth;

    @OneToOne
    @JoinColumn(name = "AccountID")
    private Account account;

    @OneToMany(mappedBy = "customer")
    private List<Booking> bookings;
}