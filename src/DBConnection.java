import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Handles the connection to the MySQL database.
 * Change URL, USER and PASSWORD below to match your own MySQL setup.
 */
public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/library_db";
    private static final String USER = "root";
    private static final String PASSWORD = "umesh@2007";

    // Every panel calls this whenever it needs to talk to the database.
    // Using try-with-resources when calling this closes the connection
    // automatically, so we don't need to manage that here.
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
