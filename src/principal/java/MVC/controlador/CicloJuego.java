package MVC.controlador;

import MVC.vista.PanelJuego;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.io.IOException;

public class CicloJuego {
    private final ControladorJuego controlador;
    private final PanelJuego panel;
    private final Timer refresco;
    private Thread hilo;

    public CicloJuego(ControladorJuego controlador, PanelJuego panel) {
        this.controlador = controlador;
        this.panel = panel;
        refresco = new Timer(16, evento -> panel.repaint());
    }

    public void iniciar() {
        synchronized (controlador.obtenerNivel()) {
            if (hilo != null) return;
            hilo = new Thread(this::ejecutar, "Logica del juego");
            hilo.start();
        }
        refresco.start();
    }

    public void detener() {
        refresco.stop();
        synchronized (controlador.obtenerNivel()) {
            if (hilo != null) hilo.interrupt();
            hilo = null;
        }
    }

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
