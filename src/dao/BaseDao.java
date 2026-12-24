package dao;

import database.DatabaseConnection;
import database.MySqlConnection;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Opens the database connection for the DAO classes.
 *
 * @author samyam
 */
public abstract class BaseDao {

    private final DatabaseConnection mysql = new MySqlConnection();

    protected Connection open() throws SQLException {
        Connection conn = mysql.openConnection();
        if (conn == null) {
            throw new SQLException("Could not connect to the database.");
        }
        return conn;
    }
}
