
package coaching.gui;

import coaching.service.StudentService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class FeeManagementPanel extends JPanel {

    // Baby pink theme
    private final Color PINK = new Color(217, 130, 165);
    private final Color BACKGROUND = new Color(255, 245, 248);
    private final Color DARK = new Color(112, 68, 86);
    private final Color BORDER = new Color(244, 218, 228);
    private final Color LIGHT_PINK = new Color(248, 221, 231);

    private final StudentService studentService = new StudentService();

    private JTextField studentIdField;
    private JTextField paymentAmountField;
    private JComboBox<String> paymentModeBox;

    private JLabel nameLabel;
    private JLabel baseFeeLabel;
    private JLabel discountLabel;
    private JLabel finalFeeLabel;
    private JLabel paidLabel;
    private JLabel balanceLabel;
    private JLabel statusLabel;

    private JTable paymentTable;
    private DefaultTableModel tableModel;

    private int currentFeeId = -1;
    private String currentStudentId = "";
    private double currentBalance = 0;

    public FeeManagementPanel() {

        setLayout(new BorderLayout(18, 18));
        setBackground(BACKGROUND);

        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(18, 18));
        content.setOpaque(false);

        content.add(createStudentDetails(), BorderLayout.NORTH);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 18, 0));
        bottom.setOpaque(false);

        bottom.add(createPaymentForm());
        bottom.add(createPaymentHistory());

        content.add(bottom, BorderLayout.CENTER);

        add(content, BorderLayout.CENTER);
    }

    // HEADER
    private JPanel createHeader() {

        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("Fee Management");
        heading.setFont(new Font("Arial", Font.BOLD, 27));
        heading.setForeground(DARK);

        JLabel subtitle = new JLabel(
                "Track student fees, installments and payment history");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(145, 115, 128));

        panel.add(heading);
        panel.add(Box.createVerticalStrut(6));
        panel.add(subtitle);

        return panel;
    }

    // STUDENT DETAILS
    private JPanel createStudentDetails() {

        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JLabel heading = new JLabel("Find Student Fee Details");
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        heading.setForeground(DARK);

        studentIdField = new JTextField(15);
        studentIdField.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton searchButton = createButton("Search Student");

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);

        searchPanel.add(new JLabel("Student ID:"));
        searchPanel.add(studentIdField);
        searchPanel.add(searchButton);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        top.add(heading, BorderLayout.NORTH);
        top.add(searchPanel, BorderLayout.SOUTH);

        panel.add(top, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridLayout(2, 4, 15, 12));
        details.setOpaque(false);
        details.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        nameLabel = createDetailLabel("Student: --");
        baseFeeLabel = createDetailLabel("Base Fee: ₹0");
        discountLabel = createDetailLabel("Discount: 0%");
        finalFeeLabel = createDetailLabel("Final Fee: ₹0");
        paidLabel = createDetailLabel("Amount Paid: ₹0");
        balanceLabel = createDetailLabel("Balance: ₹0");
        statusLabel = createDetailLabel("Status: --");

        details.add(nameLabel);
        details.add(baseFeeLabel);
        details.add(discountLabel);
        details.add(finalFeeLabel);
        details.add(paidLabel);
        details.add(balanceLabel);
        details.add(statusLabel);

        panel.add(details, BorderLayout.CENTER);

        searchButton.addActionListener(e -> searchStudent());
        studentIdField.addActionListener(e -> searchStudent());

        return panel;
    }

    // PAYMENT FORM
    private JPanel createPaymentForm() {

        JPanel panel = new JPanel(new BorderLayout(12, 15));
        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(22, 22, 22, 22)
        ));

        // Heading
        JLabel heading = new JLabel("Record New Payment");
        heading.setFont(new Font("Arial", Font.BOLD, 20));
        heading.setForeground(DARK);

        panel.add(heading, BorderLayout.NORTH);

        // Input fields
        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));

        JLabel amountLabel = new JLabel("Payment Amount (₹)");
        styleFieldLabel(amountLabel);

        paymentAmountField = new JTextField();
        styleTextField(paymentAmountField);

        JLabel modeLabel = new JLabel("Payment Mode");
        styleFieldLabel(modeLabel);

        paymentModeBox = new JComboBox<>(
                new String[]{"Cash", "UPI", "Online"}
        );
        paymentModeBox.setFont(new Font("Arial", Font.PLAIN, 14));
        paymentModeBox.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 38)
        );

        fields.add(amountLabel);
        fields.add(Box.createVerticalStrut(8));
        fields.add(paymentAmountField);
        fields.add(Box.createVerticalStrut(22));
        fields.add(modeLabel);
        fields.add(Box.createVerticalStrut(8));
        fields.add(paymentModeBox);

        panel.add(fields, BorderLayout.CENTER);

        // Dedicated bottom section: button is always visible
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        JButton payButton = createButton("RECORD PAYMENT");
        payButton.setFont(new Font("Arial", Font.BOLD, 15));
        payButton.setPreferredSize(new Dimension(250, 45));
        payButton.setMinimumSize(new Dimension(250, 45));
        payButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        payButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        payButton.addActionListener(e -> recordPayment());

        JLabel note = new JLabel(
                "<html><center>Payments are saved in the database.<br>" +
                "The remaining balance updates automatically.</center></html>"
        );
        note.setForeground(new Color(145, 115, 128));
        note.setFont(new Font("Arial", Font.PLAIN, 12));
        note.setAlignmentX(Component.CENTER_ALIGNMENT);

        bottom.add(payButton);
        bottom.add(Box.createVerticalStrut(15));
        bottom.add(note);

        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    // PAYMENT HISTORY
    private JPanel createPaymentHistory() {

        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        JLabel heading = new JLabel("Payment History");
        heading.setFont(new Font("Arial", Font.BOLD, 20));
        heading.setForeground(DARK);

        panel.add(heading, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{
                        "Payment Date",
                        "Amount (₹)",
                        "Payment Mode"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        paymentTable = new JTable(tableModel);
        paymentTable.setRowHeight(30);
        paymentTable.setFont(new Font("Arial", Font.PLAIN, 13));

        paymentTable.getTableHeader().setBackground(LIGHT_PINK);
        paymentTable.getTableHeader().setForeground(DARK);
        paymentTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        panel.add(new JScrollPane(paymentTable), BorderLayout.CENTER);

        return panel;
    }

    // SEARCH STUDENT
    private void searchStudent() {

        String id = studentIdField.getText().trim();

        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this, "Please enter a Student ID."
            );
            return;
        }

        String sql =
                "SELECT s.student_name, f.fee_id, f.base_fee, " +
                "f.discount_percentage, f.final_fee, " +
                "f.amount_paid, f.balance, f.payment_status " +
                "FROM students s " +
                "JOIN fee_records f ON s.student_id = f.student_id " +
                "WHERE s.student_id = ?";

        try (Connection connection =
                     coaching.database.DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    currentStudentId = id;
                    currentFeeId = rs.getInt("fee_id");
                    currentBalance = rs.getDouble("balance");

                    nameLabel.setText(
                            "Student: " + rs.getString("student_name")
                    );

                    baseFeeLabel.setText(
                            "Base Fee: ₹" + rs.getDouble("base_fee")
                    );

                    discountLabel.setText(
                            "Discount: " +
                            rs.getDouble("discount_percentage") + "%"
                    );

                    finalFeeLabel.setText(
                            "Final Fee: ₹" + rs.getDouble("final_fee")
                    );

                    paidLabel.setText(
                            "Amount Paid: ₹" + rs.getDouble("amount_paid")
                    );

                    balanceLabel.setText(
                            "Balance: ₹" + currentBalance
                    );

                    statusLabel.setText(
                            "Status: " + rs.getString("payment_status")
                    );

                    loadPaymentHistory();

                } else {

                    clearDetails();

                    JOptionPane.showMessageDialog(
                            this,
                            "No fee record found for Student ID: " + id
                    );
                }
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Search failed: " + ex.getMessage()
            );
        }
    }

    // RECORD PAYMENT
    private void recordPayment() {

        try {

            if (currentFeeId == -1 || currentStudentId.isEmpty()) {
                throw new IllegalArgumentException(
                        "Search for a student before recording payment."
                );
            }

            if (currentBalance <= 0) {
                throw new IllegalArgumentException(
                        "This student's fees are already fully paid."
                );
            }

            String amountText = paymentAmountField.getText().trim();

            if (amountText.isEmpty()) {
                throw new IllegalArgumentException(
                        "Please enter the payment amount."
                );
            }

            double amount = Double.parseDouble(amountText);

            if (!Double.isFinite(amount) || amount <= 0) {
                throw new IllegalArgumentException(
                        "Payment amount must be greater than zero."
                );
            }

            if (amount > currentBalance) {
                throw new IllegalArgumentException(
                        "Payment cannot exceed the remaining balance of ₹"
                        + currentBalance
                );
            }

            String mode = paymentModeBox.getSelectedItem().toString();

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Record payment of ₹" + amount +
                    " for Student ID " + currentStudentId + "?",
                    "Confirm Payment",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            studentService.recordFeePayment(
                    currentStudentId, amount, mode
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Payment recorded successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            paymentAmountField.setText("");

            // Refresh fee details and payment history
            searchStudent();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid numeric amount."
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Invalid Payment",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Payment failed: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // LOAD PAYMENT HISTORY
    private void loadPaymentHistory() {

        tableModel.setRowCount(0);

        String sql =
                "SELECT payment_date, amount, payment_mode " +
                "FROM fee_payments " +
                "WHERE fee_id = ? " +
                "ORDER BY payment_date DESC, payment_id DESC";

        try (Connection connection =
                     coaching.database.DBConnection.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, currentFeeId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    tableModel.addRow(new Object[]{
                            rs.getDate("payment_date"),
                            rs.getDouble("amount"),
                            rs.getString("payment_mode")
                    });
                }
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load payment history: " + ex.getMessage()
            );
        }
    }

    // LABEL STYLE
    private JLabel createDetailLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(DARK);

        return label;
    }

    private void styleFieldLabel(JLabel label) {

        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void styleTextField(JTextField field) {

        field.setFont(new Font("Arial", Font.PLAIN, 14));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        field.setPreferredSize(new Dimension(250, 38));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    // BUTTON STYLE
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(PINK);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 13));

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(true);
        button.setOpaque(true);

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 38));

        return button;
    }

    // CLEAR DETAILS
    private void clearDetails() {

        currentFeeId = -1;
        currentStudentId = "";
        currentBalance = 0;

        nameLabel.setText("Student: --");
        baseFeeLabel.setText("Base Fee: ₹0");
        discountLabel.setText("Discount: 0%");
        finalFeeLabel.setText("Final Fee: ₹0");
        paidLabel.setText("Amount Paid: ₹0");
        balanceLabel.setText("Balance: ₹0");
        statusLabel.setText("Status: --");

        tableModel.setRowCount(0);
    }
}
