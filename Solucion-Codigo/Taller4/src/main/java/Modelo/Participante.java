package Modelo;


public abstract class Participante {
    protected final String id;
    protected String nombre;
    
    public Participante(String id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }
    
    public String obtenerId() {
        return id;
    }
    
    public String obtenerNombre() {
        return nombre;
    }
    
    public void establecerNombre(String nombre) {
        this.nombre = nombre;
    }
}