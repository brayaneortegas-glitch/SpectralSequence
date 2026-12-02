package MVC.controlador;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

/** Traduce el teclado y la dirección del mando en órdenes para el jugador. */
public class ControladorEntrada extends KeyAdapter {
    /** Coordina las acciones de la partida actual. */
    private final ControladorJuego juego;
    /** Códigos de las teclas que siguen presionadas. */
    private final Set<Integer> pulsadas = new HashSet<>();
    /** Dirección horizontal indicada por el mando. */
    private int direccionMando;

    /**
     * Conecta los controles con la sesión activa.
     *
     * @param juego controlador de la sesión activa
     */
    public ControladorEntrada(ControladorJuego juego) {
        this.juego = juego;
    }

    @Override
    public void keyPressed(KeyEvent evento) {
        int tecla = evento.getKeyCode();
        if (!pulsadas.add(tecla)) return;
        switch (tecla) {
            case KeyEvent.VK_ESCAPE -> juego.enviarOrden(juego::alternarPausa);
            case KeyEvent.VK_SPACE, KeyEvent.VK_W -> juego.enviarOrden(juego::saltar);
            case KeyEvent.VK_J -> juego.enviarOrden(juego::disparar);
            case KeyEvent.VK_K -> juego.enviarOrden(juego::activarPoder);
        }
        actualizarDireccion();
    }

    @Override
    public void keyReleased(KeyEvent evento) {
        pulsadas.remove(evento.getKeyCode());
        actualizarDireccion();
    }

    /** Borra las teclas retenidas y actualiza el movimiento del jugador. */
    public void soltarTeclas() {
        pulsadas.clear();
        actualizarDireccion();
    }

    /** Combina las teclas y el mando para determinar la dirección horizontal. */
    private void actualizarDireccion() {
        int direccionTeclado = 0;
        if (pulsadas.contains(KeyEvent.VK_A) || pulsadas.contains(KeyEvent.VK_LEFT)) direccionTeclado--;
        if (pulsadas.contains(KeyEvent.VK_D) || pulsadas.contains(KeyEvent.VK_RIGHT)) direccionTeclado++;
        int direccion = Math.clamp(direccionTeclado + direccionMando, -1, 1);
        juego.enviarOrden(() -> juego.mover(direccion));
    }

    /**
     * Registra la posición horizontal recibida del mando.
     *
     * @param direccion menos uno para izquierda, cero para detenerse y uno para derecha
     */
    public void actualizarDireccionMando(int direccion) {
        if (direccionMando == direccion) {
            return;
        }

        direccionMando = direccion;
        actualizarDireccion();
    }
}
