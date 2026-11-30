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
