package dao;

import database.MySqlConnection;
import model.Doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object): the ONLY class that writes SQL for doctors.
 * Each method: open connection, run one query, close connection.
 *
 * PreparedStatement with ? placeholders is used everywhere, never string
 * concatenation. The driver sends the values separately from the SQL, so input
 * like  ' OR 1=1 --  is treated as text, not as SQL (this prevents SQL injection).
 *
 * try-with-resources  try (Connection c = ...) { }  closes the connection
 * automatically, even if an error happens.
 */
public class DoctorDao {

    private final MySqlConnection mysql = new MySqlConnection();

    /** INSERT a new doctor. Returns true if one row was saved. */
    public boolean addDoctor(Doctor d) throws SQLException {
        String sql = "INSERT INTO doctor (full_name, specialization, phone, email, working_days, shift_time) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getFullName());
            ps.setString(2, d.getSpecialization());
            ps.setString(3, d.getPhone());
            ps.setString(4, d.getEmail());
            ps.setString(5, d.getWorkingDays());
            ps.setString(6, d.getShiftTime());
            return ps.executeUpdate() == 1;   // executeUpdate returns how many rows changed
        }
    }

    /** UPDATE an existing doctor, matched by id. */
    public boolean updateDoctor(Doctor d) throws SQLException {
        String sql = "UPDATE doctor SET full_name=?, specialization=?, phone=?, email=?, "
                   + "working_days=?, shift_time=? WHERE doctor_id=?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, d.getFullName());
            ps.setString(2, d.getSpecialization());
            ps.setString(3, d.getPhone());
            ps.setString(4, d.getEmail());
            ps.setString(5, d.getWorkingDays());
            ps.setString(6, d.getShiftTime());
            ps.setInt(7, d.getDoctorId());
            return ps.executeUpdate() == 1;
        }
    }

    /** DELETE a doctor by id. */
    public boolean deleteDoctor(int doctorId) throws SQLException {
        String sql = "DELETE FROM doctor WHERE doctor_id=?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            return ps.executeUpdate() == 1;
        }
    }

    /** SELECT every doctor, ordered by name. */
    public List<Doctor> getAllDoctors() throws SQLException {
        String sql = "SELECT * FROM doctor ORDER BY full_name";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            return readRows(ps);
        }
    }

    /** SEARCH by name OR specialization. LIKE '%text%' means "contains text". */
    public List<Doctor> searchDoctors(String keyword) throws SQLException {
        String sql = "SELECT * FROM doctor WHERE full_name LIKE ? OR specialization LIKE ? ORDER BY full_name";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            return readRows(ps);
        }
    }

    /** Used to stop two doctors having the same phone/email. excludeId lets an update keep its own values. */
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

    // ---------- helpers ----------

    /** Turns each ResultSet row into a Doctor object (database row -> model). */
    private List<Doctor> readRows(PreparedStatement ps) throws SQLException {
        List<Doctor> list = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Doctor(
                        rs.getInt("doctor_id"),
                        rs.getString("full_name"),
                        rs.getString("specialization"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("working_days"),
                        rs.getString("shift_time")));
            }
        }
        return list;
    }

    /** MySqlConnection returns null when it fails, so turn that into a clear error. */
    private Connection open() throws SQLException {
        Connection conn = mysql.openConnection();
        if (conn == null) {
            throw new SQLException("Could not connect to MySQL. Is the server running, and are the "
                    + "database name/password in MySqlConnection correct?");
        }
        return conn;
    }
}
