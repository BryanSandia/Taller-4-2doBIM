package Persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import Modelo.Jugador;

public class RepositorioSQLiteJugador implements RepositorioJugador {
    
    @Override
    public void guardar(Jugador jugador) throws SQLException {
        String sql = """
            INSERT INTO players (id, nombre, numero, posicion, equipo_id) 
            VALUES (?, ?, ?, ?, ?)
        """;
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, jugador.obtenerId());
            stmt.setString(2, jugador.obtenerNombre());
            stmt.setInt(3, jugador.obtenerNumero());
            stmt.setString(4, jugador.obtenerPosicion());
            stmt.setString(5, jugador.obtenerEquipoId());
            stmt.executeUpdate();
        }
    }
    
    @Override
    public Jugador buscarPorId(String id) throws SQLException {
        String sql = "SELECT * FROM players WHERE id = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapJugador(rs);
                }
            }
        }
        return null;
    }
    
    @Override
    public List<Jugador> listarTodos() throws SQLException {
        List<Jugador> jugadores = new ArrayList<>();
        String sql = "SELECT * FROM players ORDER BY nombre";
        try (Connection conn = ConexionSQLite.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                jugadores.add(mapJugador(rs));
            }
        }
        return jugadores;
    }
    
    @Override
    public List<Jugador> buscarPorEquipoId(String equipoId) throws SQLException {
        List<Jugador> jugadores = new ArrayList<>();
        String sql = "SELECT * FROM players WHERE equipo_id = ? ORDER BY numero";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, equipoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    jugadores.add(mapJugador(rs));
                }
            }
        }
        return jugadores;
    }
    
    @Override
    public boolean existe(String id) throws SQLException {
        String sql = "SELECT 1 FROM players WHERE id = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }
    
    @Override
    public void actualizar(Jugador jugador) throws SQLException {
        String sql = """
            UPDATE players SET nombre = ?, numero = ?, posicion = ?, equipo_id = ?
            WHERE id = ?
        """;
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, jugador.obtenerNombre());
            stmt.setInt(2, jugador.obtenerNumero());
            stmt.setString(3, jugador.obtenerPosicion());
            stmt.setString(4, jugador.obtenerEquipoId());
            stmt.setString(5, jugador.obtenerId());
            stmt.executeUpdate();
        }
    }
    
    @Override
    public void eliminar(String id) throws SQLException {
        String sql = "DELETE FROM players WHERE id = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.executeUpdate();
        }
    }
    
    private Jugador mapJugador(ResultSet rs) throws SQLException {
        return new Jugador(
            rs.getInt("numero"),
            rs.getString("posicion"),
            rs.getString("id"),
            rs.getString("nombre"),
            rs.getString("equipo_id")
        );
    }
}