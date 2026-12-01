package MVC.modelo.mundo;

import MVC.modelo.entidades.Entidad;

import java.awt.geom.Point2D;

/**
 * Representa una zona de control y la posición donde reaparece el jugador.
 * Distingue el área de contacto de las coordenadas de reaparición.
 *
 * @author Brayan Estiven Ortega Soto
 */
public class PuntoControl extends Entidad {
    /** Número que identifica el punto de control. */
    private final int numero;
    /** Coordenada del lugar donde reaparece el jugador. */
    private final double xReaparicion;
    /** Coordenada del lugar donde reaparece el jugador. */
    private final double yReaparicion;

    /**
     * Crea un punto de control con su zona de contacto y lugar de reaparición.
     *
     * @param x coordenada horizontal en píxeles
     * @param y coordenada vertical en píxeles
     * @param ancho ancho en píxeles
     * @param alto altura en píxeles
     * @param numero número que identifica el punto de control
     * @param xReaparicion coordenada horizontal de reaparición
     * @param yReaparicion coordenada vertical de reaparición
     * @throws IllegalArgumentException si el número no está entre 0 y 2
     */
    public PuntoControl(double x, double y, int ancho, int alto, int numero,
                        double xReaparicion, double yReaparicion) {
        super(x, y, ancho, alto);
        if (numero < 0 || numero > 2) {
            throw new IllegalArgumentException(
                    "Rango de checpoints entre 0-2"
            );
        }
        this.numero = numero;
        this.xReaparicion = xReaparicion;
        this.yReaparicion = yReaparicion;
    }

    /**
     * Consulta número del punto de control.
     *
     * @return el número del punto de control
     */
    public int obtenerNumero() {
        return numero;
    }

    /**
     * Construye las coordenadas de reaparición asociadas a este punto.
     *
     * @return una nueva posición de reaparición
     */
    public Point2D.Double obtenerPosicionReaparicion() {
        return new Point2D.Double(xReaparicion, yReaparicion);
    }
}
