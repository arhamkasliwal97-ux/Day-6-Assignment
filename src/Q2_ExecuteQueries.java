import java.sql.*;

public class Q2_ExecuteQueries {
    public static void main(String[] args) {
        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement("SELECT account_id, account_holder, balance FROM accounts");
                 ResultSet rs = ps.executeQuery()) {
                System.out.println("Accounts:");
                while (rs.next())
                    System.out.printf("%d | %s | %s%n", rs.getInt("account_id"),
                            rs.getString("account_holder"), rs.getBigDecimal("balance"));
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE accounts SET account_type=? WHERE account_id=(SELECT account_id FROM (SELECT MIN(account_id) account_id FROM accounts) x)")) {
                ps.setString(1, "Savings");
                System.out.println("executeUpdate(): " + ps.executeUpdate() + " row(s) affected.");
            }

            try (Statement st = con.createStatement()) {
                boolean hasResult = st.execute("SELECT COUNT(*) AS total FROM accounts");
                if (hasResult) try (ResultSet rs = st.getResultSet()) {
                    if (rs.next()) System.out.println("execute(): total accounts = " + rs.getInt("total"));
                }
            }
        } catch (SQLException e) { DBConnectionUtil.print(e); }
    }
}
