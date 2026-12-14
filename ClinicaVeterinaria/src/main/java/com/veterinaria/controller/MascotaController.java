/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.veterinaria.controller;

import com.veterinaria.model.Dueno;
import com.veterinaria.model.Gato;
import com.veterinaria.model.Mascota;
import com.veterinaria.model.Perro;
import com.veterinaria.repository.DuenoRepository;
import com.veterinaria.repository.MascotaRepository;
import com.veterinaria.view.DialogMascota;
import com.veterinaria.view.PanelMascotas;
import java.awt.Component;
import java.awt.Frame;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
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
import com.veterinaria.model.Dueno;
import com.veterinaria.model.Gato;
import com.veterinaria.model.Mascota;
import com.veterinaria.model.Perro;
import com.veterinaria.repository.DuenoRepository;
import com.veterinaria.repository.MascotaRepository;
import com.veterinaria.view.DialogMascota;
import com.veterinaria.view.PanelMascotas;
import java.awt.Component;
import java.awt.Frame;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class MascotaController {

    private final PanelMascotas vista;
    private final MascotaRepository repo;
    private final DuenoRepository duenoRepo;
    private final DefaultTableModel modelo;
    private final TableRowSorter<DefaultTableModel> sorter;
    private List<Mascota> mascotas = new ArrayList<>();

    public MascotaController(PanelMascotas vista, MascotaRepository repo,
            DuenoRepository duenoRepo) {
        this.vista = vista;
        this.repo = repo;
        this.duenoRepo = duenoRepo;
        this.modelo = new DefaultTableModel(
                new String[]{"ID", "Nombre", "Especie", "Peso (kg)", "Detalle", "Dueño"}, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        this.sorter = new TableRowSorter<>(modelo);
    }

    public void iniciar() {
        vista.getTblMascotas().setModel(modelo);
        vista.getTblMascotas().setRowSorter(sorter);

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

        cargarTabla();
    }

    public void cargarTabla() {
        try {
            mascotas = repo.listarTodos();
            modelo.setRowCount(0);
            for (Mascota m : mascotas) {
                modelo.addRow(new Object[]{
                    m.getIdMascota(), m.getNombre(), m.getEspecie(), m.getPeso(),
                    m.getDetalle(), m.getDueno().getNombre()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista,
                    "No se pudieron cargar las mascotas: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void filtrar() {
        String texto = vista.getTxtBuscar().getText().trim();
        if (texto.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(
                    RowFilter.regexFilter("(?i)" + Pattern.quote(texto), 1, 2, 4, 5));
        }
    }

    private void abrirFormulario(Mascota existente) {
        List<Dueno> duenos;
        try {
            duenos = duenoRepo.listarTodos();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(vista,
                    "No se pudieron cargar los dueños: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (duenos.isEmpty()) {
            JOptionPane.showMessageDialog(vista,
                    "Primero registra al menos un dueño en la pestaña Dueños.",
                    "Sin dueños", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Frame padre = (Frame) SwingUtilities.getWindowAncestor(vista);
        DialogMascota dialogo = new DialogMascota(padre, true);
        dialogo.setTitle(existente == null ? "Nueva mascota" : "Editar mascota");

        dialogo.getCmbDueno().setModel(new DefaultComboBoxModel<>(duenos.toArray(new Dueno[0])));

        dialogo.getCmbEspecie().addActionListener(e -> actualizarCamposPorEspecie(dialogo));

        if (existente != null) {
            dialogo.getTxtNombre().setText(existente.getNombre());
            dialogo.getTxtPeso().setText(String.valueOf(existente.getPeso()));
            dialogo.getCmbEspecie().setSelectedItem(existente.getEspecie());
            dialogo.getCmbDueno().setSelectedItem(existente.getDueno());
            actualizarCamposPorEspecie(dialogo);

            if (existente instanceof Perro) {
                dialogo.getCmbTamano().setSelectedItem(((Perro) existente).getTamano());
            } else if (existente instanceof Gato) {
                dialogo.getChkIndoor().setSelected(((Gato) existente).isIndoor());
            }
        } else {
            actualizarCamposPorEspecie(dialogo);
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

    private void actualizarCamposPorEspecie(DialogMascota dialogo) {
        boolean esPerro = "PERRO".equalsIgnoreCase(
                dialogo.getCmbEspecie().getSelectedItem().toString());
        dialogo.getCmbTamano().setEnabled(esPerro);
        dialogo.getChkIndoor().setEnabled(!esPerro);
        if (esPerro) {
            dialogo.getChkIndoor().setSelected(false);
        }
    }

    private void editar() {
        int fila = vista.getTblMascotas().getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona una mascota de la tabla primero.",
                    "Sin selección", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int filaModelo = vista.getTblMascotas().convertRowIndexToModel(fila);
        abrirFormulario(mascotas.get(filaModelo));
    }

    private boolean guardar(DialogMascota dialogo, Mascota existente) {
        String nombre = dialogo.getTxtNombre().getText().trim();
        String pesoTexto = dialogo.getTxtPeso().getText().trim().replace(',', '.');
        Dueno dueno = (Dueno) dialogo.getCmbDueno().getSelectedItem();

        if (nombre.isEmpty() || pesoTexto.isEmpty()) {
            advertir(dialogo, "El nombre y el peso son obligatorios.");
            return false;
        }
        if (nombre.length() > 60) {
            advertir(dialogo, "El nombre no puede superar los 60 caracteres.");
            return false;
        }

        double peso;
        try {
            peso = Double.parseDouble(pesoTexto);
        } catch (NumberFormatException ex) {
            advertir(dialogo, "El peso debe ser un número (por ejemplo 12.5).");
            return false;
        }
        if (peso <= 0) {
            advertir(dialogo, "El peso debe ser mayor a 0.");
            return false;
        }
        if (peso > 999.99) {
            advertir(dialogo, "El peso no puede superar los 999,99 kg.");
            return false;
        }
        if (dueno == null) {
            advertir(dialogo, "Selecciona un dueño.");
            return false;
        }

        boolean esPerro = "PERRO".equalsIgnoreCase(
                dialogo.getCmbEspecie().getSelectedItem().toString());
        int id = (existente == null) ? 0 : existente.getIdMascota();

        try {
            Mascota mascota;
            if (esPerro) {
                String tamano = dialogo.getCmbTamano().getSelectedItem().toString();
                mascota = new Perro(id, nombre, peso, dueno, tamano);
            } else {
                mascota = new Gato(id, nombre, peso, dueno, dialogo.getChkIndoor().isSelected());
            }

            boolean ok = (existente == null) ? repo.guardar(mascota) : repo.actualizar(mascota);
            if (ok) {
                cargarTabla();
                return true;
            }
            advertir(dialogo, "No se guardó ningún cambio.");
        } catch (IllegalArgumentException ex) {
            advertir(dialogo, ex.getMessage());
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
        int fila = vista.getTblMascotas().getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(vista, "Selecciona una mascota de la tabla primero.",
                    "Sin selección", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int filaModelo = vista.getTblMascotas().convertRowIndexToModel(fila);
        Mascota mascota = mascotas.get(filaModelo);

        int respuesta = JOptionPane.showConfirmDialog(vista,
                "¿Eliminar a " + mascota.getNombre() + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (repo.eliminar(mascota.getIdMascota())) {
                cargarTabla();
            }
        } catch (SQLException ex) {
            String mensaje = (ex.getErrorCode() == 1451)
                    ? "No se puede eliminar: la mascota tiene consultas registradas."
                    : "Error de base de datos: " + ex.getMessage();
            JOptionPane.showMessageDialog(vista, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
