import java.math.BigDecimal;
import java.sql.*;
import java.util.Scanner;

public class Q3_UpdatableResultSet {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in); Connection con = DBConnection.getConnection()) {
            System.out.println("1 Update balance | 2 Insert account | 3 Delete account");
            System.out.print("Choose: ");
            int choice = Integer.parseInt(sc.nextLine());
            try (Statement st = con.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);
                 ResultSet rs = st.executeQuery("SELECT account_id, account_holder, email, balance, account_type, created_date FROM accounts")) {
                if (choice == 1) {
                    System.out.print("Account ID: "); int id = Integer.parseInt(sc.nextLine());
                    System.out.print("New balance: "); BigDecimal amount = new BigDecimal(sc.nextLine());
                    if (amount.signum() < 0) throw new IllegalArgumentException("Balance cannot be negative.");
                    boolean found = false;
                    while (rs.next()) if (rs.getInt("account_id") == id) {
                        rs.updateBigDecimal("balance", amount); rs.updateRow(); found = true; break;
                    }
                    System.out.println(found ? "Row updated." : "Account not found.");
                } else if (choice == 2) {
                    System.out.print("Holder name: "); String name = sc.nextLine();
                    System.out.print("Email: "); String email = sc.nextLine();
                    System.out.print("Opening balance: "); BigDecimal balance = new BigDecimal(sc.nextLine());
                    if (balance.signum() < 0) throw new IllegalArgumentException("Balance cannot be negative.");
                    rs.moveToInsertRow();
                    rs.updateString("account_holder", name); rs.updateString("email", email);
                    rs.updateBigDecimal("balance", balance); rs.updateString("account_type", "Savings");
                    rs.updateDate("created_date", Date.valueOf(java.time.LocalDate.now()));
                    rs.insertRow(); rs.moveToCurrentRow();
                    System.out.println("Row inserted.");
                } else if (choice == 3) {
                    System.out.print("Account ID to delete: "); int id = Integer.parseInt(sc.nextLine());
                    boolean found = false;
                    while (rs.next()) if (rs.getInt("account_id") == id) {
                        rs.deleteRow(); found = true; break;
                    }
                    System.out.println(found ? "Row deleted." : "Account not found.");
                } else System.out.println("Invalid choice.");
            }
        } catch (SQLException e) { DBConnectionUtil.print(e); }
          catch (RuntimeException e) { System.out.println("Input error: " + e.getMessage()); }
    }
}
