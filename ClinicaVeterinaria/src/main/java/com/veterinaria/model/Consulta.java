/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.veterinaria.model;

import java.time.LocalDate;

/**
 *
 * @author zeroc
 */
public class Consulta {

    private int idConsulta;
    private LocalDate fecha;
    private String motivo;
    private double costoTotal;
    private Mascota mascota;

    public Consulta(int idConsulta, LocalDate fecha, String motivo,
            double costoTotal, Mascota mascota) {
        this.idConsulta = idConsulta;
        this.fecha = fecha;
        this.motivo = motivo;
        this.costoTotal = costoTotal;
        this.mascota = mascota;
    }

    public Consulta(LocalDate fecha, String motivo, Mascota mascota) {
        this(0, fecha, motivo, mascota.calcularCostoConsulta(), mascota);
    }

    public int getIdConsulta() {
        return idConsulta;
    }

    public void setIdConsulta(int idConsulta) {
        this.idConsulta = idConsulta;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public double getCostoTotal() {
        return costoTotal;
    }

    public void setCostoTotal(double costoTotal) {
        this.costoTotal = costoTotal;
    }

    public Mascota getMascota() {
        return mascota;
    }

    public void setMascota(Mascota mascota) {
        this.mascota = mascota;
    }
}
