
package coaching.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;

public class AttendanceDAO {

    // Mark attendance for a student
    public void markAttendance(
            Connection connection,
            String studentId,
            LocalDate attendanceDate,
            String status) throws SQLException {

        String checkSql =
                "SELECT student_id FROM students WHERE student_id = ?";

        try (PreparedStatement check = connection.prepareStatement(checkSql)) {

            check.setString(1, studentId);

            try (ResultSet rs = check.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException(
                            "Student ID does not exist: " + studentId);
                }
            }
        }

        String insertSql =
                "INSERT INTO attendance "
                + "(student_id, attendance_date, attendance_status) "
                + "VALUES (?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(insertSql)) {

            ps.setString(1, studentId);
            ps.setDate(2, Date.valueOf(attendanceDate));
            ps.setString(3, status);

            ps.executeUpdate();
        }
    }

    // Display attendance history
    public void displayAttendanceHistory(
            Connection connection,
            String studentId) throws SQLException {

        String sql =
                "SELECT attendance_date, attendance_status "
                + "FROM attendance WHERE student_id = ? "
                + "ORDER BY attendance_date DESC";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;
                int present = 0;
                int absent = 0;

                System.out.println("\n===== ATTENDANCE HISTORY =====");
                System.out.println("Student ID: " + studentId);

                while (rs.next()) {

                    found = true;

                    String status = rs.getString("attendance_status");

                    System.out.println(
                            "Date: " + rs.getDate("attendance_date")
                            + " | Status: " + status);

                    if ("Present".equals(status)) {
                        present++;
                    } else if ("Absent".equals(status)) {
                        absent++;
                    }
                }

                if (!found) {
                    System.out.println("No attendance records found.");
                    return;
                }

                int total = present + absent;
                double percentage = (present * 100.0) / total;

                System.out.println("\n===== ATTENDANCE SUMMARY =====");
                System.out.println("Total Classes: " + total);
                System.out.println("Present: " + present);
                System.out.println("Absent: " + absent);
                System.out.printf("Attendance Percentage: %.2f%%%n",
                        percentage);
                System.out.println("==============================");
            }
        }
    }
}
