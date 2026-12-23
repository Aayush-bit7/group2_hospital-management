package model;

/**
 * Which notifications one patient wants to get.
 *
 * @author abhas
 */
public class NotificationSetting {

    private int userId;
    private boolean bills;
    private boolean prescriptions;
    private boolean feedback;
    private boolean appointments;

    public NotificationSetting(int userId, boolean bills, boolean prescriptions, boolean feedback, boolean appointments) {
        this.userId = userId;
        this.bills = bills;
        this.prescriptions = prescriptions;
        this.feedback = feedback;
        this.appointments = appointments;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public boolean isBills() { return bills; }
    public void setBills(boolean bills) { this.bills = bills; }

    public boolean isPrescriptions() { return prescriptions; }
    public void setPrescriptions(boolean prescriptions) { this.prescriptions = prescriptions; }

    public boolean isFeedback() { return feedback; }
    public void setFeedback(boolean feedback) { this.feedback = feedback; }

    public boolean isAppointments() { return appointments; }
    public void setAppointments(boolean appointments) { this.appointments = appointments; }
}