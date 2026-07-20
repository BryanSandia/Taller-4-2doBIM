package Persistencia;

import java.sql.SQLException;
import java.util.List;

import Modelo.Fase;
import Modelo.TorneoEliminacion;

public interface RepositorioTorneo {
    void guardarTorneo(TorneoEliminacion torneo) throws SQLException;
    TorneoEliminacion buscarTorneoPorId(String id) throws SQLException;
    List<TorneoEliminacion> listarTorneos() throws SQLException;
    void actualizarTorneo(TorneoEliminacion torneo) throws SQLException;
    boolean existeTorneo(String id) throws SQLException;

    void guardarFase(Fase fase) throws SQLException;
    Fase buscarFasePorId(String id) throws SQLException;
    List<Fase> buscarFasesPorTorneoId(String torneoId) throws SQLException;
    void actualizarFase(Fase fase) throws SQLException;
}