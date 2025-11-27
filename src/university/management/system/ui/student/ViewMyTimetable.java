package university.management.system.ui.student;

import university.management.system.domain.Enrollment;
import university.management.system.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class ViewMyTimetable extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private StudentService studentService;
    private int studentId;

    public ViewMyTimetable(int studentId) {
        this.studentId = studentId;
        this.studentService = new StudentService();

        setTitle("My Timetable");
        setSize(800, 300);
        setLocationRelativeTo(null);

        // ------- WINDOW BACKGROUND -------
        getContentPane().setBackground(new Color(245, 245, 245));
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(245, 245, 245));
        add(mainPanel);

        // ------- TABLE MODEL -------
        String[] columnNames = {"Course Code", "Course Title", "Day/Time", "Room"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setGridColor(new Color(220, 220, 220));

        // ------- TABLE HEADER STYLE -------
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(0, 123, 255));  // Modern blue
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 15));
        header.setOpaque(true);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        loadTimetableData();
    }

    private void loadTimetableData() {
        try {
            List<Enrollment> enrollments = studentService.getMyEnrollments(this.studentId);
            tableModel.setRowCount(0);

            for (Enrollment enr : enrollments) {
                tableModel.addRow(new Object[]{
                        enr.getCourseCode(),
                        enr.getCourseTitle(),
                        enr.getDayTime(),
                        enr.getRoom()
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading timetable: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
