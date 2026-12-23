package controller;

import dao.FeedbackDao;
import dao.FeedbackDaoImpl;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import model.Feedback;
import view.FeedbackDialog;

/**
 * Connects FeedbackDialog (view) to the patient's feedback in the database.
 *
 * @author abhas
 */
public class FeedbackController {

    private final FeedbackDao feedbackDao = new FeedbackDaoImpl();
    private final FeedbackDialog feedbackView;
    private final int userId;
    private List<Feedback> feedbackList = new ArrayList<>();

    public FeedbackController(FeedbackDialog feedbackView, int userId) {
        this.feedbackView = feedbackView;
        this.userId = userId;
        feedbackView.addSendListener(new SendListener());
        feedbackView.addSelectListener(new SelectListener());
        feedbackView.addCloseListener(new CloseListener());
        loadFeedback();
    }

    public void open() {
        this.feedbackView.setLocationRelativeTo(feedbackView.getOwner());
        this.feedbackView.setVisible(true);
    }

    public void close() {
        this.feedbackView.dispose();
    }

    class SendListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String category = feedbackView.getCategoryBox().getSelectedItem().toString();
            String message = feedbackView.getMessageArea().getText().trim();
            if (message.isEmpty()) {
                JOptionPane.showMessageDialog(feedbackView, "Please write your message.");
                return;
            }
            if (message.length() > 500) {
                JOptionPane.showMessageDialog(feedbackView, "The message is too long. Please use 500 letters or less.");
                return;
            }
            if (feedbackDao.addFeedback(new Feedback(userId, category, message))) {
                JOptionPane.showMessageDialog(feedbackView, "Thank you. Your feedback was sent.");
                feedbackView.getMessageArea().setText("");
                loadFeedback();
            } else {
                JOptionPane.showMessageDialog(feedbackView, "Could not send your feedback. Please try again.");
            }
        }
    }

    class SelectListener implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            int row = feedbackView.getFeedbackTable().getSelectedRow();
            if (row < 0 || row >= feedbackList.size()) {
                return;
            }
            Feedback feedback = feedbackList.get(row);
            String reply = feedback.getReply().isEmpty() ? "No reply yet" : feedback.getReply();
            feedbackView.getReplyArea().setText("You: " + feedback.getMessage() + "\nReply: " + reply);
            feedbackView.getReplyArea().setCaretPosition(0);
        }
    }

    class CloseListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            close();
        }
    }

    private void loadFeedback() {
        DefaultTableModel model = (DefaultTableModel) feedbackView.getFeedbackTable().getModel();
        model.setRowCount(0);
        feedbackList = feedbackDao.getFeedbackByPatient(userId);
        for (Feedback feedback : feedbackList) {
            model.addRow(new Object[]{feedback.getCreatedAt(), feedback.getCategory(),
                feedback.getMessage(), feedback.getStatus()});
        }
        if (feedbackList.isEmpty()) {
            feedbackView.getReplyArea().setText("You have not sent any feedback yet.");
        } else {
            feedbackView.getFeedbackTable().setRowSelectionInterval(0, 0);
        }
    }
}
