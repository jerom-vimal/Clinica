/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.clinica;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author jerom
 */
public class GestorClinica {

    private static final String DB_URL = "jdbc:sqlite:C:" + "\\Users\\robin\\OneDrive\\Documents\\robin\\5if\\prog_orientada_objeto\\proyecto\\base.db";

    private List<Usuario> usuarios = new ArrayList<>();

    public GestorClinica() {
        cargarUsuariosDepuisBase();
    }

    private Connection abrirConexion() {
        Connection cnx = null;
        try {
            Class.forName("org.sqlite.JDBC");
            cnx = DriverManager.getConnection(DB_URL);
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        }
        return cnx;
    }

    public void cargarUsuariosDepuisBase() {
        usuarios.clear();
        Connection cnx = abrirConexion();
        if (cnx == null) {
            return;
        }
        try {
            Statement cmd = cnx.createStatement();
            ResultSet rst = cmd.executeQuery("SELECT id_usuario, apellido, nombre, email, contrasena, telefono, rol FROM Usuario");
            while (rst.next()) {
                usuarios.add(new Usuario(
                    rst.getInt("id_usuario"),
                    rst.getString("apellido"),
                    rst.getString("nombre"),
                    rst.getString("email"),
                    rst.getString("contrasena"),
                    rst.getString("telefono"),
                    rst.getString("rol")
                ));
            }
            rst.close();
            cmd.close();
            cnx.close();
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        }
    }

    public List<Usuario> obtenerUsuariosPorRol(String rol) {
        List<Usuario> lista = new ArrayList<>();
        Connection cnx = abrirConexion();
        if (cnx == null) {
            return lista;
        }
        try {
            Statement cmd = cnx.createStatement();
            ResultSet rst = cmd.executeQuery("SELECT id_usuario, apellido, nombre, email, contrasena, telefono, rol FROM Usuario WHERE rol = '" + rol + "'");
            while (rst.next()) {
                lista.add(new Usuario(
                    rst.getInt("id_usuario"),
                    rst.getString("apellido"),
                    rst.getString("nombre"),
                    rst.getString("email"),
                    rst.getString("contrasena"),
                    rst.getString("telefono"),
                    rst.getString("rol")
                ));
            }
            rst.close();
            cmd.close();
            cnx.close();
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        }
        return lista;
    }

    public List<Animal> obtenerAnimalesDeUsuario(int idUsuario) {
        List<Animal> lista = new ArrayList<>();
        Connection cnx = abrirConexion();
        if (cnx == null) {
            return lista;
        }
        try {
            Statement cmd = cnx.createStatement();
            ResultSet rst = cmd.executeQuery("SELECT id_animal, nombre, especie, raza, id_usuario FROM Animal WHERE id_usuario = " + idUsuario);
            while (rst.next()) {
                lista.add(new Animal(
                    rst.getInt("id_animal"),
                    rst.getString("nombre"),
                    rst.getString("especie"),
                    rst.getString("raza"),
                    rst.getInt("id_usuario")
                ));
            }
            rst.close();
            cmd.close();
            cnx.close();
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        }
        return lista;
    }

    public List<Motivo> obtenerMotivos() {
        List<Motivo> lista = new ArrayList<>();
        Connection cnx = abrirConexion();
        if (cnx == null) {
            return lista;
        }
        try {
            Statement cmd = cnx.createStatement();
            ResultSet rst = cmd.executeQuery("SELECT id_motivo, denominacion, otro_denominacion FROM Motivo");
            while (rst.next()) {
                lista.add(new Motivo(
                    rst.getInt("id_motivo"),
                    rst.getString("denominacion"),
                    rst.getString("otro_denominacion")
                ));
            }
            rst.close();
            cmd.close();
            cnx.close();
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        }
        return lista;
    }

    public List<Cita> obtenerCitas() {
        List<Cita> lista = new ArrayList<>();
        Connection cnx = abrirConexion();
        if (cnx == null) {
            return lista;
        }
        try {
            Statement cmd = cnx.createStatement();
            ResultSet rst = cmd.executeQuery("SELECT id_cita, fecha_ahora, status, id_animal, id_veto, id_motivo FROM Cita");
            while (rst.next()) {
                lista.add(new Cita(
                    rst.getInt("id_cita"),
                    rst.getString("fecha_ahora"),
                    rst.getString("status"),
                    rst.getInt("id_animal"),
                    rst.getInt("id_veto"),
                    rst.getInt("id_motivo")
                ));
            }
            rst.close();
            cmd.close();
            cnx.close();
        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        }
        return lista;
    }

    public Usuario autenticar(String email, String contrasenaEnClair) {
        String hashSaisi = toMD5(contrasenaEnClair);
        for (Usuario u : usuarios) {
            if (u.getEmail().equalsIgnoreCase(email) && u.getContrasena().equals(hashSaisi)) {
                return u;
            }
        }
        return null;
    }

    public static String toMD5(String texte) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(texte.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Erreur MD5", e);
        }
    }
}