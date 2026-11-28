package com.sarthak.bank;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class AccountDao {
    private static final String SELECT =
            "SELECT id, holder_name, account_type, balance FROM accounts";
    private final Database database;

    AccountDao(Database database) {
        this.database = database;
    }

    long create(String name, Account.Type type, BigDecimal balance) throws SQLException {
        String sql = "INSERT INTO accounts (holder_name, account_type, balance) VALUES (?, ?, ?)";
        try (var connection = database.connect();
             var statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);
            statement.setString(2, type.name());
            statement.setBigDecimal(3, balance);
            statement.executeUpdate();
            try (var keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new SQLException("The database did not return an account ID.");
            }
        }
    }

    List<Account> findAll() throws SQLException {
        List<Account> accounts = new ArrayList<>();
        try (var connection = database.connect();
             var statement = connection.prepareStatement(SELECT + " ORDER BY id");
             var rows = statement.executeQuery()) {
            while (rows.next()) {
                accounts.add(readAccount(rows));
            }
        }
        return accounts;
    }

    Optional<Account> findById(long id) throws SQLException {
        try (var connection = database.connect();
             var statement = connection.prepareStatement(SELECT + " WHERE id = ?")) {
            statement.setLong(1, id);
            try (var rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(readAccount(rows)) : Optional.empty();
            }
        }
    }

    boolean update(long id, String name, Account.Type type) throws SQLException {
        String sql = "UPDATE accounts SET holder_name = ?, account_type = ? WHERE id = ?";
        try (var connection = database.connect();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, type.name());
            statement.setLong(3, id);
            return statement.executeUpdate() == 1;
        }
    }

    boolean delete(long id) throws SQLException {
        try (var connection = database.connect();
             var statement = connection.prepareStatement("DELETE FROM accounts WHERE id = ?")) {
            statement.setLong(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private static Account readAccount(ResultSet row) throws SQLException {
        return new Account(row.getLong("id"), row.getString("holder_name"),
                Account.Type.valueOf(row.getString("account_type")), row.getBigDecimal("balance"));
    }
}
