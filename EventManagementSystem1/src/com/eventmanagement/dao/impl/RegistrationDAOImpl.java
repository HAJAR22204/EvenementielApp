package com.eventmanagement.dao.impl;

import com.eventmanagement.dao.RegistrationDAO;
import com.eventmanagement.model.Registration;
import com.eventmanagement.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RegistrationDAOImpl implements RegistrationDAO {

    @Override
    public void create(Registration r) throws SQLException {
        String sql = "INSERT INTO registrations (event_id, participant_id, registration_date) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, r.getEventId());
            stmt.setInt(2, r.getParticipantId());
            stmt.setDate(3, Date.valueOf(r.getRegistrationDate()));

            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM registrations WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    @Override
    public Registration findById(int id) throws SQLException {
        String sql = "SELECT * FROM registrations WHERE id=?";
        Registration r = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                r = new Registration(
                        rs.getInt("id"),
                        rs.getInt("event_id"),
                        rs.getInt("participant_id"),
                        rs.getDate("registration_date").toLocalDate()
                );
            }
        }

        return r;
    }

    @Override
    public List<Registration> findAll() throws SQLException {
        List<Registration> list = new ArrayList<>();
        String sql = "SELECT * FROM registrations";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Registration(
                        rs.getInt("id"),
                        rs.getInt("event_id"),
                        rs.getInt("participant_id"),
                        rs.getDate("registration_date").toLocalDate()
                ));
            }
        }

        return list;
    }
    public Map<String, Integer> countParticipantsByEvent() {
    Map<String, Integer> data = new LinkedHashMap<>();

    String sql =
        "SELECT e.title, COUNT(r.id) AS total " +
        "FROM events e " +
        "LEFT JOIN registrations r ON e.id = r.event_id " +
        "GROUP BY e.title " +
        "ORDER BY e.title";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            data.put(rs.getString("title"), rs.getInt("total"));
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return data;
}

    @Override
    public void deleteByEventId(int id) throws SQLException {
        throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
    }
}