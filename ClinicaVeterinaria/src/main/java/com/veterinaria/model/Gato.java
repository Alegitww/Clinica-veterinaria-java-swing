/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.veterinaria.model;

/**
 *
 * @author zeroc
 */
public class Gato extends Mascota {

    private static final double TARIFA_BASE = 22000;
    private static final double RECARGO_PESO = 4000;

    private boolean indoor;

    public Gato(int idMascota, String nombre, double peso, Dueno dueno, boolean indoor) {
        super(idMascota, nombre, peso, dueno);
        this.indoor = indoor;
    }

    public Gato(String nombre, double peso, Dueno dueno, boolean indoor) {
        this(0, nombre, peso, dueno, indoor);
    }

    @Override
    public double calcularCostoConsulta() {
        double costo = TARIFA_BASE;
        if (getPeso() > 6) {
            costo += RECARGO_PESO;
        }
        return costo;
    }

    @Override
    public String getEspecie() {
        return "GATO";
    }

    @Override
    public String getDetalle() {
        return indoor ? "Interior" : "Exterior";
    }

    public boolean isIndoor() {
        return indoor;
    }

    public void setIndoor(boolean indoor) {
        this.indoor = indoor;
    }
}
