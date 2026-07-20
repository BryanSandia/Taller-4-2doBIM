package Persistencia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import Modelo.EstadoTorneo;
import Modelo.Fase;
import Modelo.TorneoEliminacion;

public class RepositorioSQLiteTorneo implements RepositorioTorneo {

    @Override
    public void guardarTorneo(TorneoEliminacion torneo) throws SQLException {
        String sql = """
            INSERT INTO torneos (id, nombre, cantidad_fases, equipos_ids, fases_ids, estado, ganador_id)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, torneo.obtenerId());
            stmt.setString(2, torneo.obtenerNombre());
            stmt.setInt(3, torneo.obtenerCantidadFases());
            stmt.setString(4, String.join(",", torneo.obtenerEquiposIds()));
            stmt.setString(5, String.join(",", torneo.obtenerFasesIds()));
            stmt.setString(6, torneo.obtenerEstado().name());
            stmt.setString(7, torneo.obtenerGanadorId());
            stmt.executeUpdate();
        }
    }

    @Override
    public TorneoEliminacion buscarTorneoPorId(String id) throws SQLException {
        String sql = "SELECT * FROM torneos WHERE id = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapTorneo(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<TorneoEliminacion> listarTorneos() throws SQLException {
        List<TorneoEliminacion> torneos = new ArrayList<>();
        String sql = "SELECT * FROM torneos ORDER BY nombre";
        try (Connection conn = ConexionSQLite.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                torneos.add(mapTorneo(rs));
            }
        }
        return torneos;
    }

    @Override
    public void actualizarTorneo(TorneoEliminacion torneo) throws SQLException {
        String sql = """
            UPDATE torneos SET nombre = ?, cantidad_fases = ?, equipos_ids = ?,
            fases_ids = ?, estado = ?, ganador_id = ? WHERE id = ?
        """;
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, torneo.obtenerNombre());
            stmt.setInt(2, torneo.obtenerCantidadFases());
            stmt.setString(3, String.join(",", torneo.obtenerEquiposIds()));
            stmt.setString(4, String.join(",", torneo.obtenerFasesIds()));
            stmt.setString(5, torneo.obtenerEstado().name());
            stmt.setString(6, torneo.obtenerGanadorId());
            stmt.setString(7, torneo.obtenerId());
            stmt.executeUpdate();
        }
    }

    @Override
    public boolean existeTorneo(String id) throws SQLException {
        String sql = "SELECT 1 FROM torneos WHERE id = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public void guardarFase(Fase fase) throws SQLException {
        String sql = """
            INSERT INTO fases (id, torneo_id, numero_fase, nombre, partidos_ids, partidos_jugados)
            VALUES (?, ?, ?, ?, ?, ?)
        """;
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, fase.obtenerId());
            stmt.setString(2, fase.obtenerTorneoId());
            stmt.setInt(3, fase.obtenerNumeroFase());
            stmt.setString(4, fase.obtenerNombre());
            stmt.setString(5, String.join(",", fase.obtenerPartidosIds()));
            stmt.setInt(6, fase.obtenerPartidosJugados());
            stmt.executeUpdate();
        }
    }

    @Override
    public Fase buscarFasePorId(String id) throws SQLException {
        String sql = "SELECT * FROM fases WHERE id = ?";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapFase(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Fase> buscarFasesPorTorneoId(String torneoId) throws SQLException {
        List<Fase> fases = new ArrayList<>();
        String sql = "SELECT * FROM fases WHERE torneo_id = ? ORDER BY numero_fase ASC";
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, torneoId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    fases.add(mapFase(rs));
                }
            }
        }
        return fases;
    }

    @Override
    public void actualizarFase(Fase fase) throws SQLException {
        String sql = """
            UPDATE fases SET partidos_ids = ?, partidos_jugados = ?
            WHERE id = ?
        """;
        try (Connection conn = ConexionSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, String.join(",", fase.obtenerPartidosIds()));
            stmt.setInt(2, fase.obtenerPartidosJugados());
            stmt.setString(3, fase.obtenerId());
            stmt.executeUpdate();
        }
    }

    // === MAPPERS ===
    private TorneoEliminacion mapTorneo(ResultSet rs) throws SQLException {
        String equiposStr = rs.getString("equipos_ids");
        String[] equiposIds = equiposStr == null || equiposStr.isEmpty()
            ? new String[0]
            : equiposStr.split(",");

        String fasesStr = rs.getString("fases_ids");
        String[] fasesIds = fasesStr == null || fasesStr.isEmpty()
            ? new String[0]
            : fasesStr.split(",");

        // Reconstruimos el torneo sin validaciones (usando constructor auxiliar)
        TorneoEliminacion torneo = new TorneoEliminacion(
            rs.getString("id"),
            rs.getString("nombre"),
            rs.getInt("cantidad_fases"),
            equiposIds,
            true
        );
        torneo.establecerFasesIds(fasesIds);
        torneo.establecerEstado(EstadoTorneo.valueOf(rs.getString("estado")));
        torneo.establecerGanadorId(rs.getString("ganador_id"));
        return torneo;
    }

    private Fase mapFase(ResultSet rs) throws SQLException {
        Fase fase = new Fase(
            rs.getString("id"),
            rs.getString("torneo_id"),
            rs.getInt("numero_fase"),
            rs.getString("nombre")
        );

        String partidosStr = rs.getString("partidos_ids");
        String[] partidosIds = partidosStr == null || partidosStr.isEmpty()
            ? new String[0]
            : partidosStr.split(",");
        fase.establecerPartidosIds(partidosIds);
        fase.establecerPartidosJugados(rs.getInt("partidos_jugados"));

        return fase;
    }
}