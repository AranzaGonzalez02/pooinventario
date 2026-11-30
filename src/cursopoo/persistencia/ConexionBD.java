/*
 * =====================================================================
 *                  ConexionBD  (capa: PERSISTENCIA)
 * =====================================================================
 * Esta clase se conecta con SQLite.Entrega objetos java.sql.Connection 
 * al resto de la capa de persistencia y prepara la base de datos la 
 * primera vez (crea las tablas y datos iniciales).
 *
 * IMPLEMENTA LOS SIGUIENTES MÉTODOS
 *   - getConexion()  -- Realizado por Gomez Ortiz
 *          Devuelve DriverManager.getConnection(URL).
 *                           
 *   - inicializar()  -- Realizado por Cardona Gonzalez
 *          Se llama una vez desde Main. Ejecuta crearTablas() y crearPublicoGeneral().
 *   
 *   - crearTablas()  -- Realizado por Gomez Ortiz 
 *          Crea las tablas de la base de datos si no existen en SQLite. Se ejecuta 
 *          al iniciar el programa, antes de abrir la ventana principal.
 *  
 *   - crearPublicoGeneral() -- Realizado por Cardona Gonzalez
 *          Comprueba si no existe un cliente "Público general", cuando no existe 
 *          lo inserta.
 *
 * =====================================================================
 */
package cursopoo.persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionBD {
    private static final String URL = "jdbc:sqlite:inventario.db";
    public static final String PUBLICO_GENERAL = "Público general";

    public static Connection getConexion() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    private static void crearTablas() {
        int cont;
        String[] sqlTablas = {
            "CREATE TABLE IF NOT EXISTS producto("
                + "idProducto INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nombre TEXT NOT NULL, "
                + "cantidad INTEGER NOT NULL, "
                + "precioC REAL NOT NULL, "
                + "precioV REAL NOT NULL, "
                + "activo INTEGER NOT NULL DEFAULT 1"
                + ")",

            "CREATE TABLE IF NOT EXISTS cliente("
                + "idCte INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nombre TEXT NOT NULL, "
                + "direccion TEXT NOT NULL, "
                + "activo INTEGER NOT NULL DEFAULT 1"
                + ")",

            "CREATE TABLE IF NOT EXISTS venta("
                + "idVenta INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "idCte INTEGER NOT NULL, "
                + "fecha TEXT NOT NULL, "
                + "total REAL NOT NULL, "
                + "tipoPago TEXT NOT NULL CHECK (tipoPago IN ('CONTADO', 'CREDITO')), "
                + "pagado REAL NOT NULL, "
                + "saldo REAL NOT NULL, "
                + "FOREIGN KEY (idCte) REFERENCES cliente(idCte)"
                + ")",

            "CREATE TABLE IF NOT EXISTS detalle_venta("
                + "idVenta INTEGER NOT NULL, "
                + "idProducto INTEGER NOT NULL, "
                + "cantidad INTEGER NOT NULL, "
                + "precioC REAL NOT NULL, "
                + "precioV REAL NOT NULL, "
                + "PRIMARY KEY (idVenta, idProducto), "
                + "FOREIGN KEY (idVenta) REFERENCES venta(idVenta), "
                + "FOREIGN KEY (idProducto) REFERENCES producto(idProducto)"
                + ")",

            "CREATE TABLE IF NOT EXISTS ganancia("
                + "idGanancia INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "idVenta INTEGER NOT NULL, "
                + "fecha TEXT NOT NULL, "
                + "ganancia REAL NOT NULL, "
                + "FOREIGN KEY (idVenta) REFERENCES venta(idVenta)"
                + ")",

            "CREATE TABLE IF NOT EXISTS abono("
                + "idAbono INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "idVenta INTEGER NOT NULL, "
                + "fecha TEXT NOT NULL, "
                + "monto REAL NOT NULL, "
                + "FOREIGN KEY (idVenta) REFERENCES venta(idVenta)"
                + ")"
        };

        try (Connection conn = getConexion()){
            for(cont=0; cont < sqlTablas.length; cont++) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(sqlTablas[cont]);
                    
                }catch (SQLException e) {
                    System.err.println("Error al crear la tabla: " + e.getMessage());
                }

            }
        } catch (SQLException e) {
            // TODO: handle exception
        }
    }

    private static void crearPublicoGeneral() {
        String sqlBuscar = "SELECT 1 FROM cliente WHERE nombre = ?";
        String sqlInsertar = "INSERT INTO cliente (nombre, direccion) VALUES (?, ?)";

        try (Connection conn = getConexion();
             PreparedStatement psBuscar = conn.prepareStatement(sqlBuscar)) {

            psBuscar.setString(1, PUBLICO_GENERAL);

            try (ResultSet rs = psBuscar.executeQuery()) {
                if (!rs.next()) { // Si no existe ninguna fila con ese nombre
                    try (PreparedStatement psInsertar = conn.prepareStatement(sqlInsertar)) {
                        psInsertar.setString(1, PUBLICO_GENERAL);
                        psInsertar.setString(2, "Sin dirección");
                        psInsertar.executeUpdate();
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al crear el cliente " + PUBLICO_GENERAL, e);
        }
    }

    public static void inicializar() {
        crearTablas();
        crearPublicoGeneral();
    }

    // ===== MAIN TEMPORAL DE PRUEBA: bórralo cuando ConexionBD funcione =====
    public static void main(String[] args) {
        inicializar();

        try (Connection conn = getConexion();
             Statement stmt = conn.createStatement()) {

            System.out.println("Tablas en inventario.db:");
            try (ResultSet rs = stmt.executeQuery(
                    "SELECT name FROM sqlite_master WHERE type = 'table' "
                    + "AND name NOT LIKE 'sqlite_%' ORDER BY name")) {
                while (rs.next()) {
                    System.out.println("  - " + rs.getString("name"));
                }
            }

            System.out.println("Clientes:");
            try (ResultSet rs = stmt.executeQuery("SELECT idCte, nombre, direccion FROM cliente")) {
                while (rs.next()) {
                    System.out.println("  " + rs.getInt("idCte") + " | "
                            + rs.getString("nombre") + " | " + rs.getString("direccion"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error en la prueba: " + e.getMessage());
        }
    }
}
