package MVC.vista;

import javax.swing.*;
import java.awt.Font;
import java.awt.FontFormatException;
import java.io.IOException;
import java.io.InputStream;

/**
 * Formulario de la pantalla de victoria, creado con el diseñador de IntelliJ
 * ({@code FormularioVictoria.form}).
 *
 * <p>Está dividido en varios paneles: {@code panelDatos} (jugador, resultado, puntaje y tiempo),
 * {@code panelClasificacion} (3 filas de nombre/puntos/tiempo), {@code panelBoton} (botón de volver)
 * y {@code panelContenido}. El constructor hace transparentes todos los paneles y quita el aspecto
 * de botón al botón.
 *
 * <p><b>Capa MVC:</b> Vista.
 */
public class FormularioVictoria {
    /**
     * Panel que contiene a todos los demás.
     */
    private JPanel panelPrincipal;
    /**
     * Panel con los datos de la partida (jugador, resultado, puntaje y tiempo).
     */
    private JPanel panelDatos;
    /**
     * Etiqueta con el nombre del jugador.
     */
    private JLabel valorJugador;
    /**
     * Etiqueta con la palabra del resultado ("VICTORIA").
     */
    private JLabel valorResultado;
    /**
     * Etiqueta con el puntaje de la partida.
     */
    private JLabel valorPuntaje;
    /**
     * Etiqueta con el tiempo de la partida (mm:ss).
     */
    private JLabel valorTiempo;
    /**
     * Panel con las 3 filas de la clasificación.
     */
    private JPanel panelClasificacion;
    /**
     * Nombre de la fila 1 de la clasificación.
     */
    private JLabel nombre1;
    /**
     * Nombre de la fila 2 de la clasificación.
     */
    private JLabel nombre2;
    /**
     * Nombre de la fila 3 de la clasificación.
     */
    private JLabel nombre3;
    /**
     * Puntaje de la fila 1.
     */
    private JLabel puntos1;
    /**
     * Puntaje de la fila 2.
     */
    private JLabel puntos2;
    /**
     * Puntaje de la fila 3.
     */
    private JLabel puntos3;
    /**
     * Tiempo de la fila 1.
     */
    private JLabel tiempo1;
    /**
     * Tiempo de la fila 2.
     */
    private JLabel tiempo2;
    /**
     * Tiempo de la fila 3.
     */
    private JLabel tiempo3;
    /**
     * Panel que contiene el botón de volver al inicio.
     */
    private JPanel panelBoton;
    /**
     * Botón para regresar a la portada.
     */
    private JButton botonVolverInicio;

    /**Botón para abrir la pantalla con el historial completo de partidas. */
    private JButton botonHistorial;

    /**
     * Panel de contenido del formulario.
     */
    private JPanel panelContenido;

    /**
     * Hace transparentes los cinco paneles y deja el botón sin borde, relleno ni marco de foco.
     */
    public FormularioVictoria(){

        panelPrincipal.setOpaque(false);

        panelBoton.setOpaque(false);

        panelDatos.setOpaque(false);

        panelClasificacion.setOpaque(false);

        panelContenido.setOpaque(false);

        botonVolverInicio.setBorderPainted(false);
        botonVolverInicio.setContentAreaFilled(false);
        botonVolverInicio.setFocusPainted(false);

        try (InputStream archivo = getClass().getResourceAsStream("/fuente/PixeloidMono.ttf")) {
            Font fuente = Font.createFont(Font.TRUETYPE_FONT, archivo).deriveFont(16f);
            valorJugador.setFont(fuente);
            valorResultado.setFont(fuente);
            valorPuntaje.setFont(fuente);
            valorTiempo.setFont(fuente);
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
     * Devuelve el panel que contiene todo el formulario.
     * @return el panel que contiene todo el formulario
     */
    public JPanel obtenerPanelPrincipal(){

        return panelPrincipal;

    }

    /**
     * Devuelve el botón Volver al inicio.
     * @return el botón Volver al inicio
     */
    public JButton obtenerBotonVolverInicio() {
        return botonVolverInicio;
    }

    /**
     * Devuelve el botón Ver Historial.
     * @return el botón Ver Historial
     */
    public JButton obtenerBotonHistorial(){

        return botonHistorial;

    }

    /**
     * Escribe en las etiquetas los datos de la partida.
     *
     * @param nombre    nombre del jugador
     * @param resultado palabra del resultado ("VICTORIA")
     * @param puntaje   puntaje ya convertido a texto
     * @param tiempo    tiempo ya convertido a texto (mm:ss)
     */
    public void establecerDatos(String nombre, String resultado, String puntaje, String tiempo){

        valorJugador.setText(nombre);
        valorResultado.setText(resultado);
        valorPuntaje.setText(puntaje);
        valorTiempo.setText(tiempo);

    }

    /**
     * Escribe los textos de una fila de la clasificación según su número. Si la fila no es 1, 2 ni 3
     * no hace nada.
     *
     * @param fila   número de la fila (1, 2 o 3)
     * @param nombre nombre del jugador
     * @param puntos puntaje ya convertido a texto
     * @param tiempo tiempo ya convertido a texto (mm:ss)
     */
    public void establecerFilaClasificacion(int fila, String nombre, String puntos, String tiempo){

        if (fila == 1){

            nombre1.setText(nombre);
            puntos1.setText(puntos);
            tiempo1.setText(tiempo);

        }else if (fila == 2){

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
