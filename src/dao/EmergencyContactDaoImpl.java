package dao;

import model.EmergencyContact;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads rows of the emergency_contact table.
 *
 * @author samyam
 */
public class EmergencyContactDaoImpl extends BaseDao implements EmergencyContactDao {

    @Override
    public boolean addContact(EmergencyContact c) throws SQLException {
        String sql = "INSERT INTO emergency_contact (category, name, department, phone) VALUES (?, ?, ?, ?)";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getCategory());
            ps.setString(2, c.getName());
            ps.setString(3, c.getDepartment());
            ps.setString(4, c.getPhone());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateContact(EmergencyContact c) throws SQLException {
        String sql = "UPDATE emergency_contact SET category = ?, name = ?, department = ?, phone = ? "
                   + "WHERE contact_id = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getCategory());
            ps.setString(2, c.getName());
            ps.setString(3, c.getDepartment());
            ps.setString(4, c.getPhone());
            ps.setInt(5, c.getContactId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteContact(int contactId) throws SQLException {
        String sql = "DELETE FROM emergency_contact WHERE contact_id = ?";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, contactId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<EmergencyContact> getAllContacts() throws SQLException {
        String sql = "SELECT * FROM emergency_contact ORDER BY category, name";
        List<EmergencyContact> list = new ArrayList<>();
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(readRow(rs));
            }
        }
        return list;
    }

    private EmergencyContact readRow(ResultSet rs) throws SQLException {
        EmergencyContact c = new EmergencyContact();
        c.setContactId(rs.getInt("contact_id"));
        c.setCategory(rs.getString("category"));
        c.setName(rs.getString("name"));
        c.setDepartment(rs.getString("department"));
        c.setPhone(rs.getString("phone"));
        return c;
    }
}
