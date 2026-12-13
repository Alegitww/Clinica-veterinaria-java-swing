/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.veterinaria.dao;

import com.veterinaria.model.Consulta;
import java.sql.Connection;
import java.sql.Date;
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
public class ConsultaDAOImpl implements ConsultaDao {

    private static final String SELECT_BASE
            = "SELECT c.id_consulta, c.fecha, c.motivo, c.costo_total, "
            + "m.id_mascota, m.nombre, m.especie, m.peso, m.tamano, m.es_indoor, "
            + "d.id_dueno, d.rut, d.nombre AS nombre_dueno, d.telefono "
            + "FROM consultas c "
            + "JOIN mascotas m ON c.id_mascota = m.id_mascota "
            + "JOIN duenos d ON m.id_dueno = d.id_dueno";

    @Override
    public boolean guardar(Consulta consulta) throws SQLException {
        String sql = "INSERT INTO consultas (fecha, motivo, costo_total, id_mascota) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setDate(1, Date.valueOf(consulta.getFecha()));
            ps.setString(2, consulta.getMotivo());
            ps.setDouble(3, consulta.getCostoTotal());
            ps.setInt(4, consulta.getMascota().getIdMascota());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        consulta.setIdConsulta(claves.getInt(1));
                    }
                }
            }
            return filas > 0;
        }
    }

    @Override
    public boolean actualizar(Consulta consulta) throws SQLException {
        String sql = "UPDATE consultas SET fecha = ?, motivo = ?, costo_total = ?, "
                + "id_mascota = ? WHERE id_consulta = ?";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(consulta.getFecha()));
            ps.setString(2, consulta.getMotivo());
            ps.setDouble(3, consulta.getCostoTotal());
            ps.setInt(4, consulta.getMascota().getIdMascota());
            ps.setInt(5, consulta.getIdConsulta());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idConsulta) throws SQLException {
        String sql = "DELETE FROM consultas WHERE id_consulta = ?";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idConsulta);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Consulta buscarPorId(int idConsulta) throws SQLException {
        String sql = SELECT_BASE + " WHERE c.id_consulta = ?";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idConsulta);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public List<Consulta> listarTodos() throws SQLException {
        String sql = SELECT_BASE + " ORDER BY c.fecha DESC, c.id_consulta DESC";
        List<Consulta> lista = new ArrayList<>();
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Consulta mapear(ResultSet rs) throws SQLException {
        return new Consulta(
                rs.getInt("id_consulta"),
                rs.getDate("fecha").toLocalDate(),
                rs.getString("motivo"),
                rs.getDouble("costo_total"),
                MascotaDAOImpl.mapear(rs)
        );
    }
}
