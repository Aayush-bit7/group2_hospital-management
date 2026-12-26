package controller;

import dao.UserDao;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JOptionPane;
import model.Userdata;
import view.LoginForm;
import view.RegisterForm;

/**
 * Connects LoginForm (view) to UserDao (database).
 *
 * @author biraj
 */
public class LoginController {

    private final UserDao userDao = new UserDao();
    private final LoginForm loginView;
    private String selectedRole = "Patient";

    public LoginController(LoginForm loginView) {
        this.loginView = loginView;
        loginView.addLoginListener(new LoginListener());
        loginView.addRegisterLinkListener(new RegisterLinkListener());
        loginView.addRoleListener(new RoleListener());
        loginView.addForgotPasswordListener(new ForgotPasswordListener());
        loginView.addHomeLinkListener(new HomeLinkListener());
    }

    public void open() {
        this.loginView.setLocationRelativeTo(null);
        this.loginView.setVisible(true);
    }

    public void close() {
        this.loginView.dispose();
    }

    // Runs when the Login button is clicked
     // Runs when the Login button is clicked
    class LoginListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String email = loginView.getEmailField().getText().trim();
            String password = loginView.getPasswordField().getText();
            String role = selectedRole;

            if (email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(loginView, "Please enter email and password.");
                return;
            }

            Userdata user = userDao.login(email, password);
            if (user == null) {
                JOptionPane.showMessageDialog(loginView, "Invalid email or password.",
                        "Login failed", JOptionPane.ERROR_MESSAGE);
            } else if (!user.getRole().equalsIgnoreCase(role)) {
                JOptionPane.showMessageDialog(loginView, "This is not a " + role + " account.",
                        "Login failed", JOptionPane.ERROR_MESSAGE);
            } else {
                util.Session.login(user);
                if (user.getRole().equalsIgnoreCase("Patient")) {
                    new BookAppointmentController(new view.BookAppointmentForm()).open();
                    close();
                } else if (user.getRole().equalsIgnoreCase("Admin")) {
                    new AdminController(new view.AdminForm()).open();
                    close();
                } else {
                    // Doctor and Reception: no dashboard yet
                    JOptionPane.showMessageDialog(loginView,
                            "Welcome, " + user.getFullName() + " (" + user.getRole() + ")");
                }
            }
        }
    }
    
    // Runs when "Don't have an account? Register" is clicked
    class RegisterLinkListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            RegisterController registerController = new RegisterController(new RegisterForm());
            registerController.open();
            close();
        }
    }

    // Runs when Patient / Doctor / Reception / Admin is clicked
    class RoleListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            selectedRole = e.getActionCommand();
        }
    }

    // "Forgot password?"
    class ForgotPasswordListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            new ForgotPasswordController(new view.ForgotPasswordForm()).open();
            close();
        }
    }

    // "Home" in the header
    class HomeLinkListener extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            new HomeController(new view.HomeForm()).open();
            close();
        }
    }
}