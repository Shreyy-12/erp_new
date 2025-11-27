package university.management.system.service;

import university.management.system.data.MarksDAO;
import university.management.system.data.SectionDAO;
import university.management.system.domain.Marks;
import university.management.system.domain.Section;
import university.management.system.util.DBConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.io.File;
import java.io.BufferedReader;
import java.io.FileReader;

public class InstructorService {

    private MarksDAO marksDAO;
    private SectionDAO sectionDAO;

    public InstructorService() {
        this.marksDAO = new MarksDAO();
        this.sectionDAO = new SectionDAO();
    }

    // ==========================================
    // 1. VIEW SECTIONS
    // ==========================================
    public List<Section> getMySections(int instructorId) throws Exception {
        List<Section> sections = new ArrayList<>();
        String sql = "SELECT s.*, c.code, c.title, c.credits FROM sections s " +
                "JOIN courses c ON s.course_id = c.course_id WHERE s.instructor_id = ?";

        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, instructorId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                double wMid = rs.getObject("weight_mid") != null ? rs.getDouble("weight_mid") : 0.30;
                double wEnd = rs.getObject("weight_end") != null ? rs.getDouble("weight_end") : 0.50;
                double wQuiz = rs.getObject("weight_quiz") != null ? rs.getDouble("weight_quiz") : 0.20;

                sections.add(new Section(
                        rs.getInt("section_id"),
                        rs.getString("code"),
                        rs.getString("title"),
                        rs.getInt("credits"),
                        "Me",
                        rs.getString("day_time"),
                        rs.getString("room"),
                        rs.getInt("capacity"),
                        wMid, wEnd, wQuiz
                ));
            }
        }
        return sections;
    }

    // ==========================================
    // 2. SECURITY & MARKS LOGIC
    // ==========================================

    public boolean canAccessSection(int sectionId, int instructorId) {
        String sql = "SELECT COUNT(*) FROM sections WHERE section_id = ? AND instructor_id = ?";
        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, sectionId);
            pstmt.setInt(2, instructorId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<String> getRollNosForSection(int sectionId) {
        try {
            return marksDAO.getEnrolledStudentRollNos(sectionId);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public Marks getStudentMarks(String rollNo, int sectionId) {
        try {
            return marksDAO.getMarks(rollNo, sectionId);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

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


    public boolean submitMarks(Marks marks, int instructorId) {
        try {
            if (isMaintenanceModeOn()) {
                return false; // Block the action if maintenance is ON
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

        if (!canAccessSection(marks.getSectionId(), instructorId)) {
            System.out.println("Security Alert: Instructor " + instructorId + " tried to submit marks for section " + marks.getSectionId());
            return false;
        }

        try {
            return marksDAO.saveOrUpdateMarks(marks);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public String computeFinalGrades(int sectionId) {
        try {
            if (isMaintenanceModeOn()) {
                return "Maintenance Mode is ON. Grading disabled.";
            }
        } catch (Exception e) {
            return "Error checking maintenance mode.";
        }

        try {
            Section section = sectionDAO.getSectionWithWeights(sectionId);
            if (section == null) return "Error: Section not found.";

            List<Marks> allMarks = marksDAO.getAllMarksForSection(sectionId);
            if (allMarks.isEmpty()) return "No marks found to compute.";

            int count = 0;
            for (Marks m : allMarks) {
                double mid = m.getMidSem() != null ? m.getMidSem() : 0;
                double end = m.getEndSem() != null ? m.getEndSem() : 0;
                double quiz = m.getQuiz() != null ? m.getQuiz() : 0;

                double finalScore = (mid * section.getWeightMidSem()) +
                        (end * section.getWeightEndSem()) +
                        (quiz * section.getWeightQuiz());

                if (finalScore > 100) finalScore = 100;

                String grade = (finalScore >= 90) ? "A" : (finalScore >= 80) ? "B" :
                        (finalScore >= 70) ? "C" : (finalScore >= 60) ? "D" : "F";

                if (marksDAO.updateFinalGrade(m.getMarksId(), finalScore, grade)) {
                    count++;
                }
            }
            return "Computed grades for " + count + " students.";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }

    // ==========================================
    // 3. EXPORT DATA
    // ==========================================
    public List<String[]> getGradebookData(int sectionId) {
        List<String[]> data = new ArrayList<>();
        // Header Row
        data.add(new String[]{"Roll No", "Name", "Mid Sem", "End Sem", "Quiz", "Final Score", "Grade"});

        String sql = "SELECT s.roll_no, s.name, m.mid_sem, m.end_sem, m.quiz, m.final_score, m.letter_grade " +
                "FROM marks m " +
                "JOIN students s ON m.student_id = s.user_id " +
                "WHERE m.section_id = ? " +
                "ORDER BY s.roll_no";

        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, sectionId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String[] row = {
                        rs.getString("roll_no"),
                        rs.getString("name"),
                        String.valueOf(rs.getInt("mid_sem")),
                        String.valueOf(rs.getInt("end_sem")),
                        String.valueOf(rs.getInt("quiz")),
                        String.valueOf(rs.getDouble("final_score")),
                        rs.getString("letter_grade")
                };
                data.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return data;
    }

    // ==========================================
    // 4. IMPORT DATA (Bonus Feature)
    // ==========================================
    public String importGrades(File file, int sectionId, int instructorId) {
        try {
            if (isMaintenanceModeOn()) return "Maintenance Mode is ON. Import disabled.";
        } catch (Exception e) { return "Error checking maintenance."; }

        if (!canAccessSection(sectionId, instructorId)) return "Access Denied.";

        int success = 0;
        int fail = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isHeader = true;

            while ((line = br.readLine()) != null) {
                if (isHeader) { isHeader = false; continue; } // Skip Header

                String[] cols = line.split(",");
                if (cols.length < 5) continue;

                try {
                    String rollNo = cols[0].trim();
                    int mid = Integer.parseInt(cols[2].trim());
                    int end = Integer.parseInt(cols[3].trim());
                    int quiz = Integer.parseInt(cols[4].trim());

                    Marks m = new Marks(rollNo, sectionId, mid, end, quiz);

                    if (marksDAO.saveOrUpdateMarks(m)) {
                        success++;
                    } else {
                        fail++;
                    }
                } catch (Exception e) {
                    fail++;
                }
            }
        } catch (Exception e) {
            return "Error reading file: " + e.getMessage();
        }
        return "Import Complete!\nSuccessfully Updated: " + success + "\nFailed/Skipped: " + fail;
    }

    // ==========================================
    // 5. VIEW STATS (Bonus Feature)
    // ==========================================
    public double[] getSectionStats(int sectionId) {
        double[] stats = new double[]{0.0, 0.0, 0.0, 0.0};
        String sql = "SELECT AVG(mid_sem), AVG(end_sem), AVG(quiz), AVG(final_score) FROM marks WHERE section_id = ?";

        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, sectionId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                stats[0] = rs.getDouble(1);
                stats[1] = rs.getDouble(2);
                stats[2] = rs.getDouble(3);
                stats[3] = rs.getDouble(4);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return stats;
    }

    // ==========================================
    // HELPERS
    // ==========================================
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