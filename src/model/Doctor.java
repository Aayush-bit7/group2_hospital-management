package model;

/**
 * One row of the doctor table.
 *
 * @author samyam
 */
public class Doctor {

    private int doctorId;
    private String fullName;
    private String specialization;
    private String phone;
    private String email;
    private String availability; // read from doctor_schedule
    private String workingDays;  // e.g. Mon,Tue,Wed (stored in doctor_schedule)
    private String shiftStart;   // e.g. 09:00
    private String shiftEnd;     // e.g. 17:00

    public Doctor() {
    }

    // for adding (no id yet)
    public Doctor(String fullName, String specialization, String phone, String email) {
        this.fullName = fullName;
        this.specialization = specialization;
        this.phone = phone;
        this.email = email;
    }

    // for reading and updating
    public Doctor(int doctorId, String fullName, String specialization, String phone, String email) {
        this(fullName, specialization, phone, email);
        this.doctorId = doctorId;
    }

    public int getDoctorId() { return doctorId; }
    public void setDoctorId(int doctorId) { this.doctorId = doctorId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAvailability() { return availability; }
    public void setAvailability(String availability) { this.availability = availability; }

    public String getWorkingDays() { return workingDays; }
    public void setWorkingDays(String workingDays) { this.workingDays = workingDays; }

    public String getShiftStart() { return shiftStart; }
    public void setShiftStart(String shiftStart) { this.shiftStart = shiftStart; }

    public String getShiftEnd() { return shiftEnd; }
    public void setShiftEnd(String shiftEnd) { this.shiftEnd = shiftEnd; }
}
