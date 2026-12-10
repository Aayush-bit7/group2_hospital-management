package controller;

import dao.DoctorDao;
import model.Doctor;

import java.sql.SQLException;
import java.util.List;

/**
 * CONTROLLER: sits between the view (AdminDocManage) and the DAO.
 * The view never touches SQL, and the DAO never touches Swing.
 * The controller's job: validate the input, then call the right DAO method.
 *
 * Each action returns a message String: null means success, otherwise the
 * text is the error to show the user.
 */
public class DoctorController {

    private final DoctorDao dao = new DoctorDao();

    public String addDoctor(Doctor d) {
        String error = validate(d, 0);
        if (error != null) return error;
        try {
            return dao.addDoctor(d) ? null : "Doctor could not be saved.";
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    public String updateDoctor(Doctor d) {
        if (d.getDoctorId() <= 0) return "Select a doctor from the table first.";
        String error = validate(d, d.getDoctorId());
        if (error != null) return error;
        try {
            return dao.updateDoctor(d) ? null : "Doctor not found. It may have been removed.";
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    public String deleteDoctor(int doctorId) {
        try {
            return dao.deleteDoctor(doctorId) ? null : "Doctor not found.";
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
    }

    /** Empty keyword returns every doctor. */
    public List<Doctor> searchDoctors(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) return dao.getAllDoctors();
        return dao.searchDoctors(keyword.trim());
    }

    /** Required-field and format checks. Returns null when everything is valid. */
    private String validate(Doctor d, int excludeId) {
        if (isBlank(d.getFullName()))       return "Full name is required.";
        if (isBlank(d.getSpecialization())) return "Specialization is required.";
        if (isBlank(d.getPhone()))          return "Phone is required.";
        if (isBlank(d.getEmail()))          return "Email is required.";
        if (isBlank(d.getWorkingDays()))    return "Working days are required.";
        if (isBlank(d.getShiftTime()))      return "Shift time is required.";

        if (!d.getFullName().matches("[A-Za-z. ]{3,100}"))
            return "Full name can contain only letters, spaces and dots (min 3 characters).";
        // Nepali mobile numbers: 10 digits starting with 9
        if (!d.getPhone().matches("9\\d{9}"))
            return "Phone must be 10 digits and start with 9.";
        if (!d.getEmail().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$"))
            return "Enter a valid email (e.g. name@example.com).";

        try {
            if (dao.phoneOrEmailExists(d.getPhone(), d.getEmail(), excludeId))
                return "Another doctor already uses this phone or email.";
        } catch (SQLException e) {
            return "Database error: " + e.getMessage();
        }
        return null;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
