package university.management.system.auth;

import org.mindrot.jbcrypt.BCrypt;
import university.management.system.util.DBConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthService {

    // --- LOGIN WITH LOCKOUT LOGIC ---
    public UserSession login(String username, String plainTextPassword) throws Exception {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnector.getAuthConnection();
            if (conn == null) throw new Exception("Database connection failed.");

            // 1. Fetch User Data
            String sql = "SELECT user_id, role, password_hash, status, failed_attempts FROM user_auth WHERE username = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                String status = rs.getString("status");
                int attempts = rs.getInt("failed_attempts");
                String storedHash = rs.getString("password_hash");

                // 2. Check if already locked
                if ("Locked".equalsIgnoreCase(status)) {
                    throw new Exception("Account is LOCKED due to multiple failed attempts.\nContact Admin to unlock.");
                }

                // 3. Verify Password
                if (BCrypt.checkpw(plainTextPassword, storedHash)) {
                    // SUCCESS: Reset attempts if they were > 0
                    if (attempts > 0) {
                        resetFailedAttempts(username, conn);
                    }
                    return new UserSession(rs.getInt("user_id"), rs.getString("role"));
                } else {
                    // FAILURE: Handle Lockout Logic
                    handleFailedLogin(username, attempts, conn);
                    // This line won't be reached because handleFailedLogin throws an exception
                    return null;
                }
            } else {
                throw new Exception("Invalid Username or Password.");
            }

        } catch (Exception e) {
            throw e; // Pass error to UI
        } finally {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            if (conn != null) conn.close();
        }
    }

    // --- CHANGE PASSWORD LOGIC ---
    public boolean changePassword(int userId, String oldPass, String newPass) throws Exception {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnector.getAuthConnection();

            // 1. Verify Old Password first
            String verifySql = "SELECT password_hash FROM user_auth WHERE user_id = ?";
            pstmt = conn.prepareStatement(verifySql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                String currentHash = rs.getString("password_hash");
                if (!BCrypt.checkpw(oldPass, currentHash)) {
                    throw new Exception("Old password is incorrect.");
                }
            } else {
                throw new Exception("User not found.");
            }
            pstmt.close();

            // 2. Update to New Password
            String newHash = BCrypt.hashpw(newPass, BCrypt.gensalt());
            String updateSql = "UPDATE user_auth SET password_hash = ? WHERE user_id = ?";
            pstmt = conn.prepareStatement(updateSql);
            pstmt.setString(1, newHash);
            pstmt.setInt(2, userId);

            return pstmt.executeUpdate() > 0;

        } finally {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            if (conn != null) conn.close();
        }
    }

    // --- HELPERS ---

    private void resetFailedAttempts(String username, Connection conn) throws Exception {
        String sql = "UPDATE user_auth SET failed_attempts = 0 WHERE username = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.executeUpdate();
        }
    }

    private void handleFailedLogin(String username, int currentAttempts, Connection conn) throws Exception {

        int newAttempts = currentAttempts + 1;

        // After 5 wrong attempts → show strong warning but DO NOT lock
        if (newAttempts >= 5) {

            // keep updating failed attempts but no lockout
            String sql = "UPDATE user_auth SET failed_attempts = ? WHERE username = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, newAttempts);
                pstmt.setString(2, username);
                pstmt.executeUpdate();
            }

            throw new Exception(
                    "⚠️ WARNING!\n" +
                            "Multiple wrong password attempts detected.\n" +
                            "Further misuse of this account may result in blocking.\n" +
                            "Please enter your correct password carefully."
            );
        }

        // Normal failed attempt
        String sql = "UPDATE user_auth SET failed_attempts = ? WHERE username = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, newAttempts);
            pstmt.setString(2, username);
            pstmt.executeUpdate();
        }

        int remaining = 5 - newAttempts;
        throw new Exception("Incorrect Password. " + remaining + " attempts remaining.");
    }

}