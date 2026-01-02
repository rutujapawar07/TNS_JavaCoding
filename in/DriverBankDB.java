package banksystem.in;

import java.util.Scanner;

public class DriverBankDB {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        ATMDatabase atm = new ATMDatabase();

        System.out.println("===== Welcome to Bank System =====");
        System.out.println("1. Create New Account");
        System.out.println("2. Login to Existing Account");
        System.out.print("Enter choice: ");
        int choice = sc.nextInt();

        if (choice == 1) {
            // Create new account
            System.out.print("Enter PIN to set: ");
            int pin = sc.nextInt();
            if (atm.createAccount(pin)) {
                System.out.println("Account created successfully!");
                System.out.println("Your Account ID: " + atm.getAccountId());
                System.out.println("Please remember this ID for future login.");
            } else {
                System.out.println("Failed to create account!");
                System.exit(0);
            }
        } else if (choice == 2) {
            // Login to existing account
            System.out.print("Enter Account ID: ");
            int accountId = sc.nextInt();
            System.out.print("Enter PIN: ");
            int pin = sc.nextInt();

            if (!atm.login(accountId, pin)) {
                System.out.println("Login failed!");
                System.exit(0);
            }
        } else {
            System.out.println("Invalid choice!");
            System.exit(0);
        }

        System.out.println("----------------");

        // Main menu loop
        for (;;) {
            System.out.println("\n===== ATM Menu =====");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Display Balance");
            System.out.println("4. Update PIN");
            System.out.println("5. Display PIN");
            System.out.println("6. Transaction History");
            System.out.println("7. Exit");
            System.out.print("Enter Choice: ");

            switch (sc.nextInt()) {
                case 1:
                    System.out.print("Enter Money to deposit: ");
                    double depositAmount = sc.nextDouble();
                    if (depositAmount <= 0) {
                        System.out.println("Invalid amount!");
                    } else {
                        atm.deposit(depositAmount);
                    }
                    break;

                case 2:
                    System.out.print("Enter Money to withdraw: ");
                    double withdrawAmount = sc.nextDouble();
                    if (withdrawAmount <= 0) {
                        System.out.println("Invalid amount!");
                    } else if (withdrawAmount > atm.getBalance()) {
                        System.out.println("Insufficient funds!");
                    } else {
                        atm.withdraw(withdrawAmount);
                    }
                    break;

                case 3:
                    atm.checkBalance();
                    break;

                case 4:
                    System.out.print("Enter Old PIN: ");
                    int oldPin = sc.nextInt();
                    System.out.print("Enter New PIN: ");
                    int newPin = sc.nextInt();
                    atm.updatePin(oldPin, newPin);
                    break;

                case 5:
                    System.out.println("Your PIN: " + atm.getPin());
                    break;

                case 6:
                    atm.getTransactionHistory();
                    break;

                case 7:
                    System.out.println("Thank you for using our service!");
                    atm.closeConnection();
                    sc.close();
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}
