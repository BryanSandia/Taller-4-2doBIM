package Controlador;
import java.sql.SQLException;
import java.util.List;

import Modelo.Jugador;
import Persistencia.RepositorioEquipo;
import Persistencia.RepositorioJugador;

public class ControladorJugador {
    private final RepositorioJugador repositorioJugador;
    private final RepositorioEquipo repositorioEquipo;

    // AQUÍ ESTÁ LA SOLUCIÓN: Ahora acepta DOS parámetros
    public ControladorJugador(RepositorioJugador repositorioJugador, RepositorioEquipo repositorioEquipo) {
        this.repositorioJugador = repositorioJugador;
        this.repositorioEquipo = repositorioEquipo;
    }

    public Jugador registrarJugador(int numero, String posicion, String id, String nombre, String equipoId) throws SQLException {
        if (!repositorioEquipo.existe(equipoId)) {
            throw new IllegalArgumentException("No existe un equipo con el ID especificado.");
        }
        if (repositorioJugador.existe(id)) {
            throw new IllegalArgumentException("Ya existe un jugador con el ID especificado.");
        }
        Jugador jugador = new Jugador(numero, posicion, id, nombre, equipoId);
        repositorioJugador.guardar(jugador);
        return jugador;
    }

    public List<Jugador> listarJugadoresEquipo(String equipoId) throws SQLException {
        return repositorioJugador.buscarPorEquipoId(equipoId);
    }
}