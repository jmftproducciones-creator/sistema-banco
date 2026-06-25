package com.mycompany.loansystem;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;

public final class UiTheme {
    private static final Color BACKGROUND = new Color(236, 240, 245);
    private static final Color SURFACE = Color.WHITE;
    private static final Color PRIMARY = new Color(18, 76, 150);
    private static final Color PRIMARY_DARK = new Color(13, 48, 96);
    private static final Color PRIMARY_SOFT = new Color(225, 236, 252);
    private static final Color DANGER = new Color(145, 38, 38);
    private static final Color DANGER_SOFT = new Color(252, 231, 231);
    private static final Color TEXT = new Color(18, 24, 32);
    private static final Color DISABLED_TEXT = new Color(83, 91, 104);
    private static final Color MUTED = new Color(72, 82, 96);
    private static final Color BORDER = new Color(157, 170, 188);
    private static final Font BASE_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 15);

    private UiTheme() {
    }

    public static void setupLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException ignored) {
            // The custom colors below still keep the app readable if the system theme is unavailable.
        }
        configureDefaults();
    }

    public static void apply(JFrame frame) {
        frame.getContentPane().setBackground(BACKGROUND);
        styleContainer(frame.getContentPane());
    }

    public static void apply(JDialog dialog) {
        dialog.getContentPane().setBackground(BACKGROUND);
        styleContainer(dialog.getContentPane());
    }

    public static void styleContainer(Container container) {
        for (Component component : container.getComponents()) {
            styleComponent(component);
            if (component instanceof Container) {
                styleContainer((Container) component);
            }
        }
    }

    private static void styleComponent(Component component) {
        component.setFont(BASE_FONT);
        component.setForeground(component.isEnabled() ? TEXT : DISABLED_TEXT);

        if (component instanceof JLabel) {
            JLabel label = (JLabel) component;
            label.setForeground(TEXT);
            if (label.getText() != null && label.getText().startsWith("<html><b>")) {
                label.setFont(TITLE_FONT);
            }
            return;
        }

        if (component instanceof JButton) {
            styleButton((JButton) component);
            return;
        }

        if (component instanceof JTextField || component instanceof JPasswordField) {
            styleField((JComponent) component);
            return;
        }

        if (component instanceof JComboBox) {
            JComboBox<?> comboBox = (JComboBox<?>) component;
            comboBox.setBackground(SURFACE);
            comboBox.setForeground(TEXT);
            comboBox.setBorder(BorderFactory.createLineBorder(BORDER));
            return;
        }

        if (component instanceof JTextArea) {
            JTextArea textArea = (JTextArea) component;
            textArea.setBackground(SURFACE);
            textArea.setForeground(TEXT);
            textArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
            return;
        }

        if (component instanceof JTable) {
            styleTable((JTable) component);
            return;
        }

        if (component instanceof JScrollPane) {
            ((JScrollPane) component).setBorder(BorderFactory.createLineBorder(BORDER));
            return;
        }

        if (component instanceof JTabbedPane) {
            component.setBackground(BACKGROUND);
            component.setForeground(TEXT);
            return;
        }

        if (component instanceof JPanel) {
            component.setBackground(BACKGROUND);
        }
    }

    private static void styleButton(JButton button) {
        String text = button.getText() == null ? "" : button.getText().toLowerCase();
        boolean destructive = text.contains("rechazar") || text.contains("eliminar");
        boolean secondary = text.contains("volver") || text.contains("cerrar") || text.contains("ver");
        Color border = destructive ? DANGER : secondary ? BORDER : PRIMARY;
        Color background = destructive ? DANGER_SOFT : secondary ? SURFACE : PRIMARY_SOFT;
        Color foreground = button.isEnabled()
                ? (destructive ? DANGER : secondary ? TEXT : PRIMARY_DARK)
                : DISABLED_TEXT;

        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(BASE_FONT.deriveFont(Font.BOLD));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }

    private static void styleField(JComponent field) {
        Border border = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(4, 6, 4, 6));
        field.setBackground(SURFACE);
        field.setForeground(field.isEnabled() ? TEXT : DISABLED_TEXT);
        field.setBorder(border);
    }

    private static void styleTable(JTable table) {
        table.setBackground(SURFACE);
        table.setForeground(TEXT);
        table.setGridColor(new Color(224, 230, 238));
        table.setSelectionBackground(new Color(214, 228, 250));
        table.setSelectionForeground(TEXT);
        table.setRowHeight(Math.max(table.getRowHeight(), 26));

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setOpaque(true);
            header.setBackground(PRIMARY_SOFT);
            header.setForeground(TEXT);
            header.setFont(BASE_FONT.deriveFont(Font.BOLD));
        }
    }

    public static Color mutedText() {
        return MUTED;
    }

    private static void configureDefaults() {
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Button.disabledText", DISABLED_TEXT);
        UIManager.put("Button.background", PRIMARY_SOFT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("TextField.inactiveForeground", DISABLED_TEXT);
        UIManager.put("PasswordField.foreground", TEXT);
        UIManager.put("PasswordField.background", SURFACE);
        UIManager.put("PasswordField.inactiveForeground", DISABLED_TEXT);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("ComboBox.disabledForeground", DISABLED_TEXT);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.selectionBackground", new Color(203, 222, 250));
        UIManager.put("TableHeader.foreground", TEXT);
        UIManager.put("TableHeader.background", PRIMARY_SOFT);
        UIManager.put("TabbedPane.foreground", TEXT);
        UIManager.put("TabbedPane.background", BACKGROUND);
    }
}
