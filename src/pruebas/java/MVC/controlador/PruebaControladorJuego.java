package MVC.controlador;

import MVC.modelo.entidades.Arghon;
import MVC.modelo.entidades.Proyectil;
import MVC.modelo.entidades.Spectrum;
import MVC.modelo.mundo.Nivel;
import MVC.modelo.objetos.ObjetoRecogible;
import MVC.modelo.partida.GestorPartidas;
import MVC.modelo.partida.Partida;
import MVC.modelo.partida.RegistroPartida;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

public class PruebaControladorJuego {
    public static void main(String[] args) throws Exception {
        comprobarTiempoYSalud();
        comprobarCheckpointsYDerrota();
        comprobarImpactos();
        comprobarVidaExtra();
        comprobarVictoriaYRanking();
        System.out.println("OK: tiempo, pausa, salud, vidas, checkpoints, Spectrum, impactos, victoria y ranking.");
    }

    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    private static GestorPartidas crearGestor() throws Exception {
        Path carpeta = Files.createTempDirectory("spectral-controlador-");
        return new GestorPartidas(carpeta.resolve("historial.csv"));
    }

    private static void comprobarTiempoYSalud() throws Exception {
        Partida partida = new Partida();
        ControladorJuego controlador = new ControladorJuego(partida, crearGestor());
        controlador.iniciar();
        Nivel nivel = controlador.getNivel();
        nivel.getEnemigos().clear();
        controlador.actualizar(0.25);
        controlador.actualizar(0.25);
        comprobar(partida.getSegundosJugados() == 0, "No contar un segundo por frame");
        controlador.alternarPausa();
        controlador.actualizar(5);
        comprobar(partida.getSegundosJugados() == 0, "La pausa no cuenta");
        controlador.alternarPausa();
        controlador.actualizar(0.5);
        comprobar(partida.getSegundosJugados() == 1, "Conservar fracciones de segundo");
        comprobar(nivel.getJugador().obtenerLimites().getMaxY() == nivel.getPlataformas().get(0).getY(), "El jugador sigue sobre el piso");
        var jugador = nivel.getJugador().obtenerLimitesImpacto();
        nivel.agregarProyectil(new Proyectil(jugador.getCenterX(), jugador.getCenterY(), 1, 0, 0, 1, Proyectil.Origen.ENEMIGO));
        controlador.actualizar(0.01);
        comprobar(nivel.getJugador().getSalud() == 6 && partida.getVidas() == 3,
                "Un impacto resta salud, no vidas");
        comprobar(nivel.getProyectiles().isEmpty(), "Eliminar la bala consumida");
    }

    private static void comprobarCheckpointsYDerrota() throws Exception {
        Partida partida = new Partida();
        GestorPartidas gestor = crearGestor();
        ControladorJuego controlador = new ControladorJuego(partida, gestor);
        controlador.iniciar();
        Nivel nivel = controlador.getNivel();
        Spectrum spectrum = (Spectrum) nivel.getEnemigos().get(0);
        spectrum.recibirDanio(5);
        var punto = nivel.getPuntosControl().get(1);
        nivel.getJugador().establecerPosicion(punto.getX(), punto.getY());
        controlador.actualizar(0.01);
        comprobar(partida.getPuntoControlActual() == punto.getNumero(), "Activar checkpoint por contacto");
        var trampa = nivel.getTrampas().get(0);
        nivel.getJugador().establecerPosicion(trampa.obtenerLimites().getCenterX(), trampa.getY());
        controlador.actualizar(0.01);
        comprobar(partida.getVidas() == 2 && nivel.getJugador().getSalud() == 7,
                "Los pinchos descuentan una vida y restauran salud al reaparecer");
        comprobar(nivel.getJugador().getX() == punto.obtenerPosicionReaparicion().x
                        && nivel.getJugador().getY() == punto.obtenerPosicionReaparicion().y,
                "Reaparecer en el checkpoint activo");
        comprobar(spectrum.getSalud() == 7 && spectrum.getEstado() == Spectrum.Estado.NORMAL,
                "Conservar el daño del Spectrum");
        controlador.actualizar(0.01);
        comprobar(partida.getVidas() == 2, "No repetir la misma muerte");
        for (int i = 0; i < 2; i++) {
            nivel.getJugador().morirPorPinchos();
            controlador.actualizar(0.01);
        }
        comprobar(partida.estaEnFinPartida() && nivel.getJugador().estaMuerto(), "No reaparecer sin vidas");
        controlador.actualizar(0.01);
        comprobar(gestor.getHistorial().size() == 1, "Guardar la derrota una sola vez");
    }

