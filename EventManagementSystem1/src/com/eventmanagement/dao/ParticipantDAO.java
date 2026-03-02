package com.eventmanagement.dao;

import com.eventmanagement.model.Participant;
import java.sql.SQLException;
import java.util.List;

public interface ParticipantDAO {

    void create(Participant participant) throws SQLException;

    void update(Participant participant) throws SQLException;

    void delete(int id) throws SQLException;

    Participant findById(int id) throws SQLException;

    List<Participant> findAll() throws SQLException;
}