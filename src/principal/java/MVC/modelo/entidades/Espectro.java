package MVC.modelo.entidades;

import MVC.modelo.mundo.Nivel;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;

/**
 * Representa un enemigo que persigue y ataca al jugador por proximidad.
 * Tras su primera muerte puede renacer más rápido; la segunda lo elimina.
 *
 * @author Brayan Estiven Ortega Soto
 */
public class Espectro extends Enemigo {
    /** Etapas del ciclo de vida del enemigo. */
    public enum Estado {
        /** Primera vida del enemigo. */
        NORMAL,
        /** Espera tras la primera muerte antes de buscar dónde renacer. */
        PENDIENTE,
        /** Segunda vida, con mayor velocidad de persecución. */
        RENACIDO,
        /** Estado definitivo tras morir por segunda vez. */
        ELIMINADO
    }

    /** Factor aplicado a la velocidad del espectro cuando renace. */
    private double multiplicadorVelocidad = 1.4;
    /** Espera mínima antes de renacer, en segundos. */
    private double tiempoParaRenacer = 5.0;
    /** Separacion enemigos en el escenario, en píxeles. */
    private double separacionEnemigos = 4.0;
    /** Margen numérico para comparar posiciones. */
    private double toleranciaDistancia = 0.000001;
    /** Desplazamiento relativo del área de impacto dentro del dibujo. */
    private double impactoX = 12.0 / 48;
    /** Desplazamiento relativo del área de impacto dentro del dibujo. */
    private double impactoY = 2.0 / 48;
    /** Proporción del dibujo que ocupa el área de impacto. */
    private double impactoAncho = 20.0 / 48;
    /** Proporción del dibujo que ocupa el área de impacto. */
    private double impactoAlto = 42.0 / 48;

    /** Duración del ataque, en segundos. */
    private double duracionAtaque = 0.30;
    /** Duración de la animación de daño, en segundos. */
    private double duracionHerida = 0.25;
    /** Ataque restante, en segundos. */
    private double ataqueRestante;
    /** Herida restante, en segundos. */
    private double heridaRestante;

    /** Etapa de vida del espectro. */
    private Estado estado = Estado.NORMAL;
    /** Rango deteccion en el escenario, en píxeles. */
    private final double rangoDeteccion;
    /** Rango ataque en el escenario, en píxeles. */
    private final double rangoAtaque;
    /** Velocidad renacido, en píxeles por segundo. */
    private final double velocidadRenacido;
    /** Segundos para renacer, en segundos. */
    private double segundosParaRenacer;
    /** Coordenada inicial que se recupera al reiniciar el enemigo. */
    private final double xOrigen;
    /** Coordenada inicial que se recupera al reiniciar el enemigo. */
    private final double yOrigen;

    /**
     * Crea un enemigo en estado normal y conserva su posición de origen.
     *
     * @param id identificador del enemigo
     * @param danio puntos de daño que causa el ataque
     * @param intervaloAtaque intervalo entre ataques en segundos
     * @param x coordenada horizontal en píxeles
     * @param y coordenada vertical en píxeles
     * @param ancho ancho en píxeles
     * @param alto altura en píxeles
     * @param velocidad rapidez de desplazamiento en píxeles por segundo
     * @param rangoDeteccion distancia máxima de detección en píxeles
     * @param rangoAtaque distancia máxima de ataque en píxeles
     */
    public Espectro(int id, int danio, double intervaloAtaque, double x, double y,
                    int ancho, int alto, double velocidad, double rangoDeteccion,
                    double rangoAtaque) {
        super(id, danio, intervaloAtaque, x, y, ancho, alto, 12, velocidad);
        this.rangoDeteccion = rangoDeteccion;
        this.velocidadRenacido = velocidad * multiplicadorVelocidad;
        this.rangoAtaque = rangoAtaque;
        this.xOrigen = x;
        this.yOrigen = y;
    }

