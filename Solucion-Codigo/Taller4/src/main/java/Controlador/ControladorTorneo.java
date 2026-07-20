package Controlador;

import java.sql.SQLException;
import java.util.List;

import Controlador.Servicio.ServicioTorneo;
import Modelo.TorneoEliminacion;
import Persistencia.RepositorioEquipo;
import Persistencia.RepositorioPartido;
import Persistencia.RepositorioTorneo;

public class ControladorTorneo {

    private final ServicioTorneo servicioTorneo;

    public ControladorTorneo(RepositorioTorneo repositorioTorneo,
                             RepositorioPartido repositorioPartido,
                             RepositorioEquipo repositorioEquipo) {
        this.servicioTorneo = new ServicioTorneo(repositorioTorneo, repositorioPartido, repositorioEquipo);
    }

    public TorneoEliminacion crearTorneo(String id, String nombre, int cantidadFases, String[] equiposIds) throws SQLException {
        return servicioTorneo.crearTorneo(id, nombre, cantidadFases, equiposIds);
    }

    public boolean avanzarFase(String torneoId) throws SQLException {
        return servicioTorneo.avanzarFase(torneoId);
    }

    public String obtenerResumenTorneo(String torneoId) throws SQLException {
        return servicioTorneo.obtenerResumenTorneo(torneoId);
    }

    public List<TorneoEliminacion> listarTorneos() throws SQLException {
        return servicioTorneo.listarTorneos();
    }

    public TorneoEliminacion obtenerTorneo(String id) throws SQLException {
        return servicioTorneo.obtenerTorneo(id);
    }

    public String obtenerNombreFase(int totalFases, int numeroFase) {
        return servicioTorneo.obtenerNombreFase(totalFases, numeroFase);
    }
}