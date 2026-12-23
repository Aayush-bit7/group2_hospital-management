package model;

/**
 * One person's shift and attendance for one day.
 *
 * @author abhas
 */
public class StaffAttendance {

    private int personId;
    private String fullName;
    private String department;
    private String shift;
    private String status;

    public StaffAttendance(int personId, String fullName, String department, String shift, String status) {
        this.personId = personId;
        this.fullName = fullName;
        this.department = department;
        this.shift = shift;
        this.status = status;
    }

    public int getPersonId() { return personId; }
    public void setPersonId(int personId) { this.personId = personId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
