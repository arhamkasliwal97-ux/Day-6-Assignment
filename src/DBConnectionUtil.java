import java.sql.SQLException;
public class DBConnectionUtil {
    public static void print(SQLException e) {
        System.out.println("SQL Error Code: " + e.getErrorCode());
        System.out.println("SQL State: " + e.getSQLState());
        System.out.println("Message: " + e.getMessage());
    }
}
