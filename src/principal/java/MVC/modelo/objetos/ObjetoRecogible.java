package MVC.modelo.objetos;

import MVC.modelo.entidades.Entidad;

/** Representa una recompensa que el jugador puede recoger una sola vez. */
public class ObjetoRecogible extends Entidad {
    /** Distingue la vida adicional del objeto que completa el juego. */
    public enum Tipo {
        /** Recompensa que recupera una vida. */
        VIDA,
        /** Recompensa que completa la partida tras vencer al jefe. */
        EXODO
    }

    /** Identificador de la entidad dentro del nivel. */
    private final int id;
    /** Clase de recompensa que recibe el jugador. */
    private final Tipo tipo;
    /** Indica si la recompensa ya fue utilizada. */
    private boolean recogido;

    /**
     * Coloca una recompensa en el nivel.
     *
     * @param x coordenada en el nivel, en píxeles
     * @param y coordenada en el nivel, en píxeles
     * @param ancho tamaño de la entidad en píxeles
     * @param alto tamaño de la entidad en píxeles
     * @param id identificador del objeto en el nivel
     * @param tipo tipo esperado por esta operación
     */
    public ObjetoRecogible(double x, double y, int ancho, int alto, int id, Tipo tipo) {
        super(x, y, ancho, alto);
        if (tipo == null) {
            throw new IllegalArgumentException("El objeto necesita un tipo");
        }
        this.id = id;
        this.tipo = tipo;
    }

    /**
     * Devuelve el identificador del objeto.
     *
     * @return identificador
     */
    public int obtenerIdentificador() {
        return id;
    }

    /**
     * Devuelve el tipo de recompensa.
     *
     * @return tipo
     */
    public Tipo obtenerTipo() {
        return tipo;
    }

    /**
     * Indica si el objeto todavía puede recogerse.
     *
     * @return verdadero cuando el objeto todavía puede recogerse
     */
    public boolean estaDisponible() {
        return !recogido;
    }

    /** Impide que el mismo objeto vuelva a otorgar su recompensa. */
    public void marcarRecogido() {
        recogido = true;
    }
}
