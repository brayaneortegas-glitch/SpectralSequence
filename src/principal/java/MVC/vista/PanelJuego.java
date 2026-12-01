package MVC.vista;

import MVC.controlador.CicloJuego;
import MVC.controlador.ControladorEntrada;
import MVC.controlador.ControladorJuego;
import MVC.controlador.ControladorMando;
import MVC.modelo.entidades.*;
import MVC.modelo.mundo.*;
import MVC.modelo.objetos.ObjetoRecogible;
import MVC.modelo.partida.Partida;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.IOException;

/**
 * Pantalla del juego: es la clase de la vista que <b>dibuja todo el nivel</b> mientras se juega.
 *
 * <p><b>Qué hace y qué NO hace.</b> Esta clase no mueve nada ni decide reglas: solo <i>lee</i> el estado del
 * modelo ({@link Nivel}, {@link Jugador}, enemigos, proyectiles, {@link Partida}) y lo pinta. La lógica corre
 * en {@link CicloJuego}; aquí solo se dibuja. Esa separación es el patrón <b>MVC</b>.
 *
 * <p><b>Cómo se conecta con el resto:</b>
 * <ul>
 * <li>{@link ControladorEntrada}: recibe el teclado ({@code addKeyListener}). Si el panel pierde el foco se
 * sueltan todas las teclas para que Ian no se quede caminando solo.</li>
 * <li>{@link ControladorMando}: recibe el mando de juego (Jamepad).</li>
 * <li>{@link CicloJuego}: hilo que actualiza la lógica; se inicia en {@link #addNotify()} y se detiene en
 * {@link #removeNotify()}.</li>
 * <li>{@link PanelPausa}: capa que se pone encima cuando la partida está en pausa.</li>
 * <li>{@link Indicadores}: dibuja corazones, poder, vidas, puntaje, tiempo y barra del jefe.</li>
 * </ul>
 *
 * <p><b>Seguridad entre hilos:</b> la lógica (hilo de {@link CicloJuego}) y el dibujo (hilo de Swing) usan el
 * mismo {@link Nivel}. Por eso {@link #paintComponent(Graphics)} dibuja dentro de
 * {@code synchronized (controlador.obtenerNivel())}: así no se recorren las listas (enemigos, proyectiles) mientras
 * el otro hilo las modifica, lo que causaría una {@code ConcurrentModificationException}.
 *
 * <p><b>Orden de dibujado</b> (de atrás hacia adelante): cielo, nubes, neblina, catedral, ruinas, plataformas del
 * nivel, trampas, puntos de control, objetos, enemigos, proyectiles, Ian, ceniza y, al final, el HUD
 * (indicadores). Lo que se dibuja después tapa lo anterior.
 *
 * <p><b>Capa MVC:</b> Vista.
 */
