package com.mycompany.loansystem;

import javax.swing.*;

public class LoginForm extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnTogglePassword;
    private JButton btnForgotPassword;
    private char passwordEchoChar;

    public LoginForm() {
        setTitle("Login - Sistema de Prestamos");
        setSize(340, 240);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        addLabel("Usuario:", 30, 30);
        txtUsername = addField(100, 30);

        addLabel("Contrasena:", 30, 70);
        txtPassword = new JPasswordField();
        txtPassword.setBounds(100, 70, 150, 25);
        passwordEchoChar = txtPassword.getEchoChar();
        add(txtPassword);

        btnTogglePassword = new JButton("Ver");
        btnTogglePassword.setBounds(255, 70, 60, 25);
        add(btnTogglePassword);

        btnLogin = new JButton("Iniciar Sesion");
        btnLogin.setBounds(100, 110, 140, 30);
        add(btnLogin);

        btnForgotPassword = new JButton("Olvide mi contrasena");
        btnForgotPassword.setBounds(80, 150, 180, 30);
        add(btnForgotPassword);

        btnLogin.addActionListener(e -> login());
        btnTogglePassword.addActionListener(e -> togglePasswordVisibility());
        btnForgotPassword.addActionListener(e -> resetPassword());

        UiTheme.apply(this);
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, complete todos los campos.");
            return;
        }

        try {
            User user = AppRepository.authenticate(username, password);
            if (user != null) {
                JOptionPane.showMessageDialog(this, "Login exitoso.");
                this.dispose();
                new MainMenu(user.getId(), user.getRole()).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Usuario o contrasena incorrectos.");
            }
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void togglePasswordVisibility() {
        boolean isHidden = txtPassword.getEchoChar() != 0;
        txtPassword.setEchoChar(isHidden ? (char) 0 : passwordEchoChar);
        btnTogglePassword.setText(isHidden ? "Ocultar" : "Ver");
    }

    private void resetPassword() {
        JTextField usernameField = new JTextField(txtUsername.getText().trim());
        JTextField emailField = new JTextField();
        JPasswordField newPasswordField = new JPasswordField();
        JPasswordField repeatPasswordField = new JPasswordField();

        JPanel panel = new JPanel(new java.awt.GridLayout(0, 1, 0, 6));
        panel.add(new JLabel("Usuario:"));
        panel.add(usernameField);
        panel.add(new JLabel("Email registrado:"));
        panel.add(emailField);
        panel.add(new JLabel("Nueva contrasena:"));
        panel.add(newPasswordField);
        panel.add(new JLabel("Repetir contrasena:"));
        panel.add(repeatPasswordField);

        int option = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Recuperar contrasena",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String newPassword = new String(newPasswordField.getPassword()).trim();
        String repeatPassword = new String(repeatPasswordField.getPassword()).trim();

        if (username.isEmpty() || email.isEmpty() || newPassword.isEmpty() || repeatPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos para recuperar la contrasena.");
            return;
        }
        if (!newPassword.equals(repeatPassword)) {
            JOptionPane.showMessageDialog(this, "Las contrasenas no coinciden.");
            return;
        }

        try {
            if (AppRepository.resetPassword(username, email, newPassword)) {
                JOptionPane.showMessageDialog(this, "Contrasena actualizada. Ya puede iniciar sesion.");
                txtUsername.setText(username);
                txtPassword.setText("");
                txtPassword.requestFocusInWindow();
            } else {
                JOptionPane.showMessageDialog(this, "No se encontro un usuario con ese email.");
            }
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void addLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, 80, 25);
        add(label);
    }

    private JTextField addField(int x, int y) {
        JTextField txt = new JTextField();
        txt.setBounds(x, y, 150, 25);
        add(txt);
        return txt;
    }
}
