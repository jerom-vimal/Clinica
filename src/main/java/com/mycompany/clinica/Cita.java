/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.clinica;

/**
 *
 * @author jerom
 */
public class Cita {
    
    private int id_cita;
    private String fecha_hora;
    private String statud;
    private int id_animal;
    private int id_veto;
    private int id_motivo;

    public Cita(int id_cita, String fecha_hora, String statud, int id_animal, int id_veto, int id_motivo) {
        this.id_cita = id_cita;
        this.fecha_hora = fecha_hora;
        this.statud = statud;
        this.id_animal = id_animal;
        this.id_veto = id_veto;
        this.id_motivo = id_motivo;
    }

    public int getId_cita() {
        return id_cita;
    }

    public void setId_cita(int id_cita) {
        this.id_cita = id_cita;
    }

    public String getFecha_hora() {
        return fecha_hora;
    }

    public void setFecha_hora(String fecha_hora) {
        this.fecha_hora = fecha_hora;
    }

    public String getStatud() {
        return statud;
    }

    public void setStatud(String statud) {
        this.statud = statud;
    }

    public int getId_animal() {
        return id_animal;
    }

    public void setId_animal(int id_animal) {
        this.id_animal = id_animal;
    }

    public int getId_veto() {
        return id_veto;
    }

    public void setId_veto(int id_veto) {
        this.id_veto = id_veto;
    }

    public int getId_motivo() {
        return id_motivo;
    }

    public void setId_motivo(int id_motivo) {
        this.id_motivo = id_motivo;
    }

    @Override
    public String toString() {
        return "Cita{" + "fecha_hora=" + fecha_hora + ", statud=" + statud + ", id_animal=" + id_animal + ", id_veto=" + id_veto + ", id_motivo=" + id_motivo + '}';
    }
    
    
}
