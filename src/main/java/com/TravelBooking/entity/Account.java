package com.TravelBooking.entity;

import lombok.*;

import javax.persistence.*;



@Entity
@Table(name = "Account")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "AccountID")
    private Integer accountID;

    @Column(name = "Username")
    private String username;

    @Column(name = "Password")
    private String password;

    @Column(name = "Email")
    private String email;

    @Column(name = "Status")
    private Boolean status;

    @Column(name = "EmailVerified")
    private Boolean emailVerified;

    @Column(name = "VerificationTokenHash", length = 64)
    private String verificationTokenHash;

    @Column(name = "VerificationTokenExpiry")
    private Long verificationTokenExpiry;

    @ManyToOne
    @JoinColumn(name = "RoleID")
    private Role role;

    @OneToOne(mappedBy = "account")
    private Customer customer;

    @OneToOne(mappedBy = "account")
    private Employee employee;
}
