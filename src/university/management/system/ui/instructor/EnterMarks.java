package university.management.system.ui.instructor;

import university.management.system.domain.Marks;
import university.management.system.service.InstructorService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class EnterMarks extends JFrame implements ActionListener {

    Choice choiceRollNo;
    JTextField tfSectionId, tfMid, tfEnd, tfQuiz;
    JButton submit, cancel, load;
    InstructorService service;
    int instructorId;

    public EnterMarks(int instructorId) {
        this.instructorId = instructorId;
        this.service = new InstructorService();

        setTitle("Enter Marks");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel lblSec = new JLabel("Enter Section ID:");
        lblSec.setBounds(50, 20, 120, 20);
        add(lblSec);

        tfSectionId = new JTextField();
        tfSectionId.setBounds(180, 20, 100, 20);
        add(tfSectionId);

        load = new JButton("Load");
        load.setBounds(300, 20, 80, 20);
        load.addActionListener(this);
        add(load);

        JLabel lblRoll = new JLabel("Select Student:");
        lblRoll.setBounds(50, 60, 120, 20);
        add(lblRoll);

        choiceRollNo = new Choice();
        choiceRollNo.setBounds(180, 60, 200, 20);
        add(choiceRollNo);

        addLabelAndField("Mid Sem (Max 100):", 100, tfMid = new JTextField());
        addLabelAndField("End Sem (Max 100):", 140, tfEnd = new JTextField());
        addLabelAndField("Quiz (Max 100):", 180, tfQuiz = new JTextField());

        submit = new JButton("Submit");
        submit.setBounds(70, 250, 100, 30);
        submit.addActionListener(this);
        add(submit);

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
            try {
                int secId = Integer.parseInt(tfSectionId.getText());
                if (!service.canAccessSection(secId, instructorId)) {
                    JOptionPane.showMessageDialog(this, "Access Denied: You do not teach this section.");
                    return;
                }
                // Now returns "ID - Name" format
                List<String> students = service.getRollNosForSection(secId);
                choiceRollNo.removeAll();
                if(students.isEmpty()) JOptionPane.showMessageDialog(this, "No students enrolled.");
                for (String s : students) choiceRollNo.add(s);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid ID");
            }
        } else if (e.getSource() == submit) {
            try {
                int secId = Integer.parseInt(tfSectionId.getText());

                String selected = choiceRollNo.getSelectedItem();
                if (selected == null) return;

                // --- FIX: Extract just the Roll Number "1533..." from "1533... - Name" ---
                String roll = selected.split(" - ")[0];
                // -------------------------------------------------------------------------

                int mid = tfMid.getText().isEmpty() ? 0 : Integer.parseInt(tfMid.getText());
                int end = tfEnd.getText().isEmpty() ? 0 : Integer.parseInt(tfEnd.getText());
                int quiz = tfQuiz.getText().isEmpty() ? 0 : Integer.parseInt(tfQuiz.getText());

                Marks m = new Marks(roll, secId, mid, end, quiz);

                // Pass instructorId for security check
                if (service.submitMarks(m, instructorId)) {
                    JOptionPane.showMessageDialog(this, "Marks Saved!");
                    setVisible(false);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to save. (Check Maintenance Mode or Access)");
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