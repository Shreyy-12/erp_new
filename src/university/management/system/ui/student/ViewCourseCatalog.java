package university.management.system.ui.student;

import university.management.system.domain.Section;
import university.management.system.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class ViewCourseCatalog extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private StudentService studentService;
    private List<Section> currentCatalog;
    private int studentId;

    public ViewCourseCatalog(int studentId, boolean enableRegistration) {
        this.studentId = studentId;
        this.studentService = new StudentService();

        // Title
        if (enableRegistration) {
            setTitle("Register for Sections");
        } else {
            setTitle("Course Catalog");
        }

        setSize(800, 500);
        setLocationRelativeTo(null);

        // ------- BACKGROUND + BORDER THEMING -------
        getContentPane().setBackground(new Color(245, 245, 245));  // light grey background
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(245, 245, 245));
        add(mainPanel);

        // ------- TABLE MODEL -------
        String[] columnNames = {"Course Code", "Title", "Credits", "Instructor", "Time", "Room", "Capacity"};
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
        header.setBackground(new Color(30, 144, 255)); // DodgerBlue
        header.setForeground(Color.WHITE);
        header.setFont(new Font("SansSerif", Font.BOLD, 15));
        header.setOpaque(true);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Color.WHITE);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // ------- REGISTER BUTTON (if enabled) -------
        if (enableRegistration) {
            JButton registerButton = new JButton("Register for Selected Section");

            registerButton.setBackground(new Color(0, 123, 255));  // Blue
            registerButton.setForeground(Color.WHITE);
            registerButton.setFont(new Font("SansSerif", Font.BOLD, 14));
            registerButton.setFocusPainted(false);
            registerButton.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

            registerButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) { handleRegistration(); }
            });

            JPanel bottomPanel = new JPanel();
            bottomPanel.setBackground(new Color(245, 245, 245));
            bottomPanel.add(registerButton);
            mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        }

        loadCatalogData();
    }

    private void loadCatalogData() {
        new Thread(() -> {
            try {
                currentCatalog = studentService.getCourseCatalog();

                SwingUtilities.invokeLater(() -> {
                    tableModel.setRowCount(0);
                    for (Section section : currentCatalog) {
                        tableModel.addRow(new Object[] {
                                section.getCourseCode(),
                                section.getTitle(),
                                section.getCredits(),
                                section.getInstructorName(),
                                section.getDayTime(),
                                section.getRoom(),
                                section.getCapacity()
                        });
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(this,
                                "Error loading catalog: " + e.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE));
            }
        }).start();
    }

    private void handleRegistration() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a section to register.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Section selectedSection = currentCatalog.get(selectedRow);
            int sectionId = selectedSection.getSectionId();

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Register for " + selectedSection.getCourseCode() + "?",
                    "Confirm", JOptionPane.YES_NO_OPTION);

            if (confirm != JOptionPane.YES_OPTION) return;

            studentService.registerStudentForSection(this.studentId, sectionId);

            JOptionPane.showMessageDialog(this,
                    "Successfully registered!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    e.getMessage(),
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
