package MVC.vista;

import javax.swing.*;
import java.awt.*;

/**
 * Formulario de la pantalla de nombre, creado con el diseñador de IntelliJ
 * ({@code FormularioNombre.form}): un campo de texto y los botones <i>Comenzar</i> y <i>Volver</i>.
 *
 * <p>El constructor deja el panel transparente, quita el borde del campo de texto, pone el cursor
 * de escritura en color dorado (230, 200, 120) y quita el aspecto de botón a los dos botones.
 *
 * <p><b>Capa MVC:</b> Vista.
 */
public class FormularioNombre {
    /**
     * Panel contenedor del formulario.
     */
    private JPanel panelPrincipal;
    /**
     * Campo donde el jugador escribe su nombre.
     */
    private JTextField campoNombre;
    /**
     * Botón que valida el nombre e inicia la partida.
     */
    private JButton botonComenzar;
    /**
     * Botón para regresar a la portada.
     */
    private JButton botonVolver;

    /**
     * Hace transparente el panel, quita el borde al campo, fija el color del cursor y deja los botones sin aspecto de botón.
     */
    public FormularioNombre() {
        panelPrincipal.setOpaque(false); //HACE TRANSPARENTE EL PANEL
        campoNombre.setBorder(null);
        campoNombre.setCaretColor(new Color(230, 200, 120));
        botonComenzar.setBorderPainted(false);
        botonComenzar.setContentAreaFilled(false);
        botonComenzar.setFocusPainted(false);

        botonVolver.setBorderPainted(false);
        botonVolver.setContentAreaFilled(false);
        botonVolver.setFocusPainted(false);

    }

    /**
     * Devuelve el panel que contiene el formulario.
     * @return el panel que contiene el formulario
     */
    public JPanel obtenerPanelPrincipal() {

        return panelPrincipal;

    }

    /**
     * Devuelve el campo de texto del nombre.
     * @return el campo de texto del nombre
     */
    public JTextField obtenerCampoNombre() {

        return campoNombre;

    }

    /**
     * Devuelve el botón Comenzar.
     * @return el botón Comenzar
     */
    public JButton obtenerBotonComenzar() {

        return botonComenzar;

    }

    /**
     * Devuelve el botón Volver.
     * @return el botón Volver
     */
    public JButton obtenerBotonVolver() {

        return botonVolver;

    }

}
