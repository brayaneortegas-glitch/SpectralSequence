package MVC.vista;

import javax.swing.*;
import java.awt.*;

/**
 * Pantalla de instrucciones del juego. Tiene <b>dos páginas</b>, cada una es una imagen de fondo
 * distinta ({@code Instrucciones_p1_fondo_1.png} e {@code Instrucciones_p2_fondo_1.png}).
 *
 * <p>Debajo de la imagen se coloca el menú de {@link FormularioInstrucciones} con tres botones:
 * <i>Anterior</i>, <i>Siguiente</i> y <i>Volver</i>. En la página 1 solo se ve <i>Siguiente</i>;
 * en la página 2 solo se ve <i>Anterior</i>. <i>Volver</i> regresa a la {@link PanelPortada}.
 *
 * <p>El cambio de página funciona así: se cambia la variable {@code pagina} (0 o 1), se
 * muestran/ocultan los botones y se llama a {@code repaint()}, que obliga a Swing a ejecutar de
 * nuevo {@link #paintComponent(Graphics)} y dibujar la imagen de la nueva página.
 *
 * <p><b>Capa MVC:</b> Vista.
 */
public class PanelInstrucciones extends JPanel {

    /**
     * Las dos imágenes de fondo: posición 0 = página 1, posición 1 = página 2.
     */
    private Image[] fondos = new Image[2];
    /**
     * Página que se está mostrando: 0 (primera) o 1 (segunda). Decide cuál imagen se dibuja.
     */
    private int pagina = 0;


    /**
     * Carga las dos imágenes, fija el tamaño 800x600, coloca el menú en (80, 524) con tamaño 640x40
     * y asigna a cada botón lo que debe hacer (cambiar de página o volver a la portada).
     *
     * @param ventana ventana principal, usada para volver a la portada
     */
    public PanelInstrucciones(VentanaPrincipal ventana) {

        fondos[0] = new ImageIcon(getClass().getResource("/imagenes/menu/INSTRUCCIONES/Instrucciones_p1_fondo_1.png")).getImage();
        fondos[1] = new ImageIcon(getClass().getResource("/imagenes/menu/INSTRUCCIONES/Instrucciones_p2_fondo_1.png")).getImage();

        setPreferredSize(new Dimension(800, 600));
        setLayout(null);

        FormularioInstrucciones formulario = new FormularioInstrucciones();
        JPanel panelFormulario = formulario.obtenerPanelPrincipal();
        panelFormulario.setBounds(80, 524, 640, 40);
        add(panelFormulario);

        formulario.obtenerBotonAnterior().setVisible(false);

        formulario.obtenerBotonVolver().addActionListener(e -> ventana.mostrar(new PanelPortada(ventana)));

        formulario.obtenerBotonSiguiente().addActionListener(e -> {

            pagina = 1;
            formulario.obtenerBotonSiguiente().setVisible(false);
            formulario.obtenerBotonAnterior().setVisible(true);
            repaint();
        });

        formulario.obtenerBotonAnterior().addActionListener(e -> {

            pagina = 0;
            formulario.obtenerBotonSiguiente().setVisible(true);
            formulario.obtenerBotonAnterior().setVisible(false);
            repaint();
        });


    }

    /**
     * Dibuja la imagen de la página actual ({@code fondos[pagina]}) desde la esquina (0, 0).
     *
     * @param g contexto gráfico entregado por Swing para dibujar
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(fondos[pagina], 0, 0, this);
    }


}
