import java.sql.*;

public class Q4_ExceptionHandling {
    public static void main(String[] args) {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {
            try {
                st.executeQuery("SELECT * FROM table_that_does_not_exist");
            } catch (SQLException e) {
                System.out.println("Caught SQLException");
                System.out.println("Error Code: " + e.getErrorCode());
                System.out.println("SQL State: " + e.getSQLState());
                System.out.println("Message: " + e.getMessage());
                SQLException next = e.getNextException();
                while (next != null) {
                    System.out.println("Chained exception: " + next.getMessage());
                    next = next.getNextException();
                }
            }
            SQLWarning warning = st.getWarnings();
            while (warning != null) {
                System.out.println("Warning: " + warning.getMessage());
                warning = warning.getNextWarning();
            }
            st.clearWarnings();
        } catch (SQLException e) {
            System.out.println("Connection/statement error: " + e.getMessage());
        }
    }
}
