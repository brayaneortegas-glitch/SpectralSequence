package MVC.controlador;

import MVC.vista.PanelJuego;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.io.IOException;

/** Actualiza el nivel en un hilo y usa un temporizador de Swing para solicitar el dibujo. */
public class CicloJuego {
    /** Coordina las acciones de la partida actual. */
    private final ControladorJuego controlador;
    /** Contenedor donde se muestran los componentes de la pantalla. */
    private final PanelJuego panel;
    /** Temporizador de Swing que solicita redibujar el panel de juego. */
    private final Timer refresco;
    /** Hilo que actualiza el nivel mientras la partida está activa. */
    private Thread hilo;

    /**
     * Prepara el refresco de la vista sin arrancar el hilo.
     *
     * @param controlador controlador de la sesión activa
     * @param panel panel que se va a actualizar o recorrer
     */
    public CicloJuego(ControladorJuego controlador, PanelJuego panel) {
        this.controlador = controlador;
        this.panel = panel;
        refresco = new Timer(16, evento -> panel.repaint());
    }

    /** Arranca el hilo de lógica y el refresco si todavía están detenidos. */
    public void iniciar() {
        synchronized (controlador.obtenerNivel()) {
            if (hilo != null) return;
            hilo = new Thread(this::ejecutar, "Logica del juego");
            hilo.start();
        }
        refresco.start();
    }

    /** Detiene el refresco e interrumpe el hilo que actualiza el nivel. */
    public void detener() {
        refresco.stop();
        synchronized (controlador.obtenerNivel()) {
            if (hilo != null) hilo.interrupt();
            hilo = null;
        }
    }

    /** Mide el tiempo entre actualizaciones y avisa a la vista al terminar. */
    private void ejecutar() {
        Thread actual = Thread.currentThread();
        long anterior = System.nanoTime();
        try {
            while (true) {
                synchronized (controlador.obtenerNivel()) {
                    if (hilo != actual) return;
                    long ahora = System.nanoTime();
                    double segundos = (ahora - anterior) / 1_000_000_000.0;
                    anterior = ahora;
                    controlador.actualizar(Math.min(segundos, 0.1));
                    if (controlador.obtenerPartida().estaTerminada()) break;
                }
                Thread.sleep(16);
            }
            SwingUtilities.invokeLater(() -> mostrarResultado(actual, null));
        } catch (InterruptedException salida) {
            Thread.currentThread().interrupt();
        } catch (IOException error) {
            SwingUtilities.invokeLater(() -> mostrarResultado(actual, error));
        }
    }

    /**
     * Presenta el resultado en Swing y permite reintentar el guardado.
     *
     * @param terminado hilo que detectó el fin de la partida
     * @param error fallo de guardado, si lo hubo
     */
    private void mostrarResultado(Thread terminado, IOException error) {
        if (hilo != terminado) return;
        refresco.stop();
        while (hilo == terminado) {
            if (error != null) {
                JOptionPane.showMessageDialog(panel,
                        "Revisa el historial y pulsa Aceptar para reintentar.\n" + error.getMessage());
                if (hilo != terminado) return;
            }
            try {
                panel.mostrarFinPartida();
                return;
            } catch (IOException falloGuardado) {
                error = falloGuardado;
            }
        }
    }
}
