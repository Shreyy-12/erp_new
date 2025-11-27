package university.management.system.ui.admin;

import university.management.system.service.AdminService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class AddSection extends JFrame implements ActionListener {

    JComboBox<String> cbCourses, cbInstructors;
    JTextField tfRoom, tfTime, tfCapacity;
    JButton submit, cancel;
    AdminService adminService;

    public AddSection() {
        adminService = new AdminService();

        setTitle("Create New Section");
        setSize(500, 500);
        setLocationRelativeTo(null);

        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout(20, 20));

        // ---------- TOP HEADING ----------
        JLabel heading = new JLabel("Create New Section", SwingConstants.CENTER);
        heading.setFont(new Font("SansSerif", Font.BOLD, 26));
        heading.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        add(heading, BorderLayout.NORTH);

        // ---------- FORM PANEL ----------
        JPanel form = new JPanel();
        form.setLayout(new GridLayout(5, 2, 15, 20));
        form.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        form.setBackground(Color.WHITE);

        // 1. Course
        form.add(label("Select Course:"));
        cbCourses = new JComboBox<>();
        loadCourses();
        form.add(cbCourses);

        // 2. Instructor
        form.add(label("Assign Instructor:"));
        cbInstructors = new JComboBox<>();
        loadInstructors();
        form.add(cbInstructors);

        // 3. Room
        form.add(label("Room :"));
        tfRoom = new JTextField();
        form.add(tfRoom);

        // 4. Time
        form.add(label("Time (Mon 10AM):"));
        tfTime = new JTextField();
        form.add(tfTime);

        // 5. Capacity
        form.add(label("Capacity:"));
        tfCapacity = new JTextField("60");
        form.add(tfCapacity);

        add(form, BorderLayout.CENTER);

        // ---------- BUTTON PANEL ----------
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.WHITE);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 20, 40));
        btnPanel.setLayout(new GridLayout(1, 2, 20, 10));

        submit = new JButton("Create Section");
        submit.setBackground(Color.BLACK);
        submit.setForeground(Color.WHITE);
        submit.addActionListener(this);

        cancel = new JButton("Cancel");
        cancel.setBackground(Color.GRAY);
        cancel.setForeground(Color.WHITE);
        cancel.addActionListener(this);

        btnPanel.add(submit);
        btnPanel.add(cancel);

        add(btnPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JLabel label(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 17));
        return lbl;
    }

    // ---- DB load helpers ----
    private void loadCourses() {
        List<String> codes = adminService.getAllCourseCodes();
        for (String c : codes) cbCourses.addItem(c);
    }

    private void loadInstructors() {
        List<String> ids = adminService.getAllInstructorIds();
        for (String id : ids) cbInstructors.addItem(id);
    }

    @Override

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == submit) {
            try {
                String course = (String) cbCourses.getSelectedItem();
                String instr = (String) cbInstructors.getSelectedItem();
                String room = tfRoom.getText();
                String time = tfTime.getText();
                String capInput = tfCapacity.getText().trim();

                // ----------- VALIDATIONS -----------

                if (course == null || instr == null || room.isEmpty() || time.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all fields.");
                    return;
                }

                // Validate capacity is a number
                int cap;
                try {
                    cap = Integer.parseInt(capInput);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Capacity must be a number.");
                    return;
                }

                // Capacity >= 0
                if (cap < 0) {
                    JOptionPane.showMessageDialog(this, "Capacity cannot be negative.");
                    return;
                }

                // Capacity <= 1000
                if (cap > 1000) {
                    JOptionPane.showMessageDialog(this, "Capacity cannot exceed 1000.");
                    return;
                }

                // ----------- CREATE SECTION -----------

                boolean success = adminService.addSection(course, instr, room, time, cap);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Section Created Successfully!");
                    setVisible(false);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to create section.");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        } else {
            setVisible(false);
        }
    }

}
