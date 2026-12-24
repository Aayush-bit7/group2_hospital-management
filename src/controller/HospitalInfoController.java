package controller;

import dao.HospitalInfoDao;
import dao.HospitalInfoDaoImpl;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import model.HospitalInfo;
import view.HospitalInfoDialog;

/**
 * Shows and saves the public hospital details.
 *
 * @author abhas
 */
public class HospitalInfoController {

    private final HospitalInfoDao infoDao = new HospitalInfoDaoImpl();
    private final HospitalInfoDialog view;

    public HospitalInfoController(HospitalInfoDialog view) {
        this.view = view;
        view.addSaveListener(new SaveListener());
        loadInfo();
    }

    public void open() {
        view.setLocationRelativeTo(view.getParent());
        view.setVisible(true);
    }

    public void close() {
        view.dispose();
    }

    class SaveListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            HospitalInfo info = readForm();
            String error = validate(info);
            if (error != null) {
                JOptionPane.showMessageDialog(view, error);
                return;
            }
            try {
                if (infoDao.saveInfo(info)) {
                    JOptionPane.showMessageDialog(view, "Hospital info saved.");
                } else {
                    showError("Could not save the hospital info. Please try again.");
                }
            } catch (SQLException ex) {
                showError("Database error: " + ex.getMessage());
            }
        }
    }

    private void loadInfo() {
        try {
            HospitalInfo info = infoDao.getInfo();
            if (info == null) {
                return;
            }
            view.getAddressField().setText(info.getAddress());
            view.getPhoneField().setText(info.getPhone());
            view.getEmailField().setText(info.getEmail());
            view.getWorkingHoursField().setText(info.getWorkingHours());
            view.getDepartmentsArea().setText(info.getDepartments());
            view.getServicesArea().setText(info.getServices());
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private HospitalInfo readForm() {
        HospitalInfo info = new HospitalInfo();
        info.setAddress(view.getAddressField().getText().trim());
        info.setPhone(view.getPhoneField().getText().trim());
        info.setEmail(view.getEmailField().getText().trim());
        info.setWorkingHours(view.getWorkingHoursField().getText().trim());
        info.setDepartments(view.getDepartmentsArea().getText().trim());
        info.setServices(view.getServicesArea().getText().trim());
        return info;
    }

    private String validate(HospitalInfo info) {
        if (info.getAddress().isEmpty() || info.getPhone().isEmpty() || info.getEmail().isEmpty()
                || info.getWorkingHours().isEmpty() || info.getDepartments().isEmpty()
                || info.getServices().isEmpty()) {
            return "Please fill in all the boxes.";
        }
        if (!info.getPhone().matches("\\d+(-\\d+)*") || info.getPhone().length() < 7
                || info.getPhone().length() > 15) {
            return "Please enter a correct phone number, for example 01-4123456.";
        }
        if (!info.getEmail().matches("[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+")) {
            return "Please enter a correct email, for example info@hospital.com.";
        }
        if (info.getAddress().length() > 255) {
            return "The address can have at most 255 letters.";
        }
        if (info.getEmail().length() > 100 || info.getWorkingHours().length() > 100) {
            return "The email and working hours can have at most 100 letters.";
        }
        return null;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(view, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
