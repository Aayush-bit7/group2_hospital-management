package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.HealthCard;

/**
 * Saves and reads digital health cards.
 *
 * @author abhas
 */
public class HealthCardDaoImpl implements HealthCardDao {

    MySqlConnection mysql = new MySqlConnection();

    private static final String SELECT_CARD =
            "SELECT c.*, u.full_name, u.phone, u.address, "
          + "DATE_FORMAT(c.issued_at, '%d %b %Y') AS issued_date, "
          + "DATE_FORMAT(u.date_of_birth, '%d %b %Y') AS birth_date, "
          + "(SELECT DATE_FORMAT(MAX(m.created_at), '%d %b %Y') FROM medical_record m "
          + "WHERE m.user_id = c.user_id) AS last_visit "
          + "FROM health_card c JOIN users u ON u.user_id = c.user_id ";

    @Override
    public HealthCard getCurrentCard(int userId) {
        String sql = SELECT_CARD + "WHERE c.user_id = ? ORDER BY c.card_id DESC LIMIT 1";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, userId);
            List<HealthCard> list = readCards(pstm);
            return list.isEmpty() ? null : list.get(0);
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return null;
        }
    }

    @Override
    public HealthCard findByNumber(String cardNumber) {
        String sql = SELECT_CARD + "WHERE c.card_number = ?";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, cardNumber);
            List<HealthCard> list = readCards(pstm);
            return list.isEmpty() ? null : list.get(0);
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return null;
        }
    }

    @Override
    public List<HealthCard> getAllCards() {
        String sql = SELECT_CARD + "ORDER BY c.status = 'Lost' DESC, c.card_id DESC";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            return readCards(pstm);
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public boolean giveNewCard(int userId) {
        String countSql = "SELECT COUNT(*), SUM(status = 'Active') FROM health_card WHERE user_id = ?";
        String replaceSql = "UPDATE health_card SET status = 'Replaced' WHERE user_id = ?";
        String insertSql = "INSERT INTO health_card (user_id, card_number) VALUES (?, ?)";
        try (Connection conn = mysql.openConnection();
             PreparedStatement countStm = conn.prepareStatement(countSql);
             PreparedStatement replaceStm = conn.prepareStatement(replaceSql);
             PreparedStatement insertStm = conn.prepareStatement(insertSql)) {
            conn.setAutoCommit(false);
            countStm.setInt(1, userId);
            int oldCards = 0;
            try (ResultSet rs = countStm.executeQuery()) {
                if (rs.next()) {
                    oldCards = rs.getInt(1);
                    if (rs.getInt(2) > 0) {
                        return false;
                    }
                }
            }
            replaceStm.setInt(1, userId);
            replaceStm.executeUpdate();
            insertStm.setInt(1, userId);
            insertStm.setString(2, String.format("MH-%04d-%d", userId, oldCards + 1));
            insertStm.executeUpdate();
            conn.commit();
            return true;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean reportLost(int userId) {
        String sql = "UPDATE health_card SET status = 'Lost' WHERE user_id = ? AND status = 'Active'";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, userId);
            return pstm.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        }
    }

    private List<HealthCard> readCards(PreparedStatement pstm) throws Exception {
        List<HealthCard> list = new ArrayList<>();
        try (ResultSet rs = pstm.executeQuery()) {
            while (rs.next()) {
                HealthCard card = new HealthCard();
                card.setCardId(rs.getInt("card_id"));
                card.setUserId(rs.getInt("user_id"));
                card.setCardNumber(rs.getString("card_number"));
                card.setStatus(rs.getString("status"));
                card.setIssuedAt(rs.getString("issued_date"));
                card.setPatientName(rs.getString("full_name"));
                card.setPhone(rs.getString("phone"));
                card.setAddress(rs.getString("address") == null ? "" : rs.getString("address"));
                card.setBirthDate(rs.getString("birth_date") == null ? "" : rs.getString("birth_date"));
                card.setLastVisit(rs.getString("last_visit") == null ? "" : rs.getString("last_visit"));
                list.add(card);
            }
        }
        return list;
    }
}
