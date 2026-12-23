package model;

/**
 * How many days one person was present and absent in a month.
 *
 * @author abhas
 */
public class AttendanceSummary {

    private String fullName;
    private String department;
    private int presentDays;
    private int absentDays;

    public AttendanceSummary(String fullName, String department, int presentDays, int absentDays) {
        this.fullName = fullName;
        this.department = department;
        this.presentDays = presentDays;
        this.absentDays = absentDays;
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public int getPresentDays() { return presentDays; }
    public void setPresentDays(int presentDays) { this.presentDays = presentDays; }

    public int getAbsentDays() { return absentDays; }
    public void setAbsentDays(int absentDays) { this.absentDays = absentDays; }
}