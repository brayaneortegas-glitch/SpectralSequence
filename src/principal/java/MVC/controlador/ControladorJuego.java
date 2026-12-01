package MVC.controlador;

import MVC.modelo.entidades.Arghon;
import MVC.modelo.entidades.Enemigo;
import MVC.modelo.entidades.Jugador;
import MVC.modelo.entidades.Proyectil;
import MVC.modelo.entidades.Espectro;
import MVC.modelo.mundo.GestorColisiones;
import MVC.modelo.mundo.Impacto;
import MVC.modelo.mundo.Nivel;
import MVC.modelo.objetos.ObjetoRecogible;
import MVC.modelo.partida.GestorPartidas;
import MVC.modelo.partida.Partida;
import MVC.modelo.partida.RegistroPartida;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ControladorJuego {
    private final Partida partida;
    private final GestorPartidas gestor;
    private RegistroPartida resultadoGuardado;
    private final Nivel nivel = new Nivel();
    private final GestorColisiones colisiones = new GestorColisiones();
    private double fraccionSegundo;
    private int direccion;
    private GestorAudio audio;
    private boolean musicaArghon;
    private final ConcurrentLinkedQueue<Runnable> ordenes = new ConcurrentLinkedQueue<>();
    private final Map<String, Integer> recompensasFinales = new LinkedHashMap<>();

    public void establecerAudio(GestorAudio audio) {
        if (audio != null) this.audio = audio;
    }

    private void actualizarMusica() {
        if (audio == null) return;
        Arghon jefe = nivel.obtenerArghon();
        boolean combate = jefe != null && jefe.estaEnCombate() && !jefe.estaDerrotado()
                && !partida.estaTerminada();
        if (combate) {
            audio.musica("arghon.mp3");
        } else if (partida.estaTerminada()) {
            audio.musica(null);
        } else {
            audio.musica("partida.mp3");
        }
    }

    public ControladorJuego(Partida partida, GestorPartidas gestor) {
        this.partida = partida;
        this.gestor = gestor;
    }

    public void iniciar() throws IOException {
        gestor.cargar();
        nivel.cargar();
    }

    public Nivel obtenerNivel() {
        return nivel;
    }

    public Partida obtenerPartida() {
        return partida;
    }

    public void mover(int direccion) {
        this.direccion = direccion;
    }

    public void alternarPausa() {
        if (!partida.estaTerminada()) {
            partida.establecerPausada(!partida.estaPausada());
            if (audio != null) audio.pausar(partida.estaPausada());
        }
    }

    public void saltar() {
        if (!partida.estaPausada() && !partida.estaTerminada()) nivel.obtenerJugador().saltar();
    }

    public void disparar() {
        if (!partida.estaPausada() && !partida.estaTerminada()) {
            Proyectil bala = nivel.obtenerJugador().disparar();
            if (bala != null) {
                nivel.agregarProyectil(bala);
                if (audio != null) audio.efecto("disparo.mp3");
            }
        }
    }

    public void activarPoder() {
        if (!partida.estaPausada() && !partida.estaTerminada()) nivel.obtenerJugador().activarPoder();
    }

    public void enviarOrden(Runnable orden) {
        ordenes.add(orden);
    }

    public void actualizar(double segundosTranscurridos) throws IOException {
        boolean estabaPausada = partida.estaPausada();
        Runnable orden;
        while ((orden = ordenes.poll()) != null) {
            orden.run();
        }
        if (estabaPausada) return;
        if (segundosTranscurridos <= 0 || !Double.isFinite(segundosTranscurridos) || partida.estaPausada() || partida.estaTerminada()) return;
        fraccionSegundo += segundosTranscurridos;
        while (fraccionSegundo >= 1) {
            partida.contarSegundo();
            fraccionSegundo--;
        }
        while (segundosTranscurridos > 0 && !partida.estaTerminada()) {
            double paso = Math.min(segundosTranscurridos, 0.02);
            actualizarNivel(paso);
            segundosTranscurridos -= paso;
        }
    }

    private void actualizarNivel(double paso) throws IOException {
        Jugador jugador = nivel.obtenerJugador();
        int saludAnterior = jugador.obtenerSalud();
        List<Espectro> pendientes = new ArrayList<>();
        for (Enemigo enemigo : nivel.obtenerEnemigos()) {
            if (enemigo instanceof Espectro espectro && espectro.obtenerEstado() == Espectro.Estado.PENDIENTE) {
                pendientes.add(espectro);
            }
        }
        jugador.mover(direccion, paso);
        jugador.ajustarHorizontal(Math.max(0, Math.min(jugador.obtenerX(), nivel.obtenerAncho() - jugador.obtenerAncho())));
        Arghon jefe = nivel.obtenerArghon();
        if (jefe != null && nivel.jugadorEstaEnArenaArghon()) jefe.iniciarCombate();
        nivel.actualizar(paso);
        for (Espectro espectro : pendientes) {
            if (audio != null && espectro.obtenerEstado() == Espectro.Estado.RENACIDO) audio.efecto("gritoEspectro.mp3");
        }
        colisiones.validarMundo(nivel);
        for (Impacto impacto : colisiones.detectarImpactos(nivel)) {
            Proyectil bala = impacto.obtenerProyectil();
            if (bala.impactar(impacto.obtenerObjetivo()) && bala.obtenerOrigen() == Proyectil.Origen.JUGADOR) {
                jugador.registrarImpactoValido();
                if (impacto.obtenerObjetivo() instanceof Arghon arghon && arghon.estaDerrotado()) {
                    agregarRecompensaFinal("arghon", 1000);
                }
                if (impacto.obtenerObjetivo() instanceof Espectro enemigo && !enemigo.estaVivo()) {
                    partida.agregarPuntos("spectrum-" + enemigo.obtenerIdentificador() + "-" + enemigo.obtenerEstado(), 100);
                }
            }
        }
        nivel.eliminarProyectilesInactivos();
        if (colisiones.tocaPinchos(nivel)) jugador.morirPorPinchos();
        if (audio != null && jugador.obtenerSalud() < saludAnterior) audio.efecto("daño_ian.mp3");
        if (jugador.estaMuerto()) {
            partida.registrarMuerte();
            if (partida.hayReaparicionPendiente()) {
                nivel.reiniciarPuntoControl(partida.obtenerPuntoControlActual());
                partida.confirmarReaparicion();
                actualizarMusica();
            } else {
                if (audio != null) audio.efecto("derrota.mp3");
                actualizarMusica();
                finalizarPartida();
            }
            return;
        }
        actualizarMusica();
        partida.activarPuntoControl(colisiones.detectarPuntoControl(nivel));
        for (ObjetoRecogible objeto : colisiones.detectarObjetos(nivel)) {
            if (objeto.obtenerTipo() == ObjetoRecogible.Tipo.VIDA && partida.recuperarVida()) {
                objeto.marcarRecogido();
            } else if (nivel.recogerExodo(objeto)) {
                objeto.marcarRecogido();
                for (var premio : recompensasFinales.entrySet()) {
                    partida.agregarPuntos(premio.getKey(), premio.getValue());
                }
                partida.registrarVictoria();
                actualizarMusica();
                finalizarPartida();
                return;
            }
        }
    }

    public void agregarRecompensaFinal(String evento, int puntos) {
        if (evento != null && !evento.isBlank() && puntos > 0) {
            recompensasFinales.putIfAbsent(evento, puntos);
        }
    }

    public RegistroPartida finalizarPartida() throws IOException {
        if (resultadoGuardado == null) {
            RegistroPartida resultado = partida.crearRegistro();
            gestor.guardar(resultado);
            resultadoGuardado = resultado;
        }
        return resultadoGuardado;
    }

    public List<RegistroPartida> obtenerTresMejores() throws IOException {
        gestor.cargar();
        return gestor.obtenerTresMejores();
    }
}
