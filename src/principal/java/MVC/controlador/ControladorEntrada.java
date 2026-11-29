package MVC.controlador;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.HashSet;
import java.util.Set;

public class ControladorEntrada extends KeyAdapter {
    private final ControladorJuego juego;
    private final Set<Integer> pulsadas = new HashSet<>();
    private int direccionMando;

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

    public void soltarTeclas() {
        pulsadas.clear();
        actualizarDireccion();
    }

    private void actualizarDireccion() {
        int direccionTeclado = 0;
        if (pulsadas.contains(KeyEvent.VK_A) || pulsadas.contains(KeyEvent.VK_LEFT)) direccionTeclado--;
        if (pulsadas.contains(KeyEvent.VK_D) || pulsadas.contains(KeyEvent.VK_RIGHT)) direccionTeclado++;
        int direccion = Math.clamp(direccionTeclado + direccionMando, -1, 1);
        juego.enviarOrden(() -> juego.mover(direccion));
    }

    public void actualizarDireccionMando(int direccion) {
        if (direccionMando == direccion) {
            return;
        }

        direccionMando = direccion;
        actualizarDireccion();
    }
}