    /**
     * Consulta estado actual del ciclo de vida.
     *
     * @return el estado actual del ciclo de vida
     */
    public Estado obtenerEstado() {
        return estado;
    }

    /**
     * Consulta si está disponible y continúa la animación del ataque.
     *
     * @return {@code true} mientras se muestra el ataque
     */
    public boolean estaAtacando() {
        return estaDisponible() && ataqueRestante > 0.0;
    }

    /**
     * Consulta si está disponible y continúa la reacción visual al daño.
     *
     * @return {@code true} mientras se muestra la herida
     */
    public boolean estaHerido() {
        return estaDisponible() && heridaRestante > 0.0;
    }

    /**
     * Calcula el área vulnerable dentro de la imagen del enemigo.
     *
     * @return el rectángulo usado para recibir impactos
     */
    @Override
    public Rectangle2D obtenerLimitesImpacto() {
        return new Rectangle2D.Double(obtenerX() + obtenerAncho() * impactoX,
                obtenerY() + obtenerAlto() * impactoY,
                obtenerAncho() * impactoAncho, obtenerAlto() * impactoAlto);
    }

    /**
     * Comprueba si su estado permite participar en el combate.
     *
     * @return {@code true} en los estados normal o renacido
     */
    public boolean estaDisponible() {
        return estado == Estado.NORMAL || estado == Estado.RENACIDO;
    }

    /**
     * Comprueba si un jugador vivo está dentro del rango de detección.
     *
     * @param jugador jugador con el que interactúa el enemigo o el escenario
     * @return {@code true} si el enemigo está disponible y detecta al jugador
     */
    public boolean detectar(Jugador jugador) {
        if (jugador == null || jugador.estaMuerto() || !estaDisponible()) {
            return false;
        }
        return calcularDistancia(jugador) <= rangoDeteccion;
    }

    /**
     * Acerca al enemigo al jugador hasta el rango de ataque, respetando los límites del nivel y la separación con otros enemigos.
     *
     * @param jugador jugador con el que interactúa el enemigo o el escenario
     * @param nivel nivel que contiene los elementos del juego
     * @param segundosTranscurridos tiempo transcurrido en segundos
     */
    public void perseguir(Jugador jugador, Nivel nivel, double segundosTranscurridos) {
        if (segundosTranscurridos <= 0.0 || !Double.isFinite(segundosTranscurridos)) {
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
            establecerDireccion(1);
        } else if (dx < 0.0) {
            establecerDireccion(-1);
        }
        double velocidad;
        if (estado == Estado.RENACIDO) {
            velocidad = velocidadRenacido;
        } else {
            velocidad = obtenerVelocidad();
        }
        double paso = Math.min(velocidad * segundosTranscurridos, restante);
        moverSinAtravesar(dx / longitud * paso, nivel);
        moverVertical(dy / longitud * paso, nivel);
    }

    /**
     * Ajusta el desplazamiento vertical para conservar los límites del nivel y la separación entre enemigos.
     *
     * @param paso desplazamiento vertical solicitado en píxeles
     * @param nivel nivel que contiene los elementos del juego
     */
    private void moverVertical(double paso, Nivel nivel) {
        double destino = Math.max(0.0, Math.min(obtenerY() + paso, nivel.obtenerAlto() - obtenerAlto()));
        Rectangle2D cuerpo = obtenerLimites();
        for (Enemigo enemigo : nivel.obtenerEnemigos()) {
            if (enemigo != this && enemigo.estaVivo()) {
                destino = limitarVertical(cuerpo, enemigo.obtenerLimites(), destino, paso, separacionEnemigos);
            }
        }
        establecerPosicion(obtenerX(), destino);
    }

