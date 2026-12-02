package MVC.modelo.partida;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** Lleva las vidas, el tiempo, los puntos y el resultado de una sesión. */
public class Partida {
    /** Cantidad máxima de vidas que puede conservar el jugador. */
    private int maxVidas = 3;
    /** Segundos jugados, en segundos. */
    private int segundosJugados = 0;
    /** Indica si la actualización o reproducción está en pausa. */
    private boolean pausada = false;
    /** Indica si el jugador ganó la partida. */
    private boolean victoria = false;
    /** Mayor número de punto de control admitido. */
    private int ultimoPuntoControl = 2;
    /** Último punto de control alcanzado en orden. */
    private int puntoControlActual = 0;
    /** Intentos que le quedan al jugador. */
    private int vidas = maxVidas;
    /** Indica si falta colocar al jugador después de perder una vida. */
    private boolean reaparicionPendiente = false;

    /** Nombre del jugador que se guarda con el resultado. */
    private final String nombreJugador;
    /** Identificadores que ya aportaron puntos a esta partida. */
    private final Set<String> eventosPuntuados = new HashSet<>();
    /** Puntos acumulados por el jugador. */
    private int puntaje;
    /** Registro final conservado para evitar duplicar la partida. */
    private RegistroPartida resultado;

    /** Inicia la partida con tres vidas y el marcador a cero. */
    public Partida() {
        this("Jugador");
    }

    /**
     * Inicia la partida con tres vidas y el marcador a cero.
     *
     * @param nombreJugador nombre escrito por el jugador
     */
    public Partida(String nombreJugador) {
        this.nombreJugador = RegistroPartida.validarNombre(nombreJugador);
    }

    /**
     * Devuelve el nombre del jugador.
     *
     * @return el nombre del jugador
     */
    public String obtenerNombreJugador() {
        return nombreJugador;
    }

    /**
     * Devuelve los puntos acumulados.
     *
     * @return puntaje
     */
    public int obtenerPuntaje() {
        return puntaje;
    }

    /**
     * Suma puntos una sola vez por evento válido durante la partida.
     *
     * @param evento identificador de la recompensa
     * @param cantidad puntos que se añaden por el evento
     * @return verdadero cuando se sumaron los puntos
     */
    public boolean agregarPuntos(String evento, int cantidad) {
        if (pausada || estaTerminada() || reaparicionPendiente || evento == null
                || evento.isBlank() || cantidad <= 0 || cantidad > Integer.MAX_VALUE - puntaje) {
            return false;
        }
        if (!eventosPuntuados.add(evento)) {
            return false;
        }
        puntaje += cantidad;
        return true;
    }

    /**
     * Prepara el resultado final y conserva la misma fecha si se consulta de nuevo.
     *
     * @return resultado de esta sesión
     */
    public RegistroPartida crearRegistro() {
        if (!estaTerminada()) {
            throw new IllegalStateException("La partida todavía está en curso");
        }
        if (resultado == null) {
            resultado = new RegistroPartida(nombreJugador, puntaje, segundosJugados, victoria, LocalDateTime.now());
        }
        return resultado;
    }

    /**
     * Devuelve el número de vidas restantes.
     *
     * @return vidas
     */
    public int obtenerVidas() {
        return vidas;
    }

    /**
     * Indica si el jugador espera volver a un punto de control.
     *
     * @return verdadero cuando el jugador espera volver a un punto de control
     */
    public boolean hayReaparicionPendiente() {
        return reaparicionPendiente;
    }

    /**
     * Indica si se agotaron las vidas.
     *
     * @return verdadero cuando se agotaron las vidas
     */
    public boolean estaEnFinPartida() {
        return vidas == 0;
    }

    /** Descuenta una vida y prepara la reaparición cuando quedan intentos. */
    public void registrarMuerte() {
        if (reaparicionPendiente || estaTerminada()) {
            return;
        }
        vidas = vidas - 1;
        reaparicionPendiente = vidas > 0;
    }

    /** Permite continuar después de colocar al jugador en el punto de control. */
    public void confirmarReaparicion() {
        reaparicionPendiente = false;
    }

    /**
     * Añade una vida si el jugador está activo y aún no llegó al máximo.
     *
     * @return verdadero cuando se recuperó una vida
     */
    public boolean recuperarVida() {
        if (estaTerminada() || reaparicionPendiente || vidas >= maxVidas) {
            return false;
        }
        vidas = vidas + 1;
        return true;
    }

    /**
     * Devuelve el número del último punto de control.
     *
     * @return el número del último punto de control
     */
    public int obtenerPuntoControlActual() {
        return puntoControlActual;
    }

    /**
     * Conserva el siguiente punto alcanzado para la próxima reaparición.
     *
     * @param numero número del punto de control alcanzado
     */
    public void activarPuntoControl(int numero) {
        if (numero > puntoControlActual && numero <= ultimoPuntoControl
                && !reaparicionPendiente && !estaTerminada()) {
            puntoControlActual = numero;
        }
    }

    /**
     * Devuelve el tiempo de juego en segundos.
     *
     * @return el tiempo de juego en segundos
     */
    public int obtenerSegundosJugados() {
        return segundosJugados;
    }

    /**
     * Indica si la partida está en pausa.
     *
     * @return verdadero cuando la partida está en pausa
     */
    public boolean estaPausada() {
        return pausada;
    }

    /**
     * Guarda el estado de pausa solicitado.
     *
     * @param pausada indica si debe detenerse el tiempo de juego
     */
    public void establecerPausada(boolean pausada) {
        this.pausada = pausada;
    }

    /** Suma un segundo al reloj si la partida sigue activa. */
    public void contarSegundo() {
        if (!pausada && !estaTerminada()) {
            segundosJugados = segundosJugados + 1;
        }
    }

    /**
     * Indica si el jugador obtuvo el Éxodo y ganó.
     *
     * @return verdadero cuando el jugador obtuvo el Éxodo y ganó
     */
    public boolean hayVictoria() {
        return victoria;
    }

    /**
     * Indica si ya hubo victoria o se agotaron las vidas.
     *
     * @return verdadero cuando ya hubo victoria o se agotaron las vidas
     */
    public boolean estaTerminada() {
        return victoria || estaEnFinPartida();
    }

    /**
     * Marca la partida como ganada si el jugador puede terminarla.
     *
     * @return verdadero cuando se registró la victoria
     */
    public boolean registrarVictoria() {
        if (estaTerminada() || pausada || reaparicionPendiente) {
            return false;
        }

        victoria = true;
        return true;
    }
}
