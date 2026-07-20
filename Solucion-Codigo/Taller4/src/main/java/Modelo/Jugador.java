/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package Modelo;

/**
 *
 * @author gemzie
 */
public class Jugador extends Participante {
    //Clase que modelara jugadores para los equipos
    private int numero;
    private String posicion; //delantero, mediocampo, etc
    private String equipoId;

    public Jugador(int numero, String posicion, String id, String nombre) { // ID en esta clase corresponde a la cedula del jugador
        super(id, nombre);
        this.numero = numero;
        this.posicion = posicion;
        this.equipoId = null; // Inicialmente, el jugador no pertenece a ningún equipo
    }

    public Jugador(int numero, String posicion, String id, String nombre, String equipoId) {
        super(id, nombre);
        this.numero = numero;
        this.posicion = posicion;
        this.equipoId = equipoId;
    }


    // ==== GETTERS AND SETTERS ==== //
    public int obtenerNumero() {
        return numero;
    }

    public void establecerNumero(int numero) {
        this.numero = numero;
    }

    public String obtenerPosicion() {
        return posicion;
    }

    public void establecerPosicion(String posicion) {
        this.posicion = posicion;
    }

    public String obtenerEquipoId() {
        return equipoId;
    }

    public void establecerEquipoId(String equipoId) {
        this.equipoId = equipoId;
    }

    @Override
    public String toString() {
        return String.format("Jugador{id=%s, nombre=%s, numero=%d, posicion=%s, equipoId=%s}", obtenerId(), obtenerNombre(), numero, posicion, equipoId);
    }

  


}
