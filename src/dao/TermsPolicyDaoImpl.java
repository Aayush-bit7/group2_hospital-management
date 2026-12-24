package dao;

import model.TermsPolicy;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads rows of the terms_policy table.
 *
 * @author samyam
 */
public class TermsPolicyDaoImpl extends BaseDao implements TermsPolicyDao {

    @Override
    public TermsPolicy getCurrentPolicy() throws SQLException {
        String sql = "SELECT * FROM terms_policy ORDER BY policy_id DESC LIMIT 1";
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? readRow(rs) : null;
        }
    }

    @Override
    public List<TermsPolicy> getAllVersions() throws SQLException {
        String sql = "SELECT * FROM terms_policy ORDER BY policy_id DESC";
        List<TermsPolicy> list = new ArrayList<>();
        try (Connection conn = open();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(readRow(rs));
            }
        }
        return list;
    }

    @Override
    public boolean addVersion(TermsPolicy p) throws SQLException {
        String sql = "INSERT INTO terms_policy (version, terms_text, privacy_text, version_date) "
                   + "VALUES (?, ?, ?, CURDATE())";
        try (Connection conn = open(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getVersion());
            ps.setString(2, p.getTermsText());
            ps.setString(3, p.getPrivacyText());
            return ps.executeUpdate() > 0;
        }
    }

    private TermsPolicy readRow(ResultSet rs) throws SQLException {
        TermsPolicy p = new TermsPolicy();
        p.setPolicyId(rs.getInt("policy_id"));
        p.setVersion(rs.getString("version"));
        p.setTermsText(rs.getString("terms_text"));
        p.setPrivacyText(rs.getString("privacy_text"));
        p.setVersionDate(rs.getDate("version_date").toLocalDate());
        return p;
    }
}
