package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.AttendanceSummary;
import model.StaffAttendance;

/**
 * Saves and reads the attendance of doctors, nurses and staff.
 *
 * @author abhas
 */
public class AttendanceDaoImpl implements AttendanceDao {

    MySqlConnection mysql = new MySqlConnection();

    @Override
    public List<StaffAttendance> getAttendance(String workDate, String department) {
        String sql = "SELECT * FROM ("
                   + "SELECT d.doctor_id AS person_id, d.full_name, 'Doctor' AS department, a.shift, a.status "
                   + "FROM doctor d LEFT JOIN attendance a ON a.doctor_id = d.doctor_id AND a.work_date = ? "
                   + "UNION ALL "
                   + "SELECT s.staff_id, s.full_name, s.department, a.shift, a.status "
                   + "FROM staff s LEFT JOIN attendance a ON a.staff_id = s.staff_id AND a.work_date = ?"
                   + ") people WHERE ? = 'All' OR department = ? ORDER BY department, full_name";
        List<StaffAttendance> list = new ArrayList<>();
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, workDate);
            pstm.setString(2, workDate);
            pstm.setString(3, department);
            pstm.setString(4, department);
            try (ResultSet rs = pstm.executeQuery()) {
                while (rs.next()) {
                    String shift = rs.getString("shift") == null ? "-" : rs.getString("shift");
                    String status = rs.getString("status") == null ? "Not marked" : rs.getString("status");
                    list.add(new StaffAttendance(rs.getInt("person_id"), rs.getString("full_name"),
                            rs.getString("department"), shift, status));
                }
            }
            return list;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public boolean saveAttendance(StaffAttendance attendance, String workDate) {
        String idColumn = attendance.getDepartment().equals("Doctor") ? "doctor_id" : "staff_id";
        String sql = "INSERT INTO attendance (" + idColumn + ", work_date, shift, status) VALUES (?, ?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE shift = ?, status = ?";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, attendance.getPersonId());
            pstm.setString(2, workDate);
            pstm.setString(3, attendance.getShift());
            pstm.setString(4, attendance.getStatus());
            pstm.setString(5, attendance.getShift());
            pstm.setString(6, attendance.getStatus());
            pstm.executeUpdate();
            return true;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<AttendanceSummary> getMonthlySummary(String month) {
        String days = "COUNT(CASE WHEN a.status = 'Present' THEN 1 END) AS present_days, "
                    + "COUNT(CASE WHEN a.status = 'Absent' THEN 1 END) AS absent_days ";
        String sql = "SELECT d.full_name, 'Doctor' AS department, " + days
                   + "FROM doctor d LEFT JOIN attendance a ON a.doctor_id = d.doctor_id "
                   + "AND DATE_FORMAT(a.work_date, '%Y-%m') = ? GROUP BY d.doctor_id, d.full_name "
                   + "UNION ALL "
                   + "SELECT s.full_name, s.department, " + days
                   + "FROM staff s LEFT JOIN attendance a ON a.staff_id = s.staff_id "
                   + "AND DATE_FORMAT(a.work_date, '%Y-%m') = ? GROUP BY s.staff_id, s.full_name, s.department "
                   + "ORDER BY department, full_name";
        List<AttendanceSummary> list = new ArrayList<>();
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, month);
            pstm.setString(2, month);
            try (ResultSet rs = pstm.executeQuery()) {
                while (rs.next()) {
                    list.add(new AttendanceSummary(rs.getString("full_name"), rs.getString("department"),
                            rs.getInt("present_days"), rs.getInt("absent_days")));
                }
            }
            return list;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}