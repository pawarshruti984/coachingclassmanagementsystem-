
package coaching.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;

public class PayrollDAO {

    public void insertPayroll(
            Connection connection,
            int teacherId,
            String payMonth,
            double basicSalary,
            double bonus,
            double deductions) throws SQLException {

        double netSalary = basicSalary + bonus - deductions;

        if (basicSalary <= 0 || bonus < 0
                || deductions < 0 || netSalary < 0) {
            throw new IllegalArgumentException(
                    "Invalid salary, bonus or deductions.");
        }

        String sql =
                "INSERT INTO payroll_records " +
                "(teacher_id, pay_month, basic_salary, bonus, " +
                "deductions, net_salary, payment_date, payroll_status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, 'GENERATED')";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, teacherId);
            ps.setString(2, payMonth);
            ps.setDouble(3, basicSalary);
            ps.setDouble(4, bonus);
            ps.setDouble(5, deductions);
            ps.setDouble(6, netSalary);
            ps.setDate(7, Date.valueOf(LocalDate.now()));

            ps.executeUpdate();
        }
    }
}
