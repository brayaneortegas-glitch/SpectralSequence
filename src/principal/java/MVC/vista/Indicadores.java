package MVC.vista;


import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;

/**
 * Dibuja el <b>HUD</b> (la información que se ve encima del juego): corazones de salud, barra de poder,
 * vidas restantes, puntaje, tiempo y la barra de vida del jefe Arghon.
 *
 * <p>No es un componente de Swing: es una clase auxiliar que {@link PanelJuego} crea una vez y a la que le
 * pasa el {@link Graphics} cada vez que dibuja. Las imágenes ({@code ..._x2.png}) están en
 * {@code /imagenes/menu/INDICADORES/} y se cargan una sola vez en el constructor.
 *
 * <p>Las imágenes de salud, poder y vidas son una por cada valor posible; por eso el valor se usa directamente
 * como posición en el arreglo ({@code vida[salud]}). Si el valor se sale del rango habría un
 * {@code ArrayIndexOutOfBoundsException}.
 *
 * <p><b>Capa MVC:</b> Vista.
 */
public class Indicadores {

    /**
     * Una imagen de corazones por cada nivel de salud, de 0 a 7.
     */
    private Image [] vida = new Image[8];
    /**
     * Una imagen de la barra de poder por cada nivel, de 0 a 7.
     */
    private Image [] poder = new Image[8];
    /**
     * Una imagen del contador de vidas por cada valor, de 0 a 3.
     */
    private Image [] vidas = new  Image[4];
    /**
     * Marco de la barra del jefe en modo normal.
     */
    private Image marcoJefe;
    /**
     * Marco de la barra del jefe en modo ira (animado, 4 cuadros de 544 px de ancho).
     */
    private Image marcoJefeIra;
    /**
     * Relleno de la barra del jefe en modo normal (3 cuadros de 160 px de ancho).
     */
    private Image rellenoJefe;
    /**
     * Relleno de la barra del jefe en modo ira (12 cuadros de 160 px de ancho).
     */
    private Image rellenoJefeIra;
    /**
     * Fuente del puntaje y el tiempo. Empieza con una fuente del sistema de respaldo y el constructor
     * la reemplaza por Pixeloid Mono (20 pt) si se logra cargar.
     */
    private Font fuenteTexto = new Font("Monospaced", Font.BOLD, 20);



    /**
     * Carga la fuente Pixeloid Mono y todas las imágenes del HUD. Si la fuente no se puede cargar solo se
     * imprime un aviso en la consola y se queda la de respaldo; el juego sigue funcionando.
     */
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

    /**
     * Dibuja los tres indicadores fijos de la esquina superior izquierda: salud en (8, 6), poder en (8, 36)
     * y vidas en (176, 8).
     *
     * @param g              contexto gráfico de la pantalla (sin cámara, el HUD no se mueve)
     * @param salud          salud actual de Ian (de 0 a 7)
     * @param nivelpoder     carga actual del poder (de 0 a 7)
     * @param vidasRestantes vidas que le quedan al jugador (de 0 a 3)
     */
    public void dibujar(Graphics g,int salud, int nivelpoder, int vidasRestantes){


        g.drawImage(vida[salud], 8,6,null);
        g.drawImage(poder[nivelpoder],8,36,null);
        g.drawImage(vidas[vidasRestantes],176,8,null);

    }

    /**
     * Dibuja en blanco, en la esquina superior derecha, el puntaje en la posición (700, 24) y el tiempo en
     * (700, 44). El puntaje se muestra con 5 dígitos ({@code %05d}) y el tiempo como {@code mm:ss}
     * ({@code segundos / 60} minutos y {@code segundos % 60} segundos). En {@code drawString} la Y es la línea
     * base del texto, por eso las dos líneas están separadas 20 px.
     *
     * @param g        contexto gráfico de la pantalla
     * @param puntos    puntaje de la partida
     * @param segundos tiempo jugado, en segundos
     */
    public void dibujarTexto(Graphics g, int puntos, int segundos){

        String textoPuntos = String.format("%05d", puntos);
        String textoTiempo = String.format("%02d:%02d", segundos /60, segundos % 60);

        g.setColor(Color.WHITE);
        g.setFont(fuenteTexto);
        g.drawString(textoPuntos, 700, 24);
        g.drawString(textoTiempo, 700, 44);

    }

    /**
     * Dibuja la barra de vida de Arghon, abajo en la pantalla (marco en x=128, y=512, de 544x88 px).
     *
     * <p>La barra es <b>simétrica</b>: el relleno se dibuja dos veces, una mitad a la izquierda y otra a la derecha,
     * y ambas se acortan hacia afuera al bajar la vida. El largo de cada mitad es
     * {@code ancho = 160 * salud / saludMaxima} (160 px cuando la vida está llena).
     *
     * <p>Cuando la salud es 100 o menos, el jefe está en <b>ira</b>: se cambia al marco y al relleno de ira, que
     * tienen más cuadros de animación ({@code cuadro % 12} para el relleno y {@code cuadro % 4} para el marco)
     * y se ajusta la altura del relleno ({@code y + 39} en vez de {@code y + 37}). En modo normal se usan
     * {@code cuadro % 3} cuadros del relleno. Para recortar el trozo correcto de la hoja se usa la versión de
     * {@code drawImage} con coordenadas de origen y destino.
     *
     * @param g           contexto gráfico de la pantalla
     * @param salud       salud actual del jefe
     * @param saludMaxima salud máxima del jefe
     * @param cuadro      número de cuadro de animación actual
     */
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
