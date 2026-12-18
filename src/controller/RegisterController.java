package controller;

import dao.UserDao;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
        userView.addHomeLinkListener(new HomeLinkListener());
    }

        public void open() {
        this.userView.setLocationRelativeTo(null);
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
            if (!PasswordUtil.isStrong(password)) {
                showError("Password must be at least 8 characters with 1 number and 1 symbol.");
                return;
            }
            if (!password.equals(confirm)) {
                showError("Passwords do not match.");
                return;
            }

            // Date of birth from the calendar (optional, must be in the past)
            String dob = "";
            java.util.Date picked = userView.getDobChooser().getDate();
            if (picked != null) {
                if (!picked.before(new java.util.Date())) {
                    showError("Date of birth must be in the past.");
                    return;
                }
                dob = new java.text.SimpleDateFormat("yyyy-MM-dd").format(picked);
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

    // Runs when "Home" in the header is clicked
    class HomeLinkListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            new HomeController(new view.HomeForm()).open();
            close();
        }
    }
}