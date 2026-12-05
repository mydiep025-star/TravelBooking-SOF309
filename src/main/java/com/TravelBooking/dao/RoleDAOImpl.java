package com.TravelBooking.dao;

import com.TravelBooking.entity.Role;

public class RoleDAOImpl extends AbstractDAO<Role, Integer>
        implements RoleDAO {

    @Override
    protected String getIdField() {
        return "roleID";
    }

}
