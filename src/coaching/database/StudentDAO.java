
package coaching.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;

public class StudentDAO {

    public boolean insertStudent(
            Connection connection,
            String studentId,
            String studentName,
            int age,
            String phone,
            String email,
            String schoolName) throws SQLException {

        String sql = "INSERT INTO students "
                + "(student_id, student_name, age, phone, email, admission_date, school_name) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ps.setString(2, studentName);
            ps.setInt(3, age);
            ps.setString(4, phone);
            ps.setString(5, email);
            ps.setDate(6, Date.valueOf(LocalDate.now()));
            ps.setString(7, schoolName);

            return ps.executeUpdate() == 1;
        }
    }

    public boolean studentExists(
            Connection connection,
            String studentId) throws SQLException {

        String sql = "SELECT student_id FROM students WHERE student_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

public void displayAllStudents(Connection connection)
        throws SQLException {

    String sql = "SELECT student_id, student_name, age, phone, "
            + "email, admission_date, school_name "
            + "FROM students ORDER BY admission_date DESC";

    try (PreparedStatement ps = connection.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        System.out.println("\n========== ALL REGISTERED STUDENTS ==========");

        boolean found = false;

        while (rs.next()) {

            found = true;

            System.out.println("\n-----------------------------------");
            System.out.println("Student ID: " + rs.getString("student_id"));
            System.out.println("Name: " + rs.getString("student_name"));
            System.out.println("Age: " + rs.getInt("age"));
            System.out.println("Phone: " + rs.getString("phone"));
            System.out.println("Email: " + rs.getString("email"));
            System.out.println("Admission Date: " + rs.getDate("admission_date"));
            System.out.println("School: " + rs.getString("school_name"));
        }

        if (!found) {
            System.out.println("No students found.");
        }

        System.out.println("\n==============================================");
    }
}

public void searchStudentById(Connection connection, String studentId)
        throws SQLException {

    String sql = "SELECT student_id, student_name, age, phone, "
            + "email, admission_date, school_name "
            + "FROM students WHERE student_id = ?";

    try (PreparedStatement ps = connection.prepareStatement(sql)) {

        ps.setString(1, studentId);

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                System.out.println("\n===== STUDENT DETAILS =====");
                System.out.println("Student ID: " + rs.getString("student_id"));
                System.out.println("Name: " + rs.getString("student_name"));
                System.out.println("Age: " + rs.getInt("age"));
                System.out.println("Phone: " + rs.getString("phone"));
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("Admission Date: " + rs.getDate("admission_date"));
                System.out.println("School: " + rs.getString("school_name"));
                System.out.println("===========================");
            } else {
                System.out.println("No student found with ID: " + studentId);
            }
        }
    }
}

}
