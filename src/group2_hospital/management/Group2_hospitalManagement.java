/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package group2_hospital.management;
import database.MySqlConnection;

/**
 *
 * @author abhas
 */
public class Group2_hospitalManagement {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
        MySqlConnection mysql =new MySqlConnection();
        mysql.openConnection();
    }
    
}
