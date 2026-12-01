package MVC.modelo.entidades;

import java.awt.geom.Rectangle2D;

/**
 * Define la posición y el tamaño comunes a los elementos del juego.
 * Sirve como base para reutilizar el cálculo de límites rectangulares.
 *
 * @author Brayan Estiven Ortega Soto
 */
public abstract class Entidad {
    /** Coordenada de la entidad en el escenario, en píxeles. */
    private double x;
    /** Coordenada de la entidad en el escenario, en píxeles. */
    private double y;
    /** Ancho en el escenario, en píxeles. */
    private int ancho;
    /** Alto en el escenario, en píxeles. */
    private int alto;

    /**
     * Crea una entidad con la posición y las dimensiones indicadas.
     *
     * @param x coordenada horizontal en píxeles
     * @param y coordenada vertical en píxeles
     * @param ancho ancho en píxeles
     * @param alto altura en píxeles
     */
    protected Entidad(double x, double y, int ancho, int alto) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
    }

    /**
     * Consulta coordenada horizontal en píxeles.
     *
     * @return la coordenada horizontal en píxeles
     */
    public double obtenerX() {
        return x;
    }

    /**
     * Consulta coordenada vertical en píxeles.
     *
     * @return la coordenada vertical en píxeles
     */
    public double obtenerY() {
        return y;
    }

    /**
     * Consulta altura en píxeles.
     *
     * @return la altura en píxeles
     */
    public int obtenerAlto() {
        return alto;
    }

    /**
     * Consulta ancho en píxeles.
     *
     * @return el ancho en píxeles
     */
    public int obtenerAncho() {
        return ancho;
    }

    /**
     * Construye el rectángulo que ocupa la entidad.
     *
     * @return un nuevo rectángulo con su posición y tamaño
     */
    public Rectangle2D obtenerLimites() {
        return new Rectangle2D.Double(x, y, ancho, alto);
    }

    /**
     * Cambia la posición de la entidad en el escenario.
     *
     * @param x coordenada horizontal en píxeles
     * @param y coordenada vertical en píxeles
     */
    public void establecerPosicion(double x, double y) {
        this.x = x;
        this.y = y;
    }

}
