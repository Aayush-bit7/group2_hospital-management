/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.MedicalRecord;
import model.Prescription;

/**
 * Saves and reads patient records and their medicines.
 *
 * @author abhas
 */
public class MedicalRecordDaoImpl implements MedicalRecordDao {

    MySqlConnection mysql = new MySqlConnection();

    @Override
    public boolean addRecord(MedicalRecord record, List<Prescription> medicines) {
        String sql = "INSERT INTO medical_record (user_id, doctor_id, diagnosis, history) VALUES (?, ?, ?, ?)";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            conn.setAutoCommit(false);
            pstm.setInt(1, record.getUserId());
            pstm.setInt(2, record.getDoctorId());
            pstm.setString(3, record.getDiagnosis());
            pstm.setString(4, record.getHistory());
            pstm.executeUpdate();
            try (ResultSet keys = pstm.getGeneratedKeys()) {
                keys.next();
                record.setRecordId(keys.getInt(1));
            }
            saveMedicines(conn, record.getRecordId(), medicines);
            conn.commit();
            return true;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateRecord(MedicalRecord record, List<Prescription> medicines) {
        String sql = "UPDATE medical_record SET diagnosis = ?, history = ? WHERE record_id = ?";
        String deleteSql = "DELETE FROM prescription WHERE record_id = ?";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql);
             PreparedStatement deletePstm = conn.prepareStatement(deleteSql)) {
            conn.setAutoCommit(false);
            pstm.setString(1, record.getDiagnosis());
            pstm.setString(2, record.getHistory());
            pstm.setInt(3, record.getRecordId());
            if (pstm.executeUpdate() == 0) {
                return false;
            }
            deletePstm.setInt(1, record.getRecordId());
            deletePstm.executeUpdate();
            saveMedicines(conn, record.getRecordId(), medicines);
            conn.commit();
            return true;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<MedicalRecord> getRecordsByPatient(int userId) {
        List<MedicalRecord> records = new ArrayList<>();
        String sql = "SELECT record_id, user_id, doctor_id, diagnosis, history, "
                   + "DATE_FORMAT(created_at, '%Y-%m-%d') AS created_date "
                   + "FROM medical_record WHERE user_id = ? ORDER BY record_id DESC";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, userId);
            try (ResultSet rs = pstm.executeQuery()) {
                while (rs.next()) {
                    MedicalRecord record = new MedicalRecord();
                    record.setRecordId(rs.getInt("record_id"));
                    record.setUserId(rs.getInt("user_id"));
                    record.setDoctorId(rs.getInt("doctor_id"));
                    record.setDiagnosis(rs.getString("diagnosis"));
                    record.setHistory(rs.getString("history"));
                    record.setCreatedAt(rs.getString("created_date"));
                    records.add(record);
                }
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }
        return records;
    }

    @Override
    public List<Prescription> getPrescriptions(int recordId) {
        List<Prescription> medicines = new ArrayList<>();
        String sql = "SELECT * FROM prescription WHERE record_id = ? ORDER BY prescription_id";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, recordId);
            try (ResultSet rs = pstm.executeQuery()) {
                while (rs.next()) {
                    Prescription medicine = new Prescription();
                    medicine.setPrescriptionId(rs.getInt("prescription_id"));
                    medicine.setRecordId(rs.getInt("record_id"));
                    medicine.setMedicine(rs.getString("medicine"));
                    medicine.setDose(rs.getString("dose"));
                    medicine.setNotes(rs.getString("notes"));
                    medicines.add(medicine);
                }
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }
        return medicines;
    }

    @Override
    public Map<Integer, String> getPatients() {
        Map<Integer, String> patients = new LinkedHashMap<>();
        String sql = "SELECT user_id, full_name FROM users WHERE role = 'Patient' ORDER BY full_name";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {
            while (rs.next()) {
                patients.put(rs.getInt("user_id"), rs.getString("full_name"));
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }
        return patients;
    }

    @Override
    public Map<Integer, String> getDoctors() {
        Map<Integer, String> doctors = new LinkedHashMap<>();
        String sql = "SELECT doctor_id, full_name FROM doctor ORDER BY full_name";
        try (Connection conn = mysql.openConnection();
             PreparedStatement pstm = conn.prepareStatement(sql);
             ResultSet rs = pstm.executeQuery()) {
            while (rs.next()) {
                doctors.put(rs.getInt("doctor_id"), rs.getString("full_name"));
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        }
        return doctors;
    }

    private void saveMedicines(Connection conn, int recordId, List<Prescription> medicines) throws SQLException {
        String sql = "INSERT INTO prescription (record_id, medicine, dose, notes) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            for (Prescription medicine : medicines) {
                pstm.setInt(1, recordId);
                pstm.setString(2, medicine.getMedicine());
                pstm.setString(3, medicine.getDose());
                pstm.setString(4, medicine.getNotes());
                pstm.executeUpdate();
            }
        }
    }
}