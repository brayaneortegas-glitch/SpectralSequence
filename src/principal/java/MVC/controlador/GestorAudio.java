package MVC.controlador;

import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.SampleBuffer;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Administra la música y los efectos MP3 guardados en el directorio de recursos {@code /sonidos/}.
 * Procesa las solicitudes en un único hilo auxiliar y reutiliza los clips cargados.
 * Implementa {@link AutoCloseable} para liberar los recursos de audio.
 *
 * @author Brayan Estiven Ortega Soto
 */
public class GestorAudio implements AutoCloseable {
    /** Prepara la cola de reproducción de la sesión. */
    public GestorAudio() {
    }

    
    /** Hilo auxiliar que reproduce los sonidos en el orden solicitado. */
    private final ExecutorService tareas = Executors.newSingleThreadExecutor(tarea -> {
        Thread hilo = new Thread(tarea, "audio");
        hilo.setDaemon(true);
        return hilo;
    });
    /** Sonidos decodificados que pueden volver a reproducirse. */
    private final Map<String, Clip> clips = new HashMap<>();
    /** Nombres de sonidos cuya carga falló durante la sesión. */
    private final Set<String> fallidos = new HashSet<>();
    /** Nombre de la pista elegida para la pantalla actual. */
    private String musicaActual;
    /** Indica si la actualización o reproducción está en pausa. */
    private boolean pausada;

    /**
     * Encola una tarea de audio si el gestor todavía acepta solicitudes.
     *
     * @param tarea operación que debe ejecutarse en el hilo de audio
     */
    private synchronized void ejecutar(Runnable tarea) {
        if (tareas.isShutdown()) return;
        tareas.execute(tarea);
    }

    /**
     * Solicita la reproducción de un efecto desde el inicio; lo ignora mientras el audio está pausado.
     * Reutilizar el mismo archivo reinicia su clip.
     *
     * @param archivo nombre del archivo MP3 dentro de {@code /sonidos/}; los valores nulos o en blanco se ignoran
     */
    public void efecto(String archivo) {
        if (archivo == null || archivo.isBlank()) return;
        ejecutar(() -> {
            if (pausada) return;
            Clip clip = cargar(archivo);
            if (clip == null) return;
            clip.stop();
            clip.setFramePosition(0);
            clip.start();
        });
    }

    /**
     * Solicita música en bucle y detiene la pista anterior si cambia el archivo.
     * Si la pista solicitada ya es la actual, conserva su reproducción.
     *
     * @param archivo nombre del archivo MP3 dentro de {@code /sonidos/}; {@code null} detiene la música y los nombres en blanco se ignoran
     */
    public void musica(String archivo) {
        if (archivo != null && archivo.isBlank()) return;
        ejecutar(() -> {
            if (Objects.equals(musicaActual, archivo)) return;
            Clip anterior = clips.get(musicaActual);
            if (anterior != null) anterior.stop();
            musicaActual = archivo;
            if (archivo == null) return;
            Clip clip = cargar(archivo);
            if (clip == null) return;
            clip.setFramePosition(0);
            if (!pausada) clip.loop(Clip.LOOP_CONTINUOUSLY);
        });
    }

    /**
     * Detiene todos los clips al pausar y reanuda únicamente la música al continuar.
     *
     * @param valor {@code true} para pausar; {@code false} para reanudar la música
     */
    public void pausar(boolean valor) {
        ejecutar(() -> {
            if (pausada == valor) return;
            pausada = valor;
            if (pausada) {
                for (Clip clip : clips.values()) {
                    clip.stop();
                }
                return;
            }
            Clip clip = clips.get(musicaActual);
            if (clip != null) clip.loop(Clip.LOOP_CONTINUOUSLY);
        });
    }

    /**
     * Detiene todos los clips, borra la selección de música y desactiva la pausa.
     */
    public void detenerTodo() {
        ejecutar(() -> {
            for (Clip clip : clips.values()) {
                clip.stop();
            }
            musicaActual = null;
            pausada = false;
        });
    }

    /**
     * Carga y decodifica un MP3 a PCM, o reutiliza su clip almacenado.
     * Registra los archivos fallidos para no volver a intentar cargarlos.
     *
     * @param archivo nombre del archivo MP3 dentro de {@code /sonidos/}
     * @return el clip preparado, o {@code null} si la carga falla o ya había fallado
     */
    private Clip cargar(String archivo) {
        if (clips.containsKey(archivo)) return clips.get(archivo);
        if (fallidos.contains(archivo)) return null;
        Clip clip = null;
        try (InputStream entrada = getClass().getResourceAsStream("/sonidos/" + archivo)) {
            if (entrada == null) throw new IllegalArgumentException("Recurso inexistente");
            Bitstream flujo = new Bitstream(entrada);
            Decoder decodificador = new Decoder();
            ByteArrayOutputStream pcm = new ByteArrayOutputStream();
            AudioFormat formato = null;
            Header cabecera;
            while ((cabecera = flujo.readFrame()) != null) {
                SampleBuffer muestras = (SampleBuffer) decodificador.decodeFrame(cabecera, flujo);
                if (formato == null) {
                    formato = new AudioFormat(muestras.getSampleFrequency(), 16,
                            muestras.getChannelCount(), true, false);
                }
                short[] datos = muestras.getBuffer();
                for (int i = 0; i < muestras.getBufferLength(); i++) {
                    pcm.write(datos[i] & 0xff);
                    pcm.write((datos[i] >> 8) & 0xff);
                }
                flujo.closeFrame();
            }
            if (formato == null) throw new IllegalArgumentException("MP3 vacío");
            byte[] datos = pcm.toByteArray();
            clip = AudioSystem.getClip();
            clip.open(formato, datos, 0, datos.length);
            clips.put(archivo, clip);
            return clip;
        } catch (Exception error) {
            if (clip != null) clip.close();
            fallidos.add(archivo);
            System.err.println("No se pudo reproducir " + archivo + ": " + error.getMessage());
            return null;
        }
    }

    /**
     * Encola el cierre de los clips y deja de aceptar tareas nuevas.
     * Las tareas ya enviadas terminan antes de liberar los clips; el método no espera su finalización.
     */
    @Override
    public synchronized void close() {
        if (tareas.isShutdown()) return;
        tareas.execute(() -> {
            for (Clip clip : clips.values()) {
                clip.close();
            }
            clips.clear();
        });
        tareas.shutdown();
    }
}
