/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.veterinaria.dao;

import com.veterinaria.model.Mascota;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author zeroc
 */
public interface MascotaDao {
    boolean guardar(Mascota mascota) throws SQLException;
    boolean actualizar(Mascota mascota) throws SQLException;
    boolean eliminar(int idMascota) throws SQLException;
    Mascota buscarPorId(int idMascota) throws SQLException;
    List<Mascota> listarTodos() throws SQLException;
}
