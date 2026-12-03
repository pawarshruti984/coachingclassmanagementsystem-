
package coaching.main;

import coaching.database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseReadTest {

    public static void main(String[] args) {

        System.out.println("==================================");
        System.out.println(" COACHING MANAGEMENT SYSTEM");
        System.out.println(" DATABASE RETRIEVAL TEST");
        System.out.println("==================================");

        // Retrieve student, enrollment and fee details
        displayStudentRecords();

        // Retrieve payment history separately
        displayPaymentHistory();
    }

    // ==========================================
    // 1. DISPLAY STUDENT, ENROLLMENT AND FEE DATA
    // ==========================================

    public static void displayStudentRecords() {

        String sql = """
            SELECT
                s.student_id,
                s.student_name,
                s.age,
                s.phone,
                s.email,
                e.class_level,
                e.board,
                e.course_name,
                f.base_fee,
                f.discount_percentage,
                f.final_fee,
                f.amount_paid,
                f.balance,
                f.payment_status
            FROM students s
            LEFT JOIN student_enrollments e
                ON s.student_id = e.student_id
            LEFT JOIN fee_records f
                ON s.student_id = f.student_id
            ORDER BY s.student_id
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\nDATABASE CONNECTION SUCCESSFUL!");
            System.out.println("\n========== STUDENT RECORDS ==========");

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println("\n----------------------------------");

                System.out.println("Student ID: "
                        + rs.getString("student_id"));

                System.out.println("Name: "
                        + rs.getString("student_name"));

                System.out.println("Age: "
                        + rs.getInt("age"));

                System.out.println("Phone: "
                        + rs.getString("phone"));

                System.out.println("Email: "
                        + rs.getString("email"));

                System.out.println("Class: "
                        + rs.getInt("class_level"));

                System.out.println("Board: "
                        + rs.getString("board"));

                System.out.println("Course: "
                        + rs.getString("course_name"));

                System.out.println("Base Fee: "
                        + rs.getBigDecimal("base_fee"));

                System.out.println("Discount: "
                        + rs.getBigDecimal("discount_percentage") + "%");

                System.out.println("Final Fee: "
                        + rs.getBigDecimal("final_fee"));

                System.out.println("Amount Paid: "
                        + rs.getBigDecimal("amount_paid"));

                System.out.println("Balance: "
                        + rs.getBigDecimal("balance"));

                System.out.println("Payment Status: "
                        + rs.getString("payment_status"));
            }

            if (!found) {
                System.out.println("No student records found.");
            }

            System.out.println("\nSTUDENT RETRIEVAL COMPLETED!");

        } catch (SQLException e) {

            System.out.println("ERROR RETRIEVING STUDENT RECORDS!");
            e.printStackTrace();
        }
    }

    // ==========================================
    // 2. DISPLAY PAYMENT HISTORY
    // ==========================================

    public static void displayPaymentHistory() {

        String sql = """
            SELECT
                s.student_id,
                s.student_name,
                fp.amount,
                fp.payment_date,
                fp.payment_mode
            FROM fee_payments fp
            JOIN fee_records fr
                ON fp.fee_id = fr.fee_id
            JOIN students s
                ON fr.student_id = s.student_id
            ORDER BY fp.payment_date, fp.payment_id
            """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n\n========== PAYMENT HISTORY ==========");

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println("\n----------------------------------");

                System.out.println("Student ID: "
                        + rs.getString("student_id"));

                System.out.println("Student Name: "
                        + rs.getString("student_name"));

                System.out.println("Payment Amount: "
                        + rs.getBigDecimal("amount"));

                System.out.println("Payment Date: "
                        + rs.getDate("payment_date"));

                System.out.println("Payment Mode: "
                        + rs.getString("payment_mode"));
            }

            if (!found) {
                System.out.println("No payment records found.");
            }

            System.out.println("\nPAYMENT HISTORY RETRIEVAL COMPLETED!");

        } catch (SQLException e) {

            System.out.println("ERROR RETRIEVING PAYMENT HISTORY!");
            e.printStackTrace();
        }
    }
}
