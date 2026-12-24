package model;

/**
 * One row of the emergency_contact table.
 *
 * @author samyam
 */
public class EmergencyContact {

    private int contactId;
    private String category;
    private String name;
    private String department;
    private String phone;

    public int getContactId() { return contactId; }
    public void setContactId(int contactId) { this.contactId = contactId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
