package Controlador;
import java.sql.SQLException;
import java.util.List;

import Modelo.Equipo;
import Persistencia.RepositorioEquipo;

public class ControladorEquipo {
    private final RepositorioEquipo repositorioEquipo;

    public ControladorEquipo(RepositorioEquipo repositorioEquipo) {
        this.repositorioEquipo = repositorioEquipo;
    }

    public Equipo crearEquipo(String id, String nombre, String directorTecnico) throws SQLException {
        if (repositorioEquipo.existe(id)) throw new IllegalArgumentException("El equipo ya existe.");
        Equipo equipo = new Equipo(directorTecnico, id, nombre);
        repositorioEquipo.guardar(equipo);
        return equipo;
    }

    public List<Equipo> listarEquipos() throws SQLException { return repositorioEquipo.listarTodos(); }
    public Equipo obtenerEquipo(String id) throws SQLException { return repositorioEquipo.buscarPorId(id); }
}