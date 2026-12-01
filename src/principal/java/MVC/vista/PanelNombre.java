package MVC.vista;

import MVC.controlador.Juego;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;

/**
 * Pantalla donde el jugador escribe su nombre antes de empezar una partida nueva.
 *
 * <p>Muestra un fondo fijo ({@code Pantalla_Nombre_fondo_1.png}) y el menú de
 * {@link FormularioNombre}: un campo de texto y dos botones (<i>Comenzar</i> y <i>Volver</i>).
 * La letra del campo es la fuente <b>Pixeloid Mono</b> a 20 puntos, cargada desde
 * {@code /fuente/PixeloidMono.ttf} con {@link Font#createFont(int, java.io.InputStream)}.
 *
 * <p><b>Validaciones del nombre</b> (se hacen al pulsar <i>Comenzar</i> o Enter):
 * <ul>
 * <li>No puede estar vacío (se usa {@code trim()} para ignorar espacios al inicio y al final).</li>
 * <li>Máximo 12 caracteres.</li>
 * <li>No puede contener el símbolo {@code ;}, porque el historial se guarda en un CSV separado por punto y coma
 * y ese carácter rompería el archivo.</li>
 * </ul>
 * Si el nombre es válido llama a {@link MVC.controlador.Juego#comenzar(String, VentanaPrincipal)}, que
 * crea el controlador y arranca la partida. Si no se puede leer el historial muestra un mensaje de error.
 *
 * <p><b>Capa MVC:</b> Vista (pero entrega el nombre al controlador).
 */
public class PanelNombre extends JPanel {

    /**
     * Imagen de fondo de la pantalla de nombre.
     */
    private Image fondo;

    /**
     * Construye la pantalla: carga el fondo, coloca el menú en (204, 264) con tamaño 392x204, aplica la
     * fuente al campo de texto y conecta los botones y la tecla Enter.
     *
     * @param ventana ventana principal, usada para volver a la portada y para iniciar la partida
     * @throws RuntimeException si no se puede cargar la fuente (archivo dañado o no encontrado)
     */
    public PanelNombre(VentanaPrincipal ventana) {

        fondo = new ImageIcon(getClass().getResource("/imagenes/menu/NOMBRE/Pantalla_Nombre_fondo_1.png")).getImage();

        setPreferredSize(new Dimension(800, 600));
        setLayout(null);

        FormularioNombre formulario = new FormularioNombre();
        JPanel panelFormulario = formulario.obtenerPanelPrincipal();
        panelFormulario.setBounds(204, 264, 392, 204);
        add(panelFormulario);

        try (InputStream archivo = getClass().getResourceAsStream("/fuente/PixeloidMono.ttf")) {
            Font fuente = Font.createFont(Font.TRUETYPE_FONT, archivo).deriveFont(20f);
            formulario.obtenerCampoNombre().setFont(fuente);
        } catch (FontFormatException | IOException error) {
            throw new RuntimeException(error);
        }

        formulario.obtenerBotonVolver().addActionListener(e -> ventana.mostrar(new PanelPortada(ventana)));

        formulario.obtenerBotonComenzar().addActionListener(e -> {

            String nombre = formulario.obtenerCampoNombre().getText().trim();

            if (nombre.isEmpty()) {

                JOptionPane.showMessageDialog(this, "Escribe tu nombre para comenzar");

            } else if (nombre.length() > 12) {

                JOptionPane.showMessageDialog(this, "El nombre puede tener maximo 12 caracteres");


            } else if (nombre.contains(";")) {

                JOptionPane.showMessageDialog(this, "El nombre no puede tener el simbolo ;");

            } else {

                try {
                    Juego.comenzar(nombre, ventana);
                } catch (IOException error) {
                    JOptionPane.showMessageDialog(this, "No se pudo cargar el historial: " + error.getMessage());
                }
            }


        });

        formulario.obtenerCampoNombre().addActionListener(e -> formulario.obtenerBotonComenzar().doClick());


    }

    /**
     * Dibuja la imagen de fondo desde la esquina (0, 0).
     *
     * @param g contexto gráfico entregado por Swing para dibujar
     */
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);
        g.drawImage(fondo, 0, 0, this);


    }


}
