/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.clinicaveterinaria;

import com.veterinaria.controller.DuenoController;
import com.veterinaria.dao.DuenoDAOImpl;
import com.veterinaria.repository.DuenoRepository;
import com.veterinaria.view.PanelDuenos;
import com.veterinaria.view.VentanaPrincipal;
import javax.swing.SwingUtilities;

/**
 *
 * @author zeroc
 */
public class ClinicaVeterinaria {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
        VentanaPrincipal ventana = new VentanaPrincipal();
        PanelDuenos panelDuenos = new PanelDuenos();
        DuenoRepository repoDuenos = new DuenoRepository(new DuenoDAOImpl());

        new DuenoController(panelDuenos, repoDuenos).iniciar();

        ventana.getTabPrincipal().addTab("Dueños", panelDuenos);
        ventana.setSize(900, 600);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);
    });
}
}