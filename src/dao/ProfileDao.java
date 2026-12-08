/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.MySqlConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import model.Userdata;

/**
 * Data access for the patient profile (users table).
 *
 * @author abhas
 */
public class ProfileDao {

    MySqlConnection mysql = new MySqlConnection();

    // Get one user by their id
    public Userdata getUser(int userId) {
        Connection conn = mysql.openConnection();
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setInt(1, userId);
            ResultSet rs = pstm.executeQuery();
            if (rs.next()) {
                return readUser(rs);
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        } finally {
            mysql.closeConnection(conn);
        }
        return null;
    }

    // Get one user by their email (method overloading: same name, different input)
    public Userdata getUser(String email) {
        Connection conn = mysql.openConnection();
        String sql = "SELECT * FROM users WHERE email = ?";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, email);
            ResultSet rs = pstm.executeQuery();
            if (rs.next()) {
                return readUser(rs);
            }
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
        } finally {
            mysql.closeConnection(conn);
        }
        return null;
    }

    // Save the new name, phone, address and email
    public boolean updateProfile(Userdata user) {
        Connection conn = mysql.openConnection();
        String sql = "UPDATE users SET full_name = ?, phone = ?, address = ?, email = ? "
                   + "WHERE user_id = ?";
        try (PreparedStatement pstm = conn.prepareStatement(sql)) {
            pstm.setString(1, user.getFullName());
            pstm.setString(2, user.getPhone());
            pstm.setString(3, user.getAddress());
            pstm.setString(4, user.getEmail());
            pstm.setInt(5, user.getUserId());
            return pstm.executeUpdate() > 0;
        } catch (Exception e) {
            System.out.println("Exception: " + e.getMessage());
            return false;
        } finally {
            mysql.closeConnection(conn);
        }
    }

    // Turns one database row into a Userdata object
    private Userdata readUser(ResultSet rs) throws Exception {
        Userdata user = new Userdata();
        user.setUserId(rs.getInt("user_id"));
        user.setFullName(rs.getString("full_name"));
        user.setPhone(rs.getString("phone"));
        user.setAddress(rs.getString("address"));
        user.setEmail(rs.getString("email"));
        user.setRole(rs.getString("role"));
        return user;
    }
}