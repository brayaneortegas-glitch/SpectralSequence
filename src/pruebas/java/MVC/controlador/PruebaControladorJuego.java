package MVC.controlador;

import java.awt.geom.Rectangle2D;
import MVC.modelo.mundo.PuntoControl;
import MVC.modelo.mundo.Trampa;
import MVC.modelo.entidades.Arghon;
import MVC.modelo.entidades.Proyectil;
import MVC.modelo.entidades.Espectro;
import MVC.modelo.mundo.Nivel;
import MVC.modelo.objetos.ObjetoRecogible;
import MVC.modelo.partida.GestorPartidas;
import MVC.modelo.partida.Partida;
import MVC.modelo.partida.RegistroPartida;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

/** Verifica el tiempo, las colisiones, las vidas y la puntuación del recorrido. */
public class PruebaControladorJuego {
    /** Prepara la clase de ejecución. */
    public PruebaControladorJuego() {
    }

    /**
     * Verifica el tiempo, las colisiones, las vidas y la puntuación del recorrido.
     *
     * @param argumentos opciones de ejecución de la aplicación o prueba
     * @throws Exception si falla la preparación o la ejecución de la prueba
     */
    public static void main(String[] argumentos) throws Exception {
        comprobarTiempoYSalud();
        comprobarPuntosControlYDerrota();
        comprobarImpactos();
        comprobarVidaExtra();
        comprobarVictoriaYClasificacion();
        System.out.println("OK: tiempo, pausa, salud, vidas, puntos de control, Spectrum, impactos, victoria y clasificación.");
    }

    /**
     * Detiene la prueba con un mensaje cuando falla la condición.
     *
     * @param condicion resultado o condición que se debe cumplir
     * @param mensaje detalle que muestra la prueba en caso de fallo
     */
    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    /**
     * Prepara un historial temporal para que la prueba no altere las partidas reales.
     *
     * @return gestor de pruebas
     * @throws Exception si falla la preparación o la ejecución de la prueba
     */
    private static GestorPartidas crearGestor() throws Exception {
        Path carpeta = Files.createTempDirectory("spectral-controlador-");
        return new GestorPartidas(carpeta.resolve("historial.csv"));
    }

    /**
     * Comprueba el avance del reloj, la pausa y los cambios de salud.
     *
     * @throws Exception si falla la preparación o la ejecución de la prueba
     */
    private static void comprobarTiempoYSalud() throws Exception {
        Partida partida = new Partida();
        ControladorJuego controlador = new ControladorJuego(partida, crearGestor());
        controlador.iniciar();
        Nivel nivel = controlador.obtenerNivel();
        nivel.obtenerEnemigos().clear();
        controlador.actualizar(0.25);
        controlador.actualizar(0.25);
        comprobar(partida.obtenerSegundosJugados() == 0, "No contar un segundo por frame");
        controlador.alternarPausa();
        controlador.actualizar(5);
        comprobar(partida.obtenerSegundosJugados() == 0, "La pausa no cuenta");
        controlador.alternarPausa();
        controlador.actualizar(0.5);
        comprobar(partida.obtenerSegundosJugados() == 1, "Conservar fracciones de segundo");
        comprobar(nivel.obtenerJugador().obtenerLimites().getMaxY() == nivel.obtenerPlataformas().get(0).obtenerY(), "El jugador sigue sobre el piso");
        Rectangle2D jugador = nivel.obtenerJugador().obtenerLimitesImpacto();
        nivel.agregarProyectil(new Proyectil(jugador.getCenterX(), jugador.getCenterY(), 1, 0, 0, 1, Proyectil.Origen.ENEMIGO));
        controlador.actualizar(0.01);
        comprobar(nivel.obtenerJugador().obtenerSalud() == 6 && partida.obtenerVidas() == 3,
                "Un impacto resta salud, no vidas");
        comprobar(nivel.obtenerProyectiles().isEmpty(), "Eliminar la bala consumida");
    }

    /**
     * Comprueba la reaparición, el descuento de vidas y la derrota.
     *
     * @throws Exception si falla la preparación o la ejecución de la prueba
     */
    private static void comprobarPuntosControlYDerrota() throws Exception {
        Partida partida = new Partida();
        GestorPartidas gestor = crearGestor();
        ControladorJuego controlador = new ControladorJuego(partida, gestor);
        controlador.iniciar();
        Nivel nivel = controlador.obtenerNivel();
        Espectro espectro = (Espectro) nivel.obtenerEnemigos().get(0);
        espectro.recibirDanio(5);
        PuntoControl punto = nivel.obtenerPuntosControl().get(1);
        nivel.obtenerJugador().establecerPosicion(punto.obtenerX(), punto.obtenerY());
        controlador.actualizar(0.01);
        comprobar(partida.obtenerPuntoControlActual() == punto.obtenerNumero(), "Activar punto de control por contacto");
        Trampa trampa = nivel.obtenerTrampas().get(0);
        nivel.obtenerJugador().establecerPosicion(trampa.obtenerLimites().getCenterX(), trampa.obtenerY());
        controlador.actualizar(0.01);
        comprobar(partida.obtenerVidas() == 2 && nivel.obtenerJugador().obtenerSalud() == 7,
                "Los pinchos descuentan una vida y restauran salud al reaparecer");
        comprobar(nivel.obtenerJugador().obtenerX() == punto.obtenerPosicionReaparicion().x
                        && nivel.obtenerJugador().obtenerY() == punto.obtenerPosicionReaparicion().y,
                "Reaparecer en el checkpoint activo");
        comprobar(espectro.obtenerSalud() == 7 && espectro.obtenerEstado() == Espectro.Estado.NORMAL,
                "Conservar el daño del Spectrum");
        controlador.actualizar(0.01);
        comprobar(partida.obtenerVidas() == 2, "No repetir la misma muerte");
        for (int i = 0; i < 2; i++) {
            nivel.obtenerJugador().morirPorPinchos();
            controlador.actualizar(0.01);
        }
        comprobar(partida.estaEnFinPartida() && nivel.obtenerJugador().estaMuerto(), "No reaparecer sin vidas");
        controlador.actualizar(0.01);
        comprobar(gestor.obtenerHistorial().size() == 1, "Guardar la derrota una sola vez");
    }

