package Persistencia;

import java.sql.SQLException;
import java.util.List;

import Modelo.Equipo;

public interface RepositorioEquipo {
    void guardar(Equipo equipo) throws SQLException;
    Equipo buscarPorId(String id) throws SQLException;
    List<Equipo> listarTodos() throws SQLException;
    boolean existe(String id) throws SQLException;
    void eliminar(String id) throws SQLException; // Método agregado para completar el contrato
}