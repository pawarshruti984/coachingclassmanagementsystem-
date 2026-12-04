
package coaching.service;

import coaching.database.DBConnection;
import coaching.database.TeacherDAO;
import coaching.database.PayrollDAO;
import coaching.model.Teacher;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ExecutionException;

public class TeacherService {

    private final TeacherDAO teacherDAO = new TeacherDAO();
    private final PayrollDAO payrollDAO = new PayrollDAO();

    // Register new teacher
    public int registerTeacher(
            String name,
            String phone,
            String subject,
            double monthlySalary) throws SQLException {

        if (name == null || name.trim().isEmpty()
                || phone == null || phone.trim().isEmpty()
                || subject == null || subject.trim().isEmpty()
                || monthlySalary <= 0) {

            throw new IllegalArgumentException(
                    "Enter valid teacher details and salary.");
        }

        Teacher teacher = new Teacher(
                0, name.trim(), phone.trim(),
                subject.trim(), monthlySalary);

        try (Connection connection = DBConnection.getConnection()) {
            return teacherDAO.insertTeacher(connection, teacher);
        }
    }

    // Get all active teachers
    public List<Teacher> getAllTeachers() throws SQLException {

        try (Connection connection = DBConnection.getConnection()) {
            return teacherDAO.getAllTeachers(connection);
        }
    }

    // Search active teacher
    public Teacher searchTeacher(int teacherId) throws SQLException {

        try (Connection connection = DBConnection.getConnection()) {
            return teacherDAO.searchTeacher(connection, teacherId);
        }
    }

    // Deactivate teacher without deleting database history
    public boolean deactivateTeacher(int teacherId) throws SQLException {

        if (teacherId <= 0) {
            throw new IllegalArgumentException("Invalid Teacher ID.");
        }

        try (Connection connection = DBConnection.getConnection()) {
            return teacherDAO.deactivateTeacher(connection, teacherId);
        }
    }

    // View inactive teachers
    public List<Teacher> getInactiveTeachers() throws SQLException {

        try (Connection connection = DBConnection.getConnection()) {
            return teacherDAO.getInactiveTeachers(connection);
        }
    }

    // Process monthly payroll using multithreading
    public String processMonthlyPayroll(
            String payMonth,
            double bonus,
            double deductions) throws Exception {

        if (payMonth == null
                || !payMonth.matches("\\d{4}-(0[1-9]|1[0-2])")) {

            throw new IllegalArgumentException(
                    "Month must be in YYYY-MM format.");
        }

        if (bonus < 0 || deductions < 0) {
            throw new IllegalArgumentException(
                    "Bonus and deductions cannot be negative.");
        }

        List<Teacher> teachers = getAllTeachers();

        if (teachers.isEmpty()) {
            throw new IllegalStateException(
                    "No active teachers found.");
        }

        for (Teacher teacher : teachers) {

            if (teacher.getMonthlySalary() + bonus - deductions < 0) {
                throw new IllegalArgumentException(
                        "Deductions exceed salary for "
                                + teacher.getName());
            }
        }

        ExecutorService executor = Executors.newFixedThreadPool(3);
        List<Future<String>> results = new ArrayList<>();

        int generated = 0;
        int skipped = 0;

        try {

            for (Teacher teacher : teachers) {

                Callable<String> task = () -> {

                    try (Connection connection =
                                 DBConnection.getConnection()) {

                        payrollDAO.insertPayroll(
                                connection,
                                Integer.parseInt(teacher.getId()),
                                payMonth,
                                teacher.getMonthlySalary(),
                                bonus,
                                deductions
                        );

                        double netSalary =
                                teacher.getMonthlySalary()
                                        + bonus - deductions;

                        return "GENERATED: " + teacher.getName()
                                + " | Net Salary: ₹" + netSalary;

                    } catch (SQLException e) {

                        if (e.getErrorCode() == 1062
                                || (e.getSQLState() != null
                                && e.getSQLState().startsWith("23"))) {

                            return "SKIPPED: " + teacher.getName()
                                    + " already has payroll for "
                                    + payMonth;
                        }

                        throw e;
                    }
                };

                results.add(executor.submit(task));
            }

            StringBuilder report = new StringBuilder();

            report.append("Payroll Month: ")
                    .append(payMonth).append("\n\n");

            for (Future<String> future : results) {

                try {

                    String message = future.get();
                    report.append(message).append("\n");

                    if (message.startsWith("GENERATED:")) {
                        generated++;
                    } else {
                        skipped++;
                    }

                } catch (ExecutionException e) {

                    Throwable cause = e.getCause();

                    throw new Exception(
                            cause == null
                                    ? e.getMessage()
                                    : cause.getMessage(),
                            cause == null ? e : cause);
                }
            }

            report.append("\nGenerated: ").append(generated);
            report.append("\nSkipped: ").append(skipped);

            return report.toString();

        } finally {
            executor.shutdown();
        }
    }
}
