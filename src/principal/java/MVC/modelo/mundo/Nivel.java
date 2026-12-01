package MVC.modelo.mundo;

import MVC.modelo.entidades.Arghon;
import MVC.modelo.entidades.Enemigo;
import MVC.modelo.entidades.Jugador;
import MVC.modelo.entidades.Proyectil;
import MVC.modelo.entidades.Espectro;
import MVC.modelo.objetos.ObjetoRecogible;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Reúne los personajes y elementos del escenario y coordina su actualización.
 * Construye el mapa, administra los puntos de control y prepara el objeto Éxodo.
 *
 * @author Brayan Estiven Ortega Soto
 */
public class Nivel {
    /** Prepara el escenario antes de cargar sus entidades. */
    public Nivel() {
    }

    /** Ancho espectro en el escenario, en píxeles. */
    private int anchoEspectro = 70;
    /** Alto espectro en el escenario, en píxeles. */
    private int altoEspectro = 100;
    /** Ancho arghon en el escenario, en píxeles. */
    private int anchoArghon = 160;
    /** Alto arghon en el escenario, en píxeles. */
    private int altoArghon = 200;
    /** Ancho ian en el escenario, en píxeles. */
    private int anchoIan = 32;
    /** Alto ian en el escenario, en píxeles. */
    private int altoIan = 50;
    /** Límite horizontal de la arena del jefe, en píxeles. */
    private int inicioArenaArghon = 3232;
    /** Límite horizontal de la arena del jefe, en píxeles. */
    private int finArenaArghon = 3968;
    /** Altura del suelo de la arena, en píxeles. */
    private int sueloArenaArghon = 536;
    /** Personaje controlado durante el recorrido. */
    private Jugador jugador;
    /** Enemigos presentes en el nivel. */
    private final List<Enemigo> enemigos = new ArrayList<>();
    /** Disparos que el nivel debe actualizar. */
    private final List<Proyectil> proyectiles = new ArrayList<>();
    /** Superficies sobre las que pueden apoyarse los personajes. */
    private final List<Plataforma> plataformas = new ArrayList<>();
    /** Obstáculos que pueden causar la muerte del jugador. */
    private final List<Trampa> trampas = new ArrayList<>();
    /** Lugares del nivel en los que se puede reaparecer. */
    private final List<PuntoControl> puntosControl = new ArrayList<>();
    /** Recompensas que se pueden recoger en el escenario. */
    private final List<ObjetoRecogible> objetos = new ArrayList<>();
    /** Ancho en el escenario, en píxeles. */
    private final int ancho = 4000;
    /** Alto en el escenario, en píxeles. */
    private final int alto = 600;
    /** Evita crear más de un Éxodo al derrotar al jefe. */
    private boolean exodoCreado;

