package MVC.modelo.entidades;

import MVC.modelo.mundo.Nivel;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa al jefe que se teletransporta y lanza lluvias de proyectiles.
 * Su combate debe activarse y entra en furia cuando su salud baja de 100.
 *
 * @author Brayan Estiven Ortega Soto
 */
public class Arghon extends Enemigo {

    /** Fases que determinan la intensidad de los ataques del jefe. */
    public enum Fase {
        /** Ataques con velocidad y espera normales. */
        NORMAL,
        /** Proyectiles más rápidos y menor espera efectiva entre ataques. */
        FURIA
    }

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

    /**
     * Crea al jefe en fase normal y con el combate inactivo.
     *
     * @param id identificador del enemigo
     * @param danio puntos de daño que causa el ataque
     * @param cooldownAtaque intervalo entre ataques en segundos
     * @param x coordenada horizontal en píxeles
     * @param y coordenada vertical en píxeles
     * @param ancho ancho en píxeles
     * @param alto altura en píxeles
     * @param posicionesTeletransporte destinos de teletransporte, copiados en el orden recibido
     */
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

    /**
     * Activa el combate y prepara la espera inicial, salvo que ya esté activo o derrotado.
     */
    public void iniciarCombate() {
        if (estaDerrotado() || combateActivo) {
            return;
        }
        combateActivo = true;
        reiniciarCooldown();
    }

    /**
     * Calcula el área vulnerable dentro de la imagen del jefe.
     *
     * @return el rectángulo que puede recibir proyectiles
     */
    @Override
    public Rectangle2D obtenerLimitesImpacto() {
        return new Rectangle2D.Double(getX() + getAncho() * IMPACTO_X,
                getY() + getAlto() * IMPACTO_Y,
                getAncho() * IMPACTO_ANCHO, getAlto() * IMPACTO_ALTO);
    }

    /**
     * Inicia una lluvia de tres filas orientada a la posición del jugador, si puede atacar.
     * Emite la primera fila y deja las otras dos pendientes para próximas actualizaciones.
     *
     * @param jugador jugador con el que interactúa el enemigo o el escenario
     * @param nivel nivel que contiene los elementos del juego
     */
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

    /**
     * Añade al nivel una fila de proyectiles descendentes que atraviesan plataformas.
     *
     * @param nivel nivel que contiene los elementos del juego
     */
    private void emitirFila(Nivel nivel) {
        for (int i = 0; i < CANTIDAD_PROYECTILES_LLUVIA; i++) {
            double x = lluviaX + i * SEPARACION_LLUVIA;
            Proyectil bala = new Proyectil(x, lluviaY, 0, 1, velocidadLluvia,
                    getDanio(), Proyectil.Origen.ENEMIGO, true);
            bala.establecerPosicion(x - bala.getAncho() / 2.0, lluviaY);
            nivel.agregarProyectil(bala);
        }
    }

    /**
     * Traslada al jefe al siguiente destino de la lista de forma circular, si no está derrotado.
     */
    public void teletransportarse() {
        if (estaDerrotado()) {
            return;
        }
        if (posicionesTeleport.isEmpty()) return;
        Point2D.Double destino = posicionesTeleport.get(siguienteDestino);
        siguienteDestino = (siguienteDestino + 1) % posicionesTeleport.size();
        establecerPosicion(destino.x, destino.y);
    }

    /**
     * Procesa las filas pendientes, el teletransporte y la espera entre ataques durante el combate.
     * En furia reduce más rápido la espera de ataque; ignora tiempos no positivos o no finitos.
     *
     * @param dt tiempo transcurrido en segundos
     * @param jugador jugador con el que interactúa el enemigo o el escenario
     * @param nivel nivel que contiene los elementos del juego
     */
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

    /**
     * Aplica daño durante el combate y activa la furia si la salud queda por debajo de 100.
     *
     * @param cantidad puntos de daño que se intentan aplicar
     * @return {@code true} si se aplicó el daño
     */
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

    /**
     * Desactiva el combate cuando el jefe ya no tiene salud.
     */
    @Override
    public void morir() {
        if (estaVivo()) {
            return;
        }
        combateActivo = false;
    }

    /**
     * Comprueba si el jefe agotó su salud.
     *
     * @return {@code true} si su salud es cero
     */
    public boolean estaDerrotado() {
        return getSalud() == 0;
    }

    /**
     * Consulta si se activó el enfrentamiento.
     *
     * @return {@code true} si el combate está activo
     */
    public boolean estaEnCombate() {
        return combateActivo;
    }

    /**
     * Consulta fase actual del combate.
     *
     * @return la fase actual del combate
     */
    public Fase getFase() {
        return fase;
    }

    /**
     * Restaura la salud, la posición inicial y la fase normal, y reinicia los tiempos del combate.
     */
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
