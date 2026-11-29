package MVC.vista;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;

public class FormularioClasificacion {
    private JPanel panelPrincipal;
    private JLabel nombre1;
    private JLabel puntos1;
    private JLabel tiempo1;
    private JLabel nombre2;
    private JLabel puntos2;
    private JLabel tiempo2;
    private JLabel nombre3;
    private JLabel puntos3;
    private JLabel tiempo3;
    private JButton botonVolver;


    public FormularioClasificacion() {

        panelPrincipal.setOpaque(false);

        botonVolver.setBorderPainted(false);
        botonVolver.setContentAreaFilled(false);
        botonVolver.setFocusPainted(false);

        try (InputStream archivo = getClass().getResourceAsStream("/fuente/PixeloidMono.ttf")) {
            Font fuente = Font.createFont(Font.TRUETYPE_FONT, archivo).deriveFont(20f);

            nombre1.setFont(fuente);
            puntos1.setFont(fuente);
            tiempo1.setFont(fuente);
            nombre2.setFont(fuente);
            puntos2.setFont(fuente);
            tiempo2.setFont(fuente);
            nombre3.setFont(fuente);
            puntos3.setFont(fuente);
            tiempo3.setFont(fuente);
        } catch (FontFormatException | IOException error) {
            throw new RuntimeException(error);
        }

    }

    public JPanel getPanelPrincipal() {

        return panelPrincipal;


    }

    public JButton getBotonVolver() {

        return botonVolver;
    }

    public void ponerFilaClasificacion(int fila, String nombre, String puntos, String tiempo) {

        if (fila == 1) {

            nombre1.setText(nombre);
            puntos1.setText(puntos);
            tiempo1.setText(tiempo);

        } else if (fila == 2) {

            nombre2.setText(nombre);
            puntos2.setText(puntos);
            tiempo2.setText(tiempo);


        } else if (fila == 3) {

            nombre3.setText(nombre);
            puntos3.setText(puntos);
            tiempo3.setText(tiempo);

        }


    }


}
