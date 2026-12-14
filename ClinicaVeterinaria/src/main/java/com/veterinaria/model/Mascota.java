/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.veterinaria.model;

/**
 *
 * @author zeroc
 */
public abstract class Mascota implements Cobrable {
    private int idMascota;
    private String nombre;
    private double peso;
    private Dueno dueno;

    public Mascota(int idMascota, String nombre, double peso, Dueno dueno) {
        this.idMascota = idMascota;
        this.nombre = nombre;
        setPeso(peso);
        this.dueno = dueno;
    }


    public double calcularCostoConsulta(double porcentajeDescuento) {
        if (porcentajeDescuento < 0 || porcentajeDescuento > 100) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100");
        }
        return calcularCostoConsulta() * (1 - porcentajeDescuento / 100);
    }

    public abstract String getEspecie();

    public abstract String getDetalle();

    public int getIdMascota() { return idMascota; }
    public void setIdMascota(int idMascota) { this.idMascota = idMascota; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getPeso() { return peso; }
    public final void setPeso(double peso) {
        if (peso <= 0) {
            throw new IllegalArgumentException("El peso debe ser mayor a 0");
        }
        this.peso = peso;
    }

    public Dueno getDueno() { return dueno; }
    public void setDueno(Dueno dueno) { this.dueno = dueno; }

    @Override
    public String toString() {
        return nombre + " (" + getEspecie() + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Mascota)) return false;
        Mascota otra = (Mascota) o;
        return idMascota == otra.idMascota;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(idMascota);
    }
}
