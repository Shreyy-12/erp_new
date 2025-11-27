package university.management.system.ui.instructor;

import university.management.system.domain.Marks;
import university.management.system.service.InstructorService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class UpdateMarks extends JFrame implements ActionListener {

    Choice choiceRollNo;
    JTextField tfSectionId, tfMid, tfEnd, tfQuiz;
    JButton update, cancel, load, loadStudentData;
    InstructorService service;
    int instructorId;

    public UpdateMarks(int instructorId) {
        this.instructorId = instructorId;
        this.service = new InstructorService();

        setTitle("Update Existing Marks");
        setSize(500, 450);
        setLocationRelativeTo(null);
        setLayout(null);

        // --- Section Selection ---
        JLabel lblSec = new JLabel("Enter Section ID:");
        lblSec.setBounds(50, 20, 120, 20);
        add(lblSec);

        tfSectionId = new JTextField();
        tfSectionId.setBounds(180, 20, 100, 20);
        add(tfSectionId);

        load = new JButton("Load Class");
        load.setBounds(300, 20, 100, 20);
        load.addActionListener(this);
        add(load);

        // --- Student Selection ---
        JLabel lblRoll = new JLabel("Select Student:");
        lblRoll.setBounds(50, 60, 120, 20);
        add(lblRoll);

        choiceRollNo = new Choice();
        choiceRollNo.setBounds(180, 60, 200, 20);
        add(choiceRollNo);

        loadStudentData = new JButton("Fetch Marks");
        loadStudentData.setBounds(390, 60, 110, 20); // Adjusted to fit
        loadStudentData.setFont(new Font("Arial", Font.PLAIN, 10));
        loadStudentData.addActionListener(this);
        add(loadStudentData);

        // --- Marks Fields ---
        addLabelAndField("Mid Sem (Max 100):", 100, tfMid = new JTextField());
        addLabelAndField("End Sem (Max 100):", 140, tfEnd = new JTextField());
        addLabelAndField("Quiz (Max 100):", 180, tfQuiz = new JTextField());

        // --- Buttons ---
        update = new JButton("Update");
        update.setBounds(70, 250, 100, 30);
        update.addActionListener(this);
        add(update);

        cancel = new JButton("Cancel");
        cancel.setBounds(220, 250, 100, 30);
        cancel.addActionListener(this);
        add(cancel);

        setVisible(true);
    }

    private void addLabelAndField(String text, int y, JTextField field) {
        JLabel lbl = new JLabel(text);
        lbl.setBounds(50, y, 150, 20);
        add(lbl);
        field.setBounds(200, y, 150, 20);
        add(field);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == load) {
            // Load Roll Numbers for Section
            try {
                int secId = Integer.parseInt(tfSectionId.getText());
                if (!service.canAccessSection(secId, instructorId)) {
                    JOptionPane.showMessageDialog(this, "Access Denied.");
                    return;
                }
                // This now returns strings like "15331983 - Dipanshu"
                java.util.List<String> students = service.getRollNosForSection(secId);
                choiceRollNo.removeAll();
                for (String s : students) choiceRollNo.add(s);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Section ID");
            }
        }
        else if (e.getSource() == loadStudentData) {
            // Load specific marks for selected student
            try {
                int secId = Integer.parseInt(tfSectionId.getText());

                String selected = choiceRollNo.getSelectedItem();
                if (selected != null) {
                    // --- FIX: Extract "1533..." from "1533... - Name" ---
                    String roll = selected.split(" - ")[0];
                    // ----------------------------------------------------

                    Marks m = service.getStudentMarks(roll, secId);
                    if (m != null) {
                        tfMid.setText(String.valueOf(m.getMidSem()));
                        tfEnd.setText(String.valueOf(m.getEndSem()));
                        tfQuiz.setText(String.valueOf(m.getQuiz()));
                    } else {
                        JOptionPane.showMessageDialog(this, "No existing marks found for this student.");
                        tfMid.setText("0"); tfEnd.setText("0"); tfQuiz.setText("0");
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        else if (e.getSource() == update) {
            try {
                int secId = Integer.parseInt(tfSectionId.getText());

                String selected = choiceRollNo.getSelectedItem();
                if (selected == null) return;

                // --- FIX: Extract "1533..." from "1533... - Name" ---
                String roll = selected.split(" - ")[0];
                // ----------------------------------------------------

                int mid = Integer.parseInt(tfMid.getText());
                int end = Integer.parseInt(tfEnd.getText());
                int quiz = Integer.parseInt(tfQuiz.getText());

                Marks m = new Marks(roll, secId, mid, end, quiz);

                // Pass instructorId for security check
                if (service.submitMarks(m, instructorId)) {
                    JOptionPane.showMessageDialog(this, "Marks Updated Successfully!");
                    setVisible(false);
                } else {
                    JOptionPane.showMessageDialog(this, "Update Failed. (Check Maintenance Mode or Access)");
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        } else {
            setVisible(false);
        }
    }
}