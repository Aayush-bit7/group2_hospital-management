/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import dao.MedicalDocumentDao;
import dao.MedicalDocumentDaoImpl;
import dao.MedicalRecordDao;
import dao.MedicalRecordDaoImpl;
import java.awt.Desktop;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.MedicalDocument;
import model.MedicalRecord;
import model.Prescription;
import view.DoctorPatientRecordView;

/**
 * Connects DoctorPatientRecordView (view) to the records and documents in the database.
 *
 * @author abhas
 */
public class DoctorPatientRecordController {

    private final MedicalRecordDao recordDao = new MedicalRecordDaoImpl();
    private final MedicalDocumentDao documentDao = new MedicalDocumentDaoImpl();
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
        recordView.addDocumentsListener(new DocumentsListener());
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

    class DocumentsListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int patientIndex = recordView.getPatientBox().getSelectedIndex();
            if (patientIndex <= 0) {
                JOptionPane.showMessageDialog(recordView, "Please select a patient.");
                return;
            }
            List<MedicalDocument> documents = documentDao.getDocumentsByPatient(patientIds.get(patientIndex - 1));
            if (documents.isEmpty()) {
                JOptionPane.showMessageDialog(recordView, "This patient has no documents.");
                return;
            }
            List<String> names = new ArrayList<>();
            for (MedicalDocument document : documents) {
                names.add(document.getDocumentName() + " - version " + document.getVersion()
                        + " (" + document.getUploadedAt() + ")");
            }
            Object chosen = JOptionPane.showInputDialog(recordView, "Choose a document:", "Patient documents",
                    JOptionPane.PLAIN_MESSAGE, null, names.toArray(), names.get(0));
            if (chosen == null) {
                return;
            }
            MedicalDocument document = documents.get(names.indexOf(chosen.toString()));
            String[] buttons = {"View", "Download", "Cancel"};
            int choice = JOptionPane.showOptionDialog(recordView, chosen, "Patient documents",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, buttons, buttons[0]);
            if (choice == 0) {
                viewDocument(document);
            } else if (choice == 1) {
                downloadDocument(document);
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

    private void viewDocument(MedicalDocument document) {
        try {
            String fileName = document.getFileName();
            File file = File.createTempFile("medicahub", fileName.substring(fileName.lastIndexOf('.')));
            file.deleteOnExit();
            if (writeFile(document, file)) {
                Desktop.getDesktop().open(file);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(recordView, "Could not open the document.");
        }
    }

    private void downloadDocument(MedicalDocument document) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(document.getFileName()));
        if (chooser.showSaveDialog(recordView) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (file.exists() && JOptionPane.showConfirmDialog(recordView, "This file already exists. Replace it?",
                "Download", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (writeFile(document, file)) {
                JOptionPane.showMessageDialog(recordView, "Document downloaded.");
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(recordView, "Could not download the document.");
        }
    }

    private boolean writeFile(MedicalDocument document, File file) throws IOException {
        byte[] data = documentDao.getFileData(document.getDocumentId());
        if (data == null) {
            JOptionPane.showMessageDialog(recordView, "Could not get the document. Please try again.");
            return false;
        }
        Files.write(file.toPath(), data);
        return true;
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