package MVC.modelo.entidades;

import java.awt.geom.Rectangle2D;

/**
 * Representa una entidad con salud, velocidad y orientación.
 * Centraliza el daño y deja a cada subclase definir su reacción al morir.
 *
 * @author Brayan Estiven Ortega Soto
 */
public abstract class Personaje extends Entidad {
    /** Salud actual. */
    private int saludActual;
    /** Salud maxima. */
    private int saludMaxima;
    /** Velocidad, en píxeles por segundo. */
    private double velocidad;
    /** Orientación horizontal del personaje. */
    private int direccion;

    /**
     * Crea un personaje con salud completa y orientación hacia la derecha.
     *
     * @param x coordenada horizontal en píxeles
     * @param y coordenada vertical en píxeles
     * @param ancho ancho en píxeles
     * @param alto altura en píxeles
     * @param saludMaxima cantidad máxima e inicial de salud
     * @param velocidad rapidez de desplazamiento en píxeles por segundo
     */
    public Personaje(double x, double y, int ancho, int alto, int saludMaxima, double velocidad) {
        super(x, y, ancho, alto);
        this.saludMaxima = saludMaxima;
        this.saludActual = saludMaxima;
        this.velocidad = velocidad;
        this.direccion = 1;
    }

    /**
     * Comprueba si el personaje conserva salud.
     *
     * @return {@code true} si su salud es mayor que cero
     */
    public boolean estaVivo() {
        return saludActual > 0;
    }

    /**
     * Obtiene el área que puede recibir impactos; por defecto coincide con los límites completos.
     *
     * @return el rectángulo usado para detectar daño
     */
    public Rectangle2D obtenerLimitesImpacto() {
        return obtenerLimites();
    }

    /**
     * Resta una cantidad positiva de salud y ejecuta {@link #morir()} si llega a cero.
     *
     * @param cantidad puntos de daño que se intentan aplicar
     * @return {@code true} si se aplicó el daño
     */
    public boolean recibirDanio(int cantidad) {
        if (!estaVivo() || cantidad <= 0) {
            return false;
        }
        saludActual -= cantidad;

        if (saludActual <= 0) {
            saludActual = 0;
            morir();
        }
        return true;
    }

    /**
     * Consulta puntos de salud actuales.
     *
     * @return los puntos de salud actuales
     */
    public int obtenerSalud() {
        return saludActual;
    }

    /**
     * Consulta salud máxima.
     *
     * @return la salud máxima
     */
    public int obtenerSaludMaxima() {
        return saludMaxima;
    }

    /**
     * Recupera la salud máxima del personaje.
     */
    public void restaurarSalud() {
        saludActual = saludMaxima;
    }

    /**
     * Consulta velocidad base en píxeles por segundo.
     *
     * @return la velocidad base en píxeles por segundo
     */
    public double obtenerVelocidad() {
        return velocidad;
    }

    /**
     * Consulta orientación: -1 a la izquierda o 1 a la derecha.
     *
     * @return la orientación: -1 a la izquierda o 1 a la derecha
     */
    public int obtenerDireccion() {
        return direccion;
    }

    /**
     * Cambia la orientación únicamente si el valor es -1 o 1.
     *
     * @param direccion orientación: -1 hacia la izquierda o 1 hacia la derecha
     */
    public void establecerDireccion(int direccion) {
        if (direccion == -1 || direccion == 1) {
            this.direccion = direccion;
        }
    }

    /**
     * Define la reacción del personaje al agotarse su salud.
     */
    public abstract void morir();
}
