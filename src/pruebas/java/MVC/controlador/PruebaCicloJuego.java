package MVC.controlador;

import MVC.modelo.entidades.Enemigo;
import MVC.modelo.mundo.Nivel;
import MVC.modelo.objetos.ObjetoRecogible;
import MVC.modelo.partida.GestorPartidas;
import MVC.modelo.partida.Partida;
import MVC.vista.PanelDerrota;
import MVC.vista.PanelJuego;
import MVC.vista.PanelPortada;
import MVC.vista.PanelVictoria;
import MVC.vista.VentanaPrincipal;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.awt.event.KeyEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BooleanSupplier;

public class PruebaCicloJuego {
    private static final JPanel pantalla = new JPanel();
    private static PanelJuego panel;

    public static void main(String[] argumentos) throws Exception {
        Path archivo = Files.createTempFile("ciclo-", ".csv");
        try {
            SwingUtilities.invokeAndWait(pantalla::addNotify);
            ControladorJuego juego = comenzar(archivo);
            Nivel nivel = juego.obtenerNivel();
            Enemigo enemigo = nivel.obtenerEnemigos().get(0);
            double inicio;
            synchronized (nivel) {
                inicio = enemigo.obtenerX() - 120;
                nivel.obtenerJugador().establecerPosicion(inicio, enemigo.obtenerLimites().getMaxY()
                        - nivel.obtenerJugador().obtenerAlto());
            }
            tecla(KeyEvent.VK_D, true);
            tecla(KeyEvent.VK_J, true);
            esperar(nivel, () -> nivel.obtenerJugador().obtenerX() > inicio && !nivel.obtenerProyectiles().isEmpty(),
                    "Movimiento y disparo mientras el Spectrum persigue a Ian");
            esperar(nivel, () -> nivel.obtenerJugador().obtenerCargaPoder() > 0, "El disparo impacta durante el movimiento");
            tecla(KeyEvent.VK_J, false);
            tecla(KeyEvent.VK_D, false);
            for (int i = 0; i < 2; i++) {
                cambiarPausa(juego, true);
                double x;
                int segundos;
                synchronized (nivel) {
                    x = enemigo.obtenerX();
                    segundos = juego.obtenerPartida().obtenerSegundosJugados();
                }
                Thread.sleep(1100);
                synchronized (nivel) {
                    comprobar(enemigo.obtenerX() == x && juego.obtenerPartida().obtenerSegundosJugados() == segundos,
                            "El enemigo y el reloj deben detenerse al pausar");
                }
                cambiarPausa(juego, false);
            }
            for (int vidas = 2; vidas >= 0; vidas--) {
                int restantes = vidas;
                juego.enviarOrden(() -> nivel.obtenerJugador().morirPorPinchos());
                esperar(nivel, () -> juego.obtenerPartida().obtenerVidas() == restantes, "Registrar la muerte");
            }
            esperarPantalla(PanelDerrota.class);

            ControladorJuego segunda = comenzar(archivo);
            Nivel nuevo = segunda.obtenerNivel();
            long inicioReloj = System.nanoTime();
            esperar(nuevo, () -> segunda.obtenerPartida().obtenerSegundosJugados() >= 1, "La segunda partida avanza");
            comprobar(System.nanoTime() - inicioReloj > 800_000_000L, "El segundo reloj va al doble");

            Enemigo perseguidor = nuevo.obtenerEnemigos().get(0);
            double origen;
            synchronized (nuevo) {
                origen = perseguidor.obtenerX();
                nuevo.obtenerJugador().establecerPosicion(origen - 120, nuevo.obtenerJugador().obtenerY());
            }
            esperar(nuevo, () -> perseguidor.obtenerX() != origen, "El enemigo debe moverse antes de salir");
            SwingUtilities.invokeAndWait(() -> mostrar(new PanelPortada(null)));
            double alSalir = perseguidor.obtenerX();
            int tiempoSalida = segunda.obtenerPartida().obtenerSegundosJugados();
            Thread.sleep(1150);
            synchronized (nuevo) {
                comprobar(perseguidor.obtenerX() == alSalir && segunda.obtenerPartida().obtenerSegundosJugados() == tiempoSalida,
                        "El nivel debe quedar detenido en portada");
            }

            ControladorJuego tercera = comenzar(archivo);
            Nivel finalNivel = tercera.obtenerNivel();
            var jefe = finalNivel.obtenerArghon();
            tercera.enviarOrden(() -> finalNivel.obtenerJugador().establecerPosicion(jefe.obtenerX(),
                    jefe.obtenerLimitesImpacto().getMaxY() - finalNivel.obtenerJugador().obtenerAlto()));
            esperar(finalNivel, jefe::estaEnCombate, "Entrar al combate final");
            tercera.enviarOrden(() -> jefe.recibirDanio(jefe.obtenerSalud()));
            esperar(finalNivel, () -> finalNivel.obtenerObjetosRecogibles().stream()
                    .anyMatch(objeto -> objeto.obtenerTipo() == ObjetoRecogible.Tipo.EXODO), "Aparece el éxodo");
            tercera.enviarOrden(() -> {
                for (ObjetoRecogible objeto : finalNivel.obtenerObjetosRecogibles()) {
                    if (objeto.obtenerTipo() == ObjetoRecogible.Tipo.EXODO) {
                        finalNivel.obtenerJugador().establecerPosicion(objeto.obtenerX(), objeto.obtenerY());
                    }
                }
            });
            esperarPantalla(PanelVictoria.class);
            GestorPartidas gestor = new GestorPartidas(archivo);
            gestor.cargar();
            comprobar(gestor.obtenerHistorial().size() == 2, "Guardar una derrota y una victoria");
            System.out.println("OK: combate, pausas, derrota, segunda partida, portada y victoria.");
        } finally {
            SwingUtilities.invokeAndWait(pantalla::removeNotify);
            Files.deleteIfExists(archivo);
        }
    }

