package modelo;

/**
 * Una línea de una compra: producto, unidades y costo unitario.
 */
public class DetalleCompra {

    private int idProducto;
    private int cantidad;
    private double costo;

    public DetalleCompra() {
    }

    public DetalleCompra(int idProducto, int cantidad, double costo) {
        this.idProducto = idProducto;
        this.cantidad = cantidad;
        this.costo = costo;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double getCosto() {
        return costo;
    }

    public void setCosto(double costo) {
        this.costo = costo;
    }
}
