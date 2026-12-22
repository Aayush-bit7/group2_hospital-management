/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.ReportRow;

/**
 * Counts patients, appointments, bills and payments between two dates.
 *
 * @author abhas
 */
public class ReportDaoImpl implements ReportDao {

    MySqlConnection mysql = new MySqlConnection();

    @Override
    public List<ReportRow> getPatientReport(String fromDate, String toDate) {
        String sql = "SELECT 'New patients' AS item, COUNT(*) AS total_count, NULL AS amount FROM users "
                   + "WHERE role = 'Patient' AND DATE(created_at) BETWEEN ? AND ? "
                   + "UNION ALL "
                   + "SELECT 'Walk-in patients', COUNT(*), NULL FROM walkin_patient "
                   + "WHERE DATE(registered_at) BETWEEN ? AND ?";
        List<ReportRow> rows = readRows(sql, fromDate, toDate, 2);
        if (!rows.isEmpty()) {
            int total = rows.get(0).getCount() + rows.get(1).getCount();
            rows.add(new ReportRow("Total patients", total, "-"));
        }
        return rows;
    }

    @Override
    public List<ReportRow> getAppointmentReport(String fromDate, String toDate) {
        String sql = "SELECT status AS item, COUNT(*) AS total_count, NULL AS amount FROM appointments "
                   + "WHERE appt_date BETWEEN ? AND ? GROUP BY status "
                   + "UNION ALL "
                   + "SELECT 'Total appointments', COUNT(*), NULL FROM appointments "
                   + "WHERE appt_date BETWEEN ? AND ?";
        return readRows(sql, fromDate, toDate, 2);
    }

    @Override
    public List<ReportRow> getBillingReport(String fromDate, String toDate) {
        String sql = "SELECT 'Bills made' AS item, COUNT(*) AS total_count, COALESCE(SUM(total), 0) AS amount FROM bill "
                   + "WHERE DATE(created_at) BETWEEN ? AND ? "
                   + "UNION ALL "
                   + "SELECT 'Payments received', COUNT(*), COALESCE(SUM(total), 0) FROM bill "
                   + "WHERE status = 'Paid' AND DATE(paid_at) BETWEEN ? AND ? "
                   + "UNION ALL "
                   + "SELECT 'Not paid yet', COUNT(*), COALESCE(SUM(total), 0) FROM bill "
                   + "WHERE status <> 'Paid' AND DATE(created_at) BETWEEN ? AND ?";
        return readRows(sql, fromDate, toDate, 3);
    }

    private List<ReportRow> readRows(String sql, String fromDate, String toDate, int parts) {
        List<ReportRow> rows = new ArrayList<>();
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            for (int i = 0; i < parts; i++) {
                pstm.setString(i * 2 + 1, fromDate);
                pstm.setString(i * 2 + 2, toDate);
            }
            try (ResultSet rs = pstm.executeQuery()) {
                while (rs.next()) {
                    String amount = "-";
                    if (rs.getString("amount") != null) {
                        amount = String.format("Rs. %,.2f", rs.getDouble("amount"));
                    }
                    rows.add(new ReportRow(rs.getString("item"), rs.getInt("total_count"), amount));
                }
            }
            return rows;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}