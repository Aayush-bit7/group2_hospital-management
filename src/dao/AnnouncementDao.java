package dao;

import model.Announcement;

import java.sql.SQLException;
import java.util.List;

/**
 * Database work for the announcement table.
 *
 * @author samyam
 */
public interface AnnouncementDao {

    /** Saves a new announcement with today's date. */
    boolean addAnnouncement(Announcement a) throws SQLException;

    /** Changes the title and message. */
    boolean updateAnnouncement(Announcement a) throws SQLException;

    /** Deletes an announcement by id. */
    boolean deleteAnnouncement(int announcementId) throws SQLException;

    /** Gets all announcements, newest first. */
    List<Announcement> getAllAnnouncements() throws SQLException;
}
