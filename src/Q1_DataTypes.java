import java.math.BigDecimal;
import java.sql.*;

public class Q1_DataTypes {
    public static void main(String[] args) {
        String sql = "INSERT INTO accounts(account_holder,email,balance,account_type,created_date) VALUES(?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "Data Types Demo");
            ps.setString(2, "types.demo." + System.currentTimeMillis() + "@example.com");
            ps.setBigDecimal(3, new BigDecimal("1500.50"));
            ps.setString(4, "Savings");
            ps.setDate(5, Date.valueOf(java.time.LocalDate.now()));
            ps.executeUpdate();
            System.out.println("Account inserted using String, BigDecimal and java.sql.Date.");
            System.out.println("INTEGER -> setInt/getInt | DECIMAL -> setBigDecimal/getBigDecimal");
            System.out.println("VARCHAR -> setString/getString | DATE -> setDate/getDate");
        } catch (SQLException e) {
            DBConnectionUtil.print(e);
        }
    }
}
