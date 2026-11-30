//Cliente:  Realizado por Cardona Gonzalez
package cursopoo.modelo.clientes;

public class Cliente {
    private int idCte;
    private String nombre;
    private String direccion;
    private boolean activo;

    //  Sobre carga de constructores para crear objetos Cliente, 

    public Cliente(){} //permite creal el objeto  llenarlo despues usando setters

    //se usa cuando ya tenemos todos los datos, en este caso los que se leeran de la base de datos
    public Cliente(int idCte, String nombre, String direccion, boolean activo){
        setIdCte(idCte);
        setNombre(nombre);
        setDireccion(direccion);
        setActivo(activo);

    }
    // cuando creamos un nuevo registro ya que la base de datos le genera un id
    public Cliente(String nombre, String direccion, boolean activo){
        setNombre(nombre);
        setDireccion(direccion);
        setActivo(activo);
    }
    public void setIdCte(int idCte){
            this.idCte = idCte;
    }
    public int getIdCte(){
        return idCte;
    }
    public void setNombre(String nombre){
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("No se aceptan nombres en blanco o nulos");
        
        this.nombre = nombre;
    }
    public String getNombre(){
        return nombre;
    }
    public void setDireccion(String direccion){
        if (direccion == null && direccion.isBlank())
            throw new IllegalArgumentException("La direccion no puede estar en blanco o nula");

        this.direccion=direccion;
    }
    public String getDireccion(){
        return direccion;
    }
    public void setActivo(boolean activo){
        this.activo = activo;
    }
    public boolean getActivo(){
        return activo;
    }
    @Override
    public String toString(){
        return nombre;
    }
    public boolean esPublicoGeneral(){
        return "Público general".equals(nombre);
    }
    
}    










