package com.mycompany.loansystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.IOException;
import java.util.List;

public class ClientManagementForm extends JFrame {
    private final int userId;
    private final String role;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtNombre;
    private JTextField txtApellido;
    private JTextField txtDni;
    private JTextField txtDireccion;
    private JTextField txtTelefono;
    private JTextField txtEmail;
    private JTextField txtSaldo;
    private JComboBox<String> comboCuenta;

    public ClientManagementForm(int userId, String role) {
        this.userId = userId;
        this.role = role;

        setTitle("Gestion de Clientes");
        setSize(480, 560);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        addLabel("Usuario:", 30, 30);
        txtUsername = addField(170, 30);
        addLabel("Contrasena:", 30, 70);
        txtPassword = new JPasswordField();
        txtPassword.setBounds(170, 70, 220, 25);
        add(txtPassword);

        addLabel("Nombre:", 30, 110);
        txtNombre = addField(170, 110);
        addLabel("Apellido:", 30, 150);
        txtApellido = addField(170, 150);
        addLabel("DNI:", 30, 190);
        txtDni = addField(170, 190);
        addLabel("Direccion:", 30, 230);
        txtDireccion = addField(170, 230);
        addLabel("Telefono:", 30, 270);
        txtTelefono = addField(170, 270);
        addLabel("Email:", 30, 310);
        txtEmail = addField(170, 310);
        addLabel("Tipo de Cuenta:", 30, 350);
        comboCuenta = new JComboBox<>(new String[]{"Caja de Ahorro", "Cuenta Corriente"});
        comboCuenta.setBounds(170, 350, 220, 25);
        add(comboCuenta);

        addLabel("Saldo Inicial:", 30, 390);
        txtSaldo = addField(170, 390);

        JButton btnGuardar = new JButton("Guardar Cliente");
        btnGuardar.setBounds(160, 435, 150, 30);
        add(btnGuardar);

        JButton btnMostrar = new JButton("Mostrar Clientes");
        btnMostrar.setBounds(160, 475, 150, 30);
        add(btnMostrar);

        JButton btnBack = new JButton("Volver");
        btnBack.setBounds(330, 475, 100, 30);
        add(btnBack);

        btnGuardar.addActionListener(e -> guardarCliente());
        btnMostrar.addActionListener(e -> mostrarClientes());
        btnBack.addActionListener(e -> {
            this.dispose();
            new MainMenu(userId, role).setVisible(true);
        });

        UiTheme.apply(this);
    }

    private void guardarCliente() {
        if (txtUsername.getText().isEmpty() || txtPassword.getPassword().length == 0
                || txtNombre.getText().isEmpty() || txtApellido.getText().isEmpty() || txtDni.getText().isEmpty()
                || txtDireccion.getText().isEmpty() || txtTelefono.getText().isEmpty() || txtEmail.getText().isEmpty()
                || txtSaldo.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete todos los campos.");
            return;
        }

        double saldo;
        try {
            saldo = Double.parseDouble(txtSaldo.getText());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Saldo invalido.");
            return;
        }

        try {
            AppRepository.addClient(
                    txtUsername.getText().trim(),
                    new String(txtPassword.getPassword()),
                    txtNombre.getText().trim(),
                    txtApellido.getText().trim(),
                    txtDni.getText().trim(),
                    txtDireccion.getText().trim(),
                    txtTelefono.getText().trim(),
                    txtEmail.getText().trim(),
                    comboCuenta.getSelectedItem().toString(),
                    saldo);
            JOptionPane.showMessageDialog(this, "Cliente guardado.");
            clearFields();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo guardar el cliente: " + ex.getMessage());
        }
    }

    private void mostrarClientes() {
        JFrame ventana = new JFrame("Listado de Clientes");
        ventana.setSize(900, 450);
        ventana.setLocationRelativeTo(this);
        ventana.setLayout(new java.awt.BorderLayout());

        String[] columnas = {"ID", "Usuario", "Nombre", "Apellido", "DNI", "Direccion", "Telefono", "Email", "Tipo de Cuenta", "Saldo"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);
        ventana.add(scroll, java.awt.BorderLayout.CENTER);

        JPanel panelBotones = new JPanel();
        JButton btnCambiarContrasena = new JButton("Cambiar Contrasena");
        JButton btnCerrar = new JButton("Volver");
        panelBotones.add(btnCambiarContrasena);
        panelBotones.add(btnCerrar);
        ventana.add(panelBotones, java.awt.BorderLayout.SOUTH);

        btnCambiarContrasena.addActionListener(e -> cambiarContrasena(tabla, modelo));
        btnCerrar.addActionListener(e -> ventana.dispose());

        try {
            List<Client> clients = AppRepository.getAllClients();
            for (Client client : clients) {
                Object[] fila = {
                    client.getId(),
                    client.getUsername(),
                    client.getNombre(),
                    client.getApellido(),
                    client.getDni(),
                    client.getDireccion(),
                    client.getTelefono(),
                    client.getEmail(),
                    client.getTipoCuenta(),
                    client.getSaldo()
                };
                modelo.addRow(fila);
            }
            UiTheme.apply(ventana);
            ventana.setVisible(true);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            ventana.dispose();
        }
    }

    private void cambiarContrasena(JTable tabla, DefaultTableModel modelo) {
        int selectedRow = tabla.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente.");
            return;
        }

        int modelRow = tabla.convertRowIndexToModel(selectedRow);
        int clientId = (Integer) modelo.getValueAt(modelRow, 0);
        String username = String.valueOf(modelo.getValueAt(modelRow, 1));

        JPasswordField nuevaContrasena = new JPasswordField();
        JPasswordField repetirContrasena = new JPasswordField();
        JPanel panel = new JPanel(new java.awt.GridLayout(0, 1, 0, 6));
        panel.add(new JLabel("Usuario: " + username));
        panel.add(new JLabel("Nueva contrasena:"));
        panel.add(nuevaContrasena);
        panel.add(new JLabel("Repetir contrasena:"));
        panel.add(repetirContrasena);

        int option = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Cambiar Contrasena",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (option != JOptionPane.OK_OPTION) {
            return;
        }

        String password = new String(nuevaContrasena.getPassword()).trim();
        String repeatedPassword = new String(repetirContrasena.getPassword()).trim();
        if (password.isEmpty() || repeatedPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete la nueva contrasena.");
            return;
        }
        if (!password.equals(repeatedPassword)) {
            JOptionPane.showMessageDialog(this, "Las contrasenas no coinciden.");
            return;
        }

        try {
            if (AppRepository.updateClientPassword(clientId, password)) {
                JOptionPane.showMessageDialog(this, "Contrasena actualizada.");
            } else {
                JOptionPane.showMessageDialog(this, "El cliente no tiene un usuario asociado.");
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo cambiar la contrasena: " + ex.getMessage());
        }
    }

    private void clearFields() {
        txtUsername.setText("");
        txtPassword.setText("");
        txtNombre.setText("");
        txtApellido.setText("");
        txtDni.setText("");
        txtDireccion.setText("");
        txtTelefono.setText("");
        txtEmail.setText("");
        txtSaldo.setText("");
    }

    private void addLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setBounds(x, y, 120, 25);
        add(label);
    }

    private JTextField addField(int x, int y) {
        JTextField txt = new JTextField();
        txt.setBounds(x, y, 200, 25);
        add(txt);
        return txt;
    }
}
