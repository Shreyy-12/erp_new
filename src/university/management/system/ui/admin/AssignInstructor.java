package university.management.system.ui.admin;

import university.management.system.service.AdminService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class AssignInstructor extends JFrame implements ActionListener {

    JComboBox<String> cbSections, cbInstructors;
    JButton submit, cancel;
    AdminService adminService;

    public AssignInstructor() {
        this.adminService = new AdminService();

        setLayout(null);
        setTitle("Assign Instructor");
        setSize(500, 350);
        setLocationRelativeTo(null);

        JLabel heading = new JLabel("Update Section Instructor");
        heading.setBounds(100, 20, 350, 30);
        heading.setFont(new Font("serif", Font.BOLD, 22));
        add(heading);

        // 1. Select Section
        JLabel lblSection = new JLabel("Select Section:");
        lblSection.setBounds(50, 80, 150, 30);
        lblSection.setFont(new Font("serif", Font.BOLD, 16));
        add(lblSection);

        cbSections = new JComboBox<>();
        loadSections(); // Load data
        cbSections.setBounds(200, 80, 200, 30);
        add(cbSections);

        // 2. Select Instructor
        JLabel lblInstr = new JLabel("New Instructor:");
        lblInstr.setBounds(50, 140, 150, 30);
        lblInstr.setFont(new Font("serif", Font.BOLD, 16));
        add(lblInstr);

        cbInstructors = new JComboBox<>();
        loadInstructors(); // Load data
        cbInstructors.setBounds(200, 140, 200, 30);
        add(cbInstructors);

        // Buttons
        submit = new JButton("Assign");
        submit.setBounds(100, 220, 120, 30);
        submit.setBackground(Color.BLACK);
        submit.setForeground(Color.WHITE);
        submit.addActionListener(this);
        add(submit);

        cancel = new JButton("Cancel");
        cancel.setBounds(260, 220, 120, 30);
        cancel.setBackground(Color.BLACK);
        cancel.setForeground(Color.WHITE);
        cancel.addActionListener(this);
        add(cancel);

        setVisible(true);
    }

    private void loadSections() {
        List<String> sections = adminService.getAllSectionIds();
        for (String s : sections) cbSections.addItem(s);
    }

    private void loadInstructors() {
        List<String> instrs = adminService.getAllInstructorIds();
        for (String i : instrs) cbInstructors.addItem(i);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == submit) {
            try {
                String sec = (String) cbSections.getSelectedItem();
                String instr = (String) cbInstructors.getSelectedItem();

                if (sec == null || instr == null) return;

                boolean success = adminService.assignInstructorToSection(sec, instr);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Instructor Assigned Successfully!");
                    setVisible(false);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        } else {
            setVisible(false);
        }
    }
}