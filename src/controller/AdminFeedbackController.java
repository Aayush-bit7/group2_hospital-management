package controller;

import dao.AttendanceDao;
import dao.AttendanceDaoImpl;
import dao.FeedbackDao;
import dao.FeedbackDaoImpl;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import model.AttendanceSummary;
import model.Feedback;
import model.StaffAttendance;
import view.AdminFeedbackView;

/**
 * Connects AdminFeedbackView (view) to the feedback and attendance in the database.
 *
 * @author abhas
 */
public class AdminFeedbackController {

    private final FeedbackDao feedbackDao = new FeedbackDaoImpl();
    private final AttendanceDao attendanceDao = new AttendanceDaoImpl();
    private final AdminFeedbackView feedbackView;
    private List<Feedback> feedbackList = new ArrayList<>();
    private List<StaffAttendance> attendanceList = new ArrayList<>();

    public AdminFeedbackController(AdminFeedbackView feedbackView) {
        this.feedbackView = feedbackView;
        feedbackView.getDateChooser().setDate(new Date());
        feedbackView.addFeedbackSelectionListener(new FeedbackSelectionListener());
        feedbackView.addSaveFeedbackListener(new SaveFeedbackListener());
        feedbackView.addDateListener(new DateListener());
        feedbackView.addDepartmentListener(new DepartmentListener());
        feedbackView.addAttendanceSelectionListener(new AttendanceSelectionListener());
        feedbackView.addSaveAttendanceListener(new SaveAttendanceListener());
        feedbackView.addMonthlySummaryListener(new MonthlySummaryListener());
        feedbackView.addLogoutListener(new LogoutListener());
        loadFeedback();
        loadAttendance();
        new HealthCardController(feedbackView);
    }

    public void open() {
        this.feedbackView.setVisible(true);
    }

    public void close() {
        this.feedbackView.dispose();
    }

