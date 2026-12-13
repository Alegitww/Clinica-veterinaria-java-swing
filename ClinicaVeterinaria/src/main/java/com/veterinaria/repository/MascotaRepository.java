/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.veterinaria.repository;

import com.veterinaria.dao.MascotaDao;
import com.veterinaria.model.Mascota;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

/**
 *
 * @author zeroc
 */
public class MascotaRepository {

    private final MascotaDao dao;

    public MascotaRepository(MascotaDao dao) {
        this.dao = dao;
    }

    public boolean guardar(Mascota mascota) throws SQLException {
        return dao.guardar(mascota);
    }

    public boolean actualizar(Mascota mascota) throws SQLException {
        return dao.actualizar(mascota);
    }

    public boolean eliminar(int idMascota) throws SQLException {
        return dao.eliminar(idMascota);
    }

    public Mascota buscarPorId(int idMascota) throws SQLException {
        return dao.buscarPorId(idMascota);
    }

    public List<Mascota> listarTodos() throws SQLException {
        return dao.listarTodos();
    }

    public List<Mascota> buscarPorTexto(String texto) throws SQLException {
        String criterio = texto.toLowerCase();
        return dao.listarTodos().stream()
                .filter(m -> m.getNombre().toLowerCase().contains(criterio)
                        || m.getEspecie().toLowerCase().contains(criterio)
                        || m.getDueno().getNombre().toLowerCase().contains(criterio))
                .collect(Collectors.toList());
    }
}
