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
import com.veterinaria.controller.MascotaController;
import com.veterinaria.dao.MascotaDAOImpl;
import com.veterinaria.repository.MascotaRepository;
import com.veterinaria.view.PanelMascotas;
import com.veterinaria.controller.ConsultaController;
import com.veterinaria.dao.ConsultaDAOImpl;
import com.veterinaria.repository.ConsultaRepository;
import com.veterinaria.view.PanelConsultas;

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
            DuenoController ctrlDuenos = new DuenoController(panelDuenos, repoDuenos);
            ctrlDuenos.iniciar();
            ventana.getTabPrincipal().addTab("Dueños", panelDuenos);

            PanelMascotas panelMascotas = new PanelMascotas();
            MascotaRepository repoMascotas = new MascotaRepository(new MascotaDAOImpl());
            MascotaController ctrlMascotas = new MascotaController(panelMascotas, repoMascotas, repoDuenos);
            ctrlMascotas.iniciar();
            ventana.getTabPrincipal().addTab("Mascotas", panelMascotas);

            PanelConsultas panelConsultas = new PanelConsultas();
            ConsultaRepository repoConsultas = new ConsultaRepository(new ConsultaDAOImpl());
            ConsultaController ctrlConsultas = new ConsultaController(panelConsultas, repoConsultas, repoMascotas);
            ctrlConsultas.iniciar();
            ventana.getTabPrincipal().addTab("Consultas", panelConsultas);

            ventana.getTabPrincipal().addChangeListener(e -> {
                switch (ventana.getTabPrincipal().getSelectedIndex()) {
                    case 0:
                        ctrlDuenos.cargarTabla();
                        break;
                    case 1:
                        ctrlMascotas.cargarTabla();
                        break;
                    case 2:
                        ctrlConsultas.cargarTabla();
                        break;
                    default:
                        break;
                }
            });

            ventana.setSize(900, 600);
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
        });
    }
}
