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

public class PanelJuego extends JPanel {
    private final ControladorJuego controlador;
    private final CicloJuego ciclo;
    private final ControladorMando mando;
    private final VentanaPrincipal ventana;
    private final Image cielo = imagen("nivel/fondo/Fondo_capa_cielo.png");
    private final Image catedral = imagen("nivel/fondo/Fondo_capa_catedral.png");
    private final Image ruinas = imagen("nivel/fondo/Fondo_capa_ruinas.png");
    private final Image plataformas = imagen("nivel/Nivel_plataformas.png");
    private final Image ian = imagen("animaciones/ian-juego/Ian_caminar.png");
    private final Image poder = imagen("animaciones/ian-juego/Ian_caminar_poder.png");
    private final Image espectro = imagen("animaciones/espectro/Espectro_reposo.png");
    private final Image jefe = imagen("animaciones/arghon-juego/Arghon_reposo.png");
    private final Image vida = imagen("objetos/Vida_extra.png");
    private final Image exodo = imagen("objetos/Nexo.png");
    private final Image lluvia = imagen("proyectiles/Arghon_proyectil_juego.png");
    private final Image espectroRenacido = imagen("animaciones/espectro/Espectro_reposo_renacido.png");
    private final Image jefeFuria = imagen("animaciones/arghon-juego/Arghon_reposo_furia.png");
    private final Image ianReposo = imagen("animaciones/ian-juego/Ian_reposo.png");
    private final Image poderReposo = imagen("animaciones/ian-juego/Ian_reposo_poder.png");
    private double ianXAnterior;
    private final  Image ianSalto = imagen("animaciones/ian-juego/Ian_salto.png");
    private final Image poderSalto = imagen("animaciones/ian-juego/Ian_salto_poder.png");
    private double ianYAnterior;
    private final Image ianDisparar = imagen("animaciones/ian-juego/Ian_disparar.png");
    private final Image poderDisparar = imagen("animaciones/ian-juego/Ian_disparar_poder.png");
    private final Image ianDano = imagen("animaciones/ian-juego/Ian_dano.png");
    private final Image poderDano = imagen("animaciones/ian-juego/Ian_dano_poder.png");
    private final Image nube1 = imagen("nivel/fondo/Nube_1.png");
    private final Image nube2 = imagen("nivel/fondo/Nube_2.png");
    private final Image nube3 = imagen("nivel/fondo/Nube_3.png");
    private final Image ceniza = imagen("nivel/fondo/Ceniza_brasas.png");
    private final Image neblina = imagen("nivel/fondo/Neblina.png");
    private final Image espectroAtaque = imagen("animaciones/espectro/Espectro_ataque.png");
    private final Image espectroAtaqueRenacido = imagen("animaciones/espectro/Espectro_ataque_renacido.png");
    private final Image espectroDano = imagen("animaciones/espectro/Espectro_dano.png");
    private final Image espectroDanoRenacido = imagen("animaciones/espectro/Espectro_dano_renacido.png");
    private final Indicadores indicadores = new Indicadores();
    private int camaraX;
    private int cuadro;
    private PanelPausa pausa;


