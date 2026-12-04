package dao;

import exception.InsufficientBalanceException;
import model.Account;
import util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

public class AccountDAO {
    private final TransactionDAO transactionDAO = new TransactionDAO();

    // 1. Create New Account (PreparedStatement + DECIMAL + DATE)
    public int createAccount(Account acc) throws SQLException {
        String sql = "INSERT INTO accounts (account_holder, email, balance, account_type, created_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, acc.getAccountHolder());
            pstmt.setString(2, acc.getEmail());
            pstmt.setBigDecimal(3, acc.getBalance());
            pstmt.setString(4, acc.getAccountType());
            pstmt.setDate(5, acc.getCreatedDate());

            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        int generatedId = keys.getInt(1);
                        if (acc.getBalance().compareTo(BigDecimal.ZERO) > 0) {
                            transactionDAO.logTransaction(conn, generatedId, "CREDIT", acc.getBalance(), "Initial Deposit");
                        }
                        return generatedId;
                    }
                }
            }
        }
        return -1;
    }

    // Helper: Fetch account by ID using an existing connection
    private Account getAccountById(Connection conn, int accountId) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accountId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Account acc = new Account();
                    acc.setAccountId(rs.getInt("account_id"));
                    acc.setAccountHolder(rs.getString("account_holder"));
                    acc.setEmail(rs.getString("email"));
                    acc.setBalance(rs.getBigDecimal("balance"));
                    acc.setAccountType(rs.getString("account_type"));
                    acc.setCreatedDate(rs.getDate("created_date"));
                    return acc;
                }
            }
        }
        return null;
    }

    // Public wrapper for viewing single account
    public Account getAccountById(int accountId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return getAccountById(conn, accountId);
        }
    }

    // 2. Deposit Money (PreparedStatement + Transaction)
    public void deposit(int accountId, BigDecimal amount) throws SQLException {
        String sql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                if (getAccountById(conn, accountId) == null) {
                    throw new SQLException("Account ID " + accountId + " does not exist.", "45000", 1001);
                }
                pstmt.setBigDecimal(1, amount);
                pstmt.setInt(2, accountId);
                pstmt.executeUpdate();

                transactionDAO.logTransaction(conn, accountId, "CREDIT", amount, "Cash Deposit");
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // 3. Withdraw Money (PreparedStatement + Transaction + Business Exception)
    public void withdraw(int accountId, BigDecimal amount) throws SQLException, InsufficientBalanceException {
        String sql = "UPDATE accounts SET balance = balance - ? WHERE account_id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Account acc = getAccountById(conn, accountId);
                if (acc == null) {
                    throw new SQLException("Account ID " + accountId + " does not exist.", "45000", 1001);
                }
                if (acc.getBalance().compareTo(amount) < 0) {
                    throw new InsufficientBalanceException("Insufficient balance! Available: " + acc.getBalance());
                }

                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setBigDecimal(1, amount);
                    pstmt.setInt(2, accountId);
                    pstmt.executeUpdate();
                }

                transactionDAO.logTransaction(conn, accountId, "DEBIT", amount, "Cash Withdrawal");
                conn.commit();
            } catch (SQLException | InsufficientBalanceException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // 4. Fund Transfer (Atomic Transaction with Savepoint & Rollback)
    public void transferFunds(int fromAccountId, int toAccountId, BigDecimal amount)
            throws SQLException, InsufficientBalanceException {
        if (fromAccountId == toAccountId) {
            throw new SQLException("Source and destination accounts cannot be the same.", "45000", 1002);
        }

        String debitSql = "UPDATE accounts SET balance = balance - ? WHERE account_id = ?";
        String creditSql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            Savepoint spAfterDebit = null;

            try {
                Account sender = getAccountById(conn, fromAccountId);
                Account receiver = getAccountById(conn, toAccountId);

                if (sender == null) {
                    throw new SQLException("Sender Account ID " + fromAccountId + " not found.", "45000", 1001);
                }
                if (receiver == null) {
                    throw new SQLException("Receiver Account ID " + toAccountId + " not found.", "45000", 1001);
                }
                if (sender.getBalance().compareTo(amount) < 0) {
                    throw new InsufficientBalanceException("Transfer failed! Sender balance (" + sender.getBalance() + ") is insufficient.");
                }

                // Step A: Debit Sender
                try (PreparedStatement debitStmt = conn.prepareStatement(debitSql)) {
                    debitStmt.setBigDecimal(1, amount);
                    debitStmt.setInt(2, fromAccountId);
                    debitStmt.executeUpdate();
                }
                transactionDAO.logTransaction(conn, fromAccountId, "DEBIT", amount, "Transfer to Acc #" + toAccountId);
                spAfterDebit = conn.setSavepoint("AfterDebit");

                // Step B: Credit Receiver
                try (PreparedStatement creditStmt = conn.prepareStatement(creditSql)) {
                    creditStmt.setBigDecimal(1, amount);
                    creditStmt.setInt(2, toAccountId);
                    creditStmt.executeUpdate();
                }
                transactionDAO.logTransaction(conn, toAccountId, "CREDIT", amount, "Transfer from Acc #" + fromAccountId);

                conn.commit();
            } catch (SQLException | InsufficientBalanceException e) {
                // Full rollback to preserve atomicity of fund transfer
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // 6. View All Accounts (ResultSet + ResultSetMetaData)
    public void displayAllAccounts() throws SQLException {
        String sql = "SELECT account_id, account_holder, email, balance, account_type, created_date FROM accounts";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();

            System.out.println("\n=========================================================================================================");
            for (int i = 1; i <= columnCount; i++) {
                System.out.printf("%-18s", metaData.getColumnLabel(i).toUpperCase());
            }
            System.out.println("\n=========================================================================================================");

            boolean hasRows = false;
            while (rs.next()) {
                hasRows = true;
                for (int i = 1; i <= columnCount; i++) {
                    System.out.printf("%-18s", rs.getString(i));
                }
                System.out.println();
            }
            if (!hasRows) {
                System.out.println("No accounts available in the database.");
            }
            System.out.println("=========================================================================================================");
        }
    }

    // 7. Mini Statement Wrapper
    public void viewMiniStatement(int accountId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            if (getAccountById(conn, accountId) == null) {
                throw new SQLException("Account ID " + accountId + " does not exist.", "45000", 1001);
            }
            transactionDAO.printMiniStatement(conn, accountId);
        }
    }

    // 8. Batch Account Creation (addBatch + executeBatch)
    public int[] batchCreateAccounts(List<Account> accountList) throws SQLException {
        String sql = "INSERT INTO accounts (account_holder, email, balance, account_type, created_date) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                for (Account acc : accountList) {
                    pstmt.setString(1, acc.getAccountHolder());
                    pstmt.setString(2, acc.getEmail());
                    pstmt.setBigDecimal(3, acc.getBalance());
                    pstmt.setString(4, acc.getAccountType());
                    pstmt.setDate(5, acc.getCreatedDate());
                    pstmt.addBatch();
                }
                int[] results = pstmt.executeBatch();
                conn.commit();
                return results;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Bonus: Update Balance via Updatable ResultSet
    public boolean updateBalanceViaResultSet(int accountId, BigDecimal newBalance) throws SQLException {
        String sql = "SELECT account_id, balance FROM accounts WHERE account_id = " + accountId;
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                BigDecimal oldBalance = rs.getBigDecimal("balance");
                rs.updateBigDecimal("balance", newBalance);
                rs.updateRow();

                BigDecimal diff = newBalance.subtract(oldBalance);
                if (diff.compareTo(BigDecimal.ZERO) != 0) {
                    String type = diff.compareTo(BigDecimal.ZERO) > 0 ? "CREDIT" : "DEBIT";
                    transactionDAO.logTransaction(conn, accountId, type, diff.abs(), "Balance Adjusted via Updatable ResultSet");
                }
                return true;
            }
            return false;
        }
    }
}