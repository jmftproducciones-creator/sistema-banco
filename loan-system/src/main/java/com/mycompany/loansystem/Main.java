package com.mycompany.loansystem;

public class Main {
    public static void main(String[] args) {
        UiTheme.setupLookAndFeel();
        // Launch login form
        javax.swing.SwingUtilities.invokeLater(() -> {
            new LoginForm().setVisible(true);
        });
    }
}
