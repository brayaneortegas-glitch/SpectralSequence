package MVC;

import MVC.controlador.ControladorJuego;
import MVC.modelo.partida.GestorPartidas;
import MVC.modelo.partida.Partida;
import MVC.vista.PanelDerrota;
import MVC.vista.PanelHistorial;
import MVC.vista.PanelVictoria;
import MVC.vista.PanelPortada;
import MVC.vista.VentanaPrincipal;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Comprueba la persistencia y las pantallas de victoria y derrota. */
public class PruebaFinPartida {
    /** Prepara la clase de ejecución. */
    public PruebaFinPartida() {
    }

    /**
     * Comprueba la persistencia y las pantallas de victoria y derrota.
     *
     * @param argumentos opciones de ejecución de la aplicación o prueba
     * @throws Exception si falla la preparación o la ejecución de la prueba
     */
    public static void main(String[] argumentos) throws Exception {
        boolean automatico = argumentos.length > 0 && argumentos[0].equals("--automatico");
        Path historial = Files.createTempFile("prueba-fin-partida-", ".csv");
        try {
            SwingUtilities.invokeAndWait(() -> {
                try {
                    GestorPartidas gestor = new GestorPartidas(historial);
                    VentanaPrincipal ventana = GraphicsEnvironment.isHeadless() ? null : new VentanaPrincipal();
                    try {
                        probar(gestor, true, ventana, automatico);
                        probar(gestor, false, ventana, automatico);
                    } finally {
                        if (ventana != null) ventana.dispose();
                    }
                    gestor.cargar();
                    if (gestor.obtenerHistorial().size() != 2) {
                        throw new AssertionError("El historial debe contener dos partidas");
                    }
                    PanelHistorial panel = new PanelHistorial(null, gestor.obtenerHistorial());
                    JTable tabla = buscarTabla(panel);
                    if (tabla == null || tabla.getRowCount() != 2
                            || !"Luis".equals(tabla.getValueAt(0, 0))
                            || !"DERROTA".equals(tabla.getValueAt(0, 3))
                            || !"Yahir".equals(tabla.getValueAt(1, 0))
                            || !"VICTORIA".equals(tabla.getValueAt(1, 3))
                            || tabla.isCellEditable(0, 0)) {
                        throw new AssertionError("El historial debe mostrar los resultados del más reciente al más antiguo");
                    }
                } catch (IOException error) {
                    throw new IllegalStateException(error);
                }
            });
            System.out.println("Correcto: victoria, derrota, historial y top 3.");
        } finally {
            Files.deleteIfExists(historial);
        }
    }

