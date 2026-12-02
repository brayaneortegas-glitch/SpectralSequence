package MVC.modelo.entidades;

import MVC.modelo.mundo.Nivel;

/**
 * Agrupa el daño y el tiempo de espera entre ataques de los enemigos.
 * Cada tipo de enemigo define su forma de atacar y actualizarse.
 *
 * @author Brayan Estiven Ortega Soto
 */
public abstract class Enemigo extends Personaje {
    /** Identificador de la entidad dentro del nivel. */
    private int id;
    /** Puntos de daño que causa un impacto. */
    private int danio;
    /** Espera ataque, en segundos. */
    private double esperaAtaque;
    /** Tiempo ataque restante, en segundos. */
    private double tiempoAtaqueRestante;

    /**
     * Crea un enemigo con sus atributos de combate y sin espera inicial.
     *
     * @param id identificador del enemigo
     * @param danio puntos de daño que causa el ataque
     * @param esperaAtaque intervalo entre ataques en segundos
     * @param x coordenada horizontal en píxeles
     * @param y coordenada vertical en píxeles
     * @param ancho ancho en píxeles
     * @param alto altura en píxeles
     * @param saludMaxima cantidad máxima e inicial de salud
     * @param velocidad rapidez de desplazamiento en píxeles por segundo
     */
    public Enemigo(int id, int danio, double esperaAtaque, double x, double y, int ancho, int alto, int saludMaxima, double velocidad) {
        super(x, y, ancho, alto, saludMaxima, velocidad);
        this.id = id;
        this.danio = danio;
        this.esperaAtaque = esperaAtaque;
        this.tiempoAtaqueRestante = 0.0;

    }

    /**
     * Consulta identificador del enemigo.
     *
     * @return el identificador del enemigo
     */
    public int obtenerIdentificador() {
        return id;
    }

    /**
     * Consulta daño de cada ataque.
     *
     * @return el daño de cada ataque
     */
    public int obtenerDanio() {
        return danio;
    }

    /**
     * Consulta intervalo entre ataques en segundos.
     *
     * @return el intervalo entre ataques en segundos
     */
    public double obtenerEsperaAtaque() {
        return esperaAtaque;
    }

    /**
     * Comprueba la salud y la espera entre ataques.
     *
     * @return {@code true} si está vivo y terminó la espera
     */
    public boolean puedeAtacar() {
        return estaVivo() && tiempoAtaqueRestante <= 0.0;
    }

    /**
     * Restablece la espera completa antes del siguiente ataque.
     */
    protected void reiniciarEspera() {
        this.tiempoAtaqueRestante = esperaAtaque;
    }

    /**
     * Descuenta el tiempo transcurrido de la espera del ataque.
     *
     * @param segundosTranscurridos tiempo transcurrido en segundos
     */
    public void actualizarEspera(double segundosTranscurridos) {
        if (tiempoAtaqueRestante > 0.0) {
            tiempoAtaqueRestante -= segundosTranscurridos;
        }
    }

    /**
     * Define el ataque de este enemigo contra el jugador.
     *
     * @param jugador jugador con el que interactúa el enemigo o el escenario
     * @param nivel nivel que contiene los elementos del juego
     */
    public abstract void atacar(Jugador jugador, Nivel nivel);

    /**
     * Define la actualización del enemigo dentro del nivel.
     *
     * @param segundosTranscurridos tiempo transcurrido en segundos
     * @param jugador jugador con el que interactúa el enemigo o el escenario
     * @param nivel nivel que contiene los elementos del juego
     */
    public abstract void actualizar(double segundosTranscurridos, Jugador jugador, Nivel nivel);

}
