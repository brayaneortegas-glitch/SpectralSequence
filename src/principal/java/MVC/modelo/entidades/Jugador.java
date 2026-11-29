package MVC.modelo.entidades;

import java.awt.geom.Rectangle2D;

public class Jugador extends Personaje {
    private static final int SALUD_BASE = 7;
    private static final double TOLERANCIA_TIEMPO = 0.000000001;
    private static final double VELOCIDAD_BASE = 220.0;
    private static final double SALTO = -460;
    private static final double CAIDA_G = 980.0;
    private static final int DANIO_BASE = 1;
    private static final int CARGA_MAX = 7;
    private static final double TIEMPO_PODER = 5.0;
    private static final double COOLDOWN_INVULNERABILIDAD = 1.5;
    private static final double ALTURA_PISTOLA = 0.45;
    private static final double VELOCIDAD_PROYECTIL = 500;
    private static final double IMPACTO_X = 14.0 / 80;
    private static final double IMPACTO_Y = 8.0 / 72;
    private static final double IMPACTO_ANCHO = 26.0 / 80;
    private static final double IMPACTO_ALTO = 54.0 / 72;
    private static final double DURACION_ANIMACION_DISPARO = 0.20;

    private double velocidadY;
    private double cooldownDisparo;
    private double aturdimientoRestante;
    private static final double COOLDOWN_DISPARO = 0.20;
    private static final double DURACION_ATURDIMIENTO = 0.30;

    private boolean enSuelo;
    private int danioBase;
    private int cargaPoder;
    private boolean poderActivo;
    private double segundosPoder;
    private double invulnerabilidadRestante;
    private double tiempoDisparoRestante;
    private boolean caminando;

    public Jugador(double x, double y, int ancho, int alto) {
        super(x, y, ancho, alto, SALUD_BASE, VELOCIDAD_BASE);
        this.danioBase = DANIO_BASE;
    }

    public void mover(int direccion, double dt) {
        if (!estaMuerto() && !estaAturdido() && (direccion == -1 || direccion == 1) && dt > 0.0) {
            caminando = true;
        } else {
            caminando = false;
        }
        if (caminando) {
            setDireccion(direccion);
            establecerPosicion(getX() + direccion * getVelocidad() * dt, getY());
        }
    }

    public void saltar() {
        if (enSuelo && !estaMuerto() && !estaAturdido()) {
            velocidadY = SALTO;
            enSuelo = false;
        }
    }

    public boolean estaAturdido() {
        return aturdimientoRestante > TOLERANCIA_TIEMPO;
    }

    public boolean estaEnSuelo() {
        return enSuelo;
    }

    public boolean estaHerido() {
        return invulnerabilidadRestante > 0.0;
    }

    public boolean estaCaminando() {
        return caminando && enSuelo;
    }

    public boolean estaDisparando() {
        return tiempoDisparoRestante > 0.0;
    }

    public void actualizar(double dt) {
        cooldownDisparo = Math.max(0.0, cooldownDisparo - dt);
        aturdimientoRestante = Math.max(0.0, aturdimientoRestante - dt);
        velocidadY += CAIDA_G * dt;
        establecerPosicion(getX(), getY() + velocidadY * dt);
        enSuelo = false;

        if (poderActivo) {
            segundosPoder -= dt;
            if (segundosPoder <= 0.0) {
                segundosPoder = 0.0;
                poderActivo = false;
            }
        }

        if (invulnerabilidadRestante > 0.0) {
            invulnerabilidadRestante = Math.max(0.0, invulnerabilidadRestante - dt);
        }
        tiempoDisparoRestante = Math.max(0.0, tiempoDisparoRestante - dt);
    }

    public void aterrizarSobre(double ySuperior) {
        establecerPosicion(getX(), ySuperior - getAlto());
        velocidadY = 0.0;
        enSuelo = true;
    }

    public void ajustarHorizontal(double xPermitida) {
        establecerPosicion(xPermitida, getY());
    }

    public Proyectil disparar() {
        if (estaMuerto() || estaAturdido() || cooldownDisparo > TOLERANCIA_TIEMPO) {
            return null;
        }
        cooldownDisparo = COOLDOWN_DISPARO;
        Rectangle2D cuerpo = obtenerLimitesImpacto();
        int direccion = getDireccion();
        double x;
        if (direccion == 1) {
            x = cuerpo.getMaxX();
        } else {
            x = cuerpo.getMinX();
        }
        double y = getY() + getAlto() * ALTURA_PISTOLA;
        Proyectil bala = new Proyectil(x, y, getDireccion(), 0.0,
                VELOCIDAD_PROYECTIL, getDanioActual(), Proyectil.Origen.JUGADOR);

        if (direccion < 0) {
            x -= bala.getAncho();
        }
        y -= bala.getAlto() / 2.0;
        bala.establecerPosicion(x, y);

        tiempoDisparoRestante = DURACION_ANIMACION_DISPARO;
        return bala;
    }

    @Override
    public Rectangle2D obtenerLimitesImpacto() {
        double inicioX;
        if (getDireccion() == 1) {
            inicioX = IMPACTO_X;
        } else {
            inicioX = 1.0 - IMPACTO_X - IMPACTO_ANCHO;
        }
        return new Rectangle2D.Double(getX() + getAncho() * inicioX,
                getY() + getAlto() * IMPACTO_Y,
                getAncho() * IMPACTO_ANCHO, getAlto() * IMPACTO_ALTO);
    }

    public int getDanioActual() {
        if (poderActivo) {
            return danioBase * 2;
        } else {
            return danioBase;
        }
    }

    @Override
    public boolean recibirDanio(int cantidad) {
        if (cantidad <= 0 || estaMuerto() || poderActivo || invulnerabilidadRestante > 0.0) {
            return false;
        }
        super.recibirDanio(cantidad);
        invulnerabilidadRestante = COOLDOWN_INVULNERABILIDAD;
        aturdimientoRestante = DURACION_ATURDIMIENTO;
        caminando = false;
        return true;
    }

    public void registrarImpactoValido() {
        if (!poderActivo && cargaPoder < CARGA_MAX) {
            cargaPoder++;
        }
    }

    public int getCargaPoder() {
        return cargaPoder;
    }

    public boolean activarPoder() {
        if (!estaMuerto() && !estaAturdido() && cargaPoder == CARGA_MAX && !poderActivo) {
            cargaPoder = 0;
            poderActivo = true;
            segundosPoder = TIEMPO_PODER;
            return true;
        }
        return false;
    }

    public boolean isPoderActivo() {
        return poderActivo;
    }

    public void morirPorPinchos() {
        if (!estaMuerto()) {
            poderActivo = false;
            segundosPoder = 0.0;
            invulnerabilidadRestante = 0.0;
            super.recibirDanio(getSalud());
        }
    }

    @Override
    public void morir() {
        velocidadY = 0.0;
        poderActivo = false;
    }

    public boolean estaMuerto() {
        return !estaVivo();
    }

    public void reaparecer(double x, double y) {
        establecerPosicion(x, y);
        restaurarSalud();
        cooldownDisparo = 0.0;
        aturdimientoRestante = 0.0;
        tiempoDisparoRestante = 0.0;
        caminando = false;
        velocidadY = 0.0;
        enSuelo = false;
        poderActivo = false;
        segundosPoder = 0.0;
        cargaPoder = 0;
        invulnerabilidadRestante = 0.0;
    }
}
