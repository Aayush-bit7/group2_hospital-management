/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package dao;

import java.util.List;
import java.util.Map;
import model.MedicalRecord;
import model.Prescription;

/**
 * What the patient record screen can do with the database.
 *
 * @author abhas
 */
public interface MedicalRecordDao {

    boolean addRecord(MedicalRecord record, List<Prescription> medicines);

    boolean updateRecord(MedicalRecord record, List<Prescription> medicines);

    List<MedicalRecord> getRecordsByPatient(int userId);

    List<Prescription> getPrescriptions(int recordId);

    Map<Integer, String> getPatients();

    Map<Integer, String> getDoctors();
}