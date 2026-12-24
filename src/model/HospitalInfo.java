package model;

/**
 * The public details of the hospital.
 *
 * @author samyam
 */
public class HospitalInfo {

    private String address;
    private String phone;
    private String email;
    private String workingHours;
    private String departments;
    private String services;

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getWorkingHours() { return workingHours; }
    public void setWorkingHours(String workingHours) { this.workingHours = workingHours; }

    public String getDepartments() { return departments; }
    public void setDepartments(String departments) { this.departments = departments; }

    public String getServices() { return services; }
    public void setServices(String services) { this.services = services; }
}
