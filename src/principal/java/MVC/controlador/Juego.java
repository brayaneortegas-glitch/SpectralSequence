package MVC.controlador;

import MVC.modelo.partida.GestorPartidas;
import MVC.modelo.partida.Partida;
import MVC.vista.PanelJuego;
import MVC.vista.VentanaPrincipal;
import java.io.IOException;

/** Prepara una sesión con el nombre elegido y muestra el nivel. */
public class Juego {
    /** Prepara la clase de ejecución. */
    public Juego() {
    }

    /**
     * Crea el controlador y muestra el nivel con el foco de teclado en el juego.
     *
     * @param nombre nombre escrito por el jugador
     * @param ventana ventana que presenta las pantallas
     * @throws IOException si falla el acceso al historial
     */
    public static void comenzar(String nombre, VentanaPrincipal ventana) throws IOException {
        ControladorJuego controlador = new ControladorJuego(new Partida(nombre), new GestorPartidas());
        controlador.iniciar();
        controlador.establecerAudio(ventana.obtenerAudio());
        PanelJuego panel = new PanelJuego(controlador, ventana);
        ventana.mostrar(panel);
        panel.requestFocusInWindow();
    }
}
