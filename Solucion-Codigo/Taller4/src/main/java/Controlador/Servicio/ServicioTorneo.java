package Controlador.Servicio;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import Modelo.Equipo;
import Modelo.EstadoTorneo;
import Modelo.Fase;
import Modelo.Partido;
import Modelo.TorneoEliminacion;
import Persistencia.RepositorioEquipo;
import Persistencia.RepositorioPartido;
import Persistencia.RepositorioTorneo;

/**
 * Servicio que contiene toda la lógica de negocio de los torneos.
 * Gestiona la creación, avance de fases y declaración de ganadores.
 */
public class ServicioTorneo {

    private final RepositorioTorneo repositorioTorneo;
    private final RepositorioPartido repositorioPartido;
    private final RepositorioEquipo repositorioEquipo;

    public ServicioTorneo(RepositorioTorneo repositorioTorneo,
                          RepositorioPartido repositorioPartido,
                          RepositorioEquipo repositorioEquipo) {
        this.repositorioTorneo = repositorioTorneo;
        this.repositorioPartido = repositorioPartido;
        this.repositorioEquipo = repositorioEquipo;
    }

    /**
     * Crea un nuevo torneo de eliminación directa y genera la primera fase.
     */
    public TorneoEliminacion crearTorneo(String id, String nombre, int cantidadFases, String[] equiposIds) throws SQLException {
        if (repositorioTorneo.existeTorneo(id)) {
            throw new IllegalArgumentException("Ya existe un torneo con ese ID.");
        }

        // Validar que todos los equipos existan
        for (String equipoId : equiposIds) {
            if (!repositorioEquipo.existe(equipoId)) {
                throw new IllegalArgumentException("No existe el equipo con ID: " + equipoId);
            }
        }

        TorneoEliminacion torneo = new TorneoEliminacion(id, nombre, cantidadFases, equiposIds);
        repositorioTorneo.guardarTorneo(torneo);

        // Generar automáticamente la primera fase
        generarPrimeraFase(torneo);

        return torneo;
    }

    /**
     * Genera la primera fase del torneo con los emparejamientos aleatorios.
     */
    private void generarPrimeraFase(TorneoEliminacion torneo) throws SQLException {
        String[] equiposIds = torneo.obtenerEquiposIds();
        int numPartidos = equiposIds.length / 2;
        String nombreFase = obtenerNombreFase(torneo.obtenerCantidadFases(), 1);
        String faseId = torneo.obtenerId() + "_F1";

        Fase fase = new Fase(faseId, torneo.obtenerId(), 1, nombreFase);
        String[] partidosIds = new String[numPartidos];

        // Crear partidos de la primera fase (emparejamientos secuenciales)
        for (int i = 0; i < numPartidos; i++) {
            String partidoId = torneo.obtenerId() + "_F1_P" + (i + 1);
            String equipo1Id = equiposIds[i * 2];
            String equipo2Id = equiposIds[i * 2 + 1];

            Partido partido = new Partido(
                partidoId, equipo1Id, equipo2Id,
                LocalDate.now(), "Sede del torneo", "Por definir"
            );
            repositorioPartido.guardar(partido);
            partidosIds[i] = partidoId;
        }

        fase.establecerPartidosIds(partidosIds);
        repositorioTorneo.guardarFase(fase);

        // Actualizar el torneo con la referencia a la fase
        torneo.establecerFasesIds(new String[]{faseId});
        repositorioTorneo.actualizarTorneo(torneo);
    }

    /**
     * Avanza el torneo a la siguiente fase si la fase actual está completa.
     * @return true si se avanzó de fase, false si aún faltan partidos
     */
    public boolean avanzarFase(String torneoId) throws SQLException {
        TorneoEliminacion torneo = repositorioTorneo.buscarTorneoPorId(torneoId);
        if (torneo == null) {
            throw new IllegalArgumentException("No existe el torneo.");
        }
        if (torneo.estaFinalizado()) {
            throw new IllegalStateException("El torneo ya está finalizado.");
        }

        List<Fase> fases = repositorioTorneo.buscarFasesPorTorneoId(torneoId);
        Fase faseActual = obtenerFaseActual(fases);

        if (faseActual == null) {
            throw new IllegalStateException("No se encontró la fase actual del torneo.");
        }

        // Verificar si todos los partidos de la fase actual están finalizados
        if (!faseEstaCompleta(faseActual)) {
            return false;
        }

        // Si es la última fase, declarar ganador
        if (faseActual.obtenerNumeroFase() == torneo.obtenerCantidadFases()) {
            declararGanador(torneo, faseActual);
            return true;
        }

        // Generar la siguiente fase
        generarSiguienteFase(torneo, faseActual, fases.size() + 1);
        return true;
    }

    /**
     * Genera la siguiente fase del torneo usando los ganadores de la fase anterior.
     */
    private void generarSiguienteFase(TorneoEliminacion torneo, Fase faseAnterior, int numeroNuevaFase) throws SQLException {
        String[] ganadores = obtenerGanadoresFase(faseAnterior);
        int numPartidos = ganadores.length / 2;
        String nombreFase = obtenerNombreFase(torneo.obtenerCantidadFases(), numeroNuevaFase);
        String faseId = torneo.obtenerId() + "_F" + numeroNuevaFase;

        Fase nuevaFase = new Fase(faseId, torneo.obtenerId(), numeroNuevaFase, nombreFase);
        String[] partidosIds = new String[numPartidos];

        for (int i = 0; i < numPartidos; i++) {
            String partidoId = torneo.obtenerId() + "_F" + numeroNuevaFase + "_P" + (i + 1);
            String equipo1Id = ganadores[i * 2];
            String equipo2Id = ganadores[i * 2 + 1];

            Partido partido = new Partido(
                partidoId, equipo1Id, equipo2Id,
                LocalDate.now(), "Sede del torneo", "Por definir"
            );
            repositorioPartido.guardar(partido);
            partidosIds[i] = partidoId;
        }

        nuevaFase.establecerPartidosIds(partidosIds);
        repositorioTorneo.guardarFase(nuevaFase);

        // Actualizar lista de fases del torneo
        List<String> fasesIds = new ArrayList<>(Arrays.asList(torneo.obtenerFasesIds()));
        fasesIds.add(faseId);
        torneo.establecerFasesIds(fasesIds.toArray(new String[0]));
        repositorioTorneo.actualizarTorneo(torneo);
    }

