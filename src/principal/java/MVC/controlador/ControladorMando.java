package MVC.controlador;

import com.studiohartman.jamepad.Configuration;
import com.studiohartman.jamepad.ControllerManager;
import com.studiohartman.jamepad.ControllerState;

import javax.swing.*;
import java.awt.*;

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

    public ControladorMando(ControladorJuego controladorJuego, ControladorEntrada controladorEntrada, JComponent componente) {
        this.controladorJuego = controladorJuego;
        this.controladorEntrada = controladorEntrada;
        this.componente = componente;

        temporizador = new Timer(16, e -> actualizar());
    }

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

    private void recordarBotones(
            boolean a, boolean lb, boolean start, boolean rt) {

        aAnterior = a;
        lbAnterior = lb;
        startAnterior = start;
        rtAnterior = rt;
    }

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
