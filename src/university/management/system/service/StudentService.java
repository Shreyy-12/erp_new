package university.management.system.service;

import university.management.system.domain.Enrollment;
import university.management.system.domain.Section;
import university.management.system.util.DBConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StudentService {

    // ==========================================
    // 1. CATALOG & ENROLLMENT (Read-Only)
    // ==========================================

    public List<Section> getCourseCatalog() throws Exception {
        List<Section> catalog = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = "SELECT s.section_id, c.code, c.title, c.credits, i.name, s.day_time, s.room, s.capacity " +
                "FROM sections s " +
                "JOIN courses c ON s.course_id = c.course_id " +
                "LEFT JOIN instructors i ON s.instructor_id = i.user_id";

        try {
            conn = DBConnector.getERPConnection();
            if (conn == null) {
                throw new Exception("Could not connect to ERP database.");
            }
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Section section = new Section(
                        rs.getInt("section_id"),
                        rs.getString("code"),
                        rs.getString("title"),
                        rs.getInt("credits"),
                        rs.getString("name"),
                        rs.getString("day_time"),
                        rs.getString("room"),
                        rs.getInt("capacity"),
                        0.0, 0.0, 0.0
                );
                catalog.add(section);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("Error fetching course catalog: " + e.getMessage());
        } finally {
            closeResources(conn, pstmt, rs);
        }
        return catalog;
    }

    public List<Enrollment> getMyEnrollments(int studentId) throws Exception {
        List<Enrollment> enrollments = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = "SELECT e.enrollment_id, c.code, c.title, s.day_time, s.room, e.drop_deadline " +
                "FROM enrollments e " +
                "JOIN sections s ON e.section_id = s.section_id " +
                "JOIN courses c ON s.course_id = c.course_id " +
                "WHERE e.student_id = ?";

        try {
            conn = DBConnector.getERPConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, studentId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                LocalDate deadline = null;
                Date dbDate = rs.getDate("drop_deadline");
                if (dbDate != null) {
                    deadline = dbDate.toLocalDate();
                }
                enrollments.add(new Enrollment(
                        rs.getInt("enrollment_id"),
                        rs.getString("code"),
                        rs.getString("title"),
                        rs.getString("day_time"),
                        rs.getString("room"),
                        deadline
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("Error fetching your enrollments: " + e.getMessage());
        } finally {
            closeResources(conn, pstmt, rs);
        }
        return enrollments;
    }

    // ==========================================
    // 2. REGISTRATION & DROPPING (Writes)
    // ==========================================

    public void registerStudentForSection(int studentId, int sectionId) throws Exception {
        if (isMaintenanceModeOn()) {
            throw new Exception("Maintenance Mode is ON. Registration is currently disabled.");
        }

        Connection conn = null;
        PreparedStatement pstmtCheckDuplicate = null;
        PreparedStatement pstmtCheckCapacity = null;
        PreparedStatement pstmtRegister = null;
        ResultSet rsDuplicate = null;
        ResultSet rsCapacity = null;

        String checkDuplicateSql = "SELECT COUNT(*) FROM enrollments WHERE student_id = ? AND section_id = ?";
        String checkCapacitySql = "SELECT s.capacity, COUNT(e.enrollment_id) AS enrolled_count " +
                "FROM sections s " +
                "LEFT JOIN enrollments e ON s.section_id = e.section_id " +
                "WHERE s.section_id = ? GROUP BY s.capacity FOR UPDATE";
        String registerSql = "INSERT INTO enrollments (student_id, section_id, status, drop_deadline) VALUES (?, ?, 'Enrolled', ?)";

        try {
            conn = DBConnector.getERPConnection();
            conn.setAutoCommit(false);

            // 1. Check Duplicate
            pstmtCheckDuplicate = conn.prepareStatement(checkDuplicateSql);
            pstmtCheckDuplicate.setInt(1, studentId);
            pstmtCheckDuplicate.setInt(2, sectionId);
            rsDuplicate = pstmtCheckDuplicate.executeQuery();
            if (rsDuplicate.next() && rsDuplicate.getInt(1) > 0) {
                throw new Exception("You are already registered for this section.");
            }

            // 2. Check Capacity
            pstmtCheckCapacity = conn.prepareStatement(checkCapacitySql);
            pstmtCheckCapacity.setInt(1, sectionId);
            rsCapacity = pstmtCheckCapacity.executeQuery();
            if (rsCapacity.next()) {
                int capacity = rsCapacity.getInt("capacity");
                int enrolledCount = rsCapacity.getInt("enrolled_count");
                if (enrolledCount >= capacity) {
                    throw new Exception("Section is full. Cannot register.");
                }
            } else {
                throw new Exception("Section not found.");
            }

            // 3. Insert
            pstmtRegister = conn.prepareStatement(registerSql);
            pstmtRegister.setInt(1, studentId);
            pstmtRegister.setInt(2, sectionId);
            LocalDate deadline = LocalDate.now().plusDays(14);
            pstmtRegister.setDate(3, Date.valueOf(deadline));
            pstmtRegister.executeUpdate();

            conn.commit();
        } catch (Exception e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (rsDuplicate != null) rsDuplicate.close();
            if (pstmtCheckDuplicate != null) pstmtCheckDuplicate.close();
            if (rsCapacity != null) rsCapacity.close();
            if (pstmtCheckCapacity != null) pstmtCheckCapacity.close();
            if (pstmtRegister != null) pstmtRegister.close();
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    public void dropSection(int enrollmentId, int studentId) throws Exception {
        if (isMaintenanceModeOn()) {
            throw new Exception("Maintenance Mode is ON. You cannot drop sections right now.");
        }

        Connection conn = null;
        PreparedStatement pstmtCheck = null;
        PreparedStatement pstmtDelete = null;
        ResultSet rsCheck = null;

        String checkSql = "SELECT drop_deadline FROM enrollments WHERE enrollment_id = ? AND student_id = ?";
        String deleteSql = "DELETE FROM enrollments WHERE enrollment_id = ?";

        try {
            conn = DBConnector.getERPConnection();
            conn.setAutoCommit(false);

            pstmtCheck = conn.prepareStatement(checkSql);
            pstmtCheck.setInt(1, enrollmentId);
            pstmtCheck.setInt(2, studentId);
            rsCheck = pstmtCheck.executeQuery();

            if (rsCheck.next()) {
                Date dbDate = rsCheck.getDate("drop_deadline");
                if (dbDate == null) throw new Exception("Drop deadline not set.");

                LocalDate deadline = dbDate.toLocalDate();

                // --- LOGIC FIX IS HERE: If today is AFTER deadline, block it ---
                if (LocalDate.now().isAfter(deadline)) {
                    throw new Exception("The drop deadline (" + deadline + ") has passed.");
                }

                pstmtDelete = conn.prepareStatement(deleteSql);
                pstmtDelete.setInt(1, enrollmentId);
                int rowsAffected = pstmtDelete.executeUpdate();
                if (rowsAffected == 0) throw new Exception("Failed to drop section.");
            } else {
                throw new Exception("Enrollment not found or does not belong to you.");
            }
            conn.commit();
        } catch (Exception e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (rsCheck != null) rsCheck.close();
            if (pstmtCheck != null) pstmtCheck.close();
            if (pstmtDelete != null) pstmtDelete.close();
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    // ==========================================
    // 3. GRADES & TRANSCRIPT (FIXED)
    // ==========================================

    public static class GradeRow {
        private String courseCode;
        private String courseTitle;
        private String component;
        private double score;
        private double maxScore;

        public GradeRow(String code, String title, String component, double score, double max) {
            this.courseCode = code;
            this.courseTitle = title;
            this.component = component;
            this.score = score;
            this.maxScore = max;
        }
        public String getCourseCode() { return courseCode; }
        public String getCourseTitle() { return courseTitle; }
        public String getComponent() { return component; }
        public double getScore() { return score; }
        public double getMaxScore() { return maxScore; }
    }

    // --- UPDATED: Now reads from 'marks' table instead of 'grades' ---
    public List<GradeRow> getMyGrades(int studentId) throws Exception {
        List<GradeRow> grades = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        String sql = "SELECT c.code, c.title, m.mid_sem, m.end_sem, m.quiz " +
                "FROM marks m " +
                "JOIN sections s ON m.section_id = s.section_id " +
                "JOIN courses c ON s.course_id = c.course_id " +
                "WHERE m.student_id = ? " +
                "ORDER BY c.code";

        try {
            conn = DBConnector.getERPConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, studentId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                String code = rs.getString("code");
                String title = rs.getString("title");

                // We assume max score is 100 for these components
                double mid = rs.getDouble("mid_sem");
                double end = rs.getDouble("end_sem");
                double quiz = rs.getDouble("quiz");

                // Add 3 rows for 1 database entry
                grades.add(new GradeRow(code, title, "Mid Sem", mid, 100.0));
                grades.add(new GradeRow(code, title, "End Sem", end, 100.0));
                grades.add(new GradeRow(code, title, "Quiz", quiz, 100.0));
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new Exception("Error fetching grades: " + e.getMessage());
        } finally {
            closeResources(conn, pstmt, rs);
        }
        return grades;
    }

    // ==========================================
    // 4. HELPERS
    // ==========================================

    public boolean isMaintenanceModeOn() throws Exception {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        boolean isMaintenance = false;

        try {
            conn = DBConnector.getERPConnection();
            String sql = "SELECT setting_value FROM settings WHERE setting_key = 'maintenance_on'";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                String value = rs.getString("setting_value");
                isMaintenance = Boolean.parseBoolean(value);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeResources(conn, pstmt, rs);
        }
        return isMaintenance;
    }

    private void closeResources(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        try {
            if (rs != null) rs.close();
            if (pstmt != null) pstmt.close();
            if (conn != null) conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}