package Modelo;

public class Equipo extends Participante {
    private static final int MAX_TITULARES = 11;// limite máximo de jugadores titulares
    private static final int MAX_SUPLENTES = 15;// limite máximo de jugadores suplentes
    
    private String directorTecnico;
    private Jugador[] titulares;
    private Jugador[] suplentes;
    private int titularCount;
    private int suplenteCount;
    
    public Equipo(String directorTecnico, String id, String nombre) {
        super(id, nombre);
        this.directorTecnico = directorTecnico;
        this.titulares = new Jugador[MAX_TITULARES];
        this.suplentes = new Jugador[MAX_SUPLENTES];
        this.titularCount = 0;
        this.suplenteCount = 0;
    }
    
    public void agregarTitular(Jugador jugador) {
        if (jugador == null) {
            throw new IllegalArgumentException("El jugador no puede ser nulo");
        }
        if (titularCount >= MAX_TITULARES) {
            throw new IllegalStateException(
                "No se pueden agregar más titulares. Límite máximo: " + MAX_TITULARES
            );
        }
        titulares[titularCount++] = jugador;
    }
    
    public void agregarSuplente(Jugador jugador) {
        if (jugador == null) {
            throw new IllegalArgumentException("El jugador no puede ser nulo");
        }
        if (suplenteCount >= MAX_SUPLENTES) {
            throw new IllegalStateException(
                "No se pueden agregar más suplentes. Límite máximo: " + MAX_SUPLENTES
            );
        }
        suplentes[suplenteCount++] = jugador;
    }
    
    public Jugador[] obtenerTitulares() {
        Jugador[] copia = new Jugador[titularCount];
        System.arraycopy(titulares, 0, copia, 0, titularCount);
        return copia;
    }
    
    public Jugador[] obtenerSuplentes() {
        Jugador[] copia = new Jugador[suplenteCount];
        System.arraycopy(suplentes, 0, copia, 0, suplenteCount);
        return copia;
    }
    
    public String obtenerDirectorTecnico() {
        return directorTecnico;
    }
    
    public void establecerDirectorTecnico(String directorTecnico) {
        this.directorTecnico = directorTecnico;
    }
    
    @Override
    public String toString() {
        return String.format("Equipo{id=%s, nombre=%s, DT=%s}", 
                           obtenerId(), obtenerNombre(), directorTecnico);
    }
}