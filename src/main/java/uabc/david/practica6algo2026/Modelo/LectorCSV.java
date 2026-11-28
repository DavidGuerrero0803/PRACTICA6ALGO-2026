package uabc.david.practica6algo2026.Modelo;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;

/**
 * Lee el archivo datos_musica.csv desde la carpeta resources y lo convierte en objetos Cancion.
 */
public class LectorCSV {
    private final String rutaRecurso;
    private final ArrayList<String> encabezados = new ArrayList<>();

    public LectorCSV(String rutaRecurso) {
        this.rutaRecurso = rutaRecurso;
    }

    /**
     * Nombres de las columnas (primera fila del archivo) de la última lectura.
     */
    public ArrayList<String> getEncabezados() {
        return new ArrayList<>(encabezados);
    }

    /**
     * Lee el archivo y devuelve las canciones en el orden original del dataset.
     */
    public ArrayList<Cancion> leer() throws IOException {
        ArrayList<Cancion> canciones = new ArrayList<>();
        encabezados.clear();

        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(abrirArchivo(), StandardCharsets.UTF_8))) {

            // La primera fila contiene los nombres de las columnas.
            String registro = leerRegistro(lector);
            if (registro == null) {
                throw new IOException("El archivo " + rutaRecurso + " está vacío");
            }
            for (String nombre : separarCampos(quitarMarcaBOM(registro))) {
                encabezados.add(nombre.trim());
            }

            // Cada fila siguiente es una canción (las líneas en blanco se ignoran).
            registro = leerRegistro(lector);
            while (registro != null) {
                if (!registro.trim().isEmpty()) {
                    canciones.add(new Cancion(separarCampos(registro)));
                }
                registro = leerRegistro(lector);
            }
        }
        return canciones;
    }

    /**
     * Lee un registro completo. Normalmente es una sola línea, pero si las comillas quedan
     * abiertas se van uniendo las líneas siguientes (con su salto de línea) hasta cerrarlas.
     * @return el registro, o null si ya no quedan líneas.
     */
    private String leerRegistro(BufferedReader lector) throws IOException {
        String linea = lector.readLine();
        if (linea == null) {
            return null;
        }
        StringBuilder registro = new StringBuilder(linea);
        while (tieneComillasAbiertas(registro)) {
            String siguienteLinea = lector.readLine();
            if (siguienteLinea == null) {
                break; // archivo mal formado: se devuelve lo que se tiene
            }
            registro.append('\n').append(siguienteLinea);
        }
        return registro.toString();
    }

    /**
     * Las comillas quedan abiertas si hay una cantidad impar de ellas.
     * Una comilla escapada ("") suma dos, así que no altera el resultado.
     */
    private boolean tieneComillasAbiertas(StringBuilder texto) {
        int comillas = 0;
        for (int i = 0; i < texto.length(); i++) {
            if (texto.charAt(i) == '"') {
                comillas++;
            }
        }
        return comillas % 2 != 0;
    }

    /**
     * Separa un registro en campos.
     */
    private ArrayList<String> separarCampos(String registro) {
        ArrayList<String> campos = new ArrayList<>();
        StringBuilder campoActual = new StringBuilder();
        boolean dentroDeComillas = false;

        int i = 0;
        while (i < registro.length()) {
            char caracter = registro.charAt(i);
            boolean siguienteEsComilla = i + 1 < registro.length() && registro.charAt(i + 1) == '"';

            if (caracter == '"' && dentroDeComillas && siguienteEsComilla) {
                campoActual.append('"'); // comilla escapada
                i++;                     // se salta la segunda comilla
            } else if (caracter == '"') {
                dentroDeComillas = !dentroDeComillas; // abre o cierra el campo entre comillas
            } else if (caracter == ',' && !dentroDeComillas) {
                campos.add(campoActual.toString()); // termina un campo
                campoActual.setLength(0);
            } else {
                campoActual.append(caracter);
            }
            i++;
        }
        campos.add(campoActual.toString()); // el último campo no termina en coma
        return campos;
    }

    /**
     * Descarta la marca invisible BOM al inicio de un archivo UTF-8.
     */
    private String quitarMarcaBOM(String texto) {
        if (!texto.isEmpty() && texto.charAt(0) == '﻿') {
            return texto.substring(1);
        }
        return texto;
    }

    /**
     * Abre el CSV desde resources como respaldo lo busca en
     * src/main/resources o en la carpeta actual.
     */
    private InputStream abrirArchivo() throws IOException {
        InputStream entrada = getClass().getResourceAsStream(rutaRecurso);
        if (entrada != null) {
            return entrada;
        }
        String nombre = rutaRecurso.startsWith("/") ? rutaRecurso.substring(1) : rutaRecurso;
        Path[] alternativas = {Paths.get("src", "main", "resources", nombre), Paths.get(nombre)};
        for (Path ruta : alternativas) {
            if (Files.exists(ruta)) {
                return Files.newInputStream(ruta);
            }
        }
        throw new FileNotFoundException("No se encontró " + nombre
                + ". Colócalo en src/main/resources para que quede en el classpath.");
    }
}
