package university.management.system.ui.admin;

import university.management.system.service.AdminService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class AddCourse extends JFrame implements ActionListener {

    JTextField tfCode, tfTitle;
    JComboBox<Integer> cbCredits;
    JButton submit, cancel;
    AdminService adminService;

    public AddCourse() {
        this.adminService = new AdminService();

        setLayout(null);
        setTitle("Add New Course");
        setSize(600, 400);
        setLocationRelativeTo(null);

        JLabel heading = new JLabel("New Course Details");
        heading.setBounds(180, 20, 300, 40);
        heading.setFont(new Font("serif", Font.BOLD, 25));
        add(heading);

        // Course Code
        JLabel lblCode = new JLabel("Course Code");
        lblCode.setBounds(50, 100, 150, 30);
        lblCode.setFont(new Font("serif", Font.BOLD, 20));
        add(lblCode);

        tfCode = new JTextField(); // e.g. "CSE101"
        tfCode.setBounds(220, 100, 250, 30);
        add(tfCode);

        // Course Title
        JLabel lblTitle = new JLabel("Course Title");
        lblTitle.setBounds(50, 150, 150, 30);
        lblTitle.setFont(new Font("serif", Font.BOLD, 20));
        add(lblTitle);

        tfTitle = new JTextField(); // e.g. "Introduction to Programming"
        tfTitle.setBounds(220, 150, 250, 30);
        add(tfTitle);

        // Credits
        JLabel lblCredits = new JLabel("Credits");
        lblCredits.setBounds(50, 200, 150, 30);
        lblCredits.setFont(new Font("serif", Font.BOLD, 20));
        add(lblCredits);

        Integer[] creditOpts = {1, 2, 3, 4, 5};
        cbCredits = new JComboBox<>(creditOpts);
        cbCredits.setSelectedItem(4); // Default to 4
        cbCredits.setBounds(220, 200, 100, 30);
        add(cbCredits);

        // Buttons
        submit = new JButton("Add Course");
        submit.setBounds(120, 300, 120, 30);
        submit.setBackground(Color.BLACK);
        submit.setForeground(Color.WHITE);
        submit.addActionListener(this);
        add(submit);

        cancel = new JButton("Cancel");
        cancel.setBounds(300, 300, 120, 30);
        cancel.setBackground(Color.BLACK);
        cancel.setForeground(Color.WHITE);
        cancel.addActionListener(this);
        add(cancel);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == submit) {
            String code = tfCode.getText().trim().toUpperCase();
            String title = tfTitle.getText().trim();
            int credits = (int) cbCredits.getSelectedItem();

            if(code.isEmpty() || title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.");
                return;
            }

            try {
                boolean success = adminService.addCourse(code, title, credits);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Course '" + code + "' Added Successfully!");
                    setVisible(false);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add course.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        } else {
            setVisible(false);
        }
    }
}