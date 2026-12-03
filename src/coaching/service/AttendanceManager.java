
package coaching.service;

import coaching.database.AttendanceDAO;
import coaching.database.DBConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

public class AttendanceManager {

    private static final AttendanceDAO attendanceDAO =
            new AttendanceDAO();

    // Mark attendance
    public static void markAttendance(
            String studentId,
            String date,
            String status) throws SQLException {

        LocalDate attendanceDate = LocalDate.parse(date);

        if (!"Present".equals(status) && !"Absent".equals(status)) {
            throw new IllegalArgumentException(
                    "Status must be Present or Absent.");
        }

        try (Connection connection = DBConnection.getConnection()) {

            attendanceDAO.markAttendance(
                    connection,
                    studentId,
                    attendanceDate,
                    status
            );
        }
    }

    // View attendance history
    public static void displayHistory(String studentId)
            throws SQLException {

        try (Connection connection = DBConnection.getConnection()) {

            attendanceDAO.displayAttendanceHistory(
                    connection,
                    studentId
            );
        }
    }
}
