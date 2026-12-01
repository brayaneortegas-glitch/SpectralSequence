package MVC.modelo.entidades;

/**
 * Representa un disparo con dirección, velocidad, daño y bando de origen.
 * Su estado activo permite separar el impacto de su eliminación del nivel.
 *
 * @author Brayan Estiven Ortega Soto
 */
public class Proyectil extends Entidad {
    /** Bando que permite distinguir los objetivos válidos de un disparo. */
    public enum Origen {
        /** Disparo dirigido contra enemigos. */
        JUGADOR,
        /** Disparo dirigido contra el jugador. */
        ENEMIGO
    }

    /** Ancho jugador en el escenario, en píxeles. */
    private static final int ANCHO_JUGADOR = 8;
    /** Alto jugador en el escenario, en píxeles. */
    private static final int ALTO_JUGADOR = 3;
    /** Tamanio enemigo en el escenario, en píxeles. */
    private static final int TAMANIO_ENEMIGO = 8;
    /** Puntos de daño que causa un impacto. */
    private final int danio;
    /** Velocidad, en píxeles por segundo. */
    private final double velocidad;
    /** Identifica quién disparó el proyectil. */
    private final Origen origen;
    /** Permite atravesar el suelo y las plataformas durante el vuelo. */
    private final boolean atraviesaPlataformas;
    /** Direccion x. */
    private final double direccionX;
    /** Direccion y. */
    private final double direccionY;
    /** Indica si el proyectil sigue en el nivel. */
    private boolean activo;

    /**
     * Crea un proyectil activo y normaliza su dirección.
     * El vector de dirección debe tener longitud distinta de cero. Esta variante no atraviesa plataformas.
     *
     * @param x coordenada horizontal en píxeles
     * @param y coordenada vertical en píxeles
     * @param direccionX componente horizontal del vector de dirección, que debe ser no nulo en conjunto
     * @param direccionY componente vertical del vector de dirección, que debe ser no nulo en conjunto
     * @param velocidad rapidez de desplazamiento en píxeles por segundo
     * @param danio puntos de daño que causa el ataque
     * @param origen bando que emitió el disparo
     */
    public Proyectil(double x, double y, double direccionX, double direccionY, double velocidad, int danio, Origen origen) {
        this(x, y, direccionX, direccionY, velocidad, danio, origen, false);
    }

    /**
     * Crea un proyectil activo y normaliza su dirección.
     * El vector de dirección debe tener longitud distinta de cero.
     *
     * @param x coordenada horizontal en píxeles
     * @param y coordenada vertical en píxeles
     * @param direccionX componente horizontal del vector de dirección, que debe ser no nulo en conjunto
     * @param direccionY componente vertical del vector de dirección, que debe ser no nulo en conjunto
     * @param velocidad rapidez de desplazamiento en píxeles por segundo
     * @param danio puntos de daño que causa el ataque
     * @param origen bando que emitió el disparo
     * @param atraviesaPlataformas {@code true} para permitir el paso a través de plataformas
     */
    public Proyectil(double x, double y, double direccionX, double direccionY, double velocidad, int danio,
                     Origen origen, boolean atraviesaPlataformas) {
        super(x, y, anchoSegunOrigen(origen), altoSegunOrigen(origen));
        double longitud = Math.hypot(direccionX, direccionY);
        this.direccionX = direccionX / longitud;
        this.direccionY = direccionY / longitud;
        this.velocidad = velocidad;
        this.danio = danio;
        this.origen = origen;
        this.atraviesaPlataformas = atraviesaPlataformas;
        this.activo = true;
    }

    /**
     * Consulta componente horizontal normalizada de la dirección.
     *
     * @return la componente horizontal normalizada de la dirección
     */
    public double obtenerDireccionX() {
        return direccionX;
    }

    /**
     * Selecciona el ancho del disparo según su bando.
     *
     * @param origen bando que emitió el disparo
     * @return el ancho en píxeles
     */
    private static int anchoSegunOrigen(Origen origen) {
        if (origen == Origen.JUGADOR) {
            return ANCHO_JUGADOR;
        } else {
            return TAMANIO_ENEMIGO;
        }
    }

    /**
     * Selecciona la altura del disparo según su bando.
     *
     * @param origen bando que emitió el disparo
     * @return la altura en píxeles
     */
    private static int altoSegunOrigen(Origen origen) {
        if (origen == Origen.JUGADOR) {
            return ALTO_JUGADOR;
        } else {
            return TAMANIO_ENEMIGO;
        }
    }

    /**
     * Desplaza el proyectil según su dirección y velocidad si sigue activo.
     *
     * @param segundosTranscurridos tiempo transcurrido en segundos
     */
    public void actualizar(double segundosTranscurridos) {
        if (!activo) {
            return;
        }
        double nuevaX = obtenerX() + direccionX * velocidad * segundosTranscurridos;
        double nuevaY = obtenerY() + direccionY * velocidad * segundosTranscurridos;
        establecerPosicion(nuevaX, nuevaY);

    }

    /**
     * Comprueba que el proyectil esté activo y el objetivo pertenezca al bando contrario.
     * Este método no comprueba si existe contacto físico.
     *
     * @param objetivo personaje sobre el que se evalúa o aplica el impacto
     * @return {@code true} si el objetivo es un rival válido
     */
    public boolean puedeDaniar(Personaje objetivo) {
        if (!activo) return false;
        if (origen == Origen.JUGADOR) {
            return objetivo instanceof Enemigo;
        } else {
            return objetivo instanceof Jugador;
        }
    }

    /**
     * Desactiva el proyectil e intenta aplicar daño si el objetivo es del bando contrario.
     * La detección del contacto debe realizarse antes de invocar este método.
     *
     * @param objetivo personaje sobre el que se evalúa o aplica el impacto
     * @return {@code true} si el objetivo aceptó el daño
     */
    public boolean impactar(Personaje objetivo) {
        if (!puedeDaniar(objetivo)) return false;
        destruir();
        return objetivo.recibirDanio(danio);
    }

    /**
     * Consulta bando que emitió el disparo.
     *
     * @return el bando que emitió el disparo
     */
    public Origen obtenerOrigen() {
        return origen;
    }

    /**
     * Consulta si el disparo puede cruzar las plataformas.
     *
     * @return {@code true} si ignora estos obstáculos
     */
    public boolean atraviesaPlataformas() {
        return atraviesaPlataformas;
    }

    /**
     * Comprueba si el disparo sigue participando en el juego.
     *
     * @return {@code true} si aún no se ha destruido
     */
    public boolean estaActivo() {
        return activo;
    }

    /**
     * Marca el proyectil como inactivo para su posterior eliminación del nivel.
     */
    public void destruir() {
        activo = false;
    }
}
