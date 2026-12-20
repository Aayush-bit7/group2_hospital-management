package model;

/**
 * One row of the doctor's appointment list.
 *
 * @author samyam
 */
public class DoctorAppointment {

    private int appointmentId;
    private String patientName;
    private String time;
    private String status;

    public DoctorAppointment(int appointmentId, String patientName, String time, String status) {
        this.appointmentId = appointmentId;
        this.patientName = patientName;
        this.time = time;
        this.status = status;
    }

    public int getAppointmentId() { return appointmentId; }
    public void setAppointmentId(int appointmentId) { this.appointmentId = appointmentId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
