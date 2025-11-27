package university.management.system.ui.instructor;

import university.management.system.service.InstructorService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ViewSectionStats extends JFrame implements ActionListener {

    JTextField tfSectionId;
    JButton load;
    JLabel lblMid, lblEnd, lblQuiz, lblFinal;
    InstructorService service;
    int instructorId;

    public ViewSectionStats(int instructorId) {
        this.instructorId = instructorId;
        this.service = new InstructorService();

        setTitle("Class Statistics");
        setSize(400, 350);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel heading = new JLabel("View Class Averages");
        heading.setBounds(80, 20, 250, 30);
        heading.setFont(new Font("serif", Font.BOLD, 20));
        add(heading);

        JLabel lblSec = new JLabel("Enter Section ID:");
        lblSec.setBounds(40, 70, 120, 25);
        add(lblSec);

        tfSectionId = new JTextField();
        tfSectionId.setBounds(160, 70, 80, 25);
        add(tfSectionId);

        load = new JButton("Show Stats");
        load.setBounds(250, 70, 100, 25);
        load.addActionListener(this);
        add(load);

        // --- Results Area ---
        lblMid = addResultLabel("Average Mid-Sem:", 120);
        lblEnd = addResultLabel("Average End-Sem:", 160);
        lblQuiz = addResultLabel("Average Quiz:", 200);
        lblFinal = addResultLabel("Average Final Score:", 240);

        setVisible(true);
    }

    private JLabel addResultLabel(String title, int y) {
        JLabel lblTitle = new JLabel(title);
        lblTitle.setBounds(40, y, 150, 25);
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 14));
        add(lblTitle);

        JLabel lblValue = new JLabel("-");
        lblValue.setBounds(200, y, 100, 25);
        lblValue.setFont(new Font("Tahoma", Font.PLAIN, 14));
        add(lblValue);
        return lblValue;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == load) {
            try {
                int secId = Integer.parseInt(tfSectionId.getText());

                // 1. Security Check
                if (!service.canAccessSection(secId, instructorId)) {
                    JOptionPane.showMessageDialog(this, "Access Denied: Not your section.");
                    return;
                }

                // 2. Get Stats
                double[] stats = service.getSectionStats(secId);

                // 3. Update UI (Formatted to 1 decimal place)
                lblMid.setText(String.format("%.1f", stats[0]));
                lblEnd.setText(String.format("%.1f", stats[1]));
                lblQuiz.setText(String.format("%.1f", stats[2]));
                lblFinal.setText(String.format("%.1f", stats[3]));

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Section ID or Error fetching data.");
            }
        }
    }
}