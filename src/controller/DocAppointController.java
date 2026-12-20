package controller;

import dao.DoctorAppointmentDao;
import model.DoctorAppointment;
import view.DocAppoint;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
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
 * Connects DocAppoint (view) to DoctorAppointmentDao (database).
 *
 * @author samyam
 */
public class DocAppointController {

    private static final String SEARCH_HINT = "Search patient";
    private static final int UPDATE_COLUMN = 3;

    private final DoctorAppointmentDao appointmentDao = new DoctorAppointmentDao();
    private final DocAppoint view;
    private final int doctorId;
    private List<DoctorAppointment> shownAppointments = new ArrayList<>();
    private boolean changingHint = false;

    public DocAppointController(DocAppoint view, int doctorId) {
        this.view = view;
        this.doctorId = doctorId;
        view.addLogoutListener(new LogoutListener());
        view.addTableClickListener(new TableClickListener());
        view.addSearchListener(new SearchListener());
        view.addSearchFocusListener(new SearchHintListener());
        if (refreshTable()) {
            showDoctorName();
        }
    }

    public void open() { view.setVisible(true); }
    public void close() { view.dispose(); }

    // Runs when Logout is clicked
    class LogoutListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            close(); // will open Login after the branches are merged
        }
    }

    // Clicking the Update column asks for the new status
    class TableClickListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            JTable table = view.getAppointmentTable();
            int row = table.rowAtPoint(e.getPoint());
            int col = table.columnAtPoint(e.getPoint());
            if (row < 0 || row >= shownAppointments.size() || col != UPDATE_COLUMN) {
                return;
            }
            askNewStatus(shownAppointments.get(row));
        }
    }

    // Filters the table while typing
    class SearchListener implements DocumentListener {
        @Override
        public void insertUpdate(DocumentEvent e) { search(); }
        @Override
        public void removeUpdate(DocumentEvent e) { search(); }
        @Override
        public void changedUpdate(DocumentEvent e) { search(); }

        private void search() {
            if (!changingHint) { // the hint text is not a search
                refreshTable();
            }
        }
    }

    // Hides the hint text when the search box is clicked
    class SearchHintListener implements FocusListener {
        @Override
        public void focusGained(FocusEvent e) {
            if (view.getSearchField().getText().equals(SEARCH_HINT)) {
                setSearchText("");
            }
        }

        @Override
        public void focusLost(FocusEvent e) {
            if (view.getSearchField().getText().isEmpty()) {
                setSearchText(SEARCH_HINT);
            }
        }
    }

    private void askNewStatus(DoctorAppointment a) {
        String[] options;
        if (a.getStatus().equals("Pending")) {
            options = new String[]{"Confirmed", "Cancelled", "Back"};
        } else if (a.getStatus().equals("Confirmed")) {
            options = new String[]{"Completed", "No-show", "Cancelled", "Back"};
        } else {
            return; // finished appointments cannot be changed
        }
        int choice = JOptionPane.showOptionDialog(view,
                "Change the status of " + a.getPatientName() + " (" + a.getTime() + ") to:",
                "Update appointment", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);
        if (choice < 0 || choice == options.length - 1) {
            return;
        }
        changeStatus(a, options[choice]);
    }

    private void changeStatus(DoctorAppointment a, String newStatus) {
        try {
            boolean saved;
            if (newStatus.equals("Cancelled")) {
                int sure = JOptionPane.showConfirmDialog(view,
                        "Cancel the appointment of " + a.getPatientName() + "? This cannot be undone.",
                        "Confirm cancel", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (sure != JOptionPane.YES_OPTION) {
                    return;
                }
                saved = appointmentDao.cancelAppointment(a.getAppointmentId(), a.getStatus());
            } else {
                saved = appointmentDao.updateStatus(a.getAppointmentId(), a.getStatus(), newStatus);
            }
            if (saved) {
                JOptionPane.showMessageDialog(view, "Appointment is now " + newStatus + ".");
            } else {
                showError("This appointment was already changed. The list will reload.");
            }
            refreshTable();
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    // Loads today's appointments, returns false if the database failed
    private boolean refreshTable() {
        DefaultTableModel model = (DefaultTableModel) view.getAppointmentTable().getModel();
        model.setRowCount(0);
        shownAppointments = new ArrayList<>();
        try {
            shownAppointments = appointmentDao.getTodayAppointments(doctorId, searchText());
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
            return false;
        }
        for (DoctorAppointment a : shownAppointments) {
            model.addRow(new Object[]{a.getPatientName(), a.getTime(), a.getStatus(), nextAction(a.getStatus())});
        }
        if (shownAppointments.isEmpty()) {
            model.addRow(new Object[]{"No appointments found", "", "", ""});
        }
        return true;
    }

    private void showDoctorName() {
        try {
            String name = appointmentDao.getDoctorName(doctorId);
            if (name != null && !name.isBlank()) {
                // some names are saved with "Dr." already
                String plainName = name.startsWith("Dr. ") ? name.substring(4) : name;
                view.getDoctorNameLabel().setText("Dr. " + plainName);
                view.getAvatarLabel().setText(plainName.substring(0, 1).toUpperCase());
            }
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    // Text of the Update column
    private String nextAction(String status) {
        if (status.equals("Pending")) {
            return "Confirm";
        }
        if (status.equals("Confirmed")) {
            return "Complete";
        }
        return "-";
    }

    private void setSearchText(String text) {
        changingHint = true;
        view.getSearchField().setText(text);
        changingHint = false;
    }

    private String searchText() {
        String text = view.getSearchField().getText().trim();
        return text.equals(SEARCH_HINT) ? "" : text;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
