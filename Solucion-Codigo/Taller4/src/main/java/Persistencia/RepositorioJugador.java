package Persistencia;

import java.sql.SQLException;
import java.util.List;

import Modelo.Jugador;

public interface RepositorioJugador {
    void guardar(Jugador jugador) throws SQLException;
    Jugador buscarPorId(String id) throws SQLException;
    List<Jugador> listarTodos() throws SQLException;
    List<Jugador> buscarPorEquipoId(String equipoId) throws SQLException;
    boolean existe(String id) throws SQLException;
    void actualizar(Jugador jugador) throws SQLException;
    void eliminar(String id) throws SQLException;
}