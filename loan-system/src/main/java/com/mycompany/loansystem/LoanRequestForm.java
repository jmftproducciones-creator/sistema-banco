package com.mycompany.loansystem;

import javax.swing.*;
import java.io.IOException;
import java.util.List;

public class LoanRequestForm extends JFrame {
    private final int userId;
    private final String role;
    private final Client client;
    private JLabel lblTerm;
    private JLabel lblClientInfo;
    private JLabel lblInterestRate;
    private JComboBox<String> comboProductType;
    private JTextField txtAmount;
    private JTextField txtTermMonths;

    public LoanRequestForm(int userId, String role) {
        this.userId = userId;
        this.role = role;
        this.client = "admin".equalsIgnoreCase(role) ? null : AppRepository.getClientByUserId(userId);

        setTitle("Solicitar Producto Financiero");
        setSize(430, 360);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        if ("admin".equalsIgnoreCase(role)) {
            JOptionPane.showMessageDialog(this, "El administrador no puede solicitar prestamos ni plazos fijos.");
            dispose();
            new MainMenu(userId, role).setVisible(true);
            return;
        }

        if (client == null) {
            JOptionPane.showMessageDialog(this, "El usuario no tiene un cliente asociado. Contacte al administrador.");
            dispose();
            new MainMenu(userId, role).setVisible(true);
            return;
        }

        lblClientInfo = new JLabel("<html>Beneficiario: <b>" + client.getFullName() + "</b> | Usuario: <b>"
                + client.getUsername() + "</b><br/>DNI: " + client.getDni() + " | Cuenta: " + client.getTipoCuenta() + "</html>");
        lblClientInfo.setBounds(30, 10, 360, 45);
        add(lblClientInfo);

        addLabel("Producto:", 30, 65);
        comboProductType = new JComboBox<>(new String[]{
                PaymentCalculator.PRODUCT_LOAN,
                PaymentCalculator.PRODUCT_FIXED_DEPOSIT
        });
        comboProductType.setBounds(170, 65, 180, 25);
        add(comboProductType);

        addLabel("Monto:", 30, 105);
        txtAmount = addField(170, 105);

        addLabel("Tasa vigente:", 30, 145);
        lblInterestRate = new JLabel();
        lblInterestRate.setBounds(170, 145, 180, 25);
        add(lblInterestRate);

        lblTerm = addLabel("Plazo (meses):", 30, 185);
        txtTermMonths = addField(170, 185);

        JButton btnSubmit = new JButton("Enviar Solicitud");
        btnSubmit.setBounds(130, 245, 170, 30);
        add(btnSubmit);

        JButton btnBack = new JButton("Volver");
        btnBack.setBounds(130, 280, 170, 30);
        add(btnBack);

        btnSubmit.addActionListener(e -> submitRequest());
        comboProductType.addActionListener(e -> updateLabelsForProductType());
        btnBack.addActionListener(e -> {
            this.dispose();
            new MainMenu(userId, role).setVisible(true);
        });

        updateLabelsForProductType();
        UiTheme.apply(this);
    }

    private void submitRequest() {
        try {
            String productType = comboProductType.getSelectedItem().toString();
            double amount = Double.parseDouble(txtAmount.getText());
            double interestRate = AppRepository.getInterestRateForProduct(productType);
            int termMonths = Integer.parseInt(txtTermMonths.getText());

            if (amount <= 0 || termMonths <= 0) {
                JOptionPane.showMessageDialog(this, "Ingrese valores mayores que cero.");
                return;
            }

            List<PaymentOption> options = PaymentCalculator.buildOptions(productType, amount, interestRate, termMonths);
            PaymentOptionsDialog dialog = new PaymentOptionsDialog(this, productType, amount, interestRate, termMonths, options);
            dialog.setVisible(true);

            if (!dialog.isRequestConfirmed()) {
                JOptionPane.showMessageDialog(this, "Solicitud cancelada. No se guardo en el sistema.");
                return;
            }

            AppRepository.addLoan(userId, productType, amount, interestRate, termMonths);
            JOptionPane.showMessageDialog(this, productType + " solicitado exitosamente.");
            this.dispose();
            new MainMenu(userId, role).setVisible(true);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Por favor, ingrese valores numericos validos.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar la solicitud: " + ex.getMessage());
        }
    }

    private void updateLabelsForProductType() {
        String productType = comboProductType.getSelectedItem().toString();
        if (PaymentCalculator.PRODUCT_FIXED_DEPOSIT.equals(productType)) {
            lblTerm.setText("Tiempo (dias):");
        } else {
            lblTerm.setText("Plazo (meses):");
        }

        try {
            lblInterestRate.setText(AppRepository.getInterestRateForProduct(productType) + "%");
        } catch (IllegalStateException ex) {
            lblInterestRate.setText("Sin configurar");
        }
    }

    private JLabel addLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, 130, 25);
        add(label);
        return label;
    }

    private JTextField addField(int x, int y) {
        JTextField txt = new JTextField();
        txt.setBounds(x, y, 180, 25);
        add(txt);
        return txt;
    }
}
