package MVC.vista;

import javax.swing.*;
import java.awt.*;

/**
 * Pantalla de pausa que se dibuja <b>encima</b> del juego cuando el jugador pausa la partida.
 *
 * <p>Tiene un tamaño de 800x600 (igual que la ventana), usa un diseño nulo ({@code setLayout(null)})
 * para ubicar el menú con coordenadas exactas y es transparente ({@code setOpaque(false)}),
 * de modo que se ve el juego detrás. Sobre ella se pinta la imagen {@code Pausa_capa.png}.
 *
 * <p>Los botones del menú los crea el diseñador de IntelliJ en {@link FormularioPausa}. Esta clase
 * solo los coloca y les asigna el comportamiento. De los cinco botones del formulario, aquí se
 * usan dos: <i>Continuar</i> y <i>Volver al inicio</i>. Los demás (Instrucciones, Punto de control
 * y Reiniciar) se ocultan con {@code setVisible(false)}.
 *
 * <p>La acción de <i>Continuar</i> no se define aquí: este panel entrega el botón con
 * {@link #obtenerBotonContinuar()} y es otra clase (la que controla el juego) quien le pone la acción.
 *
 * <p><b>Capa MVC:</b> Vista.
 */
public class PanelPausa extends JPanel {

    /**
     * Imagen de fondo de la pausa ({@code /imagenes/menu/PAUSA/Pausa_capa.png}), se dibuja en {@link #paintComponent(Graphics)}.
     */
    private Image capa;
    /**
     * Botón "Continuar" tomado del formulario. Se guarda para poder entregarlo con {@link #obtenerBotonContinuar()}.
     */
    private JButton botonContinuar;

    /**
     * Construye la pantalla de pausa: carga la imagen, fija el tamaño y transparencia, coloca el
     * menú del formulario en la posición (232, 263) con tamaño 336x160 y conecta los botones.
     *
     * <p>El botón <i>Volver al inicio</i> pide a la ventana que muestre una nueva {@link PanelPortada}.
     *
     * @param ventana ventana principal, usada para cambiar de pantalla al volver al inicio
     */
    public PanelPausa(VentanaPrincipal ventana) {

        capa = new ImageIcon(getClass().getResource("/imagenes/menu/PAUSA/Pausa_capa.png")).getImage();

        setPreferredSize(new Dimension(800, 600));
        setLayout(null);
        setOpaque(false);

        FormularioPausa Formulario = new FormularioPausa();
        JPanel panelPrincipal = Formulario.obtenerPanelPrincipal();
        panelPrincipal.setBounds(232, 263, 336, 160);
        add(panelPrincipal);

        Formulario.obtenerBotonVolverInicio().addActionListener(e -> ventana.mostrar(new PanelPortada(ventana)));
        Formulario.obtenerBotonInstrucciones().setVisible(false);
        botonContinuar = Formulario.obtenerBotonContinuar();
        Formulario.obtenerBotonPuntoControl().setVisible(false);
        Formulario.obtenerBotonReiniciar().setVisible(false);


    }

    /**
     * Entrega el botón "Continuar" para que otra clase le asigne lo que debe pasar al reanudar.
     *
     * @return el botón Continuar del formulario de pausa
     */
    public JButton obtenerBotonContinuar(){

        return botonContinuar;

    }

    /**
     * Dibuja la imagen de la capa de pausa sobre el panel, empezando en la esquina (0, 0).
     * Primero llama a {@code super.paintComponent(g)} para que Swing haga su limpieza normal.
     *
     * @param g contexto gráfico entregado por Swing para dibujar
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(capa, 0, 0, this);


    }


}
