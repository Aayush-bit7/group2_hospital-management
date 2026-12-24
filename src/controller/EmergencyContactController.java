package controller;

import dao.EmergencyContactDao;
import dao.EmergencyContactDaoImpl;
import model.EmergencyContact;
import view.EmergencyContactDialog;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

/**
 * Connects EmergencyContactDialog (view) to EmergencyContactDao (database).
 *
 * @author samyam
 */
public class EmergencyContactController {

    private final EmergencyContactDao contactDao = new EmergencyContactDaoImpl();
    private final EmergencyContactDialog view;
    private List<EmergencyContact> shownRows = new ArrayList<>();
    private int selectedId = 0;

    public EmergencyContactController(EmergencyContactDialog view) {
        this.view = view;
        view.addAddListener(new AddListener());
        view.addUpdateListener(new UpdateListener());
        view.addDeleteListener(new DeleteListener());
        view.addClearListener(new ClearListener());
        view.addTableSelectListener(new TableSelectListener());
        refreshTable();
    }

    public void open() {
        view.setLocationRelativeTo(view.getParent());
        view.setVisible(true);
    }

    public void close() { view.dispose(); }

    // Runs when Add is clicked
    class AddListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            EmergencyContact x = readForm();
            String error = validate(x);
            if (error != null) {
                JOptionPane.showMessageDialog(view, error);
                return;
            }
            try {
                if (contactDao.addContact(x)) {
                    JOptionPane.showMessageDialog(view, "Contact added.");
                    clearForm();
                    refreshTable();
                } else {
                    showError("Could not save the contact. Please try again.");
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
            if (selectedId <= 0) {
                JOptionPane.showMessageDialog(view, "Select a contact from the table first.");
                return;
            }
            EmergencyContact x = readForm();
            x.setContactId(selectedId);
            String error = validate(x);
            if (error != null) {
                JOptionPane.showMessageDialog(view, error);
                return;
            }
            try {
                if (contactDao.updateContact(x)) {
                    JOptionPane.showMessageDialog(view, "Contact updated.");
                } else {
                    showError("Contact not found. It may have been deleted.");
                }
                clearForm();
                refreshTable();
            } catch (SQLException ex) {
                showError("Database error: " + ex.getMessage());
            }
        }
    }

    // Runs when Delete is clicked
    class DeleteListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (selectedId <= 0) {
                JOptionPane.showMessageDialog(view, "Select a contact from the table first.");
                return;
            }
            int sure = JOptionPane.showConfirmDialog(view, "Delete this contact? This cannot be undone.",
                    "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (sure != JOptionPane.YES_OPTION) {
                return;
            }
            try {
                if (contactDao.deleteContact(selectedId)) {
                    JOptionPane.showMessageDialog(view, "Contact deleted.");
                } else {
                    showError("Contact not found. It may have been deleted.");
                }
                clearForm();
                refreshTable();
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

    // Loads the selected row into the form
    class TableSelectListener implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            int row = view.getContactTable().getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0 && row < shownRows.size()) {
                loadIntoForm(shownRows.get(row));
            }
        }
    }

    private void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) view.getContactTable().getModel();
        model.setRowCount(0);
        shownRows = new ArrayList<>();
        try {
            shownRows = contactDao.getAllContacts();
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
            return;
        }
        for (EmergencyContact x : shownRows) {
            model.addRow(new Object[]{x.getCategory(), x.getName(), x.getDepartment(), x.getPhone()});
        }
        if (shownRows.isEmpty()) {
            model.addRow(new Object[]{"No contacts yet", "", "", ""});
        }
    }

    private EmergencyContact readForm() {
        EmergencyContact x = new EmergencyContact();
        x.setCategory((String) view.getCategoryBox().getSelectedItem());
        x.setName(view.getNameField().getText().trim());
        x.setDepartment(view.getDepartmentField().getText().trim());
        x.setPhone(view.getPhoneField().getText().trim());
        return x;
    }

    private void loadIntoForm(EmergencyContact x) {
        selectedId = x.getContactId();
        view.getCategoryBox().setSelectedItem(x.getCategory());
        view.getNameField().setText(x.getName());
        view.getDepartmentField().setText(x.getDepartment());
        view.getPhoneField().setText(x.getPhone());
    }

    private void clearForm() {
        selectedId = 0;
        view.getContactTable().clearSelection();
        view.getCategoryBox().setSelectedIndex(0);
        view.getNameField().setText("");
        view.getDepartmentField().setText("");
        view.getPhoneField().setText("");
    }

    // Returns the error message, or null if everything is fine
    private String validate(EmergencyContact x) {
        if (x.getName().isEmpty() || x.getDepartment().isEmpty() || x.getPhone().isEmpty()) {
            return "Please fill in the name, department and phone.";
        }
        if (x.getName().length() > 100 || x.getDepartment().length() > 100) {
            return "The name and department can have at most 100 letters.";
        }
        // short numbers like 102 and landlines like 01-4123456 are allowed
        if (!x.getPhone().matches("\\d[\\d-]{1,13}\\d")) {
            return "Phone must be 3 to 15 digits, for example 102 or 01-4123456.";
        }
        return null;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
