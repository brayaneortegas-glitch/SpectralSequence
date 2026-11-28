package MVC.modelo.entidades;

import MVC.modelo.mundo.Nivel;

import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

public class PruebaArghon {
    public static void main(String[] args) {
        comprobarPatronYCooldown();
        comprobarBordes();
        comprobarFuria();
        comprobarReinicio();
        comprobarDerrotaYJugadorMuerto();
        comprobarAbanicoConCentrosCoincidentes();
        System.out.println("OK: patron de Arghon, abanico dirigido, teletransporte, pausas, reinicio y furia.");
    }

    private static Nivel crearNivel() {
        Nivel nivel = new Nivel();
        nivel.cargar();
        nivel.getJugador().establecerPosicion(3330, 486);
        return nivel;
    }

    private static void comprobarPatronYCooldown() {
        Nivel nivel = crearNivel();
        Arghon arghon = nivel.getArghon();
        Jugador jugador = nivel.getJugador();
        double xInicial = arghon.getX();
        double yInicial = arghon.getY();
        arghon.atacar(jugador, nivel);
        comprobar(nivel.getProyectiles().isEmpty(), "No atacar antes de iniciar el combate");
        arghon.iniciarCombate();
        arghon.actualizar(arghon.getCooldownAtaque() / 2.0, jugador, nivel);
        comprobar(nivel.getProyectiles().isEmpty(), "Respetar la espera inicial");
        arghon.iniciarCombate();
        arghon.actualizar(arghon.getCooldownAtaque() / 2.0, jugador, nivel);
        List<Proyectil> lluvia = new ArrayList<>(nivel.getProyectiles());
        comprobar(lluvia.size() == 7, "El primer ataque debe ser una lluvia de siete proyectiles");
        comprobar(lluvia.getFirst().getX() < jugador.getX()
                        && lluvia.getLast().getX() > jugador.getX() + jugador.getAncho(),
                "La lluvia debe cubrir ambos lados de Ian");
        comprobarLluvia(lluvia, jugador);
        arghon.atacar(jugador, nivel);
        comprobar(nivel.getProyectiles().size() == lluvia.size(), "No duplicar el ataque durante el cooldown");

        List<Proyectil> abanico = siguienteAccion(nivel);
        comprobar(abanico.size() == 3, "El segundo ataque debe ser un abanico de tres proyectiles");
        comprobarAbanico(abanico, arghon, jugador);

        List<Proyectil> combinado = siguienteAccion(nivel);
        comprobar(combinado.size() == lluvia.size() + abanico.size(), "El tercer ataque combina lluvia y abanico");
        List<Proyectil> lluviaCombinada = new ArrayList<>();
        List<Proyectil> abanicoCombinado = new ArrayList<>();
        for (Proyectil proyectil : combinado) {
            if (proyectil.getY() < jugador.getY() - 200) lluviaCombinada.add(proyectil);
            else abanicoCombinado.add(proyectil);
        }
        comprobar(lluviaCombinada.size() == lluvia.size() && abanicoCombinado.size() == abanico.size(),
                "El combinado conserva ambos tipos de ataque");
        comprobar(cerca(Math.abs(lluviaCombinada.getFirst().getX() - lluvia.getFirst().getX()), 32.5),
                "La lluvia combinada desplaza los huecos de la primera oleada");
        comprobarLluvia(lluviaCombinada, jugador);
        comprobarAbanico(abanicoCombinado, arghon, jugador);
        comprobar(arghon.getX() == xInicial && arghon.getY() == yInicial,
                "Completar los tres ataques antes de teletransportarse");
        comprobar(siguienteAccion(nivel).isEmpty(), "El teletransporte no debe disparar al mismo tiempo");
        comprobar(arghon.getX() < xInicial && arghon.getY() < yInicial,
                "El primer teletransporte automatico lleva a la plataforma izquierda sin recibir dano");
        arghon.actualizar(arghon.getCooldownAtaque() / 2.0, jugador, nivel);
        comprobar(nivel.getProyectiles().isEmpty(), "Dar una pausa despues de teletransportarse");
        arghon.actualizar(arghon.getCooldownAtaque() / 2.0, jugador, nivel);
        comprobar(nivel.getProyectiles().size() == lluvia.size(), "Reanudar el ciclo con lluvia");
    }

    private static void comprobarLluvia(List<Proyectil> lluvia, Jugador jugador) {
        double anteriorFinX = Double.NEGATIVE_INFINITY;
        for (Proyectil proyectil : lluvia) {
            comprobar(proyectil.getOrigen() == Proyectil.Origen.ENEMIGO, "La lluvia pertenece al enemigo");
            comprobar(proyectil.getY() + proyectil.getAlto() < jugador.getY(), "Dar espacio para reaccionar");
            comprobar(proyectil.getX() - anteriorFinX > jugador.getAncho(), "Dejar huecos para esquivar");
            anteriorFinX = proyectil.getX() + proyectil.getAncho();
            double x = proyectil.getX();
            double y = proyectil.getY();
            proyectil.actualizar(0.1);
            comprobar(proyectil.getX() == x && proyectil.getY() > y, "La lluvia debe caer verticalmente");
        }
    }

