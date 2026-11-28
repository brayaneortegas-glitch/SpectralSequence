package MVC.modelo.entidades;

import MVC.modelo.mundo.Nivel;
import MVC.modelo.mundo.Plataforma;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

public class Spectrum extends Enemigo {
    public enum Estado {NORMAL, PENDIENTE, RENACIDO, ELIMINADO}

    private static final double MULTIPLICADOR_VELOCIDAD = 1.4;
    private static final double TIEMPO_PARA_RENACER = 5.0;
    private static final double SEPARACION_ENEMIGOS = 4.0;
    private static final int SALUD_BASE = 12;
    private static final double IMPACTO_X = 12.0 / 48;
    private static final double IMPACTO_Y = 2.0 / 48;
    private static final double IMPACTO_ANCHO = 20.0 / 48;
    private static final double IMPACTO_ALTO = 42.0 / 48;

    private Estado estado = Estado.NORMAL;
    private final double rangoDeteccion;
    private final double rangoAtaque;
    private final double velocidadRenacido;
    private double segundosParaRenacer;
    private final double xOrigen;
    private final double yOrigen;

    public Spectrum(int id, int danio, double cooldownAtaque, double x, double y,
                    int ancho, int alto, double velocidad, double rangoDeteccion,
                    double rangoAtaque) {
        super(id, danio, cooldownAtaque, x, y, ancho, alto, SALUD_BASE, velocidad);
        this.rangoDeteccion = rangoDeteccion;
        this.velocidadRenacido = velocidad * MULTIPLICADOR_VELOCIDAD;
        this.rangoAtaque = rangoAtaque;
        this.xOrigen = x;
        this.yOrigen = y;
    }

    public Estado getEstado() {
        return estado;
    }

    @Override
    public Rectangle2D obtenerLimitesImpacto() {
        return new Rectangle2D.Double(getX() + getAncho() * IMPACTO_X,
                getY() + getAlto() * IMPACTO_Y,
                getAncho() * IMPACTO_ANCHO, getAlto() * IMPACTO_ALTO);
    }

    public boolean estaDisponible() {
        return estado == Estado.NORMAL || estado == Estado.RENACIDO;
    }

    public boolean detectar(Jugador jugador) {
        if (jugador == null || jugador.estaMuerto() || !estaDisponible()) {
            return false;
        }
        return calcularDistancia(jugador) <= rangoDeteccion;
    }

    public void perseguir(Jugador jugador, Nivel nivel, double dt) {
        if (dt <= 0.0 || !Double.isFinite(dt)) {
            return;
        }
        if (!detectar(jugador)) {
            return;
        }

        double centroJugador = jugador.getX() + jugador.getAncho() / 2.0;
        double centroEnemigo = getX() + getAncho() / 2.0;
        double diferenciaX = centroJugador - centroEnemigo;

        if (diferenciaX == 0.0) {
            return;
        }
        if (diferenciaX > 0) {
            setDireccion(1);
        } else {
            setDireccion(-1);
        }

        double separacion = Math.abs(diferenciaX) - (getAncho() + jugador.getAncho()) / 2.0;
        double distanciaRestante = separacion - rangoAtaque;
        if (distanciaRestante < 0) {
            distanciaRestante = 0;
        }

        double velocidad = getVelocidad();
        if (estado == Estado.RENACIDO) {
            velocidad = velocidadRenacido;
        }

        double paso = velocidad * dt;
        if (paso > distanciaRestante) {
            paso = distanciaRestante;
        }

        moverSinAtravesar(getDireccion() * paso, nivel);
    }

    private void moverSinAtravesar(double desplazamiento, Nivel nivel) {
        if (desplazamiento == 0.0) {
            return;
        }
        double destinoX = Math.max(0.0, Math.min(getX() + desplazamiento,
                nivel.getAncho() - getAncho()));
        Rectangle2D cuerpo = obtenerLimites();
        for (Plataforma plataforma : nivel.getPlataformas()) {
            destinoX = limitarContra(cuerpo, plataforma.obtenerLimites(), destinoX, desplazamiento, 0.0);
        }
        for (Enemigo enemigo : nivel.getEnemigos()) {
            if (enemigo != this && enemigo.estaVivo()) {
                destinoX = limitarContra(cuerpo, enemigo.obtenerLimites(), destinoX,
                        desplazamiento, SEPARACION_ENEMIGOS);
            }
        }
        establecerPosicion(destinoX, getY());
    }

