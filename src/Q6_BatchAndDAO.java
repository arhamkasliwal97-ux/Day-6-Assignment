import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class Q6_BatchAndDAO {
    public static void main(String[] args) {
        String tag = String.valueOf(System.currentTimeMillis());
        List<Account> batch = Arrays.asList(
            new Account("Batch Alice", "alice." + tag + "@example.com", new BigDecimal("1000.00"), "Savings", java.sql.Date.valueOf(java.time.LocalDate.now())),
            new Account("Batch Bob", "bob." + tag + "@example.com", new BigDecimal("2000.00"), "Current", java.sql.Date.valueOf(java.time.LocalDate.now())),
            new Account("Batch Charlie", "charlie." + tag + "@example.com", new BigDecimal("1500.00"), "Savings", java.sql.Date.valueOf(java.time.LocalDate.now()))
        );
        try (Connection con = DBConnection.getConnection()) {
            AccountDAO dao = new AccountDAO(con);
            System.out.println("Batch inserted: " + dao.addBatch(batch) + " accounts");
            for (Account a : dao.getAll())
                System.out.println(a.getAccountId() + " | " + a.getHolder() + " | " + a.getBalance());
        } catch (SQLException e) { DBConnectionUtil.print(e); }
    }
}
