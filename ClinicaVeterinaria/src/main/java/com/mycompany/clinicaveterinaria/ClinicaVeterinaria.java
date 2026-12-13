/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.clinicaveterinaria;

import com.veterinaria.dao.DuenoDAOImpl;
import com.veterinaria.dao.MascotaDAOImpl;
import com.veterinaria.model.Dueno;
import com.veterinaria.model.Mascota;
import com.veterinaria.repository.DuenoRepository;
import com.veterinaria.repository.MascotaRepository;
import java.sql.SQLException;

/**
 *
 * @author zeroc
 */
public class ClinicaVeterinaria {

    public static void main(String[] args) {
        MascotaRepository repo = new MascotaRepository(new MascotaDAOImpl());
        try {
            System.out.println("Todas:");
            for (Mascota m : repo.listarTodos()) {
                System.out.println(m + " | " + m.getDetalle()
                        + " | $" + m.calcularCostoConsulta()
                        + " | Dueño: " + m.getDueno());
            }

            System.out.println("Búsqueda 'lun':");
            for (Mascota m : repo.buscarPorTexto("lun")) {
                System.out.println(m);
            }
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
