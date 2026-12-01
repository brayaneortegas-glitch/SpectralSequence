package MVC.modelo.mundo;

import MVC.modelo.entidades.Enemigo;
import MVC.modelo.entidades.Jugador;
import MVC.modelo.entidades.Proyectil;
import MVC.modelo.objetos.ObjetoRecogible;

import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Detecta contactos entre los elementos del nivel y ajusta al jugador frente a las plataformas.
 * Devuelve los impactos y objetos encontrados para que el controlador resuelva sus efectos.
 *
 * @author Brayan Estiven Ortega Soto
 */
public class GestorColisiones {
    /** Prepara la detección de contactos. */
    public GestorColisiones() {
    }

    /**
     * Resuelve los solapamientos del jugador con las plataformas mediante ajustes de apoyo o posición horizontal.
     *
     * @param nivel nivel que contiene los elementos del juego
     */
    public void validarMundo(Nivel nivel) {
        Jugador jugador = nivel.obtenerJugador();
        if (jugador == null || jugador.estaMuerto()) {
            return;
        }
        Rectangle2D limitesJugador = jugador.obtenerLimites();

        for (Plataforma plataforma : nivel.obtenerPlataformas()) {
            Rectangle2D limitesPlat = plataforma.obtenerLimites();
            if (!limitesJugador.intersects(limitesPlat)) {
                continue;
            }

            double solapeIzq = limitesJugador.getMaxX() - limitesPlat.getMinX();
            double solapeDer = limitesPlat.getMaxX() - limitesJugador.getMinX();
            double solapeArriba = limitesJugador.getMaxY() - limitesPlat.getMinY();
            double solapeAbajo = limitesPlat.getMaxY() - limitesJugador.getMinY();

            if (Math.min(solapeArriba, solapeAbajo) <= Math.min(solapeIzq, solapeDer)) {
                if (solapeArriba <= solapeAbajo) {
                    jugador.aterrizarSobre(limitesPlat.getMinY());
                    limitesJugador = jugador.obtenerLimites();
                }
            } else {
                if (solapeIzq <= solapeDer) {
                    jugador.ajustarHorizontal(limitesPlat.getMinX() - jugador.obtenerAncho());
                } else {
                    jugador.ajustarHorizontal(limitesPlat.getMaxX());
                }
                limitesJugador = jugador.obtenerLimites();
            }
        }
    }

    /**
     * Comprueba si un jugador vivo toca alguna trampa.
     *
     * @param nivel nivel que contiene los elementos del juego
     * @return {@code true} si sus límites intersectan una trampa
     */
    public boolean tocaPinchos(Nivel nivel) {
        Jugador jugador = nivel.obtenerJugador();
        if (jugador == null || jugador.estaMuerto()) {
            return false;
        }
        for (Trampa trampa : nivel.obtenerTrampas()) {
            if (jugador.obtenerLimites().intersects(trampa.obtenerLimites())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Detecta los objetivos alcanzados por los proyectiles activos sin aplicarles daño.
     * Destruye los disparos que chocan con plataformas si no pueden atravesarlas.
     *
     * @param nivel nivel que contiene los elementos del juego
     * @return los impactos detectados, como máximo uno por proyectil
     */
    public List<Impacto> detectarImpactos(Nivel nivel) {
        List<Impacto> impactos = new ArrayList<>();
        for (Proyectil proyectil : nivel.obtenerProyectiles()) {
            if (!proyectil.estaActivo()) {
                continue;
            }

            if (!proyectil.atraviesaPlataformas() && tocaPlataforma(proyectil, nivel)) {
                proyectil.destruir();
                continue;
            }

            Rectangle2D limites = proyectil.obtenerLimites();
            if (proyectil.obtenerOrigen() == Proyectil.Origen.JUGADOR) {
                for (Enemigo enemigo : nivel.obtenerEnemigos()) {
                    if (enemigo.estaVivo() && limites.intersects(enemigo.obtenerLimitesImpacto())) {
                        impactos.add(new Impacto(proyectil, enemigo));
                        break;
                    }
                }
            } else {
                Jugador jugador = nivel.obtenerJugador();
                if (jugador != null && jugador.estaVivo()
                        && limites.intersects(jugador.obtenerLimitesImpacto())) {
                    impactos.add(new Impacto(proyectil, jugador));
                }
            }
        }
        return impactos;
    }

    /**
     * Comprueba el contacto de un proyectil con las plataformas.
     *
     * @param proyectil disparo que se registra o evalúa
     * @param nivel nivel que contiene los elementos del juego
     * @return {@code true} si intersecta alguna plataforma
     */
    private boolean tocaPlataforma(Proyectil proyectil, Nivel nivel) {
        for (Plataforma plataforma : nivel.obtenerPlataformas()) {
            if (proyectil.obtenerLimites().intersects(plataforma.obtenerLimites())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Busca el punto de control de mayor número que toca el jugador vivo.
     *
     * @param nivel nivel que contiene los elementos del juego
     * @return el número detectado, o -1 si no hay contacto
     */
    public int detectarPuntoControl(Nivel nivel) {
        Jugador jugador = nivel.obtenerJugador();
        if (jugador == null || jugador.estaMuerto()) {
            return -1;
        }
        int numeroDetectado = -1;
        for (PuntoControl puntoControl : nivel.obtenerPuntosControl()) {
            if (jugador.obtenerLimites().intersects(puntoControl.obtenerLimites())
                    && puntoControl.obtenerNumero() > numeroDetectado) {
                numeroDetectado = puntoControl.obtenerNumero();
            }
        }
        return numeroDetectado;
    }

    /**
     * Busca los objetos disponibles que toca un jugador vivo, sin recogerlos.
     *
     * @param nivel nivel que contiene los elementos del juego
     * @return una lista nueva con los objetos encontrados
     */
    public List<ObjetoRecogible> detectarObjetos(Nivel nivel) {
        List<ObjetoRecogible> encontrados = new ArrayList<>();
        Jugador jugador = nivel.obtenerJugador();
        if (jugador == null || jugador.estaMuerto()) {
            return encontrados;
        }
        for (ObjetoRecogible objeto : nivel.obtenerObjetosRecogibles()) {
            if (objeto.estaDisponible()
                    && jugador.obtenerLimites().intersects(objeto.obtenerLimites())) {
                encontrados.add(objeto);
            }
        }
        return encontrados;
    }
}
