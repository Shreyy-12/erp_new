package university.management.system.util;

import javax.swing.*;
import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnector {

    // Default password (works on your machine)
    private static String currentPassword = "shreykumar12";
    private static String currentUser = "root";

    // Call this method to get a connection to the Auth DB
    public static Connection getAuthConnection() {
        return getConnection("auth_db");
    }

    // Call this method to get a connection to the ERP DB
    public static Connection getERPConnection() {
        return getConnection("erp_db");
    }

    // Shared logic to avoid repeating code
    private static Connection getConnection(String dbName) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url = "jdbc:mysql://localhost:3306/" + dbName;

            // Try to connect with current credentials
            return DriverManager.getConnection(url, currentUser, currentPassword);

        } catch (Exception e) {
            // --- SMART FIX: IF CONNECTION FAILS, ASK USER ---
            System.out.println("Connection failed: " + e.getMessage());

            // Show a popup asking for the correct password
            JPasswordField pf = new JPasswordField();
            int okCxl = JOptionPane.showConfirmDialog(null, pf,
                    "Database Login Failed for '" + dbName + "'.\nEnter MySQL Password:",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.ERROR_MESSAGE);

            if (okCxl == JOptionPane.OK_OPTION) {
                String inputPass = new String(pf.getPassword());
                if (inputPass != null && !inputPass.isEmpty()) {
                    currentPassword = inputPass; // Update password globally
                    return getConnection(dbName); // Try again recursively
                }
            }
            // ------------------------------------------------
            return null; // Give up if user cancels
        }
    }
}