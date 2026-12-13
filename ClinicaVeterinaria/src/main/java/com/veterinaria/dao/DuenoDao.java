/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.veterinaria.dao;

import com.veterinaria.model.Dueno;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author zeroc
 */
public interface DuenoDao {
    boolean guardar(Dueno dueno) throws SQLException;
    boolean actualizar(Dueno dueno) throws SQLException;
    boolean eliminar(int idDueno) throws SQLException;
    Dueno buscarPorId(int idDueno) throws SQLException;
    List<Dueno> listarTodos() throws SQLException;
}
