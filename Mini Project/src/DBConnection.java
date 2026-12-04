import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.io.FileInputStream;
import java.io.IOException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/bankdb";

    public static Connection getConnection() throws SQLException {
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        } catch (IOException e) {
            throw new SQLException("db.properties missing. Copy db.properties.example to db.properties and enter your MySQL password.");
        }
        return DriverManager.getConnection(URL, p.getProperty("db.user", "root"),
                p.getProperty("db.password", ""));
    }
}
