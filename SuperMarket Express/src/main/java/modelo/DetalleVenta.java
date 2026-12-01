package modelo;

/**
 * Una línea de una venta: qué producto y cuántas unidades.
 * El precio lo toma la base de datos del producto al registrar la venta.
 */
public class DetalleVenta {

    private int idProducto;
    private int cantidad;

    public DetalleVenta() {
    }

    public DetalleVenta(int idProducto, int cantidad) {
        this.idProducto = idProducto;
        this.cantidad = cantidad;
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
}
