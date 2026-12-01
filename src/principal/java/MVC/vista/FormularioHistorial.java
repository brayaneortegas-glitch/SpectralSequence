package MVC.vista;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;

/** Configura la tabla y el botón de regreso de la pantalla de historial. */
public class FormularioHistorial {
    /** Color utilizado para dibujar la tabla de resultados. */
    private static final Color FONDO = new Color(24, 17, 23);
    /** Color utilizado para dibujar la tabla de resultados. */
    private static final Color BORDE = new Color(124, 77, 57);
    /** Color utilizado para dibujar la tabla de resultados. */
    private static final Color ORO = new Color(246, 205, 139);
    /** Contenedor donde se muestran los componentes de la pantalla. */
    private JPanel panelPrincipal;
    /** Contenedor con desplazamiento para el historial. */
    private JScrollPane desplazamiento;
    /** Tabla de los resultados guardados. */
    private JTable tablaHistorial;
    /** Boton volver. */
    private JButton botonVolver;

    /** Configura la tabla y el botón de regreso. */
    public FormularioHistorial() {
        panelPrincipal.setOpaque(false);
        Font fuente = new Font(Font.MONOSPACED, Font.PLAIN, 15);
        try (InputStream archivo = getClass().getResourceAsStream("/fuente/PixeloidMono.ttf")) {
            if (archivo != null) fuente = Font.createFont(Font.TRUETYPE_FONT, archivo).deriveFont(15f);
        } catch (FontFormatException | IOException error) {
            System.err.println("Se usará la fuente monoespaciada para el historial.");
        }
        tablaHistorial.setFont(fuente);
        tablaHistorial.setBackground(FONDO);
        tablaHistorial.setForeground(new Color(246, 231, 208));
        tablaHistorial.setSelectionBackground(new Color(95, 53, 52));
        tablaHistorial.setSelectionForeground(Color.WHITE);
        tablaHistorial.setGridColor(new Color(65, 41, 44));
        tablaHistorial.setShowVerticalLines(false);
        tablaHistorial.setRowHeight(35);
        desplazamiento.getViewport().setBackground(FONDO);
        desplazamiento.setBorder(BorderFactory.createLineBorder(BORDE, 2));

        DefaultTableCellRenderer celda = new DefaultTableCellRenderer();
        celda.setHorizontalAlignment(SwingConstants.CENTER);
        tablaHistorial.setDefaultRenderer(Object.class, celda);

        DefaultTableCellRenderer cabecera = new DefaultTableCellRenderer();
        cabecera.setHorizontalAlignment(SwingConstants.CENTER);
        cabecera.setBackground(new Color(58, 33, 37));
        cabecera.setForeground(ORO);
        tablaHistorial.getTableHeader().setDefaultRenderer(cabecera);
        tablaHistorial.getTableHeader().setFont(fuente.deriveFont(Font.BOLD));
        tablaHistorial.getTableHeader().setPreferredSize(new Dimension(0, 36));
        tablaHistorial.getTableHeader().setReorderingAllowed(false);

        String botones = "/imagenes/menu/CLASIFICACION/botones/boton_VOLVER_";
        botonVolver.setIcon(new ImageIcon(getClass().getResource(botones + "normal.png")));
        botonVolver.setRolloverIcon(new ImageIcon(getClass().getResource(botones + "cursor_encima1.png")));
        botonVolver.setPressedIcon(new ImageIcon(getClass().getResource(botones + "presionado.png")));
        botonVolver.setIconTextGap(0);
        botonVolver.setHorizontalTextPosition(SwingConstants.CENTER);
        botonVolver.setForeground(new Color(0, 0, 0, 0));
        botonVolver.setContentAreaFilled(false);
        botonVolver.setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
        botonVolver.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Sustituye la tabla por un mensaje cuando todavía no hay partidas. */
    public void mostrarHistorialVacio() {
        JLabel mensaje = new JLabel("Todavía no hay partidas registradas.", SwingConstants.CENTER);
        mensaje.setFont(tablaHistorial.getFont());
        mensaje.setForeground(ORO);
        desplazamiento.setViewportView(mensaje);
    }

    /**
     * Devuelve el panel principal del formulario.
     *
     * @return el panel principal del formulario
     */
    public JPanel obtenerPanelPrincipal() {
        return panelPrincipal;
    }

    /**
     * Devuelve la tabla de resultados.
     *
     * @return la tabla de resultados
     */
    public JTable obtenerTablaHistorial() {
        return tablaHistorial;
    }

    /**
     * Devuelve el botón para volver.
     *
     * @return el botón para volver
     */
    public JButton obtenerBotonVolver() {
        return botonVolver;
    }
}
