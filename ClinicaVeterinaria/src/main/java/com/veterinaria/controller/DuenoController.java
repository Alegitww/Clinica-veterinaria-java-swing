/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.veterinaria.controller;

import com.veterinaria.model.Dueno;
import com.veterinaria.repository.DuenoRepository;
import com.veterinaria.view.PanelDuenos;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 *
 * @author zeroc
 */
public class DuenoController {

    private final PanelDuenos vista;
    private final DuenoRepository repo;
    private final DefaultTableModel modelo;
    private final TableRowSorter<DefaultTableModel> sorter;
    private List<Dueno> duenos = new ArrayList<>();

    public DuenoController(PanelDuenos vista, DuenoRepository repo) {
        this.vista = vista;
        this.repo = repo;
        this.modelo = new DefaultTableModel(
                new String[]{"ID", "RUT", "Nombre", "Teléfono"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        this.sorter = new TableRowSorter<>(modelo);
    }

    public void iniciar() {
        vista.getTblDuenos().setModel(modelo);
        vista.getTblDuenos().setRowSorter(sorter);

        vista.getTxtBuscar().getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrar();
            }
        });

        cargarTabla();
    }

    public void cargarTabla() {
        try {
            duenos = repo.listarTodos();
            modelo.setRowCount(0);
            for (Dueno d : duenos) {
                modelo.addRow(new Object[]{
                    d.getIdDueno(), d.getRut(), d.getNombre(), d.getTelefono()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista,
                    "No se pudieron cargar los dueños: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrar() {
        String texto = vista.getTxtBuscar().getText().trim();
        if (texto.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(
                    RowFilter.regexFilter("(?i)" + Pattern.quote(texto), 1, 2, 3));
        }
    }
}
