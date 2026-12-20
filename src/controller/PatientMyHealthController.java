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
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import model.MedicalDocument;
import model.MedicalRecord;
import model.Prescription;
import view.PatientMyHealthView;

/**
 * Shows the patient's records and prescriptions, and saves their documents.
 *
 * @author abhas
 */
public class PatientMyHealthController {

    private static final long MAX_SIZE = 10 * 1024 * 1024;

    private final MedicalRecordDao recordDao = new MedicalRecordDaoImpl();
    private final MedicalDocumentDao documentDao = new MedicalDocumentDaoImpl();
    private final PatientMyHealthView healthView;
    private final int userId;
    private List<MedicalDocument> documents = new ArrayList<>();

    public PatientMyHealthController(PatientMyHealthView healthView, int userId) {
        this.healthView = healthView;
        this.userId = userId;
        healthView.addUploadListener(new UploadListener());
        healthView.addUploadVersionListener(new UploadVersionListener());
        healthView.addViewListener(new ViewListener());
        healthView.addDownloadListener(new DownloadListener());
        healthView.addLogoutListener(new LogoutListener());
        showPatientName();
        loadRecords();
        loadDocuments();
    }

    public void open() {
        this.healthView.setVisible(true);
    }

    public void close() {
        this.healthView.dispose();
    }

    class UploadListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            File file = chooseFile();
            if (file == null) {
                return;
            }
            String name = JOptionPane.showInputDialog(healthView, "Document name (for example Blood report):");
            if (name == null) {
                return;
            }
            name = name.trim();
            if (name.isEmpty() || name.length() > 100) {
                JOptionPane.showMessageDialog(healthView, "Please enter a document name (up to 100 letters).");
                return;
            }
            for (MedicalDocument document : documents) {
                if (document.getDocumentName().equalsIgnoreCase(name)) {
                    JOptionPane.showMessageDialog(healthView,
                            "You already have this document. Select it and click Upload new version.");
                    return;
                }
            }
            saveDocument(name, file);
        }
    }

    class UploadVersionListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            MedicalDocument document = selectedDocument();
            if (document == null) {
                return;
            }
            File file = chooseFile();
            if (file != null) {
                saveDocument(document.getDocumentName(), file);
            }
        }
    }

    class ViewListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            MedicalDocument document = selectedDocument();
            if (document == null) {
                return;
            }
            try {
                String fileName = document.getFileName();
                File file = File.createTempFile("medicahub", fileName.substring(fileName.lastIndexOf('.')));
                file.deleteOnExit();
                if (writeFile(document, file)) {
                    Desktop.getDesktop().open(file);
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(healthView, "Could not open the document.");
            }
        }
    }

    class DownloadListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            MedicalDocument document = selectedDocument();
            if (document == null) {
                return;
            }
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File(document.getFileName()));
            if (chooser.showSaveDialog(healthView) != JFileChooser.APPROVE_OPTION) {
                return;
            }
            File file = chooser.getSelectedFile();
            if (file.exists() && JOptionPane.showConfirmDialog(healthView, "This file already exists. Replace it?",
                    "Download", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            try {
                if (writeFile(document, file)) {
                    JOptionPane.showMessageDialog(healthView, "Document downloaded.");
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(healthView, "Could not download the document.");
            }
        }
    }

    class LogoutListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            close();
        }
    }

    private void showPatientName() {
        String name = recordDao.getPatients().get(userId);
        if (name != null && !name.isEmpty()) {
            healthView.getUserNameLabel().setText(name);
            healthView.getAvatarLabel().setText(name.substring(0, 1).toUpperCase());
        }
    }

    private void loadRecords() {
        DefaultTableModel recordsModel = (DefaultTableModel) healthView.getRecordsTable().getModel();
        DefaultTableModel medicinesModel = (DefaultTableModel) healthView.getPrescriptionsTable().getModel();
        recordsModel.setRowCount(0);
        medicinesModel.setRowCount(0);
        Map<Integer, String> doctors = recordDao.getDoctors();
        for (MedicalRecord record : recordDao.getRecordsByPatient(userId)) {
            String doctor = doctors.get(record.getDoctorId());
            recordsModel.addRow(new Object[]{record.getCreatedAt(), doctor,
                record.getDiagnosis(), record.getHistory()});
            for (Prescription medicine : recordDao.getPrescriptions(record.getRecordId())) {
                medicinesModel.addRow(new Object[]{record.getCreatedAt(), doctor,
                    medicine.getMedicine(), medicine.getDose(), medicine.getNotes()});
            }
        }
    }

    private void loadDocuments() {
        DefaultTableModel model = (DefaultTableModel) healthView.getDocumentsTable().getModel();
        model.setRowCount(0);
        documents = documentDao.getDocumentsByPatient(userId);
        for (MedicalDocument document : documents) {
            model.addRow(new Object[]{document.getDocumentName(),
                String.valueOf(document.getVersion()), document.getUploadedAt()});
        }
    }

    private MedicalDocument selectedDocument() {
        int row = healthView.getDocumentsTable().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(healthView, "Please select a document in the table first.");
            return null;
        }
        return documents.get(row);
    }

    private File chooseFile() {
        JFileChooser chooser = new JFileChooser();
        FileNameExtensionFilter filter = new FileNameExtensionFilter("PDF or image", "pdf", "jpg", "jpeg", "png");
        chooser.setFileFilter(filter);
        if (chooser.showOpenDialog(healthView) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File file = chooser.getSelectedFile();
        if (!file.isFile() || !filter.accept(file)) {
            JOptionPane.showMessageDialog(healthView, "Please choose a PDF, JPG or PNG file.");
            return null;
        }
        if (file.length() > MAX_SIZE) {
            JOptionPane.showMessageDialog(healthView, "The file is too big. The limit is 10 MB.");
            return null;
        }
        return file;
    }

    private void saveDocument(String name, File file) {
        try {
            byte[] data = Files.readAllBytes(file.toPath());
            if (documentDao.addDocument(new MedicalDocument(userId, name, file.getName(), data))) {
                JOptionPane.showMessageDialog(healthView, "Document uploaded.");
                loadDocuments();
            } else {
                JOptionPane.showMessageDialog(healthView, "Could not upload the document. Please try again.");
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(healthView, "Could not read the file.");
        }
    }

    private boolean writeFile(MedicalDocument document, File file) throws IOException {
        byte[] data = documentDao.getFileData(document.getDocumentId());
        if (data == null) {
            JOptionPane.showMessageDialog(healthView, "Could not get the document. Please try again.");
            return false;
        }
        Files.write(file.toPath(), data);
        return true;
    }
}
