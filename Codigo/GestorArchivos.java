import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.function.Consumer;

public class GestorArchivos {

    private final LimpiadorNombre limpiador;
    private final Consumer<String> salida;

    public GestorArchivos(LimpiadorNombre limpiador) {
        this(limpiador, System.out::println);
    }

    public GestorArchivos(
            LimpiadorNombre limpiador,
            Consumer<String> salida) {

        this.limpiador = limpiador;
        this.salida = salida;
    }

    private void informar(String mensaje) {
        salida.accept(mensaje);
    }

    public void procesarCarpeta(File carpeta) {

        if (carpeta == null || !carpeta.isDirectory()) {
            informar("La carpeta seleccionada no es válida.");
            return;
        }

        File[] archivos = carpeta.listFiles();

        if (archivos == null || archivos.length == 0) {
            informar("La carpeta está vacía.");
            return;
        }

        int procesados = 0;

        informar("Comenzando el procesamiento...");
        informar("--------------------------------");

        for (File archivo : archivos) {

            if (!archivo.isFile()) {
                continue;
            }

            String nombre = archivo.getName().toLowerCase();

            if (nombre.endsWith(".mp3")) {

                if (renombrarMp3(archivo)) {
                    procesados++;
                }

            } else if (
                nombre.endsWith(".m4a")
                || nombre.endsWith(".wav")
                || nombre.endsWith(".flac")
                || nombre.endsWith(".ogg")
            ) {

                if (convertirMp3(archivo)) {
                    procesados++;
                }

            } else {
                informar("Formato no compatible: " + archivo.getName());
            }
        }

        informar("--------------------------------");
        informar("Proceso terminado.");
        informar("Archivos procesados correctamente: " + procesados);
    }

    private boolean renombrarMp3(File origen) {

        String nombreLimpio =
            limpiador.limpiarNombre(origen.getName());

        File destino = new File(
            origen.getParentFile(),
            nombreLimpio
        );

        if (origen.equals(destino)) {
            informar("Nombre correcto: " + origen.getName());
            return false;
        }

        if (destino.exists()) {
            informar("Ya existe el archivo: " + destino.getName());
            return false;
        }

        try {
            Files.move(origen.toPath(), destino.toPath());

            informar(
                "Renombrado: "
                + origen.getName()
                + " -> "
                + destino.getName()
            );

            return true;

        } catch (IOException e) {

            informar("Error al renombrar: " + e.getMessage());
            return false;
        }
    }

    private boolean convertirMp3(File origen) {

        String nombreSinExtension =
            origen.getName().replaceFirst("\\.[^.]+$", "");

        String nombreLimpio =
            limpiador.limpiarNombre(nombreSinExtension);

        File destino = new File(
            origen.getParentFile(),
            nombreLimpio + ".mp3"
        );

        if (destino.exists()) {
            informar("Ya existe el archivo: " + destino.getName());
            return false;
        }

        informar("Convirtiendo: " + origen.getName());

        boolean convertido = ejecutarFfmpeg(origen, destino);

        if (convertido) {

            informar("Conversión correcta: " + destino.getName());

            return true;

        } else {

            informar("No se pudo convertir: " + origen.getName());

            return false;
        }
    }

    private boolean ejecutarFfmpeg(File origen, File destinoMp3) {

        ProcessBuilder pb = new ProcessBuilder(
            "ffmpeg",
            "-nostdin",
            "-i", origen.getAbsolutePath(),
            "-codec:a", "libmp3lame",
            "-q:a", "2",
            "-n",
            destinoMp3.getAbsolutePath()
        );

        pb.redirectErrorStream(true);

        try {

            Process proceso = pb.start();

            try (BufferedReader lector = new BufferedReader(
                    new InputStreamReader(proceso.getInputStream()))) {

                String linea;

                while ((linea = lector.readLine()) != null) {

                    if (!linea.trim().isEmpty()) {
                        informar(linea);
                    }
                }
            }

            int codigoSalida = proceso.waitFor();

            return codigoSalida == 0 && destinoMp3.exists();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            informar("Conversión interrumpida.");

            return false;

        } catch (IOException e) {

            informar("Error al ejecutar FFmpeg: " + e.getMessage());

            return false;
        }
    }
}