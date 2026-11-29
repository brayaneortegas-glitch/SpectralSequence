package MVC.modelo.entidades;

import MVC.modelo.mundo.Nivel;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

public class Spectrum extends Enemigo {
    public enum Estado {NORMAL, PENDIENTE, RENACIDO, ELIMINADO}

    private static final double MULTIPLICADOR_VELOCIDAD = 1.4;
    private static final double TIEMPO_PARA_RENACER = 5.0;
    private static final double SEPARACION_ENEMIGOS = 4.0;
    private static final int SALUD_BASE = 12;
    private static final double TOLERANCIA_DISTANCIA = 0.000001;
    private static final double IMPACTO_X = 12.0 / 48;
    private static final double IMPACTO_Y = 2.0 / 48;
    private static final double IMPACTO_ANCHO = 20.0 / 48;
    private static final double IMPACTO_ALTO = 42.0 / 48;

    private static final double DURACION_ATAQUE = 0.30;
    private static final double DURACION_HERIDA = 0.25;
    private double ataqueRestante;
    private double heridaRestante;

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

    public boolean estaAtacando() {
        return estaDisponible() && ataqueRestante > 0.0;
    }

    public boolean estaHerido() {
        return estaDisponible() && heridaRestante > 0.0;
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

        double dx = jugador.obtenerLimites().getCenterX() - obtenerLimites().getCenterX();
        double dy = jugador.obtenerLimites().getCenterY() - obtenerLimites().getCenterY();
        double longitud = Math.hypot(dx, dy);
        double restante = Math.max(0.0, calcularDistancia(jugador) - rangoAtaque);
        if (longitud == 0.0 || restante == 0.0) {
            return;
        }
        if (dx > 0.0) {
            setDireccion(1);
        } else if (dx < 0.0) {
            setDireccion(-1);
        }
        double velocidad;
        if (estado == Estado.RENACIDO) {
            velocidad = velocidadRenacido;
        } else {
            velocidad = getVelocidad();
        }
        double paso = Math.min(velocidad * dt, restante);
        moverSinAtravesar(dx / longitud * paso, nivel);
        moverVertical(dy / longitud * paso, nivel);
    }

    private void moverVertical(double paso, Nivel nivel) {
        double destino = Math.max(0.0, Math.min(getY() + paso, nivel.getAlto() - getAlto()));
        Rectangle2D cuerpo = obtenerLimites();
        for (Enemigo enemigo : nivel.getEnemigos()) {
            if (enemigo != this && enemigo.estaVivo()) {
                destino = limitarVertical(cuerpo, enemigo.obtenerLimites(), destino, paso, SEPARACION_ENEMIGOS);
            }
        }
        establecerPosicion(getX(), destino);
    }

    private double limitarVertical(Rectangle2D cuerpo, Rectangle2D obstaculo,
                                   double destino, double paso, double margen) {
        if (cuerpo.getMaxX() <= obstaculo.getMinX() || cuerpo.getMinX() >= obstaculo.getMaxX()) return destino;
        if (paso > 0 && cuerpo.getMaxY() <= obstaculo.getMinY()) {
            return Math.min(destino, Math.max(getY(), obstaculo.getMinY() - getAlto() - margen));
        }
        if (paso < 0 && cuerpo.getMinY() >= obstaculo.getMaxY()) {
            return Math.max(destino, Math.min(getY(), obstaculo.getMaxY() + margen));
        }
        return destino;
    }

    private void moverSinAtravesar(double desplazamiento, Nivel nivel) {
        if (desplazamiento == 0.0) {
            return;
        }
        double destinoX = Math.max(0.0, Math.min(getX() + desplazamiento,
                nivel.getAncho() - getAncho()));
        Rectangle2D cuerpo = obtenerLimites();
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
        ataqueRestante = 0.0;
        heridaRestante = 0.0;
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
        ataqueRestante = 0.0;
        heridaRestante = 0.0;
        if (estado != Estado.ELIMINADO) {
            establecerPosicion(xOrigen, yOrigen);
        }
    }

    @Override
    public boolean recibirDanio(int cantidad) {
        if (!estaDisponible()) {
            return false;
        }
        boolean recibido = super.recibirDanio(cantidad);
        if (recibido && estaDisponible()) heridaRestante = DURACION_HERIDA;
        return recibido;
    }

    @Override
    public void atacar(Jugador jugador, Nivel nivel) {
        if (!estaDisponible() || !puedeAtacar() || jugador == null || jugador.estaMuerto()) {
            return;
        }
        if (calcularDistancia(jugador) <= rangoAtaque + TOLERANCIA_DISTANCIA) {
            ataqueRestante = DURACION_ATAQUE;
            jugador.recibirDanio(getDanio());
            reiniciarCooldown();
        }
    }

    @Override
    public void actualizar(double dt, Jugador jugador, Nivel nivel) {
        if (dt <= 0.0 || !Double.isFinite(dt)) return;
        ataqueRestante = Math.max(0.0, ataqueRestante - dt);
        heridaRestante = Math.max(0.0, heridaRestante - dt);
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
        ataqueRestante = 0.0;
        heridaRestante = 0.0;
        if (estado == Estado.NORMAL) {
            estado = Estado.PENDIENTE;
            segundosParaRenacer = TIEMPO_PARA_RENACER;
        } else if (estado == Estado.RENACIDO) {
            estado = Estado.ELIMINADO;
        }
    }
}
