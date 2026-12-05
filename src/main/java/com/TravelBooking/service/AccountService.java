package com.TravelBooking.service;

import java.util.List;

import com.TravelBooking.entity.Account;

public interface AccountService {

    // =========================
    // Authentication
    // =========================

    Account login(String username, String password);

    void logout();

    // =========================
    // CRUD
    // =========================

    List<Account> findAll();

    Account findById(Integer id);

    Account findByUsername(String username);

    Account findByEmail(String email);

    void create(Account account);

    void update(Account account);

    void delete(Integer id);

    // =========================
    // Validate
    // =========================

    boolean existsUsername(String username);

    boolean existsEmail(String email);

    boolean checkLogin(String username, String password);

}
