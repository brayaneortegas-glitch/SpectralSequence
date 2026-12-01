package MVC.vista;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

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
 * <p>Comparte el estilo del botón de historial y obliga a las clases hijas a
 * implementar los tres métodos. No se puede crear con {@code new PanelResultado()}.
 *
 * <p><b>Capa MVC:</b> Vista.
 */
public abstract class PanelResultado extends JPanel {
    /** Prepara el panel común de resultados. */
    protected PanelResultado() {
    }

    /**
     * Aplica al botón de historial la textura del botón de regreso.
     *
     * @param historial botón que abre los registros
     * @param volver botón cuya textura se toma como referencia
     */
    protected void darEstiloHistorial(JButton historial, JButton volver) {
        // Conserva las esquinas del botón original y repite su textura sin las letras.
        Image original = ((ImageIcon) volver.getIcon()).getImage();
        BufferedImage fondo = new BufferedImage(240, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics g = fondo.getGraphics();
        for (int x = 0; x < 240; x += 8) {
            g.drawImage(original, x, 0, x + 8, 32, 16, 0, 24, 40, this);
        }
        g.drawImage(original, 0, 0, 8, 32, 0, 0, 8, 40, this);
        g.drawImage(original, 232, 0, 240, 32, 272, 0, 280, 40, this);
        g.dispose();

        historial.setIcon(new ImageIcon(fondo));
        historial.setHorizontalTextPosition(SwingConstants.CENTER);
        historial.setIconTextGap(0);
        historial.setMargin(new Insets(0, 0, 0, 0));
        historial.setBorder(BorderFactory.createEmptyBorder());
        historial.setContentAreaFilled(false);
        historial.setOpaque(false);
        historial.setForeground(new Color(228, 220, 202));
        historial.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        try (InputStream archivo = getClass().getResourceAsStream("/fuente/PixeloidMono.ttf")) {
            if (archivo != null) historial.setFont(Font.createFont(Font.TRUETYPE_FONT, archivo).deriveFont(15f));
        } catch (FontFormatException | IOException error) {
            historial.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        }
    }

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
     * Escribe una fila de la tabla de clasificación (clasificación) en la pantalla.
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
