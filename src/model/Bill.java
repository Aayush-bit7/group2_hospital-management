/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * One row of the bill table.
 *
 * @author abhas
 */
public class Bill {

    private int billId;
    private int userId;            // the patient (users table)
    private String patientName;    // shown in the table
    private double consultationFee;
    private double treatmentFee;
    private double otherCharges;
    private double total;
    private String status;         // Unpaid, Pending or Paid
    private String createdAt;      // date the bill was made
    private String paidAt;         // date it was paid, or null

    public Bill() {
    }

    // for creating a new bill (no id yet)
    public Bill(int userId, double consultationFee, double treatmentFee, double otherCharges) {
        this.userId = userId;
        this.consultationFee = consultationFee;
        this.treatmentFee = treatmentFee;
        this.otherCharges = otherCharges;
        this.total = consultationFee + treatmentFee + otherCharges;
        this.status = "Unpaid";
    }

    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public double getConsultationFee() { return consultationFee; }
    public void setConsultationFee(double consultationFee) { this.consultationFee = consultationFee; }

    public double getTreatmentFee() { return treatmentFee; }
    public void setTreatmentFee(double treatmentFee) { this.treatmentFee = treatmentFee; }

    public double getOtherCharges() { return otherCharges; }
    public void setOtherCharges(double otherCharges) { this.otherCharges = otherCharges; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getPaidAt() { return paidAt; }
    public void setPaidAt(String paidAt) { this.paidAt = paidAt; }
}