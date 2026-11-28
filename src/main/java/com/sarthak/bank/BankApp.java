package com.sarthak.bank;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public final class BankApp {
    private final AccountDao accounts;
    private final Scanner input;

    private BankApp(AccountDao accounts, Scanner input) {
        this.accounts = accounts;
        this.input = input;
    }

    public static void main(String[] args) {
        try (var input = new Scanner(System.in)) {
            Database database = Database.fromEnvironment();
            try (var connection = database.connect()) {
                System.out.println("Connected to MySQL.");
            }
            new BankApp(new AccountDao(database), input).run();
        } catch (IllegalArgumentException error) {
            System.err.println(error.getMessage());
        } catch (SQLException error) {
            System.err.println("Could not connect to MySQL. Check the server, URL and credentials.");
            printDatabaseError(error);
        } catch (NoSuchElementException endOfInput) {
            System.out.println("\nGoodbye.");
        }
    }

    private void run() {
        while (true) {
            System.out.println("""

                    === Bank Management System ===
                    1. Create account
                    2. List accounts
                    3. Find account by ID
                    4. Update holder details
                    5. Delete account
                    0. Exit""");
            try {
                switch (prompt("Choose an option: ")) {
                    case "1" -> create();
                    case "2" -> list();
                    case "3" -> accounts.findById(readId()).ifPresentOrElse(
                            this::printAccount, () -> System.out.println("Account not found."));
                    case "4" -> update();
                    case "5" -> delete();
                    case "0" -> {
                        System.out.println("Goodbye.");
                        return;
                    }
                    default -> System.out.println("Choose a number from 0 to 5.");
                }
            } catch (IllegalArgumentException error) {
                System.out.println(error.getMessage());
            } catch (SQLException error) {
                printDatabaseError(error);
            }
        }
    }

    private void create() throws SQLException {
        long id = accounts.create(readName(), readType(), readBalance());
        System.out.println("Account created. ID: " + id);
    }

    private void list() throws SQLException {
        var results = accounts.findAll();
        if (results.isEmpty()) {
            System.out.println("No accounts yet.");
        }
        results.forEach(this::printAccount);
    }

    private void update() throws SQLException {
        long id = readId();
        boolean updated = accounts.update(id, readName(), readType());
        System.out.println(updated ? "Account updated." : "Account not found.");
    }

    private void delete() throws SQLException {
        long id = readId();
        if (!prompt("Type DELETE to confirm permanent deletion: ").equals("DELETE")) {
            System.out.println("Deletion cancelled.");
            return;
        }
        System.out.println(accounts.delete(id) ? "Account deleted." : "Account not found.");
    }

    private void printAccount(Account account) {
        System.out.printf("#%d | %s | %s | INR %s%n", account.id(), account.holderName(),
                account.type(), account.balance().toPlainString());
    }

    private long readId() {
        try {
            long id = Long.parseLong(prompt("Account ID: "));
            if (id > 0) {
                return id;
            }
        } catch (NumberFormatException ignored) {
            // All malformed or out-of-range IDs use the same message.
        }
        throw new IllegalArgumentException("Enter a valid positive account ID.");
    }

    private String readName() {
        String name = prompt("Account holder name: ");
        if (name.isEmpty() || name.codePointCount(0, name.length()) > 100) {
            throw new IllegalArgumentException("Enter a name of 1 to 100 characters.");
        }
        return name;
    }

    private Account.Type readType() {
        return switch (prompt("Account type (SAVINGS/CURRENT): ").toUpperCase(Locale.ROOT)) {
            case "SAVINGS" -> Account.Type.SAVINGS;
            case "CURRENT" -> Account.Type.CURRENT;
            default -> throw new IllegalArgumentException("Choose SAVINGS or CURRENT.");
        };
    }

    private BigDecimal readBalance() {
        String amount = prompt("Opening balance in INR: ");
        if (!amount.matches("[0-9]{1,10}(\\.[0-9]{1,2})?")) {
            throw new IllegalArgumentException("Enter an amount from 0 to 9999999999.99 with up to two decimal places.");
        }
        return new BigDecimal(amount).setScale(2);
    }

    private String prompt(String label) {
        System.out.print(label);
        return input.nextLine().strip();
    }

    private static void printDatabaseError(SQLException error) {
        System.err.printf("Database error (SQLState %s, code %d).%n",
                error.getSQLState(), error.getErrorCode());
    }
}
