package com.eventmanagement.dao;

import com.eventmanagement.model.Event;
import java.sql.SQLException;
import java.util.List;

public interface EventDAO {

    void create(Event event) throws SQLException;

    void update(Event event) throws SQLException;

    void delete(int id) throws SQLException;

    Event findById(int id) throws SQLException;

    List<Event> findAll() throws SQLException;
}