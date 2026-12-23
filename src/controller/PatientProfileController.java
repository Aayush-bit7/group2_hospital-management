package controller;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import dao.HealthCardDao;
import dao.HealthCardDaoImpl;
import dao.ProfileDao;
import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import model.HealthCard;
import model.Userdata;
import view.LoginForm;
import view.PatientHomeView;
import view.PatientProfileView;

/**
 * Connects PatientProfileView (view) to the patient's details and health card in the database.
 *
 * @author abhas
 */
public class PatientProfileController {

    private final ProfileDao profileDao = new ProfileDao();
    private final HealthCardDao healthCardDao = new HealthCardDaoImpl();
    private final PatientProfileView profileView;
    private final int userId;

    public PatientProfileController(PatientProfileView profileView, int userId) {
        this.profileView = profileView;
        this.userId = userId;
        profileView.addSaveListener(new SaveListener());
        profileView.addLogoutListener(new LogoutListener());
        profileView.addHomeListener(new HomeListener());
        profileView.addLostCardListener(new LostCardListener());
        loadProfile();
        loadCard();
    }

    public void open() {
        this.profileView.setVisible(true);
    }

    public void close() {
        this.profileView.dispose();
    }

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
    }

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
                loadCard();
            } else {
                JOptionPane.showMessageDialog(profileView, "Could not save. Please try again.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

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

    class LostCardListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int answer = JOptionPane.showConfirmDialog(profileView,
                    "Did you lose your card? It will stop working until the hospital gives you a new one.",
                    "I lost my card", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
            if (healthCardDao.reportLost(userId)) {
                JOptionPane.showMessageDialog(profileView, "Your card is blocked. The hospital will give you a new one.");
            } else {
                JOptionPane.showMessageDialog(profileView, "Could not block your card. Please try again.");
            }
            loadCard();
        }
    }

    private void loadCard() {
        HealthCard card = healthCardDao.getCurrentCard(userId);
        if (card == null && healthCardDao.giveNewCard(userId)) {
            card = healthCardDao.getCurrentCard(userId);
        }
        if (card == null) {
            JOptionPane.showMessageDialog(profileView, "Could not load your health card.");
            profileView.getLostCardButton().setEnabled(false);
            return;
        }
        boolean active = card.getStatus().equals("Active");
        profileView.getCardNameLabel().setText(card.getPatientName());
        profileView.getHealthIdLabel().setText(card.getCardNumber());
        profileView.getCardIssuedLabel().setText("Issued " + card.getIssuedAt());
        profileView.getCardStatusLabel().setText("Status: " + card.getStatus());
        profileView.getQrCodeLabel().setIcon(active ? makeQrCode(card.getCardNumber()) : null);
        profileView.getQrCodeLabel().setText(active ? "" : "Card blocked");
        profileView.getLostCardButton().setEnabled(active);
    }

    private ImageIcon makeQrCode(String text) {
        try {
            int size = 150;
            BitMatrix matrix = new QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size);
            BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    image.setRGB(x, y, matrix.get(x, y) ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
                }
            }
            return new ImageIcon(image);
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return null;
        }
    }
}
