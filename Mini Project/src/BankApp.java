import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class BankApp {
    private static final Scanner sc=new Scanner(System.in);
    private static final AccountDAO dao=new AccountDAO();
    private static final TransactionDAO txnDAO=new TransactionDAO();

    public static void main(String[] args) {
        while(true) {
            System.out.println("\n===== BANK ACCOUNT MANAGEMENT SYSTEM =====");
            System.out.println("1. Create New Account");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Fund Transfer");
            System.out.println("5. View Account Details");
            System.out.println("6. View All Accounts");
            System.out.println("7. Mini Statement");
            System.out.println("8. Batch Create Accounts");
            System.out.println("9. Update Balance via Updatable ResultSet");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            String choice=sc.nextLine().trim();
            try {
                switch(choice) {
                    case "1" -> createAccount();
                    case "2" -> dao.deposit(readInt("Account ID: "),readMoney("Amount: "));
                    case "3" -> dao.withdraw(readInt("Account ID: "),readMoney("Amount: "));
                    case "4" -> dao.transfer(readInt("From account ID: "),readInt("To account ID: "),readMoney("Amount: "));
                    case "5" -> dao.showOne(readInt("Account ID: "));
                    case "6" -> dao.showAll();
                    case "7" -> txnDAO.showMiniStatement(readInt("Account ID: "));
                    case "8" -> batchCreate();
                    case "9" -> dao.updateBalanceUsingResultSet(readInt("Account ID: "),readMoneyOrZero("New balance: "));
                    case "0" -> { System.out.println("Thank you for using Bank System."); return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch(SQLException e) {
                System.out.println("SQL Error Code: "+e.getErrorCode());
                System.out.println("SQL State: "+e.getSQLState());
                System.out.println("Message: "+e.getMessage());
            } catch(RuntimeException e) { System.out.println("Input/validation error: "+e.getMessage()); }
        }
    }

    private static void createAccount() throws SQLException {
        System.out.print("Account holder: "); String name=sc.nextLine().trim();
        System.out.print("Email: "); String email=sc.nextLine().trim();
        System.out.print("Account type (Savings/Current): "); String type=sc.nextLine().trim();
        if(name.isEmpty() || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) throw new IllegalArgumentException("Enter valid name and email.");
        int id=dao.create(new Account(name,email,BigDecimal.ZERO,type,Date.valueOf(LocalDate.now())));
        System.out.println("Account created. Account ID: "+id);
    }

    private static void batchCreate() throws SQLException {
        System.out.print("How many accounts to create? "); int n=Integer.parseInt(sc.nextLine());
        if(n<1 || n>100) throw new IllegalArgumentException("Enter a number from 1 to 100.");
        List<Account> list=new ArrayList<>();
        for(int i=1;i<=n;i++) {
            System.out.println("Account "+i);
            System.out.print("Holder: "); String name=sc.nextLine().trim();
            System.out.print("Email: "); String email=sc.nextLine().trim();
            System.out.print("Type (Savings/Current): "); String type=sc.nextLine().trim();
            if(name.isEmpty() || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) throw new IllegalArgumentException("Invalid name/email.");
            list.add(new Account(name,email,BigDecimal.ZERO,type,Date.valueOf(LocalDate.now())));
        }
        dao.batchCreate(list);
    }

    private static int readInt(String prompt) {
        System.out.print(prompt); return Integer.parseInt(sc.nextLine());
    }
    private static BigDecimal readMoney(String prompt) {
        System.out.print(prompt); BigDecimal v=new BigDecimal(sc.nextLine());
        if(v.compareTo(BigDecimal.ZERO)<=0) throw new IllegalArgumentException("Amount must be positive.");
        return v;
    }
    private static BigDecimal readMoneyOrZero(String prompt) {
        System.out.print(prompt); return new BigDecimal(sc.nextLine());
    }
}
