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
    }

    public void open() {
        this.userView.setVisible(true);
    }

    public void close() {
        this.userView.dispose();
    }

    class RegisterListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String fullName = userView.getFullNameField().getText().trim();
            String phone = userView.getPhoneField().getText().trim();
            String email = userView.getEmailField().getText().trim();
            String password = userView.getPasswordField().getText();

            if (fullName.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(userView, "Please fill in all required fields.");
                return;
            }

            Userdata user = new Userdata();
            user.setFullName(fullName);
            user.setPhone(phone);
            user.setEmail(email);
            user.setPassword(password);

            if (userDao.checkUser(user)) {
                JOptionPane.showMessageDialog(userView, "A user with this email or phone already exists.");
            } else if (userDao.register(user)) {
                JOptionPane.showMessageDialog(userView, "User created successfully!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(userView, "Could not save the user. Check the database connection.");
            }
        }
    }
}