package Controlador.Servicio;


import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import Modelo.Equipo;
import Modelo.Partido;
import Persistencia.RepositorioEquipo;
import Persistencia.RepositorioPartido;

public class ServicioTablaPosiciones {
    private final RepositorioEquipo repositorioEquipo;
    private final RepositorioPartido repositorioPartido;
    
    public ServicioTablaPosiciones(RepositorioEquipo repositorioEquipo, RepositorioPartido repositorioPartido) {
        this.repositorioEquipo = repositorioEquipo;
        this.repositorioPartido = repositorioPartido;
    }
    
    public List<PosicionEquipo> generarTabla() throws SQLException {
        List<Equipo> equipos = repositorioEquipo.listarTodos();
        List<Partido> partidos = repositorioPartido.listarTodos();
        
        Map<String, PosicionEquipo> tabla = new LinkedHashMap<>();
        
        // Inicializar todos los equipos con estadísticas en cero
        for (Equipo equipo : equipos) {
            tabla.put(equipo.obtenerId(), new PosicionEquipo(equipo));
        }
        
        // Procesar solo partidos finalizados
        for (Partido partido : partidos) {
            if (!partido.estaFinalizado()) {
                continue;
            }
            
            String id1 = partido.obtenerEquipo1Id();
            String id2 = partido.obtenerEquipo2Id();
            int marcador1 = partido.obtenerMarcadorE1();
            int marcador2 = partido.obtenerMarcadorE2();
            
            // Actualizar estadísticas del equipo 1
            if (tabla.containsKey(id1)) {
                tabla.get(id1).agregarPartido(marcador1, marcador2);
            }
            
            // Actualizar estadísticas del equipo 2
            if (tabla.containsKey(id2)) {
                tabla.get(id2).agregarPartido(marcador2, marcador1);
            }
        }
        
        // Convertir a lista y ordenar por puntos (descendente)
        List<PosicionEquipo> resultado = new ArrayList<>(tabla.values());
        resultado.sort(Comparator
            .comparingInt(PosicionEquipo::obtenerPuntos).reversed()
            .thenComparing(Comparator.comparingInt(PosicionEquipo::obtenerDiferenciaGoles).reversed())
            .thenComparing(Comparator.comparingInt(PosicionEquipo::obtenerGolesAFavor).reversed())
        );
        
        return resultado;
    }
}