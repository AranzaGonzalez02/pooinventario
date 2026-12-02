//Venta: Realizado por Cardona Gonzalez

package cursopoo.modelo.ventas;

import java.util.ArrayList;
import java.util.Date;

import cursopoo.modelo.clientes.Cliente;

public class Venta {
    public static final String CONTADO = "CONTADO";
    public static final String CREDITO = "CREDITO";

    private int idVenta;
    private Cliente cliente;
    private Date fecha;
    private float total;
    private String tipoPago = CONTADO;
    private float pagado;
    private float saldo;
    private ArrayList<DetalleVenta> detalles;

    public Venta(){
        detalles = new ArrayList<>();
    }

    public Venta(Cliente cliente, Date fecha, String tipoPago){
        this();
        setCliente(cliente);
        setFecha(fecha);
        setTipoPago(tipoPago);
    }

    public Venta(int idVenta, Cliente cliente, Date fecha, String tipoPago,
            float pagado, ArrayList<DetalleVenta> detalles){
        this(cliente, fecha, tipoPago);
        setIdVenta(idVenta);
        setDetalles(detalles);
        setPagado(pagado);
    }

    public void setIdVenta(int idVenta){
        this.idVenta = idVenta;
    }

    public int getIdVenta(){
        return idVenta;
    }

    public void setCliente(Cliente cliente){
        if(cliente == null)
            throw new IllegalArgumentException("No se acepta un cliente nulo");
        this.cliente = cliente;
    }

    public Cliente getCliente(){
        return cliente;
    }

    public void setFecha(Date fecha){
        if(fecha == null)
            throw new IllegalArgumentException("No se acepta una fecha nula");
        this.fecha = fecha;
    }

    public Date getFecha(){
        return fecha;
    }

    public float getTotal(){
        return total;
    }

    public void setTipoPago(String tipoPago){
        if(!CONTADO.equals(tipoPago) && !CREDITO.equals(tipoPago))
            throw new IllegalArgumentException("El tipo de pago debe ser contado o credito");
        this.tipoPago = tipoPago;
    }

    public String getTipoPago(){
        return tipoPago;
    }

    public void setPagado(float pagado){
        if(pagado < 0 || pagado > total)
            throw new IllegalArgumentException("El monto pagado debe estar entre cero y el total");
        this.pagado = pagado;
        this.saldo = total - pagado;
    }

    public float getPagado(){
        return pagado;
    }

    public float getSaldo(){
        return saldo;
    }

    public void setDetalles(ArrayList<DetalleVenta> detalles){
        if(detalles == null)
            throw new IllegalArgumentException("La lista de detalles no puede ser nula");

        float nuevoTotal = sumarImportes(detalles);
        if(nuevoTotal < pagado)
            throw new IllegalArgumentException("El total no puede ser menor que el monto pagado");

        this.detalles = new ArrayList<>(detalles);
        calcularTotal();
    }

    public ArrayList<DetalleVenta> getDetalles(){
        return new ArrayList<>(detalles);
    }

    public void agregarDetalle(DetalleVenta detalle){
        if(detalle == null)
            throw new IllegalArgumentException("No se acepta un detalle nulo");
        detalles.add(detalle);
        calcularTotal();
    }

    public void quitarDetalle(int indice){
        if(indice < 0 || indice >= detalles.size())
            throw new IndexOutOfBoundsException("No existe un detalle en ese indice");

        ArrayList<DetalleVenta> nuevosDetalles = new ArrayList<>(detalles);
        nuevosDetalles.remove(indice);
        if(sumarImportes(nuevosDetalles) < pagado)
            throw new IllegalStateException("No se puede quitar el detalle porque el total sería menor que lo pagado");

        detalles.remove(indice);
        calcularTotal();
    }

    public float calcularTotal(){
        float nuevoTotal = sumarImportes(detalles);
        if(nuevoTotal < pagado)
            throw new IllegalStateException("El total no puede ser menor que el monto pagado");
        total = nuevoTotal;
        saldo = total - pagado;
        return total;
    }

    public float getGananciaTotal(){
        float gananciaTotal = 0;
        for(DetalleVenta detalle : detalles)
            gananciaTotal += detalle.getGanancia();
        return gananciaTotal;
    }

    public boolean estaLiquidada(){
        return saldo == 0;
    }

    private float sumarImportes(ArrayList<DetalleVenta> detalles){
        float suma = 0;
        for(DetalleVenta detalle : detalles){
            if(detalle == null)
                throw new IllegalArgumentException("La lista no puede contener detalles nulos");
            suma += detalle.getImporte();
        }
        return suma;
    }
}
