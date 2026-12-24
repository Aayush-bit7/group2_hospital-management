package model;

import java.time.LocalDate;

/**
 * One row of the announcement table.
 *
 * @author samyam
 */
public class Announcement {

    private int announcementId;
    private String title;
    private String message;
    private LocalDate datePosted;

    public int getAnnouncementId() { return announcementId; }
    public void setAnnouncementId(int announcementId) { this.announcementId = announcementId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public LocalDate getDatePosted() { return datePosted; }
    public void setDatePosted(LocalDate datePosted) { this.datePosted = datePosted; }
}
