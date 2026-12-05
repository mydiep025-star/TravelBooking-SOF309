package com.TravelBooking.service;

import java.util.List;

import com.TravelBooking.dao.AccountDAO;
import com.TravelBooking.dao.AccountDAOImpl;
import com.TravelBooking.entity.Account;
import com.TravelBooking.service.AccountService;

public class AccountServiceImpl implements AccountService {

    private final AccountDAO accountDAO = new AccountDAOImpl();

    @Override
    public Account login(String username, String password) {

        return accountDAO.login(username, password);

    }

    @Override
    public void logout() {

    }

    @Override
    public List<Account> findAll() {

        return accountDAO.findAll();

    }

    @Override
    public Account findById(Integer id) {

        return accountDAO.findById(id);

    }

    @Override
    public Account findByUsername(String username) {

        return accountDAO.findByUsername(username);

    }

    @Override
    public Account findByEmail(String email) {

        return accountDAO.findByEmail(email);

    }

    @Override
    public void create(Account account) {

        accountDAO.create(account);

    }

    @Override
    public void update(Account account) {

        accountDAO.update(account);

    }

    @Override
    public void delete(Integer id) {

        accountDAO.delete(id);

    }

    @Override
    public boolean existsUsername(String username) {

        return accountDAO.findByUsername(username) != null;

    }

    @Override
    public boolean existsEmail(String email) {

        return accountDAO.findByEmail(email) != null;

    }

    @Override
    public boolean checkLogin(String username, String password) {

        return accountDAO.login(username, password) != null;

    }

}
