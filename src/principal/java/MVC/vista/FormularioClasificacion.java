package MVC.vista;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;

/**
 * Formulario de la tabla de clasificación, creado con el diseñador de IntelliJ
 * ({@code FormularioClasificacion.form}). Tiene 3 filas, cada una con tres etiquetas
 * ({@link JLabel}): nombre, puntos y tiempo; más el botón <i>Volver</i>.
 *
 * <p>En el constructor aplica a las 9 etiquetas la fuente <b>Pixeloid Mono</b> de 20 puntos, cargada
 * desde {@code /fuente/PixeloidMono.ttf}.
 *
 * <p><b>Capa MVC:</b> Vista.
 */
public class FormularioClasificacion {
    /**
     * Panel contenedor de la tabla.
     */
    private JPanel panelPrincipal;
    /**
     * Nombre del jugador de la fila 1.
     */
    private JLabel nombre1;
    /**
     * Puntaje de la fila 1.
     */
    private JLabel puntos1;
    /**
     * Tiempo de la fila 1.
     */
    private JLabel tiempo1;
    /**
     * Nombre del jugador de la fila 2.
     */
    private JLabel nombre2;
    /**
     * Puntaje de la fila 2.
     */
    private JLabel puntos2;
    /**
     * Tiempo de la fila 2.
     */
    private JLabel tiempo2;
    /**
     * Nombre del jugador de la fila 3.
     */
    private JLabel nombre3;
    /**
     * Puntaje de la fila 3.
     */
    private JLabel puntos3;
    /**
     * Tiempo de la fila 3.
     */
    private JLabel tiempo3;
    /**
     * Botón para regresar a la portada.
     */
    private JButton botonVolver;

    /**
     * Hace transparente el panel, quita el aspecto de botón al botón Volver y aplica la fuente
     * Pixeloid Mono (20 pt) a las etiquetas.
     *
     * @throws RuntimeException si el archivo de la fuente no se encuentra o está dañado
     */
    public FormularioClasificacion() {

        panelPrincipal.setOpaque(false);

        botonVolver.setBorderPainted(false);
        botonVolver.setContentAreaFilled(false);
        botonVolver.setFocusPainted(false);

        try (InputStream archivo = getClass().getResourceAsStream("/fuente/PixeloidMono.ttf")) {
            Font fuente = Font.createFont(Font.TRUETYPE_FONT, archivo).deriveFont(20f);

            nombre1.setFont(fuente);
            puntos1.setFont(fuente);
            tiempo1.setFont(fuente);
            nombre2.setFont(fuente);
            puntos2.setFont(fuente);
            tiempo2.setFont(fuente);
            nombre3.setFont(fuente);
            puntos3.setFont(fuente);
            tiempo3.setFont(fuente);
        } catch (FontFormatException | IOException error) {
            throw new RuntimeException(error);
        }

    }

    /**
     * Devuelve el panel que contiene la tabla.
     * @return el panel que contiene la tabla
     */
    public JPanel obtenerPanelPrincipal() {

        return panelPrincipal;

    }

    /**
     * Devuelve el botón Volver.
     * @return el botón Volver
     */
    public JButton obtenerBotonVolver() {

        return botonVolver;
    }

    /**
     * Escribe en pantalla los textos de una fila de la tabla. Según el número de fila usa las etiquetas
     * {@code nombre1/puntos1/tiempo1}, {@code nombre2/...} o {@code nombre3/...}. Si la fila no es 1, 2 ni 3
     * no hace nada.
     *
     * @param fila   número de la fila (1, 2 o 3)
     * @param nombre nombre del jugador
     * @param puntos puntaje ya convertido a texto
     * @param tiempo tiempo ya convertido a texto (mm:ss)
     */
    public void ponerFilaClasificacion(int fila, String nombre, String puntos, String tiempo) {

        if (fila == 1) {

            nombre1.setText(nombre);
            puntos1.setText(puntos);
            tiempo1.setText(tiempo);

        } else if (fila == 2) {

            nombre2.setText(nombre);
            puntos2.setText(puntos);
            tiempo2.setText(tiempo);

        } else if (fila == 3) {

            nombre3.setText(nombre);
            puntos3.setText(puntos);
            tiempo3.setText(tiempo);

        }

    }

}
