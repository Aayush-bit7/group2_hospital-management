package util;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 * Sends emails through Gmail SMTP.
 * Gmail address and App Password are read from ~/.medicahub/mail.properties,
 * so they are never stored in the project or on GitHub.
 *
 * @author biraj
 */
public class EmailService {

    private static final String CONFIG =
            System.getProperty("user.home") + "/.medicahub/mail.properties";

    public static boolean send(String to, String subject, String body) {
        Properties cfg = new Properties();
        try (InputStream in = new FileInputStream(CONFIG)) {
            cfg.load(in);
        } catch (Exception e) {
            System.out.println("Mail config not found: " + CONFIG);
            return false;
        }
        final String user = cfg.getProperty("mail.username");
        final String pass = cfg.getProperty("mail.password");

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(user, pass);
            }
        });

        try {
            Message msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(user, "Medica Hub"));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            msg.setSubject(subject);
            msg.setText(body);
            Transport.send(msg);
            return true;
        } catch (Exception e) {
            System.out.println("Email failed: " + e.getMessage());
            return false;
        }
    }
}