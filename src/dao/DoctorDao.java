package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Doctor;

public class DoctorDao {

    MySqlConnection mysql = new MySqlConnection();

    // No keyword: every doctor
    public List<Doctor> searchDoctors() {
        return searchDoctors("");
    }

    // Doctors whose name OR specialization contains the keyword
    public List<Doctor> searchDoctors(String keyword) {
        List<Doctor> doctors = new ArrayList<>();
        Connection conn = mysql.openConnection();
        String sql = "SELECT doctor_id, full_name, specialization, phone FROM doctors "
                + "WHERE full_name LIKE ? OR specialization LIKE ? ORDER BY full_name";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + keyword.trim() + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    doctors.add(new Doctor(
                            rs.getInt("doctor_id"),
                            rs.getString("full_name"),
                            rs.getString("specialization"),
                            rs.getString("phone")));
                }
            }
        } catch (SQLException e) {
            System.out.println(e);
        } finally {
            mysql.closeConnection(conn);
        }
        return doctors;
    }
}