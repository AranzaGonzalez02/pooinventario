package cursopoo.modelo.clientes;

public class ClientePruebaLocal {

    public static void main(String[] args) {
        Cliente cliente = new Cliente();
        cliente.setIdCte(42);
        cliente.setNombre("Ana");
        cliente.setDireccion("Calle 1");
        cliente.setActivo(true);

        verificar(cliente.getIdCte() == 42, "getIdCte");
        verificar("Ana".equals(cliente.getNombre()), "getNombre");
        verificar("Calle 1".equals(cliente.getDireccion()), "getDireccion");
        verificar(cliente.getActivo(), "getActivo");
        verificar("Ana".equals(cliente.toString()), "toString");
        verificar(!cliente.esPublicoGeneral(), "cliente normal");

        Cliente publicoGeneral = new Cliente("Público general", "Mostrador", false);
        verificar(publicoGeneral.esPublicoGeneral(), "Público general");

        try {
            cliente.setNombre(" ");
            throw new AssertionError("Se esperaba IllegalArgumentException para un nombre vacío");
        } catch (IllegalArgumentException esperado) {
            System.out.println("OK: validación de nombre vacío");
        }

        System.out.println("Todas las pruebas terminaron correctamente.");
    }

    private static void verificar(boolean resultado, String prueba) {
        if (!resultado) {
            throw new AssertionError("Falló la prueba: " + prueba);
        }
        System.out.println("OK: " + prueba);
    }
}
