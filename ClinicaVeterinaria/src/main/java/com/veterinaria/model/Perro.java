/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.veterinaria.model;

/**
 *
 * @author zeroc
 */
public class Perro extends Mascota {

    private static final double TARIFA_BASE = 20000;
    private static final double RECARGO_MEDIANO = 6000;
    private static final double RECARGO_GRANDE = 12000;

    private String tamano;

    public Perro(int idMascota, String nombre, double peso, Dueno dueno, String tamano) {
        super(idMascota, nombre, peso, dueno);
        this.tamano = tamano;
    }

    public Perro(String nombre, double peso, Dueno dueno, String tamano) {
        this(0, nombre, peso, dueno, tamano);
    }

    @Override
    public double calcularCostoConsulta() {
        double costo = TARIFA_BASE;
        if (getPeso() > 20) {
            costo += RECARGO_GRANDE;
        } else if (getPeso() > 10) {
            costo += RECARGO_MEDIANO;
        }
        return costo;
    }

    @Override
    public String getEspecie() {
        return "PERRO";
    }

    @Override
    public String getDetalle() {
        return "Tamaño: " + tamano;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        this.tamano = tamano;
    }
}