    /**
     * Comprueba la detección y los efectos de los impactos de proyectiles.
     *
     * @throws Exception si falla la preparación o la ejecución de la prueba
     */
    private static void comprobarImpactos() throws Exception {
        Partida partida = new Partida();
        ControladorJuego controlador = new ControladorJuego(partida, crearGestor());
        controlador.iniciar();
        Nivel nivel = controlador.obtenerNivel();
        Espectro espectro = (Espectro) nivel.obtenerEnemigos().get(0);
        Rectangle2D blanco = espectro.obtenerLimitesImpacto();
        nivel.agregarProyectil(new Proyectil(blanco.getCenterX(), blanco.getCenterY(), 1, 0, 0, 5, Proyectil.Origen.JUGADOR));
        controlador.actualizar(0.01);
        comprobar(espectro.obtenerSalud() == 7, "Aplicar impacto al enemigo");
        comprobar(nivel.obtenerJugador().obtenerCargaPoder() == 1, "Cargar poder solo con impacto valido");
        Rectangle2D suelo = nivel.obtenerPlataformas().get(0).obtenerLimites();
        nivel.agregarProyectil(new Proyectil(suelo.getCenterX(), suelo.getCenterY(), 1, 0, 0, 5, Proyectil.Origen.JUGADOR));
        controlador.actualizar(0.01);
        comprobar(nivel.obtenerProyectiles().isEmpty(), "Destruir proyectil contra el piso");
    }

    /**
     * Comprueba cuándo una vida adicional puede recogerse.
     *
     * @throws Exception si falla la preparación o la ejecución de la prueba
     */
    private static void comprobarVidaExtra() throws Exception {
        Partida partida = new Partida();
        ControladorJuego controlador = new ControladorJuego(partida, crearGestor());
        controlador.iniciar();
        Nivel nivel = controlador.obtenerNivel();
        Trampa trampa = nivel.obtenerTrampas().get(0);
        nivel.obtenerJugador().establecerPosicion(trampa.obtenerLimites().getCenterX(), trampa.obtenerY());
        controlador.actualizar(0.01);
        comprobar(partida.obtenerVidas() == 2, "Perder una vida antes de recoger el objeto");
        ObjetoRecogible vida = nivel.obtenerObjetosRecogibles().get(0);
        nivel.obtenerJugador().establecerPosicion(vida.obtenerX(), vida.obtenerY());
        controlador.actualizar(0.01);
        comprobar(partida.obtenerVidas() == 3, "Recuperar la vida al tocar el objeto");
        comprobar(!nivel.obtenerObjetosRecogibles().get(0).estaDisponible(), "Consumir la vida extra");
    }

    /**
     * Comprueba la victoria y el orden de los mejores resultados.
     *
     * @throws Exception si falla la preparación o la ejecución de la prueba
     */
    private static void comprobarVictoriaYClasificacion() throws Exception {
        Partida partida = new Partida("Brayan");
        GestorPartidas gestor = crearGestor();
        ControladorJuego controlador = new ControladorJuego(partida, gestor);
        controlador.iniciar();
        controlador.agregarRecompensaFinal("final-prueba", 125);
        controlador.agregarRecompensaFinal("bonus-prueba", 25);
        Nivel nivel = controlador.obtenerNivel();
        Arghon arghon = nivel.obtenerArghon();
        nivel.obtenerEnemigos().clear();
        nivel.obtenerEnemigos().add(arghon);
        nivel.obtenerJugador().establecerPosicion(arghon.obtenerX(), arghon.obtenerLimitesImpacto().getMaxY() - nivel.obtenerJugador().obtenerAlto());
        controlador.actualizar(0.01);
        comprobar(arghon.recibirDanio(arghon.obtenerSalud()), "El jefe recibe daño al entrar en la arena");
        controlador.actualizar(0.01);
        for (ObjetoRecogible objeto : nivel.obtenerObjetosRecogibles()) {
            if (objeto.obtenerTipo() == ObjetoRecogible.Tipo.EXODO) {
                nivel.obtenerJugador().establecerPosicion(objeto.obtenerX(), objeto.obtenerY());
            }
        }
        controlador.actualizar(0.01);
        comprobar(partida.hayVictoria() && partida.obtenerPuntaje() == 150,
                "Sumar todas las recompensas antes de cerrar la partida");
        comprobar(gestor.obtenerHistorial().get(0).puntaje() == 150, "Guardar el puntaje final");
        controlador.actualizar(1);
        comprobar(gestor.obtenerHistorial().size() == 1 && partida.obtenerPuntaje() == 150,
                "No duplicar puntos ni registros");

        Path archivo = Files.createTempDirectory("spectral-ranking-").resolve("historial.csv");
        GestorPartidas escritor = new GestorPartidas(archivo);
        escritor.guardar(new RegistroPartida("Ana", 10, 20, true, LocalDateTime.now()));
        ControladorJuego lector = new ControladorJuego(new Partida(), new GestorPartidas(archivo));
        comprobar(lector.obtenerTresMejores().size() == 1, "Cargar ranking antes de consultarlo al iniciar");
    }
}
