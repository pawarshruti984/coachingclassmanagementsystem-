
package coaching.gui;

import coaching.database.DBConnection;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

public class AttendanceManagementPanel extends JPanel {

    private final Color PINK = new Color(217, 130, 165);
    private final Color BACKGROUND = new Color(255, 245, 248);
    private final Color DARK = new Color(112, 68, 86);
    private final Color BORDER = new Color(244, 218, 228);

    private JTextField dateField;
    private JTextField searchField;

    private JTable attendanceTable;
    private DefaultTableModel tableModel;

    private JLabel totalLabel;
    private JLabel presentLabel;
    private JLabel absentLabel;
    private JLabel notMarkedLabel;

    public AttendanceManagementPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        SwingUtilities.invokeLater(this::loadStudents);
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Attendance Management");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(DARK);

        JLabel subtitle = new JLabel(
                "Mark, save and view student attendance date-wise");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(145, 115, 128));

        panel.add(heading);
        panel.add(Box.createVerticalStrut(6));
        panel.add(subtitle);

        return panel;
    }

    private JPanel createMainPanel() {

        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setOpaque(false);

        panel.add(createControlPanel(), BorderLayout.NORTH);
        panel.add(createTablePanel(), BorderLayout.CENTER);
        panel.add(createFooterPanel(), BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createControlPanel() {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createLineBorder(BORDER));

        JLabel dateLabel = new JLabel("Attendance Date:");
        dateLabel.setForeground(DARK);
        dateLabel.setFont(new Font("Arial", Font.BOLD, 13));

        dateField = new JTextField(LocalDate.now().toString(), 11);

        JButton loadButton = createButton("Load Date");
        JButton presentButton = createButton("Mark All Present");
        JButton absentButton = createButton("Mark All Absent");
        JButton saveButton = createButton("Save Attendance");

        loadButton.addActionListener(e -> loadStudents());

        presentButton.addActionListener(e -> markAll("Present"));

        absentButton.addActionListener(e -> markAll("Absent"));

        saveButton.addActionListener(e -> saveAttendance());

        panel.add(dateLabel);
        panel.add(dateField);
        panel.add(loadButton);
        panel.add(presentButton);
        panel.add(absentButton);
        panel.add(saveButton);

        return panel;
    }

    private JPanel createTablePanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(15, 18, 15, 18)
        ));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel heading = new JLabel("Daily Student Attendance");
        heading.setFont(new Font("Arial", Font.BOLD, 19));
        heading.setForeground(DARK);

        searchField = new JTextField(18);
        searchField.setToolTipText("Search by student ID or name");

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);

        top.add(heading, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{
                        "Student ID",
                        "Student Name",
                        "Age",
                        "Attendance Status"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 2) {
                    return Integer.class;
                }
                return String.class;
            }
        };

        attendanceTable = new JTable(tableModel);
        attendanceTable.setRowHeight(35);
        attendanceTable.setFont(new Font("Arial", Font.PLAIN, 13));

        attendanceTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13));
        attendanceTable.getTableHeader().setBackground(
                new Color(248, 221, 231));
        attendanceTable.getTableHeader().setForeground(DARK);

        attendanceTable.setSelectionBackground(
                new Color(255, 225, 237));
        attendanceTable.setSelectionForeground(DARK);

        JComboBox<String> statusOptions = new JComboBox<>(
                new String[]{"Not Marked", "Present", "Absent"});

        attendanceTable.getColumnModel()
                .getColumn(3)
                .setCellEditor(new DefaultCellEditor(statusOptions));

        TableRowSorter<DefaultTableModel> sorter =
                new TableRowSorter<>(tableModel);

        attendanceTable.setRowSorter(sorter);

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

                    private void filter() {
                        String value = searchField.getText().trim();

                        if (value.isEmpty()) {
                            sorter.setRowFilter(null);
                        } else {
                            sorter.setRowFilter(
                                    RowFilter.regexFilter(
                                            "(?i)" + Pattern.quote(value),
                                            0, 1));
                        }
                    }

                    public void insertUpdate(DocumentEvent e) {
                        filter();
                    }

                    public void removeUpdate(DocumentEvent e) {
                        filter();
                    }

                    public void changedUpdate(DocumentEvent e) {
                        filter();
                    }
                });

        panel.add(new JScrollPane(attendanceTable), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFooterPanel() {

        JPanel panel = new JPanel(new GridLayout(1, 4, 12, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(15, 18, 15, 18)
        ));

        totalLabel = createSummaryLabel("Total Students: 0");
        presentLabel = createSummaryLabel("Present: 0");
        absentLabel = createSummaryLabel("Absent: 0");
        notMarkedLabel = createSummaryLabel("Not Marked: 0");

        panel.add(totalLabel);
        panel.add(presentLabel);
        panel.add(absentLabel);
        panel.add(notMarkedLabel);

        return panel;
    }

    // LOAD STUDENTS AND EXISTING ATTENDANCE FOR SELECTED DATE

    private void loadStudents() {

        finishTableEditing();
        tableModel.setRowCount(0);

        LocalDate selectedDate;

        try {
            selectedDate = LocalDate.parse(dateField.getText().trim());

            if (selectedDate.isAfter(LocalDate.now())) {
                showMessage("Future attendance dates are not allowed.");
                return;
            }

        } catch (DateTimeParseException ex) {
            showMessage("Enter date in YYYY-MM-DD format.");
            return;
        }

        String sql =
                "SELECT s.student_id, s.student_name, s.age, " +
                "a.attendance_status " +
                "FROM students s " +
                "LEFT JOIN attendance a " +
                "ON s.student_id = a.student_id " +
                "AND a.attendance_date = ? " +
                "ORDER BY s.student_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(selectedDate));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    String status = rs.getString("attendance_status");

                    if (status == null) {
                        status = "Not Marked";
                    }

                    tableModel.addRow(new Object[]{
                            rs.getString("student_id"),
                            rs.getString("student_name"),
                            rs.getInt("age"),
                            status
                    });
                }
            }

            updateSummary();

        } catch (SQLException ex) {
            showMessage("Unable to load attendance: " + ex.getMessage());
        }
    }

    // MARK EVERY STUDENT PRESENT OR ABSENT

    private void markAll(String status) {

        finishTableEditing();

        if (tableModel.getRowCount() == 0) {
            showMessage("Load students first.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Mark all students as " + status + "?",
                "Confirm Attendance",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        for (int i = 0; i < tableModel.getRowCount(); i++) {
            tableModel.setValueAt(status, i, 3);
        }

        updateSummary();
    }

    // SAVE ATTENDANCE FOR SELECTED DATE

    private void saveAttendance() {

        finishTableEditing();

        if (tableModel.getRowCount() == 0) {
            showMessage("Load students before saving attendance.");
            return;
        }

        LocalDate selectedDate;

        try {
            selectedDate = LocalDate.parse(dateField.getText().trim());

            if (selectedDate.isAfter(LocalDate.now())) {
                showMessage("Future attendance dates are not allowed.");
                return;
            }

        } catch (DateTimeParseException ex) {
            showMessage("Enter date in YYYY-MM-DD format.");
            return;
        }

        for (int i = 0; i < tableModel.getRowCount(); i++) {

            String status = tableModel.getValueAt(i, 3).toString();

            if ("Not Marked".equals(status)) {
                showMessage(
                        "Please mark every student before saving.\nStudent ID: "
                                + tableModel.getValueAt(i, 0));
                return;
            }
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Save attendance for " + selectedDate + "?\n" +
                "Total students: " + tableModel.getRowCount(),
                "Confirm Save",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String sql =
                "INSERT INTO attendance " +
                "(student_id, attendance_date, attendance_status) " +
                "VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "attendance_status = VALUES(attendance_status)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                for (int i = 0; i < tableModel.getRowCount(); i++) {

                    ps.setString(1,
                            tableModel.getValueAt(i, 0).toString());

                    ps.setDate(2, Date.valueOf(selectedDate));

                    ps.setString(3,
                            tableModel.getValueAt(i, 3).toString());

                    ps.addBatch();
                }

                ps.executeBatch();
                con.commit();

                JOptionPane.showMessageDialog(
                        this,
                        "Attendance saved successfully for " +
                                selectedDate + "!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }

        } catch (SQLException ex) {
            showMessage("Unable to save attendance: " + ex.getMessage());
            return;
        }

        // Reload from database to verify saved records.
        loadStudents();
    }

    private void finishTableEditing() {
        if (attendanceTable != null && attendanceTable.isEditing()) {
            attendanceTable.getCellEditor().stopCellEditing();
        }
    }

    private void updateSummary() {

        int total = tableModel.getRowCount();
        int present = 0;
        int absent = 0;
        int notMarked = 0;

        for (int i = 0; i < total; i++) {

            String status = tableModel.getValueAt(i, 3).toString();

            if ("Present".equals(status)) {
                present++;
            } else if ("Absent".equals(status)) {
                absent++;
            } else {
                notMarked++;
            }
        }

        totalLabel.setText("Total Students: " + total);
        presentLabel.setText("Present: " + present);
        absentLabel.setText("Absent: " + absent);
        notMarkedLabel.setText("Not Marked: " + notMarked);
    }

    private JLabel createSummaryLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(DARK);

        return label;
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);
        button.setBackground(PINK);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Attendance Management",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
