/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.clinica;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author jerom
 */
public class GestorClinica {

    private static final String DB_URL = "jdbc:sqlite:C:" + "\\Users\\jerom\\OneDrive\\Documents\\INSA_COUR\\4IF\\Mexico\\POM\\Proyecto\\Clinica\\base.db";

    private List<Usuario> usuarios = new ArrayList<>();
    
    private static Usuario usuarioConectado;

    public static Usuario getUsuarioConectado() {
        return usuarioConectado;
    }

    public static void setUsuarioConectado(Usuario u) {
        usuarioConectado = u;
    }
    
    public GestorClinica() {
        cargarUsuariosDeBase();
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

    public void cargarUsuariosDeBase() {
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

    public void agregarAnimal(String nombre, String especie, String raza, int idUsuario) throws SQLException {
        Connection cnx = abrirConexion();
        if (cnx == null) {
            throw new SQLException("No se pudo conectar con la base de datos.");
        }

        String sql = "INSERT INTO Animal (nombre, especie, raza, id_usuario) VALUES (?, ?, ?, ?)";
        try (Connection conexion = cnx;
                PreparedStatement cmd = conexion.prepareStatement(sql)) {
            cmd.setString(1, nombre);
            cmd.setString(2, especie);
            cmd.setString(3, raza);
            cmd.setInt(4, idUsuario);
            if (cmd.executeUpdate() != 1) {
                throw new SQLException("No se pudo guardar el animal.");
            }
        }
    }

    public boolean eliminarAnimalSiSinCitas(int idAnimal, int idUsuario) throws SQLException {
        Connection cnx = abrirConexion();
        if (cnx == null) {
            throw new SQLException("No se pudo conectar con la base de datos.");
        }

        try (Connection conexion = cnx) {
            conexion.setAutoCommit(false);
            try {
                String comprobarAnimal = "SELECT 1 FROM Animal WHERE id_animal = ? AND id_usuario = ?";
                try (PreparedStatement cmd = conexion.prepareStatement(comprobarAnimal)) {
                    cmd.setInt(1, idAnimal);
                    cmd.setInt(2, idUsuario);
                    try (ResultSet resultado = cmd.executeQuery()) {
                        if (!resultado.next()) {
                            throw new SQLException("El animal no existe o no pertenece a este usuario.");
                        }
                    }
                }

                String comprobarCitas = "SELECT COUNT(*) FROM Cita WHERE id_animal = ?";
                try (PreparedStatement cmd = conexion.prepareStatement(comprobarCitas)) {
                    cmd.setInt(1, idAnimal);
                    try (ResultSet resultado = cmd.executeQuery()) {
                        if (resultado.next() && resultado.getInt(1) > 0) {
                            conexion.rollback();
                            return false;
                        }
                    }
                }

                String eliminar = "DELETE FROM Animal WHERE id_animal = ? AND id_usuario = ?";
                try (PreparedStatement cmd = conexion.prepareStatement(eliminar)) {
                    cmd.setInt(1, idAnimal);
                    cmd.setInt(2, idUsuario);
                    if (cmd.executeUpdate() != 1) {
                        throw new SQLException("No se pudo eliminar el animal.");
                    }
                }

                conexion.commit();
                return true;
            } catch (SQLException ex) {
                try {
                    conexion.rollback();
                } catch (SQLException rollbackError) {
                    ex.addSuppressed(rollbackError);
                }
                throw ex;
            }
        }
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