    /**
     * Reconstruye el escenario y crea al jugador, los enemigos, las plataformas, las trampas y los objetos iniciales.
     */
    public void cargar() {
        enemigos.clear();
        proyectiles.clear();
        plataformas.clear();
        trampas.clear();
        objetos.clear();
        puntosControl.clear();
        exodoCreado = false;

        // Suelo
        plataformas.add(new Plataforma(0, 536, 736, 64));
        plataformas.add(new Plataforma(832, 536, 224, 64));
        plataformas.add(new Plataforma(1056, 472, 256, 128));
        plataformas.add(new Plataforma(2016, 536, 864, 64));
        plataformas.add(new Plataforma(2944, 536, 1056, 64));

        trampas.add(new Trampa(737, 590, 96, 5));
        trampas.add(new Trampa(1312, 590, 704, 5));
        trampas.add(new Trampa(2880, 590, 64, 5));

        // Plataformas elevadas
        plataformas.add(new Plataforma(160, 440, 192, 16));
        plataformas.add(new Plataforma(416, 344, 224, 16));
        plataformas.add(new Plataforma(896, 376, 128, 16));
        plataformas.add(new Plataforma(2144, 440, 192, 16));
        plataformas.add(new Plataforma(2400, 344, 224, 16));
        plataformas.add(new Plataforma(2688, 440, 160, 16));
        Plataforma izquierda = new Plataforma(3296, 440, 160, 16);
        plataformas.add(izquierda);
        Plataforma centro = new Plataforma(3520, 344, 160, 16);
        plataformas.add(centro);
        Plataforma derecha = new Plataforma(3744, 440, 160, 16);
        plataformas.add(derecha);

        // Parkour
        plataformas.add(new Plataforma(1376, 472, 32, 32));
        plataformas.add(new Plataforma(1472, 408, 32, 32));
        plataformas.add(new Plataforma(1568, 440, 32, 32));
        plataformas.add(new Plataforma(1664, 376, 32, 32));
        plataformas.add(new Plataforma(1760, 440, 32, 32));
        plataformas.add(new Plataforma(1856, 408, 32, 32));
        plataformas.add(new Plataforma(1952, 472, 32, 32));

        // Entrada a arena de Arghon, mide 96px
        plataformas.add(new Plataforma(3200, 0, 32, 440));
        plataformas.add(new Plataforma(3968, 0, 32, 536));

        puntosControl.add(new PuntoControl(64, 472, 32, 64, 0, 64, 536 - altoIan));
        puntosControl.add(new PuntoControl(3100, 472, 32, 64, 1, 3100, 472 - altoIan));

        Point2D.Double inicio = obtenerPosicionPuntosControl(0);
        jugador = new Jugador(inicio.x, inicio.y, anchoIan, altoIan);

        enemigos.add(new Espectro(1, 1, 1.2, 576, 536 - altoEspectro, anchoEspectro, altoEspectro, 100.0, 300.0, 15.0));
        enemigos.add(new Espectro(2, 1, 1.2, 960, 536 - altoEspectro, anchoEspectro, altoEspectro, 100.0, 300.0, 15.0));
        enemigos.add(new Espectro(3, 1, 1.2, 2240, 440 - altoEspectro, anchoEspectro, altoEspectro, 100.0, 300.0, 15.0));
        enemigos.add(new Espectro(4, 1, 1.2, 2496, 344 - altoEspectro, anchoEspectro, altoEspectro, 100.0, 300.0, 15.0));

        List<Point2D.Double> destinos = new ArrayList<>();
        double piesArghon = altoArghon * 116.0 / 128.0;
        double yArghon = sueloArenaArghon - piesArghon;
        destinos.add(new Point2D.Double(izquierda.obtenerX() + (izquierda.obtenerAncho() - anchoArghon) / 2.0, izquierda.obtenerY() - piesArghon));
        destinos.add(new Point2D.Double(derecha.obtenerX() + (derecha.obtenerAncho() - anchoArghon) / 2.0, derecha.obtenerY() - piesArghon));
        destinos.add(new Point2D.Double(centro.obtenerX() + (centro.obtenerAncho() - anchoArghon) / 2.0, centro.obtenerY() - piesArghon));

        enemigos.add(new Arghon(5, 1, 2.0, 3560, yArghon, anchoArghon, altoArghon, destinos));

        //objetos.add(new ObjetoRecogible(576, 500, 32, 32, 1, ObjetoRecogible.Tipo.VIDA));
        objetos.add(new ObjetoRecogible(3100, 500, 32, 32, 2, ObjetoRecogible.Tipo.VIDA));
    }

    /**
     * Actualiza los personajes y proyectiles, desactiva los disparos fuera del mapa y crea Éxodo al derrotar a Arghon.
     * Requiere haber cargado el nivel.
     *
     * @param segundosTranscurridos tiempo transcurrido en segundos
     */
    public void actualizar(double segundosTranscurridos) {
        jugador.actualizar(segundosTranscurridos);
        for (Enemigo enemigo : enemigos) {
            enemigo.actualizar(segundosTranscurridos, jugador, this);
        }
        for (Proyectil proyectil : proyectiles) {
            proyectil.actualizar(segundosTranscurridos);
            if (proyectil.obtenerX() + proyectil.obtenerAncho() <= 0 ||
                    proyectil.obtenerX() >= ancho ||
                    proyectil.obtenerY() + proyectil.obtenerAlto() <= 0 ||
                    proyectil.obtenerY() >= alto) {
                proyectil.destruir();
            }
        }

        Arghon arghon = obtenerArghon();
        if (!exodoCreado && arghon != null && arghon.estaDerrotado()) {
            double x = arghon.obtenerX() + arghon.obtenerAncho() / 2.0 - 16;
            double y = plataformas.get(0).obtenerY() - 32;
            objetos.add(new ObjetoRecogible(x, y, 32, 32, 3, ObjetoRecogible.Tipo.EXODO));
            exodoCreado = true;
        }
    }

