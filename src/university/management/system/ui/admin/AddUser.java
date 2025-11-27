package university.management.system.ui.admin;

import university.management.system.service.AdminService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class AddUser extends JFrame implements ActionListener {

    // Fields we need
    JTextField tfUsername, tfName;
    JPasswordField tfPassword;
    JLabel lblId, lblRollEmp, lblCourseLabel, lblDeptLabel;
    JComboBox<String> cbRole, cbCourse, cbDepartment;
    JButton submit, cancel;

    AdminService adminService;
    Random ran = new Random();
    long randomId = Math.abs((ran.nextLong() % 9000L) + 1000L);

    public AddUser() {
        adminService = new AdminService();

        setTitle("Add New User");
        setSize(600, 550);
        setLocationRelativeTo(null);
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);

        JLabel heading = new JLabel("New User Details");
        heading.setBounds(180, 20, 300, 40);
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        add(heading);

        // ROLE
        JLabel lblRole = new JLabel("Role");
        lblRole.setBounds(50, 90, 100, 25);
        lblRole.setFont(new Font("SansSerif", Font.PLAIN, 18));
        add(lblRole);

        String[] roles = {"Student", "Instructor", "Admin"};
        cbRole = new JComboBox<>(roles);
        cbRole.setBounds(200, 90, 200, 30);
        cbRole.addActionListener(e -> updateFormForRole());
        add(cbRole);

        // ID LABEL
        lblRollEmp = new JLabel("Roll Number");
        lblRollEmp.setBounds(50, 140, 150, 25);
        lblRollEmp.setFont(new Font("SansSerif", Font.PLAIN, 18));
        add(lblRollEmp);

        lblId = new JLabel("1533" + randomId);
        lblId.setBounds(200, 140, 250, 25);
        lblId.setFont(new Font("SansSerif", Font.PLAIN, 18));
        add(lblId);

        // USERNAME
        JLabel lblUser = new JLabel("Username");
        lblUser.setBounds(50, 190, 150, 25);
        lblUser.setFont(new Font("SansSerif", Font.PLAIN, 18));
        add(lblUser);

        tfUsername = new JTextField();
        tfUsername.setBounds(200, 190, 200, 30);
        add(tfUsername);

        // PASSWORD
        JLabel lblPass = new JLabel("Password");
        lblPass.setBounds(50, 240, 150, 25);
        lblPass.setFont(new Font("SansSerif", Font.PLAIN, 18));
        add(lblPass);

        tfPassword = new JPasswordField();
        tfPassword.setBounds(200, 240, 200, 30);
        add(tfPassword);

        // NAME
        JLabel lblName = new JLabel("Name");
        lblName.setBounds(50, 290, 150, 25);
        lblName.setFont(new Font("SansSerif", Font.PLAIN, 18));
        add(lblName);

        tfName = new JTextField();
        tfName.setBounds(200, 290, 200, 30);
        add(tfName);

        // STUDENT PROGRAM FIELD
        lblCourseLabel = new JLabel("Program");
        lblCourseLabel.setBounds(50, 340, 150, 25);
        lblCourseLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        add(lblCourseLabel);

        String[] courses = {"B.Tech", "BBA", "BCA", "BSc", "MSc", "MBA", "MCA"};
        cbCourse = new JComboBox<>(courses);
        cbCourse.setBounds(200, 340, 200, 30);
        add(cbCourse);

        // INSTRUCTOR DEPARTMENT FIELD (NEW)
        lblDeptLabel = new JLabel("Department");
        lblDeptLabel.setBounds(50, 340, 150, 25);
        lblDeptLabel.setFont(new Font("SansSerif", Font.PLAIN, 18));
        lblDeptLabel.setVisible(false);
        add(lblDeptLabel);

        String[] departments = {"Computer Science", "Electronics", "General"};
        cbDepartment = new JComboBox<>(departments);
        cbDepartment.setBounds(200, 340, 200, 30);
        cbDepartment.setVisible(false);
        add(cbDepartment);

        // BUTTONS
        submit = new JButton("Submit");
        submit.setBounds(120, 420, 120, 35);
        submit.setBackground(Color.BLACK);
        submit.setForeground(Color.WHITE);
        submit.addActionListener(this);
        add(submit);

        cancel = new JButton("Cancel");
        cancel.setBounds(300, 420, 120, 35);
        cancel.setBackground(Color.BLACK);
        cancel.setForeground(Color.WHITE);
        cancel.addActionListener(this);
        add(cancel);

        updateFormForRole();
        setVisible(true);
    }

    private void updateFormForRole() {
        String role = (String) cbRole.getSelectedItem();

        if ("Student".equals(role)) {
            // Student UI (UNCHANGED — DO NOT TOUCH)
            lblRollEmp.setText("Roll Number");
            lblId.setText("1533" + randomId);

            lblCourseLabel.setVisible(true);
            cbCourse.setVisible(true);

            lblDeptLabel.setVisible(false);
            cbDepartment.setVisible(false);
        }

        else if ("Instructor".equals(role)) {
            lblRollEmp.setText("Employee ID");
            lblId.setText("Auto");

            // hide student fields
            lblCourseLabel.setVisible(false);
            cbCourse.setVisible(false);

            // show department fields
            lblDeptLabel.setVisible(true);
            cbDepartment.setVisible(true);
        }

        else if ("Admin".equals(role)) {
            lblRollEmp.setText("Admin ID");
            lblId.setText("Auto");

            lblCourseLabel.setVisible(false);
            cbCourse.setVisible(false);

            lblDeptLabel.setVisible(false);
            cbDepartment.setVisible(false);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == submit) {

            String role = (String) cbRole.getSelectedItem();
            String username = tfUsername.getText();
            String password = new String(tfPassword.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Username and Password required");
                return;
            }

            boolean success = false;

            try {
                if ("Student".equals(role)) {
                    // STUDENT — EXACTLY SAME (DO NOT TOUCH)
                    String roll = lblId.getText();
                    String name = tfName.getText();
                    String program = (String) cbCourse.getSelectedItem();

                    success = adminService.addStudent(username, password, roll, name, program, 1);
                }

                else if ("Instructor".equals(role)) {
                    // FIXED — NOW ACTUALLY USE DEPARTMENT
                    String name = tfName.getText();
                    String dept = (String) cbDepartment.getSelectedItem();

                    success = adminService.addInstructor(username, password, name, dept);
                }

                else if ("Admin".equals(role)) {
                    success = adminService.addAdmin(username, password);
                }

                if (success) {
                    JOptionPane.showMessageDialog(this, role + " Added Successfully!");
                    setVisible(false);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add user.");
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }

        if (e.getSource() == cancel) {
            setVisible(false);
        }
    }
}
