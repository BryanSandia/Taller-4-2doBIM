package Modelo;

import java.time.LocalDateTime;

public class Tarjeta {
    public enum Tipo {
        AMARILLA, ROJA
    }
    
    private String id;
    private String partidoId;
    private String jugadorId;
    private String equipoId;
    private Tipo tipo;
    private int minuto;
    private LocalDateTime fechaRegistro;
    
    public Tarjeta(String id, String partidoId, String jugadorId, 
                   String equipoId, Tipo tipo, int minuto) {
        if (minuto < 0 || minuto > 120) {
            throw new IllegalArgumentException("Minuto inválido: " + minuto);
        }
        
        this.id = id;
        this.partidoId = partidoId;
        this.jugadorId = jugadorId;
        this.equipoId = equipoId;
        this.tipo = tipo;
        this.minuto = minuto;
        this.fechaRegistro = LocalDateTime.now();
    }
    
    public String obtenerId() {
        return id;
    }
    
    public String obtenerPartidoId() {
        return partidoId;
    }
    
    public String obtenerJugadorId() {
        return jugadorId;
    }
    
    public String obtenerEquipoId() {
        return equipoId;
    }
    
    public Tipo obtenerTipo() {
        return tipo;
    }
    
    public int obtenerMinuto() {
        return minuto;
    }
    
    public LocalDateTime obtenerFechaRegistro() {
        return fechaRegistro;
    }
    
    @Override
    public String toString() {
        return String.format("Tarjeta{%s, jugador=%s, minuto=%d, tipo=%s}", 
                           id, jugadorId, minuto, tipo);
    }
}