public class PanelJuego extends JPanel {
    /**
     * Controlador de la partida: da acceso al nivel y a la partida, y recibe órdenes (por ejemplo pausar).
     */
    private final ControladorJuego controlador;
    /**
     * Hilo del juego que actualiza la lógica cada ~16 ms (aproximadamente 60 veces por segundo).
     */
    private final CicloJuego ciclo;
    /**
     * Controlador que lee el mando de juego y lo traduce a las mismas acciones del teclado.
     */
    private final ControladorMando mando;
    /**
     * Ventana que contiene este panel; se usa para mostrar la pantalla de fin de partida.
     */
    private final VentanaPrincipal ventana;
    /**
     * Capa de fondo: cielo. Junto con {@link #catedral} y {@link #ruinas} forma el fondo con <b>parallax</b>
     * (cada capa se mueve a distinta velocidad según la cámara).
     */
    private final Image cielo = imagen("nivel/fondo/Fondo_capa_cielo.png");
    /**
     * Capa de fondo intermedia: la catedral (parallax 0.3).
     */
    private final Image catedral = imagen("nivel/fondo/Fondo_capa_catedral.png");
    /**
     * Capa de fondo más cercana: las ruinas (parallax 0.6).
     */
    private final Image ruinas = imagen("nivel/fondo/Fondo_capa_ruinas.png");
    /**
     * Imagen grande del nivel con las plataformas; se estira al ancho y alto del {@link Nivel}.
     */
    private final Image plataformas = imagen("nivel/Nivel_plataformas.png");
    /**
     * Hoja de imágenes (varios cuadros en una sola imagen) de Ian caminando. Las demás hojas de Ian siguen el
     * mismo patrón de nombre: reposo, salto, disparar y daño, cada una con su versión "poder".
     */
    private final Image ian = imagen("animaciones/ian-juego/Ian_caminar.png");
    /**
     * Hoja de Ian caminando con el poder activo.
     */
    private final Image poder = imagen("animaciones/ian-juego/Ian_caminar_poder.png");
    /**
     * Hoja del Espectro (enemigo común) en reposo. Tiene variantes de ataque, daño y "renacido".
     */
    private final Image espectro = imagen("animaciones/espectro/Espectro_reposo.png");
    /**
     * Hoja de Arghon (el jefe) en reposo.
     */
    private final Image jefe = imagen("animaciones/arghon-juego/Arghon_reposo.png");
    /**
     * Hoja del objeto recogible de vida extra.
     */
    private final Image vida = imagen("objetos/Vida_extra.png");
    /**
     * Hoja del otro objeto recogible (el Nexo). Se llama {@code exodo} en el código.
     */
    private final Image exodo = imagen("objetos/Nexo.png");
    /**
     * Hoja de los proyectiles que lanza Arghon (la "lluvia").
     */
    private final Image lluvia = imagen("proyectiles/Arghon_proyectil_juego.png");
    /**
     * Hoja del Espectro en reposo cuando ya renació.
     */
    private final Image espectroRenacido = imagen("animaciones/espectro/Espectro_reposo_renacido.png");
    /**
     * Hoja de Arghon cuando entra en la fase de furia.
     */
    private final Image jefeFuria = imagen("animaciones/arghon-juego/Arghon_reposo_furia.png");
    /**
     * Hoja de Ian quieto.
     */
    private final Image ianReposo = imagen("animaciones/ian-juego/Ian_reposo.png");
    /**
     * Hoja de Ian quieto con el poder activo.
     */
    private final Image poderReposo = imagen("animaciones/ian-juego/Ian_reposo_poder.png");
    /**
     * Posición X que tenía Ian en el cuadro anterior. Si cambió, Ian se está moviendo (se usa para elegir la hoja de caminar).
     */
    private double ianXAnterior;
    /**
     * Hoja de Ian saltando.
     */
    private final  Image ianSalto = imagen("animaciones/ian-juego/Ian_salto.png");
    /**
     * Hoja de Ian saltando con el poder activo.
     */
    private final Image poderSalto = imagen("animaciones/ian-juego/Ian_salto_poder.png");
    /**
     * Posición Y que tenía Ian en el cuadro anterior. Si cambió, Ian está en el aire (se usa para elegir la hoja de salto).
     */
    private double ianYAnterior;
    /**
     * Hoja de Ian disparando.
     */
    private final Image ianDisparar = imagen("animaciones/ian-juego/Ian_disparar.png");
    /**
     * Hoja de Ian disparando con el poder activo.
     */
    private final Image poderDisparar = imagen("animaciones/ian-juego/Ian_disparar_poder.png");
    /**
     * Hoja de Ian recibiendo daño.
     */
    private final Image ianDano = imagen("animaciones/ian-juego/Ian_dano.png");
    /**
     * Hoja de Ian recibiendo daño con el poder activo.
     */
    private final Image poderDano = imagen("animaciones/ian-juego/Ian_dano_poder.png");
    /**
     * Primera nube del fondo; se mueve sola con el tiempo (ver {@link #dibujarNube}).
     */
    private final Image nube1 = imagen("nivel/fondo/Nube_1.png");
    /**
     * Segunda nube del fondo.
     */
    private final Image nube2 = imagen("nivel/fondo/Nube_2.png");
    /**
     * Tercera nube del fondo.
     */
    private final Image nube3 = imagen("nivel/fondo/Nube_3.png");
    /**
     * Hoja con la animación de ceniza y brasas que se dibuja encima de todo (ver {@link #dibujarCeniza}).
     */
    private final Image ceniza = imagen("nivel/fondo/Ceniza_brasas.png");
    /**
     * Imagen de neblina, se dibuja dos veces seguidas para que no queden huecos al moverse.
     */
    private final Image neblina = imagen("nivel/fondo/Neblina.png");
    /**
     * Hoja del Espectro atacando.
     */
    private final Image espectroAtaque = imagen("animaciones/espectro/Espectro_ataque.png");
    /**
     * Hoja del Espectro renacido atacando.
     */
    private final Image espectroAtaqueRenacido = imagen("animaciones/espectro/Espectro_ataque_renacido.png");
    /**
     * Hoja del Espectro recibiendo daño.
     */
    private final Image espectroDano = imagen("animaciones/espectro/Espectro_dano.png");
    /**
     * Hoja del Espectro renacido recibiendo daño.
     */
    private final Image espectroDanoRenacido = imagen("animaciones/espectro/Espectro_dano_renacido.png");
    /**
     * Objeto que dibuja el HUD (corazones, poder, vidas, puntaje, tiempo y barra del jefe).
     */
    private final Indicadores indicadores = new Indicadores();
    /**
     * Desplazamiento horizontal de la cámara, en píxeles. Es cuánto del nivel se corrió hacia la izquierda.
     * Se recalcula en cada dibujado para seguir a Ian.
     */
    private int camaraX;
    /**
     * Número del cuadro de animación actual. Se calcula con el reloj ({@link System#nanoTime()}) y todas las
     * hojas de imágenes lo usan para saber qué cuadro dibujar. Si la partida está en pausa no se actualiza,
     * así las animaciones se congelan.
     */
    private int cuadro;
    /**
     * Capa de pausa; está oculta y se muestra solo cuando la partida está pausada.
     */
    private PanelPausa pausa;


