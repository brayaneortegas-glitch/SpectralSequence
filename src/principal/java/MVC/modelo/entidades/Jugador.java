package MVC.modelo.entidades;

import java.awt.geom.Rectangle2D;

/**
 * Modela al personaje controlado por el usuario: movimiento, salto, disparo y poder.
 * Administra también la invulnerabilidad temporal y la reaparición.
 *
 * @author Brayan Estiven Ortega Soto
 */
public class Jugador extends Personaje {
    private static final int SALUD_BASE = 7;
    private static final double TOLERANCIA_TIEMPO = 0.000000001;
    private static final double VELOCIDAD_BASE = 220.0;
    private static final double SALTO = -460;
    private static final double CAIDA_G = 980.0;
    private static final int DANIO_BASE = 1;
    private static final int CARGA_MAX = 7;
    private static final double TIEMPO_PODER = 5.0;
    private static final double DURACION_INVULNERABILIDAD = 1.5;
    private static final double ALTURA_PISTOLA = 0.45;
    private static final double VELOCIDAD_PROYECTIL = 500;
    private static final double IMPACTO_X = 14.0 / 80;
    private static final double IMPACTO_Y = 8.0 / 72;
    private static final double IMPACTO_ANCHO = 26.0 / 80;
    private static final double IMPACTO_ALTO = 54.0 / 72;
    private static final double DURACION_ANIMACION_DISPARO = 0.20;

    private double velocidadY;
    private double esperaDisparo;
    private double aturdimientoRestante;
    private static final double INTERVALO_DISPARO = 0.20;
    private static final double DURACION_ATURDIMIENTO = 0.30;

    private boolean enSuelo;
    private int danioBase;
    private int cargaPoder;
    private boolean poderActivo;
    private double segundosPoder;
    private double invulnerabilidadRestante;
    private double tiempoDisparoRestante;
    private boolean caminando;

    /**
     * Crea un jugador con la salud y velocidad base.
     *
     * @param x coordenada horizontal en píxeles
     * @param y coordenada vertical en píxeles
     * @param ancho ancho en píxeles
     * @param alto altura en píxeles
     */
    public Jugador(double x, double y, int ancho, int alto) {
        super(x, y, ancho, alto, SALUD_BASE, VELOCIDAD_BASE);
        this.danioBase = DANIO_BASE;
    }

    /**
     * Desplaza horizontalmente al jugador si está vivo, sin aturdimiento y la dirección es válida.
     *
     * @param direccion orientación: -1 hacia la izquierda o 1 hacia la derecha
     * @param segundosTranscurridos tiempo transcurrido en segundos
     */
    public void mover(int direccion, double segundosTranscurridos) {
        if (!estaMuerto() && !estaAturdido() && (direccion == -1 || direccion == 1) && segundosTranscurridos > 0.0) {
            caminando = true;
        } else {
            caminando = false;
        }
        if (caminando) {
            establecerDireccion(direccion);
            establecerPosicion(obtenerX() + direccion * obtenerVelocidad() * segundosTranscurridos, obtenerY());
        }
    }

    /**
     * Inicia el salto si el jugador está en el suelo, vivo y sin aturdimiento.
     */
    public void saltar() {
        if (enSuelo && !estaMuerto() && !estaAturdido()) {
            velocidadY = SALTO;
            enSuelo = false;
        }
    }

    /**
     * Comprueba si continúa el bloqueo temporal por daño.
     *
     * @return {@code true} si queda tiempo de aturdimiento
     */
    public boolean estaAturdido() {
        return aturdimientoRestante > TOLERANCIA_TIEMPO;
    }

    /**
     * Consulta si una colisión lo ha situado sobre una superficie.
     *
     * @return {@code true} si está apoyado
     */
    public boolean estaEnSuelo() {
        return enSuelo;
    }

    /**
     * Consulta la protección temporal que se activa al recibir daño.
     *
     * @return {@code true} mientras dura la invulnerabilidad por daño
     */
    public boolean estaHerido() {
        return invulnerabilidadRestante > 0.0;
    }

    /**
     * Comprueba si el jugador se mueve horizontalmente sobre el suelo.
     *
     * @return {@code true} si camina apoyado
     */
    public boolean estaCaminando() {
        return caminando && enSuelo;
    }

    /**
     * Consulta la duración visual del último disparo.
     *
     * @return {@code true} mientras debe mostrarse la animación
     */
    public boolean estaDisparando() {
        return tiempoDisparoRestante > 0.0;
    }

    /**
     * Aplica la gravedad y reduce los tiempos de disparo, aturdimiento, poder e invulnerabilidad.
     * El apoyo en el suelo se vuelve a determinar mediante las colisiones.
     *
     * @param segundosTranscurridos tiempo transcurrido en segundos
     */
    public void actualizar(double segundosTranscurridos) {
        esperaDisparo = Math.max(0.0, esperaDisparo - segundosTranscurridos);
        aturdimientoRestante = Math.max(0.0, aturdimientoRestante - segundosTranscurridos);
        velocidadY += CAIDA_G * segundosTranscurridos;
        establecerPosicion(obtenerX(), obtenerY() + velocidadY * segundosTranscurridos);
        enSuelo = false;

        if (poderActivo) {
            segundosPoder -= segundosTranscurridos;
            if (segundosPoder <= 0.0) {
                segundosPoder = 0.0;
                poderActivo = false;
            }
        }

        if (invulnerabilidadRestante > 0.0) {
            invulnerabilidadRestante = Math.max(0.0, invulnerabilidadRestante - segundosTranscurridos);
        }
        tiempoDisparoRestante = Math.max(0.0, tiempoDisparoRestante - segundosTranscurridos);
    }

