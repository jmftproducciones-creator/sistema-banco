package com.mycompany.loansystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class PaymentOptionsDialog extends JDialog {
    private static final Locale APP_LOCALE = new Locale("es", "AR");
    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(APP_LOCALE);
    private static final NumberFormat NUMBER_FORMAT = NumberFormat.getNumberInstance(APP_LOCALE);
    private boolean requestConfirmed;

    static {
        NUMBER_FORMAT.setMinimumFractionDigits(2);
        NUMBER_FORMAT.setMaximumFractionDigits(2);
    }

    public PaymentOptionsDialog(
            JFrame owner,
            String productType,
            double amount,
            double interestRate,
            int termValue,
            List<PaymentOption> options) {
        super(owner, "Confirmar Solicitud", true);

        setSize(860, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        JLabel summary = new JLabel(
                "Producto: " + productType
                        + " | Monto: " + CURRENCY_FORMAT.format(amount)
                        + " | Tasa: " + NUMBER_FORMAT.format(interestRate) + "%"
                        + " | " + (PaymentCalculator.PRODUCT_FIXED_DEPOSIT.equals(productType)
                        ? "Tiempo: " + termValue + " dias"
                        : "Plazo: " + termValue + " meses"));
        summary.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        add(summary, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        for (PaymentOption option : options) {
            tabs.addTab(option.getName(), buildOptionPanel(option));
        }
        add(tabs, BorderLayout.CENTER);

        JButton submitButton = new JButton("Solicitar");
        submitButton.addActionListener(e -> {
            requestConfirmed = true;
            dispose();
        });

        JButton cancelButton = new JButton("Volver");
        cancelButton.addActionListener(e -> {
            requestConfirmed = false;
            dispose();
        });

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(cancelButton);
        footer.add(submitButton);
        add(footer, BorderLayout.SOUTH);

        UiTheme.apply(this);
    }

    public boolean isRequestConfirmed() {
        return requestConfirmed;
    }

    private JPanel buildOptionPanel(PaymentOption option) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel description = new JLabel(
                "<html><b>" + option.getName() + "</b><br/>"
                        + option.getDescription()
                        + "<br/>Total interes: " + CURRENCY_FORMAT.format(option.getTotalInterest())
                        + " | Total a pagar: " + CURRENCY_FORMAT.format(option.getTotalPayment())
                        + "</html>");
        panel.add(description, BorderLayout.NORTH);

        if (option.hasDetailRows()) {
            String[] columns = {"Concepto", "Valor"};
            DefaultTableModel detailModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (String[] detailRow : option.getDetailRows()) {
                detailModel.addRow(new Object[]{detailRow[0], formatDetailValue(detailRow[0], detailRow[1])});
            }

            JTable detailTable = new JTable(detailModel);
            detailTable.setRowHeight(28);
            panel.add(new JScrollPane(detailTable), BorderLayout.CENTER);
            return panel;
        }

        String[] columns = {"Periodo", "Interes", "Cuota", "Amortizacion", "Capital pendiente"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (PaymentInstallment installment : option.getInstallments()) {
            model.addRow(new Object[]{
                    installment.getPeriod(),
                    CURRENCY_FORMAT.format(installment.getInterest()),
                    CURRENCY_FORMAT.format(installment.getPayment()),
                    CURRENCY_FORMAT.format(installment.getAmortization()),
                    CURRENCY_FORMAT.format(installment.getRemainingBalance())
            });
        }

        JTable table = new JTable(model);
        table.setRowHeight(24);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private String formatDetailValue(String label, String rawValue) {
        if ("Fecha de retiro".equals(label)) {
            return rawValue;
        }

        if ("Tiempo (dias)".equals(label)) {
            return rawValue;
        }

        try {
            double numericValue = Double.parseDouble(rawValue);
            if ("Tasa (%)".equals(label)) {
                return NUMBER_FORMAT.format(numericValue) + "%";
            }
            return CURRENCY_FORMAT.format(numericValue);
        } catch (NumberFormatException ex) {
            return rawValue;
        }
    }
}
