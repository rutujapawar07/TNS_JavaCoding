package banksystem.in;

import java.sql.*;

public class ATMDatabase implements ATMoperation {
    private int accountId;
    private int pin = 0;
    private double balance = 0.00;
    private Connection connection;

    public ATMDatabase() {
        this.connection = DatabaseConnection.getConnection();
    }

    /**
     * Create a new account in database
     * 
     * @param pin Initial PIN
     * @return true if account created successfully
     */
    public boolean createAccount(int pin) {
        String sql = "INSERT INTO accounts (pin, balance) VALUES (?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, pin);
            pstmt.setDouble(2, 0.00);

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                // Get the generated account ID
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    this.accountId = rs.getInt(1);
                    this.pin = pin;
                    this.balance = 0.00;
                    System.out.println("Account created successfully! Account ID: " + accountId);
                    return true;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating account!");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Login to existing account
     * 
     * @param accountId Account ID
     * @param pin       PIN
     * @return true if login successful
     */
    public boolean login(int accountId, int pin) {
        String sql = "SELECT pin, balance FROM accounts WHERE account_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, accountId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int storedPin = rs.getInt("pin");
                if (storedPin == pin) {
                    this.accountId = accountId;
                    this.pin = storedPin;
                    this.balance = rs.getDouble("balance");
                    System.out.println("Login successful!");
                    return true;
                } else {
                    System.out.println("Invalid PIN!");
                }
            } else {
                System.out.println("Account not found!");
            }
        } catch (SQLException e) {
            System.err.println("Error during login!");
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public void deposit(double amount) {
        String updateSql = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";
        String transactionSql = "INSERT INTO transactions (account_id, transaction_type, amount, balance_after) VALUES (?, 'DEPOSIT', ?, ?)";

        try {
            connection.setAutoCommit(false); // Start transaction

            // Update balance
            try (PreparedStatement pstmt = connection.prepareStatement(updateSql)) {
                pstmt.setDouble(1, amount);
                pstmt.setInt(2, accountId);
                pstmt.executeUpdate();
            }

            // Update local balance
            balance += amount;

            // Record transaction
            try (PreparedStatement pstmt = connection.prepareStatement(transactionSql)) {
                pstmt.setInt(1, accountId);
                pstmt.setDouble(2, amount);
                pstmt.setDouble(3, balance);
                pstmt.executeUpdate();
            }

            connection.commit(); // Commit transaction
            System.out.println("Deposit successful! Amount: " + amount);

        } catch (SQLException e) {
            try {
                connection.rollback(); // Rollback on error
                System.err.println("Deposit failed! Transaction rolled back.");
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void withdraw(double amount) {
        if (amount > balance) {
            System.out.println("Insufficient funds!");
            return;
        }

        String updateSql = "UPDATE accounts SET balance = balance - ? WHERE account_id = ?";
        String transactionSql = "INSERT INTO transactions (account_id, transaction_type, amount, balance_after) VALUES (?, 'WITHDRAW', ?, ?)";

        try {
            connection.setAutoCommit(false); // Start transaction

            // Update balance
            try (PreparedStatement pstmt = connection.prepareStatement(updateSql)) {
                pstmt.setDouble(1, amount);
                pstmt.setInt(2, accountId);
                pstmt.executeUpdate();
            }

            // Update local balance
            balance -= amount;

            // Record transaction
            try (PreparedStatement pstmt = connection.prepareStatement(transactionSql)) {
                pstmt.setInt(1, accountId);
                pstmt.setDouble(2, amount);
                pstmt.setDouble(3, balance);
                pstmt.executeUpdate();
            }

            connection.commit(); // Commit transaction
            System.out.println("Withdrawal successful! Amount: " + amount);

        } catch (SQLException e) {
            try {
                connection.rollback(); // Rollback on error
                System.err.println("Withdrawal failed! Transaction rolled back.");
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void checkBalance() {
        String sql = "SELECT balance FROM accounts WHERE account_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, accountId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                balance = rs.getDouble("balance");
                System.out.println("Current Balance: " + balance);
            }
        } catch (SQLException e) {
            System.err.println("Error checking balance!");
            e.printStackTrace();
        }
    }

    /**
     * Update PIN in database
     * 
     * @param newPin New PIN
     * @return true if update successful
     */
    public boolean updatePin(int oldPin, int newPin) {
        if (oldPin != this.pin) {
            System.out.println("Invalid old PIN!");
            return false;
        }

        String sql = "UPDATE accounts SET pin = ? WHERE account_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, newPin);
            pstmt.setInt(2, accountId);

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                this.pin = newPin;
                System.out.println("PIN updated successfully!");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error updating PIN!");
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Get transaction history
     */
    public void getTransactionHistory() {
        String sql = "SELECT transaction_type, amount, balance_after, transaction_date " +
                "FROM transactions WHERE account_id = ? ORDER BY transaction_date DESC LIMIT 10";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, accountId);
            ResultSet rs = pstmt.executeQuery();

            System.out.println("\n===== Transaction History =====");
            while (rs.next()) {
                System.out.printf("%s | %s | Amount: %.2f | Balance: %.2f%n",
                        rs.getTimestamp("transaction_date"),
                        rs.getString("transaction_type"),
                        rs.getDouble("amount"),
                        rs.getDouble("balance_after"));
            }
            System.out.println("================================\n");
        } catch (SQLException e) {
            System.err.println("Error fetching transaction history!");
            e.printStackTrace();
        }
    }

    public int getPin() {
        return pin;
    }

    public void setPin(int pin) {
        this.pin = pin;
    }

    public int getAccountId() {
        return accountId;
    }

    public double getBalance() {
        return balance;
    }

    /**
     * Close database connection
     */
    public void closeConnection() {
        DatabaseConnection.closeConnection(connection);
    }
}

