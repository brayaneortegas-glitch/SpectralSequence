package MVC.controlador;

import MVC.modelo.partida.GestorPartidas;
import MVC.modelo.partida.RegistroPartida;
import java.io.IOException;
import java.util.List;

/** Consulta los resultados guardados para las pantallas de historial y clasificación. */
public class ControladorResultados {
    /** Prepara las consultas del historial. */
    public ControladorResultados() {
    }

    /** Encargado de leer y guardar los resultados de las partidas. */
    private final GestorPartidas gestor = new GestorPartidas();

    /** Lee todas las partidas en el orden en que se guardaron.
     * @return registros del historial
     * @throws IOException si no se puede leer el archivo
     */
    public List<RegistroPartida> cargarHistorial() throws IOException {
        gestor.cargar();
        return gestor.obtenerHistorial();
    }

    /** Busca las tres mejores victorias en el historial actualizado.
     * @return victorias ordenadas por puntaje y tiempo
     * @throws IOException si no se puede leer el archivo
     */
    public List<RegistroPartida> cargarClasificacion() throws IOException {
        gestor.cargar();
        return gestor.obtenerTresMejores();
    }
}