    /**
     * Construye el panel: fija el tamaño 800x600, lo hace enfocable para recibir el teclado, crea el
     * controlador de entrada y el de mando, crea el {@link CicloJuego} y agrega la capa de pausa (oculta, cubre
     * toda la ventana). El botón <i>Continuar</i> de la pausa envía al controlador la orden
     * {@code alternarPausa} y devuelve el foco al panel para que el teclado siga funcionando.
     *
     * @param controlador controlador de la partida
     * @param ventana     ventana principal que contiene este panel
     */
    public PanelJuego(ControladorJuego controlador, VentanaPrincipal ventana) {
        this.controlador = controlador;
        this.ventana = ventana;
        setPreferredSize(new Dimension(800, 600));
        setFocusable(true);
        ControladorEntrada entrada = new ControladorEntrada(controlador);
        addKeyListener(entrada);
        mando = new ControladorMando(controlador, entrada, this);
        addFocusListener(new FocusAdapter() {
            /**
             * Se ejecuta si el panel pierde el foco del teclado: suelta todas las teclas presionadas.
             */
            @Override
            public void focusLost(FocusEvent evento) {
                entrada.soltarTeclas();
            }
        });
        ciclo = new CicloJuego(controlador, this);
        setLayout(null);
        pausa = new PanelPausa(ventana);
        pausa.setBounds(0,0,800,600);
        pausa.setVisible(false);
        add(pausa);
        pausa.obtenerBotonContinuar().addActionListener(e -> {

            controlador.enviarOrden(controlador::alternarPausa);
            requestFocusInWindow();


        });
    }

    /**
     * Pide a la ventana que muestre la pantalla de victoria o derrota. Lo llama el ciclo del juego cuando
     * la partida termina.
     *
     * @throws IOException si falla guardar o leer el historial de partidas
     */
    public void mostrarFinPartida() throws IOException {
        ventana.mostrarFinPartida(controlador);
    }

    /**
     * Carga una imagen desde la carpeta de recursos {@code /imagenes/}.
     *
     * @param ruta ruta relativa dentro de {@code /imagenes/} (por ejemplo {@code "nivel/Nivel_plataformas.png"})
     * @return la imagen cargada
     */
    private Image imagen(String ruta) {
        return new ImageIcon(getClass().getResource("/imagenes/" + ruta)).getImage();
    }

    /**
     * Se ejecuta cuando el panel aparece en la ventana: inicia el hilo del juego y el control del mando.
     */
    @Override
    public void addNotify() {
        super.addNotify();
        ciclo.iniciar();
        mando.iniciar();
    }

    /**
     * Se ejecuta cuando el panel sale de la ventana: detiene el mando y el hilo del juego, para que no
     * sigan corriendo cuando ya se está en otra pantalla.
     */
    @Override
    public void removeNotify() {
        mando.detener();
        ciclo.detener();
        super.removeNotify();
    }

