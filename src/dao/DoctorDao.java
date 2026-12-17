package dao;

import database.MySqlConnection;
import model.Doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads rows of the doctor table.
 *
 * @author samyam
 */
public class DoctorDao {

    private final MySqlConnection mysql = new MySqlConnection();

    // availability comes from the doctor's own schedule
    private static final String SELECT_DOCTORS =
            "SELECT d.*, CONCAT(s.working_days, ', ', "
          + "TIME_FORMAT(s.shift_start, '%H:%i'), '-', TIME_FORMAT(s.shift_end, '%H:%i')) AS availability, "
          + "s.working_days, TIME_FORMAT(s.shift_start, '%H:%i') AS shift_start, "
          + "TIME_FORMAT(s.shift_end, '%H:%i') AS shift_end "
          + "FROM doctor d LEFT JOIN doctor_schedule s ON s.doctor_id = d.doctor_id ";

    /** Saves a new doctor and puts the new id into d. */
    public boolean addDoctor(Doctor d) throws SQLException {
        String sql = "INSERT INTO doctor (full_name, specialization, phone, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, d.getFullName());
            ps.setString(2, d.getSpecialization());
            ps.setString(3, d.getPhone());
            ps.setString(4, d.getEmail());
            if (ps.executeUpdate() != 1) {
                return false;
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    d.setDoctorId(keys.getInt(1));
                }
            }
            return true;
        }
    }

    /** Saves the doctor's working days and shift (one row per doctor). */
    public boolean saveSchedule(Doctor d) throws SQLException {
        String sql = "INSERT INTO doctor_schedule (doctor_id, working_days, shift_start, shift_end) "
                   + "VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE "
                   + "working_days = VALUES(working_days), shift_start = VALUES(shift_start), "
                   + "shift_end = VALUES(shift_end)";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, d.getDoctorId());
            ps.setString(2, d.getWorkingDays());
            ps.setString(3, d.getShiftStart());
            ps.setString(4, d.getShiftEnd());
            return ps.executeUpdate() > 0;
        }
    }

    /** Updates a doctor by id. */
    public boolean updateDoctor(Doctor d) throws SQLException {
        String sql = "UPDATE doctor SET full_name=?, specialization=?, phone=?, email=? WHERE doctor_id=?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getFullName());
            ps.setString(2, d.getSpecialization());
            ps.setString(3, d.getPhone());
            ps.setString(4, d.getEmail());
            ps.setInt(5, d.getDoctorId());
            return ps.executeUpdate() == 1;
        }
    }

    /** Deletes a doctor by id, together with their schedule and leave days. */
    public boolean deleteDoctor(int doctorId) throws SQLException {
        try (Connection conn = open()) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM doctor_schedule WHERE doctor_id=?")) {
                ps.setInt(1, doctorId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM doctor_leave WHERE doctor_id=?")) {
                ps.setInt(1, doctorId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM doctor WHERE doctor_id=?")) {
                ps.setInt(1, doctorId);
                return ps.executeUpdate() == 1;
            }
        }
    }

    /** Gets all doctors ordered by name. */
    public List<Doctor> getAllDoctors() throws SQLException {
        String sql = SELECT_DOCTORS + "ORDER BY d.full_name";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            return readRows(ps);
        }
    }

    /** Searches by name or specialization. */
    public List<Doctor> searchDoctors(String keyword) throws SQLException {
        String sql = SELECT_DOCTORS + "WHERE d.full_name LIKE ? OR d.specialization LIKE ? ORDER BY d.full_name";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            return readRows(ps);
        }
    }

    /** Checks if another doctor already has this phone or email. */
    public boolean phoneOrEmailExists(String phone, String email, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM doctor WHERE (phone=? OR email=?) AND doctor_id<>?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            ps.setString(2, email);
            ps.setInt(3, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private List<Doctor> readRows(PreparedStatement ps) throws SQLException {
        List<Doctor> list = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Doctor d = new Doctor(
                        rs.getInt("doctor_id"),
                        rs.getString("full_name"),
                        rs.getString("specialization"),
                        rs.getString("phone"),
                        rs.getString("email"));
                d.setAvailability(rs.getString("availability"));
                d.setWorkingDays(rs.getString("working_days"));
                d.setShiftStart(rs.getString("shift_start"));
                d.setShiftEnd(rs.getString("shift_end"));
                list.add(d);
            }
        }
        return list;
    }

    private Connection open() throws SQLException {
        Connection conn = mysql.openConnection();
        if (conn == null) {
            throw new SQLException("Could not connect to the database.");
        }
        return conn;
    }
}
