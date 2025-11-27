package university.management.system.ui.student;

import university.management.system.service.StudentService;
import university.management.system.ui.auth.ChangePassword;
import university.management.system.ui.auth.Login;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileWriter;
import java.util.List;

public class StudentDashboard extends JFrame implements ActionListener {

    private JMenuItem browCourseCatalog;
    private JMenuItem regSection;
    private JMenuItem dropSection;
    private JMenuItem viewTimetable;
    private JMenuItem viewGrade;
    private JMenuItem downloadTranscript;
    private JMenuItem logout;
    private JMenuItem changePassword;

    private JTextArea notificationArea;
    private JScrollPane scrollPane;
    private JButton btnNotifications;

    private int studentId;

    public StudentDashboard(int studentId) {
        this.studentId = studentId;

        setTitle("Student Dashboard (ID: " + studentId + ")");
        setSize(1540, 850);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        getContentPane().setBackground(Color.WHITE);

        // ================== MAINTENANCE MODE ==================
        StudentService svc = new StudentService();
        boolean isMaintenance = false;
        try {
            isMaintenance = svc.isMaintenanceModeOn();
        } catch (Exception ignored) {}

        if (isMaintenance) {
            JLabel banner = new JLabel("⚠️ SYSTEM MAINTENANCE MODE IS ON - READ ONLY ACCESS ⚠️", SwingConstants.CENTER);
            banner.setOpaque(true);
            banner.setBackground(Color.RED);
            banner.setForeground(Color.WHITE);
            banner.setFont(new Font("SansSerif", Font.BOLD, 18));
            banner.setPreferredSize(new Dimension(1540, 40));
            add(banner, BorderLayout.NORTH);
        }

        // ================== NOTIFICATIONS ==================
        btnNotifications = new JButton("🔔 Notifications");
        btnNotifications.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnNotifications.setBackground(new Color(0, 102, 204));
        btnNotifications.setForeground(Color.WHITE);
        btnNotifications.setFocusPainted(false);

        btnNotifications.addActionListener(e -> toggleNotifications());

        notificationArea = new JTextArea();
        notificationArea.setEditable(false);
        notificationArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        notificationArea.append("--- Notification Log ---\n");

        scrollPane = new JScrollPane(notificationArea);
        scrollPane.setPreferredSize(new Dimension(300, 300));
        scrollPane.setVisible(false);

        JPanel notificationPanel = new JPanel(new BorderLayout());
        notificationPanel.add(btnNotifications, BorderLayout.NORTH);
        notificationPanel.add(scrollPane, BorderLayout.CENTER);

        add(notificationPanel, BorderLayout.EAST);

        // ================== MENU BAR ==================
        JMenuBar mb = new JMenuBar();
        Font menuFont = new Font("SansSerif", Font.PLAIN, 16);

        JMenu academ = new JMenu("Academics");
        academ.setFont(menuFont);
        mb.add(academ);

        browCourseCatalog = new JMenuItem("Browse Course Catalog");
        browCourseCatalog.addActionListener(this);
        academ.add(browCourseCatalog);

        regSection = new JMenuItem("Register for a Section");
        regSection.addActionListener(this);
        academ.add(regSection);

        dropSection = new JMenuItem("Drop a Section");
        dropSection.addActionListener(this);
        academ.add(dropSection);

        JMenu records = new JMenu("My Records");
        records.setFont(menuFont);
        mb.add(records);

        viewTimetable = new JMenuItem("View My Timetable");
        viewTimetable.addActionListener(this);
        records.add(viewTimetable);

        viewGrade = new JMenuItem("View My Grades");
        viewGrade.addActionListener(this);
        records.add(viewGrade);

        downloadTranscript = new JMenuItem("Download Transcript");
        downloadTranscript.addActionListener(this);
        records.add(downloadTranscript);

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

        // ================== CENTER PANEL BUTTONS ==================
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Student Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 34));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerPanel.add(Box.createVerticalStrut(40));
        centerPanel.add(title);
        centerPanel.add(Box.createVerticalStrut(40));

        centerPanel.add(createCenterButton("Browse Course Catalog", browCourseCatalog));
        centerPanel.add(createCenterButton("Register for a Section", regSection));
        centerPanel.add(createCenterButton("Drop a Section", dropSection));
        centerPanel.add(createCenterButton("View My Timetable", viewTimetable));
        centerPanel.add(createCenterButton("View My Grades", viewGrade));
        centerPanel.add(createCenterButton("Download Transcript", downloadTranscript));
        centerPanel.add(createCenterButton("Change Password", changePassword));

        JButton logoutBtn = createCenterButton("Logout", logout);
        logoutBtn.setBackground(new Color(180, 30, 30));
        logoutBtn.setForeground(Color.WHITE);
        centerPanel.add(logoutBtn);

        add(centerPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    // ================== HELPER FOR CENTER BUTTON ==================
    private JButton createCenterButton(String text, JMenuItem linkedMenuItem) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 20));
        btn.setMaximumSize(new Dimension(350, 45));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        btn.addActionListener(e -> linkedMenuItem.doClick()); // trigger menu action

        centerSpacing(btn);
        return btn;
    }

    private void centerSpacing(JButton btn) {
        // Optional spacing
        JPanel spacer = new JPanel();
        spacer.setMaximumSize(new Dimension(0, 12));
        spacer.setBackground(Color.WHITE);
    }

    // ================== NOTIFICATION CONTROL ==================
    private void toggleNotifications() {
        boolean visible = scrollPane.isVisible();
        scrollPane.setVisible(!visible);

        btnNotifications.setText(visible ? "🔔 Notifications" : "Hide Log");
        btnNotifications.setBackground(visible ? new Color(0, 102, 204) : Color.RED);
    }

    private void addNotification(String message) {
        String time = java.time.LocalTime.now().toString().substring(0, 5);
        notificationArea.append("[" + time + "] " + message + "\n");
    }

    // ================== ACTION HANDLER ==================
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == logout) {
            setVisible(false);
            new Login();
        }
        else if (e.getSource() == browCourseCatalog) {
            addNotification("Browsed Course Catalog");
            new ViewCourseCatalog(studentId, false).setVisible(true);
        }
        else if (e.getSource() == regSection) {
            addNotification("Register for Section");
            new ViewCourseCatalog(studentId, true).setVisible(true);
        }
        else if (e.getSource() == dropSection) {
            addNotification("Drop Section");
            new ViewMyEnrollments(studentId).setVisible(true);
        }
        else if (e.getSource() == viewTimetable) {
            addNotification("Viewed Timetable");
            new ViewMyTimetable(studentId).setVisible(true);
        }
        else if (e.getSource() == viewGrade) {
            addNotification("Viewed Grades");
            new ViewMyGrades(studentId).setVisible(true);
        }
        else if (e.getSource() == downloadTranscript) {
            addNotification("Downloaded Transcript");
            downloadTranscriptCSV();
        }
        else if (e.getSource() == changePassword) {
            addNotification("Opened Change Password");
            new ChangePassword(studentId).setVisible(true);
        }
    }

    // ================== DOWNLOAD TRANSCRIPT ==================
    private void downloadTranscriptCSV() {
        StudentService service = new StudentService();

        try {
            List<StudentService.GradeRow> grades = service.getMyGrades(studentId);

            if (grades.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No grades available.");
                return;
            }

            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("Transcript_" + studentId + ".csv"));

            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                FileWriter writer = new FileWriter(chooser.getSelectedFile());
                writer.append("Course Code,Course Title,Assessment,Score,Max Score\n");

                for (StudentService.GradeRow g : grades) {
                    writer.append(g.getCourseCode()).append(",");
                    writer.append(g.getCourseTitle()).append(",");
                    writer.append(g.getComponent()).append(",");
                    writer.append(String.valueOf(g.getScore())).append(",");
                    writer.append(String.valueOf(g.getMaxScore())).append("\n");
                }

                writer.close();
                JOptionPane.showMessageDialog(this, "Transcript saved successfully!");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new StudentDashboard(1);
    }
}
