package MVC.vista;

import javax.swing.*;

/**
 * Formulario del menú de instrucciones, creado con el diseñador de IntelliJ
 * ({@code FormularioInstrucciones.form}). Contiene tres botones: Volver, Anterior y Siguiente.
 *
 * <p>Igual que los demás formularios, los componentes los crea IntelliJ desde el {@code .form};
 * el constructor solo los deja transparentes (sin borde, relleno ni marco de foco) para que se
 * vea el dibujo de fondo de {@link PanelInstrucciones}. No tiene lógica propia.
 *
 * <p><b>Capa MVC:</b> Vista.
 */
public class FormularioInstrucciones {
    /**
     * Panel contenedor de los tres botones.
     */
    private JPanel panelPrincipal;
    /**
     * Botón para regresar a la portada.
     */
    private JButton botonVolver;
    /**
     * Botón para ir a la página anterior de instrucciones.
     */
    private JButton botonAnterior;
    /**
     * Botón para ir a la página siguiente de instrucciones.
     */
    private JButton botonSiguiente;

    /**
     * Hace transparente el panel y quita el aspecto de botón a los tres botones.
     */
    public FormularioInstrucciones() {

        panelPrincipal.setOpaque(false);

        botonVolver.setBorderPainted(false);
        botonVolver.setContentAreaFilled(false);
        botonVolver.setFocusPainted(false);

        botonAnterior.setBorderPainted(false);
        botonAnterior.setContentAreaFilled(false);
        botonAnterior.setFocusPainted(false);

        botonSiguiente.setBorderPainted(false);
        botonSiguiente.setContentAreaFilled(false);
        botonSiguiente.setFocusPainted(false);

    }

    /**
     * Devuelve el panel que contiene los botones.
     * @return el panel que contiene los botones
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
     * Devuelve el botón Anterior.
     * @return el botón Anterior
     */
    public JButton obtenerBotonAnterior() {

        return botonAnterior;

    }

    /**
     * Devuelve el botón Siguiente.
     * @return el botón Siguiente
     */
    public JButton obtenerBotonSiguiente() {

        return botonSiguiente;

    }

}
