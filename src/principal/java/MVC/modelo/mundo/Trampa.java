package MVC.modelo.mundo;

import MVC.modelo.entidades.Entidad;

/**
 * Representa una zona rectangular de peligro que el gestor de colisiones puede detectar.
 *
 * @author Brayan Estiven Ortega Soto
 */
public class Trampa extends Entidad {
    /**
     * Crea una zona de peligro con la posición y el tamaño indicados.
     *
     * @param x coordenada horizontal en píxeles
     * @param y coordenada vertical en píxeles
     * @param ancho ancho en píxeles
     * @param alto altura en píxeles
     */
    protected Trampa(double x, double y, int ancho, int alto) {
        super(x, y, ancho, alto);
    }
}
