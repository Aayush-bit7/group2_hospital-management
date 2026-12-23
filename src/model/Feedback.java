package model;

/**
 * One complaint or feedback from a patient, with the admin's reply.
 *
 * @author abhas
 */
public class Feedback {

    private int feedbackId;
    private int userId;
    private String patientName;
    private String category;
    private String message;
    private String status;
    private String reply;
    private String createdAt;

    public Feedback() {
    }

    public Feedback(int userId, String category, String message) {
        this.userId = userId;
        this.category = category;
        this.message = message;
    }

    public int getFeedbackId() { return feedbackId; }
    public void setFeedbackId(int feedbackId) { this.feedbackId = feedbackId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getReply() { return reply; }
    public void setReply(String reply) { this.reply = reply; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}