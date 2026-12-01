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

    /** Velocidad de los proyectiles del jefe durante la fase de furia. */
    private double furiaVelocidad = 600.0;
    /** Velocidad del proyectil, en píxeles por segundo. */
    private double velocidadProyectil = 300.0;
    /** Número de proyectiles que contiene una fila del ataque del jefe. */
    private int cantidadProyectilesLluvia = 7;
    /** Separacion lluvia en el escenario, en píxeles. */
    private double separacionLluvia = 65.0;
    /** Distancia en píxeles por encima del jugador donde comienza la lluvia. */
    private double alturaLluvia = 300.0;
    /** Distancia mínima en píxeles entre la lluvia y el borde del nivel. */
    private double margenBordeLluvia = 16.0;
    /** Desplazamiento relativo del área de impacto dentro del dibujo. */
    private double impactoX = 42.0 / 128;
    /** Desplazamiento relativo del área de impacto dentro del dibujo. */
    private double impactoY = 32.0 / 128;
    /** Proporción del dibujo que ocupa el área de impacto. */
    private double impactoAncho = 48.0 / 128;
    /** Proporción del dibujo que ocupa el área de impacto. */
    private double impactoAlto = 84.0 / 128;
    /** Fase que determina el patrón de ataque de Arghon. */
    private Fase fase;
    /** Indica si el jugador ya activó la pelea con Arghon. */
    private boolean combateActivo;
    /** Índice del próximo destino del jefe en la arena. */
    private int siguienteDestino;
    /** Tiempo teletransporte, en segundos. */
    private double tiempoTeletransporte;
    /** Filas de proyectiles que faltan en el ataque actual. */
    private int filasPendientes;
    /** Espera fila, en segundos. */
    private double esperaFila;
    /** Coordenada inicial de la fila de proyectiles del jefe. */
    private double lluviaX;
    /** Coordenada inicial de la fila de proyectiles del jefe. */
    private double lluviaY;
    /** Velocidad lluvia, en píxeles por segundo. */
    private double velocidadLluvia;
    /** Intervalo teletransporte, en segundos. */
    private double intervaloTeletransporte = 6.0;
    /** Intervalo fila, en segundos. */
    private double intervaloFila = 0.28;
    /** Coordenada inicial que se recupera al reiniciar el enemigo. */
    private final double xOrigen;
    /** Coordenada inicial que se recupera al reiniciar el enemigo. */
    private final double yOrigen;
    /** Posiciones de las plataformas que Arghon visita durante el combate. */
    private final List<Point2D.Double> destinosTeletransporte;

    /**
     * Crea al jefe en fase normal y con el combate inactivo.
     *
     * @param id identificador del enemigo
     * @param danio puntos de daño que causa el ataque
     * @param intervaloAtaque intervalo entre ataques en segundos
     * @param x coordenada horizontal en píxeles
     * @param y coordenada vertical en píxeles
     * @param ancho ancho en píxeles
     * @param alto altura en píxeles
     * @param posicionesTeletransporte destinos de teletransporte, copiados en el orden recibido
     */
    public Arghon(int id, int danio, double intervaloAtaque,
                  double x, double y, int ancho, int alto,
                  List<Point2D.Double> posicionesTeletransporte) {
        super(id, danio, intervaloAtaque, x, y, ancho, alto,
                200, 0.0);
        this.fase = Fase.NORMAL;
        this.xOrigen = x;
        this.yOrigen = y;
        this.combateActivo = false;
        this.tiempoTeletransporte = intervaloTeletransporte;
        this.destinosTeletransporte = new ArrayList<>();

        for (Point2D.Double posicion : posicionesTeletransporte) {
            this.destinosTeletransporte.add(new Point2D.Double(posicion.x, posicion.y));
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
        reiniciarEspera();
    }

    /**
     * Calcula el área vulnerable dentro de la imagen del jefe.
     *
     * @return el rectángulo que puede recibir proyectiles
     */
    @Override
    public Rectangle2D obtenerLimitesImpacto() {
        return new Rectangle2D.Double(obtenerX() + obtenerAncho() * impactoX,
                obtenerY() + obtenerAlto() * impactoY,
                obtenerAncho() * impactoAncho, obtenerAlto() * impactoAlto);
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

        double centroX = obtenerX() + obtenerAncho() / 2.0;
        double centroJugadorX = jugador.obtenerLimitesImpacto().getCenterX();

        if (centroJugadorX >= centroX) {
            establecerDireccion(1);
        } else {
            establecerDireccion(-1);
        }

        double anchoLluvia = (cantidadProyectilesLluvia - 1) * separacionLluvia;
        double inicioX = centroJugadorX - anchoLluvia / 2.0;
        double maximoInicioX = nivel.obtenerAncho() - margenBordeLluvia - anchoLluvia;

        if (inicioX < margenBordeLluvia) {
            inicioX += Math.ceil((margenBordeLluvia - inicioX) / separacionLluvia) * separacionLluvia;
        } else if (inicioX > maximoInicioX) {
            inicioX -= Math.ceil((inicioX - maximoInicioX) / separacionLluvia) * separacionLluvia;
        }
        double origenY = Math.max(0.0, jugador.obtenerY() - alturaLluvia);

        lluviaX = inicioX;
        lluviaY = origenY;
        velocidadLluvia = velocidadProyectil;
        if (fase == Fase.FURIA) {
            velocidadLluvia = furiaVelocidad;
        }
        emitirFila(nivel);
        filasPendientes = 2;
        esperaFila = intervaloFila;
        reiniciarEspera();
    }

    /**
     * Añade al nivel una fila de proyectiles descendentes que atraviesan plataformas.
     *
     * @param nivel nivel que contiene los elementos del juego
     */
    private void emitirFila(Nivel nivel) {
        for (int i = 0; i < cantidadProyectilesLluvia; i++) {
            double x = lluviaX + i * separacionLluvia;
            Proyectil bala = new Proyectil(x, lluviaY, 0, 1, velocidadLluvia,
                    obtenerDanio(), Proyectil.Origen.ENEMIGO, true);
            bala.establecerPosicion(x - bala.obtenerAncho() / 2.0, lluviaY);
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
        if (destinosTeletransporte.isEmpty()) return;
        Point2D.Double destino = destinosTeletransporte.get(siguienteDestino);
        siguienteDestino = (siguienteDestino + 1) % destinosTeletransporte.size();
        establecerPosicion(destino.x, destino.y);
    }

    /**
     * Procesa las filas pendientes, el teletransporte y la espera entre ataques durante el combate.
     * En furia reduce más rápido la espera de ataque; ignora tiempos no positivos o no finitos.
     *
     * @param segundosTranscurridos tiempo transcurrido en segundos
     * @param jugador jugador con el que interactúa el enemigo o el escenario
     * @param nivel nivel que contiene los elementos del juego
     */
    @Override
    public void actualizar(double segundosTranscurridos, Jugador jugador, Nivel nivel) {
        if (!combateActivo || jugador == null || jugador.estaMuerto() || segundosTranscurridos <= 0 || !Double.isFinite(segundosTranscurridos)) {
            return;
        }
        double multiplicadorVelocidad;
        if (fase == Fase.FURIA) {
            multiplicadorVelocidad = 1.7;
        } else {
            multiplicadorVelocidad = 1.0;
        }
        if (filasPendientes > 0) {
            esperaFila -= segundosTranscurridos;
            while (filasPendientes > 0 && esperaFila <= 0) {
                emitirFila(nivel);
                filasPendientes--;
                esperaFila += intervaloFila;
            }
        }
        tiempoTeletransporte -= segundosTranscurridos;
        if (tiempoTeletransporte <= 0) {
            teletransportarse();
            tiempoTeletransporte = intervaloTeletransporte;
        }
        actualizarEspera(segundosTranscurridos * multiplicadorVelocidad);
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
        if (obtenerSalud() < 100) {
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
        return obtenerSalud() == 0;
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
    public Fase obtenerFase() {
        return fase;
    }

    /**
     * Restaura la salud, la posición inicial y la fase normal, y reinicia los tiempos del combate.
     */
    public void reiniciarCombate() {
        restaurarSalud();
        establecerPosicion(xOrigen, yOrigen);
        establecerDireccion(1);
        fase = Fase.NORMAL;
        combateActivo = false;
        siguienteDestino = 0;
        tiempoTeletransporte = intervaloTeletransporte;
        filasPendientes = 0;
        esperaFila = 0;
        reiniciarEspera();
    }
}
