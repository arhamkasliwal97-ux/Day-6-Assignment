import java.math.BigDecimal;
import java.sql.*;
import java.util.Scanner;

public class Q5_TransactionManagement {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in); Connection con = DBConnection.getConnection()) {
            System.out.print("From account ID: "); int from = Integer.parseInt(sc.nextLine());
            System.out.print("To account ID: "); int to = Integer.parseInt(sc.nextLine());
            System.out.print("Transfer amount: "); BigDecimal amount = new BigDecimal(sc.nextLine());
            if (amount.signum() <= 0) throw new IllegalArgumentException("Amount must be positive.");
            con.setAutoCommit(false);
            Savepoint afterDebit = null;
            try {
                try (PreparedStatement debit = con.prepareStatement(
                        "UPDATE accounts SET balance=balance-? WHERE account_id=? AND balance>=?");
                     PreparedStatement credit = con.prepareStatement(
                        "UPDATE accounts SET balance=balance+? WHERE account_id=?")) {
                    debit.setBigDecimal(1, amount); debit.setInt(2, from); debit.setBigDecimal(3, amount);
                    if (debit.executeUpdate() != 1) throw new SQLException("Invalid source account or insufficient balance.");
                    afterDebit = con.setSavepoint("AfterDebit");
                    credit.setBigDecimal(1, amount); credit.setInt(2, to);
                    if (credit.executeUpdate() != 1) throw new SQLException("Destination account not found.");
                }
                con.commit();
                System.out.println("Transaction committed successfully.");
            } catch (SQLException e) {
                if (afterDebit != null) con.rollback(); else con.rollback();
                System.out.println("Transaction rolled back.");
                DBConnectionUtil.print(e);
            } finally { con.setAutoCommit(true); }
        } catch (SQLException e) { DBConnectionUtil.print(e); }
          catch (RuntimeException e) { System.out.println("Input error: " + e.getMessage()); }
    }
}
