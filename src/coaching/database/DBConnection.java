
package coaching.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.DatabaseMetaData;

public class DBConnection {

    private static final String URL =
            "jdbc:mariadb://127.0.0.1:3306/coaching_management";

    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Establish database connection
    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }

    // Test database connection
    public static void main(String[] args) {

        try (Connection connection = getConnection()) {

            DatabaseMetaData metadata = connection.getMetaData();

            System.out.println("====================================");
            System.out.println("JDBC CONNECTION SUCCESSFUL!");
            System.out.println("Database: coaching_management");
            System.out.println("Database Product: "
                    + metadata.getDatabaseProductName());
            System.out.println("Database Version: "
                    + metadata.getDatabaseProductVersion());
            System.out.println("====================================");

        } catch (SQLException e) {

            System.out.println("JDBC CONNECTION FAILED!");
            System.out.println("Reason: " + e.getMessage());

            e.printStackTrace();
        }
    }
}
