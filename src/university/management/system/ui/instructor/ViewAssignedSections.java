package university.management.system.ui.instructor;

import university.management.system.domain.Section;
import university.management.system.service.InstructorService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ViewAssignedSections extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private InstructorService instructorService;
    private int instructorId;

    public ViewAssignedSections(int instructorId) {
        this.instructorId = instructorId;
        this.instructorService = new InstructorService();

        setTitle("My Assigned Sections");
        setSize(850, 450);
        setLocationRelativeTo(null);

        // Define Columns
        String[] columnNames = {"ID", "Course", "Title", "Credits", "Time", "Room", "Capacity"};

        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        loadData();
    }

    // --- UPDATED: Load Data in Background Thread ---
    private void loadData() {
        new Thread(() -> {
            try {
                // 1. Fetch Data (Slow operation)
                List<Section> sections = instructorService.getMySections(this.instructorId);

                // 2. Update UI safely on the main thread
                SwingUtilities.invokeLater(() -> {
                    tableModel.setRowCount(0);

                    for (Section s : sections) {
                        tableModel.addRow(new Object[]{
                                s.getSectionId(),
                                s.getCourseCode(),
                                s.getTitle(),
                                s.getCredits(),
                                s.getDayTime(),
                                s.getRoom(),
                                s.getCapacity()
                        });
                    }

                    // 3. Feedback if empty
                    if (sections.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "You have no assigned sections for this term.");
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                SwingUtilities.invokeLater(() ->
                        JOptionPane.showMessageDialog(this, "Error loading sections: " + e.getMessage())
                );
            }
        }).start();
    }
}