    /**
     * Limita una coordenada vertical para no cruzar un obstáculo alineado horizontalmente.
     *
     * @param cuerpo límites actuales del enemigo
     * @param obstaculo límites del otro cuerpo
     * @param destino coordenada vertical propuesta
     * @param paso desplazamiento vertical solicitado en píxeles
     * @param margen separación mínima deseada en píxeles
     * @return la coordenada vertical permitida
     */
    private double limitarVertical(Rectangle2D cuerpo, Rectangle2D obstaculo,
                                   double destino, double paso, double margen) {
        if (cuerpo.getMaxX() <= obstaculo.getMinX() || cuerpo.getMinX() >= obstaculo.getMaxX()) return destino;
        if (paso > 0 && cuerpo.getMaxY() <= obstaculo.getMinY()) {
            return Math.min(destino, Math.max(obtenerY(), obstaculo.getMinY() - obtenerAlto() - margen));
        }
        if (paso < 0 && cuerpo.getMinY() >= obstaculo.getMaxY()) {
            return Math.max(destino, Math.min(obtenerY(), obstaculo.getMaxY() + margen));
        }
        return destino;
    }

    /**
     * Desplaza horizontalmente al enemigo sin cruzar otros enemigos vivos ni los bordes del nivel.
     *
     * @param desplazamiento desplazamiento horizontal solicitado en píxeles
     * @param nivel nivel que contiene los elementos del juego
     */
    private void moverSinAtravesar(double desplazamiento, Nivel nivel) {
        if (desplazamiento == 0.0) {
            return;
        }
        double destinoX = Math.max(0.0, Math.min(obtenerX() + desplazamiento,
                nivel.obtenerAncho() - obtenerAncho()));
        Rectangle2D cuerpo = obtenerLimites();
        for (Enemigo enemigo : nivel.obtenerEnemigos()) {
            if (enemigo != this && enemigo.estaVivo()) {
                destinoX = limitarContra(cuerpo, enemigo.obtenerLimites(), destinoX,
                        desplazamiento, separacionEnemigos);
            }
        }
        establecerPosicion(destinoX, obtenerY());
    }

    /**
     * Limita una coordenada horizontal para mantener la separación frente a un obstáculo.
     *
     * @param cuerpo límites actuales del enemigo
     * @param obstaculo límites del otro cuerpo
     * @param destinoX coordenada horizontal propuesta
     * @param desplazamiento desplazamiento horizontal solicitado en píxeles
     * @param separacion distancia mínima deseada entre cuerpos en píxeles
     * @return la coordenada horizontal permitida
     */
    private double limitarContra(Rectangle2D cuerpo, Rectangle2D obstaculo,
                                 double destinoX, double desplazamiento, double separacion) {
        if (cuerpo.getMaxY() <= obstaculo.getMinY() || cuerpo.getMinY() >= obstaculo.getMaxY()) {
            return destinoX;
        }

        if (desplazamiento > 0.0 && cuerpo.getMaxX() <= obstaculo.getMinX()) {
            double limite = obstaculo.getMinX() - obtenerAncho() - separacion;
            return Math.min(destinoX, Math.max(obtenerX(), limite));
        }
        if (desplazamiento < 0.0 && cuerpo.getMinX() >= obstaculo.getMaxX()) {
            double limite = obstaculo.getMaxX() + separacion;
            return Math.max(destinoX, Math.min(obtenerX(), limite));
        }
        return destinoX;
    }

    /**
     * Recupera la salud en la posición indicada si está pendiente de renacer y terminó la espera.
     *
     * @param x coordenada horizontal en píxeles
     * @param y coordenada vertical en píxeles
     */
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

    /**
     * Calcula la distancia mínima entre los rectángulos completos del enemigo y del jugador.
     *
     * @param jugador jugador con el que interactúa el enemigo o el escenario
     * @return la distancia en píxeles; cero si se tocan o superponen
     */
    public double calcularDistancia(Jugador jugador) {
        double dx = 0.0;
        double dy = 0.0;

        if (obtenerX() + obtenerAncho() < jugador.obtenerX()) {
            dx = jugador.obtenerX() - (obtenerX() + obtenerAncho());
        } else if (jugador.obtenerX() + jugador.obtenerAncho() < obtenerX()) {
            dx = obtenerX() - (jugador.obtenerX() + jugador.obtenerAncho());
        }

        if (obtenerY() + obtenerAlto() < jugador.obtenerY()) {
            dy = jugador.obtenerY() - (obtenerY() + obtenerAlto());
        } else if (jugador.obtenerY() + jugador.obtenerAlto() < obtenerY()) {
            dy = obtenerY() - (jugador.obtenerY() + jugador.obtenerAlto());
        }

        return Math.hypot(dx, dy);
    }

