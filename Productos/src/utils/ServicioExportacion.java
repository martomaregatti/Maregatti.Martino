package utils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import models.Producto;

public class ServicioExportacion {

    public void exportarProductosPremium(String archivo, List<Producto> productos) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo))) {
            bw.write("=== Productos con precio superior a $500.000 ===");
            bw.newLine();
            bw.newLine();
            for (Producto p : productos) {
                if (p.getPrecio() > 500000) {
                    bw.write(p.toString());
                    bw.newLine();
                }
            }
        }
    }

    public String leerArchivo(String archivo) {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                sb.append(linea).append("\n");
            }
        } catch (IOException e) {
            return "No se pudo leer el archivo: " + e.getMessage();
        }
        return sb.toString();
    }
}
