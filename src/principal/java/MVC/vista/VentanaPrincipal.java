package MVC.vista;

import MVC.controlador.ControladorJuego;
import MVC.controlador.GestorAudio;
import MVC.controlador.ControladorResultados;
import MVC.modelo.partida.RegistroPartida;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.List;

/**
 * Ventana principal del juego (extiende {@link JFrame}). Es la <b>única ventana</b> de la aplicación:
 * todas las pantallas (portada, nombre, juego, resultado, etc.) son {@link JPanel} que se van
 * intercambiando dentro de ella con {@link #mostrar(JPanel)}.
 *
 * <p>Responsabilidades:
 * <ul>
 * <li>Crear la ventana con título "Spectral Sequence", tamaño fijo (no se puede redimensionar) y
 * centrada en la pantalla.</li>
 * <li>Ser la dueña del {@link GestorAudio}: arranca la música de la portada, la cambia según la pantalla
 * y lo cierra al cerrar la ventana.</li>
 * <li>Decidir qué pantalla de fin de partida mostrar (victoria o derrota).</li>
 * <li>Cargar los tres mejores puntajes para la pantalla de clasificación.</li>
 * </ul>
 *
 * <p><b>Capa MVC:</b> Vista. Se comunica con el controlador ({@link ControladorJuego},
 * {@link GestorAudio}) y con el modelo ({@link ControladorResultados}, {@link RegistroPartida}).
 */
public class VentanaPrincipal extends JFrame {
    /** Consulta los datos que se muestran al abrir el historial o la clasificación. */
    private final ControladorResultados resultados = new ControladorResultados();

    /**
     * Gestor de música y efectos de sonido. Es {@code final}: se crea una sola vez y no se reemplaza.
     */
    private final GestorAudio audio = new GestorAudio();

    /**
     * Entrega el gestor de audio para que el controlador del juego pueda reproducir efectos y música.
     *
     * @return el gestor de audio de la ventana
     */
    public GestorAudio obtenerAudio() {
        return audio;
    }