    /**
     * Punto de entrada del dibujado: Swing lo llama cada vez que hay que pintar el panel. Dibuja el juego
     * dentro de un bloque {@code synchronized} sobre el {@link Nivel} para no chocar con el hilo de la lógica.
     *
     * @param g contexto gráfico entregado por Swing para dibujar
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        synchronized (controlador.obtenerNivel()) {
            dibujarJuego(g, controlador.obtenerNivel());
        }
    }

    /**
     * Dibuja un cuadro completo del juego. Pasos principales:
     * <ol>
     * <li><b>Cámara:</b> {@code camaraX = jugador.x - 400} (Ian queda en el centro de los 800 px de ancho),
     * limitada con {@code Math.max}/{@code Math.min} entre 0 y {@code ancho del nivel - 800} para no mostrar
     * fuera del nivel.</li>
     * <li><b>Fondo con parallax:</b> cielo (0.1), catedral (0.3) y ruinas (0.6) se mueven más lento que la cámara;
     * las nubes y la neblina se desplazan también con el tiempo.</li>
     * <li><b>Mundo:</b> se crea una copia del contexto gráfico ({@code g.create()}) y se traslada con
     * {@code translate(-camaraX, 600 - alto del nivel)}: así todo se dibuja con coordenadas del nivel y la cámara
     * lo mueve. Se libera con {@code dispose()} al terminar.</li>
     * <li><b>Elementos:</b> plataformas, trampas (rectángulos rojos), puntos de control (rectángulo verde si ya se
     * alcanzó, gris si no), objetos disponibles, enemigos (Espectro o Arghon), proyectiles e Ian.</li>
     * <li><b>Animación:</b> {@code cuadro = (nanoTime / 120 ms) % 120}, es decir cambia de cuadro cada 120 ms.</li>
     * <li><b>HUD:</b> ceniza, indicadores, puntaje/tiempo y, si Arghon está en combate y vivo, su barra de vida.</li>
     * <li>Por último muestra u oculta la pausa según {@code partida.estaPausada()}.</li>
     * </ol>
     *
     * <p><b>Qué hoja de imágenes se usa:</b> para el Espectro se parte de reposo y se reemplaza por atacando, o
     * herido (si está renacido se usa la variante renacida). Para Arghon se usa la de furia si su fase es
     * {@code FURIA}. Para Ian cada {@code if} posterior reemplaza al anterior, así que la prioridad final es:
     * <b>daño &gt; disparar &gt; salto &gt; caminar &gt; reposo</b>, y siempre con la versión "poder" si el poder está activo.
     * Ian se considera caminando si su X cambió respecto al cuadro anterior, y en el aire si su Y cambió.
     *
     * <p>Los proyectiles enemigos se dibujan con imagen; los de Ian siguen como rectángulos amarillos.
     *
     * @param g     contexto gráfico de la pantalla
     * @param nivel  nivel actual, con todas sus entidades
     */
    private void dibujarJuego(Graphics g, Nivel nivel) {
        Jugador jugador = nivel.obtenerJugador();
        Partida partida = controlador.obtenerPartida();
        camaraX = Math.max(0, Math.min((int) jugador.obtenerX() - 400, nivel.obtenerAncho() - 800));
        dibujarCapa(g, cielo, 0.1);
        dibujarNube(g, nube1, 240, 52, 50, 12, 100);
        dibujarNube(g, nube2, 168, 40, 110, 8, 450);
        dibujarNube(g, nube3, 120, 28, 170, 5, 700);
        dibujarNube(g, neblina, 800, 144, 456, 6, 0);
        dibujarNube(g, neblina, 800,144, 456,6,800);
        dibujarCapa(g, catedral, 0.3);
        dibujarCapa(g, ruinas, 0.6);
        Graphics mundo = g.create();
        mundo.translate(-camaraX, 600 - nivel.obtenerAlto());
        mundo.drawImage(plataformas, 0, 0, nivel.obtenerAncho(), nivel.obtenerAlto(), this);

        for (Trampa trampa : nivel.obtenerTrampas()) rectangulo(mundo, trampa, Color.RED);
        for (PuntoControl punto : nivel.obtenerPuntosControl()) {
            mundo.setColor(punto.obtenerNumero() <= partida.obtenerPuntoControlActual() ? Color.GREEN : Color.GRAY);
            mundo.drawRect((int) punto.obtenerX(), (int) punto.obtenerY(), punto.obtenerAncho(), punto.obtenerAlto());
        }
        if (!partida.estaPausada()) cuadro = (int) ((System.nanoTime() / 120_000_000L) % 120);
        for (ObjetoRecogible objeto : nivel.obtenerObjetosRecogibles()) {
            if (objeto.estaDisponible()) {
                boolean esVida = objeto.obtenerTipo() == ObjetoRecogible.Tipo.VIDA;
                dibujarFicha(mundo, objeto, esVida ? vida : exodo, esVida ? 22 : 24, cuadro, false);
            }
        }
        for (Enemigo enemigo : nivel.obtenerEnemigos()) {
            if (enemigo.estaVivo()) {
                boolean esJefe = enemigo instanceof Arghon;
                //dibujarFicha(mundo, enemigo, esJefe ? jefe : espectro, esJefe ? 128 : 48, cuadro, false);

                if (esJefe){

                    Arghon arghon = (Arghon) enemigo;
                    Image hojaJefe = jefe;

                    if (arghon.obtenerFase() == Arghon.Fase.FURIA){

                        hojaJefe = jefeFuria;
                    }

                    dibujarAnclado(mundo, enemigo, hojaJefe,128,64, 116, 2, cuadro, false);

                }else {

                    Espectro espectroActual = (Espectro) enemigo;
                    Image hojaEspectro = espectro;
                    if (espectroActual.obtenerEstado() == Espectro.Estado.RENACIDO){

                        hojaEspectro = espectroRenacido;

                    }
                    boolean renacido = espectroActual.obtenerEstado() == Espectro.Estado.RENACIDO;

                    if (espectroActual.estaAtacando()){

                        hojaEspectro = espectroAtaque;
                    }

                    if (espectroActual.estaAtacando() && renacido){

                        hojaEspectro = espectroAtaqueRenacido;
                    }

                    if (espectroActual.estaHerido()){

                        hojaEspectro = espectroDano;

                    }

                    if (espectroActual.estaHerido() && renacido){

                        hojaEspectro = espectroDanoRenacido;
                    }

                    dibujarAnclado(mundo, enemigo, hojaEspectro, 48,24,46,2, cuadro, enemigo.obtenerDireccion() > 0);

                }
            }
        }
        //for (Proyectil bala : nivel.obtenerProyectiles()) rectangulo(mundo, bala,
               // bala.obtenerOrigen() == Proyectil.Origen.JUGADOR ? Color.YELLOW : Color.ORANGE);
        //dibujarFicha(mundo, jugador, jugador.tienePoderActivo() ? poder : ian, 80, cuadro, jugador.obtenerDireccion() < 0);

        for (Proyectil bala : nivel.obtenerProyectiles()){

            if (bala.obtenerOrigen() == Proyectil.Origen.ENEMIGO){

                dibujarAnclado(mundo, bala, lluvia,24, 12, 45, 2.5, cuadro, false);

            }else {

                rectangulo(mundo,bala, Color.YELLOW);


            }



        }

        boolean seMueve = jugador.obtenerX() != ianXAnterior;

        Image hojaIan = ianReposo;
        if (seMueve){

            hojaIan = ian;

        }
        if (jugador.tienePoderActivo()){

            hojaIan = poderReposo;


        }
        if (jugador.tienePoderActivo() && seMueve){

            hojaIan = poder;
        }

        boolean enAire = jugador.obtenerY() != ianYAnterior;

        if (enAire){

            hojaIan = ianSalto;
        }
        if (enAire && jugador.tienePoderActivo()){

            hojaIan = poderSalto;


        }

        if (jugador.estaDisparando()){

            hojaIan = ianDisparar;


        }

        if (jugador.estaDisparando() && jugador.tienePoderActivo()){

            hojaIan = poderDisparar;

        }

        if (jugador.estaHerido()){

            hojaIan = ianDano;
        }

        if (jugador.estaHerido() && jugador.tienePoderActivo()){

            hojaIan = poderDano;
        }

        dibujarAnclado(mundo, jugador, hojaIan, 80, 28, 62,1,  cuadro, jugador.obtenerDireccion() < 0);
        ianXAnterior = jugador.obtenerX();
        ianYAnterior = jugador.obtenerY();

        mundo.dispose();
        dibujarCeniza(g);

        g.setColor(Color.BLACK);
        //g.fillRect(0, 0, getWidth(), 32);
        g.setColor(Color.WHITE);
        //g.drawString(partida.obtenerNombreJugador() + "     Vidas: " + partida.obtenerVidas() + "     Salud: " + jugador.obtenerSalud()
       //         + "     Puntos: " + partida.obtenerPuntaje() + "     Tiempo: " + partida.obtenerSegundosJugados()
         //       + " s     Poder: " + jugador.obtenerCargaPoder() + "/7", 14, 21);

        indicadores.dibujar(g,jugador.obtenerSalud(), jugador.obtenerCargaPoder(), partida.obtenerVidas());
        indicadores.dibujarTexto(g, partida.obtenerPuntaje(), partida.obtenerSegundosJugados());

        for (Enemigo enemigo : nivel.obtenerEnemigos()){

            if (enemigo instanceof Arghon){

                Arghon jefeActual = (Arghon) enemigo;
                if (jefeActual.estaEnCombate() && jefeActual.estaVivo()){

                    indicadores.dibujarBarraJefe(g, jefeActual.obtenerSalud(), jefeActual.obtenerSaludMaxima(), cuadro);

                }



            }



        }

        pausa.setVisible(partida.estaPausada());
    }

