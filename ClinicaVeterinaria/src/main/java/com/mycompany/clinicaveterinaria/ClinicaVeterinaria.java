/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.clinicaveterinaria;


import com.veterinaria.dao.DuenoDao;
import com.veterinaria.dao.DuenoDAOImpl;
import com.veterinaria.model.Dueno;
import java.sql.SQLException;
/**
 *
 * @author zeroc
 */
public class ClinicaVeterinaria {

    public static void main(String[] args) {
        DuenoDao dao = new DuenoDAOImpl();
        try {
            for (Dueno d : dao.listarTodos()) {
                System.out.println(d);
            }
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
