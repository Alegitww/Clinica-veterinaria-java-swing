/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.veterinaria.dao;

import com.veterinaria.model.Dueno;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author zeroc
 */
public class DuenoDAOImpl implements DuenoDao {

    @Override
    public boolean guardar(Dueno dueno) throws SQLException {
        String sql = "INSERT INTO duenos (rut, nombre, telefono) VALUES (?, ?, ?)";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, dueno.getRut());
            ps.setString(2, dueno.getNombre());
            ps.setString(3, dueno.getTelefono());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        dueno.setIdDueno(claves.getInt(1));
                    }
                }
            }
            return filas > 0;
        }
    }

    @Override
    public boolean actualizar(Dueno dueno) throws SQLException {
        String sql = "UPDATE duenos SET rut = ?, nombre = ?, telefono = ? WHERE id_dueno = ?";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, dueno.getRut());
            ps.setString(2, dueno.getNombre());
            ps.setString(3, dueno.getTelefono());
            ps.setInt(4, dueno.getIdDueno());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idDueno) throws SQLException {
        String sql = "DELETE FROM duenos WHERE id_dueno = ?";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDueno);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Dueno buscarPorId(int idDueno) throws SQLException {
        String sql = "SELECT id_dueno, rut, nombre, telefono FROM duenos WHERE id_dueno = ?";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idDueno);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public List<Dueno> listarTodos() throws SQLException {
        String sql = "SELECT id_dueno, rut, nombre, telefono FROM duenos ORDER BY nombre";
        List<Dueno> lista = new ArrayList<>();
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Dueno mapear(ResultSet rs) throws SQLException {
        return new Dueno(
                rs.getInt("id_dueno"),
                rs.getString("rut"),
                rs.getString("nombre"),
                rs.getString("telefono")
        );
    }
}
