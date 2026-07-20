package Persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import Modelo.Partido;

public class RepositorioSQLitePartido implements RepositorioPartido {
    
    @Override
    public void guardar(Partido partido) throws SQLException {
        String sql = """
            INSERT INTO matches (id, equipo1_id, equipo2_id, fecha, sede, arbitro, 
                               marcador_e1, marcador_e2, finalizado)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, partido.obtenerId());
            stmt.setString(2, partido.obtenerEquipo1Id());
            stmt.setString(3, partido.obtenerEquipo2Id());
            stmt.setString(4, partido.obtenerFecha().toString());
            stmt.setString(5, partido.obtenerSede());
            stmt.setString(6, partido.obtenerArbitro());
            stmt.setInt(7, partido.obtenerMarcadorE1());
            stmt.setInt(8, partido.obtenerMarcadorE2());
            stmt.setInt(9, partido.estaFinalizado() ? 1 : 0);
            stmt.executeUpdate();
        }
    }
    
    @Override
    public Partido buscarPorId(String id) throws SQLException {
        String sql = "SELECT * FROM matches WHERE id = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapPartido(rs);
                }
            }
        }
        return null;
    }
    
    @Override
    public List<Partido> listarTodos() throws SQLException {
        List<Partido> partidos = new ArrayList<>();
        String sql = "SELECT * FROM matches ORDER BY fecha DESC";
        try (Connection conn = ConexionSQLite.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                partidos.add(mapPartido(rs));
            }
        }
        return partidos;
    }
    
    @Override
    public List<Partido> buscarPorEquipoId(String equipoId) throws SQLException {
        List<Partido> partidos = new ArrayList<>();
        String sql = """
            SELECT * FROM matches 
            WHERE equipo1_id = ? OR equipo2_id = ? 
            ORDER BY fecha DESC
        """;
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, equipoId);
            stmt.setString(2, equipoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    partidos.add(mapPartido(rs));
                }
            }
        }
        return partidos;
    }
    
    @Override
    public boolean existe(String id) throws SQLException {
        String sql = "SELECT 1 FROM matches WHERE id = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }
    
    @Override
    public void actualizar(Partido partido) throws SQLException {
        String sql = """
            UPDATE matches 
            SET marcador_e1 = ?, marcador_e2 = ?, finalizado = ?
            WHERE id = ?
        """;
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, partido.obtenerMarcadorE1());
            stmt.setInt(2, partido.obtenerMarcadorE2());
            stmt.setInt(3, partido.estaFinalizado() ? 1 : 0);
            stmt.setString(4, partido.obtenerId());
            stmt.executeUpdate();
        }
    }
    
    private Partido mapPartido(ResultSet rs) throws SQLException {
        Partido partido = new Partido(
            rs.getString("id"),
            rs.getString("equipo1_id"),
            rs.getString("equipo2_id"),
            LocalDate.parse(rs.getString("fecha")),
            rs.getString("sede"),
            rs.getString("arbitro")
        );
        return partido.conResultado(
            rs.getInt("marcador_e1"),
            rs.getInt("marcador_e2"),
            rs.getInt("finalizado") == 1
        );
    }
}