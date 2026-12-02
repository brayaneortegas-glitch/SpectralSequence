package MVC.vista;

import javax.swing.*;

/**
 * Formulario del menú de la portada, creado con el diseñador de IntelliJ
 * ({@code FormularioPortada.form}). Tiene cuatro botones: Nueva partida, Clasificación,
 * Instrucciones y Salir.
 *
 * <p>Los componentes los crea IntelliJ desde el {@code .form}; el constructor solo los deja
 * transparentes para que se vea el fondo de {@link PanelPortada}, que es quien les asigna las acciones.
 *
 * <p><b>Capa MVC:</b> Vista.
 */
public class FormularioPortada {
    /**
     * Panel contenedor de los cuatro botones.
     */
    private JPanel panelPrincipal;
    /**
     * Botón para empezar una partida nueva.
     */
    private JButton botonNueva;
    /**
     * Botón para ver la tabla de clasificación.
     */
    private JButton botonClasificacion;
    /**
     * Botón para abrir las instrucciones.
     */
    private JButton botonInstrucciones;
    /**
     * Botón para cerrar el juego.
     */
    private JButton botonSalir;

    /**
     * Hace transparente el panel y quita el aspecto de botón a los cuatro botones.
     */
    public FormularioPortada() {

        panelPrincipal.setOpaque(false);

        botonNueva.setBorderPainted(false);
        botonNueva.setContentAreaFilled(false);
        botonNueva.setFocusPainted(false);

        botonInstrucciones.setBorderPainted(false);
        botonInstrucciones.setContentAreaFilled(false);
        botonInstrucciones.setFocusPainted(false);

        botonClasificacion.setBorderPainted(false);
        botonClasificacion.setContentAreaFilled(false);
        botonClasificacion.setFocusPainted(false);

        botonSalir.setBorderPainted(false);
        botonSalir.setContentAreaFilled(false);
        botonSalir.setFocusPainted(false);

    }

    /**
     * Devuelve el panel que contiene los botones.
     * @return el panel que contiene los botones
     */
    public JPanel obtenerPanelPrincipal() {

        return panelPrincipal;

    }

    /**
     * Devuelve el botón Nueva partida.
     * @return el botón Nueva partida
     */
    public JButton obtenerBotonNueva() {

        return botonNueva;
    }

    /**
     * Devuelve el botón Instrucciones.
     * @return el botón Instrucciones
     */
    public JButton obtenerBotonInstrucciones() {

        return botonInstrucciones;

    }

    /**
     * Devuelve el botón Salir.
     * @return el botón Salir
     */
    public JButton obtenerBotonSalir() {

        return botonSalir;

    }

    /**
     * Devuelve el botón Clasificación.
     * @return el botón Clasificación
     */
    public JButton obtenerBotonClasificacion() {

        return botonClasificacion;
    }

}

