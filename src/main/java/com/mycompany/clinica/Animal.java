/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.clinica;

/**
 *
 * @author jerom
 */
public class Animal {
    
    private int id_animal;
    private String nombre;
    private String especie;
    private String raza;
    private int id_usuario;

    public Animal(int id_animal, String nombre, String especie, String raza, int id_usuario) {
        this.id_animal = id_animal;
        this.nombre = nombre;
        this.especie = especie;
        this.raza = raza;
        this.id_usuario = id_usuario;
    }
    
    
    public int getId_animal() {
        return id_animal;
    }

    public void setId_animal(int id_animal) {
        this.id_animal = id_animal;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }

    public int getId_usuario() {
        return id_usuario;
    }

    public void setId_usuario(int id_usuario) {
        this.id_usuario = id_usuario;
    }

    @Override
    public String toString() {
        return "Animal{" + "id_animal=" + id_animal + ", nombre=" + nombre + ", especie=" + especie + ", raza=" + raza + ", id_usuario=" + id_usuario + '}';
    }
    
    
    
    
}
