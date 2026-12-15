/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.veterinaria.controller;

import com.veterinaria.model.Consulta;
import com.veterinaria.model.Mascota;
import com.veterinaria.repository.ConsultaRepository;
import com.veterinaria.repository.MascotaRepository;
import com.veterinaria.view.DialogConsulta;
import com.veterinaria.view.PanelConsultas;
import java.awt.Component;
import java.awt.Frame;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

/**
 *
 * @author zeroc
 */
public class ConsultaController {

    private final PanelConsultas vista;
    private final ConsultaRepository repo;
    private final MascotaRepository mascotaRepo;
    private final DefaultTableModel modelo;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));
    private List<Consulta> consultas = new ArrayList<>();

    public ConsultaController(PanelConsultas vista, ConsultaRepository repo,
            MascotaRepository mascotaRepo) {
        this.vista = vista;
        this.repo = repo;
        this.mascotaRepo = mascotaRepo;
        this.modelo = new DefaultTableModel(
                new String[]{"ID", "Fecha", "Mascota", "Especie", "Motivo", "Costo", "Dueño"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        this.sorter = new TableRowSorter<>(modelo);
    }

    private double calcularCosto(Mascota mascota) throws SQLException {
        int cantidad = 0;
        for (Mascota m : mascotaRepo.listarTodos()) {
            if (m.getDueno().equals(mascota.getDueno())) {
                cantidad++;
            }
        }
        if (cantidad >= 2) {
            return mascota.calcularCostoConsulta(10);
        }
        return mascota.calcularCostoConsulta();
    }

    public void iniciar() {
        vista.getTblConsultas().setModel(modelo);
        vista.getTblConsultas().setRowSorter(sorter);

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

        vista.getBtnNuevo().addActionListener(e -> abrirFormulario(null));
        vista.getBtnEditar().addActionListener(e -> editar());
        vista.getBtnEliminar().addActionListener(e -> eliminar());
        vista.getBtnRecaudacion().addActionListener(e -> mostrarRecaudacion());

        cargarTabla();
    }

    public void cargarTabla() {
        try {
            consultas = repo.listarTodos();
            modelo.setRowCount(0);
            for (Consulta c : consultas) {
                modelo.addRow(new Object[]{
                    c.getIdConsulta(), c.getFecha().toString(), c.getMascota().getNombre(),
                    c.getMascota().getEspecie(), c.getMotivo(), c.getCostoTotal(),
                    c.getMascota().getDueno().getNombre()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista,
                    "No se pudieron cargar las consultas: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrar() {
        String texto = vista.getTxtBuscar().getText().trim();
        if (texto.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(
                    RowFilter.regexFilter("(?i)" + Pattern.quote(texto), 1, 2, 3, 4, 6));
        }
    }

    private void mostrarRecaudacion() {
        try {
            Map<String, Double> recaudacion = repo.calcularRecaudacionPorEspecie();
            if (recaudacion.isEmpty()) {
                JOptionPane.showMessageDialog(vista, "Aún no hay consultas registradas.",
                        "Recaudación por especie", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            StringBuilder mensaje = new StringBuilder();
            double total = 0;
            for (Map.Entry<String, Double> entrada : recaudacion.entrySet()) {
                mensaje.append(entrada.getKey()).append(": ")
                        .append(moneda.format(entrada.getValue())).append("\n");
                total += entrada.getValue();
            }
            mensaje.append("\nTOTAL: ").append(moneda.format(total));
            JOptionPane.showMessageDialog(vista, mensaje.toString(),
                    "Recaudación por especie", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista,
                    "No se pudo calcular la recaudación: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirFormulario(Consulta existente) {
        List<Mascota> mascotas;
        try {
            mascotas = mascotaRepo.listarTodos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista,
                    "No se pudieron cargar las mascotas: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (mascotas.isEmpty()) {
            JOptionPane.showMessageDialog(vista,
                    "Primero registra al menos una mascota en la pestaña Mascotas.",
                    "Sin mascotas", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Frame padre = (Frame) SwingUtilities.getWindowAncestor(vista);
        DialogConsulta dialogo = new DialogConsulta(padre, true);
        dialogo.setTitle(existente == null ? "Nueva consulta" : "Editar consulta");

        dialogo.getCmbMascota().setModel(
                new DefaultComboBoxModel<>(mascotas.toArray(new Mascota[0])));

        if (existente != null) {
            dialogo.getTxtFecha().setText(existente.getFecha().toString());
            dialogo.getTxtMotivo().setText(existente.getMotivo());
            dialogo.getCmbMascota().setSelectedItem(existente.getMascota());
            dialogo.getTxtCosto().setText(moneda.format(existente.getCostoTotal()));
        } else {
            dialogo.getTxtFecha().setText(LocalDate.now().toString());
            actualizarCosto(dialogo);
        }

        dialogo.getCmbMascota().addActionListener(e -> actualizarCosto(dialogo));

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

    private void actualizarCosto(DialogConsulta dialogo) {
        Mascota mascota = (Mascota) dialogo.getCmbMascota().getSelectedItem();
        if (mascota != null) {
            dialogo.getTxtCosto().setText(moneda.format(mascota.calcularCostoConsulta()));
        }
    }

    private void editar() {
        int fila = vista.getTblConsultas().getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona una consulta de la tabla primero.",
                    "Sin selección", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int filaModelo = vista.getTblConsultas().convertRowIndexToModel(fila);
        abrirFormulario(consultas.get(filaModelo));
    }

    private boolean guardar(DialogConsulta dialogo, Consulta existente) {
        String fechaTexto = dialogo.getTxtFecha().getText().trim();
        String motivo = dialogo.getTxtMotivo().getText().trim();
        Mascota mascota = (Mascota) dialogo.getCmbMascota().getSelectedItem();

        if (fechaTexto.isEmpty() || motivo.isEmpty()) {
            advertir(dialogo, "La fecha y el motivo son obligatorios.");
            return false;
        }
        LocalDate fecha;
        try {
            fecha = LocalDate.parse(fechaTexto);
        } catch (DateTimeParseException ex) {
            advertir(dialogo, "La fecha debe tener el formato aaaa-mm-dd (por ejemplo 2026-12-14).");
            return false;
        }
        if (fecha.isAfter(LocalDate.now())) {
            advertir(dialogo, "La fecha no puede ser futura.");
            return false;
        }
        if (motivo.length() > 150) {
            advertir(dialogo, "El motivo no puede superar los 150 caracteres.");
            return false;
        }
        if (mascota == null) {
            advertir(dialogo, "Selecciona una mascota.");
            return false;
        }

        try {
            Consulta consulta;
            if (existente == null) {
                consulta = new Consulta(fecha, motivo, mascota);
                consulta.setCostoTotal(calcularCosto(mascota));
            } else {
                double costo = mascota.equals(existente.getMascota())
                        ? existente.getCostoTotal()
                        : calcularCosto(mascota);
                consulta = new Consulta(existente.getIdConsulta(), fecha, motivo, costo, mascota);
            }

            boolean ok = (existente == null) ? repo.guardar(consulta) : repo.actualizar(consulta);
            if (ok) {
                cargarTabla();
                return true;
            }
            advertir(dialogo, "No se guardó ningún cambio.");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(dialogo, "Error de base de datos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    private void advertir(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "Datos inválidos",
                JOptionPane.WARNING_MESSAGE);
    }

    private void eliminar() {
        int fila = vista.getTblConsultas().getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona una consulta de la tabla primero.",
                    "Sin selección", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int filaModelo = vista.getTblConsultas().convertRowIndexToModel(fila);
        Consulta consulta = consultas.get(filaModelo);

        int respuesta = JOptionPane.showConfirmDialog(vista,
                "¿Eliminar la consulta de " + consulta.getMascota().getNombre()
                + " del " + consulta.getFecha() + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (repo.eliminar(consulta.getIdConsulta())) {
                cargarTabla();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(vista, "Error de base de datos: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
