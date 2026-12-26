package dao;

import controller.PasswordUtil;
import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import model.Userdata;

/**
 * Data access for the users table.
 *
 * @author biraj
 */
public class UserDao {

    MySqlConnection mysql = new MySqlConnection();

    // Register: save a new user, returns true if it worked
    public boolean register(Userdata user) {
        Connection conn = mysql.openConnection();
        String sql = "INSERT INTO users (full_name, phone, email, address, password_hash, "
                   + "gender, date_of_birth, role) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, user.getFullName());
            pstm.setString(2, user.getPhone());
            pstm.setString(3, user.getEmail());
            pstm.setString(4, user.getAddress());
            pstm.setString(5, PasswordUtil.hash(user.getPassword()));
            pstm.setString(6, user.getGender());
            if (user.getDateOfBirth() == null || user.getDateOfBirth().isEmpty()) {
                pstm.setNull(7, Types.DATE);
            } else {
                pstm.setString(7, user.getDateOfBirth());
            }
            pstm.setString(8, user.getRole());
            return pstm.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    // Login: returns the user if email and password match, otherwise null
    public Userdata login(String email, String password) {
        Connection conn = mysql.openConnection();
        String sql = "SELECT * FROM users WHERE email = ?";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, email);
            try (ResultSet rs = pstm.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(password, rs.getString("password_hash"))) {
                    Userdata user = new Userdata();
                    user.setUserId(rs.getInt("user_id"));
                    user.setFullName(rs.getString("full_name"));
                    user.setEmail(rs.getString("email"));
                    user.setRole(rs.getString("role"));
                    user.setStatus(rs.getString("status"));
                    return user;
                }
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        } finally {
            mysql.closeConnection(conn);
        }
        return null;
    }
    // Returns true if a user with this email or phone already exists
    public boolean checkUser(Userdata user) {
        Connection conn = mysql.openConnection();
        String sql = "SELECT * FROM users WHERE email = ? OR phone = ?";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, user.getEmail());
            pstm.setString(2, user.getPhone());
            try (ResultSet rs = pstm.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        } finally {
            mysql.closeConnection(conn);
        }
        return false;
    }
        // Overloads checkUser(Userdata): checks by email only
    public boolean checkUser(String email) {
        Connection conn = mysql.openConnection();
        String sql = "SELECT 1 FROM users WHERE email = ?";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, email);
            try (ResultSet rs = pstm.executeQuery()) {
                return rs.next();
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    // Saves a new BCrypt-hashed password for this email
    public boolean resetPassword(String email, String newPassword) {
        Connection conn = mysql.openConnection();
        String sql = "UPDATE users SET password_hash = ? WHERE email = ?";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, PasswordUtil.hash(newPassword));
            pstm.setString(2, email);
            return pstm.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        } finally {
            mysql.closeConnection(conn);
        }
    }
}