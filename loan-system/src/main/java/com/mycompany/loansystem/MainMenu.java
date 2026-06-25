package com.mycompany.loansystem;

import javax.swing.*;

public class MainMenu extends JFrame {
    private final int userId;
    private final String role;

    public MainMenu(int userId, String role) {
        this.userId = userId;
        this.role = role;

        setTitle("Menu Principal - Sistema de Prestamos");
        setSize(400, 340);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JButton btnRequestLoan = new JButton("Solicitar Prestamo");
        btnRequestLoan.setBounds(100, 50, 200, 30);
        add(btnRequestLoan);

        JButton btnManageLoans = new JButton("Gestionar Prestamos");
        btnManageLoans.setBounds(100, 100, 200, 30);
        add(btnManageLoans);

        JButton btnManageClients = new JButton("Gestionar Clientes");
        btnManageClients.setBounds(100, 150, 200, 30);
        add(btnManageClients);

        JButton btnBack = new JButton("Volver al Login");
        btnBack.setBounds(100, 210, 200, 30);
        add(btnBack);

        if (!"admin".equalsIgnoreCase(role)) {
            btnManageClients.setEnabled(false);
            btnRequestLoan.setText("Solicitar Prestamo / Plazo");
        } else {
            btnRequestLoan.setEnabled(false);
        }

        btnRequestLoan.addActionListener(e -> {
            this.dispose();
            new LoanRequestForm(userId, role).setVisible(true);
        });

        btnManageLoans.addActionListener(e -> {
            this.dispose();
            new LoanManagementForm(userId, role).setVisible(true);
        });

        btnManageClients.addActionListener(e -> {
            this.dispose();
            new ClientManagementForm(userId, role).setVisible(true);
        });

        btnBack.addActionListener(e -> {
            this.dispose();
            new LoginForm().setVisible(true);
        });

        UiTheme.apply(this);
    }
}
