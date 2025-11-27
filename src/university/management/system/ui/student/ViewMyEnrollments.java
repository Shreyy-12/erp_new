package university.management.system.ui.student;

import university.management.system.domain.Enrollment;
import university.management.system.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class ViewMyEnrollments extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private StudentService studentService;
    private List<Enrollment> currentEnrollments;
    private int studentId;

    public ViewMyEnrollments(int studentId) {
        this.studentId = studentId;
        this.studentService = new StudentService();

        setTitle("My Enrolled Sections");
        setSize(800, 500);
        setLocationRelativeTo(null);

        // ------- WINDOW BACKGROUND -------
        getContentPane().setBackground(new Color(245, 245, 245));
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(245, 245, 245));
        add(mainPanel);

        // ------- TABLE MODEL -------
        String[] columnNames = {"Course Code", "Title", "Time", "Room", "Drop Deadline"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setGridColor(new Color(220, 220, 220));

        // ------- TABLE HEADER THEMING -------
        JTableHeader header = table.getTableHeader();
        header.setBackground(new Color(0, 123, 255)); // Blue header
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 15));
        header.setOpaque(true);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // ------- DROP BUTTON -------
        JButton dropButton = new JButton("Drop Selected Section");
        dropButton.setBackground(new Color(220, 53, 69)); // Bootstrap Red
        dropButton.setForeground(Color.WHITE);
        dropButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        dropButton.setFocusPainted(false);
        dropButton.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        dropButton.addActionListener((ActionEvent e) -> handleDrop());

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(245, 245, 245));
        bottomPanel.add(dropButton);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        loadEnrollmentData();
    }

    private void loadEnrollmentData() {
        try {
            currentEnrollments = studentService.getMyEnrollments(this.studentId);
            tableModel.setRowCount(0);

            for (Enrollment enr : currentEnrollments) {
                tableModel.addRow(new Object[]{
                        enr.getCourseCode(),
                        enr.getCourseTitle(),
                        enr.getDayTime(),
                        enr.getRoom(),
                        (enr.getDropDeadline() != null ? enr.getDropDeadline().toString() : "N/A")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading enrollments: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleDrop() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a section to drop.",
                    "No Section Selected",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Enrollment selectedEnrollment = currentEnrollments.get(selectedRow);
            int enrollmentId = selectedEnrollment.getEnrollmentId();

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to drop:\n" +
                            selectedEnrollment.getCourseCode() + " - " +
                            selectedEnrollment.getCourseTitle() + "?",
                    "Confirm Drop",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) return;

            studentService.dropSection(enrollmentId, this.studentId);

            JOptionPane.showMessageDialog(this,
                    "Successfully dropped the section!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            loadEnrollmentData();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Drop Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
