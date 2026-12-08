package controller;

import dao.UserDao;
import java.awt.Cursor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.security.SecureRandom;
import javax.swing.JOptionPane;
import util.EmailService;
import view.ForgotPasswordForm;
import view.LoginForm;

/**
 * Password reset: email a 6-digit code, verify it in a popup,
 * then let the user set a new password.
 *
 * @author biraj
 */
public class ForgotPasswordController {

    private static final long CODE_VALID_MS = 10 * 60 * 1000;   // 10 minutes
    private static final int MAX_ATTEMPTS = 5;
    // At least 8 characters, 1 number and 1 symbol
    private static final String PASSWORD_RULE = "^(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$";

    private final UserDao userDao = new UserDao();
    private final ForgotPasswordForm forgotView;

    private String verifiedEmail;   // set only after the correct code is entered
    private long codeExpiry;

    public ForgotPasswordController(ForgotPasswordForm forgotView) {
        this.forgotView = forgotView;
        forgotView.addSendCodeListener(new SendCodeListener());
        forgotView.addSaveListener(new SaveListener());
        forgotView.addBackListener(new BackListener());
    }

    public void open() {
        this.forgotView.setVisible(true);
    }

    public void close() {
        this.forgotView.dispose();
    }

    private void backToLogin() {
        new LoginController(new LoginForm()).open();
        close();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(forgotView, message, "Reset password",
                JOptionPane.ERROR_MESSAGE);
    }

    private void unlockPasswordFields() {
        forgotView.getNewPasswordField().setEnabled(true);
        forgotView.getConfirmField().setEnabled(true);
        forgotView.getSaveButton().setEnabled(true);
        forgotView.getEmailField().setEditable(false);   // stop switching email after verifying
        forgotView.getNewPasswordField().requestFocus();
    }

    // "Send Reset Code"
    class SendCodeListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String email = forgotView.getEmailField().getText().trim();
            if (email.isEmpty()) {
                showError("Please enter your registered email.");
                return;
            }
            if (!userDao.checkUser(email)) {
                showError("No account found with that email.");
                return;
            }

            String code = String.format("%06d", new SecureRandom().nextInt(1_000_000));
            String body = "Your Medica Hub password reset code is: " + code
                    + "\n\nIt expires in 10 minutes. If you didn't ask for this, you can ignore this email.";

            forgotView.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            boolean sent = EmailService.send(email, "Medica Hub password reset code", body);
            forgotView.setCursor(Cursor.getDefaultCursor());

            if (!sent) {
                showError("Could not send the email. Check the mail settings and your internet connection.");
                return;
            }
            codeExpiry = System.currentTimeMillis() + CODE_VALID_MS;

            // Ask for the code in a popup
            for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
                String typed = JOptionPane.showInputDialog(forgotView,
                        "We sent a 6-digit code to " + email + ".\nEnter it here:",
                        "Enter reset code", JOptionPane.QUESTION_MESSAGE);
                if (typed == null) {
                    return;   // cancelled; they can click Send again
                }
                if (System.currentTimeMillis() > codeExpiry) {
                    showError("The code has expired. Please send a new one.");
                    return;
                }
                if (typed.trim().equals(code)) {
                    verifiedEmail = email;
                    JOptionPane.showMessageDialog(forgotView, "Code verified. Now set your new password.");
                    unlockPasswordFields();
                    return;
                }
                showError("Incorrect code. " + (MAX_ATTEMPTS - attempt) + " tries left.");
            }
            showError("Too many wrong codes. Please send a new one.");
        }
    }

    // "Save"
    class SaveListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (verifiedEmail == null) {
                showError("Please verify your email with a reset code first.");
                return;
            }
            if (System.currentTimeMillis() > codeExpiry) {
                showError("Your code has expired. Please go back and send a new one.");
                return;
            }
            String newPassword = forgotView.getNewPasswordField().getText();
            String confirm = forgotView.getConfirmField().getText();

            if (!newPassword.matches(PASSWORD_RULE)) {
                showError("Password must be at least 8 characters and include 1 number and 1 symbol.");
                return;
            }
            if (!newPassword.equals(confirm)) {
                showError("Passwords do not match.");
                return;
            }
            if (userDao.resetPassword(verifiedEmail, newPassword)) {
                JOptionPane.showMessageDialog(forgotView,
                        "Password updated. Please log in with your new password.");
                backToLogin();
            } else {
                showError("Could not update the password. Check the database connection.");
            }
        }
    }

    // "Back"
    class BackListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            backToLogin();
        }
    }
}