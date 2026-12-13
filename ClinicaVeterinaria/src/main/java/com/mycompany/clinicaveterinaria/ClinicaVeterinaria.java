/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.clinicaveterinaria;


import com.veterinaria.dao.DuenoDAOImpl;
import com.veterinaria.model.Dueno;
import com.veterinaria.repository.DuenoRepository;
import java.sql.SQLException;
/**
 *
 * @author zeroc
 */
public class ClinicaVeterinaria {

    public static void main(String[] args) {
        DuenoRepository repo = new DuenoRepository(new DuenoDAOImpl());
    try {
        System.out.println("Todos:");
        for (Dueno d : repo.listarTodos()) {
            System.out.println(d);
        }

        System.out.println("Búsqueda 'cami':");
        for (Dueno d : repo.buscarPorTexto("cami")) {
            System.out.println(d);
        }
    } catch (SQLException e) {
        System.err.println("Error: " + e.getMessage());
    }
    }
}
