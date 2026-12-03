
package coaching.database;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date;
import java.time.LocalDate;

public class FeeDAO {

    // ==========================================
    // INSERT FEE RECORD
    // ==========================================

    public int insertFeeRecord(
            Connection connection,
            String studentId,
            double baseFee,
            double discountPercentage,
            double finalFee,
            double amountPaid) throws SQLException {

        double balance = finalFee - amountPaid;

        String paymentStatus = getPaymentStatus(
                finalFee, amountPaid
        );

        String sql = "INSERT INTO fee_records "
                + "(student_id, base_fee, discount_percentage, "
                + "final_fee, amount_paid, balance, payment_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, studentId);
            ps.setBigDecimal(2, BigDecimal.valueOf(baseFee));
            ps.setBigDecimal(3, BigDecimal.valueOf(discountPercentage));
            ps.setBigDecimal(4, BigDecimal.valueOf(finalFee));
            ps.setBigDecimal(5, BigDecimal.valueOf(amountPaid));
            ps.setBigDecimal(6, BigDecimal.valueOf(balance));
            ps.setString(7, paymentStatus);

            int rows = ps.executeUpdate();

            if (rows != 1) {
                throw new SQLException("Fee record could not be inserted.");
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {
                    return keys.getInt(1);
                }

                throw new SQLException(
                        "Could not retrieve generated fee ID."
                );
            }
        }
    }

    // ==========================================
    // INSERT PAYMENT HISTORY
    // ==========================================

    public boolean insertPayment(
            Connection connection,
            int feeId,
            double amount,
            String paymentMode) throws SQLException {

        if (amount <= 0) {
            throw new IllegalArgumentException(
                    "Payment must be greater than zero."
            );
        }

        if (paymentMode == null || paymentMode.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Payment mode cannot be empty."
            );
        }

        String sql = "INSERT INTO fee_payments "
                + "(fee_id, amount, payment_date, payment_mode) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, feeId);
            ps.setBigDecimal(2, BigDecimal.valueOf(amount));
            ps.setDate(3, Date.valueOf(LocalDate.now()));
            ps.setString(4, paymentMode.trim());

            return ps.executeUpdate() == 1;
        }
    }

    // ==========================================
    // UPDATE FEE AFTER ADDITIONAL PAYMENT
    // ==========================================

    public boolean updateFeeAfterPayment(
            Connection connection,
            int feeId,
            double newAmountPaid,
            double finalFee) throws SQLException {

        double balance = finalFee - newAmountPaid;

        if (balance < 0) {
            throw new IllegalArgumentException(
                    "Payment cannot exceed the final fee."
            );
        }

        String paymentStatus = getPaymentStatus(
                finalFee, newAmountPaid
        );

        String sql = "UPDATE fee_records "
                + "SET amount_paid = ?, balance = ?, payment_status = ? "
                + "WHERE fee_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setBigDecimal(1, BigDecimal.valueOf(newAmountPaid));
            ps.setBigDecimal(2, BigDecimal.valueOf(balance));
            ps.setString(3, paymentStatus);
            ps.setInt(4, feeId);

            return ps.executeUpdate() == 1;
        }
    }

    // ==========================================
    // GET FEE ID USING STUDENT ID
    // ==========================================

    public int getFeeId(
            Connection connection,
            String studentId) throws SQLException {

        String sql = "SELECT fee_id FROM fee_records "
                + "WHERE student_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("fee_id");
                }

                throw new SQLException(
                        "Fee record not found for student: " + studentId
                );
            }
        }
    }

    // ==========================================
    // GET PAYMENT STATUS
    // ==========================================

    private String getPaymentStatus(
            double finalFee,
            double amountPaid) {

        if (amountPaid <= 0) {
            return "UNPAID";
        }

        if (amountPaid >= finalFee) {
            return "PAID";
        }

        return "PARTIAL";
    }

public void displayFeeDetailsAndPaymentHistory(
        Connection connection, String studentId) throws SQLException {

    String feeSql = "SELECT fee_id, base_fee, discount_percentage, "
            + "final_fee, amount_paid, balance, payment_status "
            + "FROM fee_records WHERE student_id = ?";

    try (PreparedStatement ps = connection.prepareStatement(feeSql)) {

        ps.setString(1, studentId);

        try (ResultSet rs = ps.executeQuery()) {

            if (!rs.next()) {
                System.out.println("No fee record found for Student ID: " + studentId);
                return;
            }

            int feeId = rs.getInt("fee_id");

            System.out.println("\n========== FEE DETAILS ==========");
            System.out.println("Student ID: " + studentId);
            System.out.println("Base Fee: ₹" + rs.getDouble("base_fee"));
            System.out.println("Discount: " + rs.getDouble("discount_percentage") + "%");
            System.out.println("Final Fee: ₹" + rs.getDouble("final_fee"));
            System.out.println("Amount Paid: ₹" + rs.getDouble("amount_paid"));
            System.out.println("Balance: ₹" + rs.getDouble("balance"));
            System.out.println("Payment Status: " + rs.getString("payment_status"));
            System.out.println("=================================");

            displayPaymentHistory(connection, feeId);
        }
    }
}

private void displayPaymentHistory(Connection connection, int feeId)
        throws SQLException {

    String paymentSql = "SELECT payment_id, amount, payment_date, payment_mode "
            + "FROM fee_payments WHERE fee_id = ? "
            + "ORDER BY payment_date, payment_id";

    try (PreparedStatement ps = connection.prepareStatement(paymentSql)) {

        ps.setInt(1, feeId);

        try (ResultSet rs = ps.executeQuery()) {

            System.out.println("\n========== PAYMENT HISTORY ==========");

            boolean found = false;

            while (rs.next()) {
                found = true;

                System.out.println("\nPayment ID: " + rs.getInt("payment_id"));
                System.out.println("Amount: ₹" + rs.getDouble("amount"));
                System.out.println("Date: " + rs.getDate("payment_date"));
                System.out.println("Mode: " + rs.getString("payment_mode"));
            }

            if (!found) {
                System.out.println("No payments recorded yet.");
            }

            System.out.println("\n=====================================");
        }
    }
}

}
