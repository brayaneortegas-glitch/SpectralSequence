package MVC.vista;


import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;

public class Indicadores {

    private Image [] vida = new Image[8];
    private Image [] poder = new Image[8];
    private Image [] vidas = new  Image[4];
    private Image marcoJefe;
    private Image marcoJefeIra;
    private Image rellenoJefe;
    private Image rellenoJefeIra;
    private Font fuenteTexto = new Font("Monospaced", Font.BOLD, 20);



    public Indicadores(){

        try (InputStream archivo = getClass().getResourceAsStream("/fuente/PixeloidMono.ttf")) {
            if (archivo == null) throw new IOException("No se encontró PixeloidMono.ttf");
            fuenteTexto = Font.createFont(Font.TRUETYPE_FONT, archivo).deriveFont(20f);
        } catch (FontFormatException | IOException error) {
            System.err.println("No se pudo cargar la fuente: " + error.getMessage());
        }

        for (int i = 0; i < 8; i++){

            vida[i] = new ImageIcon(getClass().getResource("/imagenes/menu/INDICADORES/vida_" + i + "_x2.png")).getImage();


        }

        for (int i = 0; i < 8; i++){

            poder[i] = new ImageIcon(getClass().getResource("/imagenes/menu/INDICADORES/poder_" + i + "_x2.png")).getImage();

        }


        for (int i = 0; i < 4; i++){

            vidas[i] = new  ImageIcon(getClass().getResource("/imagenes/menu/INDICADORES/vidas_" + i + "_x2.png")).getImage();

        }

        marcoJefe = new ImageIcon(getClass().getResource("/imagenes/menu/INDICADORES/jefe_barra_marco_x2.png")).getImage();
        marcoJefeIra = new ImageIcon(getClass().getResource("/imagenes/menu/INDICADORES/jefe_barra_marco_ira_x2.png")).getImage();
        rellenoJefe = new ImageIcon(getClass().getResource("/imagenes/menu/INDICADORES/jefe_barra_relleno_normal_x2.png")).getImage();
        rellenoJefeIra  = new ImageIcon(getClass().getResource("/imagenes/menu/INDICADORES/jefe_barra_relleno_ira_x2.png")).getImage();


    }

    public void dibujar(Graphics g,int salud, int nivelpoder, int vidasRestantes){


        g.drawImage(vida[salud], 8,6,null);
        g.drawImage(poder[nivelpoder],8,36,null);
        g.drawImage(vidas[vidasRestantes],176,8,null);

    }

    public void dibujarTexto(Graphics g, int puntos, int segundos){

        String textoPuntos = String.format("%05d", puntos);
        String textoTiempo = String.format("%02d:%02d", segundos /60, segundos % 60);

        g.setColor(Color.WHITE);
        g.setFont(fuenteTexto);
        g.drawString(textoPuntos, 700, 24);
        g.drawString(textoTiempo, 700, 44);

    }

    public void dibujarBarraJefe(Graphics g, int salud, int saludMaxima, int cuadro){

        int x = 128;
        int y = 512;
        int ancho = 160 * salud / saludMaxima;

        Image relleno = rellenoJefe;
        int yRelleno = y + 37;
        int origen = (cuadro % 3) * 160;
        Image marco = marcoJefe;
        int origenMarco = 0;
        if (salud <= 100){


            relleno = rellenoJefeIra;
            yRelleno = y + 39;
            origen = (cuadro % 12) * 160;
            marco = marcoJefeIra;
            origenMarco = (cuadro % 4) * 544;

        }

        g.drawImage(marco, x,y,x + 544, y + 88, origenMarco, 0,  origenMarco + 544, 88, null);
        g.drawImage(relleno, x + 32 + 160 - ancho, yRelleno, x + 32 + 160, yRelleno + 6, origen, 0, origen + ancho, 6, null);
        g.drawImage(relleno, x + 352, yRelleno, x + 352 + ancho, yRelleno + 6, origen, 0, origen + ancho,6, null);




    }





}