    /**
     * Construye la ventana: pone el título, hace que al cerrar se termine el programa
     * ({@code EXIT_ON_CLOSE}), registra un {@link WindowAdapter} que cierra el audio al cerrar,
     * impide cambiar el tamaño, agrega la {@link PanelPortada}, ajusta el tamaño con {@code pack()},
     * la centra en pantalla y pone la música {@code portada.mp3}.
     */
    public VentanaPrincipal() {

        setTitle("Spectral Sequence");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            /**
             * Se ejecuta cuando el usuario cierra la ventana: libera los recursos del audio.
             */
            @Override
            public void windowClosing(WindowEvent evento) {
                audio.close();
            }
        });
        setResizable(false);
        add(new PanelPortada(this));
        pack();
        setLocationRelativeTo(null);
        audio.musica("portada.mp3");

    }

    /**
     * Muestra la pantalla de fin de partida. Pide al controlador que finalice la partida (esto guarda el
     * registro y devuelve el resultado) y arma el panel de victoria o derrota con los tres mejores puntajes.
     *
     * @param controlador controlador de la partida que acaba de terminar
     * @throws IOException si no se puede guardar o leer el historial de partidas
     */
    public void mostrarFinPartida(ControladorJuego controlador) throws IOException {
        RegistroPartida resultado = controlador.finalizarPartida();
        mostrar(crearPanelResultado(this, resultado, controlador.obtenerTresMejores()));
    }

    /**
     * Abre la pantalla de clasificación desde la portada. Carga el historial, toma los tres mejores
     * registros y los escribe en las filas 1 a 3; si hay menos de tres, las filas que sobran se limpian.
     * Si falla la lectura del archivo, deja las tres filas vacías en lugar de cerrar el juego.
     *
     * <p>Nota: se usa {@code fila - 1} porque las filas de pantalla empiezan en 1 pero los índices de la
     * lista empiezan en 0.
     */
    public void mostrarClasificacion() {

        PanelClasificacion panel = new PanelClasificacion(this);


        try {
            List<RegistroPartida> mejores = resultados.cargarClasificacion();
            for (int fila = 1; fila <= 3; fila++) {

                if (fila <= mejores.size()) {

                    RegistroPartida registro = mejores.get(fila - 1);
                    panel.mostrarFilaClasificacion(fila, registro.nombre(), registro.puntaje(), registro.segundos());

                } else {

                    panel.limpiarFilaClasificacion(fila);

                }

            }
        } catch (IOException error) {

            for (int fila = 1; fila <= 3; fila++) {

                panel.limpiarFilaClasificacion(fila);

            }
        }
        mostrar(panel);

    }

    /**
     * Abre la pantalla con el historial completo de partidas, la más reciente primero.
     * Si no se puede leer el archivo, muestra la tabla vacía.
     */
    public void mostrarHistorial(){

        List<RegistroPartida> registros;
        try {
            registros = resultados.cargarHistorial();
        } catch (IOException error) {
            System.out.println("No se pudo cargar el historial");
            registros = List.of();
        }
        mostrar(new PanelHistorial(this, registros));
    }

    /**
     * Fábrica de pantallas de resultado: según {@code resultado.victoria()} crea una {@link PanelVictoria}
     * o una {@link PanelDerrota}, le pasa los datos de la partida y llena las 3 filas de clasificación
     * (limpiando las que no tengan registro).
     *
     * <p>El tipo que devuelve es {@link PanelResultado} (la clase padre): quien llama no necesita saber
     * cuál de las dos hijas se creó. Es el ejemplo más claro de <b>polimorfismo</b> en la vista.
     *
     * @param ventana   ventana principal, necesaria para el botón de volver al inicio
     * @param resultado registro de la partida que terminó
     * @param mejores   lista con los mejores registros (hasta 3)
     * @return el panel de victoria o derrota ya con los datos cargados
     */
    public static PanelResultado crearPanelResultado(VentanaPrincipal ventana, RegistroPartida resultado,
                                                     List<RegistroPartida> mejores) {
        PanelResultado panel;
        if (resultado.victoria()) {
            panel = new PanelVictoria(ventana);
        } else {
            panel = new PanelDerrota(ventana);
        }
        panel.mostrarResultado(resultado.nombre(), resultado.puntaje(), resultado.segundos());

        for (int fila = 1; fila <= 3; fila++) {
            if (fila <= mejores.size()) {
                RegistroPartida registro = mejores.get(fila - 1);
                panel.mostrarFilaClasificacion(fila, registro.nombre(), registro.puntaje(), registro.segundos());
            } else {
                panel.limpiarFilaClasificacion(fila);
            }
        }
        return panel;
    }

    /**
     * Cambia la pantalla que muestra la ventana y ajusta la música.
     *
     * <p>Reglas de audio:
     * <ul>
     * <li>Si el panel es el {@link PanelJuego}: detiene todo el audio y pone {@code partida.mp3}.</li>
     * <li>Si es un menú (portada, nombre, etc.): si venía del juego o de un resultado detiene todo el audio, y pone
     * {@code portada.mp3}.</li>
     * <li>Si es una pantalla de resultado ({@link PanelResultado}): no cambia la música.</li>
     * </ul>
     * Luego pone el panel como contenido ({@code setContentPane}), ajusta el tamaño ({@code pack}),
     * y vuelve a validar y repintar para que se vea el cambio.
     *
     * @param panel pantalla que se debe mostrar
     */
    public void mostrar(JPanel panel) {
        if (panel instanceof PanelJuego) {
            audio.detenerTodo();
            audio.musica("partida.mp3");
        } else if (!(panel instanceof PanelResultado)) {
            if (getContentPane() instanceof PanelJuego || getContentPane() instanceof PanelResultado) {
                audio.detenerTodo();
            }
            audio.musica("portada.mp3");
        }
        setContentPane(panel);
        pack();
        revalidate();
        repaint();
    }

}
