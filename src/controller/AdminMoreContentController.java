package controller;

import dao.TermsPolicyDao;
import dao.TermsPolicyDaoImpl;
import model.TermsPolicy;
import view.AdminDashMoreCont;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javax.swing.JOptionPane;

/**
 * Connects AdminDashMoreCont (view) to the content pages.
 *
 * @author samyam
 */
public class AdminMoreContentController {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private final TermsPolicyDao termsDao = new TermsPolicyDaoImpl();
    private final AdminDashMoreCont view;

    public AdminMoreContentController(AdminDashMoreCont view) {
        this.view = view;
        // these will open their own screens when the screens are ready
        view.addAnnouncementsListener(new ComingSoonListener());
        view.addEmergencyListener(new ComingSoonListener());
        view.addHospitalInfoListener(new ComingSoonListener());
        view.addTermsListener(new ComingSoonListener());
        view.addLogoutListener(new LogoutListener());
        showTermsVersion();
    }

    public void open() { view.setVisible(true); }
    public void close() { view.dispose(); }

    // Shows the newest version on the Terms and Privacy card
    private void showTermsVersion() {
        try {
            TermsPolicy policy = termsDao.getCurrentPolicy();
            if (policy == null) {
                view.getTermsVersionLabel().setText("No version yet");
            } else {
                view.getTermsVersionLabel().setText("Version " + policy.getVersion()
                        + " \u00b7 " + policy.getVersionDate().format(DATE_FORMAT));
            }
        } catch (SQLException ex) {
            view.getTermsVersionLabel().setText("Version not available");
            JOptionPane.showMessageDialog(view, "Database error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    class ComingSoonListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JOptionPane.showMessageDialog(view, "This page is coming soon.");
        }
    }

    // Runs when Logout is clicked
    class LogoutListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            close(); // will open Login after the branches are merged
        }
    }
}
