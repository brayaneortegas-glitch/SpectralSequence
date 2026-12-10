# SpectralSequence

## Integrantes

- Brayan Estiven Ortega Soto
- Jubey Alexis Lopez Castellanos
- Yahir Alfredo Hernandez Flores

## Introducción

SpectralSequence es un juego de plataformas y acción en 2D, desarrollado en Java. El jugador controla a Ian Cherki, un sobreviviente de la guerra contra la raza de los nekrix, que recorrerá un mundo lleno de obstáculos y luchará contra los enemigos Espectro hasta enfrentarse a Arghon, el emperador.

Su misión es devolver la luz y la esperanza al mundo. Para lograrlo, deberá vencer a Arghon y recoger el Éxodo que el emperador dejará tras su derrota.

## Cómo funciona el juego

- La partida comienza con tres vidas. Los puntos de control permiten reaparecer durante el recorrido; al quedarse sin vidas, la partida termina en derrota.
- Ian puede moverse, saltar y disparar. Al acumular siete impactos válidos puede activar un poder que duplica el daño de sus disparos durante cinco segundos.
- Los Espectro detectan al jugador por proximidad, lo persiguen y atacan cuando está cerca. Tras su primera muerte esperan al menos cinco segundos y buscan una posición disponible para renacer con un 40 % más de velocidad. La segunda muerte los elimina definitivamente. Esta lógica está implementada en [Espectro.java](src/principal/java/MVC/modelo/entidades/Espectro.java).
- El juego incluye pausa, música, efectos de sonido, historial y una clasificación con las tres mejores victorias, ordenadas por puntaje y, en caso de empate, por menor tiempo.
- Los resultados se guardan en `historial.csv`, en el directorio desde el que se ejecuta la aplicación.

## Organización del proyecto

El código sigue el patrón **Modelo–Vista–Controlador (MVC)**, que separa las reglas del juego, su presentación y la coordinación de las acciones:

| Carpeta | Responsabilidad |
| --- | --- |
| `src/principal/java/MVC/modelo` | Personajes, enemigos, proyectiles, escenario, colisiones y datos de las partidas. |
| `src/principal/java/MVC/vista` | Ventana principal, menús, formularios y dibujo del juego mediante Swing y AWT. |
| `src/principal/java/MVC/controlador` | Entrada del teclado y mando, ciclo de actualización, audio y coordinación de la partida. |
| `src/principal/recursos` | Imágenes, sonidos y otros recursos visuales. |
| `src/principal/java/MVC/pruebas/prueba` | Pruebas de distintos componentes del juego. |

El punto de entrada es `MVC.Principal`, que abre la ventana principal. Al comenzar una partida, `Juego` crea el controlador y el panel del juego. `CicloJuego` actualiza la lógica y solicita el redibujado; `ControladorJuego` coordina el movimiento, las colisiones, la puntuación y el final de la partida.

## Tecnologías y ejecución

El proyecto utiliza **Java 21** y **Maven**. La interfaz está construida con Swing/AWT; las dependencias declaradas en `pom.xml` son **JLayer** para audio MP3 y **Jamepad** para el soporte de mandos.

Para ejecutarlo desde IntelliJ IDEA:

1. Abrir el proyecto e importar su archivo `pom.xml` como proyecto Maven.
2. Configurar el SDK del proyecto en Java 21 y cargar las dependencias de Maven.
3. Habilitar el soporte del diseñador de interfaces Swing de IntelliJ para procesar los archivos `.form` de las vistas.
4. Ejecutar el método `main` de `src/principal/java/MVC/Principal.java`, usando la raíz del proyecto como directorio de trabajo.

Los formularios dependen del procesamiento de los archivos `.form`; el `pom.xml` actual no configura esa generación para una ejecución independiente de IntelliJ.

## Controles del teclado

| Acción | Tecla |
| --- | --- |
| Moverse a la izquierda | `A` o flecha izquierda |
| Moverse a la derecha | `D` o flecha derecha |
| Saltar | `W` o barra espaciadora |
| Disparar | `J` |
| Activar el poder cargado | `K` |
| Pausar o continuar | `Esc` |

## Documentación del código

Para generar la referencia de las clases del juego y sus pruebas, ejecuta estos comandos desde la raíz del proyecto con Java 21 y Maven.

```sh
mvn test-compile dependency:build-classpath -Dmdep.outputFile=target/dependencias.txt
find src -name '*.java' > target/fuentes-javadoc.txt
javadoc -quiet -private -Werror -encoding UTF-8 \
  -classpath "target/classes:$(cat target/dependencias.txt)" \
  -d target/javadoc @target/fuentes-javadoc.txt
```

Abre `target/javadoc/index.html` en el navegador. Busca una clase por nombre o entra a su paquete para consultar sus atributos, métodos y parámetros.
