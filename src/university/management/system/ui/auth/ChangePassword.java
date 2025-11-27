package university.management.system.ui.auth;

import university.management.system.auth.AuthService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ChangePassword extends JFrame implements ActionListener {

    JPasswordField tfOld, tfNew, tfConfirm;
    JButton submit, cancel;
    int userId;

    public ChangePassword(int userId) {
        this.userId = userId;

        setTitle("Change Password");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel heading = new JLabel("Change Password");
        heading.setBounds(110, 20, 200, 30);
        heading.setFont(new Font("Tahoma", Font.BOLD, 18));
        add(heading);

        // Old Password
        addLabel("Old Password:", 70);
        tfOld = new JPasswordField();
        tfOld.setBounds(180, 70, 150, 25);
        add(tfOld);

        // New Password
        addLabel("New Password:", 110);
        tfNew = new JPasswordField();
        tfNew.setBounds(180, 110, 150, 25);
        add(tfNew);

        // Confirm Password
        addLabel("Confirm New:", 150);
        tfConfirm = new JPasswordField();
        tfConfirm.setBounds(180, 150, 150, 25);
        add(tfConfirm);

        submit = new JButton("Change");
        submit.setBounds(80, 210, 100, 30);
        submit.setBackground(Color.BLACK);
        submit.setForeground(Color.WHITE);
        submit.addActionListener(this);
        add(submit);

        cancel = new JButton("Cancel");
        cancel.setBounds(210, 210, 100, 30);
        cancel.setBackground(Color.BLACK);
        cancel.setForeground(Color.WHITE);
        cancel.addActionListener(this);
        add(cancel);

        setVisible(true);
    }

    private void addLabel(String text, int y) {
        JLabel lbl = new JLabel(text);
        lbl.setBounds(40, y, 120, 25);
        lbl.setFont(new Font("Tahoma", Font.PLAIN, 14));
        add(lbl);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == submit) {
            String oldPass = new String(tfOld.getPassword());
            String newPass = new String(tfNew.getPassword());
            String confirmPass = new String(tfConfirm.getPassword());

            if (newPass.isEmpty() || oldPass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fields cannot be empty.");
                return;
            }

            if (!newPass.equals(confirmPass)) {
                JOptionPane.showMessageDialog(this, "New passwords do not match.");
                return;
            }

            try {
                AuthService auth = new AuthService();
                boolean success = auth.changePassword(userId, oldPass, newPass);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Password Changed Successfully!");
                    setVisible(false);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to change password.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }

        } else {
            setVisible(false);
        }
    }
}