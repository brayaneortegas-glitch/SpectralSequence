package MVC.modelo.partida;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/** Lee y guarda el historial en CSV y calcula las tres mejores victorias. */
public class GestorPartidas {
    /** Ubicación del archivo de resultados. */
    private final Path ruta;
    /** Resultados leídos en el mismo orden que las filas del archivo. */
    private List<RegistroPartida> historial = new ArrayList<>();

    /** Usa historial.csv en el directorio de ejecución. */
    public GestorPartidas() {
        this(Path.of("historial.csv"));
    }

    /**
     * Usa la ruta indicada para guardar las partidas.
     *
     * @param ruta ubicación del archivo de historial
     */
    public GestorPartidas(Path ruta) {
        this.ruta = ruta.toAbsolutePath();
    }

    /**
     * Lee todas las filas del archivo antes de reemplazar el historial en memoria.
     *
     * @throws IOException si falla el acceso al historial
     */
    public void cargar() throws IOException {
        List<RegistroPartida> leidos = new ArrayList<>();
        if (!Files.notExists(ruta)) {
            for (String linea : Files.readAllLines(ruta)) {
                try {
                    leidos.add(RegistroPartida.desdeCSV(linea));
                } catch (IllegalArgumentException | DateTimeParseException error) {
                    throw new IOException("Resultado inválido en la línea " + (leidos.size() + 1), error);
                }
            }
        }
        historial = leidos;
    }

    /**
     * Guarda el resultado sin duplicarlo y reemplaza el archivo mediante una copia temporal.
     *
     * @param registro resultado que se va a guardar
     * @throws IOException si falla el acceso al historial
     */
    public void guardar(RegistroPartida registro) throws IOException {
        cargar();
        List<String> filas = new ArrayList<>();
        String nuevaFila = registro.aCSV();
        for (RegistroPartida anterior : historial) {
            String fila = anterior.aCSV();
            if (fila.equals(nuevaFila)) {
                return;
            }
            filas.add(fila);
        }
        filas.add(nuevaFila);
        Files.createDirectories(ruta.getParent());
        Path temporal = Files.createTempFile(ruta.getParent(), "partidas-", ".tmp");
        try {
            Files.write(temporal, filas);
            Files.move(temporal, ruta, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporal);
        }
        historial.add(registro);
    }

    /**
     * Devuelve una copia de los resultados en orden de registro.
     *
     * @return historial
     */
    public List<RegistroPartida> obtenerHistorial() {
        return List.copyOf(historial);
    }

    /**
     * Devuelve hasta tres victorias ordenadas por puntos y, en caso de empate, por menor tiempo.
     *
     * @return hasta tres victorias ordenadas por puntos y, en caso de empate, por menor tiempo
     */
    public List<RegistroPartida> obtenerTresMejores() {
        List<RegistroPartida> mejores = new ArrayList<>();
        for (RegistroPartida candidato : historial) {
            if (candidato.victoria()) {
                int posicion = 0;
                while (posicion < mejores.size()) {
                    RegistroPartida actual = mejores.get(posicion);
                    if (candidato.puntaje() > actual.puntaje()
                            || (candidato.puntaje() == actual.puntaje() && candidato.segundos() < actual.segundos())) {
                        break;
                    }
                    posicion++;
                }
                mejores.add(posicion, candidato);
                if (mejores.size() > 3) {
                    mejores.remove(3);
                }
            }
        }
        return List.copyOf(mejores);
    }
}
