package com.sarthak.bank;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

record Database(String url, String username, String password) {
    static Database fromEnvironment() {
        String url = System.getenv().getOrDefault(
                "DB_URL", "jdbc:mysql://localhost:3306/jdbc_bank_demo");
        String username = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (username == null || username.isBlank() || password == null) {
            throw new IllegalArgumentException("Set DB_USER and DB_PASSWORD before running.");
        }
        return new Database(url, username, password);
    }

    Connection connect() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
