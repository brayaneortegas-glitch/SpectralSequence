package MVC.controlador;

import com.studiohartman.jamepad.Configuration;
import com.studiohartman.jamepad.ControllerManager;
import com.studiohartman.jamepad.ControllerState;

import javax.swing.*;
import java.awt.*;

/**
 * Traduce la entrada del primer mando conectado en órdenes para el juego.
 * Consulta su estado con un temporizador de Swing y detecta nuevas pulsaciones.
 *
 * @author Brayan Estiven Ortega Soto
 */
public class ControladorMando {
    private static final float RANGO_MUERTO = 0.25f;
    private static final float RANGO_RT = 0.5f;

    private final ControladorJuego controladorJuego;
    private final ControladorEntrada controladorEntrada;
    private final JComponent componente;
    private final Timer temporizador;

    private ControllerManager mandos;

    private boolean aAnterior;
    private boolean lbAnterior;
    private boolean startAnterior;
    private boolean rtAnterior;

    /**
     * Crea el adaptador del mando y su temporizador, sin iniciar la lectura.
     *
     * @param controladorJuego controlador que recibe las órdenes del mando
     * @param controladorEntrada controlador que combina la dirección del mando con las demás entradas
     * @param componente componente usado para comprobar el foco de la ventana
     */
    public ControladorMando(ControladorJuego controladorJuego, ControladorEntrada controladorEntrada, JComponent componente) {
        this.controladorJuego = controladorJuego;
        this.controladorEntrada = controladorEntrada;
        this.componente = componente;

        temporizador = new Timer(16, e -> actualizar());
    }

    /**
     * Inicializa la biblioteca del mando e inicia su consulta cada 16 milisegundos.
     * Si ya está iniciado no hace cambios; informa por consola los fallos de inicialización.
     */
    public void iniciar() {
        if (mandos != null) return;

        try {
            ControllerManager gestor = new ControllerManager(
                    new Configuration(), "/bd_mando/gamecontrollerdb.txt");
            gestor.initSDLGamepad();
            mandos = gestor;
            temporizador.start();
        } catch (RuntimeException | LinkageError error) {
            System.err.println(
                    "No se pudo iniciar el mando: " + error.getMessage());
        }
    }

    /**
     * Lee el mando y actualiza la dirección; envía órdenes al detectar nuevas pulsaciones.
     * Anula el movimiento si el mando se desconecta o la ventana pierde el foco.
     */
    private void actualizar() {
        ControllerState estado = mandos.getState(0);
        Window ventana = SwingUtilities.getWindowAncestor(componente);

        if (!estado.isConnected) {
            controladorEntrada.actualizarDireccionMando(0);
            recordarBotones(false, false, false, false);
            return;
        }

        boolean rt = estado.rightTrigger > RANGO_RT;

        if (ventana == null || !ventana.isFocused()) {
            controladorEntrada.actualizarDireccionMando(0);
            recordarBotones(estado.a, estado.lb, estado.start, rt);
            return;
        }

        boolean izquierda = estado.dpadLeft
                || estado.leftStickX < -RANGO_MUERTO;

        boolean derecha = estado.dpadRight
                || estado.leftStickX > RANGO_MUERTO;

        int direccion = (derecha ? 1 : 0) - (izquierda ? 1 : 0);
        controladorEntrada.actualizarDireccionMando(direccion);

        if (estado.a && !aAnterior) {
            controladorJuego.enviarOrden(controladorJuego::saltar);
        }

        if (rt && !rtAnterior) {
            controladorJuego.enviarOrden(controladorJuego::disparar);
        }

        if (estado.lb && !lbAnterior) {
            controladorJuego.enviarOrden(controladorJuego::activarPoder);
        }

        if (estado.start && !startAnterior) {
            controladorJuego.enviarOrden(controladorJuego::alternarPausa);
        }

        recordarBotones(estado.a, estado.lb, estado.start, rt);
    }

    /**
     * Guarda el estado de los botones para detectar pulsaciones nuevas en la siguiente lectura.
     *
     * @param a estado actual del botón de salto
     * @param lb estado actual del botón de poder
     * @param start estado actual del botón de pausa
     * @param rt estado actual del gatillo de disparo
     */
    private void recordarBotones(
            boolean a, boolean lb, boolean start, boolean rt) {

        aAnterior = a;
        lbAnterior = lb;
        startAnterior = start;
        rtAnterior = rt;
    }

    /**
     * Detiene la consulta, restablece la entrada y libera los recursos del mando.
     */
    public void detener() {
        temporizador.stop();
        controladorEntrada.actualizarDireccionMando(0);
        recordarBotones(false, false, false, false);

        if (mandos != null) {
            mandos.quitSDLGamepad();
            mandos = null;
        }
    }

}
