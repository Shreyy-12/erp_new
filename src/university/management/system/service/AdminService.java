package university.management.system.service;

import org.mindrot.jbcrypt.BCrypt;
import university.management.system.util.DBConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class AdminService {

    // --- 1. ADD STUDENT (Auth + ERP) ---
    public boolean addStudent(String username, String password, String rollNo, String name, String program, int year) throws Exception {
        Connection authConn = null;
        Connection erpConn = null;
        PreparedStatement pstmtAuth = null;
        PreparedStatement pstmtErp = null;
        ResultSet rs = null;

        try {
            authConn = DBConnector.getAuthConnection();
            erpConn = DBConnector.getERPConnection();

            // Start Transaction
            authConn.setAutoCommit(false);
            erpConn.setAutoCommit(false);

            // A. Insert into Auth DB
            String sqlAuth = "INSERT INTO user_auth (username, role, password_hash) VALUES (?, 'Student', ?)";
            pstmtAuth = authConn.prepareStatement(sqlAuth, Statement.RETURN_GENERATED_KEYS);
            pstmtAuth.setString(1, username);
            pstmtAuth.setString(2, hashPassword(password));
            pstmtAuth.executeUpdate();

            // Get generated User ID
            rs = pstmtAuth.getGeneratedKeys();
            int userId = 0;
            if (rs.next()) userId = rs.getInt(1);
            else throw new Exception("Failed to create user ID.");

            // B. Insert into ERP DB
            String sqlErp = "INSERT INTO students (user_id, roll_no, name, program, year) VALUES (?, ?, ?, ?, ?)";
            pstmtErp = erpConn.prepareStatement(sqlErp);
            pstmtErp.setInt(1, userId);
            pstmtErp.setString(2, rollNo);
            pstmtErp.setString(3, name);
            pstmtErp.setString(4, program);
            pstmtErp.setInt(5, year);
            pstmtErp.executeUpdate();

            // Commit
            authConn.commit();
            erpConn.commit();
            return true;

        } catch (Exception e) {
            if (authConn != null) authConn.rollback();
            if (erpConn != null) erpConn.rollback();
            throw new Exception("Error adding student: " + e.getMessage());
        } finally {
            closeResources(rs, pstmtAuth, pstmtErp, authConn, erpConn);
        }
    }

    // --- 2. ADD INSTRUCTOR (Auth + ERP) ---
    public boolean addInstructor(String username, String password, String name, String department) throws Exception {
        Connection authConn = null;
        Connection erpConn = null;
        PreparedStatement pstmtAuth = null;
        PreparedStatement pstmtErp = null;
        ResultSet rs = null;

        try {
            authConn = DBConnector.getAuthConnection();
            erpConn = DBConnector.getERPConnection();
            authConn.setAutoCommit(false);
            erpConn.setAutoCommit(false);

            // A. Auth DB
            String sqlAuth = "INSERT INTO user_auth (username, role, password_hash) VALUES (?, 'Instructor', ?)";
            pstmtAuth = authConn.prepareStatement(sqlAuth, Statement.RETURN_GENERATED_KEYS);
            pstmtAuth.setString(1, username);
            pstmtAuth.setString(2, hashPassword(password));
            pstmtAuth.executeUpdate();

            rs = pstmtAuth.getGeneratedKeys();
            int userId = 0;
            if (rs.next()) userId = rs.getInt(1);
            else throw new Exception("Failed to create user ID.");

            // B. ERP DB
            String sqlErp = "INSERT INTO instructors (user_id, name, department) VALUES (?, ?, ?)";
            pstmtErp = erpConn.prepareStatement(sqlErp);
            pstmtErp.setInt(1, userId);
            pstmtErp.setString(2, name);
            pstmtErp.setString(3, department);
            pstmtErp.executeUpdate();

            authConn.commit();
            erpConn.commit();
            return true;

        } catch (Exception e) {
            if (authConn != null) authConn.rollback();
            if (erpConn != null) erpConn.rollback();
            throw new Exception("Error adding instructor: " + e.getMessage());
        } finally {
            closeResources(rs, pstmtAuth, pstmtErp, authConn, erpConn);
        }
    }

    // --- 3. ADD ADMIN (Auth Only) ---
    public boolean addAdmin(String username, String password) throws Exception {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBConnector.getAuthConnection();
            String sql = "INSERT INTO user_auth (username, role, password_hash) VALUES (?, 'Admin', ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, hashPassword(password));

            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (Exception e) {
            throw new Exception("Error adding admin: " + e.getMessage());
        } finally {
            if (pstmt != null) pstmt.close();
            if (conn != null) conn.close();
        }
    }

    // --- 4. ADD COURSE (For Week 6) ---
    public boolean addCourse(String code, String title, int credits) throws Exception {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBConnector.getERPConnection();
            // Insert new course
            String sql = "INSERT INTO courses (code, title, credits) VALUES (?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, code);
            pstmt.setString(2, title);
            pstmt.setInt(3, credits);

            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (Exception e) {
            throw new Exception("Error adding course: " + e.getMessage());
        } finally {
            if (pstmt != null) pstmt.close();
            if (conn != null) conn.close();
        }
    }


    // --- 5. FETCH DATA FOR DROPDOWNS ---

    public java.util.List<String> getAllCourseCodes() {
        java.util.List<String> codes = new java.util.ArrayList<>();
        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT code FROM courses")) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                codes.add(rs.getString("code"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return codes;
    }

    public java.util.List<String> getAllInstructorIds() {
        java.util.List<String> ids = new java.util.ArrayList<>();
        // Fetches "ID - Name" for easier selection
        String sql = "SELECT user_id, name FROM instructors";
        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                ids.add(rs.getInt("user_id") + " - " + rs.getString("name"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return ids;
    }

    // --- 6. CREATE SECTION (Assign Instructor) ---

    public boolean addSection(String courseCode, String instructorInfo, String room, String time, int capacity) throws Exception {
        Connection conn = null;
        PreparedStatement pstmt = null;
        try {
            conn = DBConnector.getERPConnection();

            // A. Get Course ID from Code
            int courseId = -1;
            PreparedStatement p1 = conn.prepareStatement("SELECT course_id FROM courses WHERE code = ?");
            p1.setString(1, courseCode);
            ResultSet rs1 = p1.executeQuery();
            if(rs1.next()) courseId = rs1.getInt(1);
            p1.close();

            if(courseId == -1) throw new Exception("Invalid Course Code");

            // B. Parse Instructor ID (Format: "102 - Dr. Smith")
            int instructorId = Integer.parseInt(instructorInfo.split(" - ")[0]);

            // C. Insert Section
            // Note: We let weights default to 0.3/0.2/0.5 via DB defaults
            String sql = "INSERT INTO sections (course_id, instructor_id, room, day_time, capacity) VALUES (?, ?, ?, ?, ?)";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, courseId);
            pstmt.setInt(2, instructorId);
            pstmt.setString(3, room);
            pstmt.setString(4, time);
            pstmt.setInt(5, capacity);

            return pstmt.executeUpdate() > 0;

        } catch (Exception e) {
            throw new Exception("Error adding section: " + e.getMessage());
        } finally {
            if(pstmt != null) pstmt.close();
            if(conn != null) conn.close();
        }
    }

    // --- 7. NEW METHODS FOR SEPARATE "ASSIGN INSTRUCTOR" WINDOW ---

    public java.util.List<String> getAllSectionIds() {
        java.util.List<String> list = new java.util.ArrayList<>();
        String sql = "SELECT s.section_id, c.code FROM sections s JOIN courses c ON s.course_id = c.course_id";

        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(rs.getInt("section_id") + " - " + rs.getString("code"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public boolean assignInstructorToSection(String sectionInfo, String instructorInfo) throws Exception {
        int sectionId = Integer.parseInt(sectionInfo.split(" - ")[0]);
        int instructorId = Integer.parseInt(instructorInfo.split(" - ")[0]);

        String sql = "UPDATE sections SET instructor_id = ? WHERE section_id = ?";

        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, instructorId);
            pstmt.setInt(2, sectionId);
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            throw new Exception("Error assigning instructor: " + e.getMessage());
        }
    }

    // --- 8. MAINTENANCE MODE ---

    public boolean isMaintenanceModeOn() {
        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement("SELECT setting_value FROM settings WHERE setting_key = 'maintenance_on'")) {
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Boolean.parseBoolean(rs.getString("setting_value"));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // --- 9. BACKUP & RESTORE (SMART PATH / WINDOWS PROOF) ---

    public boolean backupDatabase(String savePath, String customBinPath) {
        String dbName = "erp_db";
        String dbName2 = "auth_db";
        String user = "root";
        String pass = "2401";

        // 1. Construct Command
        String commandName = "mysqldump";
        if (customBinPath != null && !customBinPath.trim().isEmpty()) {
            commandName = customBinPath + File.separator + "mysqldump";
        }
        // Fix for Windows: Ensure it has .exe
        if (System.getProperty("os.name").toLowerCase().contains("win") && !commandName.endsWith(".exe")) {
            commandName += ".exe";
        }

        List<String> command = new ArrayList<>();
        command.add(commandName);
        command.add("-u" + user);
        command.add("-p" + pass);
        command.add("--databases");
        command.add(dbName);
        command.add(dbName2);
        command.add("-r");
        command.add(savePath);

        ProcessBuilder pb = new ProcessBuilder(command);
        try {
            Process process = pb.start();
            int processComplete = process.waitFor();
            return processComplete == 0;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean restoreDatabase(String loadPath, String customBinPath) {
        String user = "root";
        String pass = "2401";

        // 1. Construct Command
        String commandName = "mysql";
        if (customBinPath != null && !customBinPath.trim().isEmpty()) {
            commandName = customBinPath + File.separator + "mysql";
        }
        // Fix for Windows
        if (System.getProperty("os.name").toLowerCase().contains("win") && !commandName.endsWith(".exe")) {
            commandName += ".exe";
        }

        String[] command = new String[]{
                "cmd.exe", "/c",
                "\"" + commandName + "\" -u" + user + " -p" + pass + " < \"" + loadPath + "\""
        };

        try {
            Process process = Runtime.getRuntime().exec(command);
            int processComplete = process.waitFor();
            return processComplete == 0;
        } catch (Exception e) {
            return false;
        }
    }

    // Toggle status
    public boolean setMaintenanceMode(boolean enable) throws Exception {
        String val = String.valueOf(enable);
        String sql = "UPDATE settings SET setting_value = ? WHERE setting_key = 'maintenance_on'";

        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, val);
            return pstmt.executeUpdate() > 0;
        } catch (Exception e) {
            throw new Exception("Error toggling maintenance mode: " + e.getMessage());
        }
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private String hashPassword(String plainText) {
        return BCrypt.hashpw(plainText, BCrypt.gensalt());
    }

    private void closeResources(ResultSet rs, Statement s1, Statement s2, Connection c1, Connection c2) {
        try {
            if(rs != null) rs.close();
            if(s1 != null) s1.close();
            if(s2 != null) s2.close();
            if(c1 != null) c1.close();
            if(c2 != null) c2.close();
        } catch(Exception e) { e.printStackTrace(); }
    }
}