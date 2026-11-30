/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.clinica;

/**
 *
 * @author jerom
 */
public class Motivo {
    
    private int id_motivo;
    private String denominacacion;
    private String otra_denominacion;

    public Motivo(int id_motivo, String denominacacion, String otra_denominacion) {
        this.id_motivo = id_motivo;
        this.denominacacion = denominacacion;
        this.otra_denominacion = otra_denominacion;
    }

    public int getId_motivo() {
        return id_motivo;
    }

    public void setId_motivo(int id_motivo) {
        this.id_motivo = id_motivo;
    }

    public String getDenominacacion() {
        return denominacacion;
    }

    public void setDenominacacion(String denominacacion) {
        this.denominacacion = denominacacion;
    }

    public String getOtra_denominacion() {
        return otra_denominacion;
    }

    public void setOtra_denominacion(String otra_denominacion) {
        this.otra_denominacion = otra_denominacion;
    }

    @Override
    public String toString() {
        return "Motivo{" + "id_motivo=" + id_motivo + ", denominacacion=" + denominacacion + ", otra_denominacion=" + otra_denominacion + '}';
    }
    
    
    
}
