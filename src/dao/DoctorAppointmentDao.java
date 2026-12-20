package dao;

import database.MySqlConnection;
import model.DoctorAppointment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Loads a doctor's appointments and changes their status.
 *
 * @author samyam
 */
public class DoctorAppointmentDao {

    private final MySqlConnection mysql = new MySqlConnection();

    /** Gets today's appointments of one doctor. An empty name gets all patients. */
    public List<DoctorAppointment> getTodayAppointments(int doctorId, String patientName) throws SQLException {
        String sql = "SELECT a.appointment_id, u.full_name, "
                   + "TIME_FORMAT(a.appt_time, '%H:%i') AS appt_time, a.status "
                   + "FROM appointments a JOIN users u ON u.user_id = a.patient_id "
                   + "WHERE a.doctor_id = ? AND a.appt_date = CURDATE() AND u.full_name LIKE ? "
                   + "ORDER BY a.appt_time, a.appointment_id";
        List<DoctorAppointment> list = new ArrayList<>();
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.setString(2, "%" + patientName + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new DoctorAppointment(
                            rs.getInt("appointment_id"),
                            rs.getString("full_name"),
                            rs.getString("appt_time"),
                            rs.getString("status")));
                }
            }
        }
        return list;
    }

    /** Changes the status. Returns false if someone else changed it first. */
    public boolean updateStatus(int appointmentId, String oldStatus, String newStatus) throws SQLException {
        String sql = "UPDATE appointments SET status = ? WHERE appointment_id = ? AND status = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newStatus);
            ps.setInt(2, appointmentId);
            ps.setString(3, oldStatus);
            return ps.executeUpdate() == 1;
        }
    }

    /** Cancels the appointment. Clearing active makes the slot free to book again. */
    public boolean cancelAppointment(int appointmentId, String oldStatus) throws SQLException {
        String sql = "UPDATE appointments SET status = 'Cancelled', active = NULL "
                   + "WHERE appointment_id = ? AND status = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            ps.setString(2, oldStatus);
            return ps.executeUpdate() == 1;
        }
    }

    /** Gets the doctor's name, or null if there is no such doctor. */
    public String getDoctorName(int doctorId) throws SQLException {
        String sql = "SELECT full_name FROM doctor WHERE doctor_id = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("full_name") : null;
            }
        }
    }

    private Connection open() throws SQLException {
        Connection conn = mysql.openConnection();
        if (conn == null) {
            throw new SQLException("Could not connect to the database.");
        }
        return conn;
    }
}
