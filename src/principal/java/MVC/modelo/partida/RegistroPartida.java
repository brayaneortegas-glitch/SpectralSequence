package MVC.modelo.partida;

import java.time.LocalDateTime;

/** Conserva los datos de una partida terminada tal como se escriben en el historial. */
public final class RegistroPartida {
    /** Nombre del jugador que se guarda con el resultado. */
    private final String nombre;
    /** Puntos acumulados por el jugador. */
    private final int puntaje;
    /** Duración de la partida en segundos. */
    private final int segundos;
    /** Indica si el jugador ganó la partida. */
    private final boolean victoria;
    /** Fecha y hora de finalización de la partida. */
    private final LocalDateTime fecha;

    /**
     * Valida y conserva el resultado de una partida terminada.
     *
     * @param nombre nombre escrito por el jugador
     * @param puntaje puntos obtenidos al terminar
     * @param segundos duración en segundos
     * @param victoria indica si se ganó la partida
     * @param fecha fecha y hora de finalización
     */
    public RegistroPartida(String nombre, int puntaje, int segundos, boolean victoria, LocalDateTime fecha) {
        this.nombre = validarNombre(nombre);
        if (puntaje < 0 || segundos < 0 || fecha == null) {
            throw new IllegalArgumentException("Resultado de partida inválido");
        }
        this.puntaje = puntaje;
        this.segundos = segundos;
        this.victoria = victoria;
        this.fecha = fecha;
    }

    /**
     * Quita los espacios de los extremos y comprueba longitud y caracteres admitidos.
     *
     * @param nombre nombre escrito por el jugador
     * @return nombre sin espacios en los extremos
     */
    static String validarNombre(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.trim().length() > 12
                || nombre.contains(";") || nombre.contains("\n") || nombre.contains("\r")) {
            throw new IllegalArgumentException("El nombre debe tener de 1 a 12 caracteres, sin punto y coma ni saltos de línea");
        }
        return nombre.trim();
    }

    /**
     * Devuelve el nombre guardado del jugador.
     *
     * @return el nombre guardado del jugador
     */
    public String nombre() {
        return nombre;
    }

    /**
     * Devuelve los puntos obtenidos al terminar.
     *
     * @return los puntos obtenidos al terminar
     */
    public int puntaje() {
        return puntaje;
    }

    /**
     * Devuelve el tiempo jugado en segundos.
     *
     * @return el tiempo jugado en segundos
     */
    public int segundos() {
        return segundos;
    }

    /**
     * Indica si el resultado guardado fue una victoria.
     *
     * @return verdadero cuando el resultado guardado fue una victoria
     */
    public boolean victoria() {
        return victoria;
    }

    /**
     * Devuelve la fecha y la hora de finalización.
     *
     * @return la fecha y la hora de finalización
     */
    public LocalDateTime fecha() {
        return fecha;
    }

    /**
     * Convierte el resultado en una fila de cinco campos separados por punto y coma.
     *
     * @return fila lista para guardar
     */
    public String aCSV() {
        return nombre + ";" + puntaje + ";" + segundos + ";" + victoria + ";" + fecha;
    }

    /**
     * Reconstruye un resultado a partir de una fila del historial.
     *
     * @param linea fila del archivo CSV
     * @return registro reconstruido
     */
    public static RegistroPartida desdeCSV(String linea) {
        String[] datos = linea.split(";", -1);
        if (datos.length != 5 || !(datos[3].equals("true") || datos[3].equals("false"))) {
            throw new IllegalArgumentException("Fila de historial inválida");
        }
        return new RegistroPartida(datos[0], Integer.parseInt(datos[1]), Integer.parseInt(datos[2]),
                Boolean.parseBoolean(datos[3]), LocalDateTime.parse(datos[4]));
    }
}
