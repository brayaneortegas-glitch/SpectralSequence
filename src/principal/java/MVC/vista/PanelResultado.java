package MVC.vista;

import javax.swing.JPanel;

/**
 * Clase abstracta que define el "contrato" común de las pantallas que muestran el
 * resultado final de una partida ({@link PanelVictoria} y {@link PanelDerrota}).
 *
 * <p><b>Por qué existe (POO):</b> las dos pantallas finales deben poder mostrar el mismo tipo
 * de información (nombre, puntaje, tiempo y la tabla de clasificación), aunque cada una se
 * dibuje distinto. Al declarar los métodos como {@code abstract} aquí, quien use un
 * {@code PanelResultado} (por ejemplo {@link VentanaPrincipal}) puede llamarlos sin saber si
 * tiene delante una victoria o una derrota. Eso es <b>polimorfismo</b> y <b>abstracción</b>.
 *
 * <p>No tiene código propio: solo extiende {@link JPanel} y obliga a las clases hijas a
 * implementar los tres métodos. No se puede crear con {@code new PanelResultado()}.
 *
 * <p><b>Capa MVC:</b> Vista.
 */
public abstract class PanelResultado extends JPanel {
    /**
     * Muestra en pantalla el resultado de la partida que acaba de terminar.
     * Cada hija decide cómo dibujarlo (texto de victoria o de derrota).
     *
     * @param nombre   nombre del jugador que escribió al empezar la partida
     * @param puntaje  puntos obtenidos en la partida
     * @param segundos duración de la partida, en segundos
     */
    public abstract void mostrarResultado(String nombre, int puntaje, int segundos);
    /**
     * Escribe una fila de la tabla de clasificación (ranking) en la pantalla.
     *
     * @param fila     número de la fila que se va a llenar (posición en el ranking)
     * @param nombre   nombre del jugador de esa fila
     * @param puntaje  puntos de ese jugador
     * @param segundos tiempo de ese jugador, en segundos
     */
    public abstract void mostrarFilaClasificacion(int fila, String nombre, int puntaje, int segundos);
    /**
     * Borra el contenido de una fila de la tabla de clasificación.
     * Se usa cuando hay menos registros guardados que filas disponibles en pantalla.
     *
     * @param fila número de la fila que se debe dejar vacía
     */
    public abstract void limpiarFilaClasificacion(int fila);
}