    /**
     * Dibuja una capa del fondo con efecto <b>parallax</b>. La posición es {@code -(camaraX * velocidad) % 1600}:
     * una velocidad menor que 1 hace que la capa se mueva más lento que el mundo y parezca más lejana. La imagen
     * mide 1600 px de ancho y se dibuja dos veces seguidas para que, al repetirse, no queden huecos.
     *
     * @param g         contexto gráfico
     * @param imagen    imagen de la capa (1600x600)
     * @param velocidad factor de la cámara: 0.1 = muy lejos y lenta, 0.6 = más cerca y rápida
     */
    private void dibujarCapa(Graphics g, Image imagen, double velocidad) {
        int x = -(int) (camaraX * velocidad) % 1600;
        g.drawImage(imagen, x, 0, 1600, 600, this);
        g.drawImage(imagen, x + 1600, 0, 1600, 600, this);
    }

    /**
     * Dibuja una nube (o la neblina) que se mueve sola de lado a lado y que además reacciona a la cámara.
     * La posición X es {@code (inicio + segundos * velocidad - camaraX * 0.1) % (800 + ancho)}; el módulo
     * hace que cuando sale por un lado vuelva a entrar por el otro. Si el resultado es negativo se le suma
     * el recorrido para mantenerlo en rango.
     *
     * @param g         contexto gráfico
     * @param nube      imagen de la nube
     * @param ancho     ancho con que se dibuja, en píxeles
     * @param alto      alto con que se dibuja, en píxeles
     * @param y         altura en pantalla donde se dibuja
     * @param velocidad píxeles por segundo que avanza la nube
     * @param inicio    desplazamiento inicial, para que las nubes no salgan todas juntas
     */
    private void dibujarNube(Graphics g, Image nube,int ancho, int alto, int y, double velocidad, int inicio){

        double segundos = System.nanoTime() / 1_000_000_000.0;
        int recorrido = 800 + ancho;
        int x = (int) (inicio + segundos * velocidad - camaraX * 0.1) % recorrido;
        if (x < 0){

            x = x + recorrido;



        }

        g.drawImage(nube, x - ancho, y, ancho, alto, this);


    }

