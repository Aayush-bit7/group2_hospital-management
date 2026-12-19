/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * One medicine of a medical record (prescription table).
 *
 * @author abhas
 */
public class Prescription {

    private int prescriptionId;
    private int recordId;
    private String medicine;
    private String dose;
    private String notes;

    public Prescription() {
    }

    public Prescription(String medicine, String dose, String notes) {
        this.medicine = medicine;
        this.dose = dose;
        this.notes = notes;
    }

    public int getPrescriptionId() { return prescriptionId; }
    public void setPrescriptionId(int prescriptionId) { this.prescriptionId = prescriptionId; }

    public int getRecordId() { return recordId; }
    public void setRecordId(int recordId) { this.recordId = recordId; }

    public String getMedicine() { return medicine; }
    public void setMedicine(String medicine) { this.medicine = medicine; }

    public String getDose() { return dose; }
    public void setDose(String dose) { this.dose = dose; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}