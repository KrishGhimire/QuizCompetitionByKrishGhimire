package competition;

import java.sql.*;

/**
 * Provides a singleton JDBC connection to CompetitionDB.
 * All DAO classes retrieve the connection through here.
 */
public class DatabaseConnection {

    private static final String URL  = "jdbc:mysql://localhost:3306/CompetitionDB";
    private static final String USER = "root";
    private static final String PASS = "";        // ← change to your MySQL password
    private static Connection conn   = null;

    /**
     * Returns an open connection, creating one if needed.
     * @return Connection to CompetitionDB, or null on failure
     */
    public static Connection getConnection() {
        try {
            if (conn == null || conn.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                conn = DriverManager.getConnection(URL, USER, PASS);
            }
        } catch (Exception e) {
            System.err.println("DB Connection Error: " + e.getMessage());
        }
        return conn;
    }
}