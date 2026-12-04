
package coaching.gui;

import coaching.database.DBConnection;
import coaching.service.TeacherService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.YearMonth;
import java.util.concurrent.ExecutionException;

public class PayrollManagementPanel extends JPanel {

    private final Color BACKGROUND = new Color(255, 245, 248);
    private final Color PRIMARY = new Color(217, 130, 165);
    private final Color DARK_TEXT = new Color(112, 68, 86);
    private final Color SECONDARY = new Color(145, 115, 128);
    private final Color BORDER = new Color(244, 218, 228);

    private JTextField monthField;
    private JTextField bonusField;
    private JTextField deductionsField;

    private JButton generateButton;

    private JTable payrollTable;
    private DefaultTableModel tableModel;

    private JLabel totalLabel;
    private JLabel salaryLabel;

    private JComboBox<String> monthFilter;
    private boolean updatingMonthFilter = false;

    private final TeacherService teacherService = new TeacherService();

    public PayrollManagementPanel() {

        setLayout(new BorderLayout(18, 18));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        loadMonthOptions();
        loadPayrollRecords();
    }

    // ================= HEADER =================

    private JPanel createHeader() {

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Payroll Management");
        heading.setFont(new Font("Arial", Font.BOLD, 30));
        heading.setForeground(DARK_TEXT);

        JLabel subtitle = new JLabel(
                "Generate monthly salaries and view payroll records");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));
        subtitle.setForeground(SECONDARY);

        panel.add(heading);
        panel.add(Box.createVerticalStrut(7));
        panel.add(subtitle);

        return panel;
    }

    // ================= MAIN CONTENT =================

    private JPanel createMainContent() {

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setOpaque(false);

        main.add(createGenerationPanel(), BorderLayout.NORTH);
        main.add(createRecordsPanel(), BorderLayout.CENTER);
        main.add(createSummaryPanel(), BorderLayout.SOUTH);

        return main;
    }

    // ================= GENERATE PAYROLL =================

    private JPanel createGenerationPanel() {

        JPanel panel = createCard();
        panel.setLayout(new BorderLayout(12, 15));

        JLabel title = new JLabel("Generate Monthly Payroll");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(DARK_TEXT);

        JPanel fields = new JPanel(new GridLayout(1, 3, 18, 5));
        fields.setOpaque(false);

        monthField = new JTextField(YearMonth.now().toString());
        bonusField = new JTextField("0");
        deductionsField = new JTextField("0");

        fields.add(createField(
                "Payroll Month (YYYY-MM)", monthField));

        fields.add(createField(
                "Bonus for each teacher (₹)", bonusField));

        fields.add(createField(
                "Deductions for each teacher (₹)", deductionsField));

        generateButton = createButton("Generate Payroll");

        JButton refreshButton = createButton("Refresh Records");

        generateButton.addActionListener(e -> generatePayroll());

        refreshButton.addActionListener(e -> {
            loadMonthOptions();
            loadPayrollRecords();
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        buttons.setOpaque(false);

        buttons.add(generateButton);
        buttons.add(refreshButton);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        center.add(fields);
        center.add(Box.createVerticalStrut(18));
        center.add(buttons);

        panel.add(title, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);

        panel.setPreferredSize(new Dimension(900, 205));

        return panel;
    }

    // ================= PAYROLL RECORDS =================

    private JPanel createRecordsPanel() {

        JPanel panel = createCard();
        panel.setLayout(new BorderLayout(10, 12));

        JLabel title = new JLabel("Payroll Records");
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(DARK_TEXT);

        // Month filter
        monthFilter = new JComboBox<>();
        monthFilter.setFont(new Font("Arial", Font.PLAIN, 13));
        monthFilter.setPreferredSize(new Dimension(150, 32));

        monthFilter.addActionListener(e -> {
            if (!updatingMonthFilter) {
                loadPayrollRecords();
            }
        });

        JLabel filterLabel = new JLabel("Filter by Month:");
        filterLabel.setFont(new Font("Arial", Font.BOLD, 13));
        filterLabel.setForeground(DARK_TEXT);

        JPanel filterPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setOpaque(false);

        filterPanel.add(filterLabel);
        filterPanel.add(monthFilter);

        JPanel topPanel = new JPanel();
        topPanel.setOpaque(false);
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        topPanel.add(title);
        topPanel.add(Box.createVerticalStrut(10));
        topPanel.add(filterPanel);

        String[] columns = {
                "Payroll ID",
                "Teacher ID",
                "Teacher Name",
                "Month",
                "Basic Salary (₹)",
                "Bonus (₹)",
                "Deductions (₹)",
                "Net Salary (₹)",
                "Generated Date",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        payrollTable = new JTable(tableModel);
        payrollTable.setRowHeight(30);
        payrollTable.setFont(new Font("Arial", Font.PLAIN, 13));

        payrollTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 12));

        payrollTable.getTableHeader().setBackground(
                new Color(248, 221, 231));

        payrollTable.getTableHeader().setForeground(DARK_TEXT);

        JScrollPane scrollPane = new JScrollPane(payrollTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ================= SUMMARY =================

    private JPanel createSummaryPanel() {

        JPanel panel = createCard();
        panel.setLayout(new GridLayout(1, 2, 20, 5));

        totalLabel = createSummaryLabel("Total Records: 0");

        salaryLabel = createSummaryLabel(
                "Total Net Salary: ₹0.00");

        panel.add(totalLabel);
        panel.add(salaryLabel);

        return panel;
    }

    // ================= CARD DESIGN =================

    private JPanel createCard() {

        JPanel panel = new JPanel();

        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        return panel;
    }

    private JPanel createField(String label, JTextField field) {

        JPanel panel = new JPanel(new BorderLayout(5, 7));
        panel.setOpaque(false);

        JLabel text = new JLabel(label);
        text.setFont(new Font("Arial", Font.BOLD, 13));
        text.setForeground(DARK_TEXT);

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(180, 34));

        panel.add(text, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(165, 38));

        return button;
    }

    private JLabel createSummaryLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(new Font("Arial", Font.BOLD, 16));
        label.setForeground(DARK_TEXT);

        return label;
    }

    // ================= LOAD AVAILABLE MONTHS =================

    private void loadMonthOptions() {

        if (monthFilter == null) {
            return;
        }

        String previousSelection =
                (String) monthFilter.getSelectedItem();

        updatingMonthFilter = true;

        monthFilter.removeAllItems();
        monthFilter.addItem("All Months");

        String sql =
                "SELECT DISTINCT pay_month "
                + "FROM payroll_records "
                + "ORDER BY pay_month DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                monthFilter.addItem(rs.getString("pay_month"));
            }

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load payroll months:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        if (previousSelection != null) {

            monthFilter.setSelectedItem(previousSelection);

            if (monthFilter.getSelectedIndex() == -1) {
                monthFilter.setSelectedIndex(0);
            }

        } else {
            monthFilter.setSelectedIndex(0);
        }

        updatingMonthFilter = false;
    }

    // ================= GENERATE PAYROLL =================

    private void generatePayroll() {

        String month = monthField.getText().trim();

        double bonus;
        double deductions;

        try {

            bonus = Double.parseDouble(bonusField.getText().trim());

            deductions = Double.parseDouble(
                    deductionsField.getText().trim());

            if (!month.matches("\\d{4}-(0[1-9]|1[0-2])")) {

                JOptionPane.showMessageDialog(
                        this,
                        "Enter month in YYYY-MM format."
                );

                return;
            }

            if (bonus < 0 || deductions < 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Bonus and deductions cannot be negative."
                );

                return;
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Enter valid numeric values."
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Generate payroll for all active teachers for "
                        + month + "?",
                "Confirm Payroll",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        generateButton.setEnabled(false);
        generateButton.setText("Processing...");

        SwingWorker<String, Void> worker = new SwingWorker<>() {

            @Override
            protected String doInBackground() throws Exception {

                return teacherService.processMonthlyPayroll(
                        month, bonus, deductions);
            }

            @Override
            protected void done() {

                generateButton.setEnabled(true);
                generateButton.setText("Generate Payroll");

                try {

                    String result = get();

                    loadMonthOptions();

                    monthFilter.setSelectedItem(month);

                    loadPayrollRecords();

                    JOptionPane.showMessageDialog(
                            PayrollManagementPanel.this,
                            result,
                            "Payroll Result",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } catch (InterruptedException ex) {

                    Thread.currentThread().interrupt();

                    JOptionPane.showMessageDialog(
                            PayrollManagementPanel.this,
                            "Payroll operation was interrupted."
                    );

                } catch (ExecutionException ex) {

                    Throwable cause = ex.getCause();

                    String message = cause == null
                            ? ex.getMessage()
                            : cause.getMessage();

                    JOptionPane.showMessageDialog(
                            PayrollManagementPanel.this,
                            "Payroll could not be generated:\n" + message,
                            "Payroll Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    // ================= LOAD PAYROLL RECORDS =================

    private void loadPayrollRecords() {

        if (tableModel == null) {
            return;
        }

        tableModel.setRowCount(0);

        String selectedMonth =
                monthFilter == null
                        ? "All Months"
                        : (String) monthFilter.getSelectedItem();

        boolean filterByMonth =
                selectedMonth != null
                        && !selectedMonth.equals("All Months");

        String sql =
                "SELECT p.payroll_id, p.teacher_id, t.teacher_name, "
                + "p.pay_month, p.basic_salary, p.bonus, p.deductions, "
                + "p.net_salary, p.payment_date, p.payroll_status "
                + "FROM payroll_records p "
                + "JOIN teachers t ON p.teacher_id = t.teacher_id ";

        if (filterByMonth) {
            sql += "WHERE p.pay_month = ? ";
        }

        sql += "ORDER BY p.pay_month DESC, p.teacher_id";

        double totalSalary = 0;
        int totalRecords = 0;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            if (filterByMonth) {
                statement.setString(1, selectedMonth);
            }

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    double netSalary = rs.getDouble("net_salary");

                    totalSalary += netSalary;
                    totalRecords++;

                    tableModel.addRow(new Object[]{
                            rs.getInt("payroll_id"),
                            rs.getInt("teacher_id"),
                            rs.getString("teacher_name"),
                            rs.getString("pay_month"),
                            rs.getDouble("basic_salary"),
                            rs.getDouble("bonus"),
                            rs.getDouble("deductions"),
                            netSalary,
                            rs.getDate("payment_date"),
                            rs.getString("payroll_status")
                    });
                }
            }

            totalLabel.setText(
                    "Total Records: " + totalRecords);

            salaryLabel.setText(
                    String.format(
                            "Total Net Salary: ₹%.2f",
                            totalSalary
                    )
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load payroll records:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
