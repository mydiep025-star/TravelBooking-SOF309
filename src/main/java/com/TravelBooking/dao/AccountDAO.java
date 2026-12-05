package com.TravelBooking.dao;

import com.TravelBooking.entity.Account;

public interface AccountDAO extends GenericDAO<Account, Integer> {

	Account login(String username, String password);

    Account findByUsername(String username);

    Account findByEmail(String email);

}
