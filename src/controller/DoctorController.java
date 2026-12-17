package controller;

import dao.DoctorDao;
import model.Doctor;
import view.AdminDocManage;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Connects AdminDocManage (view) to DoctorDao (database).
 *
 * @author samyam
 */
public class DoctorController {

    private final DoctorDao doctorDao = new DoctorDao();
    private final AdminDocManage view;
    private List<Doctor> shownDoctors = new ArrayList<>();
    private int selectedDoctorId = 0;

    public DoctorController(AdminDocManage view) {
        this.view = view;
        view.addAddListener(new AddListener());
        view.addUpdateListener(new UpdateListener());
        view.addClearListener(new ClearListener());
        view.addLogoutListener(new LogoutListener());
        view.addTableClickListener(new TableClickListener());
        view.addSearchListener(new SearchListener());
        refreshTable();
    }

    public void open() { view.setVisible(true); }
    public void close() { view.dispose(); }

    // Runs when Add is clicked
    class AddListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Doctor d = readForm();
            String error = validate(d, 0);
            if (error != null) {
                JOptionPane.showMessageDialog(view, error);
                return;
            }
            try {
                if (doctorDao.addDoctor(d)) {
                    JOptionPane.showMessageDialog(view, "Doctor added.");
                    clearForm();
                    refreshTable();
                } else {
                    showError("Could not add the doctor. Please try again.");
                }
            } catch (SQLException ex) {
                showError("Database error: " + ex.getMessage());
            }
        }
    }

    // Runs when Update is clicked
    class UpdateListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (selectedDoctorId <= 0) {
                JOptionPane.showMessageDialog(view, "Select a doctor from the table first.");
                return;
            }
            Doctor d = readForm();
            d.setDoctorId(selectedDoctorId);
            String error = validate(d, selectedDoctorId);
            if (error != null) {
                JOptionPane.showMessageDialog(view, error);
                return;
            }
            try {
                if (doctorDao.updateDoctor(d)) {
                    JOptionPane.showMessageDialog(view, "Doctor updated.");
                    clearForm();
                    refreshTable();
                } else {
                    showError("Doctor not found. It may have been removed.");
                }
            } catch (SQLException ex) {
                showError("Database error: " + ex.getMessage());
            }
        }
    }

    // Runs when Clear is clicked
    class ClearListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            clearForm();
        }
    }

    // Runs when Logout is clicked
    class LogoutListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            close(); // will open Login after the branches are merged
        }
    }

    // Action column asks Edit or Remove, other columns load the doctor into the form
    class TableClickListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            JTable table = view.getDoctorTable();
            int row = table.rowAtPoint(e.getPoint());
            int col = table.columnAtPoint(e.getPoint());
            if (row < 0 || row >= shownDoctors.size()) {
                return;
            }
            Doctor d = shownDoctors.get(row);
            if (col == 4) {
                askEditOrRemove(d);
            } else {
                loadIntoForm(d);
            }
        }
    }

    // Filters the table while typing
    class SearchListener implements DocumentListener {
        @Override
        public void insertUpdate(DocumentEvent e) { refreshTable(); }
        @Override
        public void removeUpdate(DocumentEvent e) { refreshTable(); }
        @Override
        public void changedUpdate(DocumentEvent e) { refreshTable(); }
    }

    private void askEditOrRemove(Doctor d) {
        Object[] options = {"Edit", "Remove", "Cancel"};
        int choice = JOptionPane.showOptionDialog(view,
                "What do you want to do with " + d.getFullName() + "?", "Doctor",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (choice == 0) {
            loadIntoForm(d);
        } else if (choice == 1) {
            int sure = JOptionPane.showConfirmDialog(view,
                    "Remove " + d.getFullName() + "? This cannot be undone.",
                    "Confirm remove", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (sure != JOptionPane.YES_OPTION) {
                return;
            }
            try {
                if (doctorDao.deleteDoctor(d.getDoctorId())) {
                    JOptionPane.showMessageDialog(view, "Doctor removed.");
                    if (selectedDoctorId == d.getDoctorId()) {
                        clearForm();
                    }
                    refreshTable();
                } else {
                    showError("Doctor not found.");
                }
            } catch (SQLException ex) {
                showError("Database error: " + ex.getMessage());
            }
        }
    }

    private Doctor readForm() {
        return new Doctor(
                view.getFullNameField().getText().trim(),
                (String) view.getSpecializationBox().getSelectedItem(),
                view.getPhoneField().getText().trim(),
                view.getEmailField().getText().trim());
    }

    private void loadIntoForm(Doctor d) {
        selectedDoctorId = d.getDoctorId();
        view.getFullNameField().setText(d.getFullName());
        view.getSpecializationBox().setSelectedItem(d.getSpecialization());
        view.getPhoneField().setText(d.getPhone());
        view.getEmailField().setText(d.getEmail());
    }

    private void clearForm() {
        selectedDoctorId = 0;
        view.getFullNameField().setText("");
        view.getSpecializationBox().setSelectedIndex(0);
        view.getPhoneField().setText("");
        view.getEmailField().setText("");
        view.getDoctorTable().clearSelection();
    }

    // Reloads the table from the database using the search box
    private void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) view.getDoctorTable().getModel();
        model.setRowCount(0);
        String keyword = view.getSearchField().getText().trim();
        try {
            shownDoctors = keyword.isEmpty() ? doctorDao.getAllDoctors() : doctorDao.searchDoctors(keyword);
        } catch (SQLException ex) {
            shownDoctors = new ArrayList<>();
            showError("Could not load doctors: " + ex.getMessage());
            return;
        }
        for (Doctor d : shownDoctors) {
            String availability = d.getAvailability() == null ? "Not set" : d.getAvailability();
            model.addRow(new Object[]{d.getFullName(), d.getSpecialization(), d.getPhone(),
                    availability, "Edit / Remove"});
        }
        if (shownDoctors.isEmpty()) {
            model.addRow(new Object[]{"No doctors found", "", "", "", ""});
        }
    }

    // Returns an error message, or null when everything is fine
    private String validate(Doctor d, int excludeId) {
        if (d.getFullName().isEmpty()) return "Full name is required.";
        if (d.getSpecialization() == null || d.getSpecialization().isEmpty()) return "Specialization is required.";
        if (d.getPhone().isEmpty()) return "Phone is required.";
        if (d.getEmail().isEmpty()) return "Email is required.";

        if (!d.getFullName().matches("[A-Za-z. ]{3,100}"))
            return "Full name can contain only letters, spaces and dots (min 3 characters).";
        if (!d.getPhone().matches("9\\d{9}"))
            return "Phone must be 10 digits and start with 9.";
        if (!d.getEmail().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$"))
            return "Enter a valid email (e.g. name@example.com).";

        try {
            if (doctorDao.phoneOrEmailExists(d.getPhone(), d.getEmail(), excludeId))
                return "Another doctor already uses this phone or email.";
        } catch (SQLException ex) {
            return "Database error: " + ex.getMessage();
        }
        return null;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
