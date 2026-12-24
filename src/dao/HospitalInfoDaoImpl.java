package dao;

import model.HospitalInfo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Saves and loads rows of the hospital_info table.
 *
 * @author samyam
 */
public class HospitalInfoDaoImpl extends BaseDao implements HospitalInfoDao {

    @Override
    public HospitalInfo getInfo() throws SQLException {
        String sql = "SELECT * FROM hospital_info WHERE info_id = 1";
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? readRow(rs) : null;
        }
    }

    @Override
    public boolean saveInfo(HospitalInfo info) throws SQLException {
        String sql = "INSERT INTO hospital_info "
                   + "(info_id, address, phone, email, working_hours, departments, services) "
                   + "VALUES (1, ?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE "
                   + "address = VALUES(address), phone = VALUES(phone), email = VALUES(email), "
                   + "working_hours = VALUES(working_hours), departments = VALUES(departments), "
                   + "services = VALUES(services)";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, info.getAddress());
            ps.setString(2, info.getPhone());
            ps.setString(3, info.getEmail());
            ps.setString(4, info.getWorkingHours());
            ps.setString(5, info.getDepartments());
            ps.setString(6, info.getServices());
            return ps.executeUpdate() > 0;
        }
    }

    private HospitalInfo readRow(ResultSet rs) throws SQLException {
        HospitalInfo info = new HospitalInfo();
        info.setAddress(rs.getString("address"));
        info.setPhone(rs.getString("phone"));
        info.setEmail(rs.getString("email"));
        info.setWorkingHours(rs.getString("working_hours"));
        info.setDepartments(rs.getString("departments"));
        info.setServices(rs.getString("services"));
        return info;
    }
}
