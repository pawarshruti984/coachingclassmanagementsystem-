
package coaching.gui;

import coaching.model.Teacher;
import coaching.service.TeacherService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class TeacherManagementPanel extends JPanel {

    // BABY PINK THEME
    private final Color BACKGROUND = new Color(255, 245, 248);
    private final Color PRIMARY = new Color(217, 130, 165);
    private final Color SIDEBAR_PINK = new Color(248, 221, 231);
    private final Color DARK_TEXT = new Color(112, 68, 86);
    private final Color SECONDARY = new Color(145, 115, 128);
    private final Color BORDER = new Color(244, 218, 228);
    private final Color WHITE = Color.WHITE;

    private final TeacherService teacherService = new TeacherService();

    private JTextField nameField;
    private JTextField phoneField;
    private JTextField subjectField;
    private JTextField salaryField;
    private JTextField searchField;

    private JTable teacherTable;
    private DefaultTableModel tableModel;
    private JLabel tableHeading;

    // Tracks whether active or inactive teachers are displayed
    private boolean showingInactive = false;

    public TeacherManagementPanel() {

        setLayout(new BorderLayout(18, 18));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        loadTeachers();
    }

    // HEADER
    private JPanel createHeader() {

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Teacher Management");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(DARK_TEXT);

        JLabel subtitle = new JLabel(
                "Register, search and manage teacher records");

        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setForeground(SECONDARY);

        header.add(title);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        return header;
    }

    // MAIN CONTENT
    private JPanel createMainContent() {

        JPanel main = new JPanel(new BorderLayout(18, 18));
        main.setOpaque(false);

        main.add(createRegistrationForm(), BorderLayout.WEST);
        main.add(createTeacherList(), BorderLayout.CENTER);

        return main;
    }

    // REGISTRATION FORM
    private JPanel createRegistrationForm() {

        JPanel form = new JPanel();
        form.setBackground(WHITE);
        form.setPreferredSize(new Dimension(340, 500));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        JLabel heading = new JLabel("Register New Teacher");
        heading.setFont(new Font("Arial", Font.BOLD, 21));
        heading.setForeground(DARK_TEXT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(heading);
        form.add(Box.createVerticalStrut(28));

        nameField = addField(form, "Teacher Name");
        phoneField = addField(form, "Phone Number");
        subjectField = addField(form, "Subject");
        salaryField = addField(form, "Monthly Salary (₹)");

        form.add(Box.createVerticalStrut(12));

        JButton registerButton = createButton("Register Teacher");
        registerButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        registerButton.addActionListener(e -> registerTeacher());

        JButton clearButton = createSecondaryButton("Clear Form");
        clearButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        clearButton.addActionListener(e -> clearForm());

        form.add(registerButton);
        form.add(Box.createVerticalStrut(12));
        form.add(clearButton);

        return form;
    }

    // TEXT FIELDS
    private JTextField addField(JPanel panel, String labelText) {

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(DARK_TEXT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField field = new JTextField();
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setPreferredSize(new Dimension(280, 40));

        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        panel.add(label);
        panel.add(Box.createVerticalStrut(8));
        panel.add(field);
        panel.add(Box.createVerticalStrut(20));

        return field;
    }

    // TEACHER LIST
    
private JPanel createTeacherList() {

    JPanel panel = new JPanel(new BorderLayout(12, 15));
    panel.setBackground(WHITE);

    panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(22, 22, 22, 22)
    ));

    tableHeading = new JLabel("Registered Active Teachers");
    tableHeading.setFont(new Font("Arial", Font.BOLD, 21));
    tableHeading.setForeground(DARK_TEXT);

    // FIRST ROW: SEARCH
    JPanel searchPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 8));
    searchPanel.setOpaque(false);

    JLabel searchLabel = new JLabel("Teacher ID:");
    searchLabel.setForeground(DARK_TEXT);
    searchLabel.setFont(new Font("Arial", Font.BOLD, 13));

    searchField = new JTextField(8);
    searchField.setFont(new Font("Arial", Font.PLAIN, 14));
    searchField.setPreferredSize(new Dimension(100, 36));

    JButton searchButton = createButton("Search");
    searchButton.addActionListener(e -> searchTeacher());

    searchField.addActionListener(e -> searchTeacher());

    searchPanel.add(searchLabel);
    searchPanel.add(searchField);
    searchPanel.add(searchButton);

    // SECOND ROW: TEACHER ACTIONS
    JPanel actionPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 8));
    actionPanel.setOpaque(false);

    JButton refreshButton =
            createSecondaryButton("Refresh Active");

    refreshButton.addActionListener(e -> {
        searchField.setText("");
        loadTeachers();
    });

    JButton inactiveButton =
            createSecondaryButton("View Inactive");

    inactiveButton.addActionListener(e -> loadInactiveTeachers());

    JButton deactivateButton =
            createButton("Deactivate Selected");

    deactivateButton.addActionListener(
            e -> deactivateSelectedTeacher());

    actionPanel.add(refreshButton);
    actionPanel.add(inactiveButton);
    actionPanel.add(deactivateButton);

    // COMBINE TOOLBAR ROWS
    JPanel toolbar = new JPanel();
    toolbar.setOpaque(false);
    toolbar.setLayout(new BoxLayout(toolbar, BoxLayout.Y_AXIS));

    toolbar.add(searchPanel);
    toolbar.add(actionPanel);

    JPanel top = new JPanel(new BorderLayout());
    top.setOpaque(false);
    top.add(tableHeading, BorderLayout.NORTH);
    top.add(toolbar, BorderLayout.SOUTH);

    // TEACHER TABLE
    String[] columns = {
            "Teacher ID",
            "Teacher Name",
            "Phone Number",
            "Subject",
            "Monthly Salary (₹)"
    };

    tableModel = new DefaultTableModel(columns, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    teacherTable = new JTable(tableModel);
    teacherTable.setRowHeight(38);
    teacherTable.setFont(new Font("Arial", Font.PLAIN, 13));
    teacherTable.setForeground(DARK_TEXT);
    teacherTable.setGridColor(BORDER);
    teacherTable.setSelectionBackground(SIDEBAR_PINK);
    teacherTable.setSelectionForeground(DARK_TEXT);
    teacherTable.setFillsViewportHeight(true);
    teacherTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
    teacherTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION);

    teacherTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13));

    teacherTable.getTableHeader().setBackground(SIDEBAR_PINK);
    teacherTable.getTableHeader().setForeground(DARK_TEXT);
    teacherTable.getTableHeader().setReorderingAllowed(false);

    TableColumnModel columnModel = teacherTable.getColumnModel();

    columnModel.getColumn(0).setPreferredWidth(75);
    columnModel.getColumn(1).setPreferredWidth(150);
    columnModel.getColumn(2).setPreferredWidth(120);
    columnModel.getColumn(3).setPreferredWidth(120);
    columnModel.getColumn(4).setPreferredWidth(145);

    JScrollPane scrollPane = new JScrollPane(teacherTable);
    scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));

    panel.add(top, BorderLayout.NORTH);
    panel.add(scrollPane, BorderLayout.CENTER);

    return panel;
}

    // PRIMARY BUTTON
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(WHITE);
        button.setBackground(PRIMARY);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setPreferredSize(new Dimension(145, 38));
        button.setMinimumSize(new Dimension(110, 38));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // SECONDARY BUTTON
    private JButton createSecondaryButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(DARK_TEXT);
        button.setBackground(SIDEBAR_PINK);

        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setPreferredSize(new Dimension(125, 38));
        button.setMinimumSize(new Dimension(100, 38));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // REGISTER TEACHER
    private void registerTeacher() {

        try {

            if (showingInactive) {
                loadTeachers();
            }

            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String subject = subjectField.getText().trim();
            String salaryText = salaryField.getText().trim();

            if (name.isEmpty() || phone.isEmpty()
                    || subject.isEmpty() || salaryText.isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please fill all teacher details.");
                return;
            }

            if (!phone.matches("\\d{10}")) {
                JOptionPane.showMessageDialog(
                        this,
                        "Enter a valid 10-digit phone number.");
                return;
            }

            double salary = Double.parseDouble(salaryText);

            if (!Double.isFinite(salary) || salary <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Salary must be greater than zero.");
                return;
            }

            int teacherId = teacherService.registerTeacher(
                    name, phone, subject, salary);

            JOptionPane.showMessageDialog(
                    this,
                    "Teacher registered successfully!\nTeacher ID: "
                            + teacherId);

            clearForm();
            loadTeachers();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid salary.");

        } catch (IllegalArgumentException | SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // LOAD ACTIVE TEACHERS
    private void loadTeachers() {

        showingInactive = false;
        tableHeading.setText("Registered Active Teachers");

        try {

            tableModel.setRowCount(0);

            List<Teacher> teachers = teacherService.getAllTeachers();

            for (Teacher teacher : teachers) {
                addTeacherRow(teacher);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load teachers: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // LOAD INACTIVE TEACHERS
    private void loadInactiveTeachers() {

        showingInactive = true;
        tableHeading.setText("Inactive Teachers");

        try {

            tableModel.setRowCount(0);

            searchField.setText("");

            List<Teacher> teachers =
                    teacherService.getInactiveTeachers();

            for (Teacher teacher : teachers) {
                addTeacherRow(teacher);
            }

            if (teachers.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "No inactive teachers found.");
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load inactive teachers: "
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // SEARCH ACTIVE TEACHER
    private void searchTeacher() {

        if (showingInactive) {
            JOptionPane.showMessageDialog(
                    this,
                    "Click Show Active before searching active teachers.");
            return;
        }

        try {

            String idText = searchField.getText().trim();

            if (idText.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Enter a Teacher ID to search.");
                return;
            }

            int id = Integer.parseInt(idText);

            Teacher teacher = teacherService.searchTeacher(id);

            tableModel.setRowCount(0);

            if (teacher == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "No active teacher found with ID: " + id);
                return;
            }

            addTeacherRow(teacher);

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Teacher ID must be a number.");

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Search failed: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // DEACTIVATE SELECTED TEACHER
    private void deactivateSelectedTeacher() {

        if (showingInactive) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select an active teacher to deactivate.");
            return;
        }

        int selectedRow = teacherTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a teacher from the table first.");
            return;
        }

        int modelRow = teacherTable.convertRowIndexToModel(selectedRow);

        int teacherId = Integer.parseInt(
                tableModel.getValueAt(modelRow, 0).toString());

        String teacherName =
                tableModel.getValueAt(modelRow, 1).toString();

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to deactivate "
                        + teacherName + " (ID: " + teacherId + ")?\n\n"
                        + "The teacher will be removed from the active list, "
                        + "but previous payroll records will be preserved.",
                "Confirm Teacher Deactivation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean deactivated =
                    teacherService.deactivateTeacher(teacherId);

            if (deactivated) {

                JOptionPane.showMessageDialog(
                        this,
                        "Teacher deactivated successfully!\n"
                                + "Previous payroll records are preserved.");

                searchField.setText("");
                loadTeachers();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Teacher could not be deactivated. "
                                + "They may already be inactive.");
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Deactivation failed: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ADD TEACHER TO TABLE
    private void addTeacherRow(Teacher teacher) {

        tableModel.addRow(new Object[]{
                teacher.getId(),
                teacher.getName(),
                teacher.getPhone(),
                teacher.getSubject(),
                String.format("₹%.2f", teacher.getMonthlySalary())
        });
    }

    // CLEAR FORM
    private void clearForm() {

        nameField.setText("");
        phoneField.setText("");
        subjectField.setText("");
        salaryField.setText("");

        nameField.requestFocusInWindow();
    }
}