    /**
     * Comprueba si el jugador vivo puede recoger Éxodo después de derrotar al jefe.
     * Solo valida las condiciones; no retira ni marca el objeto como recogido.
     *
     * @param objeto objeto cuya recogida se quiere validar
     * @return {@code true} si el objeto pertenece al nivel, está disponible y toca al jugador
     */
    public boolean recogerExodo(ObjetoRecogible objeto) {
        if (objeto.obtenerTipo() != ObjetoRecogible.Tipo.EXODO) {
            return false;
        }
        if (!objetos.contains(objeto) || !objeto.estaDisponible()) {
            return false;
        }
        Arghon arghon = obtenerArghon();
        if (arghon == null || !arghon.estaDerrotado() || jugador.estaMuerto()) {
            return false;
        }
        return jugador.obtenerLimites().intersects(objeto.obtenerLimites());
    }

    /**
     * Incorpora un proyectil a la colección del nivel.
     *
     * @param proyectil disparo que se registra o evalúa
     */
    public void agregarProyectil(Proyectil proyectil) {
        proyectiles.add(proyectil);
    }

    /**
     * Retira de la colección los proyectiles marcados como inactivos.
     */
    public void eliminarProyectilesInactivos() {
        for (int i = proyectiles.size() - 1; i >= 0; i--) {
            if (!proyectiles.get(i).estaActivo()) {
                proyectiles.remove(i);
            }
        }
    }

    /**
     * Hace reaparecer al jugador y elimina los disparos y Éxodo.
     * Reinicia a Arghon y restablece la posición de los Espectro no eliminados.
     *
     * @param numero número que identifica el punto de control
     * @throws IllegalArgumentException si el punto de control no existe
     */
    public void reiniciarPuntoControl(int numero) {
        Point2D.Double posicion = obtenerPosicionPuntosControl(numero);
        if (posicion == null) {
            throw new IllegalArgumentException("No existe el punto de control " + numero);
        }
        jugador.reaparecer(posicion.x, posicion.y);
        proyectiles.clear();
        for (Enemigo enemigo : enemigos) {
            if (enemigo instanceof Arghon) {
                Arghon arghon = (Arghon) enemigo;
                arghon.reiniciarCombate();
            } else if (enemigo instanceof Espectro) {
                Espectro espectro = (Espectro) enemigo;
                espectro.restablecerTrasMuerteIan();
            }
        }

        for (int i = objetos.size() - 1; i >= 0; i--) {
            if (objetos.get(i).obtenerTipo() == ObjetoRecogible.Tipo.EXODO) {
                objetos.remove(i);
            }
        }
        exodoCreado = false;
    }

    /**
     * Busca las coordenadas de reaparición de un punto de control.
     *
     * @param numero número que identifica el punto de control
     * @return una nueva posición, o {@code null} si el número no existe
     */
    private Point2D.Double obtenerPosicionPuntosControl(int numero) {
        for (PuntoControl puntoControl : puntosControl) {
            if (puntoControl.obtenerNumero() == numero) {
                return puntoControl.obtenerPosicionReaparicion();
            }
        }
        return null;
    }

    /**
     * Busca una posición de reaparición para Espectro cerca del jugador.
     *
     * @param jugador jugador con el que interactúa el enemigo o el escenario
     * @param espectro enemigo cuyas dimensiones se usan para buscar la posición
     * @return la posición segura más cercana entre las candidatas, o {@code null} si no existe
     */
    public Point2D.Double buscarPosicion(Jugador jugador, Espectro espectro) {
        return buscarPosicionSegura(jugador, espectro.obtenerAncho(), espectro.obtenerAlto());
    }

    /**
     * Evalúa posiciones sobre plataformas a ambos lados del jugador y elige la candidata libre más cercana.
     *
     * @param jugador jugador con el que interactúa el enemigo o el escenario
     * @param anchoEspectro ancho del enemigo en píxeles
     * @param altoEspectro altura del enemigo en píxeles
     * @return la posición elegida, o {@code null} si ninguna es válida
     */
    private Point2D.Double buscarPosicionSegura(Jugador jugador, int anchoEspectro, int altoEspectro) {
        Rectangle2D ian = jugador.obtenerLimites();
        Point2D.Double mejor = null;
        double menorDistancia = Double.POSITIVE_INFINITY;
        for (int intento = 0; intento < 3; intento++) {
            double separacion = 100 + intento * (anchoEspectro + 4);
            double[] posicionesX = {ian.getMaxX() + separacion, ian.getMinX() - separacion - anchoEspectro};
            for (double x : posicionesX) {
                for (Plataforma plataforma : plataformas) {
                    if (x < plataforma.obtenerX() || x + anchoEspectro > plataforma.obtenerX() + plataforma.obtenerAncho()) {
                        continue;
                    }
                    double y = plataforma.obtenerY() - altoEspectro;
                    Rectangle2D area = new Rectangle2D.Double(x, y, anchoEspectro, altoEspectro);
                    if (!esZonaLibre(area, jugador)) {
                        continue;
                    }
                    double distancia = Math.hypot(area.getCenterX() - ian.getCenterX(),
                            area.getMaxY() - ian.getMaxY());
                    if (distancia < menorDistancia) {
                        mejor = new Point2D.Double(x, y);
                        menorDistancia = distancia;
                    }
                }
            }
        }
        return mejor;
    }

