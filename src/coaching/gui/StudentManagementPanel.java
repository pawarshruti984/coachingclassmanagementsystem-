
package coaching.gui;

import coaching.database.DBConnection;
import coaching.model.Board;
import coaching.model.CourseType;
import coaching.model.Student;
import coaching.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

public class StudentManagementPanel extends JPanel {

    private static final Color PINK = new Color(217, 130, 165);
    private static final Color SIDEBAR_PINK = new Color(248, 221, 231);
    private static final Color BACKGROUND = new Color(255, 245, 248);
    private static final Color DARK = new Color(112, 68, 86);
    private static final Color BORDER = new Color(244, 218, 228);

    private final StudentService studentService = new StudentService();

    private JTextField idField, nameField, ageField;
    private JTextField phoneField, emailField, schoolField;
    private JTextField discountField, initialPaymentField, searchField;

    private JComboBox<String> boardCombo, paymentModeCombo;

    private JCheckBox[] classBoxes;
    private JCheckBox[] courseBoxes;

    private JLabel baseFeeLabel, finalFeeLabel, balanceLabel;

    private JTable studentTable;
    private DefaultTableModel tableModel;

    private double baseFee = 0;
    private double finalFee = 0;

    public StudentManagementPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(22, 22, 22, 22));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        loadStudents();
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BACKGROUND);

        JLabel title = new JLabel("Student Management");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(DARK);

        JLabel subtitle = new JLabel("Register, search and manage student records");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setForeground(new Color(145, 115, 128));

        panel.add(title);
        panel.add(Box.createVerticalStrut(5));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(12));

        return panel;
    }

    private JPanel createMainContent() {
        JPanel main = new JPanel(new GridLayout(1, 2, 18, 0));
        main.setBackground(BACKGROUND);

        JPanel leftCard = createCard();
        leftCard.setLayout(new BorderLayout());

        JPanel form = createForm();
        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(null);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);

        leftCard.add(formScroll, BorderLayout.CENTER);

        // Buttons stay visible and do not scroll away.
        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 8, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JButton calculateButton = createButton("Calculate Fees");
        JButton registerButton = createButton("Register Student");
        JButton clearButton = createButton("Clear Form");

        calculateButton.addActionListener(e -> calculateFees());
        registerButton.addActionListener(e -> registerStudent());
        clearButton.addActionListener(e -> clearForm());

        buttonPanel.add(calculateButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(clearButton);

        leftCard.add(buttonPanel, BorderLayout.SOUTH);

        JPanel rightCard = createCard();
        rightCard.setLayout(new BorderLayout(10, 12));
        rightCard.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel tableTitle = new JLabel("Registered Students");
        tableTitle.setFont(new Font("Arial", Font.BOLD, 22));
        tableTitle.setForeground(DARK);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        searchPanel.setBackground(Color.WHITE);

        searchField = new JTextField(13);
        JButton searchButton = createButton("Search");
        JButton refreshButton = createButton("Refresh");

        searchButton.addActionListener(e -> searchStudent());
        refreshButton.addActionListener(e -> loadStudents());

        searchPanel.add(new JLabel("Student ID:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.add(tableTitle, BorderLayout.NORTH);
        top.add(searchPanel, BorderLayout.SOUTH);

        String[] columns = {
            "Student ID", "Name", "Age", "Phone", "Email", "School"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setRowHeight(30);
        studentTable.setFont(new Font("Arial", Font.PLAIN, 12));
        studentTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );
        studentTable.getTableHeader().setBackground(SIDEBAR_PINK);
        studentTable.getTableHeader().setForeground(DARK);

        JScrollPane tableScroll = new JScrollPane(studentTable);

        rightCard.add(top, BorderLayout.NORTH);
        rightCard.add(tableScroll, BorderLayout.CENTER);

        main.add(leftCard);
        main.add(rightCard);

        return main;
    }

    private JPanel createCard() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(
            BorderFactory.createLineBorder(BORDER, 1)
        );
        return panel;
    }

    private JPanel createForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(16, 18, 16, 18));

        addSection(form, "Student Information");

        idField = addTextField(form, "Student ID");
        nameField = addTextField(form, "Student Name");
        ageField = addTextField(form, "Age");
        phoneField = addTextField(form, "Phone Number");
        emailField = addTextField(form, "Email Address");
        schoolField = addTextField(form, "School Name");

        addSection(form, "Select Classes");

        classBoxes = new JCheckBox[5];

        for (int i = 0; i < 5; i++) {
            classBoxes[i] = new JCheckBox("Class " + (i + 8));
            styleCheckBox(classBoxes[i]);
            form.add(classBoxes[i]);
        }

        addSection(form, "Select Board");

        boardCombo = new JComboBox<>(
            new String[]{"SSC", "CBSE", "HSC"}
        );
        styleCombo(boardCombo);
        form.add(boardCombo);

        addSection(form, "Select Courses");

        String[] courseNames = {
            "JEE Foundation",
            "NEET Foundation",
            "Regular Science Coaching",
            "JEE Preparation",
            "NEET Preparation",
            "MHT-CET Preparation"
        };

        courseBoxes = new JCheckBox[courseNames.length];

        for (int i = 0; i < courseNames.length; i++) {
            courseBoxes[i] = new JCheckBox(courseNames[i]);
            styleCheckBox(courseBoxes[i]);
            form.add(courseBoxes[i]);
        }

        addSection(form, "Fee Details");

        baseFeeLabel = addInfoLabel(form, "Base Fee: ₹0.00");
        finalFeeLabel = addInfoLabel(form, "Final Fee: ₹0.00");

        discountField = addTextField(form, "Discount (%)");
        discountField.setText("0");

        initialPaymentField = addTextField(form, "Initial Payment (₹)");
        initialPaymentField.setText("0");

        addSection(form, "Payment Mode");

        paymentModeCombo = new JComboBox<>(
            new String[]{"Cash", "UPI", "Online"}
        );
        styleCombo(paymentModeCombo);
        form.add(paymentModeCombo);

        balanceLabel = addInfoLabel(form, "Balance: ₹0.00");

        form.add(Box.createVerticalStrut(15));

        return form;
    }

    private void addSection(JPanel panel, String title) {
        JLabel label = new JLabel(title);
        label.setFont(new Font("Arial", Font.BOLD, 16));
        label.setForeground(PINK);
        label.setBorder(new EmptyBorder(14, 0, 8, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
    }

    private JTextField addTextField(JPanel panel, String labelText) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField field = new JTextField();
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                new EmptyBorder(5, 8, 5, 8)
            )
        );

        panel.add(label);
        panel.add(Box.createVerticalStrut(4));
        panel.add(field);
        panel.add(Box.createVerticalStrut(9));

        return field;
    }

    private JLabel addInfoLabel(JPanel panel, String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        return label;
    }

    private void styleCheckBox(JCheckBox box) {
        box.setFont(new Font("Arial", Font.PLAIN, 13));
        box.setForeground(DARK);
        box.setBackground(Color.WHITE);
        box.setFocusPainted(false);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(new Font("Arial", Font.PLAIN, 13));
        combo.setBackground(Color.WHITE);
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(PINK);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private Set<Integer> getSelectedClasses() {
        Set<Integer> selected = new HashSet<>();

        for (int i = 0; i < classBoxes.length; i++) {
            if (classBoxes[i].isSelected()) {
                selected.add(i + 8);
            }
        }

        return selected;
    }

    private EnumSet<CourseType> getSelectedCourses() {
        EnumSet<CourseType> selected =
            EnumSet.noneOf(CourseType.class);

        CourseType[] types = {
            CourseType.JEE_FOUNDATION,
            CourseType.NEET_FOUNDATION,
            CourseType.REGULAR_SCIENCE,
            CourseType.JEE,
            CourseType.NEET,
            CourseType.MHT_CET
        };

        for (int i = 0; i < courseBoxes.length; i++) {
            if (courseBoxes[i].isSelected()) {
                selected.add(types[i]);
            }
        }

        return selected;
    }

    private void calculateFees() {
        try {
            Set<Integer> classes = getSelectedClasses();
            EnumSet<CourseType> courses = getSelectedCourses();

            if (classes.isEmpty() || courses.isEmpty()) {
                throw new IllegalArgumentException(
                    "Select at least one class and one course."
                );
            }

            boolean foundation = classes.stream().anyMatch(c -> c <= 10);
            boolean senior = classes.stream().anyMatch(c -> c >= 11);

            if (foundation && senior) {
                throw new IllegalArgumentException(
                    "Classes 8-10 cannot be combined with classes 11-12."
                );
            }

            if (foundation) {
                if (courses.contains(CourseType.REGULAR_SCIENCE)
                    || courses.contains(CourseType.JEE)
                    || courses.contains(CourseType.NEET)
                    || courses.contains(CourseType.MHT_CET)) {
                    throw new IllegalArgumentException(
                        "For classes 8-10, select JEE Foundation and/or NEET Foundation."
                    );
                }

                if (!boardCombo.getSelectedItem().equals("SSC")
                    && !boardCombo.getSelectedItem().equals("CBSE")) {
                    throw new IllegalArgumentException(
                        "Classes 8-10 require SSC or CBSE board."
                    );
                }
            }

            if (senior) {
                if (!boardCombo.getSelectedItem().equals("HSC")) {
                    throw new IllegalArgumentException(
                        "Classes 11-12 require HSC board."
                    );
                }

                if (!courses.contains(CourseType.REGULAR_SCIENCE)) {
                    throw new IllegalArgumentException(
                        "Regular Science Coaching is compulsory for classes 11-12."
                    );
                }

                if (courses.contains(CourseType.JEE_FOUNDATION)
                    || courses.contains(CourseType.NEET_FOUNDATION)) {
                    throw new IllegalArgumentException(
                        "Foundation courses are only for classes 8-10."
                    );
                }
            }

            int count = classes.size();

            if (count > 2) {
                throw new IllegalArgumentException(
                    "Select a maximum of two classes."
                );
            }

            if (foundation) {
                baseFee = count == 1 ? 60000 : 90000;

                if (courses.contains(CourseType.JEE_FOUNDATION)
                    && courses.contains(CourseType.NEET_FOUNDATION)) {
                    baseFee += count * 10000;
                }
            } else {
                baseFee = count == 1 ? 60000 : 90000;

                int extra = 0;

                if (courses.contains(CourseType.JEE)) extra++;
                if (courses.contains(CourseType.NEET)) extra++;
                if (courses.contains(CourseType.MHT_CET)) extra++;

                baseFee += count * extra * 10000;
            }

            double discount = Double.parseDouble(
                discountField.getText().trim()
            );

            if (discount < 0 || discount > 100) {
                throw new IllegalArgumentException(
                    "Discount must be between 0 and 100."
                );
            }

            finalFee = Math.round(baseFee * (1 - discount / 100));

            double initial = Double.parseDouble(
                initialPaymentField.getText().trim()
            );

            if (initial < 0 || initial > finalFee) {
                throw new IllegalArgumentException(
                    "Initial payment must be between ₹0 and the final fee."
                );
            }

            baseFeeLabel.setText(
                String.format("Base Fee: ₹%.2f", baseFee)
            );

            finalFeeLabel.setText(
                String.format("Final Fee: ₹%.2f", finalFee)
            );

            balanceLabel.setText(
                String.format("Balance: ₹%.2f", finalFee - initial)
            );

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Enter valid numbers for discount and initial payment.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Fee Calculation",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void registerStudent() {
        try {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();
            String school = schoolField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || phone.isEmpty()
                || email.isEmpty() || school.isEmpty()
                || ageField.getText().trim().isEmpty()) {
                throw new IllegalArgumentException(
                    "Please fill in all student information."
                );
            }

            int age = Integer.parseInt(ageField.getText().trim());

            if (age <= 0) {
                throw new IllegalArgumentException(
                    "Age must be greater than zero."
                );
            }

            Set<Integer> classes = getSelectedClasses();
            EnumSet<CourseType> courses = getSelectedCourses();

            if (classes.isEmpty() || courses.isEmpty()) {
                throw new IllegalArgumentException(
                    "Select at least one class and one course."
                );
            }

            // Calculate again using the latest form values.
            calculateFees();

            if (finalFee <= 0) {
                return;
            }

            double discount = Double.parseDouble(
                discountField.getText().trim()
            );

            double initial = Double.parseDouble(
                initialPaymentField.getText().trim()
            );

            if (initial < 0 || initial > finalFee) {
                throw new IllegalArgumentException(
                    "Initial payment cannot exceed the final fee."
                );
            }

            Board board = Board.valueOf(
                boardCombo.getSelectedItem().toString()
            );

            Student student = new Student(
                id, name, phone, classes, board, school
            );

            for (CourseType course : courses) {
                student.enrollCourse(course);
            }

            int result = studentService.registerStudent(
                student,
                age,
                email,
                baseFee,
                discount,
                finalFee,
                initial,
                paymentModeCombo.getSelectedItem().toString()
            );

            if (result > 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Student registered successfully!",
                    "Registration Successful",
                    JOptionPane.INFORMATION_MESSAGE
                );

                loadStudents();
                clearForm();
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter valid numeric values for age, discount and payment.",
                "Invalid Input",
                JOptionPane.ERROR_MESSAGE
            );
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Registration Error",
                JOptionPane.ERROR_MESSAGE
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                this,
                "Registration failed:\n" + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
            ex.printStackTrace();
        }
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        ageField.setText("");
        phoneField.setText("");
        emailField.setText("");
        schoolField.setText("");

        discountField.setText("0");
        initialPaymentField.setText("0");

        for (JCheckBox box : classBoxes) {
            box.setSelected(false);
        }

        for (JCheckBox box : courseBoxes) {
            box.setSelected(false);
        }

        boardCombo.setSelectedIndex(0);
        paymentModeCombo.setSelectedIndex(0);

        baseFee = 0;
        finalFee = 0;

        baseFeeLabel.setText("Base Fee: ₹0.00");
        finalFeeLabel.setText("Final Fee: ₹0.00");
        balanceLabel.setText("Balance: ₹0.00");
    }

    private void loadStudents() {
        tableModel.setRowCount(0);

        String sql =
            "SELECT student_id, student_name, age, phone, email, school_name "
            + "FROM students ORDER BY admission_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getString("student_id"),
                    rs.getString("student_name"),
                    rs.getInt("age"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getString("school_name")
                });
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Could not load students:\n" + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void searchStudent() {
        String id = searchField.getText().trim();

        if (id.isEmpty()) {
            loadStudents();
            return;
        }

        tableModel.setRowCount(0);

        String sql =
            "SELECT student_id, student_name, age, phone, email, school_name "
            + "FROM students WHERE student_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                        rs.getString("student_id"),
                        rs.getString("student_name"),
                        rs.getInt("age"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("school_name")
                    });
                }
            }

            if (tableModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "No student found with ID: " + id
                );
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Search failed:\n" + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