    private double limitarContra(Rectangle2D cuerpo, Rectangle2D obstaculo,
                                 double destinoX, double desplazamiento, double separacion) {
        if (cuerpo.getMaxY() <= obstaculo.getMinY() || cuerpo.getMinY() >= obstaculo.getMaxY()) {
            return destinoX;
        }

        if (desplazamiento > 0.0 && cuerpo.getMaxX() <= obstaculo.getMinX()) {
            double limite = obstaculo.getMinX() - getAncho() - separacion;
            return Math.min(destinoX, Math.max(getX(), limite));
        }
        if (desplazamiento < 0.0 && cuerpo.getMinX() >= obstaculo.getMaxX()) {
            double limite = obstaculo.getMaxX() + separacion;
            return Math.max(destinoX, Math.min(getX(), limite));
        }
        return destinoX;
    }

    public void renacer(double x, double y) {
        if (estado != Estado.PENDIENTE || segundosParaRenacer > 0.0) {
            return;
        }
        establecerPosicion(x, y);
        restaurarSalud();
        segundosParaRenacer = 0.0;
        estado = Estado.RENACIDO;
    }

    public double calcularDistancia(Jugador jugador) {
        double dx = 0.0;
        double dy = 0.0;

        if (getX() + getAncho() < jugador.getX()) {
            dx = jugador.getX() - (getX() + getAncho());
        } else if (jugador.getX() + jugador.getAncho() < getX()) {
            dx = getX() - (jugador.getX() + jugador.getAncho());
        }

        if (getY() + getAlto() < jugador.getY()) {
            dy = jugador.getY() - (getY() + getAlto());
        } else if (jugador.getY() + jugador.getAlto() < getY()) {
            dy = getY() - (jugador.getY() + jugador.getAlto());
        }

        return Math.hypot(dx, dy);
    }

    public void restablecerTrasMuerteIan() {
        if (estado != Estado.ELIMINADO) {
            establecerPosicion(xOrigen, yOrigen);
        }
    }

    @Override
    public boolean recibirDanio(int cantidad) {
        if (!estaDisponible()) {
            return false;
        }
        return super.recibirDanio(cantidad);
    }

    @Override
    public void atacar(Jugador jugador, Nivel nivel) {
        if (!estaDisponible() || !puedeAtacar() || jugador == null || jugador.estaMuerto()) {
            return;
        }
        if (getY() < jugador.getY() + jugador.getAlto()
                && getY() + getAlto() > jugador.getY()
                && calcularDistancia(jugador) <= rangoAtaque) {
            jugador.recibirDanio(getDanio());
            reiniciarCooldown();
        }
    }

    @Override
    public void actualizar(double dt, Jugador jugador, Nivel nivel) {
        if (estado == Estado.ELIMINADO) {
            return;
        }
        if (estado == Estado.PENDIENTE) {
            segundosParaRenacer -= dt;
            if (segundosParaRenacer <= 0.0 && jugador != null && jugador.estaVivo()) {
                Point2D.Double pos = nivel.buscarPosicion(jugador, this);
                if (pos != null) {
                    renacer(pos.x, pos.y);
                }
            }
            return;
        }
        actualizarCooldown(dt);
        if (detectar(jugador)) {
            perseguir(jugador, nivel, dt);
            atacar(jugador, nivel);
        }
    }

    @Override
    public void morir() {
        if (estaVivo()) {
            return;
        }
        if (estado == Estado.NORMAL) {
            estado = Estado.PENDIENTE;
            segundosParaRenacer = TIEMPO_PARA_RENACER;
        } else if (estado == Estado.RENACIDO) {
            estado = Estado.ELIMINADO;
        }
    }
}
