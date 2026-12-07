package controller;

import dao.UserDao;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;
import model.Userdata;
import view.RegisterForm;

/**
 * Connects RegisterForm (view) to UserDao (database).
 *
 * @author biraj
 */
public class RegisterController {

    private final UserDao userDao = new UserDao();
    private final RegisterForm userView;

    public RegisterController(RegisterForm userView) {
        this.userView = userView;
        userView.addRegisterListener(new RegisterListener());
        userView.addLoginLinkListener(new LoginLinkListener());
    }

    public void open() {
        this.userView.setVisible(true);
    }

    public void close() {
        this.userView.dispose();
    }

    // Runs when the Register button is clicked
    class RegisterListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String fullName = userView.getFullNameField().getText().trim();
            String phone = userView.getPhoneField().getText().trim();
            String email = userView.getEmailField().getText().trim();
            String address = userView.getAddressField().getText().trim();
            String password = userView.getPasswordField().getText();
            String confirm = userView.getConfirmField().getText();
            String gender = String.valueOf(userView.getGenderBox().getSelectedItem());
            String dob = userView.getDobField().getText().trim();

            if (fullName.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showError("Please fill in all required fields (*).");
                return;
            }
            if (!phone.matches("\\d{10}")) {
                showError("Phone number must be 10 digits.");
                return;
            }
            if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
                showError("Please enter a valid email address.");
                return;
            }
            if (password.length() < 6) {
                showError("Password must be at least 6 characters.");
                return;
            }
            if (!password.equals(confirm)) {
                showError("Passwords do not match.");
                return;
            }
            if (!dob.isEmpty()) {
                try {
                    java.sql.Date date = java.sql.Date.valueOf(dob);   // expects YYYY-MM-DD
                    if (!date.before(new java.sql.Date(System.currentTimeMillis()))) {
                        showError("Date of birth must be in the past.");
                        return;
                    }
                } catch (IllegalArgumentException ex) {
                    showError("Date of birth must be in the format YYYY-MM-DD.");
                    return;
                }
            }
            if (!userView.getTermsBox().isSelected()) {
                showError("Please accept the Terms of Service & Privacy Policy.");
                return;
            }

            Userdata user = new Userdata();
            user.setFullName(fullName);
            user.setPhone(phone);
            user.setEmail(email);
            user.setAddress(address.isEmpty() ? null : address);
            user.setPassword(password);
            user.setGender(gender.equals("Select") ? null : gender);
            user.setDateOfBirth(dob);

            if (userDao.checkUser(user)) {
                showError("A user with this email or phone already exists.");
            } else if (userDao.register(user)) {
                JOptionPane.showMessageDialog(userView, "Account created! Please log in.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                LoginController loginController = new LoginController(new view.LoginForm());
                loginController.open();
                close();
            } else {
                showError("Could not save the user. Check the database connection.");
            }
        }

        private void showError(String message) {
            JOptionPane.showMessageDialog(userView, message, "Registration failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // Runs when the Login button is clicked
    class LoginLinkListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            LoginController loginController = new LoginController(new view.LoginForm());
            loginController.open();
            close();
        }
    }
}