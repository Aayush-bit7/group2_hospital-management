package dao;

import model.Announcement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads rows of the announcement table.
 *
 * @author samyam
 */
public class AnnouncementDaoImpl extends BaseDao implements AnnouncementDao {

    @Override
    public boolean addAnnouncement(Announcement a) throws SQLException {
        String sql = "INSERT INTO announcement (title, message, date_posted) VALUES (?, ?, CURDATE())";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getTitle());
            ps.setString(2, a.getMessage());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateAnnouncement(Announcement a) throws SQLException {
        String sql = "UPDATE announcement SET title = ?, message = ? WHERE announcement_id = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, a.getTitle());
            ps.setString(2, a.getMessage());
            ps.setInt(3, a.getAnnouncementId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteAnnouncement(int announcementId) throws SQLException {
        String sql = "DELETE FROM announcement WHERE announcement_id = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, announcementId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Announcement> getAllAnnouncements() throws SQLException {
        String sql = "SELECT * FROM announcement ORDER BY date_posted DESC, announcement_id DESC";
        List<Announcement> list = new ArrayList<>();
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(readRow(rs));
            }
        }
        return list;
    }

    private Announcement readRow(ResultSet rs) throws SQLException {
        Announcement a = new Announcement();
        a.setAnnouncementId(rs.getInt("announcement_id"));
        a.setTitle(rs.getString("title"));
        a.setMessage(rs.getString("message"));
        a.setDatePosted(rs.getDate("date_posted").toLocalDate());
        return a;
    }
}
