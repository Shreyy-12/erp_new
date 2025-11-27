package university.management.system.ui.auth;

import university.management.system.ui.admin.AdminDashboard;
import university.management.system.ui.instructor.InstructorDashboard;
import university.management.system.ui.student.StudentDashboard;
import university.management.system.auth.AuthService;
import university.management.system.auth.UserSession;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Arrays;

public class Login extends JFrame implements ActionListener {

    JTextField textFieldname;
    JPasswordField passwordField;
    JButton login, back;

    public Login() {

        // ---- WINDOW SETTINGS ----
        setTitle("Login");
        setSize(380, 230);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);

        Font labelFont = new Font("SansSerif", Font.PLAIN, 14);

        // ---- USERNAME LABEL ----
        JLabel labelName = new JLabel("Username:");
        labelName.setFont(labelFont);
        labelName.setBounds(30, 20, 100, 25);
        add(labelName);

        textFieldname = new JTextField();
        textFieldname.setBounds(130, 20, 200, 25);
        add(textFieldname);

        // ---- PASSWORD LABEL ----
        JLabel labelpass = new JLabel("Password:");
        labelpass.setFont(labelFont);
        labelpass.setBounds(30, 65, 100, 25);
        add(labelpass);

        passwordField = new JPasswordField();
        passwordField.setBounds(130, 65, 200, 25);
        add(passwordField);

        // ---- LOGIN BUTTON ----
        login = new JButton("Login");
        login.setBounds(30, 120, 135, 30);
        login.setBackground(new Color(60, 63, 65));
        login.setForeground(Color.WHITE);
        login.addActionListener(this);
        add(login);

        // ---- BACK BUTTON ----
        back = new JButton("Back");
        back.setBounds(195, 120, 135, 30);
        back.setBackground(new Color(90, 90, 90));
        back.setForeground(Color.WHITE);
        back.addActionListener(this);
        add(back);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == login) {
            String username = textFieldname.getText();
            char[] passwordChars = passwordField.getPassword();
            String password = new String(passwordChars);

            AuthService authService = new AuthService();

            try {
                UserSession session = authService.login(username, password);
                String role = session.getRole();
                int userId = session.getUserId();

                if (role.equals("Admin")) {
                    new AdminDashboard(userId).setVisible(true);
                    setVisible(false);
                } else if (role.equals("Student")) {
                    new StudentDashboard(userId).setVisible(true);
                    setVisible(false);
                } else if (role.equals("Instructor")) {
                    new InstructorDashboard(userId).setVisible(true);
                    setVisible(false);
                } else {
                    JOptionPane.showMessageDialog(this, "Unknown role: " + role);
                }
            } catch (Exception loginError) {
                JOptionPane.showMessageDialog(this, loginError.getMessage());
            } finally {
                Arrays.fill(passwordChars, ' ');
            }

        } else if (e.getSource() == back) {
            setVisible(false);
        }
    }

    public static void main(String[] args) {
        new Login().setVisible(true);
    }
}
