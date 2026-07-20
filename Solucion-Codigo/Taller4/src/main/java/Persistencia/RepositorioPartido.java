package Persistencia;

import java.sql.SQLException;
import java.util.List;

import Modelo.Partido;

public interface RepositorioPartido {
    void guardar(Partido partido) throws SQLException;
    Partido buscarPorId(String id) throws SQLException;
    List<Partido> listarTodos() throws SQLException;
    List<Partido> buscarPorEquipoId(String equipoId) throws SQLException;
    boolean existe(String id) throws SQLException;
    void actualizar(Partido partido) throws SQLException;
}