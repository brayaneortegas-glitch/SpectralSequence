package MVC.vista;

import javax.swing.*;
import java.awt.*;

public class PanelClasificacion extends JPanel {

    private Image[] fondos = new Image[4];
    private int indice = 0;
    private Timer timer;
    private FormularioClasificacion formulario;


    public PanelClasificacion(VentanaPrincipal ventana) {

        for (int i = 0; i < 4; i++) {

            fondos[i] = new ImageIcon(getClass().getResource("/imagenes/menu/CLASIFICACION/Clasificacion_fondo_" + (i + 1) + ".png")).getImage();

        }

        timer = new Timer(160, e -> {

            indice = (indice + 1) % fondos.length;

            repaint();

        });

        timer.start();



        setPreferredSize(new Dimension(800, 600));
        setLayout(null);

        formulario = new FormularioClasificacion();
        JPanel panelFormulario = formulario.getPanelPrincipal();
        panelFormulario.setBounds(206, 256, 388, 265);
        add(panelFormulario);

        formulario.getBotonVolver().addActionListener(e -> {

            timer.stop();
            ventana.mostrar(new PanelPortada(ventana));


        });


    }

    public void  mostrarFilaClasificacion(int fila, String nombre, int puntaje, int segundos){

        String puntajeTexto = String.format("%05d", puntaje);
        String tiempoTexto = String.format("%02d:%02d", segundos / 60, segundos % 60);

        formulario.ponerFilaClasificacion(fila, nombre, puntajeTexto, tiempoTexto);

    }

    public void limpiarFilaClasificacion(int fila){

        formulario.ponerFilaClasificacion(fila, "", "","");


    }










    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        g.drawImage(fondos[indice], 0, 0, this);

    }


}
