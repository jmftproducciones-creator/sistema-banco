package com.mycompany.loansystem;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class AppRepository {
    static {
        DatabaseInitializer.initialize();
    }

    private AppRepository() {
    }

    public static User authenticate(String username, String password) {
        String sql = "SELECT id, username, password, name, email, role "
                + "FROM users WHERE LOWER(username) = LOWER(?) AND password = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo autenticar contra MySQL.", e);
        }
    }

    public static User getUserById(int userId) {
        String sql = "SELECT id, username, password, name, email, role FROM users WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar el usuario en MySQL.", e);
        }
    }

    public static Client getClientByUserId(int userId) {
        String sql = "SELECT c.id, c.user_id, u.username, c.nombre, c.apellido, c.dni, c.direccion, "
                + "c.telefono, c.email, c.tipo_cuenta, c.saldo "
                + "FROM clients c "
                + "JOIN users u ON u.id = c.user_id "
                + "WHERE c.user_id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapClient(resultSet);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar el cliente asociado al usuario.", e);
        }
    }

    public static Client getClientById(Integer clientId) {
        if (clientId == null) {
            return null;
        }

        String sql = "SELECT c.id, c.user_id, u.username, c.nombre, c.apellido, c.dni, c.direccion, "
                + "c.telefono, c.email, c.tipo_cuenta, c.saldo "
                + "FROM clients c "
                + "LEFT JOIN users u ON u.id = c.user_id "
                + "WHERE c.id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, clientId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapClient(resultSet);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar el cliente.", e);
        }
    }

    public static Loan addLoan(int userId, String productType, double amount, double interestRate, int termMonths) throws IOException {
        User user = getUserById(userId);
        if (user == null) {
            throw new IllegalStateException("No se encontro el usuario solicitante.");
        }
        if ("admin".equalsIgnoreCase(user.getRole())) {
            throw new IllegalStateException("El administrador no puede solicitar prestamos ni plazos fijos.");
        }

        Client client = getClientByUserId(userId);
        if (client == null) {
            throw new IllegalStateException("El usuario no tiene un cliente asociado. Solicite al administrador que complete la ficha del cliente.");
        }

        Loan loan = new Loan(
                0,
                userId,
                client.getId(),
                productType,
                client.getFullName(),
                user.getUsername(),
                amount,
                interestRate,
                termMonths);

        String sql = "INSERT INTO loans "
                + "(user_id, client_id, product_type, requester_name, requester_username, amount, interest_rate, term_months, status, request_date, approval_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, loan.getUserId());
            statement.setInt(2, loan.getClientId());
            statement.setString(3, loan.getProductType());
            statement.setString(4, loan.getRequesterName());
            statement.setString(5, loan.getRequesterUsername());
            statement.setDouble(6, loan.getAmount());
            statement.setDouble(7, loan.getInterestRate());
            statement.setInt(8, loan.getTermMonths());
            statement.setString(9, loan.getStatus());
            statement.setTimestamp(10, Timestamp.valueOf(loan.getRequestDate()));
            statement.setTimestamp(11, null);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Loan(
                            keys.getInt(1),
                            loan.getUserId(),
                            loan.getClientId(),
                            loan.getProductType(),
                            loan.getRequesterName(),
                            loan.getRequesterUsername(),
                            loan.getAmount(),
                            loan.getInterestRate(),
                            loan.getTermMonths(),
                            loan.getStatus(),
                            loan.getRequestDate(),
                            loan.getApprovalDate());
                }
            }

            throw new SQLException("MySQL no devolvio el ID generado del prestamo.");
        } catch (SQLException e) {
            throw new IOException("No se pudo guardar el prestamo en MySQL.", e);
        }
    }

    public static List<Loan> getLoansForUser(int userId) {
        String sql = "SELECT id, user_id, client_id, product_type, requester_name, requester_username, amount, interest_rate, "
                + "term_months, status, request_date, approval_date "
                + "FROM loans WHERE user_id = ? ORDER BY request_date DESC";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            return readLoans(statement);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron consultar los productos del usuario en MySQL.", e);
        }
    }

    public static List<Loan> getAllLoans() {
        String sql = "SELECT id, user_id, client_id, product_type, requester_name, requester_username, amount, interest_rate, "
                + "term_months, status, request_date, approval_date "
                + "FROM loans ORDER BY request_date DESC";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            return readLoans(statement);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron consultar los prestamos en MySQL.", e);
        }
    }

    public static LoanHistorySummary getHistorySummaryForClient(Integer clientId, String fallbackName, String fallbackUsername) {
        Client client = getClientById(clientId);
        String requesterName = client != null ? client.getFullName() : fallbackName;
        String requesterUsername = client != null ? client.getUsername() : fallbackUsername;

        if (clientId == null) {
            return new LoanHistorySummary(0, requesterName, requesterUsername, 0, 0, 0, 0, 0, 0, 0);
        }

        String sql = "SELECT COUNT(*) AS total_requests, "
                + "SUM(CASE WHEN status = 'approved' THEN 1 ELSE 0 END) AS approved_requests, "
                + "SUM(CASE WHEN status = 'rejected' THEN 1 ELSE 0 END) AS rejected_requests, "
                + "SUM(CASE WHEN status NOT IN ('approved', 'rejected') THEN 1 ELSE 0 END) AS pending_requests, "
                + "COALESCE(SUM(amount), 0) AS total_requested_amount, "
                + "COALESCE(SUM(CASE WHEN status = 'approved' THEN amount ELSE 0 END), 0) AS total_approved_amount, "
                + "COALESCE(SUM(CASE WHEN status = 'rejected' THEN amount ELSE 0 END), 0) AS total_rejected_amount "
                + "FROM loans WHERE client_id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, clientId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new LoanHistorySummary(
                            clientId,
                            requesterName,
                            requesterUsername,
                            resultSet.getInt("total_requests"),
                            resultSet.getInt("approved_requests"),
                            resultSet.getInt("rejected_requests"),
                            resultSet.getInt("pending_requests"),
                            resultSet.getDouble("total_requested_amount"),
                            resultSet.getDouble("total_approved_amount"),
                            resultSet.getDouble("total_rejected_amount"));
                }
            }

            return new LoanHistorySummary(clientId, requesterName, requesterUsername, 0, 0, 0, 0, 0, 0, 0);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo calcular el historial del cliente en MySQL.", e);
        }
    }

    public static boolean updateLoanStatus(int loanId, String status) throws IOException {
        if ("rejected".equalsIgnoreCase(status) && isFixedDeposit(loanId)) {
            throw new IllegalArgumentException("Los plazos fijos no se pueden rechazar.");
        }

        String sql = "UPDATE loans SET status = ?, approval_date = ? WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            statement.setInt(3, loanId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IOException("No se pudo actualizar el estado del producto en MySQL.", e);
        }
    }

    private static boolean isFixedDeposit(int loanId) {
        String sql = "SELECT product_type FROM loans WHERE id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, loanId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next()
                        && PaymentCalculator.PRODUCT_FIXED_DEPOSIT.equals(resultSet.getString("product_type"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo validar el tipo de producto en MySQL.", e);
        }
    }

    public static void addClient(
            String username,
            String password,
            String nombre,
            String apellido,
            String dni,
            String direccion,
            String telefono,
            String email,
            String tipoCuenta,
            double saldo) throws IOException {
        String checkUserSql = "SELECT id FROM users WHERE LOWER(username) = LOWER(?) OR LOWER(email) = LOWER(?)";
        String checkClientSql = "SELECT id FROM clients WHERE LOWER(dni) = LOWER(?)";
        String insertUserSql = "INSERT INTO users (username, password, name, email, role) VALUES (?, ?, ?, ?, 'client')";
        String insertClientSql = "INSERT INTO clients (user_id, nombre, apellido, dni, direccion, telefono, email, tipo_cuenta, saldo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseManager.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement checkUserStatement = connection.prepareStatement(checkUserSql);
                 PreparedStatement checkClientStatement = connection.prepareStatement(checkClientSql);
                 PreparedStatement insertUserStatement = connection.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement insertClientStatement = connection.prepareStatement(insertClientSql)) {
                checkUserStatement.setString(1, username);
                checkUserStatement.setString(2, email);
                try (ResultSet resultSet = checkUserStatement.executeQuery()) {
                    if (resultSet.next()) {
                        throw new IllegalArgumentException("Ya existe un usuario o email con esos datos.");
                    }
                }

                checkClientStatement.setString(1, dni);
                try (ResultSet resultSet = checkClientStatement.executeQuery()) {
                    if (resultSet.next()) {
                        throw new IllegalArgumentException("Ya existe un cliente con ese DNI.");
                    }
                }

                insertUserStatement.setString(1, username);
                insertUserStatement.setString(2, password);
                insertUserStatement.setString(3, (nombre + " " + apellido).trim());
                insertUserStatement.setString(4, email);
                insertUserStatement.executeUpdate();

                int generatedUserId;
                try (ResultSet keys = insertUserStatement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se pudo recuperar el usuario creado.");
                    }
                    generatedUserId = keys.getInt(1);
                }

                insertClientStatement.setInt(1, generatedUserId);
                insertClientStatement.setString(2, nombre);
                insertClientStatement.setString(3, apellido);
                insertClientStatement.setString(4, dni);
                insertClientStatement.setString(5, direccion);
                insertClientStatement.setString(6, telefono);
                insertClientStatement.setString(7, email);
                insertClientStatement.setString(8, tipoCuenta);
                insertClientStatement.setDouble(9, saldo);
                insertClientStatement.executeUpdate();

                connection.commit();
            } catch (IllegalArgumentException e) {
                connection.rollback();
                throw e;
            } catch (SQLException e) {
                connection.rollback();
                throw new IOException("No se pudo guardar el cliente con su usuario en MySQL.", e);
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IOException("No se pudo abrir la transaccion para guardar el cliente.", e);
        }
    }

    public static List<Client> getAllClients() {
        String sql = "SELECT c.id, c.user_id, u.username, c.nombre, c.apellido, c.dni, c.direccion, c.telefono, "
                + "c.email, c.tipo_cuenta, c.saldo "
                + "FROM clients c "
                + "LEFT JOIN users u ON u.id = c.user_id "
                + "ORDER BY c.apellido, c.nombre";

        List<Client> clients = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                clients.add(mapClient(resultSet));
            }
            return clients;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron consultar los clientes en MySQL.", e);
        }
    }

    public static boolean updateClientPassword(int clientId, String newPassword) throws IOException {
        String sql = "UPDATE users u "
                + "JOIN clients c ON c.user_id = u.id "
                + "SET u.password = ? "
                + "WHERE c.id = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newPassword);
            statement.setInt(2, clientId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IOException("No se pudo cambiar la contrasena del cliente en MySQL.", e);
        }
    }

    public static boolean resetPassword(String username, String email, String newPassword) {
        String sql = "UPDATE users SET password = ? "
                + "WHERE LOWER(username) = LOWER(?) AND LOWER(email) = LOWER(?)";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newPassword);
            statement.setString(2, username);
            statement.setString(3, email);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo recuperar la contrasena en MySQL.", e);
        }
    }

    public static double getInterestRateForProduct(String productType) {
        String sql = "SELECT interest_rate FROM interest_rates WHERE product_type = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, productType);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getDouble("interest_rate");
                }
            }
            throw new IllegalStateException("No hay tasa configurada para " + productType + ".");
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar la tasa de interes en MySQL.", e);
        }
    }

    public static Map<String, Double> getInterestRates() {
        String sql = "SELECT product_type, interest_rate FROM interest_rates ORDER BY product_type";
        Map<String, Double> rates = new LinkedHashMap<>();

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                rates.put(resultSet.getString("product_type"), resultSet.getDouble("interest_rate"));
            }
            return rates;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudieron consultar las tasas de interes en MySQL.", e);
        }
    }

    public static void updateInterestRate(String productType, double interestRate) throws IOException {
        String sql = "UPDATE interest_rates SET interest_rate = ? WHERE product_type = ?";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setDouble(1, interestRate);
            statement.setString(2, productType);
            if (statement.executeUpdate() == 0) {
                throw new SQLException("No existe la tasa para " + productType + ".");
            }
        } catch (SQLException e) {
            throw new IOException("No se pudo actualizar la tasa de interes en MySQL.", e);
        }
    }

    public static PaymentRequest getLatestPaymentRequestForLoan(int loanId) {
        String sql = "SELECT id, loan_id, user_id, proof_path, status, request_date, review_date "
                + "FROM payment_requests WHERE loan_id = ? ORDER BY request_date DESC, id DESC LIMIT 1";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, loanId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapPaymentRequest(resultSet);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar el comprobante de pago en MySQL.", e);
        }
    }

    public static PaymentRequest getPendingPaymentRequestForLoan(int loanId) {
        String sql = "SELECT id, loan_id, user_id, proof_path, status, request_date, review_date "
                + "FROM payment_requests WHERE loan_id = ? AND status = 'pending' "
                + "ORDER BY request_date DESC, id DESC LIMIT 1";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, loanId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapPaymentRequest(resultSet);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo consultar el pago pendiente en MySQL.", e);
        }
    }

    public static void createPaymentRequest(int loanId, int userId, String proofPath) throws IOException {
        String loanSql = "SELECT user_id, product_type, status FROM loans WHERE id = ?";
        String pendingSql = "SELECT id FROM payment_requests WHERE loan_id = ? AND status = 'pending'";
        String insertSql = "INSERT INTO payment_requests (loan_id, user_id, proof_path, status) VALUES (?, ?, ?, 'pending')";

        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement loanStatement = connection.prepareStatement(loanSql);
             PreparedStatement pendingStatement = connection.prepareStatement(pendingSql);
             PreparedStatement insertStatement = connection.prepareStatement(insertSql)) {
            loanStatement.setInt(1, loanId);
            try (ResultSet resultSet = loanStatement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("No se encontro el prestamo seleccionado.");
                }
                if (resultSet.getInt("user_id") != userId) {
                    throw new IllegalArgumentException("Solo el solicitante puede cargar el pago de este prestamo.");
                }
                if (!PaymentCalculator.PRODUCT_LOAN.equals(resultSet.getString("product_type"))) {
                    throw new IllegalArgumentException("Solo los prestamos permiten cargar pagos.");
                }
                if (!"approved".equalsIgnoreCase(resultSet.getString("status"))) {
                    throw new IllegalArgumentException("Solo se pueden pagar prestamos aprobados.");
                }
            }

            pendingStatement.setInt(1, loanId);
            try (ResultSet resultSet = pendingStatement.executeQuery()) {
                if (resultSet.next()) {
                    throw new IllegalArgumentException("Este prestamo ya tiene un pago pendiente de revision.");
                }
            }

            insertStatement.setInt(1, loanId);
            insertStatement.setInt(2, userId);
            insertStatement.setString(3, proofPath);
            insertStatement.executeUpdate();
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (SQLException e) {
            throw new IOException("No se pudo guardar el comprobante de pago en MySQL.", e);
        }
    }

    public static boolean reviewPaymentRequest(int paymentRequestId, String status) throws IOException {
        if (!"approved".equals(status) && !"rejected".equals(status)) {
            throw new IllegalArgumentException("Estado de pago invalido.");
        }

        String selectSql = "SELECT loan_id FROM payment_requests WHERE id = ? AND status = 'pending' FOR UPDATE";
        String updatePaymentSql = "UPDATE payment_requests SET status = ?, review_date = ? WHERE id = ?";
        String updateLoanSql = "UPDATE loans SET status = 'paid' WHERE id = ? AND status = 'approved'";

        try (Connection connection = DatabaseManager.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement selectStatement = connection.prepareStatement(selectSql);
                 PreparedStatement updatePaymentStatement = connection.prepareStatement(updatePaymentSql);
                 PreparedStatement updateLoanStatement = connection.prepareStatement(updateLoanSql)) {
                selectStatement.setInt(1, paymentRequestId);

                int loanId;
                try (ResultSet resultSet = selectStatement.executeQuery()) {
                    if (!resultSet.next()) {
                        connection.rollback();
                        return false;
                    }
                    loanId = resultSet.getInt("loan_id");
                }

                updatePaymentStatement.setString(1, status);
                updatePaymentStatement.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                updatePaymentStatement.setInt(3, paymentRequestId);
                updatePaymentStatement.executeUpdate();

                if ("approved".equals(status)) {
                    updateLoanStatement.setInt(1, loanId);
                    updateLoanStatement.executeUpdate();
                }

                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IOException("No se pudo revisar el pago en MySQL.", e);
        }
    }

    private static User mapUser(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getInt("id"),
                resultSet.getString("username"),
                resultSet.getString("password"),
                resultSet.getString("name"),
                resultSet.getString("email"),
                resultSet.getString("role"));
    }

    private static Client mapClient(ResultSet resultSet) throws SQLException {
        return new Client(
                resultSet.getInt("id"),
                resultSet.getObject("user_id", Integer.class),
                resultSet.getString("username"),
                resultSet.getString("nombre"),
                resultSet.getString("apellido"),
                resultSet.getString("dni"),
                resultSet.getString("direccion"),
                resultSet.getString("telefono"),
                resultSet.getString("email"),
                resultSet.getString("tipo_cuenta"),
                resultSet.getDouble("saldo"));
    }

    private static PaymentRequest mapPaymentRequest(ResultSet resultSet) throws SQLException {
        return new PaymentRequest(
                resultSet.getInt("id"),
                resultSet.getInt("loan_id"),
                resultSet.getInt("user_id"),
                resultSet.getString("proof_path"),
                resultSet.getString("status"),
                toLocalDateTime(resultSet.getTimestamp("request_date")),
                toLocalDateTime(resultSet.getTimestamp("review_date")));
    }

    private static List<Loan> readLoans(PreparedStatement statement) throws SQLException {
        List<Loan> loans = new ArrayList<>();

        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                loans.add(new Loan(
                        resultSet.getInt("id"),
                        resultSet.getInt("user_id"),
                        resultSet.getObject("client_id", Integer.class),
                        resultSet.getString("product_type"),
                        resultSet.getString("requester_name"),
                        resultSet.getString("requester_username"),
                        resultSet.getDouble("amount"),
                        resultSet.getDouble("interest_rate"),
                        resultSet.getInt("term_months"),
                        resultSet.getString("status"),
                        toLocalDateTime(resultSet.getTimestamp("request_date")),
                        toLocalDateTime(resultSet.getTimestamp("approval_date"))));
            }
        }

        return loans;
    }

    private static LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }
}