    /**
     * Dibuja la animación de ceniza y brasas encima de todo el juego. La hoja tiene 16 cuadros de 800x300 px;
     * se toma el cuadro {@code cuadro % 16} y se estira para cubrir los 800x600 de la pantalla.
     *
     * @param g contexto gráfico de la pantalla
     */
    private void dibujarCeniza(Graphics g){

        int numero = cuadro % 16;
        int origen = numero * 800;
        g.drawImage(ceniza, 0,0, 800, 600, origen, 0, origen + 800, 300, this);



    }

    /**
     * Dibuja la caja de colisión de una entidad como un rectángulo de color. Se usa para trampas y para
     * los proyectiles de Ian.
     *
     * @param g       contexto gráfico (el del mundo, ya trasladado por la cámara)
     * @param entidad  entidad cuya posición y tamaño se dibujan
     * @param color    color del relleno
     */
    private void rectangulo(Graphics g, Entidad entidad, Color color) {
        g.setColor(color);
        g.fillRect((int) entidad.obtenerX(), (int) entidad.obtenerY(), entidad.obtenerAncho(), entidad.obtenerAlto());
    }

    /**
     * Dibuja un cuadro de una hoja de imágenes <b>estirándolo al tamaño de la caja de colisión</b> de la entidad
     * (se usa para objetos recogibles). El cuadro se elige con
     * {@code cuadro % (anchoHoja / anchoCelda) * anchoCelda}: el módulo hace que la animación vuelva al
     * primer cuadro después del último. Si {@code voltear} es verdadero se intercambian el borde izquierdo y
     * derecho del destino, lo que refleja la imagen horizontalmente.
     *
     * @param g          contexto gráfico (el del mundo)
     * @param entidad     entidad que da la posición y el tamaño
     * @param hoja        hoja de imágenes con todos los cuadros en fila
     * @param anchoCelda  ancho de un cuadro de la hoja, en píxeles
     * @param cuadro      número de cuadro de animación actual
     * @param voltear     {@code true} para dibujar la imagen reflejada
     */
    private void dibujarFicha(Graphics g, Entidad entidad, Image hoja, int anchoCelda, int cuadro, boolean voltear) {
        int origen = cuadro % (hoja.getWidth(this) / anchoCelda) * anchoCelda;
        int x = (int) entidad.obtenerX();
        int y = (int) entidad.obtenerY();
        int fin = x + entidad.obtenerAncho();
        g.drawImage(hoja, voltear ? fin : x, y, voltear ? x : fin, y + entidad.obtenerAlto(),
                origen, 0, origen + anchoCelda, hoja.getHeight(this), this);
    }

