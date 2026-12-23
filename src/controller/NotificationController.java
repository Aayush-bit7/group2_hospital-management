package controller;

import dao.NotificationDao;
import dao.NotificationDaoImpl;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Notification;
import model.NotificationSetting;
import view.NotificationDialog;

/**
 * Connects NotificationDialog (view) to the patient's notifications in the database.
 *
 * @author abhas
 */
public class NotificationController {

    private final NotificationDao notificationDao = new NotificationDaoImpl();
    private final NotificationDialog notificationView;
    private final int userId;
    private final List<Integer> newIds = new ArrayList<>();
    private List<Notification> notificationList = new ArrayList<>();

    public NotificationController(NotificationDialog notificationView, int userId) {
        this.notificationView = notificationView;
        this.userId = userId;
        notificationView.getNotificationsTable().setDefaultRenderer(String.class, new NewRowRenderer());
        notificationView.addMarkUnreadListener(new MarkUnreadListener());
        notificationView.addSettingListener(new SettingListener());
        notificationView.addCloseListener(new CloseListener());
        notificationDao.addNewNotifications(userId);
        loadSetting();
        loadNotifications();
        markAllRead();
    }

    public void open() {
        this.notificationView.setLocationRelativeTo(notificationView.getOwner());
        this.notificationView.setVisible(true);
    }

    public void close() {
        this.notificationView.dispose();
    }

    class MarkUnreadListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int row = notificationView.getNotificationsTable().getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(notificationView, "Please select a notification in the table first.");
                return;
            }
            if (notificationDao.setRead(notificationList.get(row).getNotificationId(), false)) {
                JOptionPane.showMessageDialog(notificationView, "Marked as unread.");
                loadNotifications();
            } else {
                JOptionPane.showMessageDialog(notificationView, "Could not change the notification. Please try again.");
            }
        }
    }

    class SettingListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            NotificationSetting setting = notificationDao.getSetting(userId);
            setting.setBills(notificationView.getBillsBox().isSelected());
            setting.setPrescriptions(notificationView.getPrescriptionsBox().isSelected());
            setting.setFeedback(notificationView.getFeedbackBox().isSelected());
            if (!notificationDao.saveSetting(setting)) {
                JOptionPane.showMessageDialog(notificationView, "Could not save the settings. Please try again.");
                loadSetting();
            }
            loadNotifications();
        }
    }

    class CloseListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            close();
        }
    }

    class NewRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            boolean isNew = table.getValueAt(row, 0).equals("New");
            setFont(table.getFont().deriveFont(isNew ? Font.BOLD : Font.PLAIN));
            if (!isSelected) {
                setBackground(isNew ? new Color(225, 245, 238) : Color.WHITE);
            }
            return this;
        }
    }

    private void loadSetting() {
        NotificationSetting setting = notificationDao.getSetting(userId);
        notificationView.getBillsBox().setSelected(setting.isBills());
        notificationView.getPrescriptionsBox().setSelected(setting.isPrescriptions());
        notificationView.getFeedbackBox().setSelected(setting.isFeedback());
    }

    private void loadNotifications() {
        DefaultTableModel model = (DefaultTableModel) notificationView.getNotificationsTable().getModel();
        model.setRowCount(0);
        notificationList = notificationDao.getNotifications(userId);
        for (Notification notification : notificationList) {
            boolean isNew = !notification.isRead() || newIds.contains(notification.getNotificationId());
            model.addRow(new Object[]{isNew ? "New" : "Read", notification.getMessage(), notification.getCreatedAt()});
        }
    }

    private void markAllRead() {
        for (Notification notification : notificationList) {
            if (!notification.isRead()) {
                newIds.add(notification.getNotificationId());
                notificationDao.setRead(notification.getNotificationId(), true);
            }
        }
    }
}
