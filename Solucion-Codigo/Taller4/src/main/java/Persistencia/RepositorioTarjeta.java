package Persistencia;

import Modelo.Tarjeta;
import java.sql.SQLException;
import java.util.List;

public interface RepositorioTarjeta {
    void guardar(Tarjeta tarjeta) throws SQLException;
    List<Tarjeta> buscarPorPartidoId(String partidoId) throws SQLException;
    List<Tarjeta> buscarPorJugadorId(String jugadorId) throws SQLException;
    List<Tarjeta> buscarPorEquipoId(String equipoId) throws SQLException;
    void eliminar(String id) throws SQLException;
}