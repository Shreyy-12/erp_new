package university.management.system.data;

import university.management.system.domain.Marks;
import university.management.system.util.DBConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MarksDAO {

    // 1. Get Roll Numbers AND Names of enrolled students
    public List<String> getEnrolledStudentRollNos(int sectionId) throws SQLException {
        List<String> students = new ArrayList<>();

        // UPDATED SQL: Fetch 's.name' as well
        String sql = "SELECT s.roll_no, s.name FROM students s " +
                "JOIN enrollments e ON s.user_id = e.student_id " +
                "WHERE e.section_id = ?";

        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, sectionId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                // COMBINE THEM: "15331983 - Dipanshu"
                students.add(rs.getString("roll_no") + " - " + rs.getString("name"));
            }
        }
        return students;
    }

    // 2. Get Marks for a specific student
    public Marks getMarks(String rollNo, int sectionId) throws SQLException {
        Marks marks = null;
        String sql = "SELECT m.*, s.roll_no FROM marks m " +
                "JOIN students s ON m.student_id = s.user_id " +
                "WHERE s.roll_no = ? AND m.section_id = ?";

        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, rollNo);
            pstmt.setInt(2, sectionId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                marks = new Marks();
                marks.setMarksId(rs.getInt("marks_id"));
                marks.setStudentId(rollNo); // Storing Roll No for UI display
                marks.setSectionId(sectionId);
                marks.setMidSem(rs.getInt("mid_sem"));
                marks.setEndSem(rs.getInt("end_sem"));
                marks.setQuiz(rs.getInt("quiz"));
                marks.setFinalScore(rs.getDouble("final_score"));
                marks.setLetterGrade(rs.getString("letter_grade"));
            }
        }
        return marks;
    }

    // 3. Save or Update Marks (INSERT ... ON DUPLICATE KEY UPDATE)
    public boolean saveOrUpdateMarks(Marks marks) throws SQLException {
        String dbStudentId = getStudentIdFromRollNo(marks.getStudentId());
        if (dbStudentId == null) throw new SQLException("Roll No not found.");

        String sql = "INSERT INTO marks (student_id, section_id, mid_sem, end_sem, quiz) " +
                "VALUES (?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE mid_sem = VALUES(mid_sem), end_sem = VALUES(end_sem), quiz = VALUES(quiz)";

        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, Integer.parseInt(dbStudentId));
            pstmt.setInt(2, marks.getSectionId());
            pstmt.setInt(3, marks.getMidSem() != null ? marks.getMidSem() : 0);
            pstmt.setInt(4, marks.getEndSem() != null ? marks.getEndSem() : 0);
            pstmt.setInt(5, marks.getQuiz() != null ? marks.getQuiz() : 0);

            return pstmt.executeUpdate() > 0;
        }
    }

    // Helper to find internal ID from Roll No
    private String getStudentIdFromRollNo(String rollNo) throws SQLException {
        String sql = "SELECT user_id FROM students WHERE roll_no = ?";
        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, rollNo);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("user_id");
        }
        return null;
    }

    // 4. Get ALL marks for Final Grade Calculation
    public List<Marks> getAllMarksForSection(int sectionId) throws SQLException {
        List<Marks> allMarks = new ArrayList<>();
        String sql = "SELECT * FROM marks WHERE section_id = ?";

        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, sectionId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Marks m = new Marks();
                m.setMarksId(rs.getInt("marks_id"));
                m.setSectionId(rs.getInt("section_id"));
                m.setMidSem(rs.getInt("mid_sem"));
                m.setEndSem(rs.getInt("end_sem"));
                m.setQuiz(rs.getInt("quiz"));
                allMarks.add(m);
            }
        }
        return allMarks;
    }

    // 5. Update Final Grade
    public boolean updateFinalGrade(int marksId, Double finalScore, String letterGrade) throws SQLException {
        String sql = "UPDATE marks SET final_score = ?, letter_grade = ? WHERE marks_id = ?";
        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, finalScore);
            pstmt.setString(2, letterGrade);
            pstmt.setInt(3, marksId);
            return pstmt.executeUpdate() > 0;
        }
    }
}