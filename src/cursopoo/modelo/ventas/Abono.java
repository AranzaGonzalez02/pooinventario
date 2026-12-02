// Abono: Realizado por Cardona Gonzalez
package cursopoo.modelo.ventas;

import java.util.Date;

public class Abono {
    private int idAbono;
    private int idVenta;
    private Date fecha;
    private float monto;

    public Abono (){}
    public Abono(int idAbono, int idVenta, Date fecha, float monto){
        setIdAbono(idAbono);
        setIdVenta(idVenta);
        setFecha(fecha);
        setMonto(monto);
    }
     public Abono(int idVenta, Date fecha, float monto){
        setIdVenta(idVenta);
        setFecha(fecha);
        setMonto(monto);
    }
    public void setIdAbono (int idAbono){
        this.idAbono=idAbono;
    }
    public int getIdAbono(){
        return idAbono;
    }
      public void setIdVenta (int idVenta){
        this.idVenta=idVenta;
    }
    public int getIdVenta(){
        return idVenta;
    }
    public void setFecha(Date fecha){
        if(fecha == null )
            throw new IllegalArgumentException("No se acepta la fecha en blanco o nula");
        this.fecha = fecha;
    }
    public Date getFecha(){
        return fecha;
    }
    public void setMonto(float monto){
        if (monto < 0)
            throw new IllegalArgumentException("No se aceptan montos menores a cero");
        this.monto= monto;
    }

   
   
}

