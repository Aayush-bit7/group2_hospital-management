package model;

/**
 * One notification for a patient, like a new bill or a reply to feedback.
 *
 * @author abhas
 */
public class Notification {

    private int notificationId;
    private String type;
    private String message;
    private boolean read;
    private String createdAt;

    public Notification(int notificationId, String type, String message, boolean read, String createdAt) {
        this.notificationId = notificationId;
        this.type = type;
        this.message = message;
        this.read = read;
        this.createdAt = createdAt;
    }

    public int getNotificationId() { return notificationId; }
    public void setNotificationId(int notificationId) { this.notificationId = notificationId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
