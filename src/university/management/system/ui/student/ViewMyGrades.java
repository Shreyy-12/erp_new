package university.management.system.ui.student;

import university.management.system.service.StudentService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class ViewMyGrades extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private StudentService studentService;
    private int studentId;

    public ViewMyGrades(int studentId) {
        this.studentId = studentId;
        this.studentService = new StudentService();

        setTitle("My Grades");
        setSize(800, 400);
        setLocationRelativeTo(null);

        // --------- WINDOW BACKGROUND ---------
        getContentPane().setBackground(new Color(245, 245, 245));

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(245, 245, 245));
        add(mainPanel);

        // Table Columns
        String[] columnNames = {"Course", "Title", "Assessment", "Score", "Max Score"};

        // Create non-editable table model
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setGridColor(new Color(220, 220, 220));

        // --------- HEADER STYLE ---------
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(0, 123, 255));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 15));
        header.setOpaque(true);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        loadGrades(); // Load in a background thread
    }

    // --- UPDATED: Load Grades in Background Thread ---
    private void loadGrades() {
        new Thread(() -> {
            try {
                List<StudentService.GradeRow> grades = studentService.getMyGrades(studentId);

                SwingUtilities.invokeLater(() -> {
                    tableModel.setRowCount(0);

                    for (StudentService.GradeRow g : grades) {
                        tableModel.addRow(new Object[]{
                                g.getCourseCode(),
                                g.getCourseTitle(),
                                g.getComponent(),
                                g.getScore(),
                                g.getMaxScore()
                        });
                    }

                    if (grades.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "No grades posted yet.");
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(this,
                                "Error loading grades: " + e.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE)
                );
            }
        }).start();
    }
}
