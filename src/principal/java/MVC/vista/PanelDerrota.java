package MVC.vista;

import javax.swing.*;
import java.awt.*;

/**
 * Pantalla que se muestra cuando el jugador <b>pierde</b> la partida (fin de partida).
 *
 * <p>Es la contraparte de {@link PanelVictoria}: también extiende {@link PanelResultado} e implementa
 * sus tres métodos abstractos, pero con fondo de <b>4 cuadros</b> ({@code Fin_partida_fondo_1..4.png}) y
 * mostrando la palabra "DERROTA". Esa diferencia es un ejemplo de <b>polimorfismo</b>: el mismo método
 * ({@link #mostrarResultado}) hace cosas distintas según la clase hija.
 *
 * <p>El temporizador de 160 ms se inicia en {@link #addNotify()} y se detiene en {@link #removeNotify()}.
 *
 * <p><b>Capa MVC:</b> Vista.
 */
public class PanelDerrota extends PanelResultado {

    /**
     * Los 4 cuadros de la animación del fondo de derrota.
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
     * Formulario con los datos del resultado, la clasificación y el botón.
     */
    private FormularioDerrota formulario;

    /**
     * Carga los 4 fondos, crea el temporizador (sin iniciarlo), coloca el formulario en (244, 204) con
     * tamaño 338x278 y programa el botón para volver a la portada.
     *
     * @param ventana ventana principal, usada para volver a la portada
     */
    public PanelDerrota(VentanaPrincipal ventana) {

        for (int i = 0; i < 4; i++) {
            fondos[i] = new ImageIcon(getClass().getResource("/imagenes/menu/FIN_PARTIDA/Fin_partida_fondo_" + (i + 1) + ".png")).getImage();
        }


        temporizador = new Timer(160, e -> {

            indice = (indice + 1) % fondos.length;

            repaint();

        });

        setPreferredSize(new Dimension(800, 600));
        setLayout(null);

        formulario = new FormularioDerrota();
        JPanel panelFormulario = formulario.obtenerPanelPrincipal();
        panelFormulario.setBounds(244, 204, 338, 286);
        add(panelFormulario);

        formulario.obtenerBotonVolverInicio().addActionListener(e -> ventana.mostrar(new PanelPortada(ventana)));
        darEstiloHistorial(formulario.obtenerBotonHistorial(), formulario.obtenerBotonVolverInicio());
        formulario.obtenerBotonHistorial().addActionListener(e -> ventana.mostrarHistorial());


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
     * Muestra los datos de la partida perdida: nombre, la palabra "DERROTA", el puntaje en 5 dígitos
     * ({@code %05d}) y el tiempo en formato {@code mm:ss}.
     *
     * @param nombre   nombre del jugador
     * @param puntaje  puntos obtenidos
     * @param segundos duración de la partida, en segundos
     */
    @Override
    public void mostrarResultado(String nombre, int puntaje, int segundos) {
        String puntajeTexto = String.format("%05d", puntaje);
        String tiempoTexto = String.format("%02d:%02d", segundos/60, segundos % 60);

        formulario.establecerDatos(nombre, "DERROTA", puntajeTexto, tiempoTexto);


    }

    /**
     * Escribe una fila de la clasificación, convirtiendo puntaje y tiempo a texto.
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

        formulario.ponerFilaClasificacion(fila,nombre,puntajeTexto,tiempoTexto);

    }

    /**
     * Vacía una fila de la clasificación.
     *
     * @param fila número de la fila que se debe vaciar
     */
    @Override
    public void limpiarFilaClasificacion(int fila){

        formulario.ponerFilaClasificacion(fila,"","","");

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