    public PanelJuego(ControladorJuego controlador, VentanaPrincipal ventana) {
        this.controlador = controlador;
        this.ventana = ventana;
        setPreferredSize(new Dimension(800, 600));
        setFocusable(true);
        ControladorEntrada entrada = new ControladorEntrada(controlador);
        addKeyListener(entrada);
        mando = new ControladorMando(controlador, entrada, this);
        addFocusListener(new FocusAdapter() {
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
        pausa.getBotonContinuar().addActionListener(e -> {

            controlador.enviarOrden(controlador::alternarPausa);
            requestFocusInWindow();


        });
    }

    public void mostrarFinPartida() throws IOException {
        ventana.mostrarFinPartida(controlador);
    }

    private Image imagen(String ruta) {
        return new ImageIcon(getClass().getResource("/imagenes/" + ruta)).getImage();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        ciclo.iniciar();
        mando.iniciar();
    }

    @Override
    public void removeNotify() {
        mando.detener();
        ciclo.detener();
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        synchronized (controlador.getNivel()) {
            dibujarJuego(g, controlador.getNivel());
        }
    }

    private void dibujarJuego(Graphics g, Nivel nivel) {
        Jugador jugador = nivel.getJugador();
        Partida partida = controlador.getPartida();
        camaraX = Math.max(0, Math.min((int) jugador.getX() - 400, nivel.getAncho() - 800));
        dibujarCapa(g, cielo, 0.1);
        dibujarNube(g, nube1, 240, 52, 50, 12, 100);
        dibujarNube(g, nube2, 168, 40, 110, 8, 450);
        dibujarNube(g, nube3, 120, 28, 170, 5, 700);
        dibujarNube(g, neblina, 800, 144, 456, 6, 0);
        dibujarNube(g, neblina, 800,144, 456,6,800);
        dibujarCapa(g, catedral, 0.3);
        dibujarCapa(g, ruinas, 0.6);
        Graphics mundo = g.create();
        mundo.translate(-camaraX, 600 - nivel.getAlto());
        mundo.drawImage(plataformas, 0, 0, nivel.getAncho(), nivel.getAlto(), this);

        for (Trampa trampa : nivel.getTrampas()) rectangulo(mundo, trampa, Color.RED);
        for (PuntoControl punto : nivel.getPuntosControl()) {
            mundo.setColor(punto.getNumero() <= partida.getPuntoControlActual() ? Color.GREEN : Color.GRAY);
            mundo.drawRect((int) punto.getX(), (int) punto.getY(), punto.getAncho(), punto.getAlto());
        }
        if (!partida.estaPausada()) cuadro = (int) ((System.nanoTime() / 120_000_000L) % 120);
        for (ObjetoRecogible objeto : nivel.getObjetoRecogibles()) {
            if (objeto.estaDisponible()) {
                boolean esVida = objeto.getTipo() == ObjetoRecogible.Tipo.VIDA;
                dibujarFicha(mundo, objeto, esVida ? vida : exodo, esVida ? 22 : 24, cuadro, false);
            }
        }
        for (Enemigo enemigo : nivel.getEnemigos()) {
            if (enemigo.estaVivo()) {
                boolean esJefe = enemigo instanceof Arghon;
                //dibujarFicha(mundo, enemigo, esJefe ? jefe : espectro, esJefe ? 128 : 48, cuadro, false);

                if (esJefe){

                    Arghon arghon = (Arghon) enemigo;
                    Image hojajefe = jefe;

                    if (arghon.getFase() == Arghon.Fase.FURIA){

                        hojajefe = jefeFuria;
                    }

                    dibujarAnclado(mundo, enemigo, hojajefe,128,64, 116, 2, cuadro, false);

                }else {

                    Spectrum espectroActual = (Spectrum) enemigo;
                    Image hojaEspectro = espectro;
                    if (espectroActual.getEstado() == Spectrum.Estado.RENACIDO){

                        hojaEspectro = espectroRenacido;

                    }
                    boolean renacido = espectroActual.getEstado() == Spectrum.Estado.RENACIDO;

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

                    dibujarAnclado(mundo, enemigo, hojaEspectro, 48,24,46,2, cuadro, enemigo.getDireccion() > 0);

                }
            }
        }
        //for (Proyectil bala : nivel.getProyectiles()) rectangulo(mundo, bala,
               // bala.getOrigen() == Proyectil.Origen.JUGADOR ? Color.YELLOW : Color.ORANGE);
        //dibujarFicha(mundo, jugador, jugador.isPoderActivo() ? poder : ian, 80, cuadro, jugador.getDireccion() < 0);

        for (Proyectil bala : nivel.getProyectiles()){

            if (bala.getOrigen() == Proyectil.Origen.ENEMIGO){

                dibujarAnclado(mundo, bala, lluvia,24, 12, 45, 2.5, cuadro, false);

            }else {

                rectangulo(mundo,bala, Color.YELLOW);


            }



        }

        boolean seMueve = jugador.getX() != ianXAnterior;

        Image hojaIan = ianReposo;
        if (seMueve){

            hojaIan = ian;

        }
        if (jugador.isPoderActivo()){

            hojaIan = poderReposo;


        }
        if (jugador.isPoderActivo() && seMueve){

            hojaIan = poder;
        }

        boolean enAire = jugador.getY() != ianYAnterior;

        if (enAire){

            hojaIan = ianSalto;
        }
        if (enAire && jugador.isPoderActivo()){

            hojaIan = poderSalto;


        }

        if (jugador.estaDisparando()){

            hojaIan = ianDisparar;


        }

        if (jugador.estaDisparando() && jugador.isPoderActivo()){

            hojaIan = poderDisparar;

        }

        if (jugador.estaHerido()){

            hojaIan = ianDano;
        }

        if (jugador.estaHerido() && jugador.isPoderActivo()){

            hojaIan = poderDano;
        }

        dibujarAnclado(mundo, jugador, hojaIan, 80, 28, 62,1,  cuadro, jugador.getDireccion() < 0);
        ianXAnterior = jugador.getX();
        ianYAnterior = jugador.getY();

        mundo.dispose();
        dibujarCeniza(g);

        g.setColor(Color.BLACK);
        //g.fillRect(0, 0, getWidth(), 32);
        g.setColor(Color.WHITE);
        //g.drawString(partida.getNombreJugador() + "     Vidas: " + partida.getVidas() + "     Salud: " + jugador.getSalud()
       //         + "     Puntos: " + partida.getPuntaje() + "     Tiempo: " + partida.getSegundosJugados()
         //       + " s     Poder: " + jugador.getCargaPoder() + "/7", 14, 21);

        indicadores.dibujar(g,jugador.getSalud(), jugador.getCargaPoder(), partida.getVidas());
        indicadores.dibujarTexto(g, partida.getPuntaje(), partida.getSegundosJugados());

        for (Enemigo enemigo : nivel.getEnemigos()){

            if (enemigo instanceof Arghon){

                Arghon jefeActual = (Arghon) enemigo;
                if (jefeActual.estaEnCombate() && jefeActual.estaVivo()){

                    indicadores.dibujarBarraJefe(g, jefeActual.getSalud(), jefeActual.getSaludMaxima(), cuadro);

                }



            }



        }

        pausa.setVisible(partida.estaPausada());
    }

    private void dibujarCapa(Graphics g, Image imagen, double velocidad) {
        int x = -(int) (camaraX * velocidad) % 1600;
        g.drawImage(imagen, x, 0, 1600, 600, this);
        g.drawImage(imagen, x + 1600, 0, 1600, 600, this);
    }

    private void dibujarNube(Graphics g, Image nube,int ancho, int alto, int y, double velocidad, int inicio){

        double segundos = System.nanoTime() / 1_000_000_000.0;
        int recorrido = 800 + ancho;
        int x = (int) (inicio + segundos * velocidad - camaraX * 0.1) % recorrido;
        if (x < 0){

            x = x + recorrido;



        }

        g.drawImage(nube, x - ancho, y, ancho, alto, this);


    }

    private void dibujarCeniza(Graphics g){

        int numero = cuadro % 16;
        int origen = numero * 800;
        g.drawImage(ceniza, 0,0, 800, 600, origen, 0, origen + 800, 300, this);



    }

    private void rectangulo(Graphics g, Entidad entidad, Color color) {
        g.setColor(color);
        g.fillRect((int) entidad.getX(), (int) entidad.getY(), entidad.getAncho(), entidad.getAlto());
    }

    private void dibujarFicha(Graphics g, Entidad entidad, Image hoja, int anchoCelda, int cuadro, boolean voltear) {
        int origen = cuadro % (hoja.getWidth(this) / anchoCelda) * anchoCelda;
        int x = (int) entidad.getX();
        int y = (int) entidad.getY();
        int fin = x + entidad.getAncho();
        g.drawImage(hoja, voltear ? fin : x, y, voltear ? x : fin, y + entidad.getAlto(),
                origen, 0, origen + anchoCelda, hoja.getHeight(this), this);
    }

    private  void dibujarAnclado(Graphics g, Entidad entidad, Image hoja,int anchoCelda, int anclaX, int anclaY, double escala, int cuadro, boolean voltear){

        int pieX = (int) (entidad.getX() +  entidad.getAncho() / 2.0);
        int pieY = (int) (entidad.getY() +  entidad.getAlto());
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
