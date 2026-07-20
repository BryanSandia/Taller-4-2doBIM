package Controlador.Servicio;

import java.sql.SQLException;
import java.util.List;

import Modelo.Tarjeta;
import Persistencia.RepositorioTarjeta;

public class ServicioSancion {
    private final RepositorioTarjeta tarjetaRepo;
    private static final int AMARILLAS_PARA_SUSPENSION = 5;
    
    public ServicioSancion(RepositorioTarjeta tarjetaRepo) {
        this.tarjetaRepo = tarjetaRepo;
    }
    
    public boolean estaSuspendido(String jugadorId) throws SQLException {
        List<Tarjeta> tarjetas = tarjetaRepo.buscarPorJugadorId(jugadorId);
        
        int amarillas = 0;
        int rojas = 0;
        
        for (Tarjeta tarjeta : tarjetas) {
            if (tarjeta.obtenerTipo() == Tarjeta.Tipo.AMARILLA) {
                amarillas++;
            } else if (tarjeta.obtenerTipo() == Tarjeta.Tipo.ROJA) {
                rojas++;
            }
        }
        
        // Roja directa = suspensión automática
        if (rojas > 0) {
            return true;
        }
        
        // Acumulación de amarillas
        return amarillas >= AMARILLAS_PARA_SUSPENSION;
    }
    
    public int calcularPuntosFairPlay(String equipoId) throws SQLException {
        List<Tarjeta> tarjetas = tarjetaRepo.buscarPorEquipoId(equipoId);
        
        int puntos = 0;
        for (Tarjeta tarjeta : tarjetas) {
            if (tarjeta.obtenerTipo() == Tarjeta.Tipo.AMARILLA) {
                puntos -= 1; // -1 punto por tarjeta amarilla
            } else if (tarjeta.obtenerTipo() == Tarjeta.Tipo.ROJA) {
                puntos -= 3; // -3 puntos por tarjeta roja
            }
        }
        
        return puntos;
    }
    
    public int getTotalAmarillas(String jugadorId) throws SQLException {
        List<Tarjeta> tarjetas = tarjetaRepo.buscarPorJugadorId(jugadorId);
        return (int) tarjetas.stream()
            .filter(t -> t.obtenerTipo() == Tarjeta.Tipo.AMARILLA)
            .count();
    }
    
    public int getTotalRojas(String jugadorId) throws SQLException {
        List<Tarjeta> tarjetas = tarjetaRepo.buscarPorJugadorId(jugadorId);
        return (int) tarjetas.stream()
            .filter(t -> t.obtenerTipo() == Tarjeta.Tipo.ROJA)
            .count();
    }
}