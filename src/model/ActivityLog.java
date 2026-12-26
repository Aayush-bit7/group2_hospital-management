package model;

/**
 * One line of the activity log: what changed, for which user, and who did it.
 *
 * @author abhas
 */
public class ActivityLog {

    private String createdAt;
    private String action;
    private String userName;
    private String doneBy;

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getDoneBy() { return doneBy; }
    public void setDoneBy(String doneBy) { this.doneBy = doneBy; }
}