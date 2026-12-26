package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdminDao {

    MySqlConnection mysql = new MySqlConnection();

    public int countPatients() {
        return count("SELECT COUNT(*) FROM users WHERE role = 'Patient'");
    }

    public int countDoctors() {
        return count("SELECT COUNT(*) FROM doctors");
    }

    public int countAppointments() {
        return count("SELECT COUNT(*) FROM appointments WHERE active = 1");
    }

    // One row per appointment: patient, doctor, date, time, status (newest first)
    public List<Object[]> getAllAppointments() {
        List<Object[]> rows = new ArrayList<>();
        Connection conn = mysql.openConnection();
        String sql = "SELECT u.full_name AS patient, d.full_name AS doctor, "
                + "a.appt_date, a.appt_time, a.status FROM appointments a "
                + "JOIN users u ON u.user_id = a.patient_id "
                + "JOIN doctors d ON d.doctor_id = a.doctor_id "
                + "ORDER BY a.appt_date DESC, a.appt_time DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Object[] {
                    rs.getString("patient"),
                    "Dr. " + rs.getString("doctor"),
                    rs.getDate("appt_date").toString(),
                    rs.getTime("appt_time").toLocalTime().toString(),
                    rs.getString("status")
                });
            }
        } catch (SQLException e) {
            System.out.println(e);
        } finally {
            mysql.closeConnection(conn);
        }
        return rows;
    }

    private int count(String sql) {
        Connection conn = mysql.openConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            System.out.println(e);
            return 0;
        } finally {
            mysql.closeConnection(conn);
        }
    }
}