package MVC.vista;

import javax.swing.*;
import java.awt.*;

/**
 * Pantalla que se muestra cuando el jugador <b>gana</b> la partida.
 *
 * <p>Es una hija de {@link PanelResultado}: implementa sus tres métodos abstractos
 * ({@link #mostrarResultado}, {@link #mostrarFilaClasificacion} y {@link #limpiarFilaClasificacion}).
 * Dibuja un fondo animado de <b>8 cuadros</b> ({@code Victoria_fondo_1..8.png}) con un {@link Timer} de 160 ms
 * y encima el menú de {@link FormularioVictoria}, que muestra los datos del jugador, la clasificación
 * y el botón <i>Volver al inicio</i>.
 *
 * <p>El temporizador se inicia en {@link #addNotify()} y se detiene en {@link #removeNotify()}.
 *
 * <p><b>Capa MVC:</b> Vista.
 */
public class PanelVictoria extends PanelResultado {

    /**
     * Los 8 cuadros de la animación del fondo de victoria.
     */
    private Image[] fondos = new Image[8];
    /**
     * Cuadro de la animación que se está mostrando (0 a 7).
     */
    private int indice = 0;
    /**
     * Temporizador que cambia el cuadro del fondo cada 160 ms.
     */
    private Timer temporizador;
    /**
     * Formulario con los datos del resultado, la clasificación y el botón.
     */
    private FormularioVictoria formulario;

    /**
     * Carga los 8 fondos, crea el temporizador (sin iniciarlo), coloca el formulario en (244, 204) con
     * tamaño 338x278 y programa el botón para volver a la portada.
     *
     * @param ventana ventana principal, usada para volver a la portada
     */
    public PanelVictoria(VentanaPrincipal ventana) {


        for (int i = 0; i < 8; i++) {
            fondos[i] = new ImageIcon(getClass().getResource("/imagenes/menu/VICTORIA/Victoria_fondo_" + (i + 1) + ".png")).getImage();
        }

        temporizador = new Timer(160, e -> {

            indice = (indice + 1) % fondos.length;

            repaint();

        });


        setPreferredSize(new Dimension(800, 600));
        setLayout(null);

        formulario = new FormularioVictoria();
        JPanel panelFormulario = formulario.obtenerPanelPrincipal();
        panelFormulario.setBounds(244, 204, 338, 286);
        add(panelFormulario);

        formulario.obtenerBotonVolverInicio().addActionListener(e -> ventana.mostrar(new PanelPortada(ventana)));
        darEstiloHistorial(formulario.obtenerBotonHistorial(), formulario.obtenerBotonVolverInicio());
        formulario.obtenerBotonHistorial().addActionListener(e -> ventana.mostrarHistorial());

    }

    /**
     * Muestra los datos de la partida ganada: nombre, la palabra "VICTORIA", el puntaje en 5 dígitos
     * ({@code %05d}) y el tiempo en formato {@code mm:ss}.
     *
     * @param nombre   nombre del jugador
     * @param puntaje  puntos obtenidos
     * @param segundos duración de la partida, en segundos
     */
    @Override
    public void mostrarResultado(String nombre, int puntaje, int segundos){

        String puntajeTexto = String.format("%05d",puntaje);
        String tiempoTexto = String.format("%02d:%02d", segundos / 60, segundos % 60);
        formulario.establecerDatos(nombre,"VICTORIA", puntajeTexto, tiempoTexto);




    }

    /**
     * Escribe una fila de la clasificación, convirtiendo puntaje y tiempo a texto como en
     * {@link #mostrarResultado}.
     *
     * @param fila     número de la fila (1, 2 o 3)
     * @param nombre   nombre del jugador de esa fila
     * @param puntaje  puntos de esa fila
     * @param segundos tiempo de esa fila, en segundos
     */
    @Override
    public void mostrarFilaClasificacion(int fila, String nombre, int puntaje, int segundos){

        String puntajeTexto = String.format("%05d", puntaje);
        String tiempoTexto = String.format("%02d:%02d", segundos/60, segundos % 60);

        formulario.establecerFilaClasificacion(fila,nombre,puntajeTexto,tiempoTexto);

    }


    /**
     * Vacía una fila de la clasificación.
     *
     * @param fila número de la fila que se debe vaciar
     */
    @Override
    public void limpiarFilaClasificacion(int fila){

        formulario.establecerFilaClasificacion(fila,"","","");

    }



    /**
     * Arranca la animación del fondo cuando el panel aparece en la ventana.
     */
    @Override
    public void addNotify() {
        super.addNotify();
        temporizador.start();
    }

    /**
     * Detiene la animación cuando el panel sale de la ventana.
     */
    @Override
    public void removeNotify() {
        temporizador.stop();
        super.removeNotify();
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
