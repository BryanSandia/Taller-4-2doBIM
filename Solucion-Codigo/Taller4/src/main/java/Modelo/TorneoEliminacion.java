package Modelo;

/**
 * Modelo de torneo en eliminación directa.
 * Contiene datos y validaciones básicas (SRP).
 * La lógica compleja está en ServicioTorneo.
 */
public class TorneoEliminacion extends Participante {

    private int cantidadFases;
    private String[] equiposIds;
    private String[] fasesIds;
    private EstadoTorneo estado;
    private String ganadorId;
    // Constructor auxiliar para reconstrucción desde BD
    public TorneoEliminacion(String id, String nombre, int cantidadFases, String[] equiposIds, boolean desdeBD) {
        super(id, nombre);
        this.cantidadFases = cantidadFases;
        this.equiposIds = equiposIds;
        this.fasesIds = new String[0];
        this.estado = EstadoTorneo.EN_CURSO;
        this.ganadorId = null;
    }

    public TorneoEliminacion(String id, String nombre, int cantidadFases, String[] equiposIds) {
        super(id, nombre);

        if (cantidadFases < 1) {
            throw new IllegalArgumentException("Un torneo debe tener al menos 1 fase.");
        }
        if (equiposIds == null || equiposIds.length < 2) {
            throw new IllegalArgumentException("Se requieren al menos 2 equipos.");
        }

        int equiposEsperados = (int) Math.pow(2, cantidadFases);
        if (equiposIds.length != equiposEsperados) {
            throw new IllegalArgumentException(
                String.format("Para %d fases se requieren exactamente %d equipos. Recibidos: %d",
                    cantidadFases, equiposEsperados, equiposIds.length)
            );
        }

        this.cantidadFases = cantidadFases;
        this.equiposIds = equiposIds;
        this.fasesIds = new String[0];
        this.estado = EstadoTorneo.EN_CURSO;
        this.ganadorId = null;
    }

    // === GETTERS ===
    public int obtenerCantidadFases() { return cantidadFases; }
    public String[] obtenerEquiposIds() { return equiposIds; }
    public String[] obtenerFasesIds() { return fasesIds; }
    public EstadoTorneo obtenerEstado() { return estado; }
    public String obtenerGanadorId() { return ganadorId; }

    // === SETTERS ===
    public void establecerFasesIds(String[] fasesIds) { this.fasesIds = fasesIds; }
    public void establecerEstado(EstadoTorneo estado) { this.estado = estado; }
    public void establecerGanadorId(String ganadorId) { this.ganadorId = ganadorId; }

    /**
     * Verifica si el torneo está finalizado.
     */
    public boolean estaFinalizado() {
        return estado == EstadoTorneo.FINALIZADO;
    }

    /**
     * Verifica si el torneo tiene un ganador declarado.
     */
    public boolean tieneGanador() {
        return ganadorId != null && !ganadorId.isEmpty();
    }

    @Override
    public String toString() {
        String estadoStr = estado == EstadoTorneo.FINALIZADO
            ? "FINALIZADO - Ganador: " + ganadorId
            : "EN CURSO";
        return String.format("Torneo{id=%s, nombre=%s, fases=%d, estado=%s}",
            obtenerId(), obtenerNombre(), cantidadFases, estadoStr);
    }
}