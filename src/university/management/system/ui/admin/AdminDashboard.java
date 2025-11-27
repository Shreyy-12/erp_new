package university.management.system.ui.admin;

import university.management.system.ui.auth.ChangePassword;
import university.management.system.ui.auth.Login;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AdminDashboard extends JFrame implements ActionListener {

    private JMenuItem addUser;
    private JMenuItem newCourse;
    private JMenuItem newSection;
    private JMenuItem assignInstructor;
    private JMenuItem maintenanceMode;
    private JMenuItem backupDb;
    private JMenuItem restoreDb;
    private JMenuItem changePassword;
    private JMenuItem logout;

    private int adminId;

    private static String mysqlBinLocation = null;

    public AdminDashboard(int adminId) {
        this.adminId = adminId;

        setTitle("Admin Dashboard (ID: " + adminId + ")");
        setSize(1540, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        getContentPane().setBackground(Color.WHITE);

        // ========================= MENU BAR =========================
        JMenuBar mb = new JMenuBar();
        Font menuFont = new Font("SansSerif", Font.PLAIN, 16);

        JMenu userMenu = new JMenu("User Management");
        userMenu.setFont(menuFont);
        mb.add(userMenu);

        addUser = new JMenuItem("Add New User");
        addUser.addActionListener(this);
        userMenu.add(addUser);

        JMenu academics = new JMenu("Academics");
        academics.setFont(menuFont);
        mb.add(academics);

        newCourse = new JMenuItem("Create New Course");
        newCourse.addActionListener(this);
        academics.add(newCourse);

        newSection = new JMenuItem("Create New Section");
        newSection.addActionListener(this);
        academics.add(newSection);

        assignInstructor = new JMenuItem("Assign Instructor To Section");
        assignInstructor.addActionListener(this);
        academics.add(assignInstructor);

        JMenu system = new JMenu("System");
        system.setFont(menuFont);
        mb.add(system);

        maintenanceMode = new JMenuItem("Toggle Maintenance Mode");
        maintenanceMode.addActionListener(this);
        system.add(maintenanceMode);

        backupDb = new JMenuItem("Backup Database");
        backupDb.addActionListener(this);
        system.add(backupDb);

        restoreDb = new JMenuItem("Restore Database");
        restoreDb.addActionListener(this);
        system.add(restoreDb);

        JMenu exit = new JMenu("Exit");
        exit.setFont(menuFont);
        mb.add(exit);

        changePassword = new JMenuItem("Change Password");
        changePassword.addActionListener(this);
        exit.add(changePassword);

        logout = new JMenuItem("Logout");
        logout.addActionListener(this);
        exit.add(logout);

        setJMenuBar(mb);

        // ========================= CENTER UI =========================
        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Admin Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 34));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(Box.createVerticalStrut(40));
        centerPanel.add(title);
        centerPanel.add(Box.createVerticalStrut(40));

        centerPanel.add(createCenterButton("Add New User", addUser));
        centerPanel.add(createCenterButton("Create New Course", newCourse));
        centerPanel.add(createCenterButton("Create New Section", newSection));
        centerPanel.add(createCenterButton("Assign Instructor", assignInstructor));
        centerPanel.add(createCenterButton("Toggle Maintenance Mode", maintenanceMode));
        centerPanel.add(createCenterButton("Backup Database", backupDb));
        centerPanel.add(createCenterButton("Restore Database", restoreDb));
        centerPanel.add(createCenterButton("Change Password", changePassword));

        JButton logoutBtn = createCenterButton("Logout", logout);
        logoutBtn.setBackground(new Color(180, 30, 30));
        logoutBtn.setForeground(Color.WHITE);
        centerPanel.add(logoutBtn);

        add(centerPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    // ========================== CENTER BUTTON HELPER ==========================
    private JButton createCenterButton(String text, JMenuItem linkedMenu) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 20));
        btn.setMaximumSize(new Dimension(350, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        btn.addActionListener(e -> linkedMenu.doClick());

        centerPanelSpacing();
        return btn;
    }

    private void centerPanelSpacing() {
        JPanel space = new JPanel();
        space.setMaximumSize(new Dimension(0, 10));
        space.setBackground(Color.WHITE);
    }

    // ========================== ACTION HANDLING ==========================
    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == logout) {
            setVisible(false);
            new Login();
        }

        else if (e.getSource() == addUser) {
            new AddUser().setVisible(true);
        }

        else if (e.getSource() == newCourse) {
            new AddCourse().setVisible(true);
        }

        else if (e.getSource() == newSection) {
            new AddSection().setVisible(true);
        }

        else if (e.getSource() == assignInstructor) {
            new AssignInstructor().setVisible(true);
        }

        else if (e.getSource() == maintenanceMode) {
            university.management.system.service.AdminService svc =
                    new university.management.system.service.AdminService();

            boolean currentStatus = svc.isMaintenanceModeOn();
            String msg = currentStatus ? "ON" : "OFF";

            int choice = JOptionPane.showConfirmDialog(this,
                    "Maintenance Mode is currently: " + msg +
                            "\nToggle it?", "System", JOptionPane.YES_NO_OPTION);

            if (choice == JOptionPane.YES_OPTION) {
                try {
                    boolean newState = !currentStatus;
                    svc.setMaintenanceMode(newState);
                    JOptionPane.showMessageDialog(this,
                            "Maintenance Mode is now: " +
                                    (newState ? "ENABLED" : "DISABLED"));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage());
                }
            }
        }

        else if (e.getSource() == backupDb) {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Save Backup");
            fc.setSelectedFile(new java.io.File("backup.sql"));

            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                java.io.File file = fc.getSelectedFile();

                university.management.system.service.AdminService svc =
                        new university.management.system.service.AdminService();

                boolean success = svc.backupDatabase(file.getAbsolutePath(), mysqlBinLocation);

                if (!success) {
                    int ask = JOptionPane.showConfirmDialog(this,
                            "Backup tool not found.\nLocate MySQL bin folder?",
                            "Locate Bin", JOptionPane.YES_NO_OPTION);

                    if (ask == JOptionPane.YES_OPTION) {
                        JFileChooser binChooser = new JFileChooser();
                        binChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

                        if (binChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                            mysqlBinLocation = binChooser.getSelectedFile().getAbsolutePath();
                            success = svc.backupDatabase(file.getAbsolutePath(), mysqlBinLocation);
                        }
                    }
                }

                JOptionPane.showMessageDialog(this,
                        success ? "Backup Successful!" : "Backup Failed.");
            }
        }

        else if (e.getSource() == restoreDb) {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Select Backup File");

            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                java.io.File file = fc.getSelectedFile();

                university.management.system.service.AdminService svc =
                        new university.management.system.service.AdminService();

                boolean success = svc.restoreDatabase(file.getAbsolutePath(), mysqlBinLocation);

                if (!success) {
                    int ask = JOptionPane.showConfirmDialog(this,
                            "Restore tool not found.\nLocate MySQL bin folder?",
                            "Locate Bin", JOptionPane.YES_NO_OPTION);

                    if (ask == JOptionPane.YES_OPTION) {
                        JFileChooser binChooser = new JFileChooser();
                        binChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

                        if (binChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                            mysqlBinLocation = binChooser.getSelectedFile().getAbsolutePath();
                            success = svc.restoreDatabase(file.getAbsolutePath(), mysqlBinLocation);
                        }
                    }
                }

                JOptionPane.showMessageDialog(this,
                        success ? "Restore Successful!" : "Restore Failed.");
            }
        }

        else if (e.getSource() == changePassword) {
            new ChangePassword(adminId).setVisible(true);
        }
    }

    public static void main(String[] args) {
        new AdminDashboard(1);
    }
}
