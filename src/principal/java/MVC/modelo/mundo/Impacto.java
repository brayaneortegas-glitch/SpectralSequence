package MVC.modelo.mundo;

import MVC.modelo.entidades.Personaje;
import MVC.modelo.entidades.Proyectil;

/**
 * Asocia un proyectil con el personaje alcanzado.
 * Transporta el resultado de una detección sin aplicar el daño.
 *
 * @author Brayan Estiven Ortega Soto
 */
public class Impacto {
    /** Proyectil que interviene en el impacto. */
    private final Proyectil proyectil;
    /** Personaje alcanzado por el proyectil. */
    private final Personaje objetivo;

    /**
     * Crea la asociación entre el disparo y el personaje alcanzado.
     *
     * @param proyectil disparo que se registra o evalúa
     * @param objetivo personaje sobre el que se evalúa o aplica el impacto
     */
    public Impacto(Proyectil proyectil, Personaje objetivo) {
        this.proyectil = proyectil;
        this.objetivo = objetivo;
    }

    /**
     * Consulta proyectil asociado al impacto.
     *
     * @return el proyectil asociado al impacto
     */
    public Proyectil obtenerProyectil() {
        return proyectil;
    }

    /**
     * Consulta personaje alcanzado.
     *
     * @return el personaje alcanzado
     */
    public Personaje obtenerObjetivo() {
        return objetivo;
    }
}
