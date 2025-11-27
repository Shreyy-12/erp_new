package university.management.system.data;

import university.management.system.domain.Section;
import university.management.system.util.DBConnector;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SectionDAO {

    // Fetch Section + Weights + Course Info
    public Section getSectionWithWeights(int sectionId) throws SQLException {
        Section section = null;
        String sql = "SELECT s.*, c.code, c.title, c.credits FROM sections s " +
                "JOIN courses c ON s.course_id = c.course_id " +
                "WHERE s.section_id = ?";

        try (Connection conn = DBConnector.getERPConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, sectionId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                // Handle defaults if weights are null in DB
                double wMid = rs.getObject("weight_mid") != null ? rs.getDouble("weight_mid") : 0.30;
                double wEnd = rs.getObject("weight_end") != null ? rs.getDouble("weight_end") : 0.50;
                double wQuiz = rs.getObject("weight_quiz") != null ? rs.getDouble("weight_quiz") : 0.20;

                section = new Section(
                        rs.getInt("section_id"),
                        rs.getString("code"),
                        rs.getString("title"),
                        rs.getInt("credits"),
                        "Me", // Placeholder for instructor name
                        rs.getString("day_time"),
                        rs.getString("room"),
                        rs.getInt("capacity"),
                        wMid, wEnd, wQuiz
                );
            }
        }
        return section;
    }
}