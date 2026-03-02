package com.eventmanagement.dao;

import com.eventmanagement.model.Registration;
import java.sql.SQLException;
import java.util.List;

public interface RegistrationDAO {

    void deleteByEventId(int id) throws SQLException;

    void create(Registration registration) throws SQLException;

    void delete(int id) throws SQLException;

    Registration findById(int id) throws SQLException;

    List<Registration> findAll() throws SQLException;
}