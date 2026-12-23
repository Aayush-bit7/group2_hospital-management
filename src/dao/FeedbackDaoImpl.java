package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.Feedback;

/**
 * Saves and reads patient feedback.
 *
 * @author abhas
 */
public class FeedbackDaoImpl implements FeedbackDao {

    MySqlConnection mysql = new MySqlConnection();

    private static final String SELECT_FEEDBACK =
            "SELECT f.*, u.full_name, DATE_FORMAT(f.created_at, '%d %b %Y') AS created_date "
          + "FROM feedback f JOIN users u ON u.user_id = f.user_id ";

    @Override
    public boolean addFeedback(Feedback feedback) {
        String sql = "INSERT INTO feedback (user_id, category, message) VALUES (?, ?, ?)";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, feedback.getUserId());
            pstm.setString(2, feedback.getCategory());
            pstm.setString(3, feedback.getMessage());
            return pstm.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Feedback> getAllFeedback() {
        String sql = SELECT_FEEDBACK + "ORDER BY f.feedback_id DESC";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            return readFeedback(pstm);
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<Feedback> getFeedbackByPatient(int userId) {
        String sql = SELECT_FEEDBACK + "WHERE f.user_id = ? ORDER BY f.feedback_id DESC";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, userId);
            return readFeedback(pstm);
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public boolean updateFeedback(Feedback feedback) {
        String sql = "UPDATE feedback SET category = ?, status = ?, reply = ? WHERE feedback_id = ?";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, feedback.getCategory());
            pstm.setString(2, feedback.getStatus());
            pstm.setString(3, feedback.getReply());
            pstm.setInt(4, feedback.getFeedbackId());
            return pstm.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        }
    }

    private List<Feedback> readFeedback(PreparedStatement pstm) throws Exception {
        List<Feedback> list = new ArrayList<>();
        try (ResultSet rs = pstm.executeQuery()) {
            while (rs.next()) {
                Feedback feedback = new Feedback();
                feedback.setFeedbackId(rs.getInt("feedback_id"));
                feedback.setUserId(rs.getInt("user_id"));
                feedback.setPatientName(rs.getString("full_name"));
                feedback.setCategory(rs.getString("category"));
                feedback.setMessage(rs.getString("message"));
                feedback.setStatus(rs.getString("status"));
                feedback.setReply(rs.getString("reply") == null ? "" : rs.getString("reply"));
                feedback.setCreatedAt(rs.getString("created_date"));
                list.add(feedback);
            }
        }
        return list;
    }
}