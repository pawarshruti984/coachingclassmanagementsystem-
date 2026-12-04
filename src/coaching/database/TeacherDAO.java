
package coaching.database;

import coaching.model.Teacher;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TeacherDAO {

    // Register a teacher
    public int insertTeacher(Connection connection, Teacher teacher)
            throws SQLException {

        String sql = "INSERT INTO teachers "
                + "(teacher_name, phone, subject, monthly_salary) "
                + "VALUES (?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, teacher.getName());
            ps.setString(2, teacher.getPhone());
            ps.setString(3, teacher.getSubject());
            ps.setDouble(4, teacher.getMonthlySalary());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Teacher ID could not be generated.");
    }

    // Retrieve all active teachers
    public List<Teacher> getAllTeachers(Connection connection)
            throws SQLException {

        List<Teacher> teachers = new ArrayList<>();

        String sql = "SELECT teacher_id, teacher_name, phone, "
                + "subject, monthly_salary FROM teachers "
                + "WHERE is_active = TRUE ORDER BY teacher_id";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                teachers.add(new Teacher(
                        rs.getInt("teacher_id"),
                        rs.getString("teacher_name"),
                        rs.getString("phone"),
                        rs.getString("subject"),
                        rs.getDouble("monthly_salary")
                ));
            }
        }

        return teachers;
    }

    // Search teacher by ID
    public Teacher searchTeacher(Connection connection, int teacherId)
            throws SQLException {

        String sql = "SELECT teacher_id, teacher_name, phone, "
                + "subject, monthly_salary FROM teachers "
                + "WHERE teacher_id = ? AND is_active = TRUE";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, teacherId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new Teacher(
                            rs.getInt("teacher_id"),
                            rs.getString("teacher_name"),
                            rs.getString("phone"),
                            rs.getString("subject"),
                            rs.getDouble("monthly_salary")
                    );
                }
            }
        }

        return null;
    }
    // Deactivate teacher without deleting payroll history
public boolean deactivateTeacher(
        Connection connection,
        int teacherId) throws SQLException {

    String sql =
            "UPDATE teachers SET is_active = FALSE "
            + "WHERE teacher_id = ? AND is_active = TRUE";

    try (PreparedStatement ps = connection.prepareStatement(sql)) {

        ps.setInt(1, teacherId);

        return ps.executeUpdate() > 0;
    }
}
// Retrieve inactive teachers
public List<Teacher> getInactiveTeachers(Connection connection)
        throws SQLException {

    List<Teacher> teachers = new ArrayList<>();

    String sql = "SELECT teacher_id, teacher_name, phone, "
            + "subject, monthly_salary FROM teachers "
            + "WHERE is_active = FALSE ORDER BY teacher_id";

    try (PreparedStatement ps = connection.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            teachers.add(new Teacher(
                    rs.getInt("teacher_id"),
                    rs.getString("teacher_name"),
                    rs.getString("phone"),
                    rs.getString("subject"),
                    rs.getDouble("monthly_salary")
            ));
        }
    }

    return teachers;
}
}
