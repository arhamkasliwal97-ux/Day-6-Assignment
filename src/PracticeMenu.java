import java.util.Scanner;

public class PracticeMenu {
    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n===== DAY 6 JDBC PRACTICE QUESTIONS =====");
                System.out.println("1. JDBC Data Types");
                System.out.println("2. Executing SQL Queries and Updates");
                System.out.println("3. Updatable ResultSet (Update / Insert / Delete)");
                System.out.println("4. Exception Handling");
                System.out.println("5. Transaction Management");
                System.out.println("6. Batch Processing and DAO");
                System.out.println("0. Exit");
                System.out.print("Enter choice: ");
                String c = sc.nextLine().trim();
                String cls = switch (c) {
                    case "1" -> "Q1_DataTypes";
                    case "2" -> "Q2_ExecuteQueries";
                    case "3" -> "Q3_UpdatableResultSet";
                    case "4" -> "Q4_ExceptionHandling";
                    case "5" -> "Q5_TransactionManagement";
                    case "6" -> "Q6_BatchAndDAO";
                    case "0" -> null;
                    default -> "INVALID";
                };
                if (cls == null) break;
                if (cls.equals("INVALID")) { System.out.println("Invalid choice."); continue; }
                try {
                    Class.forName(cls);
                    java.lang.reflect.Method main = Class.forName(cls).getMethod("main", String[].class);
                    main.invoke(null, (Object) new String[0]);
                } catch (Exception e) { System.out.println("Could not run practical: " + e.getMessage()); }
                System.out.println("\nPress Enter to return to menu...");
                sc.nextLine();
            }
        }
    }
}
