package MVC.vista;

import MVC.modelo.partida.RegistroPartida;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PanelHistorial extends JPanel {

    public PanelHistorial(VentanaPrincipal ventana, List<RegistroPartida> registros){

        setPreferredSize(new Dimension(800,600));
        setBackground(new Color(5,4,6));
        setLayout(null);

        FormularioHistorial formulario = new FormularioHistorial();
        JPanel panelFormulario = formulario.getPanelPrincipal();
        panelFormulario.setBounds(40, 40, 720, 520);
        add(panelFormulario);

        String[] columnas = {"Jugador", "Puntos", "Tiempo", "Resultado", "Fecha"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        formulario.getTablaHistorial().setModel(modelo);

        formulario.getBotonVolver().addActionListener(e -> ventana.mostrar(new PanelPortada(ventana)));

        for (RegistroPartida registro : registros){

            String puntaje = String.format("%05d", registro.puntaje());
            String tiempo = String.format("%02d:%02d", registro.segundos()/60, registro.segundos() % 60 );
            String resultado = registro.victoria() ? "VICTORIA" : "DERROTA";
            String fecha = registro.fecha().toLocalDate().toString();
            modelo.insertRow(0, new Object[]{registro.nombre(), puntaje, tiempo, resultado, fecha});

        }

    }

}
