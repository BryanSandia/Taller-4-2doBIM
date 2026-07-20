package Persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import Modelo.Equipo;

public class RepositorioSQLiteEquipo implements RepositorioEquipo {
    
    @Override
    public void guardar(Equipo equipo) throws SQLException {
        String sql = "INSERT INTO teams (id, nombre, director_tecnico) VALUES (?, ?, ?)";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, equipo.obtenerId());
            stmt.setString(2, equipo.obtenerNombre());
            stmt.setString(3, equipo.obtenerDirectorTecnico());
            stmt.executeUpdate();
        }
    }

    @Override
    public Equipo buscarPorId(String id) throws SQLException {
        String sql = "SELECT * FROM teams WHERE id = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Equipo(
                        rs.getString("director_tecnico"), 
                        rs.getString("id"), 
                        rs.getString("nombre")
                    );
                }
            }
        }
        return null;
    }

    @Override
    public List<Equipo> listarTodos() throws SQLException {
        List<Equipo> equipos = new ArrayList<>();
        String sql = "SELECT * FROM teams ORDER BY nombre";
        try (Connection conn = ConexionSQLite.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                equipos.add(new Equipo(
                    rs.getString("director_tecnico"), 
                    rs.getString("id"), 
                    rs.getString("nombre")
                ));
            }
        }
        return equipos;
    }

    @Override
    public boolean existe(String id) throws SQLException {
        String sql = "SELECT 1 FROM teams WHERE id = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public void eliminar(String id) throws SQLException {
        String sql = "DELETE FROM teams WHERE id = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.executeUpdate();
        }
    }
}