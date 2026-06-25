package com.mycompany.loansystem;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class LoanManagementForm extends JFrame {
    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(new Locale("es", "AR"));

    private final int userId;
    private final String role;
    private final JTable table;
    private final DefaultTableModel model;
    private final JTextArea historyArea;
    private final JButton btnReject;
    private List<Loan> currentLoans = new ArrayList<>();

    public LoanManagementForm(int userId, String role) {
        this.userId = userId;
        this.role = role;

        setTitle("Gestion de Solicitudes");
        setSize(1120, 620);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        String[] columns = {"ID", "Cliente", "Tipo", "Beneficiario", "Usuario", "Monto", "Tasa", "Plazo", "Estado", "Pago", "Fecha Solicitud"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(20, 20, 1060, 300);
        add(scroll);

        JLabel historyLabel = new JLabel("Historial y ficha del cliente");
        historyLabel.setBounds(20, 335, 220, 25);
        add(historyLabel);

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);
        JScrollPane historyScroll = new JScrollPane(historyArea);
        historyScroll.setBounds(20, 365, 1060, 140);
        add(historyScroll);

        JButton btnApprove = new JButton("Aprobar");
        btnApprove.setBounds(20, 530, 120, 30);
        add(btnApprove);

        btnReject = new JButton("Rechazar");
        btnReject.setBounds(190, 530, 120, 30);
        add(btnReject);

        JButton btnRates = new JButton("Editar Tasas");
        btnRates.setBounds(320, 530, 120, 30);
        add(btnRates);

        JButton btnPay = new JButton("Pagar");
        btnPay.setBounds(450, 530, 120, 30);
        add(btnPay);

        JButton btnViewProof = new JButton("Ver Comprobante");
        btnViewProof.setBounds(580, 530, 140, 30);
        add(btnViewProof);

        JButton btnApprovePayment = new JButton("Aceptar Pago");
        btnApprovePayment.setBounds(730, 530, 120, 30);
        add(btnApprovePayment);

        JButton btnRejectPayment = new JButton("Rechazar Pago");
        btnRejectPayment.setBounds(860, 530, 120, 30);
        add(btnRejectPayment);

        JButton btnBack = new JButton("Volver");
        btnBack.setBounds(990, 530, 90, 30);
        add(btnBack);

        if (!"admin".equals(role)) {
            btnApprove.setEnabled(false);
            btnReject.setEnabled(false);
            btnRates.setEnabled(false);
            btnApprovePayment.setEnabled(false);
            btnRejectPayment.setEnabled(false);
        } else {
            btnPay.setEnabled(false);
        }

        loadLoans();

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateHistoryPanel();
                updateDecisionButtons();
            }
        });

        btnApprove.addActionListener(e -> updateStatus("approved"));
        btnReject.addActionListener(e -> updateStatus("rejected"));
        btnRates.addActionListener(e -> editInterestRates());
        btnPay.addActionListener(e -> uploadPaymentProof());
        btnViewProof.addActionListener(e -> openPaymentProof());
        btnApprovePayment.addActionListener(e -> reviewPayment("approved"));
        btnRejectPayment.addActionListener(e -> reviewPayment("rejected"));
        btnBack.addActionListener(e -> {
            this.dispose();
            new MainMenu(userId, role).setVisible(true);
        });

        updateDecisionButtons();
        UiTheme.apply(this);
    }

    private void loadLoans() {
        model.setRowCount(0);
        try {
            currentLoans = "admin".equalsIgnoreCase(role)
                    ? new ArrayList<>(AppRepository.getAllLoans())
                    : new ArrayList<>(AppRepository.getLoansForUser(userId));

            for (Loan loan : currentLoans) {
                Object[] row = {
                        loan.getId(),
                        loan.hasClientLinked() ? loan.getClientId() : "Sin cliente",
                        loan.getProductType(),
                        loan.getRequesterName(),
                        loan.getRequesterUsername(),
                        CURRENCY_FORMAT.format(loan.getAmount()),
                        loan.getInterestRate() + "%",
                        formatTerm(loan),
                        loan.getStatus(),
                        getPaymentSummary(loan),
                        loan.getRequestDate()
                };
                model.addRow(row);
            }

            if (!currentLoans.isEmpty()) {
                table.setRowSelectionInterval(0, 0);
            } else {
                historyArea.setText("No hay solicitudes cargadas.");
            }
        } catch (IllegalStateException ex) {
            currentLoans = new ArrayList<>();
            historyArea.setText(ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void updateHistoryPanel() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= currentLoans.size()) {
            historyArea.setText("Seleccione una solicitud para ver el historial del beneficiario.");
            return;
        }

        Loan loan = currentLoans.get(selectedRow);
        try {
            Client client = AppRepository.getClientById(loan.getClientId());
            LoanHistorySummary summary = AppRepository.getHistorySummaryForClient(
                    loan.getClientId(),
                    loan.getRequesterName(),
                    loan.getRequesterUsername());

            String historyText;
            if (client == null) {
                historyText = "Beneficiario: " + summary.getRequesterName()
                        + " (" + summary.getRequesterUsername() + ")\n"
                        + "Solicitud actual: " + loan.getProductType()
                        + " por " + CURRENCY_FORMAT.format(loan.getAmount())
                        + " a " + loan.getInterestRate() + "% en " + loan.getTermMonths() + " meses.\n"
                        + "Pago: " + getPaymentSummary(loan) + "\n"
                        + "Advertencia: esta solicitud no tiene un cliente asociado en la base. Revise si es un dato legado.";
            } else {
                historyText = "Cliente: " + client.getFullName()
                        + " | Usuario: " + client.getUsername() + "\n"
                        + "Cliente ID: " + client.getId()
                        + " | DNI: " + client.getDni()
                        + " | Cuenta: " + client.getTipoCuenta() + "\n"
                        + "Saldo actual: " + CURRENCY_FORMAT.format(client.getSaldo())
                        + " | Telefono: " + client.getTelefono()
                        + " | Email: " + client.getEmail() + "\n"
                        + "Direccion: " + client.getDireccion() + "\n"
                        + "Solicitud actual: " + loan.getProductType()
                        + " por " + CURRENCY_FORMAT.format(loan.getAmount())
                        + " a " + loan.getInterestRate() + "% en " + loan.getTermMonths() + " meses.\n"
                        + "Pago: " + getPaymentSummary(loan) + "\n"
                        + "Historial del cliente: " + summary.getTotalRequests() + " solicitudes.\n"
                        + "Aprobadas: " + summary.getApprovedRequests()
                        + " | Rechazadas: " + summary.getRejectedRequests()
                        + " | Pendientes: " + summary.getPendingRequests() + "\n"
                        + "Monto total solicitado: " + CURRENCY_FORMAT.format(summary.getTotalRequestedAmount()) + "\n"
                        + "Monto total aprobado: " + CURRENCY_FORMAT.format(summary.getTotalApprovedAmount()) + "\n"
                        + "Monto total rechazado: " + CURRENCY_FORMAT.format(summary.getTotalRejectedAmount()) + "\n"
                        + "Use la ficha y el historial del cliente para fundamentar la aprobacion o el rechazo.";
            }

            historyArea.setText(historyText);
            historyArea.setCaretPosition(0);
        } catch (IllegalStateException ex) {
            historyArea.setText(ex.getMessage());
        }
    }

    private void updateStatus(String status) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una solicitud.");
            return;
        }

        Loan loan = currentLoans.get(selectedRow);
        if ("rejected".equals(status) && PaymentCalculator.PRODUCT_FIXED_DEPOSIT.equals(loan.getProductType())) {
            JOptionPane.showMessageDialog(this, "Los plazos fijos no se rechazan desde gestion.");
            updateDecisionButtons();
            return;
        }

        LoanHistorySummary summary = AppRepository.getHistorySummaryForClient(
                loan.getClientId(),
                loan.getRequesterName(),
                loan.getRequesterUsername());
        String actionLabel = "approved".equals(status) ? "aprobar" : "rechazar";
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Va a " + actionLabel + " la solicitud de " + loan.getRequesterName()
                        + " (" + loan.getRequesterUsername() + ").\n"
                        + "Historial: " + summary.getApprovedRequests() + " aprobadas, "
                        + summary.getRejectedRequests() + " rechazadas, "
                        + summary.getPendingRequests() + " pendientes.\n"
                        + "Desea continuar?",
                "Confirmar decision",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean updated = AppRepository.updateLoanStatus(loan.getId(), status);
            if (!updated) {
                JOptionPane.showMessageDialog(this, "No se encontro la solicitud seleccionada.");
                return;
            }
            loadLoans();
            JOptionPane.showMessageDialog(this, "Estado actualizado.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo actualizar el estado: " + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void updateDecisionButtons() {
        if (!"admin".equalsIgnoreCase(role)) {
            btnReject.setEnabled(false);
            return;
        }

        Loan loan = getSelectedLoanWithoutMessage();
        boolean canReject = loan != null && !PaymentCalculator.PRODUCT_FIXED_DEPOSIT.equals(loan.getProductType());
        btnReject.setEnabled(canReject);
        btnReject.setToolTipText(canReject ? null : "Los plazos fijos no se rechazan.");
    }

    private Loan getSelectedLoanWithoutMessage() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            return null;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        if (modelRow < 0 || modelRow >= currentLoans.size()) {
            return null;
        }
        return currentLoans.get(modelRow);
    }

    private void uploadPaymentProof() {
        Loan loan = getSelectedLoan();
        if (loan == null) {
            return;
        }
        if (!PaymentCalculator.PRODUCT_LOAN.equals(loan.getProductType())) {
            JOptionPane.showMessageDialog(this, "Solo los prestamos permiten cargar pagos.");
            return;
        }
        if (!"approved".equalsIgnoreCase(loan.getStatus())) {
            JOptionPane.showMessageDialog(this, "Solo se pueden pagar prestamos aprobados.");
            return;
        }

        PaymentRequest existingPayment = AppRepository.getPendingPaymentRequestForLoan(loan.getId());
        if (existingPayment != null) {
            JOptionPane.showMessageDialog(this, "Este prestamo ya tiene un pago pendiente de revision.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleccionar comprobante de pago");
        chooser.setFileFilter(new FileNameExtensionFilter("Imagenes", "jpg", "jpeg", "png", "gif", "bmp"));
        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = chooser.getSelectedFile();
        try {
            String extension = getExtension(selectedFile.getName());
            Path proofDirectory = Path.of("data", "payment-proofs");
            Files.createDirectories(proofDirectory);
            Path proofPath = proofDirectory.resolve("prestamo-" + loan.getId() + "-" + System.currentTimeMillis() + extension);
            Files.copy(selectedFile.toPath(), proofPath, StandardCopyOption.REPLACE_EXISTING);

            AppRepository.createPaymentRequest(loan.getId(), userId, proofPath.toString());
            loadLoans();
            JOptionPane.showMessageDialog(this, "Comprobante cargado. Queda pendiente de revision del administrador.");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo cargar el comprobante: " + ex.getMessage());
        }
    }

    private void openPaymentProof() {
        Loan loan = getSelectedLoan();
        if (loan == null) {
            return;
        }

        PaymentRequest paymentRequest = AppRepository.getLatestPaymentRequestForLoan(loan.getId());
        if (paymentRequest == null) {
            JOptionPane.showMessageDialog(this, "La solicitud seleccionada no tiene comprobante de pago.");
            return;
        }

        File proofFile = new File(paymentRequest.getProofPath());
        if (!proofFile.exists()) {
            JOptionPane.showMessageDialog(this, "No se encontro la foto del comprobante en: " + paymentRequest.getProofPath());
            return;
        }

        try {
            Desktop.getDesktop().open(proofFile);
        } catch (IOException | UnsupportedOperationException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo abrir el comprobante: " + ex.getMessage());
        }
    }

    private void reviewPayment(String status) {
        Loan loan = getSelectedLoan();
        if (loan == null) {
            return;
        }

        PaymentRequest paymentRequest = AppRepository.getPendingPaymentRequestForLoan(loan.getId());
        if (paymentRequest == null) {
            JOptionPane.showMessageDialog(this, "La solicitud seleccionada no tiene un pago pendiente.");
            return;
        }

        String actionLabel = "approved".equals(status) ? "aceptar" : "rechazar";
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Va a " + actionLabel + " el pago de " + loan.getRequesterName() + ".\n"
                        + "Desea continuar?",
                "Confirmar pago",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean updated = AppRepository.reviewPaymentRequest(paymentRequest.getId(), status);
            if (!updated) {
                JOptionPane.showMessageDialog(this, "El pago pendiente ya no existe o ya fue revisado.");
                return;
            }
            loadLoans();
            JOptionPane.showMessageDialog(this, "Pago actualizado.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo revisar el pago: " + ex.getMessage());
        }
    }

    private Loan getSelectedLoan() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione una solicitud.");
            return null;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        if (modelRow < 0 || modelRow >= currentLoans.size()) {
            JOptionPane.showMessageDialog(this, "Seleccione una solicitud valida.");
            return null;
        }
        return currentLoans.get(modelRow);
    }

    private String getPaymentSummary(Loan loan) {
        if (!PaymentCalculator.PRODUCT_LOAN.equals(loan.getProductType())) {
            return "No aplica";
        }
        if ("paid".equalsIgnoreCase(loan.getStatus())) {
            return "Pagado";
        }

        PaymentRequest paymentRequest = AppRepository.getLatestPaymentRequestForLoan(loan.getId());
        if (paymentRequest == null) {
            return "Sin pago";
        }
        if ("pending".equalsIgnoreCase(paymentRequest.getStatus())) {
            return "Pago pendiente";
        }
        if ("approved".equalsIgnoreCase(paymentRequest.getStatus())) {
            return "Pago aceptado";
        }
        if ("rejected".equalsIgnoreCase(paymentRequest.getStatus())) {
            return "Pago rechazado";
        }
        return paymentRequest.getStatus();
    }

    private String formatTerm(Loan loan) {
        String unit = PaymentCalculator.PRODUCT_FIXED_DEPOSIT.equals(loan.getProductType()) ? " dias" : " meses";
        return loan.getTermMonths() + unit;
    }

    private String getExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0) {
            return ".jpg";
        }
        return fileName.substring(dotIndex).toLowerCase(Locale.ROOT);
    }

    private void editInterestRates() {
        Map<String, Double> rates;
        try {
            rates = AppRepository.getInterestRates();
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return;
        }

        JTextField txtLoanRate = new JTextField(String.valueOf(rates.getOrDefault(PaymentCalculator.PRODUCT_LOAN, 0.0)));
        JTextField txtFixedDepositRate = new JTextField(String.valueOf(rates.getOrDefault(PaymentCalculator.PRODUCT_FIXED_DEPOSIT, 0.0)));

        JPanel panel = new JPanel(new java.awt.GridLayout(0, 1, 0, 6));
        panel.add(new JLabel("Tasa de prestamos (%):"));
        panel.add(txtLoanRate);
        panel.add(new JLabel("Tasa de plazo fijo anual (%):"));
        panel.add(txtFixedDepositRate);

        int option = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Editar Tasas",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            double loanRate = Double.parseDouble(txtLoanRate.getText().trim());
            double fixedDepositRate = Double.parseDouble(txtFixedDepositRate.getText().trim());
            if (loanRate < 0 || fixedDepositRate < 0) {
                JOptionPane.showMessageDialog(this, "Las tasas no pueden ser negativas.");
                return;
            }

            AppRepository.updateInterestRate(PaymentCalculator.PRODUCT_LOAN, loanRate);
            AppRepository.updateInterestRate(PaymentCalculator.PRODUCT_FIXED_DEPOSIT, fixedDepositRate);
            JOptionPane.showMessageDialog(this, "Tasas actualizadas.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese tasas numericas validas.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudieron actualizar las tasas: " + ex.getMessage());
        }
    }
}
