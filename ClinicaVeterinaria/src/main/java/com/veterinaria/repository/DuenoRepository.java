/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.veterinaria.repository;

import com.veterinaria.dao.DuenoDao;
import com.veterinaria.model.Dueno;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author zeroc
 */
public class DuenoRepository {

    private final DuenoDao dao;

    public DuenoRepository(DuenoDao dao) {
        this.dao = dao;
    }

    public boolean guardar(Dueno dueno) throws SQLException {
        return dao.guardar(dueno);
    }

    public boolean actualizar(Dueno dueno) throws SQLException {
        return dao.actualizar(dueno);
    }

    public boolean eliminar(int idDueno) throws SQLException {
        return dao.eliminar(idDueno);
    }

    public Dueno buscarPorId(int idDueno) throws SQLException {
        return dao.buscarPorId(idDueno);
    }

    public List<Dueno> listarTodos() throws SQLException {
        return dao.listarTodos();
    }

    public List<Dueno> buscarPorTexto(String texto) throws SQLException {
        String criterio = texto.toLowerCase();
        return dao.listarTodos().stream()
                .filter(d -> d.getNombre().toLowerCase().contains(criterio)
                        || d.getRut().toLowerCase().contains(criterio))
                .collect(Collectors.toList());
    }
}
