package controller;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Password hashing using the jBCrypt library.
 * BCrypt adds a random salt automatically and is deliberately slow,
 * which makes stolen passwords much harder to crack than plain SHA-256.
 *
 * @author biraj
 */
public class PasswordUtil {

    // Higher = slower and stronger. 12 is a common choice.
    private static final int WORK_FACTOR = 12;

    /**
     * Turns a plain password into a BCrypt hash to store in the database.
     */
    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(WORK_FACTOR));
    }

    /**
     * Checks a typed password against the stored BCrypt hash.
     */
    public static boolean verify(String password, String storedHash){
        if (storedHash == null || !storedHash.startsWith("$2")) {
            return false;   // not a BCrypt hash (e.g. an old account)
        }
        try {
            return BCrypt.checkpw(password, storedHash);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
        // At least 8 characters, 1 number and 1 symbol
    public static boolean isStrong(String password) {
        return password != null && password.matches("^(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$");
    }
}