package Vista;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import Controlador.ControladorEquipo;
import Controlador.ControladorJugador;
import Controlador.ControladorPartido;
import Controlador.ControladorTorneo;
import Controlador.Servicio.PosicionEquipo;
import Controlador.Servicio.ServicioTablaPosiciones;
import Modelo.Equipo;
import Modelo.Jugador;
import Modelo.Partido;
import Modelo.TorneoEliminacion;
import Persistencia.ConexionSQLite;
import Persistencia.RepositorioEquipo;
import Persistencia.RepositorioJugador;
import Persistencia.RepositorioPartido;
import Persistencia.RepositorioSQLiteEquipo;
import Persistencia.RepositorioSQLiteJugador;
import Persistencia.RepositorioSQLitePartido;
import Persistencia.RepositorioSQLiteTorneo;
import Persistencia.RepositorioTorneo;

/**
 * Vista principal del sistema. Solo se encarga de:
 * - Mostrar información al usuario
 * - Recibir entradas del usuario
 * - Delegar toda la lógica a los controladores y servicios
 *
 * @author Bryan Tacuri
 */
public class MenuPrincipal {

    private final RepositorioEquipo repositorioEquipo;
    private final RepositorioJugador repositorioJugador;
    private final RepositorioPartido repositorioPartido;
    private final RepositorioTorneo repositorioTorneo;

    private final ControladorEquipo controladorEquipo;
    private final ControladorJugador controladorJugador;
    private final ControladorPartido controladorPartido;
    private final ControladorTorneo controladorTorneo;

    private final ServicioTablaPosiciones servicioTablaPosiciones;

    private final Scanner scanner;

    public MenuPrincipal() {
        // 1. Inicializar repositorios (DIP - Inyección de dependencias)
        this.repositorioEquipo = new RepositorioSQLiteEquipo();
        this.repositorioJugador = new RepositorioSQLiteJugador();
        this.repositorioPartido = new RepositorioSQLitePartido();
        this.repositorioTorneo = new RepositorioSQLiteTorneo();

        // 2. Inicializar controladores
        this.controladorEquipo = new ControladorEquipo(repositorioEquipo);
        this.controladorJugador = new ControladorJugador(repositorioJugador, repositorioEquipo);
        this.controladorPartido = new ControladorPartido(repositorioPartido, repositorioEquipo);
        this.controladorTorneo = new ControladorTorneo(repositorioTorneo, repositorioPartido, repositorioEquipo);

        // 3. Inicializar servicios de lógica de negocio
        this.servicioTablaPosiciones = new ServicioTablaPosiciones(repositorioEquipo, repositorioPartido);

        this.scanner = new Scanner(System.in);

        // 4. Inicializar base de datos
        try {
            ConexionSQLite.initializeDatabase();
        } catch (SQLException ex) {
            System.err.println("Error inicializando la base de datos: " + ex.getMessage());
            System.exit(1);
        }
    }

    public void ejecutar() {
        while (true) {
            mostrarMenuPrincipal();
            String opcion = scanner.nextLine().trim();
            try {
                switch (opcion) {
                    case "1" -> gestionarEquipos();
                    case "2" -> gestionarJugadores();
                    case "3" -> programarPartido();
                    case "4" -> registrarResultado();
                    case "5" -> consultasEspeciales();
                    case "6" -> gestionarTorneos();
                    case "0" -> {
                        System.out.println("Saliendo del sistema...");
                        return;
                    }
                    default -> System.out.println("Opción inválida, intente nuevamente.");
                }
            } catch (SQLException ex) {
                System.err.println("Error de base de datos: " + ex.getMessage());
            } catch (IllegalArgumentException ex) {
                System.err.println("Error de validación: " + ex.getMessage());
            } catch (IllegalStateException ex) {
                System.err.println("Error de estado: " + ex.getMessage());
            } catch (Exception ex) {
                System.err.println("Error inesperado: " + ex.getMessage());
            }
        }
    }

    private void mostrarMenuPrincipal() {
        System.out.println("\n=== Menú Principal ===");
        System.out.println("1. Gestión de Equipos");
        System.out.println("2. Gestión de Jugadores");
        System.out.println("3. Programación de Eventos");
        System.out.println("4. Registro de Resultados");
        System.out.println("5. Consultas Especializadas");
        System.out.println("6. Gestión de Torneos");
        System.out.println("0. Salir");
        System.out.print("Seleccione una opción: ");
    }

