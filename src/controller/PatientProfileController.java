/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import dao.ProfileDao;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;
import model.Userdata;
import view.LoginForm;
import view.PatientHomeView;
import view.PatientProfileView;

/**
 * Connects PatientProfileView (view) to ProfileDao (database).
 *
 * @author abhas
 */
public class PatientProfileController {

    private final ProfileDao profileDao = new ProfileDao();
    private final PatientProfileView profileView;
    private final int userId;

    public PatientProfileController(PatientProfileView profileView, int userId) {
        this.profileView = profileView;
        this.userId = userId;
        profileView.addSaveListener(new SaveListener());
        profileView.addLogoutListener(new LogoutListener());
        profileView.addHomeListener(new HomeListener());
        loadProfile();
    }

    public void open() {
        this.profileView.setVisible(true);
    }

    public void close() {
        this.profileView.dispose();
    }

    // Fills the boxes with the user's details from the database
    private void loadProfile() {
        Userdata user = profileDao.getUser(userId);
        if (user == null) {
            JOptionPane.showMessageDialog(profileView, "Could not load your profile.");
            return;
        }
        profileView.getNameField().setText(user.getFullName());
        profileView.getPhoneField().setText(user.getPhone());
        profileView.getAddressField().setText(user.getAddress());
        profileView.getEmailField().setText(user.getEmail());
        profileView.getHealthIdLabel().setText(String.format("MH-%04d", user.getUserId()));
    }

    // Runs when the Save button is clicked
    class SaveListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String name = profileView.getNameField().getText().trim();
            String phone = profileView.getPhoneField().getText().trim();
            String address = profileView.getAddressField().getText().trim();
            String email = profileView.getEmailField().getText().trim();

            if (name.isEmpty() || phone.isEmpty() || address.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(profileView, "Please fill in all the boxes.");
                return;
            }
            if (!phone.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(profileView, "Phone number must be 10 digits.");
                return;
            }
            if (!email.matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$")) {
                JOptionPane.showMessageDialog(profileView, "Please enter a valid email.");
                return;
            }

            Userdata user = new Userdata();
            user.setUserId(userId);
            user.setFullName(name);
            user.setPhone(phone);
            user.setAddress(address);
            user.setEmail(email);

            if (profileDao.updateProfile(user)) {
                JOptionPane.showMessageDialog(profileView, "Profile saved.");
            } else {
                JOptionPane.showMessageDialog(profileView, "Could not save. Please try again.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Runs when the Logout button is clicked
    class LogoutListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            LoginController loginController = new LoginController(new LoginForm());
            loginController.open();
            close();
        }
    }

    class HomeListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            new PatientHomeController(new PatientHomeView(), userId).open();
            close();
        }
    }
}