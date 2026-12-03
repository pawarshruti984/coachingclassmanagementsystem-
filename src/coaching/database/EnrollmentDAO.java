
package coaching.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class EnrollmentDAO {

    // Save one class/course enrollment for a student
    public boolean insertEnrollment(
            Connection connection,
            String studentId,
            int classLevel,
            String board,
            String courseName) throws SQLException {

        String sql = "INSERT INTO student_enrollments "
                + "(student_id, class_level, board, course_name) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ps.setInt(2, classLevel);
            ps.setString(3, board);
            ps.setString(4, courseName);

            return ps.executeUpdate() == 1;
        }
    }
}