    private static void comprobarAbanico(List<Proyectil> abanico, Arghon arghon, Jugador jugador) {
        Rectangle2D origen = arghon.obtenerLimitesImpacto();
        Rectangle2D objetivo = jugador.obtenerLimitesImpacto();
        double direccionObjetivo = Math.atan2(objetivo.getCenterY() - origen.getCenterY(),
                objetivo.getCenterX() - origen.getCenterX());
        double anguloAnterior = 0;
        for (int i = 0; i < abanico.size(); i++) {
            Proyectil proyectil = abanico.get(i);
            comprobar(proyectil.getOrigen() == Proyectil.Origen.ENEMIGO, "El abanico pertenece a Arghon");
            comprobar(origen.intersects(proyectil.obtenerLimites()), "El abanico debe salir del cuerpo de Arghon");
            double x = proyectil.getX();
            double y = proyectil.getY();
            proyectil.actualizar(0.1);
            double dx = proyectil.getX() - x;
            double dy = proyectil.getY() - y;
            comprobar(Double.isFinite(dx) && Double.isFinite(dy) && Math.hypot(dx, dy) > 0,
                    "Todas las balas del abanico deben tener trayectoria valida");
            double angulo = Math.atan2(dy, dx);
            if (i == abanico.size() / 2) comprobar(cerca(diferenciaAngular(angulo, direccionObjetivo), 0),
                    "La bala central apunta al centro del cuerpo de Ian");
            if (i > 0) comprobar(cerca(Math.abs(diferenciaAngular(angulo, anguloAnterior)), Math.toRadians(18)),
                    "Las balas laterales deben abrirse en abanico");
            anguloAnterior = angulo;
        }
    }

    private static void comprobarBordes() {
        Nivel nivel = crearNivel();
        Jugador jugador = nivel.getJugador();
        Arghon arghon = nivel.getArghon();
        double[] posiciones = {0.0, nivel.getAncho() - jugador.getAncho()};
        for (double x : posiciones) {
            arghon.reiniciarCombate();
            arghon.iniciarCombate();
            jugador.establecerPosicion(x, 100);
            List<Proyectil> lluvia = siguienteAccion(nivel);
            comprobar(!lluvia.isEmpty(), "Disparar tambien cerca de los bordes");
            for (Proyectil proyectil : lluvia) {
                comprobar(proyectil.getX() >= 0 && proyectil.getX() + proyectil.getAncho() <= nivel.getAncho(),
                        "Mantener la lluvia dentro de los limites horizontales");
                comprobar(proyectil.getY() >= 0 && proyectil.getY() < jugador.getY(),
                        "Mantener el origen en el mundo y sobre Ian");
            }
        }
    }

    private static void comprobarFuria() {
        Nivel nivel = crearNivel();
        Arghon arghon = nivel.getArghon();
        arghon.iniciarCombate();
        Proyectil normal = siguienteAccion(nivel).getFirst();
        double yNormal = normal.getY();
        normal.actualizar(0.1);
        double avanceNormal = normal.getY() - yNormal;
        arghon.reiniciarCombate();
        nivel.getProyectiles().clear();
        arghon.iniciarCombate();
        double xInicial = arghon.getX();
        double yInicial = arghon.getY();
        arghon.recibirDanio(100);
        comprobar(arghon.getFase() == Arghon.Fase.NORMAL, "Con 100 de salud conserva la fase normal");
        arghon.recibirDanio(1);
        comprobar(arghon.getFase() == Arghon.Fase.FURIA, "Entrar en furia al bajar de 100 de salud");
        comprobar(arghon.getX() == xInicial && arghon.getY() == yInicial,
                "Recibir dano no debe saltarse destinos del ciclo");
        arghon.actualizar(arghon.getCooldownAtaque() * 0.5, nivel.getJugador(), nivel);
        comprobar(nivel.getProyectiles().isEmpty(), "La furia mantiene una espera antes de atacar");
        arghon.actualizar(arghon.getCooldownAtaque() * 0.1, nivel.getJugador(), nivel);
        comprobar(nivel.getProyectiles().size() == 7, "En furia comienza con lluvia y acorta el cooldown");
        Proyectil furia = nivel.getProyectiles().getFirst();
        double yFuria = furia.getY();
        furia.actualizar(0.1);
        comprobar(furia.getY() - yFuria > avanceNormal, "La lluvia cae mas rapido en furia");
        List<Proyectil> abanico = siguienteAccion(nivel);
        comprobar(abanico.size() == 5, "La furia aumenta el abanico a cinco proyectiles");
        comprobarAbanico(abanico, arghon, nivel.getJugador());
    }

