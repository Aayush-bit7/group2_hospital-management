package controller;

import dao.NotificationDao;
import dao.NotificationDaoImpl;
import dao.ProfileDao;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import model.Notification;
import model.Userdata;
import view.FeedbackDialog;
import view.LoginForm;
import view.NotificationDialog;
import view.PatientHomeView;
import view.PatientProfileView;

/**
 * Connects PatientHomeView (view) to the patient's details and notifications in the database.
 *
 * @author abhas
 */
public class PatientHomeController {

    private final ProfileDao profileDao = new ProfileDao();
    private final NotificationDao notificationDao = new NotificationDaoImpl();
    private final PatientHomeView homeView;
    private final int userId;

    public PatientHomeController(PatientHomeView homeView, int userId) {
        this.homeView = homeView;
        this.userId = userId;
        homeView.addProfileListener(new ProfileListener());
        homeView.addFeedbackListener(new FeedbackListener());
        homeView.addNotificationsListener(new NotificationsListener());
        homeView.addLogoutListener(new LogoutListener());
        ((DefaultTableModel) homeView.getAppointmentsTable().getModel()).setRowCount(0);
        loadPatient();
        showUnreadCount();
    }

    public void open() {
        this.homeView.setVisible(true);
    }

    public void close() {
        this.homeView.dispose();
    }

    class ProfileListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            new PatientProfileController(new PatientProfileView(), userId).open();
            close();
        }
    }

    class FeedbackListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            new FeedbackController(new FeedbackDialog(homeView, true), userId).open();
        }
    }

    class NotificationsListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            new NotificationController(new NotificationDialog(homeView, true), userId).open();
            showUnreadCount();
        }
    }

    class LogoutListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            new LoginController(new LoginForm()).open();
            close();
        }
    }

    private void loadPatient() {
        Userdata user = profileDao.getUser(userId);
        if (user == null) {
            JOptionPane.showMessageDialog(homeView, "Could not load your details.");
            return;
        }
        String name = user.getFullName().trim();
        homeView.getWelcomeLabel().setText("Hello, " + name.split(" ")[0]);
        homeView.getUserNameLabel().setText(name);
        homeView.getAvatarLabel().setText("   " + name.substring(0, 1).toUpperCase());
    }

    private void showUnreadCount() {
        notificationDao.addNewNotifications(userId);
        int unread = 0;
        for (Notification notification : notificationDao.getNotifications(userId)) {
            if (!notification.isRead()) {
                unread++;
            }
        }
        homeView.getNotificationsButton().setText(unread == 0 ? "Notifications" : "Notifications (" + unread + ")");
    }
}
