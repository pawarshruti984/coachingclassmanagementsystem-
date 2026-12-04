
package coaching.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class DashboardFrame extends JFrame {

    // BABY PINK THEME
    private final Color SIDEBAR = new Color(248, 221, 231);
    private final Color BACKGROUND = new Color(255, 245, 248);
    private final Color WHITE = Color.WHITE;
    private final Color PRIMARY = new Color(217, 130, 165);
    private final Color DARK_TEXT = new Color(112, 68, 86);
    private final Color SECONDARY_TEXT = new Color(145, 115, 128);
    private final Color BORDER = new Color(244, 218, 228);

    private JPanel contentArea;

    public DashboardFrame() {

        setTitle("Bright Future Science Academy - Management System");
        setSize(1200, 750);
        setMinimumSize(new Dimension(950, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(BACKGROUND);

        createSidebar();

        add(contentArea, BorderLayout.CENTER);

        showDashboard();
    }

    // SIDEBAR
    private void createSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(245, 750));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel instituteName = new JLabel(
                "<html>BRIGHT FUTURE<br>SCIENCE ACADEMY</html>");

        instituteName.setForeground(DARK_TEXT);
        instituteName.setFont(new Font("Arial", Font.BOLD, 21));
        instituteName.setBorder(
                BorderFactory.createEmptyBorder(35, 20, 45, 10));

        sidebar.add(instituteName);

        addMenuButton(sidebar, "Dashboard");
        addMenuButton(sidebar, "Student Management");
        addMenuButton(sidebar, "Fee Management");
        addMenuButton(sidebar, "Attendance Management");
        addMenuButton(sidebar, "Teacher Management");
        addMenuButton(sidebar, "Payroll Management");

        sidebar.add(Box.createVerticalGlue());

        JButton exitButton = new JButton("Exit Application");
        styleMenuButton(exitButton);

        exitButton.addActionListener(e -> {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to exit?",
                    "Exit Application",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });

        sidebar.add(exitButton);
        sidebar.add(Box.createVerticalStrut(25));

        add(sidebar, BorderLayout.WEST);
    }

    // SIDEBAR NAVIGATION
    private void addMenuButton(JPanel sidebar, String name) {

        JButton button = new JButton(name);
        styleMenuButton(button);

        button.addActionListener(e -> {

            switch (name) {

                case "Dashboard":
                    showDashboard();
                    break;

                case "Student Management":
                    showStudentManagement();
                    break;

                case "Fee Management":
                    showFeeManagement();
                    break;

                case "Attendance Management":
                    showAttendanceManagement();
                    break;

                case "Teacher Management":
                    showTeacherManagement();
                    break;

                case "Payroll Management":
                    showPayrollManagement();
                    break;
            }
        });

        sidebar.add(button);
    }

    // SIDEBAR BUTTON DESIGN
    private void styleMenuButton(JButton button) {

        button.setMaximumSize(new Dimension(235, 50));
        button.setPreferredSize(new Dimension(235, 50));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);

        button.setBackground(SIDEBAR);
        button.setForeground(DARK_TEXT);
        button.setFont(new Font("Arial", Font.PLAIN, 14));

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.setBorder(
                BorderFactory.createEmptyBorder(10, 22, 10, 5));

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // DASHBOARD HOME
    private void showDashboard() {

        contentArea.removeAll();

        JPanel main = new JPanel(new BorderLayout(0, 25));
        main.setBackground(BACKGROUND);
        main.setBorder(
                BorderFactory.createEmptyBorder(35, 35, 30, 35));

        // HEADER
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Welcome to Dashboard");
        heading.setFont(new Font("Arial", Font.BOLD, 32));
        heading.setForeground(DARK_TEXT);

        JLabel subtitle = new JLabel(
                "Bright Future Science Academy - Management Portal");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 16));
        subtitle.setForeground(SECONDARY_TEXT);

        JLabel description = new JLabel(
                "Manage your institute operations from one place.");
        description.setFont(new Font("Arial", Font.PLAIN, 13));
        description.setForeground(SECONDARY_TEXT);

        header.add(heading);
        header.add(Box.createVerticalStrut(10));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(8));
        header.add(description);

        // SECTION TITLE
        JLabel sectionTitle = new JLabel("Management Sections");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 21));
        sectionTitle.setForeground(DARK_TEXT);

        // FOUR CLICKABLE MANAGEMENT CARDS
        JPanel topCards = new JPanel(new GridLayout(2, 2, 22, 22));
        topCards.setOpaque(false);

        topCards.add(createCard(
                "Student Management",
                "Register students, manage details and search records.",
                "Open Student Management",
                this::showStudentManagement
        ));

        topCards.add(createCard(
                "Fee Management",
                "Calculate fees, apply discounts and track payments.",
                "Open Fee Management",
                this::showFeeManagement
        ));

        topCards.add(createCard(
                "Attendance Management",
                "Mark daily attendance and view attendance records.",
                "Open Attendance Management",
                this::showAttendanceManagement
        ));

        topCards.add(createCard(
                "Teacher Management",
                "Register teachers and manage teacher information.",
                "Open Teacher Management",
                this::showTeacherManagement
        ));

        // PAYROLL SHORTCUT
        JPanel payrollCard = createCard(
                "Payroll Management",
                "Generate monthly salaries and view payroll records.",
                "Open Payroll Management",
                this::showPayrollManagement
        );

        // DASHBOARD CONTENT
        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setOpaque(false);

        center.add(sectionTitle, BorderLayout.NORTH);

        JPanel cards = new JPanel(new BorderLayout(0, 22));
        cards.setOpaque(false);

        cards.add(topCards, BorderLayout.CENTER);
        cards.add(payrollCard, BorderLayout.SOUTH);

        center.add(cards, BorderLayout.CENTER);

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);

        contentArea.add(main, BorderLayout.CENTER);

        refreshContent();
    }

    // CLICKABLE DASHBOARD CARD
    private JPanel createCard(
            String title,
            String description,
            String buttonText,
            Runnable action) {

        JPanel card = new JPanel();
        card.setBackground(WHITE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(25, 22, 22, 22)
        ));

        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 19));
        titleLabel.setForeground(PRIMARY);
        titleLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel descriptionLabel = new JLabel(
                "<html><div style='width:230px'>"
                        + description + "</div></html>");

        descriptionLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        descriptionLabel.setForeground(SECONDARY_TEXT);
        descriptionLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton openButton = new JButton(buttonText);
        stylePrimaryButton(openButton);

        openButton.setAlignmentX(Component.LEFT_ALIGNMENT);

        // BUTTON CLICK ACTION
        openButton.addActionListener(e -> action.run());

        // CLICK ANYWHERE ON THE CARD
        MouseAdapter cardClickListener = new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(PRIMARY, 2),
                        BorderFactory.createEmptyBorder(24, 21, 21, 21)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(25, 22, 22, 22)
                ));
            }
        };

        // Make the card and its text clickable
        card.addMouseListener(cardClickListener);
        titleLabel.addMouseListener(cardClickListener);
        descriptionLabel.addMouseListener(cardClickListener);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(15));
        card.add(descriptionLabel);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(15));
        card.add(openButton);

        return card;
    }

    // PRIMARY BUTTON DESIGN
    private void stylePrimaryButton(JButton button) {

        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBorder(
                BorderFactory.createEmptyBorder(12, 18, 12, 18));

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    // STUDENT MANAGEMENT
    private void showStudentManagement() {

        contentArea.removeAll();

        contentArea.add(
                new StudentManagementPanel(),
                BorderLayout.CENTER);

        refreshContent();
    }

    // FEE MANAGEMENT
    private void showFeeManagement() {

        contentArea.removeAll();

        contentArea.add(
                new FeeManagementPanel(),
                BorderLayout.CENTER);

        refreshContent();
    }

    // ATTENDANCE MANAGEMENT
    private void showAttendanceManagement() {

        contentArea.removeAll();

        contentArea.add(
                new AttendanceManagementPanel(),
                BorderLayout.CENTER);

        refreshContent();
    }

    // TEACHER MANAGEMENT
    private void showTeacherManagement() {

        contentArea.removeAll();

        contentArea.add(
                new TeacherManagementPanel(),
                BorderLayout.CENTER);

        refreshContent();
    }

    // PAYROLL MANAGEMENT
    private void showPayrollManagement() {

        contentArea.removeAll();

        contentArea.add(
                new PayrollManagementPanel(),
                BorderLayout.CENTER);

        refreshContent();
    }

    // REFRESH SCREEN
    private void refreshContent() {

        contentArea.revalidate();
        contentArea.repaint();
    }

    // APPLICATION START
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            DashboardFrame dashboard = new DashboardFrame();
            dashboard.setVisible(true);
        });
    }
}
