/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package database;
import java.sql.Connection;
import java.sql.*;

/**
 *
 * @author abhas
 */
public class MySqlConnection implements DatabaseConnection {

    @Override
    public Connection openConnection() {
        try{
            String database = "hospitalmanagementsystem";
            String username = "root";
            String password = "12345";
            Connection connection = DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/" +database , username , password);
            if (connection == null){
                System.out.print("no connection");
            }else{
                System.out.print("connected sucessfully");
            }
            return connection;
        }catch (Exception e){
            System.out.print(e);
        }
        return null ;
    }
        @Override
    public void closeConnection(Connection conn) {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("Connection closed");
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }
    }