    private static void comprobarReinicio() {
        Nivel nivel = crearNivel();
        Arghon arghon = nivel.getArghon();
        double xInicial = arghon.getX();
        double yInicial = arghon.getY();
        arghon.iniciarCombate();
        for (int i = 0; i < 4; i++) siguienteAccion(nivel);
        double primerDestinoX = arghon.getX();
        double primerDestinoY = arghon.getY();
        siguienteAccion(nivel);
        siguienteAccion(nivel);
        arghon.recibirDanio(101);
        nivel.reiniciarPuntoControl(0);
        comprobar(arghon.getX() == xInicial && arghon.getY() == yInicial,
                "Reiniciar devuelve al jefe a su origen");
        comprobar(arghon.getSalud() == arghon.getSaludMaxima()
                        && arghon.getFase() == Arghon.Fase.NORMAL && !arghon.estaEnCombate(),
                "Reiniciar restaura salud, fase y espera de combate");
        comprobar(nivel.getProyectiles().isEmpty(), "Reiniciar limpia los proyectiles del ciclo anterior");
        arghon.iniciarCombate();
        comprobar(siguienteAccion(nivel).size() == 7, "El reinicio comienza nuevamente con lluvia");
        comprobar(siguienteAccion(nivel).size() == 3, "El reinicio recupera el abanico normal");
        siguienteAccion(nivel);
        siguienteAccion(nivel);
        comprobar(arghon.getX() == primerDestinoX && arghon.getY() == primerDestinoY,
                "El reinicio tambien restaura el primer destino de teletransporte");
    }

    private static void comprobarDerrotaYJugadorMuerto() {
        Nivel nivel = crearNivel();
        Arghon arghon = nivel.getArghon();
        arghon.iniciarCombate();
        arghon.recibirDanio(arghon.getSalud());
        double x = arghon.getX();
        double y = arghon.getY();
        arghon.iniciarCombate();
        arghon.teletransportarse();
        arghon.actualizar(10, nivel.getJugador(), nivel);
        comprobar(nivel.getProyectiles().isEmpty() && !arghon.estaEnCombate()
                        && arghon.getX() == x && arghon.getY() == y,
                "Arghon derrotado no dispara, se teletransporta ni reinicia el combate");
        arghon.reiniciarCombate();
        arghon.iniciarCombate();
        for (int i = 0; i < 3; i++) siguienteAccion(nivel);
        nivel.getProyectiles().clear();
        nivel.getJugador().morirPorPinchos();
        arghon.actualizar(10, nivel.getJugador(), nivel);
        comprobar(nivel.getProyectiles().isEmpty() && arghon.getX() == x && arghon.getY() == y,
                "No avanzar el patron de combate cuando Ian esta muerto");
    }

    private static void comprobarAbanicoConCentrosCoincidentes() {
        Nivel nivel = crearNivel();
        Arghon arghon = nivel.getArghon();
        Jugador jugador = nivel.getJugador();
        arghon.iniciarCombate();
        siguienteAccion(nivel);
        Rectangle2D origen = arghon.obtenerLimitesImpacto();
        Rectangle2D objetivo = jugador.obtenerLimitesImpacto();
        jugador.establecerPosicion(jugador.getX() + origen.getCenterX() - objetivo.getCenterX(),
                jugador.getY() + origen.getCenterY() - objetivo.getCenterY());
        List<Proyectil> abanico = siguienteAccion(nivel);
        comprobar(!abanico.isEmpty(), "Generar el abanico incluso con los centros coincidentes");
        for (Proyectil proyectil : abanico) {
            double x = proyectil.getX();
            double y = proyectil.getY();
            proyectil.actualizar(0.1);
            comprobar(Double.isFinite(proyectil.getX()) && Double.isFinite(proyectil.getY())
                            && Math.hypot(proyectil.getX() - x, proyectil.getY() - y) > 0,
                    "El solapamiento no debe producir velocidades nulas o NaN");
        }
    }

    private static List<Proyectil> siguienteAccion(Nivel nivel) {
        nivel.getProyectiles().clear();
        Arghon arghon = nivel.getArghon();
        arghon.actualizar(arghon.getCooldownAtaque(), nivel.getJugador(), nivel);
        return new ArrayList<>(nivel.getProyectiles());
    }

    private static double diferenciaAngular(double a, double b) {
        return Math.atan2(Math.sin(a - b), Math.cos(a - b));
    }

    private static boolean cerca(double a, double b) {
        return Math.abs(a - b) < 0.000001;
    }

    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }
}