    private static ControladorJuego comenzar(Path archivo) throws Exception {
        ControladorJuego juego = new ControladorJuego(new Partida(), new GestorPartidas(archivo));
        juego.iniciar();
        SwingUtilities.invokeAndWait(() -> {
            panel = new PanelJuego(juego, null) {
                @Override
                public void mostrarFinPartida() throws IOException {
                    comprobar(SwingUtilities.isEventDispatchThread(), "Cambiar de pantalla en Swing");
                    mostrar(VentanaPrincipal.crearPanelResultado(null, juego.finalizarPartida(),
                            juego.obtenerTresMejores()));
                }
            };
            mostrar(panel);
        });
        return juego;
    }

    private static void mostrar(JPanel siguiente) {
        pantalla.removeAll();
        pantalla.add(siguiente);
    }

    private static void cambiarPausa(ControladorJuego juego, boolean pausada) throws Exception {
        tecla(KeyEvent.VK_ESCAPE, true);
        tecla(KeyEvent.VK_ESCAPE, false);
        esperar(juego.obtenerNivel(), () -> juego.obtenerPartida().estaPausada() == pausada, "Cambiar pausa");
    }

    private static void tecla(int codigo, boolean pulsada) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            int tipo = pulsada ? KeyEvent.KEY_PRESSED : KeyEvent.KEY_RELEASED;
            KeyEvent evento = new KeyEvent(panel, tipo, 0, 0, codigo, KeyEvent.CHAR_UNDEFINED);
            if (pulsada) panel.getKeyListeners()[0].keyPressed(evento);
            else panel.getKeyListeners()[0].keyReleased(evento);
        });
    }

    private static void esperarPantalla(Class<?> tipo) throws Exception {
        boolean[] visible = {false};
        long limite = System.nanoTime() + 4_000_000_000L;
        do {
            SwingUtilities.invokeAndWait(() -> visible[0] = tipo.isInstance(pantalla.getComponent(0)));
            if (visible[0]) return;
            Thread.sleep(10);
        } while (System.nanoTime() < limite);
        throw new AssertionError("Falta la pantalla " + tipo.getSimpleName());
    }

    private static void esperar(Nivel nivel, BooleanSupplier condicion, String mensaje) throws Exception {
        long limite = System.nanoTime() + 4_000_000_000L;
        do {
            synchronized (nivel) {
                if (condicion.getAsBoolean()) return;
            }
            Thread.sleep(10);
        } while (System.nanoTime() < limite);
        throw new AssertionError(mensaje);
    }

    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }
}
