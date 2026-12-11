/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.WalkinPatient;

/**
 * Saves walk-in patients and reads the data needed to pick a doctor.
 *
 * @author abhas
 */
public class WalkinDaoImpl implements WalkinDao {

    MySqlConnection mysql = new MySqlConnection();

    @Override
    public boolean addWalkin(WalkinPatient patient) {
        Connection conn = mysql.openConnection();
        String sql = "INSERT INTO walkin_patient (full_name, phone, priority, doctor_id, slot_time) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, patient.getFullName());
            if (patient.getPhone() == null || patient.getPhone().isEmpty()) {
                pstm.setNull(2, Types.VARCHAR);
            } else {
                pstm.setString(2, patient.getPhone());
            }
            pstm.setString(3, patient.getPriority());
            if (patient.getDoctorId() == 0) {
                pstm.setNull(4, Types.INTEGER);
            } else {
                pstm.setInt(4, patient.getDoctorId());
            }
            if (patient.getSlotTime() == null) {
                pstm.setNull(5, Types.TIME);
            } else {
                pstm.setString(5, patient.getSlotTime());
            }
            return pstm.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    @Override
    public Map<Integer, String> getDoctors() {
        Map<Integer, String> doctors = new LinkedHashMap<>();
        Connection conn = mysql.openConnection();
        String sql = "SELECT doctor_id, full_name FROM doctor ORDER BY doctor_id";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            ResultSet rs = pstm.executeQuery();
            while (rs.next()) {
                doctors.put(rs.getInt("doctor_id"), rs.getString("full_name"));
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        } finally {
            mysql.closeConnection(conn);
        }
        return doctors;
    }

    @Override
    public List<String> getTakenSlots(int doctorId, LocalDate date) {
        List<String> slots = new ArrayList<>();
        Connection conn = mysql.openConnection();
        String sql = "SELECT slot_time FROM walkin_patient "
                   + "WHERE doctor_id = ? AND DATE(registered_at) = ? AND slot_time IS NOT NULL";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, doctorId);
            pstm.setDate(2, java.sql.Date.valueOf(date));
            ResultSet rs = pstm.executeQuery();
            while (rs.next()) {
                slots.add(rs.getString("slot_time").substring(0, 5));
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        } finally {
            mysql.closeConnection(conn);
        }
        return slots;
    }
}