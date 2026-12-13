/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.veterinaria.dao;

import com.veterinaria.model.Consulta;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author zeroc
 */
public interface ConsultaDao {
    boolean guardar(Consulta consulta) throws SQLException;
    boolean actualizar(Consulta consulta) throws SQLException;
    boolean eliminar(int idConsulta) throws SQLException;
    Consulta buscarPorId(int idConsulta) throws SQLException;
    List<Consulta> listarTodos() throws SQLException;
}
