/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.clinicaveterinaria;

import com.veterinaria.dao.ConsultaDAOImpl;
import com.veterinaria.dao.DuenoDAOImpl;
import com.veterinaria.dao.MascotaDAOImpl;
import com.veterinaria.model.Consulta;
import com.veterinaria.model.Dueno;
import com.veterinaria.model.Mascota;
import com.veterinaria.repository.ConsultaRepository;
import com.veterinaria.repository.DuenoRepository;
import com.veterinaria.repository.MascotaRepository;
import java.sql.SQLException;
import java.util.Map;

/**
 *
 * @author zeroc
 */
public class ClinicaVeterinaria {

    public static void main(String[] args) {
        ConsultaRepository repo = new ConsultaRepository(new ConsultaDAOImpl());
    try {
        System.out.println("Consultas:");
        for (Consulta c : repo.listarTodos()) {
            System.out.println(c.getFecha() + " | " + c.getMascota()
                + " | " + c.getMotivo() + " | $" + c.getCostoTotal());
        }

        System.out.println("Recaudación por especie:");
        for (Map.Entry<String, Double> e : repo.calcularRecaudacionPorEspecie().entrySet()) {
            System.out.println(e.getKey() + ": $" + e.getValue());
        }
    } catch (SQLException e) {
        System.err.println("Error: " + e.getMessage());
    }
    }
}
