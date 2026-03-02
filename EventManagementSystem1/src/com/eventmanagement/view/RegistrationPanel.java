/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.eventmanagement.view;
import com.eventmanagement.dao.EventDAO;
import com.eventmanagement.dao.ParticipantDAO;
import com.eventmanagement.dao.RegistrationDAO;
import com.eventmanagement.dao.impl.EventDAOImpl;
import com.eventmanagement.dao.impl.ParticipantDAOImpl;
import com.eventmanagement.dao.impl.RegistrationDAOImpl;
import com.eventmanagement.model.Event;
import com.eventmanagement.model.Participant;
import com.eventmanagement.model.Registration;
import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
/**
 *
 * @author pc
 */
public class RegistrationPanel extends javax.swing.JPanel {
    private JComboBox<Event> comboEvent;
    private JComboBox<Participant> comboParticipant;
    private JDateChooser dateChooser;

    private JTable table;
    private DefaultTableModel model;

    private RegistrationDAO registrationDao = new RegistrationDAOImpl();
    private EventDAO eventDao = new EventDAOImpl();
    private ParticipantDAO participantDao = new ParticipantDAOImpl();
    /**
     * Creates new form RegistrationPanel
     */
    public RegistrationPanel() {
        setLayout(new BorderLayout());

        // ===== FORM =====
        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));

        form.add(new JLabel("Event"));
        comboEvent = new JComboBox<>();
        form.add(comboEvent);

        form.add(new JLabel("Participant"));
        comboParticipant = new JComboBox<>();
        form.add(comboParticipant);

        form.add(new JLabel("Date inscription"));
        dateChooser = new JDateChooser();
        form.add(dateChooser);


        // ===== BUTTONS =====
        JPanel buttons = new JPanel();

        JButton btnAdd = new JButton("Add Registration");
        JButton btnDelete = new JButton("Delete");

        buttons.add(btnAdd);
        buttons.add(btnDelete);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(form, BorderLayout.CENTER);
        topPanel.add(buttons, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        // ===== TABLE =====
        model = new DefaultTableModel(
                new String[]{"ID", "Event", "Participant", "Date"},
                0
        );

        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addRegistration());
        btnDelete.addActionListener(e -> deleteRegistration());

        loadComboData();
        loadRegistrations();
    }

    private void loadComboData() {
    try {
        comboEvent.removeAllItems();
        comboParticipant.removeAllItems();

        java.util.Set<String> eventNames = new java.util.HashSet<>();
        java.util.Set<String> participantNames = new java.util.HashSet<>();

        for (Event e : eventDao.findAll()) {
            if (!eventNames.contains(e.toString())) {
                comboEvent.addItem(e);
                eventNames.add(e.toString());
            }
        }

        for (Participant p : participantDao.findAll()) {
            if (!participantNames.contains(p.getName())) {
                comboParticipant.addItem(p);
                participantNames.add(p.getName());
            }
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
    comboEvent.addActionListener(e -> {
    Event selected = (Event) comboEvent.getSelectedItem();
    if (selected != null) {
        Date utilDate = Date.from(
                selected.getDate().atStartOfDay(ZoneId.systemDefault()).toInstant());
        dateChooser.setDate(utilDate);
    }});
    }

    private void addRegistration() {
    try {
        Event event = (Event) comboEvent.getSelectedItem();
        Participant participant = (Participant) comboParticipant.getSelectedItem();

        Date utilDate = dateChooser.getDate();
        if (utilDate == null) {
            JOptionPane.showMessageDialog(this, "Choisir une date");
            return;
        }

        LocalDate date = utilDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        if (!date.equals(event.getDate())) {
            JOptionPane.showMessageDialog(this,
                    "La date ne correspond pas à la date de l'événement !");
            return;
        }

        Registration r = new Registration(
                event.getId(),
                participant.getId(),
                date
        );

        registrationDao.create(r);
        loadRegistrations();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}

    private void deleteRegistration() {
        try {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Sélectionnez une inscription");
                return;
            }

            int id = Integer.parseInt(model.getValueAt(row, 0).toString());
            registrationDao.delete(id);
            loadRegistrations();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void loadRegistrations() {
    try {
        model.setRowCount(0);

        for (Registration r : registrationDao.findAll()) {

            Event event = eventDao.findById(r.getEventId());
            Participant participant = participantDao.findById(r.getParticipantId());

            model.addRow(new Object[]{
                    r.getId(),
                    event != null ? event.getTitle() : "N/A",
                    participant != null ? participant.getName() : "N/A",
                    r.getRegistrationDate()
            });
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables

}