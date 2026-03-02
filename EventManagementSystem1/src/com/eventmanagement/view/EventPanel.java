/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.eventmanagement.view;
import com.eventmanagement.dao.EventDAO;
import com.eventmanagement.dao.impl.EventDAOImpl;
import com.eventmanagement.model.Event;
import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
/**
 *
 * @author pc
 */
public class EventPanel extends javax.swing.JPanel {
    private JTextField txtId;
    private JTextField txtTitle;
    private JTextField txtLocation;
    private JTextArea txtDescription;
    private JDateChooser dateChooser;

    private JTextField txtSearchLocation;
    private JTextField txtSearchDate;    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;

    private final EventDAO eventDao = new EventDAOImpl();
    /**
     * Creates new form EventPanel
     */
    public EventPanel() {
        setLayout(new BorderLayout(10, 10));
        initUI();
        loadEventsSafe();
    }

    private void initUI() {

        // ===== FORM =====
        JPanel form = new JPanel(new GridLayout(5, 2, 5, 5));

        form.add(new JLabel("ID"));
        txtId = new JTextField();
        txtId.setEditable(true);
        form.add(txtId);

        form.add(new JLabel("Title"));
        txtTitle = new JTextField();
        form.add(txtTitle);

        form.add(new JLabel("Date"));
        dateChooser = new JDateChooser();
        form.add(dateChooser);

        form.add(new JLabel("Location"));
        txtLocation = new JTextField();
        form.add(txtLocation);

        form.add(new JLabel("Description"));
        txtDescription = new JTextArea(2, 20);
        form.add(new JScrollPane(txtDescription));

        // ===== SEARCH =====
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Lieu:"));
        txtSearchLocation = new JTextField(12);
        searchPanel.add(txtSearchLocation);

        searchPanel.add(new JLabel("Date (YYYY-MM-DD):"));
        txtSearchDate = new JTextField(10);
        searchPanel.add(txtSearchDate);

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(searchPanel, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);

        // ===== TABLE =====
        model = new DefaultTableModel(
        new String[]{"ID", "Title", "Date", "Location", "Description"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
        return false;
        }
        };

        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);

        // ===== BUTTONS =====
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");

        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);

        // ===== CENTER PANEL =====
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(buttons, BorderLayout.NORTH);

        // IMPORTANT
        add(centerPanel, BorderLayout.CENTER);
        // ===== FILTER =====
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        DocumentListener filterListener = new DocumentListener() {
        public void insertUpdate(DocumentEvent e) { applyFilter(); }
        public void removeUpdate(DocumentEvent e) { applyFilter(); }
        public void changedUpdate(DocumentEvent e) { applyFilter(); }

        private void applyFilter() {
        java.util.List<RowFilter<Object,Object>> filters = new java.util.ArrayList<>();

        String location = txtSearchLocation.getText().trim();
        String date = txtSearchDate.getText().trim();

        if (!location.isEmpty()) {
            filters.add(RowFilter.regexFilter("(?i)" + location, 3));
            // colonne 3 = Location
        }

        if (!date.isEmpty()) {
            filters.add(RowFilter.regexFilter(date, 2));
            // colonne 2 = Date
        }

        RowFilter<Object,Object> rf = RowFilter.andFilter(filters);
        sorter.setRowFilter(rf);
        }
        };

        txtSearchLocation.getDocument().addDocumentListener(filterListener);
        txtSearchDate.getDocument().addDocumentListener(filterListener);

        // ===== EVENTS =====
        btnAdd.addActionListener(e -> addEvent());
        btnUpdate.addActionListener(e -> updateEvent());
        btnDelete.addActionListener(e -> deleteEvent());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillForm();
        });
    }

    private void loadEventsSafe() {
        try {
            loadEvents();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void loadEvents() throws SQLException {
        model.setRowCount(0);
        List<Event> list = eventDao.findAll();

        for (Event e : list) {
            model.addRow(new Object[]{
                    e.getId(),
                    e.getTitle(),
                    e.getDate(),
                    e.getLocation(),
                    e.getDescription()
            });
        }
    }

    private void addEvent() {
        try {
            Date utilDate = dateChooser.getDate();
            if (utilDate == null) {
                JOptionPane.showMessageDialog(this, "Choisir une date");
                return;
            }

            LocalDate date = utilDate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            Event event = new Event(
                    txtTitle.getText().trim(),
                    date,
                    txtLocation.getText().trim(),
                    txtDescription.getText().trim()
            );

            eventDao.create(event);
            loadEvents();
            clearForm();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void updateEvent() {
        try {
            if (txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un événement");
                return;
            }

            Date utilDate = dateChooser.getDate();
            if (utilDate == null) {
                JOptionPane.showMessageDialog(this, "Choisir une date");
                return;
            }

            LocalDate date = utilDate.toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            Event event = new Event(
                    Integer.parseInt(txtId.getText()),
                    txtTitle.getText().trim(),
                    date,
                    txtLocation.getText().trim(),
                    txtDescription.getText().trim()
            );

            eventDao.update(event);
            loadEvents();
            clearForm();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void deleteEvent() {
        try {
            if (txtId.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un événement");
                return;
            }

            int id = Integer.parseInt(txtId.getText());
            eventDao.delete(id);

            loadEvents();
            clearForm();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        row = table.convertRowIndexToModel(row);

        txtId.setText(String.valueOf(model.getValueAt(row, 0)));
        txtTitle.setText(String.valueOf(model.getValueAt(row, 1)));
        txtLocation.setText(String.valueOf(model.getValueAt(row, 3)));
        txtDescription.setText(String.valueOf(model.getValueAt(row, 4)));

        try {
            LocalDate date = LocalDate.parse(
                    String.valueOf(model.getValueAt(row, 2)));
            Date utilDate = Date.from(
                    date.atStartOfDay(ZoneId.systemDefault()).toInstant());
            dateChooser.setDate(utilDate);
        } catch (Exception ex) {
            dateChooser.setDate(null);
        }
    }

    private void clearForm() {
        txtId.setText("");
        txtTitle.setText("");
        txtLocation.setText("");
        txtDescription.setText("");
        dateChooser.setDate(null);
        table.clearSelection();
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