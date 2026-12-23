package dao;

import java.util.List;
import model.AttendanceSummary;
import model.StaffAttendance;

/**
 * What the app can do with staff attendance in the database.
 *
 * @author abhas
 */
public interface AttendanceDao {

    List<StaffAttendance> getAttendance(String workDate, String department);

    boolean saveAttendance(StaffAttendance attendance, String workDate);

    List<AttendanceSummary> getMonthlySummary(String month);
}