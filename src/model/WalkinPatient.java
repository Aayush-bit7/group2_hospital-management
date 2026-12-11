/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * One walk-in or emergency patient (walkin_patient table).
 *
 * @author abhas
 */
public class WalkinPatient {

    private int walkinId;
    private String fullName;
    private String phone;       // can be empty
    private String priority;    // "Normal" or "Emergency"
    private int doctorId;       // 0 = no doctor free
    private String slotTime;    // e.g. "09:30"

    public int getWalkinId() {
        return walkinId;
    }

    public void setWalkinId(int walkinId) {
        this.walkinId = walkinId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public String getSlotTime() {
        return slotTime;
    }

    public void setSlotTime(String slotTime) {
        this.slotTime = slotTime;
    }
}