package MVC.vista;

import javax.swing.*;
import java.awt.*;

public class PanelPausa extends JPanel {

    private Image capa;
    private JButton botonContinuar;

    public PanelPausa(VentanaPrincipal ventana) {

        capa = new ImageIcon(getClass().getResource("/imagenes/menu/PAUSA/Pausa_capa.png")).getImage();

        setPreferredSize(new Dimension(800, 600));
        setLayout(null);
        setOpaque(false);

        FormularioPausa Formulario = new FormularioPausa();
        JPanel panelPrincipal = Formulario.getPanelPrincipal();
        panelPrincipal.setBounds(232, 263, 336, 160);
        add(panelPrincipal);

        Formulario.getBotonVolverInicio().addActionListener(e -> ventana.mostrar(new PanelPortada(ventana)));
        Formulario.getBotonInstrucciones().setVisible(false);
        botonContinuar = Formulario.getBotonContinuar();
        Formulario.getBotonPuntoControl().setVisible(false);
        Formulario.getBotonReiniciar().setVisible(false);


    }

    public JButton getBotonContinuar(){

        return botonContinuar;

    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(capa, 0, 0, this);


    }


}