    private static void comprobarImpactos() throws Exception {
        Partida partida = new Partida();
        ControladorJuego controlador = new ControladorJuego(partida, crearGestor());
        controlador.iniciar();
        Nivel nivel = controlador.getNivel();
        Spectrum spectrum = (Spectrum) nivel.getEnemigos().get(0);
        var blanco = spectrum.obtenerLimitesImpacto();
        nivel.agregarProyectil(new Proyectil(blanco.getCenterX(), blanco.getCenterY(), 1, 0, 0, 5, Proyectil.Origen.JUGADOR));
        controlador.actualizar(0.01);
        comprobar(spectrum.getSalud() == 7, "Aplicar impacto al enemigo");
        comprobar(nivel.getJugador().getCargaPoder() == 1, "Cargar poder solo con impacto valido");
        var suelo = nivel.getPlataformas().get(0).obtenerLimites();
        nivel.agregarProyectil(new Proyectil(suelo.getCenterX(), suelo.getCenterY(), 1, 0, 0, 5, Proyectil.Origen.JUGADOR));
        controlador.actualizar(0.01);
        comprobar(nivel.getProyectiles().isEmpty(), "Destruir proyectil contra el piso");
    }

    private static void comprobarVidaExtra() throws Exception {
        Partida partida = new Partida();
        ControladorJuego controlador = new ControladorJuego(partida, crearGestor());
        controlador.iniciar();
        Nivel nivel = controlador.getNivel();
        var trampa = nivel.getTrampas().get(0);
        nivel.getJugador().establecerPosicion(trampa.obtenerLimites().getCenterX(), trampa.getY());
        controlador.actualizar(0.01);
        comprobar(partida.getVidas() == 2, "Perder una vida antes de recoger el objeto");
        ObjetoRecogible vida = nivel.getObjetoRecogibles().get(0);
        nivel.getJugador().establecerPosicion(vida.getX(), vida.getY());
        controlador.actualizar(0.01);
        comprobar(partida.getVidas() == 3, "Recuperar la vida al tocar el objeto");
        comprobar(!nivel.getObjetoRecogibles().get(0).estaDisponible(), "Consumir la vida extra");
    }

    private static void comprobarVictoriaYRanking() throws Exception {
        Partida partida = new Partida("Brayan");
        GestorPartidas gestor = crearGestor();
        ControladorJuego controlador = new ControladorJuego(partida, gestor);
        controlador.iniciar();
        controlador.agregarRecompensaFinal("final-prueba", 125);
        controlador.agregarRecompensaFinal("bonus-prueba", 25);
        Nivel nivel = controlador.getNivel();
        Arghon arghon = nivel.getArghon();
        nivel.getEnemigos().clear();
        nivel.getEnemigos().add(arghon);
        nivel.getJugador().establecerPosicion(arghon.getX(), arghon.obtenerLimitesImpacto().getMaxY() - nivel.getJugador().getAlto());
        controlador.actualizar(0.01);
        comprobar(arghon.recibirDanio(arghon.getSalud()), "El jefe recibe daño al entrar en la arena");
        controlador.actualizar(0.01);
        for (ObjetoRecogible objeto : nivel.getObjetoRecogibles()) {
            if (objeto.getTipo() == ObjetoRecogible.Tipo.EXODO) {
                nivel.getJugador().establecerPosicion(objeto.getX(), objeto.getY());
            }
        }
        controlador.actualizar(0.01);
        comprobar(partida.hayVictoria() && partida.getPuntaje() == 150,
                "Sumar todas las recompensas antes de cerrar la partida");
        comprobar(gestor.getHistorial().get(0).puntaje() == 150, "Guardar el puntaje final");
        controlador.actualizar(1);
        comprobar(gestor.getHistorial().size() == 1 && partida.getPuntaje() == 150,
                "No duplicar puntos ni registros");

        Path archivo = Files.createTempDirectory("spectral-ranking-").resolve("historial.csv");
        GestorPartidas escritor = new GestorPartidas(archivo);
        escritor.guardar(new RegistroPartida("Ana", 10, 20, true, LocalDateTime.now()));
        ControladorJuego lector = new ControladorJuego(new Partida(), new GestorPartidas(archivo));
        comprobar(lector.obtenerTresMejores().size() == 1, "Cargar ranking antes de consultarlo al iniciar");
    }
}
