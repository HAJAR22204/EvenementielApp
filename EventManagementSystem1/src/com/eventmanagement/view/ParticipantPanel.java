/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.eventmanagement.view;
import com.eventmanagement.dao.ParticipantDAO;
import com.eventmanagement.dao.impl.ParticipantDAOImpl;
import com.eventmanagement.model.Participant;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
/**
 *
 * @author pc
 */
public class ParticipantPanel extends javax.swing.JPanel {
    private JTextField txtId;
    private JTextField txtName;
    private JTextField txtEmail;
    private JTextField txtOrganization;

    private JTextField txtSearch;
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;

    private final ParticipantDAO participantDao = new ParticipantDAOImpl();
    /**
     * Creates new form ParticipantPanel
     */
    public ParticipantPanel() {
        setLayout(new BorderLayout(10, 10));

        // ===== TITLE =====
        JLabel title = new JLabel("Gestion des participants", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        add(title, BorderLayout.NORTH);

        // ===== FORM + BUTTONS + SEARCH (LEFT PANEL) =====
        JPanel left = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 5, 5));

        form.add(new JLabel("ID"));
        txtId = new JTextField();
        txtId.setEditable(true);
        form.add(txtId);

        form.add(new JLabel("Nom"));
        txtName = new JTextField();
        form.add(txtName);

        form.add(new JLabel("Email"));
        txtEmail = new JTextField();
        form.add(txtEmail);

        form.add(new JLabel("Organisation"));
        txtOrganization = new JTextField();
        form.add(txtOrganization);

        left.add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnClear);

        // ===== SEARCH =====
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        txtSearch = new JTextField(18);
        searchPanel.add(txtSearch);

        JPanel southLeft = new JPanel(new BorderLayout(5, 5));
        southLeft.add(buttons, BorderLayout.NORTH);
        southLeft.add(searchPanel, BorderLayout.SOUTH);

        left.add(southLeft, BorderLayout.SOUTH);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(left, BorderLayout.CENTER);

add(topPanel, BorderLayout.NORTH);
        // ===== TABLE =====
        model = new DefaultTableModel(new String[]{"ID", "Nom", "Email", "Organisation"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ===== FILTER (TableRowSorter) =====
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }

            private void filter() {
                String text = txtSearch.getText().trim();
                if (text.isEmpty()) {
                    sorter.setRowFilter(null);
                } else {
                    sorter.setRowFilter(
                            RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text))
                    );
                }
            }
        });

        // ===== EVENTS =====
        btnAdd.addActionListener(e -> addParticipant());
        btnUpdate.addActionListener(e -> updateParticipant());
        btnDelete.addActionListener(e -> deleteParticipant());
        btnClear.addActionListener(e -> clearForm());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillForm();
        });

        // LOAD DATA
        loadParticipants();
    }

    private void addParticipant() {
        try {
            if (txtName.getText().trim().isEmpty() || txtEmail.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nom et Email sont obligatoires.");
                return;
            }

            Participant p = new Participant(
                    txtName.getText().trim(),
                    txtEmail.getText().trim(),
                    txtOrganization.getText().trim()
            );

            participantDao.create(p);
            loadParticipants();
            clearForm();
            JOptionPane.showMessageDialog(this, "Participant ajouté ✅");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateParticipant() {
        try {
            if (txtId.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un participant.");
                return;
            }

            Participant p = new Participant(
                    Integer.parseInt(txtId.getText().trim()),
                    txtName.getText().trim(),
                    txtEmail.getText().trim(),
                    txtOrganization.getText().trim()
            );

            participantDao.update(p);
            loadParticipants();
            clearForm();
            JOptionPane.showMessageDialog(this, "Participant modifié ✅");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void deleteParticipant() {
        try {
            if (txtId.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Sélectionnez un participant.");
                return;
            }

            int id = Integer.parseInt(txtId.getText().trim());

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Supprimer ce participant ?",
                    "Confirmation",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                
                participantDao.delete(id);
                loadParticipants();
                clearForm();
                JOptionPane.showMessageDialog(this, "Participant supprimé ✅");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadParticipants() {
        model.setRowCount(0);

        try {
            List<Participant> list = participantDao.findAll();

            for (Participant p : list) {
                model.addRow(new Object[]{
                        p.getId(),
                        p.getName(),
                        p.getEmail(),
                        p.getOrganization()
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur SQL: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;

        // IMPORTANT after filtering/sorting
        row = table.convertRowIndexToModel(row);

        txtId.setText(model.getValueAt(row, 0).toString());
        txtName.setText(model.getValueAt(row, 1).toString());
        txtEmail.setText(model.getValueAt(row, 2).toString());
        txtOrganization.setText(model.getValueAt(row, 3).toString());
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        txtEmail.setText("");
        txtOrganization.setText("");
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