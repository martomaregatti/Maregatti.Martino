package utils;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import models.Proveedor;

public class ServicioJSON {

    public List<Proveedor> cargarProveedores(String archivo) {
        List<Proveedor> lista = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            StringBuilder sb = new StringBuilder();
            String linea;
            while ((linea = br.readLine()) != null) {
                sb.append(linea.trim());
            }
            String contenido = sb.toString();
            // sacamos los corchetes del array
            contenido = contenido.replaceAll("^\\[|\\]$", "").trim();

            // separamos cada objeto {}
            String[] objetos = contenido.split("\\},\\s*\\{");

            for (String obj : objetos) {
                obj = obj.replaceAll("[\\{\\}]", "").trim();
                Proveedor p = parsearProveedor(obj);
                if (p != null) lista.add(p);
            }

        } catch (IOException e) {
            System.out.println("Error leyendo proveedores: " + e.getMessage());
        }
        return lista;
    }

    private Proveedor parsearProveedor(String bloque) {
        try {
            Proveedor p = new Proveedor();
            String[] campos = bloque.split(",(?=\\s*\")");
            for (String campo : campos) {
                String[] partes = campo.split(":", 2);
                if (partes.length < 2) continue;
                String clave = partes[0].replaceAll("\"", "").trim();
                String valor = partes[1].replaceAll("\"", "").trim();
                switch (clave) {
                    case "id" -> p.setId(Integer.parseInt(valor));
                    case "razonSocial" -> p.setRazonSocial(valor);
                    case "telefono" -> p.setTelefono(valor);
                    case "email" -> p.setEmail(valor);
                    case "ciudad" -> p.setCiudad(valor);
                }
            }
            return p;
        } catch (Exception e) {
            System.out.println("Error parseando proveedor: " + e.getMessage());
            return null;
        }
    }
}