    /**
     * Simula un resultado y comprueba sus datos y botones.
     *
     * @param gestor gestor que conserva los resultados
     * @param victoria indica si se ganó la partida
     * @param ventana ventana que presenta las pantallas
     * @param automatico indica si se omiten los avisos para el usuario
     * @throws IOException si falla el acceso al historial
     */
    private static void probar(GestorPartidas gestor, boolean victoria, VentanaPrincipal ventana, boolean automatico) throws IOException {
        String nombre = victoria ? "Yahir" : "Luis";
        Partida partida = new Partida(nombre);
        partida.agregarPuntos("objeto", victoria ? 300 : 450);
        for (int i = 0; i < (victoria ? 65 : 27); i++) {
            partida.contarSegundo();
        }
        if (victoria) {
            partida.registrarVictoria();
        } else {
            while (!partida.estaTerminada()) {
                partida.registrarMuerte();
                partida.confirmarReaparicion();
            }
        }

        ControladorJuego controlador = new ControladorJuego(partida, gestor);
        JPanel panel;
        if (ventana == null) {
            panel = VentanaPrincipal.crearPanelResultado(null, controlador.finalizarPartida(), controlador.obtenerTresMejores());
        } else {
            ventana.mostrarFinPartida(controlador);
            ventana.setVisible(true);
            panel = (JPanel) ventana.getContentPane();
        }
        controlador.finalizarPartida();
        if (victoria && !(panel instanceof PanelVictoria) || !victoria && !(panel instanceof PanelDerrota)) {
            throw new AssertionError("Pantalla incorrecta para " + nombre);
        }
        List<String> etiquetas = new ArrayList<>();
        leerEtiquetas(panel, etiquetas);
        List<String> esperadas = List.of(nombre, victoria ? "VICTORIA" : "DERROTA",
                victoria ? "00300" : "00450", victoria ? "01:05" : "00:27", "",
                "Yahir", "", "", "00300", "", "", "01:05", "", "", "");
        // El formulario también tiene separadores decorativos con texto vacío.
        if (!etiquetas.equals(esperadas)) {
            throw new AssertionError("Datos inesperados en pantalla: " + etiquetas);
        }

        List<JButton> botones = new ArrayList<>();
        leerBotones(panel, botones);
        JButton historial = buscarBoton(botones, "Ver Historial");
        JButton volver = buscarBoton(botones, "");
        if (historial.getActionListeners().length != 1) {
            throw new AssertionError("El botón de historial debe tener una acción");
        }

        if (ventana != null) {
            if (!automatico) {
                JOptionPane.showMessageDialog(ventana, "Revisa el resultado de " + nombre
                    + ". Al aceptar se probará el botón de volver al inicio.");
            }
            historial.doClick();
            if (!(ventana.getContentPane() instanceof PanelHistorial)) {
                throw new AssertionError("El botón no abrió el historial");
            }
            botones.clear();
            leerBotones(ventana.getContentPane(), botones);
            buscarBoton(botones, "Volver").doClick();
            if (!(ventana.getContentPane() instanceof PanelPortada)) {
                throw new AssertionError("El historial no volvió a la portada");
            }
            ventana.mostrar(panel);
            volver.doClick();
            if (!(ventana.getContentPane() instanceof PanelPortada)) {
                throw new AssertionError("El botón no volvió a la portada");
            }
        }
    }

    /**
     * Recorre los componentes del formulario y reúne los textos visibles.
     *
     * @param panel panel que se va a actualizar o recorrer
     * @param etiquetas etiquetas
     */
    private static void leerEtiquetas(Container panel, List<String> etiquetas) {
        for (Component componente : panel.getComponents()) {
            if (componente instanceof JLabel etiqueta) {
                etiquetas.add(etiqueta.getText());
            } else if (componente instanceof Container hijo) {
                leerEtiquetas(hijo, etiquetas);
            }
        }
    }

    /**
     * Localiza la tabla dentro de los paneles del historial.
     *
     * @param panel panel que se va a actualizar o recorrer
     * @return tabla encontrada o nulo
     */
    private static JTable buscarTabla(Container panel) {
        for (Component componente : panel.getComponents()) {
            if (componente instanceof JTable tabla) return tabla;
            if (componente instanceof Container hijo) {
                JTable tabla = buscarTabla(hijo);
                if (tabla != null) return tabla;
            }
        }
        return null;
    }

    /**
     * Recorre el formulario y reúne sus botones.
     *
     * @param panel panel que se va a actualizar o recorrer
     * @param botones botones
     */
    private static void leerBotones(Container panel, List<JButton> botones) {
        for (Component componente : panel.getComponents()) {
            if (componente instanceof JButton boton) {
                botones.add(boton);
            } else if (componente instanceof Container hijo) {
                leerBotones(hijo, botones);
            }
        }
    }

    /**
     * Busca el único botón que muestra el texto indicado.
     *
     * @param botones botones
     * @param texto texto
     * @return botón encontrado
     */
    private static JButton buscarBoton(List<JButton> botones, String texto) {
        JButton encontrado = null;
        for (JButton boton : botones) {
            if (texto.equals(boton.getText())) {
                if (encontrado != null) {
                    throw new AssertionError("Botón duplicado: " + texto);
                }
                encontrado = boton;
            }
        }
        if (encontrado == null) {
            throw new AssertionError("Falta el botón: " + texto);
        }
        return encontrado;
    }
}
