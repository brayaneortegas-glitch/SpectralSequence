package MVC.controlador;

import MVC.modelo.entidades.Arghon;
import MVC.modelo.entidades.Enemigo;
import MVC.modelo.entidades.Jugador;
import MVC.modelo.entidades.Proyectil;
import MVC.modelo.entidades.Espectro;
import MVC.modelo.mundo.GestorColisiones;
import MVC.modelo.mundo.Impacto;
import MVC.modelo.mundo.Nivel;
import MVC.modelo.objetos.ObjetoRecogible;
import MVC.modelo.partida.GestorPartidas;
import MVC.modelo.partida.Partida;
import MVC.modelo.partida.RegistroPartida;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

/** Coordina el nivel, las entradas del jugador y el resultado de la partida. */
public class ControladorJuego {
    /** Datos de vidas, tiempo y puntuación de la sesión actual. */
    private final Partida partida;
    /** Encargado de leer y guardar los resultados de las partidas. */
    private final GestorPartidas gestor;
    /** Registro final conservado para evitar duplicar la partida. */
    private RegistroPartida resultadoGuardado;
    /** Escenario y entidades que se actualizan en cada paso. */
    private final Nivel nivel = new Nivel();
    /** Detecta contactos del jugador, el escenario y los proyectiles. */
    private final GestorColisiones colisiones = new GestorColisiones();
    /** Tiempo acumulado que aún no completa un segundo de juego. */
    private double fraccionSegundo;
    /** Orientación horizontal del personaje. */
    private int direccion;
    /** Gestor que reproduce los sonidos de la partida. */
    private GestorAudio audio;
    /** Acciones pendientes que el hilo del juego recibe de los controles. */
    private final ConcurrentLinkedQueue<Runnable> ordenes = new ConcurrentLinkedQueue<>();
    /** Puntos reservados para la victoria, identificados por evento. */
    private final Map<String, Integer> recompensasFinales = new LinkedHashMap<>();

    /**
     * Asocia el gestor que reproducirá la música y los efectos de esta partida.
     *
     * @param audio gestor de música y efectos de la sesión
     */
    public void establecerAudio(GestorAudio audio) {
        if (audio != null) this.audio = audio;
    }

    /** Selecciona la pista del nivel, la del jefe o el silencio al finalizar. */
    private void actualizarMusica() {
        if (audio == null) return;
        Arghon jefe = nivel.obtenerArghon();
        boolean combate = jefe != null && jefe.estaEnCombate() && !jefe.estaDerrotado()
                && !partida.estaTerminada();
        if (combate) {
            audio.musica("arghon.mp3");
        } else if (partida.estaTerminada()) {
            audio.musica(null);
        } else {
            audio.musica("partida.mp3");
        }
    }

    /**
     * Asocia la partida con su gestor de resultados.
     *
     * @param partida sesión que se desea controlar
     * @param gestor gestor que conserva los resultados
     */
    public ControladorJuego(Partida partida, GestorPartidas gestor) {
        this.partida = partida;
        this.gestor = gestor;
    }

    /**
     * Carga el historial y prepara el nivel para una partida.
     *
     * @throws IOException si falla el acceso al historial
     */
    public void iniciar() throws IOException {
        gestor.cargar();
        nivel.cargar();
    }

    /**
     * Devuelve el nivel que se está jugando.
     *
     * @return nivel
     */
    public Nivel obtenerNivel() {
        return nivel;
    }

    /**
     * Devuelve la sesión de juego actual.
     *
     * @return partida
     */
    public Partida obtenerPartida() {
        return partida;
    }

    /**
     * Guarda la dirección horizontal que se aplicará en la siguiente actualización.
     *
     * @param direccion menos uno para izquierda, cero para detenerse y uno para derecha
     */
    public void mover(int direccion) {
        this.direccion = direccion;
    }

    /** Cambia el estado de pausa y avisa al gestor de sonido. */
    public void alternarPausa() {
        if (!partida.estaTerminada()) {
            partida.establecerPausada(!partida.estaPausada());
            if (audio != null) audio.pausar(partida.estaPausada());
        }
    }

    /** Solicita un salto mientras la partida está activa. */
    public void saltar() {
        if (!partida.estaPausada() && !partida.estaTerminada()) nivel.obtenerJugador().saltar();
    }

    /** Agrega al nivel la bala que produce el jugador si puede disparar. */
    public void disparar() {
        if (!partida.estaPausada() && !partida.estaTerminada()) {
            Proyectil bala = nivel.obtenerJugador().disparar();
            if (bala != null) {
                nivel.agregarProyectil(bala);
                if (audio != null) audio.efecto("disparo.mp3");
            }
        }
    }

    /** Solicita el poder del jugador si la partida sigue en curso. */
    public void activarPoder() {
        if (!partida.estaPausada() && !partida.estaTerminada()) nivel.obtenerJugador().activarPoder();
    }

    /**
     * Deja una acción en la cola que procesa el hilo de lógica.
     *
     * @param orden acción que se ejecutará en el hilo del juego
     */
    public void enviarOrden(Runnable orden) {
        ordenes.add(orden);
    }

