package com.TravelBooking.dao;

import java.util.List;

import com.TravelBooking.entity.Booking;

public interface BookingDAO extends GenericDAO<Booking, Integer> {

    List<Booking> findByCustomer(Integer customerId);

    List<Booking> findByStatus(String status);

    List<Booking> findByBookingDate();

}