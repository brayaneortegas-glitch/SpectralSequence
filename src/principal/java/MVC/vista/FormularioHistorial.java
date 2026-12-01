package MVC.vista;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;

public class FormularioHistorial {
    private static final Color FONDO = new Color(24, 17, 23);
    private static final Color BORDE = new Color(124, 77, 57);
    private static final Color ORO = new Color(246, 205, 139);
    private JPanel panelPrincipal;
    private JScrollPane desplazamiento;
    private JTable tablaHistorial;
    private JButton botonVolver;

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

    public void mostrarHistorialVacio() {
        JLabel mensaje = new JLabel("Todavía no hay partidas registradas.", SwingConstants.CENTER);
        mensaje.setFont(tablaHistorial.getFont());
        mensaje.setForeground(ORO);
        desplazamiento.setViewportView(mensaje);
    }

    public JPanel obtenerPanelPrincipal() {
        return panelPrincipal;
    }

    public JTable obtenerTablaHistorial() {
        return tablaHistorial;
    }

    public JButton obtenerBotonVolver() {
        return botonVolver;
    }
}
