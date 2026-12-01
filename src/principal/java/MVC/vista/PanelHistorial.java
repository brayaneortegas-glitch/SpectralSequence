package MVC.vista;

import MVC.modelo.partida.RegistroPartida;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Muestra las partidas guardadas desde la más reciente hasta la más antigua. */
public class PanelHistorial extends JPanel {

    /** Imagen del escenario usada detrás del historial. */
    private final Image fondo = new ImageIcon(getClass().getResource(
            "/imagenes/nivel/Nivel_fondo.png")).getImage();

    /**
     * Construye la tabla a partir de los resultados guardados.
     *
     * @param ventana ventana que presenta las pantallas
     * @param registros partidas que se deben mostrar
     */
    public PanelHistorial(VentanaPrincipal ventana, List<RegistroPartida> registros){

        setPreferredSize(new Dimension(800,600));
        setBackground(new Color(5,4,6));
        setLayout(null);

        FormularioHistorial formulario = new FormularioHistorial();
        JPanel panelFormulario = formulario.obtenerPanelPrincipal();
        JLabel titulo = new JLabel("Historial de partidas", SwingConstants.CENTER);
        titulo.setFont(formulario.obtenerTablaHistorial().getFont().deriveFont(Font.BOLD, 32f));
        titulo.setForeground(new Color(255, 220, 153));
        titulo.setBounds(0, 50, 800, 60);
        add(titulo);

        panelFormulario.setBounds(66, 140, 668, 408);
        add(panelFormulario);

        String[] columnas = {"Jugador", "Puntos", "Tiempo", "Resultado", "Fecha"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        formulario.obtenerTablaHistorial().setModel(modelo);

        if (registros.isEmpty()) formulario.mostrarHistorialVacio();

        formulario.obtenerBotonVolver().addActionListener(e -> ventana.mostrar(new PanelPortada(ventana)));

        for (RegistroPartida registro : registros){

            String puntaje = String.format("%05d", registro.puntaje());
            String tiempo = String.format("%02d:%02d", registro.segundos()/60, registro.segundos() % 60 );
            String resultado = registro.victoria() ? "VICTORIA" : "DERROTA";
            String fecha = registro.fecha().toLocalDate().toString();
            modelo.insertRow(0, new Object[]{registro.nombre(), puntaje, tiempo, resultado, fecha});

        }

    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // Recorte central del escenario a escala doble para mantener el pixel art.
        int ancho = fondo.getWidth(this) * 2;
        g.drawImage(fondo, (getWidth() - ancho) / 2, 0, ancho, 600, this);
    }
}
