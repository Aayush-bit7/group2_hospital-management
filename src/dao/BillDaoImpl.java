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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Bill;

/**
 * Saves and reads patient bills.
 *
 * @author abhas
 */
public class BillDaoImpl implements BillDao {

    MySqlConnection mysql = new MySqlConnection();

    // bills joined with the patient's name, newest first
    private static final String SELECT_BILLS =
            "SELECT b.*, u.full_name, "
          + "DATE_FORMAT(b.created_at, '%Y-%m-%d') AS created_date, "
          + "DATE_FORMAT(b.paid_at, '%Y-%m-%d') AS paid_date "
          + "FROM bill b JOIN users u ON u.user_id = b.user_id ";

    @Override
    public boolean addBill(Bill bill) {
        String sql = "INSERT INTO bill (user_id, consultation_fee, treatment_fee, other_charges, total, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, bill.getUserId());
            pstm.setDouble(2, bill.getConsultationFee());
            pstm.setDouble(3, bill.getTreatmentFee());
            pstm.setDouble(4, bill.getOtherCharges());
            pstm.setDouble(5, bill.getTotal());
            pstm.setString(6, bill.getStatus());
            return pstm.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Bill> getAllBills() {
        String sql = SELECT_BILLS + "ORDER BY b.bill_id DESC";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            return readBills(pstm);
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public List<Bill> getBillsByPatient(int userId) {
        String sql = SELECT_BILLS + "WHERE b.user_id = ? ORDER BY b.bill_id DESC";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, userId);
            return readBills(pstm);
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public boolean updateStatus(int billId, String status) {
        // paid date is set only when the bill becomes Paid
        String sql = "UPDATE bill SET status = ?, "
                   + "paid_at = CASE WHEN ? = 'Paid' THEN NOW() ELSE NULL END "
                   + "WHERE bill_id = ?";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, status);
            pstm.setString(2, status);
            pstm.setInt(3, billId);
            return pstm.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Map<Integer, String> getPatients() {
        Map<Integer, String> patients = new LinkedHashMap<>();
        String sql = "SELECT user_id, full_name FROM users WHERE role = 'Patient' ORDER BY full_name";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            ResultSet rs = pstm.executeQuery();
            while (rs.next()) {
                patients.put(rs.getInt("user_id"), rs.getString("full_name"));
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }
        return patients;
    }

    // turns each row into a Bill object
    private List<Bill> readBills(PreparedStatement pstm) throws Exception {
        List<Bill> bills = new ArrayList<>();
        ResultSet rs = pstm.executeQuery();
        while (rs.next()) {
            Bill bill = new Bill();
            bill.setBillId(rs.getInt("bill_id"));
            bill.setUserId(rs.getInt("user_id"));
            bill.setPatientName(rs.getString("full_name"));
            bill.setConsultationFee(rs.getDouble("consultation_fee"));
            bill.setTreatmentFee(rs.getDouble("treatment_fee"));
            bill.setOtherCharges(rs.getDouble("other_charges"));
            bill.setTotal(rs.getDouble("total"));
            bill.setStatus(rs.getString("status"));
            bill.setCreatedAt(rs.getString("created_date"));
            bill.setPaidAt(rs.getString("paid_date"));
            bills.add(bill);
        }
        return bills;
    }
}