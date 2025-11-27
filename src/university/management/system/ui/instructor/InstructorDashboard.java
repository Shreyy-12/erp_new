package university.management.system.ui.instructor;

import university.management.system.service.InstructorService;
import university.management.system.ui.auth.ChangePassword;
import university.management.system.ui.auth.Login;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.util.List;

public class InstructorDashboard extends JFrame implements ActionListener {

    private JMenuItem myAssignedSection;
    private JMenuItem enterNewMarks;
    private JMenuItem updateExistingMarks;
    private JMenuItem computeFinalGrades;
    private JMenuItem viewStats;
    private JMenuItem exportGradebook;
    private JMenuItem importGradebook;
    private JMenuItem changePassword;
    private JMenuItem logout;

    private InstructorService instructorService;
    private int instructorId;

    public InstructorDashboard(int instructorId) {
        this.instructorId = instructorId;
        this.instructorService = new InstructorService();

        setTitle("Instructor Dashboard (ID: " + instructorId + ")");
        setSize(1540, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        // ===== MENU BAR =====
        JMenuBar mb = new JMenuBar();
        mb.setBackground(new Color(230, 230, 230));

        Font menuFont = new Font("SansSerif", Font.PLAIN, 16);

        JMenu mySections = new JMenu("Sections");
        mySections.setFont(menuFont);
        mb.add(mySections);

        myAssignedSection = new JMenuItem("View My Assigned Section");
        myAssignedSection.setFont(menuFont);
        myAssignedSection.addActionListener(this);
        mySections.add(myAssignedSection);

        JMenu gradesMenu = new JMenu("Grades");
        gradesMenu.setFont(menuFont);
        mb.add(gradesMenu);

        enterNewMarks = new JMenuItem("Enter New Marks");
        enterNewMarks.setFont(menuFont);
        enterNewMarks.addActionListener(this);
        gradesMenu.add(enterNewMarks);

        updateExistingMarks = new JMenuItem("Update Existing Marks");
        updateExistingMarks.setFont(menuFont);
        updateExistingMarks.addActionListener(this);
        gradesMenu.add(updateExistingMarks);

        computeFinalGrades = new JMenuItem("Compute Final Grades");
        computeFinalGrades.setFont(menuFont);
        computeFinalGrades.addActionListener(this);
        gradesMenu.add(computeFinalGrades);

        viewStats = new JMenuItem("View Class Stats");
        viewStats.setFont(menuFont);
        viewStats.addActionListener(this);
        gradesMenu.add(viewStats);

        JMenu tools = new JMenu("Tools");
        tools.setFont(menuFont);
        mb.add(tools);

        exportGradebook = new JMenuItem("Export Gradebook (CSV)");
        exportGradebook.setFont(menuFont);
        exportGradebook.addActionListener(this);
        tools.add(exportGradebook);

        importGradebook = new JMenuItem("Import Gradebook (CSV)");
        importGradebook.setFont(menuFont);
        importGradebook.addActionListener(this);
        tools.add(importGradebook);

        JMenu exit = new JMenu("Exit");
        exit.setFont(menuFont);
        mb.add(exit);

        changePassword = new JMenuItem("Change Password");
        changePassword.setFont(menuFont);
        changePassword.addActionListener(this);
        exit.add(changePassword);

        logout = new JMenuItem("Logout");
        logout.setFont(menuFont);
        logout.addActionListener(this);
        exit.add(logout);

        setJMenuBar(mb);

        // ===== CENTER PANEL =====
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Instructor Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 34));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(Box.createVerticalStrut(40));
        centerPanel.add(title);
        centerPanel.add(Box.createVerticalStrut(40));

        // Add center buttons
        centerPanel.add(createButton("My Assigned Section", myAssignedSection));
        centerPanel.add(createButton("Enter New Marks", enterNewMarks));
        centerPanel.add(createButton("Update Existing Marks", updateExistingMarks));
        centerPanel.add(createButton("Compute Final Grades", computeFinalGrades));
        centerPanel.add(createButton("View Class Stats", viewStats));
        centerPanel.add(createButton("Export Gradebook (CSV)", exportGradebook));
        centerPanel.add(createButton("Import Gradebook (CSV)", importGradebook));
        centerPanel.add(createButton("Change Password", changePassword));

