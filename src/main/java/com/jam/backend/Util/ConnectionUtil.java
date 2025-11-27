package com.jam.backend.Util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConnectionUtil {
    // TODO make this MySQL
    //url will represent our connection string. Since this is an in-memory db, we will represent a file location to store the data
    private static String db_url = "jdbc:sqlite:";
    private static String db_filename = "./h2/database.db";

    private static Connection connection = null;

    private static Connection createConnection() throws SQLException {
        connection = DriverManager.getConnection(db_url + db_filename);
        Statement stmt = connection.createStatement();

        // Enable foreign key enforcement
        stmt.execute("PRAGMA foreign_keys = ON;");
        
        System.out.println("Connection to SQLite database established");
        return connection;
    }

    /**
     * @param filename is path to .db file
     * @return active connection to the database
     */
    public static Connection getConnection(String filename) {
        db_filename = filename;
        return getConnection();
    }

    public static void setDatabase(String filename) {
        db_filename = filename;
    }

    /**
     * @return active connection to the database
     */
    public static Connection getConnection(){
        if(connection == null){
            try {
                return createConnection();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
        try {
            if (connection.isClosed()) {
                return createConnection();
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return connection;
    }

    public static void closeConnection() throws SQLException{
        if (!connection.isClosed()) {
            connection.close();
        }
        connection = null;
    }
}
