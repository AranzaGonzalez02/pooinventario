//DetalleVenta: Realizado por Cardona Gonzalez

package cursopoo.modelo.ventas;

import cursopoo.modelo.productos.Producto;

public class DetalleVenta {
    private int idVenta;
    private Producto producto;
    private int cantidad;
    private float precioC;
    private float precioV;

    public DetalleVenta(Producto producto, int cantidad){
        setProducto(producto);
        setCantidad(cantidad);
        setPrecioC(precioC);
        setPrecioV(precioV);
    }
    public void setProducto(Producto producto){
        if(producto == null )
            throw new IllegalArgumentException ("Datos nulos");
        this.producto = producto;
    }
    public Producto getProducto(){
        return producto;
    }
     public void setCantidad(int cantidad){
        if(cantidad < 0 )
            throw new IllegalArgumentException ("No se aceptan cantidades negativas");
        this.cantidad = cantidad;
    }
    public int getCantidad(){
        return cantidad;
    }  
    public void setPrecioC(float precioC){
        if(precioC < 0 )
            throw new IllegalArgumentException ("No se aceptan precios negativos");
        this.precioC=precioC;
    }
    public float getPrecioC(){
        return precioC;
    }
     public void setPrecioV(float precioV){
        if(precioV < 0 )
            throw new IllegalArgumentException ("No se aceptan precios negativos");
        this.precioV=precioV;
    }
    public float getPrecioV(){
        return precioV;
    }
    public float getImporte(){
        return (cantidad * precioV);
    }
    public float getGanancia() {
        return (cantidad * (precioV - precioC));
    }


}
