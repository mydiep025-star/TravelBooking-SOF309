package com.TravelBooking.dao;

import java.util.List;

import com.TravelBooking.entity.BookingDetail;

public interface BookingDetailDAO extends GenericDAO<BookingDetail, Integer> {

    List<BookingDetail> findByBooking(Integer bookingId);

    List<BookingDetail> findByTour(Integer tourId);

    BookingDetail findByBookingAndTour(Integer bookingId, Integer tourId);

}
