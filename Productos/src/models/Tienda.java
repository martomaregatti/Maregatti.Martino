package models;

import exceptions.ProductoDuplicadoException;
import exceptions.StockInvalidoException;
import java.util.ArrayList;
import java.util.List;

public class Tienda {
    private List<Producto> productos = new ArrayList<>();

    public void agregarProducto(Producto p) throws ProductoDuplicadoException, StockInvalidoException {
        if (p.getStock() < 0) {
            throw new StockInvalidoException("El stock no puede ser negativo.");
        }
        if (productos.contains(p)) {
            throw new ProductoDuplicadoException("Ya existe un producto con el codigo: " + p.getCodigo());
        }
        productos.add(p);
    }

    public void eliminarProducto(Producto p) {
        productos.remove(p);
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public double calcularValorInventario() {
        double total = 0;
        for (Producto p : productos) {
            total += p.getValorTotal();
        }
        return total;
    }
}