    /**
     * Aplica las órdenes pendientes y divide el tiempo en pasos cortos para actualizar el nivel.
     *
     * @param segundosTranscurridos tiempo transcurrido, en segundos
     * @throws IOException si falla el acceso al historial
     */
    public void actualizar(double segundosTranscurridos) throws IOException {
        boolean estabaPausada = partida.estaPausada();
        Runnable orden;
        while ((orden = ordenes.poll()) != null) {
            orden.run();
        }
        if (estabaPausada) return;
        if (segundosTranscurridos <= 0 || !Double.isFinite(segundosTranscurridos) || partida.estaPausada() || partida.estaTerminada()) return;
        fraccionSegundo += segundosTranscurridos;
        while (fraccionSegundo >= 1) {
            partida.contarSegundo();
            fraccionSegundo--;
        }
        while (segundosTranscurridos > 0 && !partida.estaTerminada()) {
            double paso = Math.min(segundosTranscurridos, 0.02);
            actualizarNivel(paso);
            segundosTranscurridos -= paso;
        }
    }

    /**
     * Mueve al jugador, actualiza enemigos y aplica las consecuencias de las colisiones.
     *
     * @param paso tiempo transcurrido, en segundos
     * @throws IOException si falla el acceso al historial
     */
    private void actualizarNivel(double paso) throws IOException {
        Jugador jugador = nivel.obtenerJugador();
        int saludAnterior = jugador.obtenerSalud();
        List<Espectro> pendientes = new ArrayList<>();
        for (Enemigo enemigo : nivel.obtenerEnemigos()) {
            if (enemigo instanceof Espectro espectro && espectro.obtenerEstado() == Espectro.Estado.PENDIENTE) {
                pendientes.add(espectro);
            }
        }
        jugador.mover(direccion, paso);
        jugador.ajustarHorizontal(Math.max(0, Math.min(jugador.obtenerX(), nivel.obtenerAncho() - jugador.obtenerAncho())));
        Arghon jefe = nivel.obtenerArghon();
        if (jefe != null && nivel.jugadorEstaEnArenaArghon()) jefe.iniciarCombate();
        nivel.actualizar(paso);
        for (Espectro espectro : pendientes) {
            if (audio != null && espectro.obtenerEstado() == Espectro.Estado.RENACIDO) audio.efecto("gritoEspectro.mp3");
        }
        colisiones.validarMundo(nivel);
        for (Impacto impacto : colisiones.detectarImpactos(nivel)) {
            Proyectil bala = impacto.obtenerProyectil();
            if (bala.impactar(impacto.obtenerObjetivo()) && bala.obtenerOrigen() == Proyectil.Origen.JUGADOR) {
                jugador.registrarImpactoValido();
                if (impacto.obtenerObjetivo() instanceof Arghon arghon && arghon.estaDerrotado()) {
                    agregarRecompensaFinal("arghon", 1000);
                }
                if (impacto.obtenerObjetivo() instanceof Espectro enemigo && !enemigo.estaVivo()) {
                    partida.agregarPuntos("spectrum-" + enemigo.obtenerIdentificador() + "-" + enemigo.obtenerEstado(), 100);
                }
            }
        }
        nivel.eliminarProyectilesInactivos();
        if (colisiones.tocaPinchos(nivel)) jugador.morirPorPinchos();
        if (audio != null && jugador.obtenerSalud() < saludAnterior) audio.efecto("daño_ian.mp3");
        if (jugador.estaMuerto()) {
            partida.registrarMuerte();
            if (partida.hayReaparicionPendiente()) {
                nivel.reiniciarPuntoControl(partida.obtenerPuntoControlActual());
                partida.confirmarReaparicion();
                actualizarMusica();
            } else {
                if (audio != null) audio.efecto("derrota.mp3");
                actualizarMusica();
                finalizarPartida();
            }
            return;
        }
        actualizarMusica();
        partida.activarPuntoControl(colisiones.detectarPuntoControl(nivel));
        for (ObjetoRecogible objeto : colisiones.detectarObjetos(nivel)) {
            if (objeto.obtenerTipo() == ObjetoRecogible.Tipo.VIDA && partida.recuperarVida()) {
                objeto.marcarRecogido();
            } else if (nivel.recogerExodo(objeto)) {
                objeto.marcarRecogido();
                for (String evento : recompensasFinales.keySet()) {
                    partida.agregarPuntos(evento, recompensasFinales.get(evento));
                }
                partida.registrarVictoria();
                actualizarMusica();
                finalizarPartida();
                return;
            }
        }
    }

    /**
     * Reserva los puntos de un evento para cuando el jugador recoja el Éxodo.
     *
     * @param evento identificador de la recompensa
     * @param puntos puntos que se añaden por el evento
     */
    public void agregarRecompensaFinal(String evento, int puntos) {
        if (evento != null && !evento.isBlank() && puntos > 0) {
            recompensasFinales.putIfAbsent(evento, puntos);
        }
    }

    /**
     * Guarda el resultado una sola vez y permite reintentar si falla la escritura.
     *
     * @return resultado guardado
     * @throws IOException si falla el acceso al historial
     */
    public RegistroPartida finalizarPartida() throws IOException {
        if (resultadoGuardado == null) {
            RegistroPartida resultado = partida.crearRegistro();
            gestor.guardar(resultado);
            resultadoGuardado = resultado;
        }
        return resultadoGuardado;
    }

    /**
     * Devuelve hasta tres victorias ordenadas por puntos y, en caso de empate, por menor tiempo.
     *
     * @return hasta tres victorias ordenadas por puntos y, en caso de empate, por menor tiempo
     * @throws IOException si falla el acceso al historial
     */
    public List<RegistroPartida> obtenerTresMejores() throws IOException {
        gestor.cargar();
        return gestor.obtenerTresMejores();
    }
}
