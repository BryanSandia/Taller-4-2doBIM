package Controlador.Servicio;

import Modelo.Equipo;

public class PosicionEquipo {
    private final Equipo equipo;
    private int partidosJugados;
    private int ganados;
    private int empatados;
    private int perdidos;
    private int golesAFavor;
    private int golesEnContra;
    
    public PosicionEquipo(Equipo equipo) {
        this.equipo = equipo;
        this.partidosJugados = 0;
        this.ganados = 0;
        this.empatados = 0;
        this.perdidos = 0;
        this.golesAFavor = 0;
        this.golesEnContra = 0;
    }
    
    public void agregarPartido(int golesPropios, int golesRival) {
        partidosJugados++;
        golesAFavor += golesPropios;
        golesEnContra += golesRival;
        
        if (golesPropios > golesRival) {
            ganados++;
        } else if (golesPropios == golesRival) {
            empatados++;
        } else {
            perdidos++;
        }
    }
    
    public int obtenerPuntos() {
        return (ganados * 3) + empatados;
    }
    
    public int obtenerDiferenciaGoles() {
        return golesAFavor - golesEnContra;
    }
    
    public Equipo obtenerEquipo() {
        return equipo;
    }
    
    public int obtenerPartidosJugados() {
        return partidosJugados;
    }
    
    public int obtenerGanados() {
        return ganados;
    }
    
    public int obtenerEmpatados() {
        return empatados;
    }
    
    public int obtenerPerdidos() {
        return perdidos;
    }
    
    public int obtenerGolesAFavor() {
        return golesAFavor;
    }
    
    public int obtenerGolesEnContra() {
        return golesEnContra;
    }
}