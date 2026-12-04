import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class AccountDAO {
    private final TransactionDAO txnDAO = new TransactionDAO();

    public int create(Account a) throws SQLException {
        String sql = "INSERT INTO accounts(account_holder,email,balance,account_type,created_date) VALUES(?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1,a.getHolder()); ps.setString(2,a.getEmail()); ps.setBigDecimal(3,a.getBalance());
            ps.setString(4,a.getType()); ps.setDate(5,a.getCreatedDate()); ps.executeUpdate();
            try (ResultSet keys=ps.getGeneratedKeys()) { if(keys.next()) return keys.getInt(1); }
        }
        return -1;
    }

    public void showOne(int id) throws SQLException {
        try (Connection con=DBConnection.getConnection();
             PreparedStatement ps=con.prepareStatement("SELECT * FROM accounts WHERE account_id=?")) {
            ps.setInt(1,id);
            try(ResultSet rs=ps.executeQuery()) {
                if(rs.next()) print(rs); else System.out.println("Account not found.");
            }
        }
    }

    public void showAll() throws SQLException {
        String sql="SELECT * FROM accounts ORDER BY account_id";
        try(Connection con=DBConnection.getConnection(); Statement st=con.createStatement();
            ResultSet rs=st.executeQuery(sql)) {
            ResultSetMetaData md=rs.getMetaData();
            for(int i=1;i<=md.getColumnCount();i++) System.out.printf("%-18s",md.getColumnName(i));
            System.out.println();
            while(rs.next()) print(rs);
        }
    }

    private void print(ResultSet rs) throws SQLException {
        System.out.printf("%-18d%-18s%-32s%-18s%-18s%-18s%n",
            rs.getInt("account_id"),rs.getString("account_holder"),rs.getString("email"),
            rs.getBigDecimal("balance"),rs.getString("account_type"),rs.getDate("created_date"));
    }

    public void deposit(int id, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        try(Connection con=DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try(PreparedStatement ps=con.prepareStatement("UPDATE accounts SET balance=balance+? WHERE account_id=?")) {
                ps.setBigDecimal(1,amount); ps.setInt(2,id);
                if(ps.executeUpdate()!=1) throw new SQLException("Account not found.");
                txnDAO.log(con,id,"CREDIT",amount,"Cash deposit");
                con.commit(); System.out.println("Deposit successful.");
            } catch(SQLException e) { con.rollback(); throw e; }
        }
    }

    public void withdraw(int id, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        try(Connection con=DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try(PreparedStatement ps=con.prepareStatement("UPDATE accounts SET balance=balance-? WHERE account_id=? AND balance>=?")) {
                ps.setBigDecimal(1,amount); ps.setInt(2,id); ps.setBigDecimal(3,amount);
                if(ps.executeUpdate()!=1) throw new SQLException("Account not found or insufficient balance.");
                txnDAO.log(con,id,"DEBIT",amount,"Cash withdrawal");
                con.commit(); System.out.println("Withdrawal successful.");
            } catch(SQLException e) { con.rollback(); throw e; }
        }
    }

    public void transfer(int from,int to,BigDecimal amount) throws SQLException {
        validateAmount(amount);
        if(from==to) throw new IllegalArgumentException("Source and destination must differ.");
        try(Connection con=DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                try(PreparedStatement debit=con.prepareStatement("UPDATE accounts SET balance=balance-? WHERE account_id=? AND balance>=?");
                    PreparedStatement credit=con.prepareStatement("UPDATE accounts SET balance=balance+? WHERE account_id=?")) {
                    debit.setBigDecimal(1,amount); debit.setInt(2,from); debit.setBigDecimal(3,amount);
                    if(debit.executeUpdate()!=1) throw new SQLException("Invalid source account or insufficient balance.");
                    Savepoint afterDebit=con.setSavepoint("AfterDebit");
                    credit.setBigDecimal(1,amount); credit.setInt(2,to);
                    if(credit.executeUpdate()!=1) { con.rollback(afterDebit); throw new SQLException("Destination account not found."); }
                }
                txnDAO.log(con,from,"DEBIT",amount,"Transfer to account "+to);
                txnDAO.log(con,to,"CREDIT",amount,"Transfer from account "+from);
                con.commit(); System.out.println("Fund transfer successful.");
            } catch(SQLException e) { con.rollback(); throw e; }
        }
    }

    public void batchCreate(List<Account> list) throws SQLException {
        String sql="INSERT INTO accounts(account_holder,email,balance,account_type,created_date) VALUES(?,?,?,?,?)";
        try(Connection con=DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try(PreparedStatement ps=con.prepareStatement(sql)) {
                for(Account a:list) {
                    ps.setString(1,a.getHolder()); ps.setString(2,a.getEmail()); ps.setBigDecimal(3,a.getBalance());
                    ps.setString(4,a.getType()); ps.setDate(5,a.getCreatedDate()); ps.addBatch();
                }
                int[] result=ps.executeBatch(); con.commit();
                System.out.println("Batch created: "+result.length+" account(s).");
            } catch(SQLException e) { con.rollback(); throw e; }
        }
    }

    public void updateBalanceUsingResultSet(int id, BigDecimal balance) throws SQLException {
        validateAmountOrZero(balance);
        try(Connection con=DBConnection.getConnection();
            Statement st=con.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE,ResultSet.CONCUR_UPDATABLE);
            ResultSet rs=st.executeQuery("SELECT account_id,balance FROM accounts")) {
            while(rs.next()) if(rs.getInt("account_id")==id) {
                rs.updateBigDecimal("balance",balance); rs.updateRow();
                System.out.println("Balance updated through updatable ResultSet."); return;
            }
            System.out.println("Account not found.");
        }
    }

    private void validateAmount(BigDecimal amount) {
        if(amount==null || amount.compareTo(BigDecimal.ZERO)<=0) throw new IllegalArgumentException("Amount must be greater than zero.");
    }
    private void validateAmountOrZero(BigDecimal amount) {
        if(amount==null || amount.compareTo(BigDecimal.ZERO)<0) throw new IllegalArgumentException("Balance cannot be negative.");
    }
}
