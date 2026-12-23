package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.Notification;
import model.NotificationSetting;

/**
 * Saves and reads patient notifications and their settings.
 *
 * @author abhas
 */
public class NotificationDaoImpl implements NotificationDao {

    MySqlConnection mysql = new MySqlConnection();

    private static final String INSERT_NOTIFICATION =
            "INSERT IGNORE INTO notification (user_id, type, source_id, message) ";

    @Override
    public void addNewNotifications(int userId) {
        addFrom("SELECT user_id, 'Bill', bill_id, CONCAT('You got a new bill of Rs. ', FORMAT(total, 2)) "
              + "FROM bill WHERE status <> 'Paid' AND user_id = ?", userId);
        addFrom("SELECT r.user_id, 'Prescription', r.record_id, CONCAT(d.full_name, ' gave you a prescription') "
              + "FROM medical_record r JOIN doctor d ON d.doctor_id = r.doctor_id "
              + "WHERE r.record_id IN (SELECT record_id FROM prescription) AND r.user_id = ?", userId);
        addFrom("SELECT user_id, 'Feedback', feedback_id, 'The hospital replied to your feedback' "
              + "FROM feedback WHERE reply <> '' AND user_id = ?", userId);
    }

    @Override
    public List<Notification> getNotifications(int userId) {
        String sql = "SELECT n.*, DATE_FORMAT(n.created_at, '%d %b %Y') AS created_date FROM notification n "
                   + "LEFT JOIN notification_setting s ON s.user_id = n.user_id "
                   + "WHERE n.user_id = ? AND CASE n.type "
                   + "WHEN 'Bill' THEN COALESCE(s.bills, 1) "
                   + "WHEN 'Prescription' THEN COALESCE(s.prescriptions, 1) "
                   + "WHEN 'Feedback' THEN COALESCE(s.feedback, 1) "
                   + "ELSE COALESCE(s.appointments, 1) END = 1 "
                   + "ORDER BY n.notification_id DESC";
        List<Notification> list = new ArrayList<>();
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, userId);
            try (ResultSet rs = pstm.executeQuery()) {
                while (rs.next()) {
                    list.add(new Notification(rs.getInt("notification_id"), rs.getString("type"),
                            rs.getString("message"), rs.getBoolean("is_read"), rs.getString("created_date")));
                }
            }
            return list;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public boolean setRead(int notificationId, boolean read) {
        String sql = "UPDATE notification SET is_read = ? WHERE notification_id = ?";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setBoolean(1, read);
            pstm.setInt(2, notificationId);
            return pstm.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        }
    }

    @Override
    public NotificationSetting getSetting(int userId) {
        String sql = "SELECT * FROM notification_setting WHERE user_id = ?";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, userId);
            try (ResultSet rs = pstm.executeQuery()) {
                if (rs.next()) {
                    return new NotificationSetting(userId, rs.getBoolean("bills"), rs.getBoolean("prescriptions"),
                            rs.getBoolean("feedback"), rs.getBoolean("appointments"));
                }
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }
        return new NotificationSetting(userId, true, true, true, true);
    }

    @Override
    public boolean saveSetting(NotificationSetting setting) {
        String sql = "REPLACE INTO notification_setting (user_id, bills, prescriptions, feedback, appointments) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, setting.getUserId());
            pstm.setBoolean(2, setting.isBills());
            pstm.setBoolean(3, setting.isPrescriptions());
            pstm.setBoolean(4, setting.isFeedback());
            pstm.setBoolean(5, setting.isAppointments());
            return pstm.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        }
    }

    private void addFrom(String selectSql, int userId) {
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(INSERT_NOTIFICATION + selectSql)) {
            pstm.setInt(1, userId);
            pstm.executeUpdate();
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }
    }
}