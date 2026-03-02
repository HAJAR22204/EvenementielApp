package com.eventmanagement.dao.impl;

import com.eventmanagement.dao.ParticipantDAO;
import com.eventmanagement.model.Participant;
import com.eventmanagement.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ParticipantDAOImpl implements ParticipantDAO {

    @Override
    public void create(Participant p) throws SQLException {
    String sql = "INSERT INTO participants (name, email, organization) VALUES (?, ?, ?)";

    Connection conn = DatabaseConnection.getConnection();
    PreparedStatement ps = conn.prepareStatement(sql);

    ps.setString(1, p.getName());
    ps.setString(2, p.getEmail());
    ps.setString(3, p.getOrganization());

    int rows = ps.executeUpdate();

    System.out.println("Lignes insérées = " + rows);

    ps.close();
    conn.close();
}

    @Override
    public void update(Participant p) throws SQLException {
        String sql = "UPDATE participants SET name=?, email=?, organization=? WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, p.getName());
            stmt.setString(2, p.getEmail());
            stmt.setString(3, p.getOrganization());
            stmt.setInt(4, p.getId());

            stmt.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM participants WHERE id=?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    @Override
    public Participant findById(int id) throws SQLException {
        String sql = "SELECT * FROM participants WHERE id=?";
        Participant p = null;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                p = new Participant(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("organization")
                );
            }
        }

        return p;
    }

    @Override
    public List<Participant> findAll() throws SQLException {
        List<Participant> list = new ArrayList<>();
        String sql = "SELECT * FROM participants";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Participant(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("organization")
                ));
            }
        }

        return list;
    }
}