    /**
     * Dibuja un imagen <b>anclado a los pies</b> de la entidad, con una escala. A diferencia de
     * {@link #dibujarFicha}, no estira la imagen a la caja de colisión: la dibuja con su tamaño real por
     * {@code escala}, y la coloca de modo que el punto de la imagen {@code (anclaX, anclaY)} caiga justo en
     * el centro de la base de la caja de colisión (los "pies").
     *
     * <p>Cálculo: {@code pieX = x + ancho/2}, {@code pieY = y + alto}; la esquina superior izquierda del dibujo
     * es {@code pieX - anclaX * escala}, {@code pieY - anclaY * escala}. Si se voltea, el ancla se mide desde
     * el otro lado ({@code anchoCelda - anclaX}) para que los pies no se muevan al reflejar.
     *
     * <p>Es útil para imágenes cuyo dibujo es más grande que su caja de colisión (Ian, Arghon, Espectro,
     * proyectiles de Arghon). Para ajustar la posición de un imagen se cambian {@code anclaX}/{@code anclaY};
     * para cambiar su tamaño, {@code escala}.
     *
     * @param g          contexto gráfico (el del mundo)
     * @param entidad     entidad cuya caja de colisión da la posición de los pies
     * @param hoja        hoja de imágenes con todos los cuadros en fila
     * @param anchoCelda  ancho de un cuadro de la hoja, en píxeles
     * @param anclaX      columna del punto de anclaje dentro del cuadro, en píxeles de la imagen
     * @param anclaY      fila del punto de anclaje dentro del cuadro, en píxeles de la imagen
     * @param escala      factor de tamaño (1 = original, 2 = doble)
     * @param cuadro      número de cuadro de animación actual
     * @param voltear     {@code true} para dibujar la imagen reflejada (mirando a la izquierda)
     */
    private  void dibujarAnclado(Graphics g, Entidad entidad, Image hoja,int anchoCelda, int anclaX, int anclaY, double escala, int cuadro, boolean voltear){

        int pieX = (int) (entidad.obtenerX() +  entidad.obtenerAncho() / 2.0);
        int pieY = (int) (entidad.obtenerY() +  entidad.obtenerAlto());
        int origen = cuadro % (hoja.getWidth(this) / anchoCelda) * anchoCelda;
        int altoCelda = hoja.getHeight(this);
        int ancla = anclaX;
        if (voltear){

            ancla = anchoCelda - anclaX;

        }
        int esquinaX = pieX - (int) (ancla * escala);
        int esquinaY = pieY - (int) (anclaY * escala);
        int anchoDestino = (int) (anchoCelda * escala);
        int altoDestino = (int) (altoCelda * escala);

        if (voltear){

            g.drawImage(hoja, esquinaX + anchoDestino, esquinaY, esquinaX, esquinaY + altoDestino, origen, 0, origen + anchoCelda, altoCelda, this);

        }else {

            g.drawImage(hoja,esquinaX, esquinaY, esquinaX + anchoDestino, esquinaY + altoDestino, origen, 0, origen + anchoCelda, altoCelda, this);

        }








    }





}
