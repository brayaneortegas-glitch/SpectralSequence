package MVC.modelo.mundo;

import MVC.modelo.entidades.Entidad;

/**
 * Representa una superficie rectangular del escenario sobre la que puede apoyarse el jugador.
 *
 * @author Brayan Estiven Ortega Soto
 */
public class Plataforma extends Entidad {

    /**
     * Crea una superficie con la posición y el tamaño indicados.
     *
     * @param x coordenada horizontal en píxeles
     * @param y coordenada vertical en píxeles
     * @param ancho ancho en píxeles
     * @param alto altura en píxeles
     */
    protected Plataforma(double x, double y, int ancho, int alto) {
        super(x, y, ancho, alto);
    }
}
