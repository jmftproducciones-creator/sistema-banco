package com.mycompany.loansystem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {
    private DatabaseInitializer() {
    }

    public static void initialize() {
        try (Connection connection = DatabaseManager.getConnection();
             Statement statement = connection.createStatement()) {
            createBaseTables(statement);
            normalizeSchema(connection, statement);
            createPaymentTables(statement);
            seedUsers(connection);
            seedInterestRates(connection);
            migrateClientRelationships(statement);
            createMissingClientProfiles(statement);
            migrateLoanRelationships(statement);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo inicializar el esquema MySQL.", e);
        }
    }

    private static void createBaseTables(Statement statement) throws SQLException {
        statement.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "username VARCHAR(50) UNIQUE NOT NULL, "
                        + "password VARCHAR(255) NOT NULL, "
                        + "name VARCHAR(100) NOT NULL, "
                        + "email VARCHAR(100) UNIQUE NOT NULL, "
                        + "role VARCHAR(20) NOT NULL, "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                        + ")");

        statement.executeUpdate(
                "CREATE TABLE IF NOT EXISTS clients ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "user_id INT NULL, "
                        + "nombre VARCHAR(50) NOT NULL, "
                        + "apellido VARCHAR(50) NOT NULL, "
                        + "dni VARCHAR(20) UNIQUE NOT NULL, "
                        + "direccion VARCHAR(255), "
                        + "telefono VARCHAR(20), "
                        + "email VARCHAR(100), "
                        + "tipo_cuenta VARCHAR(50), "
                        + "saldo DECIMAL(10,2) DEFAULT 0.00, "
                        + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                        + ")");

        statement.executeUpdate(
                "CREATE TABLE IF NOT EXISTS loans ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "user_id INT NOT NULL, "
                        + "client_id INT NULL, "
                        + "product_type VARCHAR(50) NOT NULL, "
                        + "requester_name VARCHAR(100) NOT NULL, "
                        + "requester_username VARCHAR(50) NOT NULL, "
                        + "amount DECIMAL(15,2) NOT NULL, "
                        + "interest_rate DECIMAL(12,2) NOT NULL, "
                        + "term_months INT NOT NULL, "
                        + "status ENUM('pending', 'approved', 'rejected', 'paid') DEFAULT 'pending', "
                        + "request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                        + "approval_date TIMESTAMP NULL"
                        + ")");

        statement.executeUpdate(
                "CREATE TABLE IF NOT EXISTS interest_rates ("
                        + "product_type VARCHAR(50) PRIMARY KEY, "
                        + "interest_rate DECIMAL(12,2) NOT NULL, "
                        + "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
                        + ")");
    }

    private static void createPaymentTables(Statement statement) throws SQLException {
        statement.executeUpdate(
                "CREATE TABLE IF NOT EXISTS payment_requests ("
                        + "id INT AUTO_INCREMENT PRIMARY KEY, "
                        + "loan_id INT NOT NULL, "
                        + "user_id INT NOT NULL, "
                        + "proof_path VARCHAR(500) NOT NULL, "
                        + "status ENUM('pending', 'approved', 'rejected') DEFAULT 'pending', "
                        + "request_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                        + "review_date TIMESTAMP NULL, "
                        + "CONSTRAINT fk_payment_requests_loan FOREIGN KEY (loan_id) REFERENCES loans(id), "
                        + "CONSTRAINT fk_payment_requests_user FOREIGN KEY (user_id) REFERENCES users(id)"
                        + ")");
    }

    private static void normalizeSchema(Connection connection, Statement statement) throws SQLException {
        statement.executeUpdate("ALTER TABLE users MODIFY role VARCHAR(20) NOT NULL");
        statement.executeUpdate("ALTER TABLE loans MODIFY amount DECIMAL(15,2) NOT NULL");
        statement.executeUpdate("ALTER TABLE loans MODIFY interest_rate DECIMAL(12,2) NOT NULL");

        if (!columnExists(connection, "clients", "user_id")) {
            statement.executeUpdate("ALTER TABLE clients ADD COLUMN user_id INT NULL AFTER id");
        }
        if (!columnExists(connection, "loans", "client_id")) {
            statement.executeUpdate("ALTER TABLE loans ADD COLUMN client_id INT NULL AFTER user_id");
        }

        if (!indexExists(connection, "clients", "ux_clients_user_id")) {
            statement.executeUpdate("ALTER TABLE clients ADD UNIQUE KEY ux_clients_user_id (user_id)");
        }
        if (!indexExists(connection, "loans", "idx_loans_client_id")) {
            statement.executeUpdate("ALTER TABLE loans ADD INDEX idx_loans_client_id (client_id)");
        }
        if (!indexExists(connection, "loans", "idx_loans_user_id")) {
            statement.executeUpdate("ALTER TABLE loans ADD INDEX idx_loans_user_id (user_id)");
        }

        if (!constraintExists(connection, "clients", "fk_clients_user")) {
            statement.executeUpdate("ALTER TABLE clients ADD CONSTRAINT fk_clients_user FOREIGN KEY (user_id) REFERENCES users(id)");
        }
        if (!constraintExists(connection, "loans", "fk_loans_user")) {
            statement.executeUpdate("ALTER TABLE loans ADD CONSTRAINT fk_loans_user FOREIGN KEY (user_id) REFERENCES users(id)");
        }
        if (!constraintExists(connection, "loans", "fk_loans_client")) {
            statement.executeUpdate("ALTER TABLE loans ADD CONSTRAINT fk_loans_client FOREIGN KEY (client_id) REFERENCES clients(id)");
        }
    }

    private static void seedUsers(Connection connection) throws SQLException {
        String sql = "INSERT INTO users (username, password, name, email, role) "
                + "VALUES (?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "username = username";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            insertUser(statement, "admin", "admin123", "Administrator", "admin@example.com", "admin");
            insertUser(statement, "user1", "user123", "John Doe", "user1@example.com", "client");
        }
    }

    private static void seedInterestRates(Connection connection) throws SQLException {
        String sql = "INSERT INTO interest_rates (product_type, interest_rate) "
                + "VALUES (?, ?) "
                + "ON DUPLICATE KEY UPDATE product_type = VALUES(product_type)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            insertInterestRate(statement, PaymentCalculator.PRODUCT_LOAN, 12.00);
            insertInterestRate(statement, PaymentCalculator.PRODUCT_FIXED_DEPOSIT, 35.00);
        }
    }

    private static void migrateClientRelationships(Statement statement) throws SQLException {
        statement.executeUpdate("UPDATE users SET role = 'client' WHERE LOWER(role) <> 'admin'");

        statement.executeUpdate(
                "UPDATE clients c "
                        + "JOIN users u ON LOWER(u.email) = LOWER(c.email) "
                        + "SET c.user_id = u.id "
                        + "WHERE c.user_id IS NULL AND LOWER(u.role) = 'client'");
    }

    private static void createMissingClientProfiles(Statement statement) throws SQLException {
        statement.executeUpdate(
                "INSERT INTO clients (user_id, nombre, apellido, dni, direccion, telefono, email, tipo_cuenta, saldo) "
                        + "SELECT u.id, "
                        + "CASE "
                        + "WHEN LOCATE(' ', TRIM(u.name)) > 0 THEN SUBSTRING(TRIM(u.name), 1, LOCATE(' ', TRIM(u.name)) - 1) "
                        + "ELSE TRIM(u.name) "
                        + "END AS nombre, "
                        + "CASE "
                        + "WHEN LOCATE(' ', TRIM(u.name)) > 0 THEN SUBSTRING(TRIM(u.name), LOCATE(' ', TRIM(u.name)) + 1) "
                        + "ELSE 'Cliente' "
                        + "END AS apellido, "
                        + "CONCAT('LEGACY-', u.id) AS dni, "
                        + "'Pendiente de actualizar' AS direccion, "
                        + "'Pendiente de actualizar' AS telefono, "
                        + "u.email, "
                        + "'Caja de Ahorro' AS tipo_cuenta, "
                        + "0.00 AS saldo "
                        + "FROM users u "
                        + "LEFT JOIN clients c ON c.user_id = u.id "
                        + "WHERE LOWER(u.role) = 'client' AND c.id IS NULL");
    }

    private static void migrateLoanRelationships(Statement statement) throws SQLException {
        statement.executeUpdate(
                "UPDATE loans l "
                        + "JOIN users u ON LOWER(u.username) = LOWER(l.requester_username) "
                        + "SET l.user_id = u.id "
                        + "WHERE LOWER(u.role) = 'client' AND l.user_id <> u.id");

        statement.executeUpdate(
                "UPDATE loans l "
                        + "JOIN clients c ON c.user_id = l.user_id "
                        + "SET l.client_id = c.id "
                        + "WHERE l.client_id IS NULL");
    }

    private static boolean columnExists(Connection connection, String tableName, String columnName) throws SQLException {
        String sql = "SELECT 1 FROM information_schema.columns "
                + "WHERE table_schema = DATABASE() AND table_name = ? AND column_name = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tableName);
            statement.setString(2, columnName);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private static boolean indexExists(Connection connection, String tableName, String indexName) throws SQLException {
        String sql = "SELECT 1 FROM information_schema.statistics "
                + "WHERE table_schema = DATABASE() AND table_name = ? AND index_name = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tableName);
            statement.setString(2, indexName);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private static boolean constraintExists(Connection connection, String tableName, String constraintName) throws SQLException {
        String sql = "SELECT 1 FROM information_schema.table_constraints "
                + "WHERE table_schema = DATABASE() AND table_name = ? AND constraint_name = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tableName);
            statement.setString(2, constraintName);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private static void insertUser(
            PreparedStatement statement,
            String username,
            String password,
            String name,
            String email,
            String role) throws SQLException {
        statement.setString(1, username);
        statement.setString(2, password);
        statement.setString(3, name);
        statement.setString(4, email);
        statement.setString(5, role);
        statement.executeUpdate();
    }

    private static void insertInterestRate(
            PreparedStatement statement,
            String productType,
            double interestRate) throws SQLException {
        statement.setString(1, productType);
        statement.setDouble(2, interestRate);
        statement.executeUpdate();
    }
}