    // ============================================
    // GESTIÓN DE EQUIPOS
    // ============================================
    private void gestionarEquipos() throws SQLException {
        System.out.println("\n--- Gestión de Equipos ---");
        System.out.print("ID equipo: ");
        String id = scanner.nextLine().trim();
        System.out.print("Nombre equipo: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("Director técnico: ");
        String dt = scanner.nextLine().trim();

        Equipo equipo = controladorEquipo.crearEquipo(id, nombre, dt);
        System.out.println("✓ Equipo creado: " + equipo.obtenerNombre());
    }

    // ============================================
    // GESTIÓN DE JUGADORES
    // ============================================
    private void gestionarJugadores() throws SQLException {
        System.out.println("\n--- Gestión de Jugadores ---");
        System.out.print("ID jugador (cédula): ");
        String id = scanner.nextLine().trim();
        System.out.print("Nombre jugador: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("Número de camiseta: ");
        int numero = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Posición: ");
        String posicion = scanner.nextLine().trim();
        System.out.print("ID equipo: ");
        String equipoId = scanner.nextLine().trim();

        Jugador jugador = controladorJugador.registrarJugador(numero, posicion, id, nombre, equipoId);
        System.out.println("✓ Jugador registrado: " + jugador.obtenerNombre());
    }

    // ============================================
    // PROGRAMACIÓN DE PARTIDOS
    // ============================================
    private void programarPartido() throws SQLException {
        System.out.println("\n--- Programación de Eventos ---");
        System.out.print("ID partido: ");
        String id = scanner.nextLine().trim();
        System.out.print("ID equipo 1: ");
        String eq1 = scanner.nextLine().trim();
        System.out.print("ID equipo 2: ");
        String eq2 = scanner.nextLine().trim();
        System.out.print("Fecha (AAAA-MM-DD): ");
        LocalDate fecha = LocalDate.parse(scanner.nextLine().trim());
        System.out.print("Sede: ");
        String sede = scanner.nextLine().trim();
        System.out.print("Árbitro: ");
        String arbitro = scanner.nextLine().trim();

        Partido partido = controladorPartido.crearPartido(id, eq1, eq2, fecha, sede, arbitro);
        System.out.println("✓ Partido programado: " + partido);
    }

    // ============================================
    // REGISTRO DE RESULTADOS
    // ============================================
    private void registrarResultado() throws SQLException {
        System.out.println("\n--- Registro de Resultados ---");
        System.out.print("ID partido: ");
        String partidoId = scanner.nextLine().trim();
        System.out.print("Marcador equipo 1: ");
        int m1 = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Marcador equipo 2: ");
        int m2 = Integer.parseInt(scanner.nextLine().trim());

        controladorPartido.registrarResultado(partidoId, m1, m2);
        System.out.println("✓ Resultado registrado con éxito.");
    }

    // ============================================
    // CONSULTAS ESPECIALIZADAS
    // ============================================
    private void consultasEspeciales() throws SQLException {
        System.out.println("\n--- Consultas Especializadas ---");
        System.out.println("1. Listar jugadores de un equipo");
        System.out.println("2. Mostrar historial de partidos de un equipo");
        System.out.println("3. Generar tabla de posiciones");
        System.out.print("Seleccione una opción: ");
        String opcion = scanner.nextLine().trim();

        switch (opcion) {
            case "1" -> listarJugadoresEquipo();
            case "2" -> mostrarHistorialEquipo();
            case "3" -> generarTablaPosiciones();
            default -> System.out.println("Opción inválida.");
        }
    }

    private void listarJugadoresEquipo() throws SQLException {
        System.out.print("ID equipo: ");
        String equipoId = scanner.nextLine().trim();

        List<Jugador> jugadores = controladorJugador.listarJugadoresEquipo(equipoId);
        if (jugadores.isEmpty()) {
            System.out.println("No se encontraron jugadores para ese equipo.");
            return;
        }

        System.out.println("\nJugadores del equipo " + equipoId + ":");
        System.out.printf("%-15s %-20s %-8s %-15s%n", "ID", "Nombre", "Camisa", "Posición");
        System.out.println("--------------------------------------------------------------");
        for (Jugador j : jugadores) {
            System.out.printf("%-15s %-20s %-8d %-15s%n",
                    j.obtenerId(), j.obtenerNombre(), j.obtenerNumero(), j.obtenerPosicion());
        }
    }

    private void mostrarHistorialEquipo() throws SQLException {
        System.out.print("ID equipo: ");
        String equipoId = scanner.nextLine().trim();

        List<Partido> partidos = controladorPartido.listarPartidosEquipo(equipoId);
        if (partidos.isEmpty()) {
            System.out.println("No se encontraron partidos para ese equipo.");
            return;
        }

        System.out.println("\nHistorial de partidos para el equipo " + equipoId + ":");
        for (Partido p : partidos) {
            Equipo eq1 = controladorEquipo.obtenerEquipo(p.obtenerEquipo1Id());
            Equipo eq2 = controladorEquipo.obtenerEquipo(p.obtenerEquipo2Id());
            String nombre1 = (eq1 != null) ? eq1.obtenerNombre() : p.obtenerEquipo1Id();
            String nombre2 = (eq2 != null) ? eq2.obtenerNombre() : p.obtenerEquipo2Id();
            System.out.println("- " + p.obtenerResumen(nombre1, nombre2));
        }
    }

    /**
     * Genera la tabla de posiciones delegando la lógica al servicio.
     * La vista SOLO se encarga de mostrar los datos, no de calcularlos (SRP).
     */
    private void generarTablaPosiciones() throws SQLException {
        List<PosicionEquipo> tabla = servicioTablaPosiciones.generarTabla();

        if (tabla.isEmpty()) {
            System.out.println("No hay equipos registrados.");
            return;
        }

        System.out.println("\n=== Tabla de Posiciones ===");
        System.out.printf("%-20s %-5s %-5s %-5s %-5s %-5s %-5s%n",
                "Equipo", "Pj", "G", "E", "P", "Pts", "DG");
        System.out.println("----------------------------------------------------------------");

        for (PosicionEquipo pos : tabla) {
            System.out.printf("%-20s %-5d %-5d %-5d %-5d %-5d %-5d%n",
                    pos.obtenerEquipo().obtenerNombre(),
                    pos.obtenerPartidosJugados(),
                    pos.obtenerGanados(),
                    pos.obtenerEmpatados(),
                    pos.obtenerPerdidos(),
                    pos.obtenerPuntos(),
                    pos.obtenerDiferenciaGoles());
        }
    }

    // ============================================
    // GESTIÓN DE TORNEOS (Eliminación directa)
    // ============================================
    private void gestionarTorneos() throws SQLException {
        System.out.println("\n--- Gestión de Torneos ---");
        System.out.println("1. Crear torneo de eliminación directa");
        System.out.println("2. Ver estado de un torneo");
        System.out.println("3. Avanzar fase del torneo");
        System.out.println("4. Listar torneos");
        System.out.print("Seleccione una opción: ");
        String opcion = scanner.nextLine().trim();

        switch (opcion) {
            case "1" -> crearTorneo();
            case "2" -> verEstadoTorneo();
            case "3" -> avanzarFaseTorneo();
            case "4" -> listarTorneos();
            default -> System.out.println("Opción inválida.");
        }
    }

    private void crearTorneo() throws SQLException {
        System.out.println("\n--- Crear Torneo de Eliminación Directa ---");
        System.out.print("ID torneo: ");
        String id = scanner.nextLine().trim();
        System.out.print("Nombre torneo: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("Cantidad de fases (1=Final, 2=Semifinales, 3=Cuartos, 4=Octavos, etc): ");
        int fases = Integer.parseInt(scanner.nextLine().trim());

        int numEquipos = (int) Math.pow(2, fases);
        System.out.println("Se requieren exactamente " + numEquipos + " equipos.");
        System.out.println("Ingrese los IDs de los equipos participantes:");

        String[] equiposIds = new String[numEquipos];
        for (int i = 0; i < numEquipos; i++) {
            System.out.print("  Equipo " + (i + 1) + " (ID): ");
            equiposIds[i] = scanner.nextLine().trim();
        }

        TorneoEliminacion torneo = controladorTorneo.crearTorneo(id, nombre, fases, equiposIds);
        System.out.println("\n✓ Torneo creado: " + torneo.obtenerNombre());
        System.out.println("Primera fase generada: " +
                controladorTorneo.obtenerNombreFase(fases, 1));
        System.out.println("Partidos creados automáticamente. Registre los resultados en la opción 4.");
    }

    private void verEstadoTorneo() throws SQLException {
        System.out.print("ID torneo: ");
        String id = scanner.nextLine().trim();
        String resumen = controladorTorneo.obtenerResumenTorneo(id);
        System.out.println("\n" + resumen);
    }

    private void avanzarFaseTorneo() throws SQLException {
        System.out.print("ID torneo: ");
        String id = scanner.nextLine().trim();

        boolean avanzo = controladorTorneo.avanzarFase(id);
        if (avanzo) {
            System.out.println("✓ Fase avanzó correctamente.");
            System.out.println("\n" + controladorTorneo.obtenerResumenTorneo(id));
        } else {
            System.out.println("⚠ Aún faltan partidos por finalizar en la fase actual.");
            System.out.println("Registre los resultados pendientes en la opción 4.");
        }
    }

    private void listarTorneos() throws SQLException {
        List<TorneoEliminacion> torneos = controladorTorneo.listarTorneos();
        if (torneos.isEmpty()) {
            System.out.println("No hay torneos registrados.");
            return;
        }

        System.out.println("\n=== Torneos Registrados ===");
        System.out.printf("%-10s %-25s %-8s %-12s %-15s%n",
                "ID", "Nombre", "Fases", "Estado", "Ganador");
        System.out.println("---------------------------------------------------------------------");

        for (TorneoEliminacion t : torneos) {
            String ganador = "—";
            if (t.tieneGanador()) {
                Equipo eqGanador = controladorEquipo.obtenerEquipo(t.obtenerGanadorId());
                ganador = (eqGanador != null) ? eqGanador.obtenerNombre() : t.obtenerGanadorId();
            }
            System.out.printf("%-10s %-25s %-8d %-12s %-15s%n",
                    t.obtenerId(),
                    t.obtenerNombre(),
                    t.obtenerCantidadFases(),
                    t.obtenerEstado(),
                    ganador);
        }
    }
}