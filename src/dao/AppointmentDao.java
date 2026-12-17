package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Appointment;

public class AppointmentDao {

    MySqlConnection mysql = new MySqlConnection();

    // Possible results of a booking attempt
    public enum BookingResult { SUCCESS, SLOT_TAKEN, FAILED }

    // Overload 1: all active appointments of one patient (for "My appointments" later)
    public List<Appointment> getAppointments(int patientId) {
        return query("SELECT * FROM appointments WHERE patient_id = ? AND active = 1 "
                + "ORDER BY appt_date, appt_time", patientId, null);
    }

    // Overload 2: a doctor's active appointments on one day (used to find taken slots)
    public List<Appointment> getAppointments(int doctorId, LocalDate date) {
        return query("SELECT * FROM appointments WHERE doctor_id = ? AND appt_date = ? AND active = 1",
                doctorId, date);
    }

    // Does this patient already have an active booking with this doctor on this day?
    public boolean hasBookingWithDoctor(int patientId, int doctorId, LocalDate date) {
        Connection conn = mysql.openConnection();
        String sql = "SELECT 1 FROM appointments WHERE patient_id = ? AND doctor_id = ? "
                + "AND appt_date = ? AND active = 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setInt(2, doctorId);
            ps.setDate(3, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println(e);
            return false;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    // Save a new booking. MySQL's UNIQUE keys refuse double bookings.
    public BookingResult book(Appointment a) {
        Connection conn = mysql.openConnection();
        String sql = "INSERT INTO appointments (patient_id, doctor_id, appt_date, appt_time, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, a.getPatientId());
            ps.setInt(2, a.getDoctorId());
            ps.setDate(3, Date.valueOf(a.getDate()));
            ps.setTime(4, Time.valueOf(a.getTime()));
            ps.setString(5, a.getStatus());
            return ps.executeUpdate() > 0 ? BookingResult.SUCCESS : BookingResult.FAILED;
        } catch (SQLIntegrityConstraintViolationException e) {
            return BookingResult.SLOT_TAKEN;   // someone took it first, or patient is busy
        } catch (SQLException e) {
            System.out.println(e);
            return BookingResult.FAILED;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    // Shared reading code for both getAppointments overloads
    private List<Appointment> query(String sql, int id, LocalDate date) {
        List<Appointment> list = new ArrayList<>();
        Connection conn = mysql.openConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (date != null) {
                ps.setDate(2, Date.valueOf(date));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Appointment a = new Appointment();
                    a.setAppointmentId(rs.getInt("appointment_id"));
                    a.setPatientId(rs.getInt("patient_id"));
                    a.setDoctorId(rs.getInt("doctor_id"));
                    a.setDate(rs.getDate("appt_date").toLocalDate());
                    a.setTime(rs.getTime("appt_time").toLocalTime());
                    a.setStatus(rs.getString("status"));
                    list.add(a);
                }
            }
        } catch (SQLException e) {
            System.out.println(e);
        } finally {
            mysql.closeConnection(conn);
        }
        return list;
    }
}