    /**
     * Coloca los pies sobre una superficie y detiene la caída.
     *
     * @param ySuperior coordenada vertical de la superficie de apoyo
     */
    public void aterrizarSobre(double ySuperior) {
        establecerPosicion(obtenerX(), ySuperior - obtenerAlto());
        velocidadY = 0.0;
        enSuelo = true;
    }

    /**
     * Corrige la coordenada horizontal después de una colisión.
     *
     * @param xPermitida coordenada horizontal corregida
     */
    public void ajustarHorizontal(double xPermitida) {
        establecerPosicion(xPermitida, obtenerY());
    }

    /**
     * Crea un disparo en la orientación actual si el jugador puede atacar.
     *
     * @return el proyectil creado, o {@code null} si está muerto, aturdido o debe esperar
     */
    public Proyectil disparar() {
        if (estaMuerto() || estaAturdido() || esperaDisparo > TOLERANCIA_TIEMPO) {
            return null;
        }
        esperaDisparo = INTERVALO_DISPARO;
        Rectangle2D cuerpo = obtenerLimitesImpacto();
        int direccion = obtenerDireccion();
        double x;
        if (direccion == 1) {
            x = cuerpo.getMaxX();
        } else {
            x = cuerpo.getMinX();
        }
        double y = obtenerY() + obtenerAlto() * ALTURA_PISTOLA;
        Proyectil bala = new Proyectil(x, y, obtenerDireccion(), 0.0,
                VELOCIDAD_PROYECTIL, obtenerDanioActual(), Proyectil.Origen.JUGADOR);

        if (direccion < 0) {
            x -= bala.obtenerAncho();
        }
        y -= bala.obtenerAlto() / 2.0;
        bala.establecerPosicion(x, y);

        tiempoDisparoRestante = DURACION_ANIMACION_DISPARO;
        return bala;
    }

    /**
     * Calcula el área vulnerable del cuerpo según su orientación.
     *
     * @return el rectángulo de impacto ajustado al personaje
     */
    @Override
    public Rectangle2D obtenerLimitesImpacto() {
        double inicioX;
        if (obtenerDireccion() == 1) {
            inicioX = IMPACTO_X;
        } else {
            inicioX = 1.0 - IMPACTO_X - IMPACTO_ANCHO;
        }
        return new Rectangle2D.Double(obtenerX() + obtenerAncho() * inicioX,
                obtenerY() + obtenerAlto() * IMPACTO_Y,
                obtenerAncho() * IMPACTO_ANCHO, obtenerAlto() * IMPACTO_ALTO);
    }

    /**
     * Calcula el daño del disparo, duplicado mientras el poder está activo.
     *
     * @return el daño que causa un proyectil nuevo
     */
    public int obtenerDanioActual() {
        if (poderActivo) {
            return danioBase * 2;
        } else {
            return danioBase;
        }
    }

    /**
     * Aplica daño si no existe protección y activa el aturdimiento y la invulnerabilidad temporal.
     *
     * @param cantidad puntos de daño que se intentan aplicar
     * @return {@code true} si se descontó salud
     */
    @Override
    public boolean recibirDanio(int cantidad) {
        if (cantidad <= 0 || estaMuerto() || poderActivo || invulnerabilidadRestante > 0.0) {
            return false;
        }
        super.recibirDanio(cantidad);
        invulnerabilidadRestante = DURACION_INVULNERABILIDAD;
        aturdimientoRestante = DURACION_ATURDIMIENTO;
        caminando = false;
        return true;
    }

    /**
     * Añade una carga de poder si no está activo y aún no se alcanzó el máximo.
     */
    public void registrarImpactoValido() {
        if (!poderActivo && cargaPoder < CARGA_MAX) {
            cargaPoder++;
        }
    }

    /**
     * Consulta cantidad acumulada de cargas de poder.
     *
     * @return la cantidad acumulada de cargas de poder
     */
    public int obtenerCargaPoder() {
        return cargaPoder;
    }

    /**
     * Consume las siete cargas para activar cinco segundos de poder si el jugador puede hacerlo.
     *
     * @return {@code true} si el poder se activó
     */
    public boolean activarPoder() {
        if (!estaMuerto() && !estaAturdido() && cargaPoder == CARGA_MAX && !poderActivo) {
            cargaPoder = 0;
            poderActivo = true;
            segundosPoder = TIEMPO_PODER;
            return true;
        }
        return false;
    }

    /**
     * Consulta {@code true} si el poder está activo.
     *
     * @return {@code true} si el poder está activo
     */
    public boolean tienePoderActivo() {
        return poderActivo;
    }

    /**
     * Agota la salud del jugador e ignora las protecciones del poder y de invulnerabilidad.
     */
    public void morirPorPinchos() {
        if (!estaMuerto()) {
            poderActivo = false;
            segundosPoder = 0.0;
            invulnerabilidadRestante = 0.0;
            super.recibirDanio(obtenerSalud());
        }
    }

    /**
     * Detiene la velocidad vertical y desactiva el poder como reacción a la muerte.
     */
    @Override
    public void morir() {
        velocidadY = 0.0;
        poderActivo = false;
    }

    /**
     * Comprueba si el jugador agotó su salud.
     *
     * @return {@code true} si no está vivo
     */
    public boolean estaMuerto() {
        return !estaVivo();
    }

    /**
     * Restaura la salud en la posición indicada y reinicia el movimiento, el poder y los temporizadores.
     *
     * @param x coordenada horizontal en píxeles
     * @param y coordenada vertical en píxeles
     */
    public void reaparecer(double x, double y) {
        establecerPosicion(x, y);
        restaurarSalud();
        esperaDisparo = 0.0;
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