    /**
     * Comprueba los bordes del mapa y la separación respecto al jugador, plataformas, trampas y enemigos vivos.
     *
     * @param area rectángulo que se desea ocupar
     * @param jugador jugador con el que interactúa el enemigo o el escenario
     * @return {@code true} si el área está libre
     */
    private boolean esZonaLibre(Rectangle2D area, Jugador jugador) {
        if (area.getMinX() < 0 || area.getMaxX() > ancho || area.getMinY() < 0 || area.getMaxY() > alto
                || area.intersects(jugador.obtenerLimites())) {
            return false;
        }
        for (Plataforma plataforma : plataformas) {
            if (area.intersects(plataforma.obtenerLimites())) {
                return false;
            }
        }
        for (Trampa trampa : trampas) {
            if (area.intersects(trampa.obtenerLimites())) {
                return false;
            }
        }
        for (Enemigo enemigo : enemigos) {
            Rectangle2D margenEnemigo = new Rectangle2D.Double(enemigo.obtenerX() - 4, enemigo.obtenerY() - 4,
                    enemigo.obtenerAncho() + 8, enemigo.obtenerAlto() + 8);
            if (enemigo.estaVivo() && area.intersects(margenEnemigo)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Consulta jugador del nivel, o {@code null} si aún no se ha cargado.
     *
     * @return el jugador del nivel, o {@code null} si aún no se ha cargado
     */
    public Jugador obtenerJugador() {
        return jugador;
    }

    /**
     * Consulta lista interna modificable de enemigos.
     *
     * @return la lista interna modificable de enemigos
     */
    public List<Enemigo> obtenerEnemigos() {
        return enemigos;
    }

    /**
     * Consulta lista interna modificable de plataformas.
     *
     * @return la lista interna modificable de plataformas
     */
    public List<Plataforma> obtenerPlataformas() {
        return plataformas;
    }

    /**
     * Consulta lista interna modificable de trampas.
     *
     * @return la lista interna modificable de trampas
     */
    public List<Trampa> obtenerTrampas() {
        return trampas;
    }

    /**
     * Consulta lista interna modificable de proyectiles.
     *
     * @return la lista interna modificable de proyectiles
     */
    public List<Proyectil> obtenerProyectiles() {
        return proyectiles;
    }

    /**
     * Consulta lista interna modificable de puntos de control.
     *
     * @return la lista interna modificable de puntos de control
     */
    public List<PuntoControl> obtenerPuntosControl() {
        return puntosControl;
    }

    /**
     * Consulta lista interna modificable de objetos recogibles.
     *
     * @return la lista interna modificable de objetos recogibles
     */
    public List<ObjetoRecogible> obtenerObjetosRecogibles() {
        return objetos;
    }

    /**
     * Comprueba si el cuerpo completo de un jugador vivo está dentro de la arena.
     *
     * @return {@code true} si el jugador está contenido en la arena
     */
    public boolean jugadorEstaEnArenaArghon() {
        if (jugador == null || jugador.estaMuerto()) {
            return false;
        }
        Rectangle2D arena = new Rectangle2D.Double(inicioArenaArghon, 0,
                finArenaArghon - inicioArenaArghon, sueloArenaArghon);
        return arena.contains(jugador.obtenerLimites());
    }

    /**
     * Busca al jefe entre los enemigos del nivel.
     *
     * @return Arghon, o {@code null} si no está en la colección
     */
    public Arghon obtenerArghon() {
        for (Enemigo enemigo : enemigos) {
            if (enemigo instanceof Arghon) {
                return (Arghon) enemigo;
            }
        }
        return null;
    }

    /**
     * Consulta ancho en píxeles.
     *
     * @return el ancho en píxeles
     */
    public int obtenerAncho() {
        return ancho;
    }

    /**
     * Consulta altura en píxeles.
     *
     * @return la altura en píxeles
     */
    public int obtenerAlto() {
        return alto;
    }
}
