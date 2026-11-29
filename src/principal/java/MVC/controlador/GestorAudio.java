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

public class GestorAudio implements AutoCloseable {
    
    private final ExecutorService tareas = Executors.newSingleThreadExecutor(tarea -> {
        Thread hilo = new Thread(tarea, "audio");
        hilo.setDaemon(true);
        return hilo;
    });
    private final Map<String, Clip> clips = new HashMap<>();
    private final Set<String> fallidos = new HashSet<>();
    private String musicaActual;
    private boolean pausada;

    private synchronized void ejecutar(Runnable tarea) {
        if (tareas.isShutdown()) return;
        tareas.execute(tarea);
    }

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

    public void detenerTodo() {
        ejecutar(() -> {
            for (Clip clip : clips.values()) {
                clip.stop();
            }
            musicaActual = null;
            pausada = false;
        });
    }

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
