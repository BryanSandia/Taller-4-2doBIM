package Modelo;

import java.time.LocalDate;

public class Partido extends Participante {
    private String equipo1Id;
    private String equipo2Id;
    private LocalDate fecha;
    private String sede;
    private String arbitro;
    private int marcadorE1;
    private int marcadorE2;
    private boolean finalizado;
    
    public Partido(String id, String equipo1Id, String equipo2Id, 
                   LocalDate fecha, String sede, String arbitro) {
        super(id, "Partido " + equipo1Id + " vs " + equipo2Id);
        
        if (equipo1Id == null || equipo2Id == null) {
            throw new IllegalArgumentException("Los IDs de equipos no pueden ser nulos");
        }
        if (equipo1Id.equals(equipo2Id)) {
            throw new IllegalArgumentException("Los equipos deben ser distintos");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula");
        }
        
        this.equipo1Id = equipo1Id;
        this.equipo2Id = equipo2Id;
        this.fecha = fecha;
        this.sede = sede;
        this.arbitro = arbitro;
        this.marcadorE1 = 0;
        this.marcadorE2 = 0;
        this.finalizado = false;
    }
    
    public void finalizar(int marcadorE1, int marcadorE2) {
        if (marcadorE1 < 0 || marcadorE2 < 0) {
            throw new IllegalArgumentException("Los marcadores no pueden ser negativos");
        }
        if (this.finalizado) {
            throw new IllegalStateException("El partido ya está finalizado");
        }
        this.marcadorE1 = marcadorE1;
        this.marcadorE2 = marcadorE2;
        this.finalizado = true;
    }
    
    // Método auxiliar para reconstrucción desde BD (sin validaciones)
    public Partido conResultado(int marcadorE1, int marcadorE2, boolean finalizado) {
        this.marcadorE1 = marcadorE1;
        this.marcadorE2 = marcadorE2;
        this.finalizado = finalizado;
        return this;
    }
    
    // El resumen ahora recibe los nombres como parámetros (SRP)
    public String obtenerResumen(String nombreEquipo1, String nombreEquipo2) {
        String estado = finalizado ? 
            String.format("[%d-%d]", marcadorE1, marcadorE2) : 
            "[Pendiente]";
        return String.format("%s vs %s %s (%s, %s)", 
                           nombreEquipo1, nombreEquipo2, estado, 
                           fecha, sede);
    }
    
    // === GETTERS ===
    public String obtenerEquipo1Id() { return equipo1Id; }
    public String obtenerEquipo2Id() { return equipo2Id; }
    public LocalDate obtenerFecha() { return fecha; }
    public String obtenerSede() { return sede; }
    public String obtenerArbitro() { return arbitro; }
    public int obtenerMarcadorE1() { return marcadorE1; }
    public int obtenerMarcadorE2() { return marcadorE2; }
    public boolean estaFinalizado() { return finalizado; }
    
    // === SETTERS ===
    public void establecerFinalizado(boolean finalizado) { this.finalizado = finalizado; }
    
    @Override
    public String toString() {
        return String.format("Partido{id=%s, %s vs %s, fecha=%s}", 
                           obtenerId(), equipo1Id, equipo2Id, fecha);
    }
}