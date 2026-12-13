/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.veterinaria.repository;

import com.veterinaria.dao.ConsultaDao;
import com.veterinaria.model.Consulta;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 *
 * @author zeroc
 */
public class ConsultaRepository {

    private final ConsultaDao dao;

    public ConsultaRepository(ConsultaDao dao) {
        this.dao = dao;
    }

    public boolean guardar(Consulta consulta) throws SQLException {
        return dao.guardar(consulta);
    }

    public boolean actualizar(Consulta consulta) throws SQLException {
        return dao.actualizar(consulta);
    }

    public boolean eliminar(int idConsulta) throws SQLException {
        return dao.eliminar(idConsulta);
    }

    public Consulta buscarPorId(int idConsulta) throws SQLException {
        return dao.buscarPorId(idConsulta);
    }

    public List<Consulta> listarTodos() throws SQLException {
        return dao.listarTodos();
    }

    public Map<String, Double> calcularRecaudacionPorEspecie() throws SQLException {
        Map<String, Double> recaudacion = new TreeMap<>();
        for (Consulta c : dao.listarTodos()) {
            recaudacion.merge(c.getMascota().getEspecie(), c.getCostoTotal(), Double::sum);
        }
        return recaudacion;
    }
}
