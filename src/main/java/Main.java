
import com.example.demo.dao.ExpenseDao;
import com.example.demo.dao.UserDao;
import com.example.demo.model.Expense;
import com.example.demo.model.User;
import com.example.demo.security.HashUtil;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        UserDao userDao = new UserDao();
        ExpenseDao expenseDao = new ExpenseDao();

        while (true) {

            System.out.println("\n===== Expense Tracker =====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");

            int choice = Integer.parseInt(sc.nextLine());

            if (choice == 1) {
                System.out.print("Username: ");
                String username = sc.nextLine();

                System.out.print("Email: ");
                String email = sc.nextLine();

                System.out.print("Password: ");
                String password = sc.nextLine();

                boolean registered = userDao.register(
                        username,
                        email,
                        HashUtil.sha256(password)
                );

                if (registered) {
                    System.out.println("Registration successful ✅");
                } else {
                    System.out.println("Registration failed ❌");
                }
            }

            else if (choice == 2) {
                System.out.print("Username/Email: ");
                String login = sc.nextLine();

                System.out.print("Password: ");
                String password = sc.nextLine();

                User user = userDao.login(
                        login,
                        HashUtil.sha256(password)
                );

                if (user == null) {
                    System.out.println("Invalid credentials ❌");
                } else {
                    System.out.println("Welcome, " + user.getUsername() + " ✅");
                    userDashboard(sc, user, expenseDao);
                }
            }

            else {
                System.out.println("Goodbye 👋");
                break;
            }
        }

        sc.close();
    }

    private static void userDashboard(Scanner sc, User user, ExpenseDao expenseDao) {

        while (true) {

            System.out.println("\n===== Dashboard =====");
            System.out.println("1. Add Expense");
            System.out.println("2. View All Expenses");
            System.out.println("3. Filter by Category");
            System.out.println("4. Update Expense");
            System.out.println("5. Delete Expense");
            System.out.println("6. Monthly Total");
            System.out.println("7. Category Totals");
            System.out.println("8. Logout");
            System.out.print("Choose option: ");

            int choice = Integer.parseInt(sc.nextLine());

            switch (choice) {

                case 1 -> {
                    System.out.print("Date (YYYY-MM-DD): ");
                    LocalDate date = LocalDate.parse(sc.nextLine());

                    System.out.print("Category: ");
                    String category = sc.nextLine();

                    System.out.print("Amount: ");
                    double amount = Double.parseDouble(sc.nextLine());

                    System.out.print("Note: ");
                    String note = sc.nextLine();

                    Expense expense = new Expense(
                            user.getId(),
                            date,
                            category,
                            amount,
                            note
                    );

                    boolean added = expenseDao.addExpense(expense);

                    System.out.println(added ? "Expense added ✅" : "Failed ❌");
                }

                case 2 -> {
                    List<Expense> expenses = expenseDao.getAllExpenses(user.getId());

                    if (expenses.isEmpty()) {
                        System.out.println("No expenses found.");
                    } else {
                        expenses.forEach(System.out::println);
                    }
                }

                case 3 -> {
                    System.out.print("Enter category: ");
                    String category = sc.nextLine();

                    List<Expense> list =
                            expenseDao.filterByCategory(user.getId(), category);

                    if (list.isEmpty()) {
                        System.out.println("No matching expenses.");
                    } else {
                        list.forEach(System.out::println);
                    }
                }

                case 4 -> {
                    System.out.print("Expense ID to update: ");
                    int id = Integer.parseInt(sc.nextLine());

                    System.out.print("New Category: ");
                    String category = sc.nextLine();

                    System.out.print("New Amount: ");
                    double amount = Double.parseDouble(sc.nextLine());

                    System.out.print("New Note: ");
                    String note = sc.nextLine();

                    boolean updated = expenseDao.updateExpense(
                            id,
                            user.getId(),
                            category,
                            amount,
                            note
                    );

                    System.out.println(updated ? "Updated ✅" : "Update failed ❌");
                }

                case 5 -> {
                    System.out.print("Expense ID to delete: ");
                    int id = Integer.parseInt(sc.nextLine());

                    boolean deleted = expenseDao.deleteExpense(
                            id,
                            user.getId()
                    );

                    System.out.println(deleted ? "Deleted ✅" : "Delete failed ❌");
                }

                case 6 -> {
                    System.out.print("Year: ");
                    int year = Integer.parseInt(sc.nextLine());

                    System.out.print("Month (1-12): ");
                    int month = Integer.parseInt(sc.nextLine());

                    double total = expenseDao.monthlyTotal(
                            user.getId(),
                            year,
                            month
                    );

                    System.out.println("Monthly Total: ₹" + total);
                }

                case 7 -> {
                    expenseDao.categoryTotals(user.getId());
                }

                case 8 -> {
                    System.out.println("Logged out 👋");
                    return;
                }

                default -> System.out.println("Invalid option ❌");
            }
        }
    }
}
