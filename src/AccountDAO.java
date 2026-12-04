import java.sql.*;
import java.util.*;

public class AccountDAO {
    private final Connection con;
    public AccountDAO(Connection con) { this.con = con; }

    public int addBatch(List<Account> accounts) throws SQLException {
        String sql = "INSERT INTO accounts(account_holder,email,balance,account_type,created_date) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (Account a : accounts) {
                ps.setString(1, a.getHolder()); ps.setString(2, a.getEmail());
                ps.setBigDecimal(3, a.getBalance()); ps.setString(4, a.getType());
                ps.setDate(5, a.getCreatedDate()); ps.addBatch();
            }
            return ps.executeBatch().length;
        }
    }
    public List<Account> getAll() throws SQLException {
        List<Account> list = new ArrayList<>();
        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery("SELECT * FROM accounts")) {
            while (rs.next()) {
                Account a = new Account(rs.getString("account_holder"), rs.getString("email"),
                    rs.getBigDecimal("balance"), rs.getString("account_type"), rs.getDate("created_date"));
                a.setAccountId(rs.getInt("account_id")); list.add(a);
            }
        }
        return list;
    }
}