    class FeedbackSelectionListener implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            if (!e.getValueIsAdjusting()) {
                showFeedback();
            }
        }
    }

    class SaveFeedbackListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int row = feedbackView.getFeedbackTable().getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(feedbackView, "Please select a complaint in the table first.");
                return;
            }
            String status = feedbackView.getStatusBox().getSelectedItem().toString();
            String reply = feedbackView.getReplyArea().getText().trim();
            if (status.equals("Resolved") && reply.isEmpty()) {
                JOptionPane.showMessageDialog(feedbackView, "Please write a reply before you mark it Resolved.");
                return;
            }
            if (reply.length() > 500) {
                JOptionPane.showMessageDialog(feedbackView, "The reply is too long. Please use 500 letters or less.");
                return;
            }
            Feedback feedback = feedbackList.get(row);
            feedback.setCategory(feedbackView.getCategoryBox().getSelectedItem().toString());
            feedback.setStatus(status);
            feedback.setReply(reply);
            if (feedbackDao.updateFeedback(feedback)) {
                JOptionPane.showMessageDialog(feedbackView, "Complaint saved.");
                loadFeedback();
            } else {
                JOptionPane.showMessageDialog(feedbackView, "Could not save the complaint. Please try again.");
            }
        }
    }

    class DateListener implements PropertyChangeListener {
        @Override
        public void propertyChange(PropertyChangeEvent e) {
            loadAttendance();
        }
    }

    class DepartmentListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            loadAttendance();
        }
    }

    class AttendanceSelectionListener implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            if (!e.getValueIsAdjusting()) {
                showPerson();
            }
        }
    }

    class SaveAttendanceListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int row = feedbackView.getAttendanceTable().getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(feedbackView, "Please select a person in the table first.");
                return;
            }
            String workDate = formatDate("yyyy-MM-dd");
            String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            if (workDate.compareTo(today) > 0) {
                JOptionPane.showMessageDialog(feedbackView, "You cannot mark attendance for a future date.");
                return;
            }
            StaffAttendance person = attendanceList.get(row);
            person.setShift(feedbackView.getShiftBox().getSelectedItem().toString());
            person.setStatus(feedbackView.getAttendanceBox().getSelectedItem().toString());
            if (attendanceDao.saveAttendance(person, workDate)) {
                JOptionPane.showMessageDialog(feedbackView, "Attendance saved.");
                loadAttendance();
            } else {
                JOptionPane.showMessageDialog(feedbackView, "Could not save the attendance. Please try again.");
            }
        }
    }

    class MonthlySummaryListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (feedbackView.getDateChooser().getDate() == null) {
                JOptionPane.showMessageDialog(feedbackView, "Please choose a date.");
                return;
            }
            List<AttendanceSummary> summaries = attendanceDao.getMonthlySummary(formatDate("yyyy-MM"));
            if (summaries.isEmpty()) {
                JOptionPane.showMessageDialog(feedbackView, "Could not load the summary. Please try again.");
                return;
            }
            StringBuilder text = new StringBuilder("Attendance for " + formatDate("MMMM yyyy") + "\n\n");
            for (AttendanceSummary summary : summaries) {
                text.append(summary.getFullName()).append(" (").append(summary.getDepartment()).append("):  Present ")
                        .append(summary.getPresentDays()).append(",  Absent ").append(summary.getAbsentDays()).append("\n");
            }
            JOptionPane.showMessageDialog(feedbackView, text.toString(), "Monthly summary", JOptionPane.PLAIN_MESSAGE);
        }
    }

    class LogoutListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            close();
        }
    }

    private void loadFeedback() {
        feedbackModel().setRowCount(0);
        feedbackList = feedbackDao.getAllFeedback();
        for (Feedback feedback : feedbackList) {
            feedbackModel().addRow(new Object[]{feedback.getPatientName(), feedback.getMessage(),
                feedback.getCategory(), feedback.getStatus(), feedback.getCreatedAt()});
        }
        showFeedback();
    }

    private void showFeedback() {
        int row = feedbackView.getFeedbackTable().getSelectedRow();
        if (row < 0) {
            feedbackView.getComplaintFromLabel().setText("Select a complaint in the table");
            feedbackView.getComplaintArea().setText("");
            feedbackView.getReplyArea().setText("");
            feedbackView.getCategoryBox().setSelectedIndex(0);
            feedbackView.getStatusBox().setSelectedIndex(0);
            return;
        }
        Feedback feedback = feedbackList.get(row);
        feedbackView.getComplaintFromLabel().setText("Complaint from " + feedback.getPatientName());
        feedbackView.getComplaintArea().setText(feedback.getMessage());
        feedbackView.getReplyArea().setText(feedback.getReply());
        feedbackView.getCategoryBox().setSelectedItem(feedback.getCategory());
        feedbackView.getStatusBox().setSelectedItem(feedback.getStatus());
    }

    private void loadAttendance() {
        attendanceModel().setRowCount(0);
        attendanceList = new ArrayList<>();
        if (feedbackView.getDateChooser().getDate() == null) {
            JOptionPane.showMessageDialog(feedbackView, "Please choose a date.");
            showPerson();
            return;
        }
        String department = feedbackView.getDepartmentBox().getSelectedItem().toString();
        attendanceList = attendanceDao.getAttendance(formatDate("yyyy-MM-dd"), department);
        for (StaffAttendance person : attendanceList) {
            attendanceModel().addRow(new Object[]{person.getFullName(), person.getDepartment(),
                person.getShift(), person.getStatus()});
        }
        showPerson();
    }

    private void showPerson() {
        int row = feedbackView.getAttendanceTable().getSelectedRow();
        feedbackView.getShiftBox().setSelectedIndex(0);
        feedbackView.getAttendanceBox().setSelectedIndex(0);
        if (row < 0) {
            feedbackView.getSelectedStaffLabel().setText("Select a person in the table");
            return;
        }
        StaffAttendance person = attendanceList.get(row);
        feedbackView.getSelectedStaffLabel().setText("Selected: " + person.getFullName());
        if (!person.getStatus().equals("Not marked")) {
            feedbackView.getShiftBox().setSelectedItem(person.getShift());
            feedbackView.getAttendanceBox().setSelectedItem(person.getStatus());
        }
    }

    private String formatDate(String pattern) {
        return new SimpleDateFormat(pattern).format(feedbackView.getDateChooser().getDate());
    }

    private DefaultTableModel feedbackModel() {
        return (DefaultTableModel) feedbackView.getFeedbackTable().getModel();
    }

    private DefaultTableModel attendanceModel() {
        return (DefaultTableModel) feedbackView.getAttendanceTable().getModel();
    }
}