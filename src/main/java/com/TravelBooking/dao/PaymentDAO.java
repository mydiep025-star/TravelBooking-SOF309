package com.TravelBooking.dao;

import java.util.List;

import com.TravelBooking.entity.Payment;

public interface PaymentDAO extends GenericDAO<Payment, Integer>{

    Payment findByBooking(Integer bookingId);

    List<Payment> findByStatus(String status);

    List<Payment> findByMethod(String method);

    List<Payment> findPaid();

    List<Payment> findUnpaid();

}
