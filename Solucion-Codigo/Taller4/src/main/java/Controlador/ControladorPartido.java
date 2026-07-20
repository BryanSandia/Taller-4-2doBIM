package Controlador;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import Modelo.Partido;
import Persistencia.RepositorioEquipo;
import Persistencia.RepositorioPartido;

public class ControladorPartido {
    private final RepositorioPartido repositorioPartido;
    private final RepositorioEquipo repositorioEquipo;

    public ControladorPartido(RepositorioPartido repositorioPartido, RepositorioEquipo repositorioEquipo) {
        this.repositorioPartido = repositorioPartido;
        this.repositorioEquipo = repositorioEquipo;
    }

    public Partido crearPartido(String id, String equipo1Id, String equipo2Id, LocalDate fecha, String sede, String arbitro) throws SQLException {
        if (repositorioPartido.existe(id)) throw new IllegalArgumentException("Ya existe un partido con ese ID.");
        if (equipo1Id.equals(equipo2Id)) throw new IllegalArgumentException("Los equipos deben ser distintos.");
        if (!repositorioEquipo.existe(equipo1Id) || !repositorioEquipo.existe(equipo2Id)) throw new IllegalArgumentException("Uno o ambos equipos no existen.");
        
        Partido partido = new Partido(id, equipo1Id, equipo2Id, fecha, sede, arbitro);
        repositorioPartido.guardar(partido);
        return partido;
    }

    public void registrarResultado(String partidoId, int marcadorE1, int marcadorE2) throws SQLException {
        Partido partido = repositorioPartido.buscarPorId(partidoId);
        if (partido == null) throw new IllegalArgumentException("No existe el partido.");
        partido.finalizar(marcadorE1, marcadorE2);
        repositorioPartido.actualizar(partido);
    }

    public List<Partido> listarPartidos() throws SQLException { return repositorioPartido.listarTodos(); }
    public List<Partido> listarPartidosEquipo(String equipoId) throws SQLException { return repositorioPartido.buscarPorEquipoId(equipoId); }
}