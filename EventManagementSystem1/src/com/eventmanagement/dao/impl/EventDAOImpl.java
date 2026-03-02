package com.eventmanagement.dao.impl;

import com.eventmanagement.dao.EventDAO;
import com.eventmanagement.model.Event;
import com.eventmanagement.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventDAOImpl implements EventDAO {

    @Override
    public void create(Event event) throws SQLException {
        String sql = "INSERT INTO events (title, date, location, description) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, event.getTitle());
            stmt.setDate(2, Date.valueOf(event.getDate()));
            stmt.setString(3, event.getLocation());
            stmt.setString(4, event.getDescription());

            stmt.executeUpdate();
        }
    }

    @Override
    public void update(Event event) throws SQLException {
        String sql = "UPDATE events SET title=?, date=?, location=?, description=? WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, event.getTitle());
            stmt.setDate(2, Date.valueOf(event.getDate()));
            stmt.setString(3, event.getLocation());
            stmt.setString(4, event.getDescription());
            stmt.setInt(5, event.getId());

            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM events WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    @Override
    public Event findById(int id) throws SQLException {
        String sql = "SELECT * FROM events WHERE id=?";
        Event event = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                event = new Event(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getDate("date").toLocalDate(),
                        rs.getString("location"),
                        rs.getString("description")
                );
            }
        }

        return event;
    }

    @Override
    public List<Event> findAll() throws SQLException {
        List<Event> events = new ArrayList<>();
        String sql = "SELECT * FROM events";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Event event = new Event(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getDate("date").toLocalDate(),
                        rs.getString("location"),
                        rs.getString("description")
                );
                events.add(event);
            }
        }

        return events;
    }
}