package com.TravelBooking.dao;

import java.util.List;

import com.TravelBooking.entity.Customer;

public interface CustomerDAO extends GenericDAO<Customer, Integer>{

    Customer findByAccount(Integer accountId);

    List<Customer> search(String keyword);

}
