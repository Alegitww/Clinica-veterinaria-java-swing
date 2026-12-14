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
import com.veterinaria.view.DialogDueno;
import java.awt.Frame;
import javax.swing.SwingUtilities;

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

        vista.getBtnEliminar().addActionListener(e -> eliminar());
        vista.getBtnNuevo().addActionListener(e -> abrirFormulario(null));
        vista.getBtnEditar().addActionListener(e -> editar());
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

    private void abrirFormulario(Dueno existente) {
        Frame padre = (Frame) SwingUtilities.getWindowAncestor(vista);
        DialogDueno dialogo = new DialogDueno(padre, true);
        dialogo.setTitle(existente == null ? "Nuevo dueño" : "Editar dueño");

        if (existente != null) {
            dialogo.getTxtRut().setText(existente.getRut());
            dialogo.getTxtNombre().setText(existente.getNombre());
            dialogo.getTxtTelefono().setText(existente.getTelefono());
        }

        dialogo.getBtnCancelar().addActionListener(e -> dialogo.dispose());
        dialogo.getBtnGuardar().addActionListener(e -> {
            if (guardar(dialogo, existente)) {
                dialogo.dispose();
            }
        });

        dialogo.pack();
        dialogo.setLocationRelativeTo(vista);
        dialogo.setVisible(true);
    }

    private void editar() {
        int fila = vista.getTblDuenos().getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un dueño de la tabla primero.",
                    "Sin selección", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int filaModelo = vista.getTblDuenos().convertRowIndexToModel(fila);
        abrirFormulario(duenos.get(filaModelo));
    }

    private boolean guardar(DialogDueno dialogo, Dueno existente) {
        String rut = dialogo.getTxtRut().getText().trim();
        String nombre = dialogo.getTxtNombre().getText().trim();
        String telefono = dialogo.getTxtTelefono().getText().trim();

        String error = validar(rut, nombre, telefono);
        if (error != null) {
            JOptionPane.showMessageDialog(dialogo, error, "Datos inválidos",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        try {
            boolean ok;
            if (existente == null) {
                ok = repo.guardar(new Dueno(rut, nombre, telefono));
            } else {
                ok = repo.actualizar(new Dueno(existente.getIdDueno(), rut, nombre, telefono));
            }
            if (ok) {
                cargarTabla();
                return true;
            }
            JOptionPane.showMessageDialog(dialogo, "No se guardó ningún cambio.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            String mensaje = (ex.getErrorCode() == 1062)
                    ? "Ya existe un dueño con ese RUT."
                    : "Error de base de datos: " + ex.getMessage();
            JOptionPane.showMessageDialog(dialogo, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    private String validar(String rut, String nombre, String telefono) {
        if (rut.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
            return "Todos los campos son obligatorios.";
        }
        if (!rut.matches("\\d{1,2}\\.\\d{3}\\.\\d{3}-[\\dkK]")) {
            return "El RUT debe tener el formato 12.345.678-9.";
        }
        if (nombre.length() > 100) {
            return "El nombre no puede superar los 100 caracteres.";
        }
        if (!telefono.matches("\\+?\\d{8,12}")) {
            return "El teléfono debe tener entre 8 y 12 dígitos (puede empezar con +).";
        }
        return null;
    }

    private void eliminar() {
        int fila = vista.getTblDuenos().getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona un dueño de la tabla primero.",
                    "Sin selección", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int filaModelo = vista.getTblDuenos().convertRowIndexToModel(fila);
        Dueno dueno = duenos.get(filaModelo);

        int respuesta = JOptionPane.showConfirmDialog(vista,
                "¿Eliminar a " + dueno.getNombre() + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (repo.eliminar(dueno.getIdDueno())) {
                cargarTabla();
            }
        } catch (SQLException ex) {
            String mensaje = (ex.getErrorCode() == 1451)
                    ? "No se puede eliminar: el dueño tiene mascotas registradas."
                    : "Error de base de datos: " + ex.getMessage();
            JOptionPane.showMessageDialog(vista, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
