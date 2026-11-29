package MVC.modelo.entidades;

import MVC.modelo.mundo.Nivel;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

public class Arghon extends Enemigo {

    public enum Fase {NORMAL, FURIA}

    private static final double FURIA_VELOCIDAD = 600.0;
    private static final int SALUD_BASE = 200;
    private static final double VELOCIDAD_PROYECTIL = 300.0;
    private static final int CANTIDAD_PROYECTILES_LLUVIA = 7;
    private static final double SEPARACION_LLUVIA = 65.0;
    private static final double ALTURA_LLUVIA = 300.0;
    private static final double MARGEN_BORDE_LLUVIA = 16.0;
    private static final double IMPACTO_X = 42.0 / 128;
    private static final double IMPACTO_Y = 32.0 / 128;
    private static final double IMPACTO_ANCHO = 48.0 / 128;
    private static final double IMPACTO_ALTO = 84.0 / 128;
    private Fase fase;
    private boolean combateActivo;
    private int siguienteDestino;
    private double tiempoTeleport;
    private int filasPendientes;
    private double esperaFila;
    private double lluviaX;
    private double lluviaY;
    private double velocidadLluvia;
    private static final double INTERVALO_TELEPORT = 6.0;
    private static final double INTERVALO_FILA = 0.28;
    private final double xOrigen;
    private final double yOrigen;
    private final List<Point2D.Double> posicionesTeleport;

    public Arghon(int id, int danio, double cooldownAtaque,
                  double x, double y, int ancho, int alto,
                  List<Point2D.Double> posicionesTeletransporte) {
        super(id, danio, cooldownAtaque, x, y, ancho, alto,
                SALUD_BASE, 0.0);
        this.fase = Fase.NORMAL;
        this.xOrigen = x;
        this.yOrigen = y;
        this.combateActivo = false;
        this.tiempoTeleport = INTERVALO_TELEPORT;
        this.posicionesTeleport = new ArrayList<>();

        for (Point2D.Double posicion : posicionesTeletransporte) {
            this.posicionesTeleport.add(new Point2D.Double(posicion.x, posicion.y));
        }
    }

    public void iniciarCombate() {
        if (estaDerrotado() || combateActivo) {
            return;
        }
        combateActivo = true;
        reiniciarCooldown();
    }

    @Override
    public Rectangle2D obtenerLimitesImpacto() {
        return new Rectangle2D.Double(getX() + getAncho() * IMPACTO_X,
                getY() + getAlto() * IMPACTO_Y,
                getAncho() * IMPACTO_ANCHO, getAlto() * IMPACTO_ALTO);
    }

    @Override
    public void atacar(Jugador jugador, Nivel nivel) {
        if (!combateActivo || !puedeAtacar() || jugador == null || jugador.estaMuerto()) {
            return;
        }

        double centroX = getX() + getAncho() / 2.0;
        double centroJugadorX = jugador.obtenerLimitesImpacto().getCenterX();

        if (centroJugadorX >= centroX) {
            setDireccion(1);
        } else {
            setDireccion(-1);
        }

        double anchoLluvia = (CANTIDAD_PROYECTILES_LLUVIA - 1) * SEPARACION_LLUVIA;
        double inicioX = centroJugadorX - anchoLluvia / 2.0;
        double maximoInicioX = nivel.getAncho() - MARGEN_BORDE_LLUVIA - anchoLluvia;

        if (inicioX < MARGEN_BORDE_LLUVIA) {
            inicioX += Math.ceil((MARGEN_BORDE_LLUVIA - inicioX) / SEPARACION_LLUVIA) * SEPARACION_LLUVIA;
        } else if (inicioX > maximoInicioX) {
            inicioX -= Math.ceil((inicioX - maximoInicioX) / SEPARACION_LLUVIA) * SEPARACION_LLUVIA;
        }
        double origenY = Math.max(0.0, jugador.getY() - ALTURA_LLUVIA);

        double velocidadProyectil;
        if (fase == Fase.FURIA) {
            velocidadProyectil = FURIA_VELOCIDAD;
        } else {
            velocidadProyectil = VELOCIDAD_PROYECTIL;
        }
        lluviaX = inicioX;
        lluviaY = origenY;
        velocidadLluvia = velocidadProyectil;
        emitirFila(nivel);
        filasPendientes = 2;
        esperaFila = INTERVALO_FILA;
        reiniciarCooldown();
    }

    private void emitirFila(Nivel nivel) {
        for (int i = 0; i < CANTIDAD_PROYECTILES_LLUVIA; i++) {
            double x = lluviaX + i * SEPARACION_LLUVIA;
            Proyectil bala = new Proyectil(x, lluviaY, 0, 1, velocidadLluvia,
                    getDanio(), Proyectil.Origen.ENEMIGO, true);
            bala.establecerPosicion(x - bala.getAncho() / 2.0, lluviaY);
            nivel.agregarProyectil(bala);
        }
    }

    public void teletransportarse() {
        if (estaDerrotado()) {
            return;
        }
        if (posicionesTeleport.isEmpty()) return;
        Point2D.Double destino = posicionesTeleport.get(siguienteDestino);
        siguienteDestino = (siguienteDestino + 1) % posicionesTeleport.size();
        establecerPosicion(destino.x, destino.y);
    }

    @Override
    public void actualizar(double dt, Jugador jugador, Nivel nivel) {
        if (!combateActivo || jugador == null || jugador.estaMuerto() || dt <= 0 || !Double.isFinite(dt)) {
            return;
        }
        double multiplicadorVelocidad;
        if (fase == Fase.FURIA) {
            multiplicadorVelocidad = 1.7;
        } else {
            multiplicadorVelocidad = 1.0;
        }
        if (filasPendientes > 0) {
            esperaFila -= dt;
            while (filasPendientes > 0 && esperaFila <= 0) {
                emitirFila(nivel);
                filasPendientes--;
                esperaFila += INTERVALO_FILA;
            }
        }
        tiempoTeleport -= dt;
        if (tiempoTeleport <= 0) {
            teletransportarse();
            tiempoTeleport = INTERVALO_TELEPORT;
        }
        actualizarCooldown(dt * multiplicadorVelocidad);
        atacar(jugador, nivel);
    }

    @Override
    public boolean recibirDanio(int cantidad) {
        if (!combateActivo) {
            return false;
        }
        boolean daniado = super.recibirDanio(cantidad);
        if (!daniado) {
            return false;
        }
        if (getSalud() < 100) {
            fase = Fase.FURIA;
        }
        return true;
    }

    @Override
    public void morir() {
        if (estaVivo()) {
            return;
        }
        combateActivo = false;
    }

    public boolean estaDerrotado() {
        return getSalud() == 0;
    }

    public boolean estaEnCombate() {
        return combateActivo;
    }

    public Fase getFase() {
        return fase;
    }

    public void reiniciarCombate() {
        restaurarSalud();
        establecerPosicion(xOrigen, yOrigen);
        setDireccion(1);
        fase = Fase.NORMAL;
        combateActivo = false;
        siguienteDestino = 0;
        tiempoTeleport = INTERVALO_TELEPORT;
        filasPendientes = 0;
        esperaFila = 0;
        reiniciarCooldown();
    }
}
