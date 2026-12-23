package controller;

import dao.FeedbackDao;
import dao.FeedbackDaoImpl;
import dao.ProfileDao;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import model.Feedback;
import model.Userdata;
import view.LoginForm;
import view.PatientHomeView;
import view.PatientProfileView;

/**
 * Connects PatientHomeView (view) to the patient's details and feedback in the database.
 *
 * @author abhas
 */
public class PatientHomeController {

    private final ProfileDao profileDao = new ProfileDao();
    private final FeedbackDao feedbackDao = new FeedbackDaoImpl();
    private final PatientHomeView homeView;
    private final int userId;

    public PatientHomeController(PatientHomeView homeView, int userId) {
        this.homeView = homeView;
        this.userId = userId;
        homeView.addProfileListener(new ProfileListener());
        homeView.addFeedbackListener(new FeedbackListener());
        homeView.addLogoutListener(new LogoutListener());
        ((DefaultTableModel) homeView.getAppointmentsTable().getModel()).setRowCount(0);
        loadPatient();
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
            String[] choices = {"New feedback", "My feedback"};
            int choice = JOptionPane.showOptionDialog(homeView, "What do you want to do?", "Feedback",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE, null, choices, choices[0]);
            if (choice == 0) {
                sendFeedback();
            } else if (choice == 1) {
                showMyFeedback();
            }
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

    private void sendFeedback() {
        JComboBox<String> cmbCategory = new JComboBox<>(new String[]{"Billing", "Staff Behavior", "Facility"});
        JTextArea txtMessage = new JTextArea(5, 30);
        txtMessage.setLineWrap(true);
        txtMessage.setWrapStyleWord(true);
        Object[] form = {"Category", cmbCategory, "Your message", new JScrollPane(txtMessage)};

        while (JOptionPane.showConfirmDialog(homeView, form, "New feedback",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String message = txtMessage.getText().trim();
            if (message.isEmpty()) {
                JOptionPane.showMessageDialog(homeView, "Please write your message.");
            } else if (message.length() > 500) {
                JOptionPane.showMessageDialog(homeView, "The message is too long. Please use 500 letters or less.");
            } else if (feedbackDao.addFeedback(new Feedback(userId, cmbCategory.getSelectedItem().toString(), message))) {
                JOptionPane.showMessageDialog(homeView, "Thank you. Your feedback was sent.");
                return;
            } else {
                JOptionPane.showMessageDialog(homeView, "Could not send your feedback. Please try again.");
            }
        }
    }

    private void showMyFeedback() {
        List<Feedback> feedbackList = feedbackDao.getFeedbackByPatient(userId);
        if (feedbackList.isEmpty()) {
            JOptionPane.showMessageDialog(homeView, "You have not sent any feedback yet.");
            return;
        }
        StringBuilder text = new StringBuilder();
        for (Feedback feedback : feedbackList) {
            text.append(feedback.getCreatedAt()).append("  |  ").append(feedback.getCategory())
                    .append("  |  ").append(feedback.getStatus()).append("\n");
            text.append("You: ").append(feedback.getMessage()).append("\n");
            text.append("Reply: ").append(feedback.getReply().isEmpty() ? "No reply yet" : feedback.getReply())
                    .append("\n\n");
        }
        JTextArea txtFeedback = new JTextArea(text.toString().trim(), 12, 40);
        txtFeedback.setEditable(false);
        txtFeedback.setLineWrap(true);
        txtFeedback.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(homeView, new JScrollPane(txtFeedback), "My feedback", JOptionPane.PLAIN_MESSAGE);
    }
}