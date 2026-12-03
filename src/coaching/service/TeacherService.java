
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

public class TeacherService {

    private final TeacherDAO teacherDAO = new TeacherDAO();
    private final PayrollDAO payrollDAO = new PayrollDAO();

    // Register teacher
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

    // View all teachers
    public List<Teacher> getAllTeachers() throws SQLException {

        try (Connection connection = DBConnection.getConnection()) {
            return teacherDAO.getAllTeachers(connection);
        }
    }

    // Search teacher
    public Teacher searchTeacher(int teacherId) throws SQLException {

        try (Connection connection = DBConnection.getConnection()) {
            return teacherDAO.searchTeacher(connection, teacherId);
        }
    }

    // Process payroll concurrently
    public void processMonthlyPayroll(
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
            System.out.println("No active teachers found.");
            return;
        }

        ExecutorService executor =
                Executors.newFixedThreadPool(3);

        List<Future<String>> results = new ArrayList<>();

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

                        return "Teacher ID " + teacher.getId()
                                + " (" + teacher.getName()
                                + "): Payroll saved. Net salary = ₹"
                                + netSalary;

                    } catch (SQLException e) {

                        if (e.getMessage() != null
                                && e.getMessage().contains("Duplicate")) {
                            return "Teacher ID " + teacher.getId()
                                    + ": Payroll already exists for "
                                    + payMonth;
                        }

                        throw e;
                    }
                };

                results.add(executor.submit(task));
            }

            for (Future<String> result : results) {
                System.out.println(result.get());
            }

        } finally {
            executor.shutdown();
        }
    }
}
