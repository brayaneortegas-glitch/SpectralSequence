package MVC.vista;

import MVC.controlador.Juego;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;

public class PanelNombre extends JPanel {

    private Image fondo;

    public PanelNombre(VentanaPrincipal ventana) {

        fondo = new ImageIcon(getClass().getResource("/imagenes/menu/NOMBRE/Pantalla_Nombre_fondo_1.png")).getImage();

        setPreferredSize(new Dimension(800, 600));
        setLayout(null);

        FormularioNombre formulario = new FormularioNombre();
        JPanel panelFormulario = formulario.getPanelPrincipal();
        panelFormulario.setBounds(204, 264, 392, 204);
        add(panelFormulario);

        try (InputStream archivo = getClass().getResourceAsStream("/fuente/PixeloidMono.ttf")) {
            Font fuente = Font.createFont(Font.TRUETYPE_FONT, archivo).deriveFont(20f);
            formulario.getCampoNombre().setFont(fuente);
        } catch (FontFormatException | IOException error) {
            throw new RuntimeException(error);
        }

        formulario.getBotonVolver().addActionListener(e -> ventana.mostrar(new PanelPortada(ventana)));

        formulario.getBotonComenzar().addActionListener(e -> {

            String nombre = formulario.getCampoNombre().getText().trim();

            if (nombre.isEmpty()) {

                JOptionPane.showMessageDialog(this, "Escribe tu nombre para comenzar");

            } else if (nombre.length() > 12) {

                JOptionPane.showMessageDialog(this, "El nombre puede tener maximo 12 caracteres");


            } else if (nombre.contains(";")) {

                JOptionPane.showMessageDialog(this, "El nombre no puede tener el simbolo ;");

            } else {

                try {
                    Juego.comenzar(nombre, ventana);
                } catch (IOException error) {
                    JOptionPane.showMessageDialog(this, "No se pudo cargar el historial: " + error.getMessage());
                }
            }


        });

        formulario.getCampoNombre().addActionListener(e -> formulario.getBotonComenzar().doClick());


    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);
        g.drawImage(fondo, 0, 0, this);


    }


}
