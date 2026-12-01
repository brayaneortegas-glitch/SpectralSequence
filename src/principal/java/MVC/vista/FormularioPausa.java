package MVC.vista;

import javax.swing.*;

/**
 * Formulario del menú de pausa, diseñado con el <b>diseñador de interfaces de IntelliJ</b>
 * (el archivo {@code FormularioPausa.form}).
 *
 * <p>Los campos ({@code panelPrincipal} y los cinco botones) no se crean con {@code new} en este
 * archivo: IntelliJ los crea y los asigna a partir del {@code .form}. En el constructor solo se
 * les quita el aspecto de botón (sin borde, sin relleno y sin marco de foco) para que se
 * vean únicamente las imágenes dibujadas en el fondo, y se hace transparente el panel.
 *
 * <p>Esta clase no tiene lógica de juego: solo entrega sus componentes con getters, y quien la
 * usa ({@link PanelPausa}) les pone el comportamiento. Es el patrón <b>encapsulamiento</b>:
 * atributos {@code private} y acceso mediante métodos {@code get}.
 *
 * <p><b>Capa MVC:</b> Vista.
 */
public class FormularioPausa {
    /**
     * Panel contenedor de todo el menú; se crea desde el diseñador.
     */
    private JPanel panelPrincipal;
    /**
     * Botón para reanudar la partida.
     */
    private JButton botonContinuar;
    /**
     * Botón de punto de control (en {@link PanelPausa} se oculta).
     */
    private JButton botonPuntoControl;
    /**
     * Botón para reiniciar la partida (en {@link PanelPausa} se oculta).
     */
    private JButton botonReiniciar;
    /**
     * Botón para ver las instrucciones (en {@link PanelPausa} se oculta).
     */
    private JButton botonInstrucciones;
    /**
     * Botón para volver a la portada.
     */
    private JButton botonVolverInicio;


    /**
     * Deja los componentes transparentes: el panel sin fondo y cada botón sin borde, sin relleno
     * ({@code setContentAreaFilled(false)}) y sin marco de foco, para que se vea el dibujo del fondo.
     */
    public FormularioPausa() {

        panelPrincipal.setOpaque(false);

        botonContinuar.setBorderPainted(false);
        botonContinuar.setContentAreaFilled(false);
        botonContinuar.setFocusPainted(false);

        botonPuntoControl.setBorderPainted(false);
        botonPuntoControl.setContentAreaFilled(false);
        botonPuntoControl.setFocusPainted(false);

        botonReiniciar.setBorderPainted(false);
        botonReiniciar.setContentAreaFilled(false);
        botonReiniciar.setFocusPainted(false);

        botonInstrucciones.setBorderPainted(false);
        botonInstrucciones.setContentAreaFilled(false);
        botonInstrucciones.setFocusPainted(false);

        botonVolverInicio.setBorderPainted(false);
        botonVolverInicio.setContentAreaFilled(false);
        botonVolverInicio.setFocusPainted(false);

    }

    /**
     * @return el panel que contiene todo el menú de pausa
     */
    public JPanel obtenerPanelPrincipal() {
        return panelPrincipal;
    }

    /**
     * @return el botón de punto de control
     */
    public JButton obtenerBotonPuntoControl() {
        return botonPuntoControl;
    }

    /**
     * @return el botón de instrucciones
     */
    public JButton obtenerBotonInstrucciones() {
        return botonInstrucciones;
    }

    /**
     * @return el botón de reiniciar
     */
    public JButton obtenerBotonReiniciar() {
        return botonReiniciar;
    }

    /**
     * @return el botón de volver al inicio
     */
    public JButton obtenerBotonVolverInicio() {
        return botonVolverInicio;
    }

    /**
     * @return el botón de continuar
     */
    public JButton obtenerBotonContinuar() {
        return botonContinuar;
    }
}
