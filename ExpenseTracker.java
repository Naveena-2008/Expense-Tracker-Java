
import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

public class ExpenseTracker {

    private static final String FILE = "expenses.csv";
    private static final Scanner sc = new Scanner(System.in);
    private static final List<Expense> expenses = new ArrayList<>();

    static class Expense {
        String id;
        String category;
        String description;
        BigDecimal amount;
        LocalDate date;

        Expense(String id, String category, String description,
                BigDecimal amount, LocalDate date) {
            this.id = id;
            this.category = category;
            this.description = description;
            this.amount = amount;
            this.date = date;
        }
    }

    public static void main(String[] args) {
        loadExpenses();

        System.out.println("\n================================");
        System.out.println("       EXPENSE TRACKER");
        System.out.println("================================");

        while (true) {
            System.out.println("\n1. Add Expense");
            System.out.println("2. View Expenses");
            System.out.println("3. Total Expenses");
            System.out.println("4. Category Summary");
            System.out.println("5. Delete Expense");
            System.out.println("6. Exit");

            System.out.print("\nChoose an option: ");
            String choice = sc.nextLine();

            switch (choice) {
                case "1" -> addExpense();
                case "2" -> viewExpenses();
                case "3" -> showTotal();
                case "4" -> categorySummary();
                case "5" -> deleteExpense();
                case "6" -> {
                    saveExpenses();
                    System.out.println("Thank you for using Expense Tracker!");
                    return;
                }
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private static void addExpense() {
        try {
            System.out.print("Category: ");
            String category = sc.nextLine().trim();

            System.out.print("Description: ");
            String description = sc.nextLine().trim();

            System.out.print("Amount: ");
            BigDecimal amount = new BigDecimal(sc.nextLine().trim());

            System.out.print("Date (YYYY-MM-DD): ");
            LocalDate date = LocalDate.parse(sc.nextLine().trim());

            if (category.isBlank() || description.isBlank()
                    || amount.compareTo(BigDecimal.ZERO) <= 0) {
                System.out.println("Invalid expense details!");
                return;
            }

            Expense expense = new Expense(
                UUID.randomUUID().toString(),
                category, description, amount, date
            );

            expenses.add(expense);
            saveExpenses();

            System.out.println("Expense added successfully!");

        } catch (NumberFormatException |
                 java.time.format.DateTimeParseException e) {
            System.out.println("Invalid amount or date!");
        }
    }

    private static void viewExpenses() {
        if (expenses.isEmpty()) {
            System.out.println("No expenses found.");
            return;
        }

        System.out.printf("%-12s %-12s %-20s %-12s %s%n",
                "ID", "CATEGORY", "DESCRIPTION", "AMOUNT", "DATE");

        System.out.println("---------------------------------------------------------------");

        for (Expense e : expenses) {
            System.out.printf("%-12s %-12s %-20s ₹%-11s %s%n",
                    e.id.substring(0, 8),
                    e.category,
                    e.description,
                    e.amount,
                    e.date);
        }
    }

    private static void showTotal() {
        BigDecimal total = expenses.stream()
                .map(e -> e.amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        System.out.println("Total Expenses: ₹" + total);
    }

    private static void categorySummary() {
        if (expenses.isEmpty()) {
            System.out.println("No expenses available.");
            return;
        }

        Map<String, BigDecimal> summary = new TreeMap<>();

        for (Expense e : expenses) {
            summary.merge(e.category, e.amount, BigDecimal::add);
        }

        System.out.println("\n===== CATEGORY SUMMARY =====");

        summary.forEach((category, amount) ->
                System.out.println(category + " : ₹" + amount));
    }

    private static void deleteExpense() {
        System.out.print("Enter expense ID (first 8 characters): ");
        String id = sc.nextLine().trim();

        if (id.length() != 8) {
            System.out.println("Please enter exactly 8 characters.");
            return;
        }

        boolean removed = expenses.removeIf(
                e -> e.id.startsWith(id)
        );

        if (removed) {
            saveExpenses();
            System.out.println("Expense deleted successfully!");
        } else {
            System.out.println("Expense not found!");
        }
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(
                value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(
                Base64.getDecoder().decode(value),
                java.nio.charset.StandardCharsets.UTF_8);
    }

    private static void saveExpenses() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE))) {
            for (Expense e : expenses) {
                writer.println(
                    e.id + "," +
                    encode(e.category) + "," +
                    encode(e.description) + "," +
                    e.amount + "," +
                    e.date
                );
            }
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    private static void loadExpenses() {
        File file = new File(FILE);

        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split(",", -1);

                if (data.length != 5) continue;

                expenses.add(new Expense(
                    data[0],
                    decode(data[1]),
                    decode(data[2]),
                    new BigDecimal(data[3]),
                    LocalDate.parse(data[4])
                ));
            }
        } catch (IOException | RuntimeException e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }
}
