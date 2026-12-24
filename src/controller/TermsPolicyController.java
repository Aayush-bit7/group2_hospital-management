package controller;

import dao.TermsPolicyDao;
import dao.TermsPolicyDaoImpl;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.TermsPolicy;
import view.TermsPolicyDialog;

/**
 * Shows the current terms and privacy policy and saves new versions.
 *
 * @author abhas
 */
public class TermsPolicyController {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private final TermsPolicyDao termsDao = new TermsPolicyDaoImpl();
    private final TermsPolicyDialog view;
    private List<TermsPolicy> versions = new ArrayList<>();

    public TermsPolicyController(TermsPolicyDialog view) {
        this.view = view;
        view.addSaveListener(new SaveListener());
        loadVersions();
    }

    public void open() {
        view.setLocationRelativeTo(view.getParent());
        view.setVisible(true);
    }

    public void close() {
        view.dispose();
    }

    class SaveListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            TermsPolicy policy = readForm();
            String error = validate(policy);
            if (error != null) {
                JOptionPane.showMessageDialog(view, error);
                return;
            }
            try {
                if (termsDao.addVersion(policy)) {
                    JOptionPane.showMessageDialog(view, "Version " + policy.getVersion() + " saved.");
                    loadVersions();
                } else {
                    showError("Could not save the new version. Please try again.");
                }
            } catch (SQLException ex) {
                showError("Database error: " + ex.getMessage());
            }
        }
    }

    private void loadVersions() {
        try {
            versions = termsDao.getAllVersions();
            DefaultTableModel model = (DefaultTableModel) view.getVersionTable().getModel();
            model.setRowCount(0);
            for (TermsPolicy policy : versions) {
                model.addRow(new Object[]{policy.getVersion(), policy.getVersionDate().format(DATE_FORMAT)});
            }
            TermsPolicy current = termsDao.getCurrentPolicy();
            if (current != null) {
                view.getTermsArea().setText(current.getTermsText());
                view.getPrivacyArea().setText(current.getPrivacyText());
            }
            view.getVersionField().setText("");
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private TermsPolicy readForm() {
        TermsPolicy policy = new TermsPolicy();
        policy.setVersion(view.getVersionField().getText().trim());
        policy.setTermsText(view.getTermsArea().getText().trim());
        policy.setPrivacyText(view.getPrivacyArea().getText().trim());
        return policy;
    }

    private String validate(TermsPolicy policy) {
        if (policy.getVersion().isEmpty() || policy.getTermsText().isEmpty()
                || policy.getPrivacyText().isEmpty()) {
            return "Please fill in the version, terms and privacy policy.";
        }
        if (!policy.getVersion().matches("v\\d{1,3}\\.\\d{1,3}")) {
            return "Please write the version like v1.1.";
        }
        for (TermsPolicy old : versions) {
            if (old.getVersion().equals(policy.getVersion())) {
                return "Version " + policy.getVersion() + " already exists. Please use a new one.";
            }
        }
        return null;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
