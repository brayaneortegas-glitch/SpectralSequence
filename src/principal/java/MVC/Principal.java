package MVC;

import MVC.vista.VentanaPrincipal;

/** Abre la ventana del juego en el hilo de Swing. */
public class Principal {
    /** Prepara la clase de ejecución. */
    public Principal() {
    }

    /**
     * Abre la ventana del juego en el hilo de Swing.
     *
     * @param argumentos opciones de ejecución de la aplicación o prueba
     */
    public static void main(String[] argumentos) {
        VentanaPrincipal ventanaPrincipal = new VentanaPrincipal();
        ventanaPrincipal.setVisible(true);
    }
}
