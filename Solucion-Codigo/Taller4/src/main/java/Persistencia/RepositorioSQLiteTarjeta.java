package Persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import Modelo.Tarjeta;

public class RepositorioSQLiteTarjeta implements RepositorioTarjeta {
    
    @Override
    public void guardar(Tarjeta tarjeta) throws SQLException {
        String sql = """
            INSERT INTO cards (id, partido_id, jugador_id, equipo_id, tipo, minuto, fecha_registro)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tarjeta.obtenerId());
            stmt.setString(2, tarjeta.obtenerPartidoId());
            stmt.setString(3, tarjeta.obtenerJugadorId());
            stmt.setString(4, tarjeta.obtenerEquipoId());
            stmt.setString(5, tarjeta.obtenerTipo().name());
            stmt.setInt(6, tarjeta.obtenerMinuto());
            stmt.setString(7, tarjeta.obtenerFechaRegistro().toString());
            stmt.executeUpdate();
        }
    }
    
    @Override
    public List<Tarjeta> buscarPorPartidoId(String partidoId) throws SQLException {
        List<Tarjeta> tarjetas = new ArrayList<>();
        String sql = "SELECT * FROM cards WHERE partido_id = ? ORDER BY minuto";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, partidoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tarjetas.add(mapTarjeta(rs));
                }
            }
        }
        return tarjetas;
    }
    
    @Override
    public List<Tarjeta> buscarPorJugadorId(String jugadorId) throws SQLException {
        List<Tarjeta> tarjetas = new ArrayList<>();
        String sql = "SELECT * FROM cards WHERE jugador_id = ? ORDER BY fecha_registro";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, jugadorId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tarjetas.add(mapTarjeta(rs));
                }
            }
        }
        return tarjetas;
    }
    
    @Override
    public List<Tarjeta> buscarPorEquipoId(String equipoId) throws SQLException {
        List<Tarjeta> tarjetas = new ArrayList<>();
        String sql = "SELECT * FROM cards WHERE equipo_id = ? ORDER BY fecha_registro";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, equipoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tarjetas.add(mapTarjeta(rs));
                }
            }
        }
        return tarjetas;
    }
    
    @Override
    public void eliminar(String id) throws SQLException {
        String sql = "DELETE FROM cards WHERE id = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            stmt.executeUpdate();
        }
    }
    
    private Tarjeta mapTarjeta(ResultSet rs) throws SQLException {
        String tipoStr = rs.getString("tipo");
        Tarjeta.Tipo tipo = Tarjeta.Tipo.valueOf(tipoStr);
        
        Tarjeta tarjeta = new Tarjeta(
            rs.getString("id"),
            rs.getString("partido_id"),
            rs.getString("jugador_id"),
            rs.getString("equipo_id"),
            tipo,
            rs.getInt("minuto")
        );
        
        // Sobrescribir fecha_registro con el valor de la BD
        try {
            String fechaStr = rs.getString("fecha_registro");
            if (fechaStr != null) {
                java.lang.reflect.Field field = Tarjeta.class.getDeclaredField("fechaRegistro");
                field.setAccessible(true);
                field.set(tarjeta, LocalDateTime.parse(fechaStr));
            }
        } catch (Exception e) {
            // Si falla, se queda con la fecha actual (no crítico)
        }
        
        return tarjeta;
    }
}