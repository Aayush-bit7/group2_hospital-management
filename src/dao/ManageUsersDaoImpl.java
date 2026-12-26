package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.ActivityLog;
import model.Userdata;

/**
 * Reads and changes user accounts, and writes every change in the activity log.
 *
 * @author abhas
 */
public class ManageUsersDaoImpl implements ManageUsersDao {

    MySqlConnection mysql = new MySqlConnection();

    @Override
    public List<Userdata> getAllUsers() {
        List<Userdata> list = new ArrayList<>();
        String sql = "SELECT user_id, full_name, email, role, status FROM users ORDER BY full_name, user_id";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {
            while (rs.next()) {
                Userdata user = new Userdata();
                user.setUserId(rs.getInt("user_id"));
                user.setFullName(rs.getString("full_name"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role"));
                user.setStatus(rs.getString("status"));
                list.add(user);
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }
        return list;
    }

    @Override
    public boolean updateRole(Userdata user, String newRole, int adminId) {
        String sql = "UPDATE users SET role = ? WHERE user_id = ?";
        String action = "Role changed: " + user.getRole() + " to " + newRole;
        return saveChange(sql, newRole, user.getUserId(), action, adminId);
    }

    @Override
    public boolean updateStatus(Userdata user, String newStatus, int adminId) {
        String sql = "UPDATE users SET status = ? WHERE user_id = ?";
        String action = newStatus.equals("Blocked") ? "Account blocked" : "Account unblocked";
        return saveChange(sql, newStatus, user.getUserId(), action, adminId);
    }

    @Override
    public List<ActivityLog> getActivityLog() {
        List<ActivityLog> list = new ArrayList<>();
        String sql = "SELECT DATE_FORMAT(l.created_at, '%d %b %Y') AS created_date, l.action, "
                + "u.full_name AS user_name, a.full_name AS admin_name "
                + "FROM activity_log l JOIN users u ON u.user_id = l.user_id "
                + "JOIN users a ON a.user_id = l.done_by ORDER BY l.log_id DESC";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {
            while (rs.next()) {
                ActivityLog log = new ActivityLog();
                log.setCreatedAt(rs.getString("created_date"));
                log.setAction(rs.getString("action"));
                log.setUserName(rs.getString("user_name"));
                log.setDoneBy(rs.getString("admin_name"));
                list.add(log);
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }
        return list;
    }

    private boolean saveChange(String sql, String value, int userId, String action, int adminId) {
        String logSql = "INSERT INTO activity_log (action, user_id, done_by) VALUES (?, ?, ?)";
        try (Connection conn = mysql.openConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement update = conn.prepareStatement(sql);
                 PreparedStatement log = conn.prepareStatement(logSql)) {
                update.setString(1, value);
                update.setInt(2, userId);
                log.setString(1, action);
                log.setInt(2, userId);
                log.setInt(3, adminId);
                boolean saved = update.executeUpdate() > 0 && log.executeUpdate() > 0;
                if (saved) {
                    conn.commit();
                } else {
                    conn.rollback();
                }
                return saved;
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        }
    }
}