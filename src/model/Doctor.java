package model;

public class Doctor {

    private int doctorId;
    private String fullName;
    private String specialization;
    private String phone;

    public Doctor() {
    }

    public Doctor(int doctorId, String fullName, String specialization, String phone) {
        this.doctorId = doctorId;
        this.fullName = fullName;
        this.specialization = specialization;
        this.phone = phone;
    }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    // What the doctor list shows: "Dr. Sita Sharma – Cardiology"
    @Override
    public String toString() {
        return "Dr. " + fullName + " – " + specialization;
    }
}