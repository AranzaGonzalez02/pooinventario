package cursopoo.persistencia;

/*
 * =====================================================================
 * ConexionBD  (capa: PERSISTENCIA)
 * =====================================================================
 * RESPONSABILIDAD
 *   Único lugar que sabe CÓMO conectarse a SQLite. Entrega objetos
 *   java.sql.Connection al resto de la capa de persistencia y prepara la
 *   base de datos la primera vez (crea las tablas y datos iniciales).
 *
 * REGLAS DE ARQUITECTURA
 *   - Capas: presentacion -> servicio -> persistencia -> SQLite.
 *   - Solo la capa de persistencia (y ServicioVenta para la transacción)
 *     usa java.sql. La presentación NUNCA escribe SQL.
 *   - Driver: sqlite-jdbc de xerial (lib/sqlite-jdbc-*.jar).
 *
 * ATRIBUTOS
 *   - URL : constante "jdbc:sqlite:inventario.db" (el archivo se crea solo
 *           en la carpeta desde donde se ejecuta el programa).
 *
 * MÉTODOS
 *   - getConexion()       : static; devuelve DriverManager.getConnection(URL).
 *                           Recomendado: activar llaves foráneas con
 *                           "PRAGMA foreign_keys = ON" en cada conexión.
 *   - inicializar()       : static; se llama UNA vez desde Main. Ejecuta
 *                           crearTablas() y crearPublicoGeneral().
 *   - crearTablas()       : CREATE TABLE IF NOT EXISTS para producto,
 *                           cliente, venta, detalle_venta, ganancia, abono
 *                           (ver TABLAS_TEMP.md).
 *   - crearPublicoGeneral(): si no existe un cliente "Público general",
 *                           lo inserta.
 *
 * RELACIONES
 *   - Todos los Registro* y ServicioVenta piden su conexión aquí.
 *   - Main llama a inicializar() antes de abrir la ventana.
 *
 * BUENAS PRÁCTICAS
 *   - Usa try-with-resources para cerrar Connection/Statement/ResultSet.
 *   - Captura SQLException y muestra un mensaje claro (o relánzala).
 *
 * TODO (en este orden)
 *   1. Constante URL.
 *   2. getConexion() y probarlo con un main temporal (que no truene).
 *   3. crearTablas() con un Statement y un String por tabla.
 *   4. Abrir inventario.db con un visor (DB Browser for SQLite) y
 *      verificar que existan las tablas.
 *   5. crearPublicoGeneral() (SELECT para ver si existe; si no, INSERT).
 *   6. inicializar() que llame a los dos anteriores.
 * =====================================================================
 */
public class ConexionBD {
    private static final String URL = "jdbc:sqlite:inventario.db";
    
    public static java.sql.Connection getConexion() throws java.sql.SQLException {
        return java.sql.DriverManager.getConnection(URL);
}
}private static void crearTablas(){
    String[] sqlTablas = {
        
                               
        CREATE TABLE IF NOT EXISTS producto(
            id  SERIAL PRIMARY KEY,
            nombre VARCHAR(40) NOT NULL,
            cantidad INT NOT NULL,
            precioC FLOAT NOT NULL,
            precioV FLOAT NOT NULL
        )
        CREATE TABLE IS NOT EXISTS cliente(
            idCte SERIAL PRIMARY KEY,
            nombre Varchar(40) NOT NULL,
            direccion Varchar(60) NOT NULL
        )
        CREATE TABLE IS NOT EXISTS venta(
            idVenta SERIAL PRIMAR KEY,
            idCte INT NOT NULL,
            fecha DATE NOT NULL,
            total FLOAT NOT NULL,
            FOREIGN KEY (idCte) REFERENCES cliente(idCte)
        )
        CREATE TABLE IS NOT EXIXTS detalle_venta(
            ideDetalleVenta SERIAL PRIMARY KEY,
            idVenta INT NOT NULL,
            idProducto INT NOT NULL,
            cantidad INT NOT NULL,
            precio FLOAT NOT NULL,
            FOREING KEY (idVenta) REFERENCES venta(idVenta),
            FOREING KEY (idProducto) REFERENCES producto(id)
        )
        CREATE TABLE IS NOT EXISTS ganancia(
            idGanancia SERIAL PRIMARY KEY,
            idVenta INT NOT NULL,
            fecha DATE NOT NULL,
            ganancia FLOAT NOT NULL,
            FOREING KEY (idVenta)REFERENCES venta(idVenta)
        )
        CREATE TABLE IS NOT EXISTS abono(
            idAbono SERIAL PRIMARY KEY,
            idVenta INT NOT NULL,
            fecha DATE NOT NULL,
            cantidad FLOAT NOT NULL,
            FOREIGN KEY (idVenta) REFERENCES venta(idVenta)
        )
    }    
     
}
private static void crearPublicoGeneral() {
    String sqlBuscar = "SELECT 1 FROM cliente WHERE nombre = ?";
    String sqlInsertar = "INSERT INTO cliente (nombre, direccion) VALUES (?, ?)";

    try (Connection conn = getConnection();
         PreparedStatement psBuscar = conn.prepareStatement(sqlBuscar)) {

        psBuscar.setString(1, "PúblicoGeneral");

        try (ResultSet rs = psBuscar.executeQuery()) {
            if (!rs.next()) { // Si no existe ninguna fila con ese nombre
                try (PreparedStatement psInsertar = conn.prepareStatement(sqlInsertar)) {
                    psInsertar.setString(1, "PúblicoGeneral");
                    psInsertar.setString(2, "DirecciónGeneral");
                    psInsertar.executeUpdate();
                }
            }
        }

    } catch (SQLException e) {
        throw new RuntimeException("Error al crear el cliente PúblicoGeneral", e);
    }
}
public static inicializador(){
    crearTablas();
    crearPublicoGeneral();