        JButton logoutButton = createButton("Logout", logout);
        logoutButton.setBackground(new Color(180, 30, 30));
        logoutButton.setForeground(Color.WHITE);
        centerPanel.add(logoutButton);

        add(centerPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    // ===== Helper to create center UI buttons =====
    private JButton createButton(String text, JMenuItem linkedMenu) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 20));
        btn.setMaximumSize(new Dimension(350, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.addActionListener(e -> linkedMenu.doClick());
        centerSpacing(btn);
        return btn;
    }

    private void centerSpacing(JButton btn) {
        JPanel space = new JPanel();
        space.setBackground(Color.WHITE);
    }

    // ===== Actions =====
    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == logout) {
            setVisible(false);
            new Login();
        }
        else if (e.getSource() == myAssignedSection) {
            new ViewAssignedSections(instructorId).setVisible(true);
        }
        else if (e.getSource() == enterNewMarks) {
            new EnterMarks(instructorId).setVisible(true);
        }
        else if (e.getSource() == updateExistingMarks) {
            new UpdateMarks(instructorId).setVisible(true);
        }
        else if (e.getSource() == computeFinalGrades) {
            handleComputeFinalGrades();
        }
        else if (e.getSource() == viewStats) {
            new ViewSectionStats(instructorId).setVisible(true);
        }
        else if (e.getSource() == exportGradebook) {
            handleExportGradebook();
        }
        else if (e.getSource() == importGradebook) {
            handleImportGradebook();
        }
        else if (e.getSource() == changePassword) {
            new ChangePassword(instructorId).setVisible(true);
        }
    }

    // ===== Import =====
    private void handleImportGradebook() {
        String idStr = JOptionPane.showInputDialog(this, "Enter Section ID to import marks into:");
        if (idStr != null && !idStr.trim().isEmpty()) {
            try {
                int secId = Integer.parseInt(idStr.trim());
                JFileChooser fc = new JFileChooser();
                fc.setDialogTitle("Select CSV");

                if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                    File file = fc.getSelectedFile();
                    String result = instructorService.importGrades(file, secId, instructorId);
                    JOptionPane.showMessageDialog(this, result);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Section ID");
            }
        }
    }

    // ===== Compute grades =====
    private void handleComputeFinalGrades() {
        String idStr = JOptionPane.showInputDialog(this, "Enter Section ID to compute grades:");
        if (idStr != null && !idStr.trim().isEmpty()) {
            try {
                int secId = Integer.parseInt(idStr.trim());
                if (!instructorService.canAccessSection(secId, instructorId)) {
                    JOptionPane.showMessageDialog(this, "Access Denied.");
                    return;
                }
                String msg = instructorService.computeFinalGrades(secId);
                JOptionPane.showMessageDialog(this, msg);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Section ID");
            }
        }
    }

    // ===== Export =====
    private void handleExportGradebook() {
        String idStr = JOptionPane.showInputDialog(this, "Enter Section ID to export:");

        if (idStr != null && !idStr.trim().isEmpty()) {
            try {
                int secId = Integer.parseInt(idStr.trim());

                if (!instructorService.canAccessSection(secId, instructorId)) {
                    JOptionPane.showMessageDialog(this, "Access Denied.");
                    return;
                }

                List<String[]> data = instructorService.getGradebookData(secId);
                if (data.size() <= 1) {
                    JOptionPane.showMessageDialog(this, "No grades found.");
                    return;
                }

                JFileChooser fc = new JFileChooser();
                fc.setSelectedFile(new File("Gradebook_Section_" + secId + ".csv"));

                if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                    FileWriter writer = new FileWriter(fc.getSelectedFile());
                    for (String[] row : data) writer.write(String.join(",", row) + "\n");
                    writer.close();

                    JOptionPane.showMessageDialog(this, "Exported Successfully!");
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        new InstructorDashboard(1);
    }
}
