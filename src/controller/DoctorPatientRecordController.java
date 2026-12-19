/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import dao.MedicalRecordDao;
import dao.MedicalRecordDaoImpl;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.MedicalRecord;
import model.Prescription;
import view.DoctorPatientRecordView;

/**
 * Connects DoctorPatientRecordView (view) to MedicalRecordDao (database).
 *
 * @author abhas
 */
public class DoctorPatientRecordController {

    private final MedicalRecordDao recordDao = new MedicalRecordDaoImpl();
    private final DoctorPatientRecordView recordView;
    private final int doctorId;
    private final List<Integer> patientIds = new ArrayList<>();
    private List<MedicalRecord> records = new ArrayList<>();
    private boolean loading = false;

    public DoctorPatientRecordController(DoctorPatientRecordView recordView, int doctorId) {
        this.recordView = recordView;
        this.doctorId = doctorId;
        recordView.addPatientListener(new PatientListener());
        recordView.addRecordListener(new RecordListener());
        recordView.addAddMedicineListener(new AddMedicineListener());
        recordView.addRemoveMedicineListener(new RemoveMedicineListener());
        recordView.addSaveListener(new SaveListener());
        recordView.addLogoutListener(new LogoutListener());
        loadPatients();
        loadRecords();
    }

    public void open() {
        this.recordView.setVisible(true);
    }

    public void close() {
        this.recordView.dispose();
    }

    class PatientListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (!loading) {
                loadRecords();
            }
        }
    }

    class RecordListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (!loading) {
                showRecord();
            }
        }
    }

    class AddMedicineListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String medicine = recordView.getMedicineField().getText().trim();
            String dose = recordView.getDoseField().getText().trim();
            String notes = recordView.getNotesField().getText().trim();

            if (medicine.isEmpty() || dose.isEmpty()) {
                JOptionPane.showMessageDialog(recordView, "Please enter the medicine and the dose.");
                return;
            }
            medicinesModel().addRow(new Object[]{medicine, dose, notes});
            clearMedicineFields();
        }
    }

    class RemoveMedicineListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int row = recordView.getMedicinesTable().getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(recordView, "Please select a medicine in the table first.");
                return;
            }
            medicinesModel().removeRow(row);
        }
    }

    class SaveListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int patientIndex = recordView.getPatientBox().getSelectedIndex();
            int recordIndex = recordView.getRecordBox().getSelectedIndex();
            String diagnosis = recordView.getDiagnosisField().getText().trim();
            String history = recordView.getHistoryArea().getText().trim();

            if (patientIndex <= 0) {
                JOptionPane.showMessageDialog(recordView, "Please select a patient.");
                return;
            }
            if (diagnosis.isEmpty()) {
                JOptionPane.showMessageDialog(recordView, "Please enter the diagnosis.");
                return;
            }
            if (!recordView.getMedicineField().getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(recordView, "Please click + Add for the medicine you typed, or clear it.");
                return;
            }

            MedicalRecord record = new MedicalRecord(patientIds.get(patientIndex - 1), doctorId, diagnosis, history);
            boolean saved;
            if (recordIndex <= 0) {
                saved = recordDao.addRecord(record, readMedicines());
            } else {
                record.setRecordId(records.get(recordIndex - 1).getRecordId());
                saved = recordDao.updateRecord(record, readMedicines());
            }

            if (saved) {
                JOptionPane.showMessageDialog(recordView, "Patient record saved.");
                loadRecords();
            } else {
                JOptionPane.showMessageDialog(recordView, "Could not save the record. Please try again.");
            }
        }
    }

    class LogoutListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            close();
        }
    }

    private void loadPatients() {
        loading = true;
        patientIds.clear();
        recordView.getPatientBox().removeAllItems();
        recordView.getPatientBox().addItem("Select patient");
        for (Map.Entry<Integer, String> patient : recordDao.getPatients().entrySet()) {
            patientIds.add(patient.getKey());
            recordView.getPatientBox().addItem(patient.getValue() + " (ID " + patient.getKey() + ")");
        }
        loading = false;
    }

    private void loadRecords() {
        loading = true;
        int patientIndex = recordView.getPatientBox().getSelectedIndex();
        records = new ArrayList<>();
        if (patientIndex > 0) {
            records = recordDao.getRecordsByPatient(patientIds.get(patientIndex - 1));
        }
        recordView.getRecordBox().removeAllItems();
        recordView.getRecordBox().addItem("New record");
        for (MedicalRecord record : records) {
            recordView.getRecordBox().addItem("#" + record.getRecordId() + "  " + record.getCreatedAt()
                    + "  " + record.getDiagnosis());
        }
        loading = false;
        showRecord();
    }

    private void showRecord() {
        int recordIndex = recordView.getRecordBox().getSelectedIndex();
        medicinesModel().setRowCount(0);
        clearMedicineFields();
        if (recordIndex <= 0) {
            recordView.getDiagnosisField().setText("");
            recordView.getHistoryArea().setText("");
            return;
        }
        MedicalRecord record = records.get(recordIndex - 1);
        recordView.getDiagnosisField().setText(record.getDiagnosis());
        recordView.getHistoryArea().setText(record.getHistory());
        for (Prescription medicine : recordDao.getPrescriptions(record.getRecordId())) {
            medicinesModel().addRow(new Object[]{medicine.getMedicine(), medicine.getDose(), medicine.getNotes()});
        }
    }

    private List<Prescription> readMedicines() {
        List<Prescription> medicines = new ArrayList<>();
        DefaultTableModel model = medicinesModel();
        for (int i = 0; i < model.getRowCount(); i++) {
            medicines.add(new Prescription(
                    model.getValueAt(i, 0).toString(),
                    model.getValueAt(i, 1).toString(),
                    model.getValueAt(i, 2).toString()));
        }
        return medicines;
    }

    private DefaultTableModel medicinesModel() {
        return (DefaultTableModel) recordView.getMedicinesTable().getModel();
    }

    private void clearMedicineFields() {
        recordView.getMedicineField().setText("");
        recordView.getDoseField().setText("");
        recordView.getNotesField().setText("");
    }
}