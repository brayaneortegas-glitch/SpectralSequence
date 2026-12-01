package MVC.controlador;

import MVC.modelo.entidades.Arghon;
import MVC.modelo.entidades.Jugador;
import MVC.modelo.mundo.Nivel;
import MVC.modelo.mundo.Plataforma;
import MVC.modelo.partida.GestorPartidas;
import MVC.modelo.partida.Partida;

import java.nio.file.Files;
import java.nio.file.Path;

public class PruebaArenaArghon {
    public static void main(String[] argumentos) throws Exception {
        Path historial = Files.createTempFile("arena-arghon-", ".csv");
        try {
            ControladorJuego juego = new ControladorJuego(new Partida(), new GestorPartidas(historial));
            juego.iniciar();
            Nivel nivel = juego.obtenerNivel();
            nivel.obtenerEnemigos().removeIf(enemigo -> !(enemigo instanceof Arghon));
            comprobarPosiciones(nivel);
            comprobarEntrada(juego);
            comprobarReinicio(juego);
            comprobarLimites(nivel);
            System.out.println("OK: Arghon en la arena final, activacion al entrar, espera y reinicio.");
        } finally {
            Files.deleteIfExists(historial);
        }
    }

    private static void comprobarPosiciones(Nivel nivel) {
        Arghon jefe = nivel.obtenerArghon();
        double inicioX = jefe.obtenerX();
        double inicioY = jefe.obtenerY();
        comprobar(jefe.obtenerLimitesImpacto().getMaxY() == 536,
                "Arghon espera inicialmente sobre el piso de la arena");
        double[] ordenPlataformasX = {3296, 3744, 3520};
        for (int i = 0; i < 8; i++) {
            jefe.teletransportarse();
            Plataforma destino = buscarPlataforma(nivel, ordenPlataformasX[i % ordenPlataformasX.length]);
            comprobar(jefe.obtenerX() >= 3232 && jefe.obtenerX() + jefe.obtenerAncho() <= 3968,
                    "Arghon y todos sus destinos deben quedar dentro de la arena final");
            comprobar(jefe.obtenerX() + jefe.obtenerAncho() / 2.0 == destino.obtenerX() + destino.obtenerAncho() / 2.0,
                    "Recorrer izquierda, derecha y centro, centrado en cada plataforma");
            comprobar(jefe.obtenerLimitesImpacto().getMaxY() == destino.obtenerY(),
                    "Los pies de Arghon deben quedar sobre la plataforma de destino");
            for (Plataforma plataforma : nivel.obtenerPlataformas()) {
                comprobar(!jefe.obtenerLimitesImpacto().intersects(plataforma.obtenerLimites()),
                        "El teletransporte no debe dejar a Arghon dentro de una plataforma o muro");
            }
        }
        jefe.reiniciarCombate();
        comprobar(jefe.obtenerX() == inicioX && jefe.obtenerY() == inicioY,
                "Reiniciar el combate devuelve al jefe a su posicion final inicial");
        comprobar(jefe.obtenerLimitesImpacto().getMaxY() == 536,
                "Al reiniciar, los pies vuelven a tocar el suelo sin flotar");
        jefe.teletransportarse();
        comprobar(jefe.obtenerX() == ordenPlataformasX[0] && jefe.obtenerLimitesImpacto().getMaxY() == 440,
                "Reiniciar tambien devuelve la secuencia a la plataforma izquierda");
        jefe.reiniciarCombate();
    }

    private static Plataforma buscarPlataforma(Nivel nivel, double x) {
        for (Plataforma plataforma : nivel.obtenerPlataformas()) {
            if (plataforma.obtenerX() == x) {
                return plataforma;
            }
        }
        throw new AssertionError("No existe la plataforma de arena en x=" + x);
    }

    private static void comprobarEntrada(ControladorJuego juego) throws Exception {
        Nivel nivel = juego.obtenerNivel();
        Jugador ian = nivel.obtenerJugador();
        Arghon jefe = nivel.obtenerArghon();
        double[] antesDeArena = {2100, 3000, 3232 - ian.obtenerAncho(), 3231};
        for (double x : antesDeArena) {
            ian.establecerPosicion(x, 536 - ian.obtenerAlto());
            comprobar(!nivel.jugadorEstaEnArenaArghon(), "No activar hasta cruzar completamente la entrada");
            juego.actualizar(jefe.obtenerEsperaAtaque() + 0.1);
            comprobar(!jefe.estaEnCombate() && nivel.obtenerProyectiles().isEmpty(),
                    "Arghon no debe detectar ni lanzar lluvia antes de entrar a la arena");
        }

        ian.establecerPosicion(3232, 536 - ian.obtenerAlto());
        comprobar(nivel.jugadorEstaEnArenaArghon(), "Detectar a Ian al cruzar la entrada de la arena");
        juego.actualizar(0.01);
        comprobar(jefe.estaEnCombate(), "Entrar a la arena debe iniciar el combate");
        comprobar(nivel.obtenerProyectiles().isEmpty(), "La primera lluvia debe respetar el espera inicial");
        juego.actualizar(jefe.obtenerEsperaAtaque() + 0.01);
        comprobar(!nivel.obtenerProyectiles().isEmpty(), "Arghon debe atacar despues de la espera inicial");
    }

    private static void comprobarReinicio(ControladorJuego juego) throws Exception {
        Nivel nivel = juego.obtenerNivel();
        nivel.reiniciarPuntoControl(0);
        comprobar(!nivel.obtenerArghon().estaEnCombate() && nivel.obtenerProyectiles().isEmpty(),
                "Reaparecer debe detener el combate y limpiar la lluvia");
        juego.actualizar(nivel.obtenerArghon().obtenerEsperaAtaque() + 0.1);
        comprobar(!nivel.obtenerArghon().estaEnCombate() && nivel.obtenerProyectiles().isEmpty(),
                "El jefe no debe volver a activarse desde el checkpoint anterior");

        nivel.cargar();
        comprobar(!nivel.jugadorEstaEnArenaArghon() && !nivel.obtenerArghon().estaEnCombate(),
                "Una nueva carga del nivel deja al jefe esperando en la arena final");
    }

    private static void comprobarLimites(Nivel nivel) {
        Jugador ian = nivel.obtenerJugador();
        ian.establecerPosicion(3968 - ian.obtenerAncho(), 536 - ian.obtenerAlto());
        comprobar(nivel.jugadorEstaEnArenaArghon(), "El extremo interior derecho pertenece a la arena");
        ian.establecerPosicion(3968, 536 - ian.obtenerAlto());
        comprobar(!nivel.jugadorEstaEnArenaArghon(), "No detectar a Ian fuera del muro derecho");
        ian.establecerPosicion(3500, 536);
        comprobar(!nivel.jugadorEstaEnArenaArghon(), "No detectar a Ian debajo del suelo");
        ian.establecerPosicion(3500, -ian.obtenerAlto());
        comprobar(!nivel.jugadorEstaEnArenaArghon(), "No detectar a Ian fuera del limite superior");
        ian.establecerPosicion(3500, 536 - ian.obtenerAlto());
        ian.morirPorPinchos();
        comprobar(!nivel.jugadorEstaEnArenaArghon(), "Un jugador muerto no inicia el combate");
    }

    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }
}
