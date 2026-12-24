package controller;

import dao.AnnouncementDao;
import dao.AnnouncementDaoImpl;
import model.Announcement;
import view.AnnouncementDialog;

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
 * Connects AnnouncementDialog (view) to AnnouncementDao (database).
 *
 * @author samyam
 */
public class AnnouncementController {

    private final AnnouncementDao announcementDao = new AnnouncementDaoImpl();
    private final AnnouncementDialog view;
    private List<Announcement> shownRows = new ArrayList<>();
    private int selectedId = 0;

    public AnnouncementController(AnnouncementDialog view) {
        this.view = view;
        view.addPostListener(new PostListener());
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

    // Runs when Post is clicked
    class PostListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Announcement x = readForm();
            String error = validate(x);
            if (error != null) {
                JOptionPane.showMessageDialog(view, error);
                return;
            }
            try {
                if (announcementDao.addAnnouncement(x)) {
                    JOptionPane.showMessageDialog(view, "Announcement posted.");
                    clearForm();
                    refreshTable();
                } else {
                    showError("Could not save the announcement. Please try again.");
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
                JOptionPane.showMessageDialog(view, "Select an announcement from the table first.");
                return;
            }
            Announcement x = readForm();
            x.setAnnouncementId(selectedId);
            String error = validate(x);
            if (error != null) {
                JOptionPane.showMessageDialog(view, error);
                return;
            }
            try {
                if (announcementDao.updateAnnouncement(x)) {
                    JOptionPane.showMessageDialog(view, "Announcement updated.");
                } else {
                    showError("Announcement not found. It may have been deleted.");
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
                JOptionPane.showMessageDialog(view, "Select an announcement from the table first.");
                return;
            }
            int sure = JOptionPane.showConfirmDialog(view, "Delete this announcement? This cannot be undone.",
                    "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (sure != JOptionPane.YES_OPTION) {
                return;
            }
            try {
                if (announcementDao.deleteAnnouncement(selectedId)) {
                    JOptionPane.showMessageDialog(view, "Announcement deleted.");
                } else {
                    showError("Announcement not found. It may have been deleted.");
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
            int row = view.getAnnouncementTable().getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0 && row < shownRows.size()) {
                loadIntoForm(shownRows.get(row));
            }
        }
    }

    private void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) view.getAnnouncementTable().getModel();
        model.setRowCount(0);
        shownRows = new ArrayList<>();
        try {
            shownRows = announcementDao.getAllAnnouncements();
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
            return;
        }
        for (Announcement x : shownRows) {
            model.addRow(new Object[]{x.getTitle(), x.getMessage(), x.getDatePosted()});
        }
        if (shownRows.isEmpty()) {
            model.addRow(new Object[]{"No announcements yet", "", ""});
        }
    }

    private Announcement readForm() {
        Announcement x = new Announcement();
        x.setTitle(view.getTitleField().getText().trim());
        x.setMessage(view.getMessageArea().getText().trim());
        return x;
    }

    private void loadIntoForm(Announcement x) {
        selectedId = x.getAnnouncementId();
        view.getTitleField().setText(x.getTitle());
        view.getMessageArea().setText(x.getMessage());
    }

    private void clearForm() {
        selectedId = 0;
        view.getAnnouncementTable().clearSelection();
        view.getTitleField().setText("");
        view.getMessageArea().setText("");
    }

    // Returns the error message, or null if everything is fine
    private String validate(Announcement x) {
        if (x.getTitle().isEmpty() || x.getMessage().isEmpty()) {
            return "Please enter a title and a message.";
        }
        if (x.getTitle().length() > 100) {
            return "The title can have at most 100 letters.";
        }
        return null;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
