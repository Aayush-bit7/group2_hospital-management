/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * One row of the medical_record table.
 *
 * @author abhas
 */
public class MedicalRecord {

    private int recordId;
    private int userId;
    private int doctorId;
    private String diagnosis;
    private String history;
    private String createdAt;

    public MedicalRecord() {
    }

    public MedicalRecord(int userId, int doctorId, String diagnosis, String history) {
        this.userId = userId;
        this.doctorId = doctorId;
        this.diagnosis = diagnosis;
        this.history = history;
    }

    public int getRecordId() { return recordId; }
    public void setRecordId(int recordId) { this.recordId = recordId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public String getDiagnosis() { return diagnosis; }
    public void setDiagnosis(String diagnosis) { this.diagnosis = diagnosis; }

    public String getHistory() { return history; }
    public void setHistory(String history) { this.history = history; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
