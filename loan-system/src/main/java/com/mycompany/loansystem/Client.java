package com.mycompany.loansystem;

import java.io.Serializable;

public class Client implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final Integer userId;
    private final String username;
    private final String nombre;
    private final String apellido;
    private final String dni;
    private final String direccion;
    private final String telefono;
    private final String email;
    private final String tipoCuenta;
    private final double saldo;

    public Client(
            int id,
            Integer userId,
            String username,
            String nombre,
            String apellido,
            String dni,
            String direccion,
            String telefono,
            String email,
            String tipoCuenta,
            double saldo) {
        this.id = id;
        this.userId = userId;
        this.username = username;
        this.nombre = nombre;
        this.apellido = apellido;
        this.dni = dni;
        this.direccion = direccion;
        this.telefono = telefono;
        this.email = email;
        this.tipoCuenta = tipoCuenta;
        this.saldo = saldo;
    }

    public int getId() {
        return id;
    }

    public Integer getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getDni() {
        return dni;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getEmail() {
        return email;
    }

    public String getTipoCuenta() {
        return tipoCuenta;
    }

    public double getSaldo() {
        return saldo;
    }

    public String getFullName() {
        return (nombre + " " + apellido).trim();
    }
}
