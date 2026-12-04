import dao.AccountDAO;
import exception.InsufficientBalanceException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import model.Account;

public class BankApp {
    private static final Scanner scanner = new Scanner(System.in);
    private static final AccountDAO accountDAO = new AccountDAO();

    public static void main(String[] args) {
        while (true) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1 -> handleCreateAccount();
                    case 2 -> handleDeposit();
                    case 3 -> handleWithdraw();
                    case 4 -> handleFundTransfer();
                    case 5 -> handleViewAccount();
                    case 6 -> accountDAO.displayAllAccounts();
                    case 7 -> handleMiniStatement();
                    case 8 -> handleBatchCreate();
                    case 9 -> handleUpdatableResultSet();
                    case 10 -> {
                        System.out.println("Exiting Bank Account Management System. Goodbye!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Please select between 1 and 10.");
                }
            } catch (InsufficientBalanceException e) {
                System.out.println("[Business Error] " + e.getMessage());
            } catch (SQLException e) {
                printSQLException(e);
            } catch (IllegalArgumentException e) {
                System.out.println("[Validation Error] " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n===== Bank Account Management System =====");
        System.out.println("1. Create New Account");
        System.out.println("2. Deposit Money");
        System.out.println("3. Withdraw Money");
        System.out.println("4. Fund Transfer");
        System.out.println("5. View Account Details");
        System.out.println("6. View All Accounts");
        System.out.println("7. Mini Statement");
        System.out.println("8. Batch Create Accounts");
        System.out.println("9. Update Balance via ResultSet (Bonus)");
        System.out.println("10. Exit");
    }

    private static void handleCreateAccount() throws SQLException {
        System.out.print("Enter Account Holder Name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) throw new IllegalArgumentException("Account holder name cannot be empty.");

        System.out.print("Enter Email: ");
        String email = scanner.nextLine().trim();

        BigDecimal initialBalance = readPositiveOrZeroAmount("Enter Initial Deposit Amount: ");

        System.out.print("Enter Account Type (Savings/Current): ");
        String type = scanner.nextLine().trim();
        if (!type.equalsIgnoreCase("Savings") && !type.equalsIgnoreCase("Current")) {
            throw new IllegalArgumentException("Account type must be 'Savings' or 'Current'.");
        }

        Account acc = new Account(name, email, initialBalance, type, Date.valueOf(LocalDate.now()));
        int newId = accountDAO.createAccount(acc);
        System.out.println("Account created successfully! Generated Account ID: " + newId);
    }

    private static void handleDeposit() throws SQLException {
        int id = readInt("Enter Account ID: ");
        BigDecimal amount = readPositiveAmount("Enter Deposit Amount: ");
        accountDAO.deposit(id, amount);
        System.out.println("Deposited " + amount + " successfully to Account ID " + id);
    }

    private static void handleWithdraw() throws SQLException, InsufficientBalanceException {
        int id = readInt("Enter Account ID: ");
        BigDecimal amount = readPositiveAmount("Enter Withdrawal Amount: ");
        accountDAO.withdraw(id, amount);
        System.out.println("Withdrawn " + amount + " successfully from Account ID " + id);
    }

    private static void handleFundTransfer() throws SQLException, InsufficientBalanceException {
        int fromId = readInt("Enter Sender Account ID: ");
        int toId = readInt("Enter Receiver Account ID: ");
        BigDecimal amount = readPositiveAmount("Enter Transfer Amount: ");
        accountDAO.transferFunds(fromId, toId, amount);
        System.out.println("Successfully transferred " + amount + " from Account #" + fromId + " to Account #" + toId);
    }

    private static void handleViewAccount() throws SQLException {
        int id = readInt("Enter Account ID: ");
        Account acc = accountDAO.getAccountById(id);
        if (acc == null) {
            System.out.println("No account found with ID: " + id);
            return;
        }
        System.out.println("\n--- Account Details ---");
        System.out.println("Account ID     : " + acc.getAccountId());
        System.out.println("Holder Name    : " + acc.getAccountHolder());
        System.out.println("Email          : " + acc.getEmail());
        System.out.println("Account Type   : " + acc.getAccountType());
        System.out.println("Current Balance: " + acc.getBalance());
        System.out.println("Created Date   : " + acc.getCreatedDate());
    }

    private static void handleMiniStatement() throws SQLException {
        int id = readInt("Enter Account ID: ");
        accountDAO.viewMiniStatement(id);
    }

    private static void handleBatchCreate() throws SQLException {
        int count = readInt("How many accounts do you want to create in batch? ");
        if (count <= 0) throw new IllegalArgumentException("Count must be greater than 0.");

        List<Account> accounts = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            System.out.println("\n--- Enter Details for Account " + i + " ---");
            System.out.print("Holder Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Email: ");
            String email = scanner.nextLine().trim();
            BigDecimal bal = readPositiveOrZeroAmount("Initial Balance: ");
            System.out.print("Account Type (Savings/Current): ");
            String type = scanner.nextLine().trim();

            accounts.add(new Account(name, email, bal, type, Date.valueOf(LocalDate.now())));
        }

        int[] results = accountDAO.batchCreateAccounts(accounts);
        System.out.println("Batch execution completed! Inserted " + results.length + " accounts.");
    }

    private static void handleUpdatableResultSet() throws SQLException {
        int id = readInt("Enter Account ID to update balance directly: ");
        BigDecimal newBalance = readPositiveOrZeroAmount("Enter New Balance: ");
        boolean updated = accountDAO.updateBalanceViaResultSet(id, newBalance);
        if (updated) {
            System.out.println("Balance updated via Updatable ResultSet for Account ID " + id);
        } else {
            System.out.println("Account ID " + id + " not found.");
        }
    }

    // --- Input Validation Helpers ---
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private static BigDecimal readPositiveAmount(String prompt) {
        BigDecimal amt = readBigDecimal(prompt);
        if (amt.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        return amt;
    }

    private static BigDecimal readPositiveOrZeroAmount(String prompt) {
        BigDecimal amt = readBigDecimal(prompt);
        if (amt.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Amount cannot be negative.");
        }
        return amt;
    }

    private static BigDecimal readBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return new BigDecimal(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid decimal amount.");
            }
        }
    }

    // --- Detailed SQLException Printer (from Day 6 Notes) ---
    private static void printSQLException(SQLException ex) {
        System.out.println("\n[Database Error]");
        while (ex != null) {
            System.out.println("Error Code : " + ex.getErrorCode());
            System.out.println("SQL State  : " + ex.getSQLState());
            System.out.println("Message    : " + ex.getMessage());
            ex = ex.getNextException();
        }
    }
}