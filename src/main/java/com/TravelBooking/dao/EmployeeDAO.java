package com.TravelBooking.dao;

import java.util.List;

import com.TravelBooking.entity.Employee;

public interface EmployeeDAO extends GenericDAO<Employee,Integer>{

    Employee findByAccount(Integer accountId);

    List<Employee> search(String keyword);

}