    /**
     * Obtiene los ganadores de una fase (los equipos que ganaron sus partidos).
     */
    private String[] obtenerGanadoresFase(Fase fase) throws SQLException {
        String[] partidosIds = fase.obtenerPartidosIds();
        List<String> ganadores = new ArrayList<>();

        for (String partidoId : partidosIds) {
            Partido partido = repositorioPartido.buscarPorId(partidoId);
            if (partido == null || !partido.estaFinalizado()) {
                throw new IllegalStateException("El partido " + partidoId + " no está finalizado.");
            }

            String ganadorId;
            if (partido.obtenerMarcadorE1() > partido.obtenerMarcadorE2()) {
                ganadorId = partido.obtenerEquipo1Id();
            } else if (partido.obtenerMarcadorE2() > partido.obtenerMarcadorE1()) {
                ganadorId = partido.obtenerEquipo2Id();
            } else {
                // Empate: se define por el primer equipo (podría mejorarse con penales)
                ganadorId = partido.obtenerEquipo1Id();
            }
            ganadores.add(ganadorId);
        }

        return ganadores.toArray(new String[0]);
    }

    /**
     * Declara el ganador del torneo basado en el partido de la última fase.
     */
    private void declararGanador(TorneoEliminacion torneo, Fase faseFinal) throws SQLException {
        String[] ganadores = obtenerGanadoresFase(faseFinal);
        if (ganadores.length != 1) {
            throw new IllegalStateException("La fase final debe tener exactamente 1 ganador.");
        }

        torneo.establecerGanadorId(ganadores[0]);
        torneo.establecerEstado(EstadoTorneo.FINALIZADO);
        repositorioTorneo.actualizarTorneo(torneo);
    }

    /**
     * Obtiene la fase actual del torneo (la última creada que no está completa).
     */
    public Fase obtenerFaseActual(List<Fase> fases) {
        if (fases.isEmpty()) return null;
        // La fase actual es la última creada
        return fases.get(fases.size() - 1);
    }

    /**
     * Verifica si todos los partidos de una fase están finalizados.
     */
    public boolean faseEstaCompleta(Fase fase) throws SQLException {
        for (String partidoId : fase.obtenerPartidosIds()) {
            Partido partido = repositorioPartido.buscarPorId(partidoId);
            if (partido == null || !partido.estaFinalizado()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Genera el nombre de una fase según su número y el total de fases.
     */
    public String obtenerNombreFase(int totalFases, int numeroFase) {
        int faseDesdeFinal = totalFases - numeroFase + 1;
        return switch (faseDesdeFinal) {
            case 1 -> "Final";
            case 2 -> "Semifinal";
            case 3 -> "Cuartos de Final";
            case 4 -> "Octavos de Final";
            case 5 -> "Dieciseisavos de Final";
            default -> "Fase " + numeroFase;
        };
    }

    /**
     * Obtiene el resumen completo del torneo con sus fases.
     */
    public String obtenerResumenTorneo(String torneoId) throws SQLException {
        TorneoEliminacion torneo = repositorioTorneo.buscarTorneoPorId(torneoId);
        if (torneo == null) return "Torneo no encontrado.";

        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(torneo.obtenerNombre()).append(" ===\n");
        sb.append("Estado: ").append(torneo.obtenerEstado()).append("\n");
        sb.append("Fases: ").append(torneo.obtenerCantidadFases()).append("\n");

        if (torneo.tieneGanador()) {
            Equipo ganador = repositorioEquipo.buscarPorId(torneo.obtenerGanadorId());
            sb.append("🏆 GANADOR: ").append(ganador != null ? ganador.obtenerNombre() : torneo.obtenerGanadorId()).append("\n");
        }

        sb.append("\n--- Fases ---\n");
        List<Fase> fases = repositorioTorneo.buscarFasesPorTorneoId(torneoId);
        for (Fase fase : fases) {
            sb.append("\n[").append(fase.obtenerNombre()).append("]\n");
            for (String partidoId : fase.obtenerPartidosIds()) {
                Partido partido = repositorioPartido.buscarPorId(partidoId);
                if (partido != null) {
                    Equipo eq1 = repositorioEquipo.buscarPorId(partido.obtenerEquipo1Id());
                    Equipo eq2 = repositorioEquipo.buscarPorId(partido.obtenerEquipo2Id());
                    String n1 = eq1 != null ? eq1.obtenerNombre() : partido.obtenerEquipo1Id();
                    String n2 = eq2 != null ? eq2.obtenerNombre() : partido.obtenerEquipo2Id();
                    sb.append("  • ").append(partido.obtenerResumen(n1, n2)).append("\n");
                }
            }
        }

        return sb.toString();
    }

    public List<TorneoEliminacion> listarTorneos() throws SQLException {
        return repositorioTorneo.listarTorneos();
    }

    public TorneoEliminacion obtenerTorneo(String id) throws SQLException {
        return repositorioTorneo.buscarTorneoPorId(id);
    }
}