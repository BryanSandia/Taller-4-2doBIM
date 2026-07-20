package Modelo;

/**
 * Representa una fase del torneo (ej: "Cuartos de Final", "Semifinal", "Final").
 * 
 */
public class Fase {
    private final String id;
    private final String torneoId;
    private final int numeroFase;
    private final String nombre;
    private String[] partidosIds;
    private int partidosJugados;

    public Fase(String id, String torneoId, int numeroFase, String nombre) {
        this.id = id;
        this.torneoId = torneoId;
        this.numeroFase = numeroFase;
        this.nombre = nombre;
        this.partidosIds = new String[0];
        this.partidosJugados = 0;
    }

    // === GETTERS ===
    public String obtenerId() { return id; }
    public String obtenerTorneoId() { return torneoId; }
    public int obtenerNumeroFase() { return numeroFase; }
    public String obtenerNombre() { return nombre; }
    public String[] obtenerPartidosIds() { return partidosIds; }
    public int obtenerPartidosJugados() { return partidosJugados; }

    // === SETTERS ===
    public void establecerPartidosIds(String[] partidosIds) {
        this.partidosIds = partidosIds;
    }

    public void incrementarPartidosJugados() {
        this.partidosJugados++;
    }

    public void establecerPartidosJugados(int partidosJugados) {
        this.partidosJugados = partidosJugados;
    }

    /**
     * Verifica si la fase está completa (todos los partidos finalizados).
     */
    public boolean estaCompleta() {
        return partidosIds.length > 0 && partidosJugados >= partidosIds.length;
    }

    @Override
    public String toString() {
        return String.format("%s (%d/%d partidos)", nombre, partidosJugados, partidosIds.length);
    }
}