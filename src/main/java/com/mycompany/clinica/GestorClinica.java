/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.clinica;

import java.util.ArrayList;
import java.util.List;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 *
 * @author jerom
 */
public class GestorClinica {
    
    private List<Usuario> usuarios = new ArrayList<>();
    
    public GestorClinica() {
        usuarios.add(new Usuario(1, "García", "Laura", "admin@veto.com", toMD5("admin123"), "0601020304", "ADMIN"));
        usuarios.add(new Usuario(2, "Dupont", "Jean", "jean@mail.com", toMD5("1234"), "0611223344", "CLIENTE"));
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
