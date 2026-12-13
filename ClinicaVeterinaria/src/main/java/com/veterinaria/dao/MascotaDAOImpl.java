/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.veterinaria.dao;

import com.veterinaria.model.Dueno;
import com.veterinaria.model.Gato;
import com.veterinaria.model.Mascota;
import com.veterinaria.model.Perro;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author zeroc
 */
public class MascotaDAOImpl implements MascotaDao {

    private static final String SELECT_BASE
            = "SELECT m.id_mascota, m.nombre, m.especie, m.peso, m.tamano, m.es_indoor, "
            + "d.id_dueno, d.rut, d.nombre AS nombre_dueno, d.telefono "
            + "FROM mascotas m JOIN duenos d ON m.id_dueno = d.id_dueno";

    @Override
    public boolean guardar(Mascota mascota) throws SQLException {
        String sql = "INSERT INTO mascotas (nombre, especie, peso, tamano, es_indoor, id_dueno) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignarParametros(ps, mascota);
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet claves = ps.getGeneratedKeys()) {
                    if (claves.next()) {
                        mascota.setIdMascota(claves.getInt(1));
                    }
                }
            }
            return filas > 0;
        }
    }

    @Override
    public boolean actualizar(Mascota mascota) throws SQLException {
        String sql = "UPDATE mascotas SET nombre = ?, especie = ?, peso = ?, "
                + "tamano = ?, es_indoor = ?, id_dueno = ? WHERE id_mascota = ?";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            asignarParametros(ps, mascota);
            ps.setInt(7, mascota.getIdMascota());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idMascota) throws SQLException {
        String sql = "DELETE FROM mascotas WHERE id_mascota = ?";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMascota);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Mascota buscarPorId(int idMascota) throws SQLException {
        String sql = SELECT_BASE + " WHERE m.id_mascota = ?";
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idMascota);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    @Override
    public List<Mascota> listarTodos() throws SQLException {
        String sql = SELECT_BASE + " ORDER BY m.nombre";
        List<Mascota> lista = new ArrayList<>();
        try (Connection con = Conexion.conectar(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private void asignarParametros(PreparedStatement ps, Mascota mascota) throws SQLException {
        ps.setString(1, mascota.getNombre());
        ps.setString(2, mascota.getEspecie());
        ps.setDouble(3, mascota.getPeso());

        if (mascota instanceof Perro) {
            ps.setString(4, ((Perro) mascota).getTamano());
        } else {
            ps.setNull(4, Types.VARCHAR);
        }

        if (mascota instanceof Gato) {
            ps.setBoolean(5, ((Gato) mascota).isIndoor());
        } else {
            ps.setBoolean(5, false);
        }

        ps.setInt(6, mascota.getDueno().getIdDueno());
    }

    private Mascota mapear(ResultSet rs) throws SQLException {
        Dueno dueno = new Dueno(
                rs.getInt("id_dueno"),
                rs.getString("rut"),
                rs.getString("nombre_dueno"),
                rs.getString("telefono")
        );

        int id = rs.getInt("id_mascota");
        String nombre = rs.getString("nombre");
        double peso = rs.getDouble("peso");

        if ("PERRO".equals(rs.getString("especie"))) {
            return new Perro(id, nombre, peso, dueno, rs.getString("tamano"));
        }
        return new Gato(id, nombre, peso, dueno, rs.getBoolean("es_indoor"));
    }
}
