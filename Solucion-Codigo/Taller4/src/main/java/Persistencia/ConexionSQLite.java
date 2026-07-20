package Persistencia;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestiona la conexión y la inicialización de la base de datos SQLite.
 * Centraliza la creación de tablas, índices y configuración de la BD.
 *
 * @author Bryan Tacuri
 */
public class ConexionSQLite {

    private static final String DB_PATH = "db/torneos.db";
    private static final String DB_URL = "jdbc:sqlite:" + DB_PATH;

    /**
     * Obtiene una conexión activa a la base de datos.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    /**
     * Inicializa la base de datos creando la carpeta, tablas e índices necesarios.
     */
    public static void initializeDatabase() throws SQLException {
        createDataFolder();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("PRAGMA foreign_keys = ON;");

            // ============================================
            // TABLA DE EQUIPOS
            // ============================================
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS teams (
                    id TEXT PRIMARY KEY,
                    nombre TEXT NOT NULL,
                    director_tecnico TEXT NOT NULL
                )
            """);

            // ============================================
            // TABLA DE JUGADORES
            // ============================================
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS players (
                    id TEXT PRIMARY KEY,
                    nombre TEXT NOT NULL,
                    numero INTEGER NOT NULL,
                    posicion TEXT NOT NULL,
                    equipo_id TEXT NOT NULL,
                    FOREIGN KEY(equipo_id) REFERENCES teams(id) ON DELETE CASCADE
                )
            """);

            // ============================================
            // TABLA DE PARTIDOS
            // ============================================
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS matches (
                    id TEXT PRIMARY KEY,
                    equipo1_id TEXT NOT NULL,
                    equipo2_id TEXT NOT NULL,
                    fecha TEXT NOT NULL,
                    sede TEXT NOT NULL,
                    arbitro TEXT NOT NULL,
                    marcador_e1 INTEGER NOT NULL DEFAULT 0,
                    marcador_e2 INTEGER NOT NULL DEFAULT 0,
                    finalizado INTEGER NOT NULL DEFAULT 0,
                    FOREIGN KEY(equipo1_id) REFERENCES teams(id),
                    FOREIGN KEY(equipo2_id) REFERENCES teams(id)
                )
            """);

            // ============================================
            // TABLA DE TARJETAS
            // ============================================
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS cards (
                    id TEXT PRIMARY KEY,
                    partido_id TEXT NOT NULL,
                    jugador_id TEXT NOT NULL,
                    equipo_id TEXT NOT NULL,
                    tipo TEXT NOT NULL,
                    minuto INTEGER NOT NULL,
                    fecha_registro TEXT NOT NULL,
                    FOREIGN KEY(partido_id) REFERENCES matches(id),
                    FOREIGN KEY(jugador_id) REFERENCES players(id),
                    FOREIGN KEY(equipo_id) REFERENCES teams(id)
                )
            """);

            // ============================================
            // TABLA DE TORNEOS (Eliminación directa)
            // ============================================
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS torneos (
                    id TEXT PRIMARY KEY,
                    nombre TEXT NOT NULL,
                    cantidad_fases INTEGER NOT NULL,
                    equipos_ids TEXT NOT NULL,
                    fases_ids TEXT NOT NULL DEFAULT '',
                    estado TEXT NOT NULL DEFAULT 'EN_CURSO',
                    ganador_id TEXT
                )
            """);

            // ============================================
            // TABLA DE FASES (Una por cada ronda del torneo)
            // ============================================
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS fases (
                    id TEXT PRIMARY KEY,
                    torneo_id TEXT NOT NULL,
                    numero_fase INTEGER NOT NULL,
                    nombre TEXT NOT NULL,
                    partidos_ids TEXT NOT NULL DEFAULT '',
                    partidos_jugados INTEGER NOT NULL DEFAULT 0,
                    FOREIGN KEY(torneo_id) REFERENCES torneos(id) ON DELETE CASCADE
                )
            """);

            // ============================================
            // ÍNDICES PARA OPTIMIZAR CONSULTAS
            // ============================================
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_players_equipo ON players(equipo_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_matches_equipo1 ON matches(equipo1_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_matches_equipo2 ON matches(equipo2_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_matches_fecha ON matches(fecha)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_cards_partido ON cards(partido_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_cards_jugador ON cards(jugador_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_cards_equipo ON cards(equipo_id)");
            stmt.execute("CREATE INDEX IF NOT EXISTS idx_fases_torneo ON fases(torneo_id)");
        }
    }

    /**
     * Crea la carpeta donde se almacenará la base de datos si no existe.
     */
    private static void createDataFolder() throws SQLException {
        Path path = Paths.get(DB_PATH).getParent();
        if (path != null && Files.notExists(path)) {
            try {
                Files.createDirectories(path);
            } catch (IOException e) {
                throw new SQLException("No se pudo crear la carpeta de base de datos: " + path, e);
            }
        }
    }
}