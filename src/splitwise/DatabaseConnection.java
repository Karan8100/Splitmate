package src.splitwise;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;


public class DatabaseConnection {
    // Apne MySQL ka username aur password yahan daalo
    private static final String URL = "jdbc:mysql://localhost:3306/splitwise_db";
    private static String USER;
    private static String PASSWORD;

    private static Connection connection = null;

    // This static block runs once when the app starts to load the file
    static {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            props.load(fis);
            USER = props.getProperty("DB_USER");
            PASSWORD = props.getProperty("DB_PASSWORD");
            
            if (USER == null || PASSWORD == null) {
                System.err.println("❌ CRITICAL: DB_USER or DB_PASSWORD missing in config.properties!");
                System.exit(1);
            }
        } catch (IOException e) {
            System.err.println("❌ CRITICAL: Could not find config.properties file in the root directory!");
            System.exit(1);
        }
    }

    private DatabaseConnection() {}

    public static Connection getConnection() {
        if (connection == null) {
            // Safety check: Ensure environment variables are actually set
            if (USER == null || PASSWORD == null) {
                System.err.println("❌ CRITICAL: Database credentials not found!");
                System.err.println("Please set the DB_USER and DB_PASSWORD environment variables.");
                System.exit(1); // Stop the application immediately
            }
            try {
                // Ye line tumhari JAR file ko load karti hai
                Class.forName("com.mysql.cj.jdbc.Driver");
                
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Database connected successfully!");
            } catch (ClassNotFoundException | SQLException e) {
                System.err.println("❌ Database connection failed!");
                e.printStackTrace();
            }
        }
        return connection;
    }
}
