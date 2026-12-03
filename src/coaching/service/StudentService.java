
package coaching.service;

import coaching.database.DBConnection;
import coaching.database.StudentDAO;
import coaching.database.EnrollmentDAO;
import coaching.database.FeeDAO;

import coaching.model.Student;
import coaching.model.CourseType;

import java.sql.Connection;
import java.sql.SQLException;

public class StudentService {

    private final StudentDAO studentDAO = new StudentDAO();
    private final EnrollmentDAO enrollmentDAO = new EnrollmentDAO();
    private final FeeDAO feeDAO = new FeeDAO();

    // ==========================================
    // REGISTER STUDENT USING JDBC
    // ==========================================

    public int registerStudent(
            Student student,
            int age,
            String email,
            double baseFee,
            double discountPercentage,
            double finalFee,
            double initialPayment,
            String paymentMode) throws SQLException {

        // Basic validation
        if (student == null) {
            throw new IllegalArgumentException(
                    "Student details cannot be empty."
            );
        }

        if (age < 5 || age > 100) {
            throw new IllegalArgumentException(
                    "Enter a valid student age."
            );
        }

        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException(
                    "Enter a valid email address."
            );
        }

        if (student.getStandards() == null ||
                student.getStandards().isEmpty()) {
            throw new IllegalArgumentException(
                    "Select at least one class."
            );
        }

        if (student.getEnrolledCourses() == null ||
                student.getEnrolledCourses().isEmpty()) {
            throw new IllegalArgumentException(
                    "Select at least one course."
            );
        }

        if (baseFee < 0 || finalFee < 0 ||
                discountPercentage < 0 ||
                discountPercentage > 100) {
            throw new IllegalArgumentException(
                    "Invalid fee or discount details."
            );
        }

        if (initialPayment < 0 || initialPayment > finalFee) {
            throw new IllegalArgumentException(
                    "Initial payment must be between zero and the final fee."
            );
        }

        if (initialPayment > 0 &&
                (paymentMode == null ||
                 paymentMode.trim().isEmpty())) {
            throw new IllegalArgumentException(
                    "Select a payment mode."
            );
        }

        // Connect to MariaDB and start transaction
        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                String studentId = student.getId();

                // 1. Check duplicate student ID
                if (studentDAO.studentExists(
                        connection, studentId)) {

                    throw new IllegalArgumentException(
                            "Student ID already exists: " + studentId
                    );
                }

                // 2. Insert student personal details
                boolean studentInserted =
                        studentDAO.insertStudent(
    connection,
    studentId,
    student.getName(),
    age,
    student.getPhone(),
    email,
    student.getSchoolName()
);

                if (!studentInserted) {
                    throw new SQLException(
                            "Student registration failed."
                    );
                }

                // 3. Insert all class and course enrollments
                for (int standard : student.getStandards()) {

                    for (CourseType course :
                            student.getEnrolledCourses()) {

                        boolean enrollmentInserted =
                                enrollmentDAO.insertEnrollment(
                                        connection,
                                        studentId,
                                        standard,
                                        student.getBoard().name(),
                                        course.getDisplayName()
                                );

                        if (!enrollmentInserted) {
                            throw new SQLException(
                                    "Enrollment insertion failed."
                            );
                        }
                    }
                }

                // 4. Insert fee record
                int feeId = feeDAO.insertFeeRecord(
                        connection,
                        studentId,
                        baseFee,
                        discountPercentage,
                        finalFee,
                        initialPayment
                );

                // 5. Save initial payment history
                if (initialPayment > 0) {

                    boolean paymentInserted =
                            feeDAO.insertPayment(
                                    connection,
                                    feeId,
                                    initialPayment,
                                    paymentMode
                            );

                    if (!paymentInserted) {
                        throw new SQLException(
                                "Initial payment could not be saved."
                        );
                    }
                }

                // 6. Save all changes together
                connection.commit();

                return feeId;

            } catch (SQLException | RuntimeException e) {

                // Undo all inserts if any operation fails
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }

    // ==========================================
    // RECORD ADDITIONAL FEE PAYMENT
    // ==========================================

    public void recordFeePayment(
            String studentId,
            double paymentAmount,
            String paymentMode) throws SQLException {

        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Student ID cannot be empty."
            );
        }

        if (paymentAmount <= 0) {
            throw new IllegalArgumentException(
                    "Payment must be greater than zero."
            );
        }

        if (paymentMode == null || paymentMode.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Payment mode cannot be empty."
            );
        }

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                int feeId = feeDAO.getFeeId(
                        connection, studentId
                );

                // Read current fee details
                String sql = "SELECT final_fee, amount_paid "
                        + "FROM fee_records WHERE fee_id = ? "
                        + "FOR UPDATE";

                double finalFee;
                double currentPaid;

                try (java.sql.PreparedStatement ps =
                             connection.prepareStatement(sql)) {

                    ps.setInt(1, feeId);

                    try (java.sql.ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Fee record not found."
                            );
                        }

                        finalFee = rs.getDouble("final_fee");
                        currentPaid = rs.getDouble("amount_paid");
                    }
                }

                double newAmountPaid = currentPaid + paymentAmount;

                if (paymentAmount > finalFee - currentPaid) {
                    throw new IllegalArgumentException(
                            "Payment exceeds outstanding balance."
                    );
                }

                // Insert payment history
                boolean paymentInserted =
                        feeDAO.insertPayment(
                                connection,
                                feeId,
                                paymentAmount,
                                paymentMode
                        );

                if (!paymentInserted) {
                    throw new SQLException(
                            "Payment history could not be saved."
                    );
                }

                // Update total paid and remaining balance
                boolean feeUpdated =
                        feeDAO.updateFeeAfterPayment(
                                connection,
                                feeId,
                                newAmountPaid,
                                finalFee
                        );

                if (!feeUpdated) {
                    throw new SQLException(
                            "Fee record could not be updated."
                    );
                }

                connection.commit();

                System.out.println(
                        "Payment successfully saved in database."
                );

            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                throw e;
            }
        }
    }

public void displayAllStudents() throws SQLException {

    try (Connection connection = DBConnection.getConnection()) {

        studentDAO.displayAllStudents(connection);

    }
}
public void searchStudentById(String studentId) throws SQLException {

    try (Connection connection = DBConnection.getConnection()) {
        studentDAO.searchStudentById(connection, studentId);
    }
}

public void displayFeeDetailsAndPaymentHistory(String studentId)
        throws SQLException {

    try (Connection connection = DBConnection.getConnection()) {

        feeDAO.displayFeeDetailsAndPaymentHistory(connection, studentId);

    }
}

}
