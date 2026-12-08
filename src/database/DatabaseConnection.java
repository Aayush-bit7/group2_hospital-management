/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package database;
import java.sql.Connection;

/**
 *
 * @author abhas
 */
public interface DatabaseConnection {
     Connection openConnection ();
        void closeConnection(Connection conn);
}
