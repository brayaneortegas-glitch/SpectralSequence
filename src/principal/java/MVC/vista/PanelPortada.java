package MVC.vista;

import javax.swing.*;
import java.awt.*;

/**
 * Pantalla principal (portada) del juego: es la primera que se ve al abrir la aplicación.
 *
 * <p>Muestra un fondo <b>animado</b> y el menú de {@link FormularioPortada} con cuatro botones:
 * <i>Nueva partida</i> ({@link PanelNombre}), <i>Instrucciones</i> ({@link PanelInstrucciones}),
 * <i>Clasificación</i> (la tabla de puntajes) y <i>Salir</i> (cierra el programa con {@code System.exit(0)}).
 * También dibuja el logo de la Universidad Autónoma de Manizales en la esquina superior izquierda.
 *
 * <p><b>Cómo se anima el fondo:</b> hay 4 imágenes ({@code Portada_Oscura_fondo_1..4.png}) y un
 * {@link Timer} de Swing que cada 160 ms avanza el índice con {@code (indice + 1) % 4} y llama a
 * {@code repaint()}. El operador {@code %} hace que después de la imagen 4 se vuelva a la 1.
 *
 * <p>El temporizador solo corre mientras el panel está en pantalla: se inicia en
 * {@link #addNotify()} y se detiene en {@link #removeNotify()}, así no consume recursos cuando
 * el jugador está en otra pantalla.
 *
 * <p><b>Capa MVC:</b> Vista.
 */
public class PanelPortada extends JPanel {

    /**
     * Los 4 cuadros de la animación del fondo.
     */
    private Image[] fondos = new Image[4];
    /**
     * Cuadro de la animación que se está mostrando (0 a 3).
     */
    private int indice = 0;
    /**
     * Temporizador de Swing ({@code javax.swing.Timer}) que cambia el cuadro cada 160 ms.
     */
    private Timer temporizador;
    /**
     * Logo de la universidad ({@code Logo_UAM.png}), dibujado en la esquina superior izquierda.
     */
    private Image logo = new ImageIcon(getClass().getResource("/imagenes/menu/PORTADA/Logo_UAM.png")).getImage();

    /**
     * Carga las imágenes, crea el temporizador de la animación, coloca el menú en (32, 364) con
     * tamaño 736x96 y conecta cada botón con su acción.
     *
     * @param ventana ventana principal, usada para cambiar a las otras pantallas
     */
    public PanelPortada(VentanaPrincipal ventana) {

        for (int i = 0; i < 4; i++) {
            fondos[i] = new ImageIcon(getClass().getResource("/imagenes/menu/PORTADA/Portada_Oscura_fondo_" + (i + 1) + ".png")).getImage();
        }

        temporizador = new Timer(160, e -> {

            indice = (indice + 1) % fondos.length;

            repaint();

        });


        setPreferredSize(new Dimension(800, 600));
        setLayout(null);

        FormularioPortada formulario = new FormularioPortada();
        JPanel panelFormulario = formulario.obtenerPanelPrincipal();
        panelFormulario.setBounds(32, 364, 736, 96);
        add(panelFormulario);

        formulario.obtenerBotonNueva().addActionListener(e -> ventana.mostrar(new PanelNombre(ventana)));
        formulario.obtenerBotonInstrucciones().addActionListener(e -> ventana.mostrar(new PanelInstrucciones(ventana)));
        formulario.obtenerBotonSalir().addActionListener(e -> System.exit(0));
        formulario.obtenerBotonClasificacion().addActionListener(e -> ventana.mostrarClasificacion());


    }

    /**
     * Se ejecuta automáticamente cuando el panel se agrega a una ventana: arranca la animación del fondo.
     */
    @Override
    public void addNotify() {
        super.addNotify();
        temporizador.start();
    }

    /**
     * Se ejecuta automáticamente cuando el panel sale de la ventana: detiene el temporizador para
     * no seguir animando una pantalla que ya no se ve.
     */
    @Override
    public void removeNotify() {
        temporizador.stop();
        super.removeNotify();
    }

    /**
     * Dibuja la portada: primero el cuadro actual del fondo; luego un rectángulo de color
     * (5, 4, 6) en (14, 14) de 90x94, que tapa el logo "de ejemplo" que traían las imágenes de fondo;
     * y encima el logo de la universidad en (21, 20) con tamaño 77x80.
     *
     * @param g contexto gráfico entregado por Swing para dibujar
     */
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);
        g.drawImage(fondos[indice], 0, 0, this);
        g.setColor(new Color(5, 4, 6));
        g.fillRect(14, 14, 90, 94);
        g.drawImage(logo, 21, 20, 77, 80, this);


    }


}
