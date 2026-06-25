package models;

public class Electronico extends Producto implements SerializableCSV {
    private int garantiaMeses;

    public Electronico(String codigo, String marca, String modelo, double precio, int stock, Proveedor proveedor, int garantiaMeses) {
        super(codigo, marca, modelo, precio, stock, proveedor);
        this.garantiaMeses = garantiaMeses;
    }

    public Electronico() {}

    public int getGarantiaMeses() { return garantiaMeses; }
    public void setGarantiaMeses(int garantiaMeses) { this.garantiaMeses = garantiaMeses; }

    @Override
    public String toCSV() {
        return String.join(";",
                "Electronico",
                getCodigo(),
                getMarca(),
                getModelo(),
                String.valueOf(getPrecio()),
                String.valueOf(getStock()),
                String.valueOf(getProveedor().getId()),
                String.valueOf(garantiaMeses)
        );
    }

    @Override
    public Electronico fromCSV(String linea) {
        // la reconstruccion del proveedor se hace en el controller
        // aca devolvemos un electronico con id de proveedor temporal
        String[] p = linea.split(";");
        Proveedor prov = new Proveedor();
        prov.setId(Integer.parseInt(p[6]));
        return new Electronico(p[1], p[2], p[3],
                Double.parseDouble(p[4]),
                Integer.parseInt(p[5]),
                prov,
                Integer.parseInt(p[7]));
    }

    @Override
    public String toString() {
        return super.toString() + " | Garantia: " + garantiaMeses + " meses | Proveedor: " + getProveedor();
    }
}