    /**
     * Reinicia las animaciones y devuelve al origen a los enemigos no eliminados.
     * Conserva la salud y el estado de renacimiento.
     */
    public void restablecerTrasMuerteIan() {
        ataqueRestante = 0.0;
        heridaRestante = 0.0;
        if (estado != Estado.ELIMINADO) {
            establecerPosicion(xOrigen, yOrigen);
        }
    }

    /**
     * Aplica daño si el enemigo está disponible y activa su reacción visual si sigue disponible.
     *
     * @param cantidad puntos de daño que se intentan aplicar
     * @return {@code true} si se aplicó el daño
     */
    @Override
    public boolean recibirDanio(int cantidad) {
        if (!estaDisponible()) {
            return false;
        }
        boolean recibido = super.recibirDanio(cantidad);
        if (recibido && estaDisponible()) heridaRestante = duracionHerida;
        return recibido;
    }

    /**
     * Intenta dañar al jugador cercano cuando el enemigo está disponible y terminó la espera.
     *
     * @param jugador jugador con el que interactúa el enemigo o el escenario
     * @param nivel nivel que contiene los elementos del juego
     */
    @Override
    public void atacar(Jugador jugador, Nivel nivel) {
        if (!estaDisponible() || !puedeAtacar() || jugador == null || jugador.estaMuerto()) {
            return;
        }
        if (calcularDistancia(jugador) <= rangoAtaque + toleranciaDistancia) {
            ataqueRestante = duracionAtaque;
            jugador.recibirDanio(obtenerDanio());
            reiniciarEspera();
        }
    }

    /**
     * Actualiza animaciones y procesa la persecución, el ataque o la espera para renacer.
     * Ignora tiempos no positivos o no finitos.
     *
     * @param segundosTranscurridos tiempo transcurrido en segundos
     * @param jugador jugador con el que interactúa el enemigo o el escenario
     * @param nivel nivel que contiene los elementos del juego
     */
    @Override
    public void actualizar(double segundosTranscurridos, Jugador jugador, Nivel nivel) {
        if (segundosTranscurridos <= 0.0 || !Double.isFinite(segundosTranscurridos)) return;
        ataqueRestante = Math.max(0.0, ataqueRestante - segundosTranscurridos);
        heridaRestante = Math.max(0.0, heridaRestante - segundosTranscurridos);
        if (estado == Estado.ELIMINADO) {
            return;
        }
        if (estado == Estado.PENDIENTE) {
            segundosParaRenacer -= segundosTranscurridos;
            if (segundosParaRenacer <= 0.0 && jugador != null && jugador.estaVivo()) {
                Point2D.Double pos = nivel.buscarPosicion(jugador, this);
                if (pos != null) {
                    renacer(pos.x, pos.y);
                }
            }
            return;
        }
        actualizarEspera(segundosTranscurridos);
        if (detectar(jugador)) {
            perseguir(jugador, nivel, segundosTranscurridos);
            atacar(jugador, nivel);
        }
    }

    /**
     * Programa el renacimiento tras la primera muerte o la eliminación definitiva tras la segunda.
     */
    @Override
    public void morir() {
        if (estaVivo()) {
            return;
        }
        ataqueRestante = 0.0;
        heridaRestante = 0.0;
        if (estado == Estado.NORMAL) {
            estado = Estado.PENDIENTE;
            segundosParaRenacer = tiempoParaRenacer;
        } else if (estado == Estado.RENACIDO) {
            estado = Estado.ELIMINADO;
        }
    }
}
