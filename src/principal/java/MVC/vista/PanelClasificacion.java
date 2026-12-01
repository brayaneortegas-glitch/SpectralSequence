package MVC.vista;

import javax.swing.*;
import java.awt.*;

/**
 * Pantalla de la <b>tabla de clasificación</b> (clasificación) que se abre desde la portada.
 *
 * <p>Dibuja un fondo animado de 4 cuadros ({@code Clasificacion_fondo_1..4.png}) con un {@link Timer} de
 * 160 ms, y encima el menú de {@link FormularioClasificacion}, que tiene 3 filas (nombre, puntos y tiempo)
 * y un botón <i>Volver</i>.
 *
 * <p><b>Detalle importante:</b> aunque tiene los mismos métodos que {@link PanelResultado}, esta clase
 * extiende directamente de {@link JPanel}. Además, a diferencia de {@link PanelPortada}, su temporizador
 * se inicia en el constructor ({@code temporizador.start()}) y se detiene al pulsar <i>Volver</i>, no con
 * {@code addNotify}/{@code removeNotify}.
 *
 * <p><b>Capa MVC:</b> Vista. Los datos del ranking los pide {@link VentanaPrincipal#mostrarClasificacion()}.
 */
public class PanelClasificacion extends JPanel {

    /**
     * Los 4 cuadros de la animación del fondo.
     */
    private Image[] fondos = new Image[4];
    /**
     * Cuadro de la animación que se está mostrando (0 a 3).
     */
    private int indice = 0;
    /**
     * Temporizador que cambia el cuadro del fondo cada 160 ms.
     */
    private Timer temporizador;
    /**
     * Formulario con las 3 filas de la tabla y el botón Volver.
     */
    private FormularioClasificacion formulario;


    /**
     * Carga los 4 fondos, crea e inicia el temporizador, coloca el formulario en (206, 256) con tamaño
     * 388x265 y programa el botón <i>Volver</i> (detiene el temporizador y vuelve a la portada).
     *
     * @param ventana ventana principal, usada para volver a la portada
     */
    public PanelClasificacion(VentanaPrincipal ventana) {

        for (int i = 0; i < 4; i++) {

            fondos[i] = new ImageIcon(getClass().getResource("/imagenes/menu/CLASIFICACION/Clasificacion_fondo_" + (i + 1) + ".png")).getImage();

        }

        temporizador = new Timer(160, e -> {

            indice = (indice + 1) % fondos.length;

            repaint();

        });

        temporizador.start();



        setPreferredSize(new Dimension(800, 600));
        setLayout(null);

        formulario = new FormularioClasificacion();
        JPanel panelFormulario = formulario.obtenerPanelPrincipal();
        panelFormulario.setBounds(206, 256, 388, 265);
        add(panelFormulario);

        formulario.obtenerBotonVolver().addActionListener(e -> {

            temporizador.stop();
            ventana.mostrar(new PanelPortada(ventana));


        });


    }

    /**
     * Escribe una fila de la tabla. Convierte los números a texto: el puntaje con 5 dígitos rellenando con
     * ceros ({@code %05d}, por ejemplo 200 se ve como {@code 00200}) y el tiempo como minutos:segundos
     * ({@code %02d:%02d}, por ejemplo 85 s se ve como {@code 01:25}). Los minutos salen de {@code segundos / 60}
     * y los segundos sobrantes de {@code segundos % 60}.
     *
     * @param fila     número de la fila (1, 2 o 3)
     * @param nombre   nombre del jugador
     * @param puntaje  puntos del jugador
     * @param segundos tiempo del jugador, en segundos
     */
    public void  mostrarFilaClasificacion(int fila, String nombre, int puntaje, int segundos){

        String puntajeTexto = String.format("%05d", puntaje);
        String tiempoTexto = String.format("%02d:%02d", segundos / 60, segundos % 60);

        formulario.ponerFilaClasificacion(fila, nombre, puntajeTexto, tiempoTexto);

    }

    /**
     * Deja vacía una fila de la tabla (texto vacío en nombre, puntos y tiempo).
     *
     * @param fila número de la fila que se debe vaciar (1, 2 o 3)
     */
    public void limpiarFilaClasificacion(int fila){

        formulario.ponerFilaClasificacion(fila, "", "","");


    }










    /**
     * Dibuja el cuadro actual del fondo desde la esquina (0, 0).
     *
     * @param g contexto gráfico entregado por Swing para dibujar
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.drawImage(fondos[indice], 0, 0, this);

    }


}
